package com.example.fleetmanager.presentation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.rememberTransformableState // Si decides usar el estado transformable
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties


@Composable
fun FullImageDialog(imagePath: String, onDismiss: () -> Unit) {
    var isTouching by remember { mutableStateOf(false) }

    // 2. Estados numéricos crudos para los gestos activos
    var rawScale by remember { mutableFloatStateOf(1f) }
    var rawOffsetX by remember { mutableFloatStateOf(0f) }
    var rawOffsetY by remember { mutableFloatStateOf(0f) }

    val animatedScale by animateFloatAsState(
        targetValue = if (isTouching) rawScale else 1f,
        animationSpec = tween(if (isTouching) 0 else 250),
        label = "scale"
    )
    val animatedOffsetX by animateFloatAsState(
        targetValue = if (isTouching) rawOffsetX else 0f,
        animationSpec = tween(if (isTouching) 0 else 250),
        label = "offsetX"
    )
    val animatedOffsetY by animateFloatAsState(
        targetValue = if (isTouching) rawOffsetY else 0f,
        animationSpec = tween(if (isTouching) 0 else 250),
        label = "offsetY"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false // Ocupa toda la pantalla eliminando contenedores/márgenes negros por defecto
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        isTouching = true
                        rawScale = (rawScale * zoom).coerceIn(1f, 4f)
                        rawOffsetX += pan.x * rawScale
                        rawOffsetY += pan.y * rawScale
                    }
                }
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            val noDedosPresionados = event.changes.all { !it.pressed }
                            if (noDedosPresionados) {
                                isTouching = false
                                // Reiniciamos los valores base para la próxima vez que se toque
                                rawScale = 1f
                                rawOffsetX = 0f
                                rawOffsetY = 0f
                            }
                        }
                    }
                }
        ){
            val file = ImageManager.loadBitmapFromPath(imagePath)
            if (file != null) {
                AsyncImage(
                    model = file,
                    contentDescription = "Pantalla completa",
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            scaleX = animatedScale,
                            scaleY = animatedScale,
                            translationX = animatedOffsetX,
                            translationY = animatedOffsetY
                        )
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color.White)
            }
        }
    }
}