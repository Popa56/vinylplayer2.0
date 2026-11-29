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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.Job

@Composable
fun rememberSpin(
    playing: Boolean,
    periodMs: Int,
    coast: Boolean = true,
    reverse: Boolean = false
): Animatable<Float, AnimationVector1D> {
    val a = remember { Animatable(0f) }
    LaunchedEffect(playing, periodMs, reverse) {
        if (playing) {
            while (true) {
                val s = a.value % 360f
                a.snapTo(s)
                a.animateTo(if (reverse) s - 360f else s + 360f, tween(periodMs, easing = LinearEasing))
            }
        } else if (coast && a.value != 0f) {
            a.animateTo(a.value + (if (reverse) -40f else 40f), tween(900, easing = FastOutSlowInEasing))
        }
    }
    return a
}

// Пластинка: чёрный винил с канавками и цветной этикеткой
@Composable
fun Vinyl(
    labelColor: Color,
    angle: () -> Float,
    diameter: Dp,
    modifier: Modifier = Modifier,
    labelText: String? = null,
    gaps: List<Float> = emptyList(),
    discColor: Color = Color(0xFF0E0E10)
) {
    Box(modifier.size(diameter)) {
        Box(Modifier.fillMaxSize().graphicsLayer { rotationZ = angle() }) {
            Canvas(Modifier.fillMaxSize()) {
                val r = this.size.minDimension / 2f
                val light = discColor.luminance() > 0.5f
                drawCircle(discColor)
                for (i in 0..14) {
                    drawCircle(
                        (if (light) Color.Black else Color.White).copy(
                            alpha = if (i % 3 == 0) (if (light) 0.16f else 0.08f) else (if (light) 0.09f else 0.035f)
                        ),
                        radius = r * (0.42f + i * 0.036f),
                        style = Stroke(1.2f)
                    )
                }
                // промежутки между треками альбома
                val rOut = r * 0.946f
                val rIn = r * 0.40f
                for (g in gaps) {
                    val rr = rOut - g * (rOut - rIn)
                    drawCircle(Color(0xFF040405), radius = rr, style = Stroke(4f))
                    drawCircle(Color.White.copy(alpha = 0.10f), radius = rr + 3f, style = Stroke(1f))
                }
            }
            Box(
                Modifier.size(diameter * 0.36f).align(Alignment.Center).clip(CircleShape)
                    .background(
                        Brush.radialGradient(listOf(lerp(labelColor, Color.White, 0.2f), labelColor))
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (labelText != null) {
                    Text(
                        labelText, color = Color.Black.copy(alpha = 0.55f),
                        fontSize = (diameter.value * 0.045f).sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.offset(y = -(diameter * 0.07f))
                    )
                }
            }
            Box(
                Modifier.size(diameter * 0.045f).align(Alignment.Center)
                    .clip(CircleShape).background(Color(0xFF0E0E10))
            )
        }
        Canvas(Modifier.fillMaxSize()) {
            val r = this.size.minDimension / 2f
            drawCircle(
                brush = Brush.sweepGradient(
                    listOf(
                        Color.Transparent, Color.White.copy(alpha = 0.10f), Color.Transparent,
                        Color.Transparent, Color.White.copy(alpha = 0.10f), Color.Transparent
                    ),
                    center = center
                ),
                radius = r
            )
            drawCircle(Color.White.copy(alpha = 0.12f), radius = r - 1f, style = Stroke(2f))
        }
    }
}

@Composable
fun Tonearm(angle: State<Float>) {
    Canvas(Modifier.fillMaxSize()) {
        val k = this.size.width / 320f
        val pivot = Offset(305f * k, 8f * k)
        drawCircle(Color(0xFF3A3A40), 14f * k, pivot)
        rotate(angle.value, pivot) {
            drawLine(
                Color(0xFFCFCFD6), pivot, Offset(pivot.x, pivot.y + 137f * k),
                strokeWidth = 5f * k, cap = StrokeCap.Round
            )
            drawRoundRect(
                Accent, Offset(pivot.x - 9f * k, pivot.y + 128f * k),
                Size(18f * k, 32f * k), CornerRadius(5f * k)
            )
        }
        drawCircle(Color(0xFF55555C), 6f * k, pivot)
    }
}

// Сцена: конверт поднимается из ящика, пластинка выезжает из конверта.
// Пластинку можно крутить пальцем (перемотка), а иглу — переставлять (поставить/снять).
@Composable
fun SleeveStage(
    track: Track, file: File, version: Int,
    isPlaying: Boolean, waiting: Boolean, reversing: Boolean,
    position: Long, duration: Long, albumDurs: List<Long>, trackIdx: Int,
    labelColor: Color, discColor: Color, manual: Boolean,
    onPulled: () -> Unit, onRecordOut: (Boolean) -> Unit, onScratch: (Long) -> Unit,
    onNeedleLift: () -> Unit, onNeedleDrop: (Int, Long) -> Unit
) {
    val scope = rememberCoroutineScope()
    BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val s = minOf(1f, maxWidth / 320.dp, (maxHeight - 430.dp) / 290.dp).coerceAtLeast(0.55f)
        // анимация достаётся заново только при смене альбома, а не трека
        val aid = track.albumId
        val lift = remember(aid) { Animatable(0f) }
        val pull = remember(aid) { Animatable(0f) }
        val crate = remember(aid) { Animatable(0f) }
        val pulled by remember(aid) { derivedStateOf { pull.value >= 1f } }
        var scratching by remember { mutableStateOf(false) }
        var scratch by remember { mutableFloatStateOf(0f) }
        var dragAngle by remember { mutableStateOf<Float?>(null) }

        // автоматический режим: конверт, пластинка, игла и музыка — сами.
        // ручной режим: пластинку достаёт и иглу опускает сам пользователь.
        LaunchedEffect(aid, manual) {
            UiSounds.rustle()
            delay(150)
            lift.animateTo(1f, tween(800, easing = FastOutSlowInEasing))
            launch { crate.animateTo(1f, tween(550, easing = FastOutSlowInEasing)) }
            if (manual) {
                if (pull.value < 0.12f) pull.animateTo(0.12f, tween(450, easing = FastOutSlowInEasing))
            } else {
                pull.animateTo(1f, tween(950, easing = FastOutSlowInEasing))
                delay(650)
                onPulled()
            }
        }
        LaunchedEffect(pulled) {
            onRecordOut(pulled)
            if (pulled) UiSounds.click()
        }

        // положение иглы: по умолчанию следует за прогрессом трека (внешняя канавка → внутренняя)
        val durs = albumDurs.mapIndexed { i, d -> if (i == trackIdx && duration > 0L) duration else d }
        val totalMs = durs.sum().coerceAtLeast(1L)
        val beforeMs = durs.take(trackIdx).sum()
        val progress = ((beforeMs + position).toFloat() / totalMs).coerceIn(0f, 1f)
        val groove = 10.5f + progress * 21.5f
        val gaps = remember(durs) {
            var acc = 0L
            durs.dropLast(1).map {
                acc += it
                acc.toFloat() / totalMs
            }
        }
        val armDown = pulled && (isPlaying || waiting || reversing)
        val target = dragAngle ?: if (armDown) groove else 0f
        val armAngle = animateFloatAsState(
            target,
            if (dragAngle != null) snap<Float>() else tween<Float>(600, easing = FastOutSlowInEasing),
            label = "arm"
        )

        // Needle HUD: ретро-LCD панель над иглой, пока её двигают.
        // Обработчики и длительности берутся «свежие» (rememberUpdatedState), чтобы жест не держал устаревшие значения.
        val dursNow = rememberUpdatedState(durs)
        val liftCb = rememberUpdatedState(onNeedleLift)
        val dropCb = rememberUpdatedState(onNeedleDrop)
        var hudShown by remember { mutableStateOf(false) }
        var hudAngle by remember { mutableFloatStateOf(0f) }
        val hideJob = remember { arrayOfNulls<Job>(1) }
        val hudAlpha by animateFloatAsState(
            if (hudShown) 1f else 0f,
            tween(if (hudShown) 120 else 450), label = "hudAlpha"
        )
        // положение панели плавно догоняет иглу
        val hudPos by animateFloatAsState(
            hudAngle, spring(dampingRatio = 0.85f, stiffness = 450f), label = "hudPos"
        )

        val spinning = (isPlaying || reversing) && pulled && !scratching && dragAngle == null
        val spin = rememberSpin(
            spinning, if (reversing) 2000 else 6000,
            coast = !scratching, reverse = reversing
        )
        val shape = RoundedCornerShape(6.dp)
        var dragPull by remember { mutableFloatStateOf(0f) }
        val pullPx = with(LocalDensity.current) { (100.dp * s).toPx() }

        Box(
            Modifier.size(320.dp * s, 290.dp * s)
                .pointerInput(Unit) {
                    // перетаскивание иглы (перехватываем раньше дочерних элементов, только рядом с рычагом)
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        if (!pulled) return@awaitEachGesture
                        val k = size.width / 320f
                        val px0 = 305f * k
                        val py0 = 8f * k
                        val a0 = armAngle.value * 0.017453292f
                        val vx = -137f * k * sin(a0)
                        val vy = 137f * k * cos(a0)
                        val wx = down.position.x - px0
                        val wy = down.position.y - py0
                        val tt = ((wx * vx + wy * vy) / (vx * vx + vy * vy)).coerceIn(0f, 1f)
                        val dist = hypot(wx - tt * vx, wy - tt * vy)
                        if (dist > 40.dp.toPx()) return@awaitEachGesture
                        down.consume()
                        liftCb.value()
                        hideJob[0]?.cancel()
                        hudShown = true
                        hudAngle = armAngle.value
                        dragAngle = armAngle.value
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val ch = event.changes.firstOrNull() ?: break
                            if (!ch.pressed) break
                            val a = (atan2(px0 - ch.position.x, ch.position.y - py0) * 57.29578f)
                                .coerceIn(0f, 34f)
                            dragAngle = a
                            hudAngle = a
                            ch.consume()
                        }
                        val a = dragAngle ?: 0f
                        hudAngle = a
                        if (a >= 8f) {
                            // воспроизведение переходит на выбранное место только после отпускания
                            val tg = needleTarget(a, dursNow.value)
                            if (tg.onRecord) dropCb.value(tg.trackIdx, tg.offsetMs)
                            scope.launch {
                                delay(450)
                                dragAngle = null
                            }
                        } else {
                            dragAngle = null
                        }
                        // панель остаётся на 1,5 с и плавно гаснет
                        hideJob[0]?.cancel()
                        hideJob[0] = scope.launch {
                            delay(1500)
                            hudShown = false
                        }
                    }
                }
        ) {
            // корпус проигрывателя и тарелка
            Box(
                Modifier.offset(88.dp * s, 12.dp * s).size(228.dp * s, 226.dp * s)
                    .shadow(10.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF3A2A1E), Color(0xFF1D140E))))
                    .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(16.dp))
            )
            Box(
                Modifier.offset(95.dp * s, 25.dp * s).size(200.dp * s).clip(CircleShape)
                    .background(Brush.radialGradient(listOf(Color(0xFF45454C), Color(0xFF1F1F24))))
                    .border(2.dp, Color(0x44FFFFFF), CircleShape)
            )
            Box(
                Modifier.offset(296.dp * s, 214.dp * s).size(14.dp * s)
                    .clip(CircleShape).background(Accent)
            )
            Box(
                Modifier.offset(303.dp * s, 150.dp * s).size(6.dp * s, 56.dp * s)
                    .clip(RoundedCornerShape(3.dp)).background(Color(0xFF0E0A08))
            )
            // соседние пластинки в ящике
            Box(
                Modifier.offset(14.dp * s, 70.dp * s).size(162.dp * s, 150.dp * s)
                    .graphicsLayer { alpha = 1f - crate.value }
                    .clip(RoundedCornerShape(6.dp)).background(Color(0xFF2B2B35))
            )
            Box(
                Modifier.offset(7.dp * s, 82.dp * s).size(176.dp * s, 150.dp * s)
                    .graphicsLayer { alpha = 1f - crate.value }
                    .clip(RoundedCornerShape(6.dp)).background(Color(0xFF353541))
            )
            // пластинка (внутри конверта, потом выезжает)
            Vinyl(
                labelColor,
                { spin.value + pull.value * 160f + scratch },
                184.dp * s,
                Modifier.offset(3.dp * s, 33.dp * s)
                    .graphicsLayer {
                        translationX = pull.value * (100.dp * s).toPx()
                        translationY = (1f - lift.value) * (68.dp * s).toPx()
                        val sc = 0.92f + 0.08f * lift.value
                        scaleX = sc
                        scaleY = sc
                    }
                    .pointerInput(Unit) {
                        // вращение пластинки пальцем = перемотка
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            if (!pulled) return@awaitEachGesture
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val pi = 3.1415927f
                            var last = atan2(down.position.y - cy, down.position.x - cx)
                            var started = false
                            var accMs = 0f
                            while (true) {
                                val event = awaitPointerEvent()
                                val ch = event.changes.firstOrNull() ?: break
                                if (!ch.pressed) break
                                val dx = ch.position.x - cx
                                val dy = ch.position.y - cy
                                if (hypot(dx, dy) < 40f) continue
                                val ang = atan2(dy, dx)
                                var d = ang - last
                                if (d > pi) d -= 2 * pi
                                if (d < -pi) d += 2 * pi
                                last = ang
                                if (d == 0f) continue
                                if (!started) {
                                    started = true
                                    scratching = true
                                }
                                scratch += d * 180f / pi
                                accMs += d * (10000f / (2 * pi))
                                if (abs(accMs) >= 150f) {
                                    onScratch(accMs.toLong())
                                    accMs = 0f
                                }
                                ch.consume()
                            }
                            if (accMs != 0f) onScratch(accMs.toLong())
                            if (started) {
                                scope.launch {
                                    spin.snapTo(spin.value + scratch)
                                    scratch = 0f
                                    scratching = false
                                }
                            }
                        }
                    },
                labelText = "SIDE A",
                gaps = gaps,
                discColor = discColor
            )
            // конверт с обложкой
            Box(
                Modifier.offset(0.dp, 30.dp * s).size(190.dp * s)
                    .graphicsLayer {
                        translationY = (1f - lift.value) * (68.dp * s).toPx()
                        val sc = 0.92f + 0.08f * lift.value
                        scaleX = sc
                        scaleY = sc
                    }
                    .shadow(14.dp, shape)
                    .clip(shape)
                    .border(1.dp, Color(0x33FFFFFF), shape)
                    .then(
                        if (manual && !pulled) {
                            // ручной режим: тянем пластинку из конверта вправо
                            Modifier.pointerInput(Unit) {
                                detectHorizontalDragGestures(
                                    onDragStart = { dragPull = pull.value },
                                    onDragEnd = {
                                        scope.launch {
                                            if (dragPull > 0.6f) {
                                                pull.animateTo(1f, tween(350, easing = FastOutSlowInEasing))
                                            } else {
                                                pull.animateTo(0.12f, tween(300, easing = FastOutSlowInEasing))
                                            }
                                        }
                                    },
                                    onDragCancel = {
                                        scope.launch { pull.animateTo(0.12f, tween(300)) }
                                    },
                                    onHorizontalDrag = { change, dx ->
                                        change.consume()
                                        dragPull = (dragPull + dx / pullPx).coerceIn(0f, 1f)
                                        scope.launch { pull.snapTo(dragPull) }
                                    }
                                )
                            }
                        } else Modifier
                    )
            ) {
                CoverImage(file, version, Modifier.fillMaxSize())
                Box(
                    Modifier.align(Alignment.CenterEnd).fillMaxHeight().width(16.dp * s)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.35f))
                            )
                        )
                )
            }
            // передняя доска ящика: конверт поднимается из-за неё, затем доска уходит вниз
            Box(
                Modifier.offset((-16).dp * s, 214.dp * s).size(222.dp * s, 76.dp * s)
                    .graphicsLayer {
                        translationY = crate.value * (90.dp * s).toPx()
                        alpha = 1f - crate.value
                    }
                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF7A5430), Color(0xFF4A3119))))
                    .drawBehind {
                        val gap = this.size.height / 4f
                        for (i in 1..3) {
                            drawLine(
                                Color(0x33000000), Offset(0f, i * gap),
                                Offset(this.size.width, i * gap), 2f
                            )
                        }
                        drawLine(
                            Color(0x44FFFFFF), Offset(0f, 1f),
                            Offset(this.size.width, 1f), 2f
                        )
                    }
            )
            Tonearm(armAngle)
            if (hudShown || hudAlpha > 0.01f) {
                val hs = maxOf(s, 0.8f)
                val hudW = 128.dp * hs
                val hudH = 44.dp * hs
                val tg = remember(hudAngle, durs) { needleTarget(hudAngle, durs) }
                val line1 = if (tg.onRecord) {
                    "ТРЕК %02d/%02d".format(tg.trackIdx + 1, durs.size)
                } else "ИГЛА ПОДНЯТА"
                val line2 = if (tg.onRecord) {
                    fmtLcd(tg.offsetMs) + " / " + fmtLcd(durs[tg.trackIdx])
                } else "--:-- / --:--"
                NeedleHud(
                    line1, line2, hs,
                    Modifier.size(hudW, hudH).graphicsLayer {
                        // панель стоит над иглой и левее рычага: иглу и рычаг не закрывает
                        // и не выходит за края сцены
                        val k = s * density
                        val a = hudPos * 0.017453292f
                        val ax = (305f - 128f * sin(a)) * k
                        val ay = (8f + 128f * cos(a)) * k
                        val w = hudW.toPx()
                        val h = hudH.toPx()
                        translationX = (ax - 14f * k - w).coerceIn(2f, 320f * k - w - 2f)
                        translationY = (ay - 20f * k - h).coerceAtLeast(2f)
                        alpha = hudAlpha
                    }
                )
            }
        }
    }
}

