package com.kajkhujibd.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.kajkhujibd.shared.i18n.AppLanguage

private val KajKhujiLightColorScheme = lightColorScheme(
    primary = BengalEmerald,
    onPrimary = Color.White,
    primaryContainer = BengalEmeraldContainer,
    onPrimaryContainer = OnBengalEmeraldContainer,
    secondary = TerracottaGold,
    onSecondary = Color.White,
    secondaryContainer = TerracottaGoldContainer,
    onSecondaryContainer = OnTerracottaGoldContainer,
    tertiary = DeepTealSlate,
    onTertiary = Color.White,
    tertiaryContainer = DeepTealContainer,
    onTertiaryContainer = OnDeepTealContainer,
    error = ScamCrimson,
    onError = Color.White,
    errorContainer = ScamCrimsonContainer,
    onErrorContainer = Color(0xFF410002),
    background = PaperIvory,
    onBackground = SlateInk,
    surface = CardWhite,
    onSurface = SlateInk,
    surfaceVariant = SubtleSageSurface,
    onSurfaceVariant = SlateMuted,
    outline = BorderSoft,
    outlineVariant = Color(0xFFE2EBE7)
)

private val KajKhujiDarkColorScheme = darkColorScheme(
    primary = BengalEmeraldLight,
    onPrimary = Color(0xFF003828),
    primaryContainer = BengalEmeraldDark,
    onPrimaryContainer = BengalEmeraldContainer,
    secondary = TerracottaGoldLight,
    onSecondary = Color(0xFF4E2000),
    secondaryContainer = Color(0xFF6B3208),
    onSecondaryContainer = TerracottaGoldContainer,
    tertiary = Color(0xFF7CD0EC),
    onTertiary = Color(0xFF003544),
    tertiaryContainer = DeepTealSlate,
    onTertiaryContainer = DeepTealContainer,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = ScamCrimsonContainer,
    background = NightForest,
    onBackground = NightTextPrimary,
    surface = NightForestCard,
    onSurface = NightTextPrimary,
    surfaceVariant = NightForestElevated,
    onSurfaceVariant = NightTextMuted,
    outline = NightBorder,
    outlineVariant = Color(0xFF1F2E29)
)

val KajKhujiShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KajKhujiTheme(
    language: AppLanguage = AppLanguage.EN,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) KajKhujiDarkColorScheme else KajKhujiLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = kajKhujiTypography(language),
        shapes = KajKhujiShapes,
        content = content
    )
}
