package com.example.vinylplayer

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.State
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.URL
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sign
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeJoin
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.media.AudioFormat
import android.media.AudioTrack
import android.webkit.WebResourceRequest
import android.widget.RemoteViews
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.graphics.luminance
import kotlin.math.exp

// Ящик с альбомами: листайте вверх-вниз, конверты наклоняются и «перебираются»
@Composable
fun Crate(
    albums: List<Album>, currentAlbumId: String?, isPlaying: Boolean, version: Int,
    onPlay: (Int) -> Unit, modifier: Modifier = Modifier
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val n = albums.size
    val pos = remember { Animatable(0f) }
    var dragging by remember { mutableStateOf(false) }
    var first by remember { mutableStateOf(true) }
    var dragPos by remember { mutableFloatStateOf(0f) }
    var lastDy by remember { mutableFloatStateOf(0f) }
    val dragPx = with(LocalDensity.current) { 120.dp.toPx() }
    val snapSpec = spring<Float>(dampingRatio = 0.72f, stiffness = 220f)

    LaunchedEffect(n) { pos.updateBounds(0f, (n - 1).coerceAtLeast(0).toFloat()) }
    LaunchedEffect(Unit) {
        var prev = -1
        snapshotFlow { pos.value.roundToInt() }.collect { v ->
            if (prev != -1 && v != prev) UiSounds.rustle()
            prev = v
        }
    }
    LaunchedEffect(currentAlbumId, n) {
        val idx = albums.indexOfFirst { it.id == currentAlbumId }
        if (idx >= 0) {
            if (first) pos.snapTo(idx.toFloat())
            else if (!dragging && abs(pos.value - idx) > 0.01f) pos.animateTo(idx.toFloat(), snapSpec)
        }
        first = false
    }

    BoxWithConstraints(modifier) {
        val side = minOf(minOf(maxWidth - 72.dp, 270.dp), maxHeight - 290.dp).coerceAtLeast(150.dp)
        val last = (n - 1).coerceAtLeast(0)
        val base by remember(n) { derivedStateOf { floor(pos.value).toInt().coerceIn(0, last) } }
        val center by remember(n) { derivedStateOf { pos.value.roundToInt().coerceIn(0, last) } }

        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                Modifier.fillMaxWidth().height(side + 156.dp)
                    .pointerInput(n) {
                        detectVerticalDragGestures(
                            onDragStart = {
                                dragging = true
                                dragPos = pos.value
                                lastDy = 0f
                            },
                            onDragEnd = {
                                val extra = if (abs(lastDy) > 14f) -sign(lastDy) * 0.6f else 0f
                                val target = (dragPos + extra).roundToInt().coerceIn(0, last)
                                dragging = false
                                scope.launch { pos.animateTo(target.toFloat(), snapSpec) }
                            },
                            onDragCancel = {
                                dragging = false
                                scope.launch { pos.animateTo(pos.value.roundToInt().toFloat(), snapSpec) }
                            },
                            onVerticalDrag = { change, dy ->
                                change.consume()
                                lastDy = dy
                                dragPos = (dragPos - dy / dragPx).coerceIn(0f, last.toFloat())
                                scope.launch { pos.snapTo(dragPos) }
                            }
                        )
                    },
                contentAlignment = Alignment.BottomCenter
            ) {
                // боковины ящика
                Box(
                    Modifier.align(Alignment.BottomCenter).offset(x = -(side / 2 + 15.dp))
                        .width(14.dp).height(side * 0.7f)
                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                        .background(Brush.horizontalGradient(listOf(WoodLight, WoodDark)))
                )
                Box(
                    Modifier.align(Alignment.BottomCenter).offset(x = side / 2 + 15.dp)
                        .width(14.dp).height(side * 0.7f)
                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                        .background(Brush.horizontalGradient(listOf(WoodDark, WoodLight)))
                )
                val hi = minOf(base + 5, last)
                for (i in hi downTo base) {
                    val a = albums.getOrNull(i) ?: continue
                    key(i) {
                        CrateSleeve(
                            label = "${a.title} · ${a.artist}",
                            file = albumCoverFile(ctx, a.id), version = version,
                            isCur = a.id == currentAlbumId, isPlaying = isPlaying,
                            side = side, rel = { i - pos.value }
                        ) {
                            if (i == center) onPlay(i)
                            else scope.launch { pos.animateTo(i.toFloat(), snapSpec) }
                        }
                    }
                }
                CrateFront(Modifier.align(Alignment.BottomCenter), side + 44.dp, side * 0.3f)
            }

            Spacer(Modifier.height(14.dp))
            AnimatedContent(targetState = center, label = "crateInfo") { idx ->
                val a = albums.getOrNull(idx)
                PriceTag(
                    a?.title ?: "",
                    if (a != null) "${a.artist} · треков: ${a.tracks.size}" else "",
                    18.sp
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "Перебирайте пластинки в ящике, нажмите на любую, чтобы послушать альбом",
                color = Color(0x88B0B0BA), fontSize = 11.sp, textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp)
            )
        }
    }
}

@Composable
fun CrateSleeve(
    label: String, file: File, version: Int, isCur: Boolean, isPlaying: Boolean,
    side: Dp, rel: () -> Float, onClick: () -> Unit
) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        Modifier.size(side)
            .graphicsLayer {
                val r = rel()
                cameraDistance = 16f * density
                if (r >= 0f) {
                    // конверты в ящике: стоят «стопкой», видны верхние края
                    translationY = -r * 34.dp.toPx()
                    val sc = (1f - 0.045f * r).coerceAtLeast(0.6f)
                    scaleX = sc
                    scaleY = sc
                    alpha = (1f - (r - 3.6f).coerceAtLeast(0f) * 1.5f).coerceIn(0f, 1f)
                } else {
                    // перебранный конверт: наклоняется на зрителя и падает вниз
                    val f = -r
                    transformOrigin = TransformOrigin(0.5f, 1f)
                    rotationX = -62f * f.coerceAtMost(1f)
                    translationY = f * side.toPx() * 0.5f
                    val sc = 1f + 0.05f * f.coerceAtMost(1f)
                    scaleX = sc
                    scaleY = sc
                    alpha = (1f - f).coerceIn(0f, 1f)
                }
            }
            .shadow(10.dp, shape)
            .clip(shape)
            .then(if (isCur) Modifier.border(2.dp, Accent, shape) else Modifier)
            .clickable(onClick = onClick)
    ) {
        CoverImage(file, version, Modifier.fillMaxSize())
        Box(
            Modifier.fillMaxSize().drawBehind {
                val r = rel().coerceAtLeast(0f)
                drawRect(Color.Black.copy(alpha = (r * 0.14f).coerceAtMost(0.6f)))
            }
        )
        Box(
            Modifier.fillMaxWidth().height(30.dp)
                .background(Brush.verticalGradient(listOf(Color(0xCC000000), Color.Transparent)))
        )
        Text(
            label,
            color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                .fillMaxWidth(if (isCur) 0.8f else 1f)
        )
        if (isCur) {
            Box(Modifier.align(Alignment.TopEnd).padding(10.dp)) { EqBars(isPlaying, Accent) }
        }
    }
}
