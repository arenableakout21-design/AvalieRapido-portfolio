package com.avalierapido.app.model

import java.util.UUID

enum class LogoStyle(val id: String, val label: String) {
    FREE_TRANSPARENT("free_transparent", "Original HD"),
    MONO_PLATINUM("mono_platinum", "Platina"),
    MONO_GOLD("mono_gold", "Ouro 18k"),
    MONO_THEME("mono_theme", "Cor do cartão"),
    MONO_ROSE_GOLD("mono_rose_gold", "Ouro Rosé"),
    MONO_STEALTH("mono_stealth", "Black Stealth"),
    FREE_PILL("free_pill", "Selo claro"),
    FREE_RAW("free_raw", "Sem recorte"),
    CIRCLE("circle", "Redonda");

    val isMetallicMono: Boolean
        get() = this == MONO_PLATINUM ||
            this == MONO_GOLD ||
            this == MONO_THEME ||
            this == MONO_ROSE_GOLD ||
            this == MONO_STEALTH

    companion object {
        fun fromId(id: String?): LogoStyle =
            entries.firstOrNull { it.id == id } ?: FREE_TRANSPARENT
    }
}

enum class CardTexture(val id: String, val label: String, val description: String) {
    PIANO_GLOSS("piano_gloss", "Black Piano", "Preto espelhado brilhante de luxo"),
    EPIC_GEOMETRIC("epic_geometric", "Epic Geométrico", "Micro-linhas diagonais alta renda"),
    CARBON("carbon", "Black Carbono", "Fibra de carbono esportiva real"),
    BRUSHED_METAL("brushed_metal", "Metal Black", "Aço escuro escovado com reflexo"),
    TOPOGRAPHIC("topographic", "Linhas Black", "Curvas gravadas a laser no metal"),
    OBSIDIAN_MATTE("obsidian_matte", "Preto Fosco", "Acabamento fosco aveludado");

    companion object {
        fun fromId(id: String?): CardTexture =
            entries.firstOrNull { it.id == id } ?: PIANO_GLOSS
    }
}

enum class CardTheme(
    val id: String,
    val label: String,
    val startColor: Long,
    val endColor: Long,
    val accentColor: Long,
    val isLightSurface: Boolean = false
) {
    CARBON_BLACK(
        id = "carbon_black",
        label = "All Black",
        startColor = 0xFF0A0B0D,
        endColor = 0xFF010102,
        accentColor = 0xFFE5E7EB
    ),
    EPIC_BLACK(
        id = "epic_black",
        label = "Epic Black",
        startColor = 0xFF090D0B,
        endColor = 0xFF010202,
        accentColor = 0xFF11C76F
    ),
    REVOLUT_ULTRA(
        id = "revolut_ultra",
        label = "Platina Ultra",
        startColor = 0xFF262930,
        endColor = 0xFF0A0B0E,
        accentColor = 0xFFF8FAFC
    ),
    MIDNIGHT_GOLD(
        id = "midnight_gold",
        label = "Black & Ouro",
        startColor = 0xFF0E0D0A,
        endColor = 0xFF020202,
        accentColor = 0xFFF5B82E
    ),
    INTER_WIN(
        id = "inter_win",
        label = "Black Win",
        startColor = 0xFF12100E,
        endColor = 0xFF030202,
        accentColor = 0xFFFF7A00
    ),
    PRISM_BLACK(
        id = "prism_black",
        label = "Black Prisma",
        startColor = 0xFF0C0C12,
        endColor = 0xFF020204,
        accentColor = 0xFF38BDF8
    ),
    ULTRAVIOLET(
        id = "ultraviolet",
        label = "Ultravioleta",
        startColor = 0xFF2B0D54,
        endColor = 0xFF080212,
        accentColor = 0xFFC084FC
    ),
    GRAPHITE(
        id = "graphite",
        label = "Titânio Prata",
        startColor = 0xFF3F4754,
        endColor = 0xFF141820,
        accentColor = 0xFFE2E8F0
    ),
    CLEAN_WHITE(
        id = "clean_white",
        label = "Branco Pérola",
        startColor = 0xFFFFFFFF,
        endColor = 0xFFE6ECF2,
        accentColor = 0xFF0F172A,
        isLightSurface = true
    ),
    SUNSET(
        id = "sunset",
        label = "Black Laranja",
        startColor = 0xFF171311,
        endColor = 0xFF050506,
        accentColor = 0xFFFF6A00
    ),
    ROYAL_BLUE(
        id = "royal_blue",
        label = "Azul Infinite",
        startColor = 0xFF0E2A66,
        endColor = 0xFF050B1C,
        accentColor = 0xFF60A5FA
    ),
    EMERALD(
        id = "emerald",
        label = "Esmeralda Black",
        startColor = 0xFF064E3B,
        endColor = 0xFF03120D,
        accentColor = 0xFF34D399
    ),
    RUBY(
        id = "ruby",
        label = "Rubi Black",
        startColor = 0xFF5E0D20,
        endColor = 0xFF0D0306,
        accentColor = 0xFFFB7185
    ),
    ROSE_GOLD(
        id = "rose_gold",
        label = "Ouro Rosé",
        startColor = 0xFF3E2626,
        endColor = 0xFF11090A,
        accentColor = 0xFFF2B8A2
    ),
    NEON_PURPLE(
        id = "neon_purple",
        label = "Roxo Insta",
        startColor = 0xFF581C87,
        endColor = 0xFF0E051B,
        accentColor = 0xFFF472B6
    );

    companion object {
        fun fromId(id: String?): CardTheme =
            entries.firstOrNull { it.id == id } ?: CARBON_BLACK
    }
}