// Куда попадёт игла: номер трека и время в нём (одно и то же для панели и для перехода)
class NeedleTarget(val trackIdx: Int, val offsetMs: Long, val onRecord: Boolean)

fun needleTarget(angle: Float, durs: List<Long>): NeedleTarget {
    if (angle < 8f || durs.isEmpty()) return NeedleTarget(-1, 0L, false)
    val frac = ((angle - 10.5f) / 21.5f).coerceIn(0f, 1f)
    val total = durs.sum().coerceAtLeast(1L)
    var t = (frac * total).toLong()
    var idx = durs.lastIndex
    for ((i, d) in durs.withIndex()) {
        if (t < d) {
            idx = i
            break
        }
        t -= d
    }
    t = t.coerceAtMost((durs[idx] - 1500L).coerceAtLeast(0L))
    return NeedleTarget(idx, t.coerceAtLeast(0L), true)
}

fun fmtLcd(ms: Long): String {
    val s = (ms / 1000).coerceAtLeast(0)
    return "%02d:%02d".format(s / 60, s % 60)
}

// Панель в стиле ретро-LCD: тёмное полупрозрачное стекло, янтарные цифры, строки развёртки
@Composable
fun NeedleHud(line1: String, line2: String, fs: Float, modifier: Modifier = Modifier) {
    val amber = Color(0xFFFFB000)
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier.clip(shape)
            .background(Color(0xCC120C06))
            .border(1.dp, amber.copy(alpha = 0.35f), shape)
            .drawBehind {
                var y = 0f
                val step = 3.dp.toPx()
                while (y < this.size.height) {
                    drawLine(Color(0x0DFFB000), Offset(0f, y), Offset(this.size.width, y), 1f)
                    y += step
                }
            }
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Column {
            Text(
                line1, color = amber.copy(alpha = 0.75f), fontFamily = FontFamily.Monospace,
                fontSize = (10f * fs).sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, maxLines = 1
            )
            Box {
                // «погасшие» сегменты под цифрами, как на настоящем LCD
                Text(
                    "88:88 / 88:88", color = amber.copy(alpha = 0.10f), fontFamily = FontFamily.Monospace,
                    fontSize = (13f * fs).sp, fontWeight = FontWeight.Bold, maxLines = 1
                )
                Text(
                    line2, color = amber, fontFamily = FontFamily.Monospace,
                    fontSize = (13f * fs).sp, fontWeight = FontWeight.Bold, maxLines = 1,
                    style = TextStyle(shadow = Shadow(amber.copy(alpha = 0.6f), Offset.Zero, 10f))
                )
            }
        }
    }
}
