package me.zhanghai.android.files.instinct.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Immutable
data class ColoresAppleFiles(
    val fondo: Color,
    val superficie: Color,
    val barraLateral: Color,
    val separador: Color,
    val textoPrincipal: Color,
    val textoSecundario: Color,
    val acento: Color,
    val peligro: Color,
    val seleccion: Color
)

@Immutable
data class TipografiaAppleFiles(
    val tituloPantalla: TextStyle,
    val cabeceraSeccion: TextStyle,
    val filaTitulo: TextStyle,
    val filaDetalle: TextStyle,
    val accion: TextStyle
)

@Immutable
data class GeometriaAppleFiles(
    val radioTarjeta: Dp,
    val radioCampo: Dp,
    val radioHoja: Dp,
    val altoFilaLista: Dp,
    val espacioHorizontal: Dp
)

object EstilosExplorar {
    val Claro = ColoresAppleFiles(
        fondo = Color(0xFFFFFFFF),
        superficie = Color(0xFFF2F2F7),
        barraLateral = Color(0xFFF7F7FA),
        separador = Color(0xFFE5E5EA),
        textoPrincipal = Color(0xFF000000),
        textoSecundario = Color(0xFF6E6E73),
        acento = Color(0xFF007AFF),
        peligro = Color(0xFFFF3B30),
        seleccion = Color(0x1A007AFF)
    )

    val Oscuro = ColoresAppleFiles(
        fondo = Color(0xFF000000),
        superficie = Color(0xFF1C1C1E),
        barraLateral = Color(0xFF121214),
        separador = Color(0xFF2C2C2E),
        textoPrincipal = Color(0xFFFFFFFF),
        textoSecundario = Color(0xFF98989F),
        acento = Color(0xFF0A84FF),
        peligro = Color(0xFFFF453A),
        seleccion = Color(0x260A84FF)
    )

    val Tipografia = TipografiaAppleFiles(
        tituloPantalla = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            lineHeight = 24.sp
        ),
        cabeceraSeccion = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            lineHeight = 16.sp
        ),
        filaTitulo = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 20.sp
        ),
        filaDetalle = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp
        ),
        accion = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            lineHeight = 20.sp
        )
    )

    val Geometria = GeometriaAppleFiles(
        radioTarjeta = 12.dp,
        radioCampo = 10.dp,
        radioHoja = 16.dp,
        altoFilaLista = 56.dp,
        espacioHorizontal = 16.dp
    )

    val FormaFila = RoundedCornerShape(10.dp)
    val FormaCampo = RoundedCornerShape(10.dp)
    val FormaHoja = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
}
