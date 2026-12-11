package com.avalierapido.app.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.avalierapido.app.model.CardIcon
import com.avalierapido.app.model.CardTexture
import com.avalierapido.app.model.CardTheme
import com.avalierapido.app.model.LogoStyle
import com.avalierapido.app.model.SmartCard
import com.avalierapido.app.nfc.NdefMessageBuilder
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class DailyTapPoint(
    val dateIso: String,
    val shortLabel: String,
    val count: Int
)

data class OwnerProfile(
    val displayName: String = "Minha Empresa",
    val businessEmail: String = "",
    val monthlyGoal: Int = 50
)

object CardRepository {
    private const val PREFS_NAME = "avalie_rapido_prefs"
    private const val KEY_CARDS_JSON = "cards_json"
    private const val KEY_ACTIVE_CARD_ID = "active_card_id"
    private const val KEY_ACTIVE_URL = "active_url"
    private const val KEY_ONBOARDING_DONE = "onboarding_done"
    private const val KEY_DAILY_TAPS_JSON = "daily_taps_json"
    private const val KEY_OWNER_NAME = "owner_name"
    private const val KEY_OWNER_EMAIL = "owner_email"
    private const val KEY_MONTHLY_GOAL = "monthly_goal"
    private const val KEY_APP_ACCENT = "app_accent_style"

    private val ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadAppAccentId(context: Context): String =
        prefs(context).getString(KEY_APP_ACCENT, "auto_card") ?: "auto_card"

    fun saveAppAccentId(context: Context, accentId: String) {
        prefs(context).edit().putString(KEY_APP_ACCENT, accentId).apply()
    }

    fun isOnboardingDone(context: Context): Boolean {
        val p = prefs(context)
        if (p.contains(KEY_ONBOARDING_DONE)) {
            return p.getBoolean(KEY_ONBOARDING_DONE, false)
        }
        // Usuários que já têm cartões salvos entram direto sem perder nada
        return loadCards(context).isNotEmpty()
    }

    fun setOnboardingDone(context: Context, done: Boolean = true) {
        prefs(context).edit().putBoolean(KEY_ONBOARDING_DONE, done).apply()
    }

    fun loadOwnerProfile(context: Context): OwnerProfile {
        val p = prefs(context)
        return OwnerProfile(
            displayName = p.getString(KEY_OWNER_NAME, "Minha Empresa") ?: "Minha Empresa",
            businessEmail = p.getString(KEY_OWNER_EMAIL, "") ?: "",
            monthlyGoal = p.getInt(KEY_MONTHLY_GOAL, 50).coerceAtLeast(5)
        )
    }

    fun saveOwnerProfile(context: Context, profile: OwnerProfile) {
        prefs(context).edit()
            .putString(KEY_OWNER_NAME, profile.displayName.trim().ifBlank { "Minha Empresa" })
            .putString(KEY_OWNER_EMAIL, profile.businessEmail.trim())
            .putInt(KEY_MONTHLY_GOAL, profile.monthlyGoal.coerceAtLeast(5))
            .apply()
    }

