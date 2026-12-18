package com.flivo.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.flivo.core.designsystem.R

val PoppinsFontFamily = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold)
)

fun poppins(
    size: TextUnit,
    weight: FontWeight = FontWeight.Normal
): TextStyle = TextStyle(
    fontFamily = PoppinsFontFamily,
    fontWeight = weight,
    fontSize = size
)

val FlivoTypography = Typography(
    headlineLarge = poppins(26.sp, FontWeight.Bold),
    headlineMedium = poppins(22.sp, FontWeight.Bold),
    titleLarge = poppins(18.sp, FontWeight.SemiBold),
    titleMedium = poppins(16.sp, FontWeight.SemiBold),
    bodyLarge = poppins(15.sp, FontWeight.Normal),
    bodyMedium = poppins(14.sp, FontWeight.Normal),
    bodySmall = poppins(12.sp, FontWeight.Normal),
    labelMedium = poppins(12.sp, FontWeight.Medium)
)
