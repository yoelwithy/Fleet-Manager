package com.example.fleetmanager.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ImageNotSupported
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable
fun SelectorFotos(
    fotosRutas: List<String>,
    onAddFoto: () -> Unit,
    onRemoveFoto: (String) -> Unit,
    onMoveFoto: (Int, Int) -> Unit,
    onFotoClick: (String) -> Unit = {},
    isEditing: Boolean
) {
    if (fotosRutas.isEmpty() && !isEditing) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
            contentAlignment = Alignment.Center
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ImageNotSupported,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "No hay fotos para mostrar",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        // Si hay fotos o estamos editando, renderizamos el carrusel normal
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
        ) {
            itemsIndexed(fotosRutas) { index, path ->
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.LightGray)
                ) {
                    val file = ImageManager.loadBitmapFromPath(path)
                    file?.let {
                        AsyncImage(
                            model = it,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable { onFotoClick(path) },
                            contentScale = ContentScale.Crop
                        )
                    }

                    //LAS FLECHAS PARA MOVER: Solo si isEditing es true
                    if (isEditing) {
                        Row(modifier = Modifier.align(Alignment.BottomCenter)) {
                            if (index > 0) {
                                IconButton(onClick = { onMoveFoto(index, index - 1) }) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Mover atrás",
                                        tint = Color.White
                                    )
                                }
                            }
                            if (index < fotosRutas.size - 1) {
                                IconButton(onClick = { onMoveFoto(index, index + 1) }) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "Mover adelante",
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }

                    //EL BOTÓN "X" PARA BORRAR: Solo si isEditing es true
                    if (isEditing) {
                        IconButton(
                            onClick = { onRemoveFoto(path) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(24.dp)
                                .background(Color.Black.copy(0.5f), RoundedCornerShape(12.dp))
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Eliminar",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                }
            }

            //EL BOTÓN "+"
            if (isEditing && fotosRutas.size < 3) {
                item {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.LightGray.copy(0.3f))
                            .clickable { onAddFoto() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Agregar foto",
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
            }
        }
    }
}

fun <T> List<T>.move(from: Int, to: Int): List<T> {
    val result = this.toMutableList()
    val element = result.removeAt(from)
    result.add(to.coerceIn(0, result.size), element)
    return result
}