package me.zhanghai.android.files.instinct.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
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
    val tituloGrande: TextStyle,
    val tituloPantalla: TextStyle,
    val cabeceraSeccion: TextStyle,
    val filaTitulo: TextStyle,
    val filaDetalle: TextStyle,
    val celdaNombre: TextStyle,
    val celdaDetalle: TextStyle,
    val accion: TextStyle
)

@Immutable
data class GeometriaAppleFiles(
    val margenLateral: Dp,
    val separacionCuadricula: Dp,
    val altoFilaUbicacion: Dp,
    val altoFilaLista: Dp,
    val tamanoMiniaturaLista: Dp,
    val tamanoMiniaturaCuadricula: Dp,
    val altoBuscador: Dp,
    val espacioHorizontal: Dp,
    val radioTarjeta: Dp,
    val radioCampo: Dp,
    val radioHoja: Dp
)

object MetricasAppleFiles {
    val margenLateral: Dp = 16.dp
    val separacionCuadricula: Dp = 12.dp
    val altoFilaUbicacion: Dp = 48.dp
    val altoFilaLista: Dp = 56.dp
    val tamanoMiniaturaLista: Dp = 44.dp
    val tamanoMiniaturaCuadricula: Dp = 68.dp
    val altoBuscador: Dp = 38.dp
    val tamanoIconoMiniatura: TextUnit = 24.sp
}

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
        tituloGrande = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = 34.sp,
            lineHeight = 40.sp,
            letterSpacing = (-0.4).sp
        ),
        tituloPantalla = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 17.sp,
            lineHeight = 22.sp,
            letterSpacing = (-0.2).sp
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
            lineHeight = 15.sp
        ),
        celdaNombre = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 15.sp
        ),
        celdaDetalle = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 11.sp,
            lineHeight = 14.sp
        ),
        accion = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            lineHeight = 20.sp
        )
    )

    val Geometria = GeometriaAppleFiles(
        margenLateral = MetricasAppleFiles.margenLateral,
        separacionCuadricula = MetricasAppleFiles.separacionCuadricula,
        altoFilaUbicacion = MetricasAppleFiles.altoFilaUbicacion,
        altoFilaLista = MetricasAppleFiles.altoFilaLista,
        tamanoMiniaturaLista = MetricasAppleFiles.tamanoMiniaturaLista,
        tamanoMiniaturaCuadricula = MetricasAppleFiles.tamanoMiniaturaCuadricula,
        altoBuscador = MetricasAppleFiles.altoBuscador,
        espacioHorizontal = MetricasAppleFiles.margenLateral,
        radioTarjeta = 14.dp,
        radioCampo = 12.dp,
        radioHoja = 16.dp
    )

    val FormaFila = RoundedCornerShape(10.dp)
    val FormaCampo = RoundedCornerShape(12.dp)
    val FormaHoja = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
}