enum class CardIcon(val id: String, val label: String) {
    STAR("star", "Avaliação"),
    WHATSAPP("whatsapp", "WhatsApp"),
    INSTAGRAM("instagram", "Instagram"),
    WEBSITE("website", "Site"),
    PIX("pix", "Pix"),
    STORE("store", "Empresa"),
    CONTACT("contact", "Contato"),
    LINK("link", "Link");

    companion object {
        fun fromId(id: String?): CardIcon =
            entries.firstOrNull { it.id == id } ?: STAR
    }
}

data class SmartCard(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val subtitle: String,
    val url: String,
    val badgeLabel: String,
    val theme: CardTheme = CardTheme.CARBON_BLACK,
    val icon: CardIcon = CardIcon.STAR,
    val texture: CardTexture = CardTexture.PIANO_GLOSS,
    val showStars: Boolean = false,
    val ratingScore: String = "",
    val showChip: Boolean = false,
    val defaultToQr: Boolean = false,
    val logoPath: String? = null,
    val logoStyle: LogoStyle = LogoStyle.FREE_TRANSPARENT,
    val nfcTapCount: Int = 0
)

data class CardPreset(
    val name: String,
    val description: String,
    val icon: CardIcon,
    val theme: CardTheme,
    val create: () -> SmartCard
)

object CardPresets {
    val templates: List<CardPreset> = listOf(
        CardPreset(
            name = "Avaliação Google",
            description = "Cartão Black minimalista 5 estrelas",
            icon = CardIcon.STAR,
            theme = CardTheme.CARBON_BLACK,
            create = {
                SmartCard(
                    title = "",
                    subtitle = "Avalie nossa empresa no Google",
                    url = "",
                    badgeLabel = "AVALIAÇÃO GOOGLE",
                    theme = CardTheme.CARBON_BLACK,
                    icon = CardIcon.STAR,
                    texture = CardTexture.PIANO_GLOSS,
                    showStars = true,
                    ratingScore = "",
                    showChip = false
                )
            }
        ),
        CardPreset(
            name = "WhatsApp",
            description = "Digite só o DDD + número — montamos o link",
            icon = CardIcon.WHATSAPP,
            theme = CardTheme.CARBON_BLACK,
            create = {
                SmartCard(
                    title = "",
                    subtitle = "Atendimento rápido pelo WhatsApp",
                    url = "",
                    badgeLabel = "WHATSAPP",
                    theme = CardTheme.CARBON_BLACK,
                    icon = CardIcon.WHATSAPP,
                    texture = CardTexture.OBSIDIAN_MATTE,
                    showStars = false,
                    showChip = false
                )
            }
        ),
        CardPreset(
            name = "Instagram",
            description = "Digite só o @usuario — sem precisar de URL",
            icon = CardIcon.INSTAGRAM,
            theme = CardTheme.CARBON_BLACK,
            create = {
                SmartCard(
                    title = "",
                    subtitle = "Siga nosso Instagram",
                    url = "",
                    badgeLabel = "INSTAGRAM",
                    theme = CardTheme.CARBON_BLACK,
                    icon = CardIcon.INSTAGRAM,
                    texture = CardTexture.OBSIDIAN_MATTE,
                    showStars = false,
                    showChip = false
                )
            }
        ),
        CardPreset(
            name = "Site / Catálogo",
            description = "Página oficial, orçamento ou cardápio digital",
            icon = CardIcon.WEBSITE,
            theme = CardTheme.CARBON_BLACK,
            create = {
                SmartCard(
                    title = "",
                    subtitle = "Conheça nossos serviços",
                    url = "",
                    badgeLabel = "SITE OFICIAL",
                    theme = CardTheme.CARBON_BLACK,
                    icon = CardIcon.WEBSITE,
                    texture = CardTexture.CARBON,
                    showStars = false,
                    showChip = false
                )
            }
        ),
        CardPreset(
            name = "Pagamento / Pix",
            description = "Link rápido de cobrança ou página Pix",
            icon = CardIcon.PIX,
            theme = CardTheme.CARBON_BLACK,
            create = {
                SmartCard(
                    title = "",
                    subtitle = "Aproxime ou escaneie para pagar",
                    url = "",
                    badgeLabel = "PIX / PAGAMENTO",
                    theme = CardTheme.CARBON_BLACK,
                    icon = CardIcon.PIX,
                    texture = CardTexture.BRUSHED_METAL,
                    showStars = false,
                    showChip = false
                )
            }
        ),
        CardPreset(
            name = "Cartão Black Livre",
            description = "Qualquer link, redes sociais ou cartão de visita",
            icon = CardIcon.LINK,
            theme = CardTheme.CARBON_BLACK,
            create = {
                SmartCard(
                    title = "",
                    subtitle = "Aproxime o celular ou escaneie o QR",
                    url = "",
                    badgeLabel = "CARTÃO DIGITAL",
                    theme = CardTheme.CARBON_BLACK,
                    icon = CardIcon.LINK,
                    texture = CardTexture.OBSIDIAN_MATTE,
                    showStars = false,
                    showChip = false
                )
            }
        )
    )
}
