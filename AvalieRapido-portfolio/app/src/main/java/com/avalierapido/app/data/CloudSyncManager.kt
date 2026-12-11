package com.avalierapido.app.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.util.Base64
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.avalierapido.app.model.CardIcon
import com.avalierapido.app.model.CardTexture
import com.avalierapido.app.model.CardTheme
import com.avalierapido.app.model.LogoStyle
import com.avalierapido.app.model.SmartCard
import com.google.android.gms.tasks.Task
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class CloudUserInfo(
    val uid: String,
    val displayName: String,
    val email: String,
    val photoUrl: String?
)

data class CloudSyncResult(
    val cards: List<SmartCard>,
    val activeCardId: String?,
    val profile: OwnerProfile,
    val dailyTaps: List<DailyTapPoint>,
    val syncedCardCount: Int
)

/**
 * Gerenciador de Autenticação Google (Credential Manager + Firebase Auth)
 * e Sincronização Bidirecional em Nuvem (Cloud Firestore — southamerica-east1).
 *
 * 100% compatível com as regras de segurança em firestore.rules:
 * - Isolamento estrito por usuário: users/{uid} e users/{uid}/cards/{cardId}
 * - Sempre grava updatedAt = FieldValue.serverTimestamp()
 * - Respeita limites exatos de tamanho e campos permitidos
 */
object CloudSyncManager {

    private const val TAG = "AvalieAiCloud"
    private const val MAX_LOGO_BASE64_CHARS = 160_000

    fun isAvailable(context: Context): Boolean =
        FirebaseApp.getApps(context).any { it.name == FirebaseApp.DEFAULT_APP_NAME }

    fun currentUser(context: Context): CloudUserInfo? =
        if (isAvailable(context)) Firebase.auth.currentUser?.toCloudUserInfo() else null

    private fun FirebaseUser.toCloudUserInfo(): CloudUserInfo = CloudUserInfo(
        uid = uid,
        displayName = displayName?.takeIf { it.isNotBlank() }
            ?: email?.substringBefore("@").orEmpty().ifBlank { "Conta AvalieAí" },
        email = email.orEmpty(),
        photoUrl = photoUrl?.toString()
    )

