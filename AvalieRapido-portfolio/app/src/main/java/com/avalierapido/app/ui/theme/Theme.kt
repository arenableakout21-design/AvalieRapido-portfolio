package com.avalierapido.app.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.avalierapido.app.R
import com.avalierapido.app.model.CardTheme

data class ResolvedAppAccent(
    val primary: Color,
    val primaryLight: Color,
    val primaryDeep: Color,
    val onPrimary: Color,
    val isGold: Boolean = false
)

enum class AppAccentStyle(
    val id: String,
    val label: String,
    val primary: Color,
    val primaryLight: Color,
    val primaryDeep: Color,
    val onPrimary: Color
) {
    AUTO_CARD(
        id = "auto_card",
        label = "Automático",
        primary = Color(0xFFF1F5F9),
        primaryLight = Color(0xFFFFFFFF),
        primaryDeep = Color(0xFF94A3B8),
        onPrimary = Color(0xFF08080A)
    ),
    ULTRA_PLATINUM(
        id = "ultra_platinum",
        label = "Platina Ultra",
        primary = Color(0xFFF1F5F9),
        primaryLight = Color(0xFFFFFFFF),
        primaryDeep = Color(0xFF94A3B8),
        onPrimary = Color(0xFF08080A)
    ),
    EPIC_EMERALD(
        id = "epic_emerald",
        label = "Epic Verde",
        primary = Color(0xFF11C76F),
        primaryLight = Color(0xFF6EE7B7),
        primaryDeep = Color(0xFF059669),
        onPrimary = Color(0xFF04110A)
    ),
    EPIC_GOLD(
        id = "epic_gold",
        label = "Ouro Black",
        primary = Color(0xFFF5B82E),
        primaryLight = Color(0xFFFFE082),
        primaryDeep = Color(0xFFC48210),
        onPrimary = Color(0xFF08080A)
    ),
    ULTRAVIOLET(
        id = "ultraviolet",
        label = "Ultravioleta",
        primary = Color(0xFFA855F7),
        primaryLight = Color(0xFFD8B4FE),
        primaryDeep = Color(0xFF7E22CE),
        onPrimary = Color(0xFFFFFFFF)
    );

    companion object {
        fun fromId(id: String?): AppAccentStyle =
            entries.firstOrNull { it.id == id } ?: AUTO_CARD
    }
}

private val PlatinumResolvedAccent = ResolvedAppAccent(
    primary = Color(0xFFF1F5F9),
    primaryLight = Color(0xFFFFFFFF),
    primaryDeep = Color(0xFF94A3B8),
    onPrimary = Color(0xFF08080A)
)

fun resolveAppAccent(
    style: AppAccentStyle,
    activeCardTheme: CardTheme?
): ResolvedAppAccent {
    if (style != AppAccentStyle.AUTO_CARD) {
        return ResolvedAppAccent(
            primary = style.primary,
            primaryLight = style.primaryLight,
            primaryDeep = style.primaryDeep,
            onPrimary = style.onPrimary,
            isGold = style == AppAccentStyle.EPIC_GOLD
        )
    }

    return when (activeCardTheme) {
        CardTheme.EPIC_BLACK, CardTheme.EMERALD -> ResolvedAppAccent(
            primary = Color(0xFF11C76F),
            primaryLight = Color(0xFF6EE7B7),
            primaryDeep = Color(0xFF059669),
            onPrimary = Color(0xFF04110A)
        )
        CardTheme.MIDNIGHT_GOLD -> ResolvedAppAccent(
            primary = Color(0xFFF5B82E),
            primaryLight = Color(0xFFFFE082),
            primaryDeep = Color(0xFFC48210),
            onPrimary = Color(0xFF08080A),
            isGold = true
        )
        CardTheme.INTER_WIN, CardTheme.SUNSET -> ResolvedAppAccent(
            primary = Color(0xFFFF7A00),
            primaryLight = Color(0xFFFDBA74),
            primaryDeep = Color(0xFFC2410C),
            onPrimary = Color(0xFF0C0602)
        )
        CardTheme.PRISM_BLACK -> ResolvedAppAccent(
            primary = Color(0xFF38BDF8),
            primaryLight = Color(0xFFBAE6FD),
            primaryDeep = Color(0xFF0284C7),
            onPrimary = Color(0xFF04111B)
        )
        CardTheme.ULTRAVIOLET -> ResolvedAppAccent(
            primary = Color(0xFFC084FC),
            primaryLight = Color(0xFFE9D5FF),
            primaryDeep = Color(0xFF7E22CE),
            onPrimary = Color(0xFF0F041A)
        )
        CardTheme.NEON_PURPLE -> ResolvedAppAccent(
            primary = Color(0xFFF472B6),
            primaryLight = Color(0xFFFBCFE8),
            primaryDeep = Color(0xFFBE185D),
            onPrimary = Color(0xFF1A0410)
        )
        CardTheme.ROYAL_BLUE -> ResolvedAppAccent(
            primary = Color(0xFF60A5FA),
            primaryLight = Color(0xFFBFDBFE),
            primaryDeep = Color(0xFF2563EB),
            onPrimary = Color(0xFF040D1F)
        )
        CardTheme.RUBY -> ResolvedAppAccent(
            primary = Color(0xFFFB7185),
            primaryLight = Color(0xFFFECDD3),
            primaryDeep = Color(0xFFBE123C),
            onPrimary = Color(0xFF1B0408)
        )
        CardTheme.ROSE_GOLD -> ResolvedAppAccent(
            primary = Color(0xFFF2B8A2),
            primaryLight = Color(0xFFFDE2D6),
            primaryDeep = Color(0xFFC27D66),
            onPrimary = Color(0xFF1A0D09)
        )
        CardTheme.CARBON_BLACK,
        CardTheme.REVOLUT_ULTRA,
        CardTheme.GRAPHITE,
        CardTheme.CLEAN_WHITE,
        null -> PlatinumResolvedAccent
    }
}

