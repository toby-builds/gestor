package me.zhanghai.android.files.instinct.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.zhanghai.android.files.instinct.PapeleraDatos

/**
 * Recientemente eliminados, como en el Archivos de Apple: lo que se borro, cuanto le queda
 * antes de irse de verdad, y las acciones de recuperar y vaciar.
 */
@Composable
fun PapeleraScreen(
    elementos: List<PapeleraDatos.Elemento>,
    onVolver: () -> Unit,
    onRecuperar: (PapeleraDatos.Elemento) -> Unit,
    onRecuperarTodo: () -> Unit,
    onVaciar: () -> Unit,
    modifier: Modifier = Modifier,
    colores: ColoresAppleFiles = if (isSystemInDarkTheme()) EstilosExplorar.Oscuro else EstilosExplorar.Claro
) {
    Column(modifier = modifier.fillMaxSize().background(colores.fondo)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicText(
                text = "‹ Atras",
                style = TextStyle(fontSize = 16.sp, color = colores.acento),
                modifier = Modifier.clickable { onVolver() }.padding(4.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            BasicText(
                text = "Recientemente eliminados",
                style = TextStyle(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colores.textoPrincipal
                ),
                modifier = Modifier.weight(1f)
            )
        }

        if (elementos.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                BasicText(
                    text = "No hay elementos",
                    style = TextStyle(fontSize = 15.sp, color = colores.textoSecundario)
                )
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(elementos) { elemento ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onRecuperar(elemento) }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(colores.superficie),
                            contentAlignment = Alignment.Center
                        ) {
                            BasicText(
                                text = if (elemento.esCarpeta) "📁" else "📄",
                                style = TextStyle(fontSize = 16.sp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            BasicText(
                                text = elemento.nombre,
                                style = TextStyle(fontSize = 16.sp, color = colores.textoPrincipal),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            BasicText(
                                text = if (elemento.diasParaPurga <= 0) {
                                    "se borra hoy"
                                } else {
                                    "se borra en " + elemento.diasParaPurga + " dias"
                                },
                                style = TextStyle(fontSize = 12.sp, color = colores.textoSecundario)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        BasicText(
                            text = android.text.format.Formatter.formatShortFileSize(
                                androidx.compose.ui.platform.LocalContext.current, elemento.bytes
                            ),
                            style = TextStyle(fontSize = 13.sp, color = colores.textoSecundario)
                        )
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colores.superficie)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BasicText(
                    text = "Recuperar todo",
                    style = TextStyle(fontSize = 15.sp, color = colores.acento),
                    modifier = Modifier.clickable { onRecuperarTodo() }.padding(4.dp)
                )
                BasicText(
                    text = "Eliminar todo",
                    style = TextStyle(fontSize = 15.sp, color = colores.peligro),
                    modifier = Modifier.clickable { onVaciar() }.padding(4.dp)
                )
            }
        }
    }
}