    suspend fun signInWithGoogle(activityContext: Context): Result<CloudUserInfo> {
        return runCatching {
            check(isAvailable(activityContext)) { "A sincronização está desativada nesta versão." }
            val clientIdResource = activityContext.resources.getIdentifier(
                "default_web_client_id", "string", activityContext.packageName
            )
            check(clientIdResource != 0) { "O login Google não foi configurado." }
            val webClientId = activityContext.getString(clientIdResource)
            val credentialManager = CredentialManager.create(activityContext)

            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(false)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val response = try {
                credentialManager.getCredential(activityContext, request)
            } catch (e: GetCredentialCancellationException) {
                throw IllegalStateException("Login cancelado.")
            } catch (e: NoCredentialException) {
                throw IllegalStateException("Nenhuma conta Google encontrada neste aparelho. Adicione uma conta nas Configurações do Android ou entre com e-mail.")
            }

            val credential = response.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleToken = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleToken.idToken, null)
                val authResult = Firebase.auth.signInWithCredential(firebaseCred).awaitTask()
                val user = authResult.user
                    ?: throw IllegalStateException("Não foi possível concluir o login Google.")
                user.toCloudUserInfo()
            } else {
                throw IllegalStateException("Credencial Google não reconhecida.")
            }
        }
    }

    suspend fun signInOrCreateWithEmail(
        email: String,
        password: String,
        createNewAccount: Boolean
    ): Result<CloudUserInfo> {
        return runCatching {
            val cleanEmail = email.trim()
            if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
                throw IllegalArgumentException("Digite um e-mail válido.")
            }
            if (password.length < 6) {
                throw IllegalArgumentException("A senha precisa ter pelo menos 6 caracteres.")
            }
            val authResult = if (createNewAccount) {
                Firebase.auth.createUserWithEmailAndPassword(cleanEmail, password).awaitTask()
            } else {
                Firebase.auth.signInWithEmailAndPassword(cleanEmail, password).awaitTask()
            }
            val user = authResult.user
                ?: throw IllegalStateException("Falha na autenticação.")
            user.toCloudUserInfo()
        }
    }

    suspend fun signOut(context: Context) {
        runCatching { Firebase.auth.signOut() }
        runCatching {
            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        }
    }

    /**
     * Exclui permanentemente os dados do usuário no Firestore (users/{uid}/cards e users/{uid})
     * e remove a conta no Firebase Auth (requisito obrigatório da Google Play Store).
     */
    suspend fun deleteAccountAndCloudData(context: Context): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val user = Firebase.auth.currentUser
                ?: throw IllegalStateException("Nenhuma conta conectada.")
            val uid = user.uid
            val db = Firebase.firestore
            val userRef = db.collection("users").document(uid)

            // 1. Apaga todos os cartões da subcoleção e o documento de perfil
            val cardsSnap = userRef.collection("cards").get().awaitTask()
            val batch = db.batch()
            cardsSnap.documents.forEach { doc -> batch.delete(doc.reference) }
            batch.delete(userRef)
            batch.commit().awaitTask()

            // 2. Exclui o usuário no Firebase Auth
            try {
                user.delete().awaitTask()
            } catch (e: FirebaseAuthRecentLoginRequiredException) {
                throw IllegalStateException("Por segurança, toque em Sair e entre novamente antes de excluir a conta.")
            }

            // 3. Limpa credenciais em cache
            runCatching {
                CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
            }
            Unit
        }
    }

    /**
     * Sincronização bidirecional completa:
     * 1. Baixa perfil e cartões da nuvem (restaurando logos compactadas).
     * 2. Mescla com cartões locais (nenhum cartão local é perdido ao conectar pela 1ª vez).
     * 3. Salva tudo localmente e publica o estado unificado na nuvem em lote atômico.
     */
    suspend fun syncAll(context: Context): Result<CloudSyncResult> = withContext(Dispatchers.IO) {
        runCatching {
            val user = Firebase.auth.currentUser
                ?: throw IllegalStateException("Faça login para sincronizar na nuvem.")
            val uid = user.uid
            val db = Firebase.firestore
            val userRef = db.collection("users").document(uid)

            val localCards = CardRepository.loadCards(context)
            val localProfile = CardRepository.loadOwnerProfile(context)
            val localActiveId = CardRepository.getActiveCardId(context, localCards.firstOrNull()?.id)

            // 1. Ler documento de perfil da nuvem
            val userSnap = userRef.get().awaitTask()
            var mergedProfile = localProfile
            var cloudActiveId: String? = null

            if (userSnap.exists()) {
                val remoteName = userSnap.getString("displayName").orEmpty().trim()
                val remoteEmail = userSnap.getString("businessEmail").orEmpty().trim()
                val remoteGoal = (userSnap.getLong("monthlyGoal") ?: localProfile.monthlyGoal.toLong()).toInt()
                cloudActiveId = userSnap.getString("activeCardId")?.takeIf { it.isNotBlank() }

                mergedProfile = OwnerProfile(
                    displayName = when {
                        localProfile.displayName != "Minha Empresa" && localProfile.displayName.isNotBlank() ->
                            localProfile.displayName
                        remoteName.isNotBlank() -> remoteName
                        !user.displayName.isNullOrBlank() -> user.displayName!!
                        else -> "Minha Empresa"
                    },
                    businessEmail = localProfile.businessEmail.ifBlank { remoteEmail.ifBlank { user.email.orEmpty() } },
                    monthlyGoal = maxOf(remoteGoal, localProfile.monthlyGoal).coerceIn(5, 100_000)
                )

                val remoteDailyRaw = userSnap.get("dailyTaps") as? Map<*, *>
                if (remoteDailyRaw != null) {
                    val remoteDaily = buildMap {
                        remoteDailyRaw.forEach { (k, v) ->
                            val key = k as? String ?: return@forEach
                            val count = (v as? Number)?.toInt() ?: return@forEach
                            if (count > 0) put(key, count)
                        }
                    }
                    CardRepository.mergeDailyTapsMap(context, remoteDaily)
                }
            } else {
                // Primeira vez na nuvem: preenche nome/e-mail da conta Google se ainda estiver no padrão
                mergedProfile = OwnerProfile(
                    displayName = if (localProfile.displayName == "Minha Empresa" && !user.displayName.isNullOrBlank()) {
                        user.displayName!!
                    } else {
                        localProfile.displayName
                    },
                    businessEmail = localProfile.businessEmail.ifBlank { user.email.orEmpty() },
                    monthlyGoal = localProfile.monthlyGoal.coerceIn(5, 100_000)
                )
            }

            // 2. Ler cartões da subcoleção users/{uid}/cards
            val cardsSnap = userRef.collection("cards").get().awaitTask()
            val remoteCards = cardsSnap.documents
                .mapNotNull { doc ->
                    val id = doc.getString("id")?.takeIf { it.isNotBlank() } ?: doc.id
                    val order = (doc.getLong("orderIndex") ?: 0L).toInt()
                    val logoBase64 = doc.getString("logoBase64").orEmpty()
                    val localExistingLogo = localCards.firstOrNull { it.id == id }?.logoPath
                    val resolvedLogoPath = when {
                        !localExistingLogo.isNullOrBlank() && File(localExistingLogo).exists() -> localExistingLogo
                        logoBase64.isNotBlank() -> decodeLogoFromBase64(context, id, logoBase64)
                        else -> null
                    }
                    order to SmartCard(
                        id = id,
                        title = doc.getString("title").orEmpty().ifBlank { "Meu Cartão" },
                        subtitle = doc.getString("subtitle").orEmpty(),
                        url = doc.getString("url").orEmpty(),
                        badgeLabel = doc.getString("badgeLabel").orEmpty(),
                        theme = CardTheme.fromId(doc.getString("theme")),
                        icon = CardIcon.fromId(doc.getString("icon")),
                        texture = CardTexture.fromId(doc.getString("texture")),
                        showStars = doc.getBoolean("showStars") ?: false,
                        ratingScore = doc.getString("ratingScore").orEmpty(),
                        showChip = doc.getBoolean("showChip") ?: false,
                        defaultToQr = doc.getBoolean("defaultToQr") ?: false,
                        logoPath = resolvedLogoPath,
                        logoStyle = LogoStyle.fromId(doc.getString("logoStyle")),
                        nfcTapCount = (doc.getLong("nfcTapCount") ?: 0L).toInt().coerceAtLeast(0)
                    )
                }
                .sortedBy { it.first }
                .map { it.second }

            // 3. Mesclar cartões locais + remotos (preserva todos os cartões locais e restaura os da nuvem!)
            val mergedById = linkedMapOf<String, SmartCard>()
            remoteCards.forEach { mergedById[it.id] = it }
            localCards.forEach { local ->
                val existingRemote = mergedById[local.id]
                if (existingRemote == null) {
                    mergedById[local.id] = local
                } else {
                    mergedById[local.id] = local.copy(
                        nfcTapCount = maxOf(local.nfcTapCount, existingRemote.nfcTapCount),
                        logoPath = local.logoPath ?: existingRemote.logoPath
                    )
                }
            }
            val mergedCards = mergedById.values.toList()
            val resolvedActiveId = listOfNotNull(localActiveId, cloudActiveId, mergedCards.firstOrNull()?.id)
                .firstOrNull { id -> mergedCards.any { it.id == id } }

            // 4. Salvar localmente e enviar estado consolidado para a nuvem
            CardRepository.saveOwnerProfile(context, mergedProfile)
            CardRepository.saveCards(context, mergedCards, resolvedActiveId)
            pushStateInternal(context, uid, mergedCards, resolvedActiveId, mergedProfile, deletedCardId = null)

            CloudSyncResult(
                cards = mergedCards,
                activeCardId = resolvedActiveId,
                profile = mergedProfile,
                dailyTaps = CardRepository.loadLast7DaysTaps(context),
                syncedCardCount = mergedCards.size
            )
        }
    }

    /**
     * Sincroniza silenciosamente em background sempre que o usuário altera cartões/perfil logado.
     */
    suspend fun pushChangesQuietly(
        context: Context,
        cards: List<SmartCard>,
        activeCardId: String?,
        profile: OwnerProfile,
        deletedCardId: String? = null
    ) = withContext(Dispatchers.IO) {
        val uid = Firebase.auth.currentUser?.uid ?: return@withContext
        runCatching {
            pushStateInternal(context, uid, cards, activeCardId, profile, deletedCardId)
        }.onFailure { err ->
            Log.w(TAG, "Falha na sincronização em segundo plano: ${err.message}")
        }
    }

    private suspend fun pushStateInternal(
        context: Context,
        uid: String,
        cards: List<SmartCard>,
        activeCardId: String?,
        profile: OwnerProfile,
        deletedCardId: String?
    ) {
        val db = Firebase.firestore
        val userRef = db.collection("users").document(uid)
        val batch = db.batch()

        val dailyTaps = CardRepository.loadDailyTapsMap(context)
            .entries
            .sortedByDescending { it.key }
            .take(365)
            .associate { it.key to it.value }

        val userPayload = hashMapOf<String, Any>(
            "displayName" to profile.displayName.trim().ifBlank { "Minha Empresa" }.take(80),
            "businessEmail" to profile.businessEmail.trim().take(120),
            "monthlyGoal" to profile.monthlyGoal.coerceIn(5, 100_000),
            "activeCardId" to (activeCardId ?: "").take(64),
            "dailyTaps" to dailyTaps,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        batch.set(userRef, userPayload)

        cards.take(50).forEachIndexed { index, card ->
            val safeId = card.id.take(64)
            val cardRef = userRef.collection("cards").document(safeId)
            val cardPayload = hashMapOf<String, Any>(
                "id" to safeId,
                "title" to card.title.trim().ifBlank { "Meu Cartão" }.take(80),
                "subtitle" to card.subtitle.take(140),
                "url" to sanitizeUrlForRules(card.url).take(500),
                "badgeLabel" to card.badgeLabel.take(40),
                "theme" to card.theme.id.take(32),
                "icon" to card.icon.id.take(32),
                "texture" to card.texture.id.take(32),
                "showStars" to card.showStars,
                "ratingScore" to card.ratingScore.take(10),
                "showChip" to card.showChip,
                "defaultToQr" to card.defaultToQr,
                "logoStyle" to card.logoStyle.id.take(32),
                "logoBase64" to encodeLogoToBase64(card.logoPath),
                "nfcTapCount" to card.nfcTapCount.coerceIn(0, 10_000_000),
                "orderIndex" to index.coerceIn(0, 500),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            batch.set(cardRef, cardPayload)
        }

        if (!deletedCardId.isNullOrBlank()) {
            batch.delete(userRef.collection("cards").document(deletedCardId.take(64)))
        }

        batch.commit().awaitTask()
    }

    private fun sanitizeUrlForRules(url: String): String {
        val trimmed = url.trim()
        val lower = trimmed.lowercase()
        if (lower.startsWith("javascript:") || lower.startsWith("vbscript:") || lower.startsWith("data:")) {
            return ""
        }
        return trimmed
    }

    private fun encodeLogoToBase64(path: String?): String {
        if (path.isNullOrBlank()) return ""
        return runCatching {
            val file = File(path)
            if (!file.exists()) return ""
            val bmp = BitmapFactory.decodeFile(path) ?: return ""
            val maxSide = 420
            val scale = minOf(maxSide.toFloat() / bmp.width.coerceAtLeast(1), maxSide.toFloat() / bmp.height.coerceAtLeast(1), 1f)
            val resized = if (scale < 1f) {
                Bitmap.createScaledBitmap(bmp, (bmp.width * scale).toInt().coerceAtLeast(1), (bmp.height * scale).toInt().coerceAtLeast(1), true)
            } else {
                bmp
            }
            val out = ByteArrayOutputStream()
            val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Bitmap.CompressFormat.WEBP_LOSSY
            } else {
                @Suppress("DEPRECATION")
                Bitmap.CompressFormat.WEBP
            }
            resized.compress(format, 82, out)
            if (resized !== bmp) resized.recycle()
            bmp.recycle()
            val encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            if (encoded.length <= MAX_LOGO_BASE64_CHARS) encoded else ""
        }.getOrDefault("")
    }

    private fun decodeLogoFromBase64(context: Context, cardId: String, base64: String): String? {
        return runCatching {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            if (bytes.isEmpty()) return null
            CardRepository.saveLogoBytes(context, cardId, bytes)
        }.getOrNull()
    }

    private suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { cont ->
        addOnSuccessListener { result ->
            if (cont.isActive) cont.resume(result)
        }
        addOnFailureListener { exc ->
            if (cont.isActive) cont.resumeWithException(exc)
        }
        addOnCanceledListener {
            if (cont.isActive) cont.cancel()
        }
    }
}
