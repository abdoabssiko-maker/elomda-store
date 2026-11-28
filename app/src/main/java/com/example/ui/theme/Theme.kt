package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val ElOmdaColorScheme = lightColorScheme(
    primary = BrandPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFDECE4),
    onPrimaryContainer = BrandPrimaryDark,
    secondary = BrandSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE5F0EC),
    onSecondaryContainer = BrandSecondary,
    tertiary = WarningAmber,
    onTertiary = Color.White,
    background = BrandBackground,
    onBackground = BrandTextDark,
    surface = BrandBackground,
    onSurface = BrandTextDark,
    surfaceVariant = BrandSurfaceWarm,
    onSurfaceVariant = Stone600,
    outline = Stone200,
    outlineVariant = Stone100,
    error = OfferRed,
    onError = Color.White
)

private val ElOmdaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ElOmdaTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = ElOmdaColorScheme,
            typography = StoreTypography,
            shapes = ElOmdaShapes,
            content = content
        )
    }
}
