package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val TeluguSerifFontFamily = FontFamily(
  Font(R.font.noto_serif_telugu, FontWeight.Normal),
  Font(R.font.noto_serif_telugu, FontWeight.Medium),
  Font(R.font.noto_serif_telugu, FontWeight.SemiBold),
  Font(R.font.noto_serif_telugu, FontWeight.Bold),
)

val TeluguSansFontFamily = FontFamily(
  Font(R.font.noto_sans_telugu, FontWeight.Normal),
  Font(R.font.noto_sans_telugu, FontWeight.Medium),
  Font(R.font.noto_sans_telugu, FontWeight.SemiBold),
  Font(R.font.noto_sans_telugu, FontWeight.Bold),
)

val LoraFontFamily = FontFamily(
  Font(R.font.lora, FontWeight.Normal),
  Font(R.font.lora, FontWeight.SemiBold),
  Font(R.font.lora, FontWeight.Bold),
)

val PlusJakartaSansFamily = FontFamily(
  Font(R.font.plus_jakarta_sans, FontWeight.Normal),
  Font(R.font.plus_jakarta_sans, FontWeight.Medium),
  Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
  Font(R.font.plus_jakarta_sans, FontWeight.Bold),
)

val TeluguBibleTypography = Typography(
  displaySmall = TextStyle(
    fontFamily = TeluguSerifFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 28.sp,
    lineHeight = 38.sp,
  ),
  headlineMedium = TextStyle(
    fontFamily = TeluguSerifFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 24.sp,
    lineHeight = 34.sp,
  ),
  headlineSmall = TextStyle(
    fontFamily = TeluguSerifFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 20.sp,
    lineHeight = 30.sp,
  ),
  titleLarge = TextStyle(
    fontFamily = TeluguSansFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 19.sp,
    lineHeight = 27.sp,
  ),
  titleMedium = TextStyle(
    fontFamily = TeluguSansFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 16.sp,
    lineHeight = 24.sp,
  ),
  titleSmall = TextStyle(
    fontFamily = TeluguSansFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 14.sp,
    lineHeight = 20.sp,
  ),
  bodyLarge = TextStyle(
    fontFamily = TeluguSerifFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 16.sp,
    lineHeight = 28.sp,
  ),
  bodyMedium = TextStyle(
    fontFamily = TeluguSansFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 14.sp,
    lineHeight = 22.sp,
  ),
  bodySmall = TextStyle(
    fontFamily = TeluguSansFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 12.sp,
    lineHeight = 18.sp,
  ),
  labelLarge = TextStyle(
    fontFamily = TeluguSansFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 14.sp,
    lineHeight = 20.sp,
  ),
  labelMedium = TextStyle(
    fontFamily = TeluguSansFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 12.sp,
    lineHeight = 16.sp,
  ),
  labelSmall = TextStyle(
    fontFamily = PlusJakartaSansFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 11.sp,
    lineHeight = 14.sp,
  ),
)