    /**
     * Retorna os cartões salvos pelo usuário. Em uma instalação nova (zerada), retorna lista vazia.
     */
    @Synchronized
    fun loadCards(context: Context): List<SmartCard> {
        val raw = prefs(context).getString(KEY_CARDS_JSON, null)
        if (raw.isNullOrBlank()) return emptyList()

        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val logoPath = obj.optString("logoPath", "").takeIf {
                        it.isNotBlank() && File(it).exists()
                    }
                    add(
                        SmartCard(
                            id = obj.getString("id"),
                            title = obj.optString("title", "Meu Cartão"),
                            subtitle = obj.optString("subtitle", ""),
                            url = obj.optString("url", ""),
                            badgeLabel = obj.optString("badgeLabel", ""),
                            theme = CardTheme.fromId(obj.optString("theme")),
                            icon = CardIcon.fromId(obj.optString("icon")),
                            texture = CardTexture.fromId(obj.optString("texture")),
                            showStars = obj.optBoolean("showStars", false),
                            ratingScore = obj.optString("ratingScore", ""),
                            showChip = obj.optBoolean("showChip", false),
                            defaultToQr = obj.optBoolean("defaultToQr", false),
                            logoPath = logoPath,
                            logoStyle = LogoStyle.fromId(obj.optString("logoStyle")),
                            nfcTapCount = obj.optInt("nfcTapCount", 0)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun getActiveCardId(context: Context, fallbackId: String? = null): String? =
        prefs(context).getString(KEY_ACTIVE_CARD_ID, fallbackId) ?: fallbackId

    fun getActiveUrl(context: Context): String {
        val saved = prefs(context).getString(KEY_ACTIVE_URL, "") ?: ""
        return NdefMessageBuilder.normalizeUrl(saved)
    }

    @Synchronized
    fun setActiveCard(context: Context, card: SmartCard?) {
        prefs(context).edit()
            .putString(KEY_ACTIVE_CARD_ID, card?.id ?: "")
            .putString(KEY_ACTIVE_URL, card?.let { NdefMessageBuilder.normalizeUrl(it.url) } ?: "")
            .apply()
    }

    @Synchronized
    fun incrementActiveCardTapCount(context: Context): Pair<String, Int> {
        val cards = loadCards(context)
        if (cards.isEmpty()) return "" to 0
        val activeId = getActiveCardId(context, cards.first().id) ?: cards.first().id
        var updatedCount = 1
        val updatedList = cards.map { card ->
            if (card.id == activeId) {
                updatedCount = card.nfcTapCount + 1
                card.copy(nfcTapCount = updatedCount)
            } else {
                card
            }
        }
        saveCards(context, updatedList, activeId)
        incrementTodayTapMetric(context)
        return activeId to updatedCount
    }

    @Synchronized
    private fun incrementTodayTapMetric(context: Context) {
        val today = LocalDate.now().format(ISO_DATE)
        val raw = prefs(context).getString(KEY_DAILY_TAPS_JSON, "{}") ?: "{}"
        val obj = runCatching { JSONObject(raw) }.getOrElse { JSONObject() }
        obj.put(today, obj.optInt(today, 0) + 1)
        prefs(context).edit().putString(KEY_DAILY_TAPS_JSON, obj.toString()).apply()
    }

    @Synchronized
    fun loadLast7DaysTaps(context: Context): List<DailyTapPoint> {
        val raw = prefs(context).getString(KEY_DAILY_TAPS_JSON, "{}") ?: "{}"
        val obj = runCatching { JSONObject(raw) }.getOrElse { JSONObject() }
        val today = LocalDate.now()
        val dayLabels = mapOf(
            1 to "Seg", 2 to "Ter", 3 to "Qua", 4 to "Qui", 5 to "Sex", 6 to "Sáb", 7 to "Dom"
        )
        return (6 downTo 0).map { daysAgo ->
            val date = today.minusDays(daysAgo.toLong())
            val iso = date.format(ISO_DATE)
            DailyTapPoint(
                dateIso = iso,
                shortLabel = if (daysAgo == 0) "Hoje" else (dayLabels[date.dayOfWeek.value] ?: ""),
                count = obj.optInt(iso, 0)
            )
        }
    }

    @Synchronized
    fun clearDailyTapMetrics(context: Context) {
        prefs(context).edit().putString(KEY_DAILY_TAPS_JSON, "{}").apply()
    }

    @Synchronized
    fun loadDailyTapsMap(context: Context): Map<String, Int> {
        val raw = prefs(context).getString(KEY_DAILY_TAPS_JSON, "{}") ?: "{}"
        val obj = runCatching { JSONObject(raw) }.getOrElse { JSONObject() }
        val result = linkedMapOf<String, Int>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val v = obj.optInt(k, 0)
            if (v > 0) result[k] = v
        }
        return result
    }

    @Synchronized
    fun mergeDailyTapsMap(context: Context, remote: Map<String, Int>) {
        if (remote.isEmpty()) return
        val merged = loadDailyTapsMap(context).toMutableMap()
        remote.forEach { (date, count) ->
            val current = merged[date] ?: 0
            if (count > current) merged[date] = count
        }
        val obj = JSONObject()
        merged.entries.sortedByDescending { it.key }.take(365).forEach { (k, v) ->
            obj.put(k, v)
        }
        prefs(context).edit().putString(KEY_DAILY_TAPS_JSON, obj.toString()).apply()
    }

    fun saveLogoBytes(context: Context, cardId: String, bytes: ByteArray): String? {
        return runCatching {
            val dir = File(context.filesDir, "logos").apply { mkdirs() }
            val outFile = File(dir, "cloud_${cardId}.webp")
            FileOutputStream(outFile).use { it.write(bytes) }
            outFile.absolutePath
        }.getOrNull()
    }

    @Synchronized
    fun saveCards(context: Context, cards: List<SmartCard>, activeCardId: String?) {
        val array = JSONArray()
        cards.forEach { card ->
            val obj = JSONObject().apply {
                put("id", card.id)
                put("title", card.title)
                put("subtitle", card.subtitle)
                put("url", card.url)
                put("badgeLabel", card.badgeLabel)
                put("theme", card.theme.id)
                put("icon", card.icon.id)
                put("texture", card.texture.id)
                put("showStars", card.showStars)
                put("ratingScore", card.ratingScore)
                put("showChip", card.showChip)
                put("defaultToQr", card.defaultToQr)
                put("logoPath", card.logoPath ?: "")
                put("logoStyle", card.logoStyle.id)
                put("nfcTapCount", card.nfcTapCount)
            }
            array.put(obj)
        }

        val activeCard = cards.firstOrNull { it.id == activeCardId } ?: cards.firstOrNull()
        prefs(context).edit()
            .putString(KEY_CARDS_JSON, array.toString())
            .putString(KEY_ACTIVE_CARD_ID, activeCard?.id ?: "")
            .putString(KEY_ACTIVE_URL, activeCard?.let { NdefMessageBuilder.normalizeUrl(it.url) } ?: "")
            .apply()
    }

    fun saveLogoFromUri(context: Context, cardId: String, uri: Uri): String? {
        return runCatching {
            val resolver = context.contentResolver
            val original = resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: return null

            val maxSide = 1024
            val scale = minOf(
                maxSide.toFloat() / original.width.coerceAtLeast(1),
                maxSide.toFloat() / original.height.coerceAtLeast(1),
                1f
            )
            val targetW = (original.width * scale).toInt().coerceAtLeast(1)
            val targetH = (original.height * scale).toInt().coerceAtLeast(1)
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(original, targetW, targetH, true)
            } else {
                original
            }

            val dir = File(context.filesDir, "logos").apply { mkdirs() }
            val outFile = File(dir, "logo_${cardId}_${System.currentTimeMillis()}.png")
            FileOutputStream(outFile).use { out ->
                scaled.compress(Bitmap.CompressFormat.PNG, 95, out)
            }

            if (scaled !== original) scaled.recycle()
            original.recycle()

            outFile.absolutePath
        }.getOrNull()
    }

    fun deleteLogoFile(path: String?) {
        if (path.isNullOrBlank()) return
        runCatching { File(path).delete() }
    }
}