val LocalAppAccent = staticCompositionLocalOf { PlatinumResolvedAccent }

// Superfícies OLED Obsidian reais (neutras carvão — zero azul-marinho de template!)
val ObsidianBg = Color(0xFF040406)
val ObsidianSurface = Color(0xFF0E0F13)
val ObsidianSurfaceElevated = Color(0xFF15161C)
val ObsidianDivider = Color(0xFF1C1D24)
val ObsidianTextMuted = Color(0xFF8C909C)

val AvalieFontFamily = FontFamily(
    Font(R.font.plus_jakarta_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_bold, FontWeight.Bold),
    Font(R.font.plus_jakarta_extrabold, FontWeight.ExtraBold)
)

private val BaseTypography = Typography()

val AvalieTypography = Typography(
    displayLarge = BaseTypography.displayLarge.copy(fontFamily = AvalieFontFamily),
    displayMedium = BaseTypography.displayMedium.copy(fontFamily = AvalieFontFamily),
    displaySmall = BaseTypography.displaySmall.copy(fontFamily = AvalieFontFamily),
    headlineLarge = BaseTypography.headlineLarge.copy(fontFamily = AvalieFontFamily),
    headlineMedium = BaseTypography.headlineMedium.copy(fontFamily = AvalieFontFamily),
    headlineSmall = BaseTypography.headlineSmall.copy(fontFamily = AvalieFontFamily),
    titleLarge = BaseTypography.titleLarge.copy(fontFamily = AvalieFontFamily),
    titleMedium = BaseTypography.titleMedium.copy(fontFamily = AvalieFontFamily),
    titleSmall = BaseTypography.titleSmall.copy(fontFamily = AvalieFontFamily),
    bodyLarge = BaseTypography.bodyLarge.copy(fontFamily = AvalieFontFamily),
    bodyMedium = BaseTypography.bodyMedium.copy(fontFamily = AvalieFontFamily),
    bodySmall = BaseTypography.bodySmall.copy(fontFamily = AvalieFontFamily),
    labelLarge = BaseTypography.labelLarge.copy(fontFamily = AvalieFontFamily),
    labelMedium = BaseTypography.labelMedium.copy(fontFamily = AvalieFontFamily),
    labelSmall = BaseTypography.labelSmall.copy(fontFamily = AvalieFontFamily)
)

/**
 * Borda chanfrada cabelo-de-anjo estilo Revolut Ultra / PicPay Epic.
 */
fun glassBorderBrush(accent: Color = Color(0xFFF1F5F9), highlighted: Boolean = false): Brush {
    return Brush.linearGradient(
        colors = if (highlighted) {
            listOf(
                accent.copy(alpha = 0.70f),
                Color.White.copy(alpha = 0.24f),
                accent.copy(alpha = 0.32f)
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.16f),
                Color.White.copy(alpha = 0.04f),
                Color.White.copy(alpha = 0.10f)
            )
        }
    )
}

@Composable
fun AvalieRapidoTheme(
    accentStyle: AppAccentStyle = AppAccentStyle.AUTO_CARD,
    activeCardTheme: CardTheme? = null,
    content: @Composable () -> Unit
) {
    val targetAccent = resolveAppAccent(accentStyle, activeCardTheme)
    val animatedPrimary by animateColorAsState(
        targetValue = targetAccent.primary,
        animationSpec = tween(durationMillis = 280),
        label = "accent_primary"
    )
    val animatedLight by animateColorAsState(
        targetValue = targetAccent.primaryLight,
        animationSpec = tween(durationMillis = 280),
        label = "accent_light"
    )
    val animatedDeep by animateColorAsState(
        targetValue = targetAccent.primaryDeep,
        animationSpec = tween(durationMillis = 280),
        label = "accent_deep"
    )
    val animatedOnPrimary by animateColorAsState(
        targetValue = targetAccent.onPrimary,
        animationSpec = tween(durationMillis = 220),
        label = "accent_on_primary"
    )

    val resolvedAccent = ResolvedAppAccent(
        primary = animatedPrimary,
        primaryLight = animatedLight,
        primaryDeep = animatedDeep,
        onPrimary = animatedOnPrimary,
        isGold = targetAccent.isGold
    )

    val colorScheme = darkColorScheme(
        primary = resolvedAccent.primary,
        onPrimary = resolvedAccent.onPrimary,
        secondary = Color(0xFFE5E7EB),
        onSecondary = Color(0xFF08080A),
        background = ObsidianBg,
        onBackground = Color(0xFFF8FAFC),
        surface = ObsidianSurface,
        onSurface = Color(0xFFF8FAFC),
        surfaceVariant = ObsidianSurfaceElevated,
        onSurfaceVariant = Color(0xFFD1D5DB),
        outline = Color(0xFF262832)
    )

    CompositionLocalProvider(LocalAppAccent provides resolvedAccent) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AvalieTypography,
            content = content
        )
    }
}
