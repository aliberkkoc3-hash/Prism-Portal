package com.prismcrew.prismPortal.ui

import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object PrismTheme {
    // ANA DERİN KARANLIK ZEMİN PALETİ (İkonla %100 Uyumlu)
    val BgDark = Color(0xFF07080C)           // Daha derin uzay siyahı arka plan
    val BgElevated = Color(0xFF0E111A)       // Hafif yükseltilmiş yüzeyler
    val CardDark = Color(0xFF121520)         // Modern cam-koyu kart zemini
    val CardHighlight = Color(0xFF181C2B)    // Seçili/vurgulu kart zemini
    val BorderDark = Color(0xFF23283B)       // İnce metalik çerçeve
    val BorderGlow = Color(0xFF3D3466)       // Hafif mor parıltılı kenarlık

    // PRISM İMZA RENKLERİ (Prizmadan Kırılan Işık Spektrumu)
    val PrimaryPurple = Color(0xFF9D4EDD)    // Canlı Neon Mor
    val ButtonPurple = Color(0xFF7B2CBF)     // Derin Elektrik Moru
    val AccentCyan = Color(0xFF00F0FF)       // Siber Camgöbeği (Cyan)
    val AccentPink = Color(0xFFFF2A85)       // Neon Magenta / Pembe
    val AccentGreen = Color(0xFF00E676)      // Canlı Zümrüt Yeşili

    // METİN RENKLERİ
    val TextPrimary = Color(0xFFF8F9FA)      // Göz yormayan saf beyaz
    val TextMuted = Color(0xFF949AB1)        // Yumuşak gümüş-gri alt metin
    val TextDim = Color(0xFF5C6278)          // Silik ipucu metinleri

    // HAZIR GRADYAN FIRÇALARI (Buton, Başlık ve Kart Çerçeveleri İçin)
    val PrismGradient = Brush.linearGradient(
        colors = listOf(PrimaryPurple, AccentPink, AccentCyan),
        start = Offset(0f, 0f),
        end = Offset(1000f, 1000f)
    )

    val ButtonGradient = Brush.horizontalGradient(
        colors = listOf(Color(0xFF7B2CBF), Color(0xFF9D4EDD), Color(0xFFC77DFF))
    )

    val CardBorderGradient = Brush.linearGradient(
        colors = listOf(
            AccentCyan.copy(alpha = 0.5f),
            PrimaryPurple.copy(alpha = 0.3f),
            AccentPink.copy(alpha = 0.4f)
        )
    )

    val BgRadialGlow = Brush.radialGradient(
        colors = listOf(
            Color(0xFF1B1236).copy(alpha = 0.65f),
            BgDark
        ),
        radius = 950f
    )

    // ÖZEL TİPOGRAFİ (Harf Aralıkları ve Okunabilirlik Optimize Edildi)
    val AppTypography = Typography(
        headlineLarge = TextStyle(
            fontWeight = FontWeight.ExtraBold,
            fontSize = 30.sp,
            letterSpacing = 0.8.sp,
            color = TextPrimary
        ),
        titleLarge = TextStyle(
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            letterSpacing = 0.4.sp,
            color = TextPrimary
        ),
        titleMedium = TextStyle(
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            letterSpacing = 0.2.sp,
            color = TextPrimary
        ),
        bodyMedium = TextStyle(
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = TextMuted
        ),
        labelSmall = TextStyle(
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 1.sp
        )
    )

    // MATERIAL 3 RENK ŞEMASI
    val ColorScheme = darkColorScheme(
        primary = PrimaryPurple,
        secondary = AccentCyan,
        tertiary = AccentPink,
        background = BgDark,
        surface = CardDark,
        surfaceVariant = CardHighlight,
        outline = BorderDark,
        onPrimary = Color.White,
        onSecondary = BgDark,
        onBackground = TextPrimary,
        onSurface = TextPrimary,
        onSurfaceVariant = TextMuted
    )
}
