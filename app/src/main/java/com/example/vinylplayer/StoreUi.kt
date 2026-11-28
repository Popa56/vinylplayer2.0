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

val Accent = Color(0xFFE2B454)      // золото
val BaseDark = Color(0xFF0B0B0F)
val Muted = Color(0xFFB8A58A)       // тёплый приглушённый кремовый

val Cream = Color(0xFFF1E6CF)
val WoodLight = Color(0xFF7A5430)
val WoodDark = Color(0xFF4A3119)

// Неоновая вывеска с лёгким мерцанием
@Composable
fun NeonSign(text: String, color: Color, fontSize: TextUnit) {
    val t = rememberInfiniteTransition(label = "neon")
    val flicker = t.animateFloat(
        0.80f, 1f,
        infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Reverse),
        label = "flicker"
    )
    // мерцание меняет только прозрачность слоя: без перекомпозиции и перерисовки стены
    Text(
        text, color = color, fontSize = fontSize,
        fontWeight = FontWeight.Black, letterSpacing = 2.sp, maxLines = 1,
        style = TextStyle(shadow = Shadow(color = color, offset = Offset.Zero, blurRadius = 24f)),
        modifier = Modifier.graphicsLayer { alpha = flicker.value }
    )
}

// Ценник / бирка на полке
@Composable
fun PriceTag(title: String, subtitle: String, titleSize: TextUnit, modifier: Modifier = Modifier) {
    Column(
        modifier.graphicsLayer { rotationZ = -1.5f }
            .shadow(6.dp, RoundedCornerShape(4.dp)).clip(RoundedCornerShape(4.dp))
            .background(Cream).padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            title, color = Color(0xFF3B2A1A), fontSize = titleSize, fontWeight = FontWeight.Bold,
            maxLines = 2, textAlign = TextAlign.Center, overflow = TextOverflow.Ellipsis
        )
        Text(
            subtitle, color = Color(0xFF7A6247), fontSize = 12.sp,
            maxLines = 1, textAlign = TextAlign.Center, overflow = TextOverflow.Ellipsis
        )
    }
}

// Передняя доска деревянного ящика с пластинками
@Composable
fun CrateFront(modifier: Modifier, width: Dp, height: Dp) {
    val shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)
    Box(
        modifier.width(width).height(height)
            .shadow(12.dp, shape).clip(shape)
            .background(Brush.verticalGradient(listOf(WoodLight, WoodDark)))
            .drawBehind {
                val gap = this.size.height / 3f
                for (i in 1..2) {
                    drawLine(Color(0x44000000), Offset(0f, i * gap), Offset(this.size.width, i * gap), 2.5f)
                }
                drawLine(Color(0x55FFFFFF), Offset(0f, 2f), Offset(this.size.width, 2f), 3f)
                for (x in listOf(14.dp.toPx(), this.size.width - 14.dp.toPx())) {
                    for (yy in listOf(gap * 0.5f, gap * 1.5f, gap * 2.5f)) {
                        drawCircle(Color(0x66000000), 2.5f, Offset(x, yy))
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier.graphicsLayer { rotationZ = -2f }.clip(RoundedCornerShape(3.dp))
                .background(Cream).padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text(
                "NEW ARRIVALS", color = Color(0xFF3B2A1A), fontSize = 11.sp,
                fontWeight = FontWeight.Black, letterSpacing = 1.5.sp
            )
        }
    }
}

// Клавиша на пульте с подписью
@Composable
fun DeckKey(label: String, d: Dp, bg: Color, onClick: () -> Unit, icon: @Composable () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        RoundButton(onClick, d, bg, icon)
        Spacer(Modifier.height(4.dp))
        Text(
            label, color = Cream.copy(alpha = 0.85f), fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp
        )
    }
}

// Стена магазина: тёмные деревянные панели, тёплый свет лампы и мягкая виньетка.
// Кисти и размеры кэшируются (drawWithCache), стена не пересчитывается на каждый кадр.
fun Modifier.storeWall(tint: Color): Modifier = this
    .background(Brush.verticalGradient(listOf(Color(0xFF261A11), Color(0xFF110B07))))
    .drawWithCache {
        val plank = 58.dp.toPx()
        val lamp = lerp(tint, Color(0xFFFFB347), 0.35f)
        val lampBrush = Brush.radialGradient(
            listOf(lamp.copy(alpha = 0.38f), Color.Transparent),
            center = Offset(size.width / 2f, 0f),
            radius = size.width * 0.95f
        )
        val vignette = Brush.radialGradient(
            listOf(Color.Transparent, Color(0x66000000)),
            center = Offset(size.width / 2f, size.height / 2f),
            radius = size.height * 0.8f
        )
        onDrawBehind {
            var x = 0f
            var i = 0
            while (x < size.width) {
                if (i % 2 == 0) {
                    drawRect(Color(0x0AFFFFFF), Offset(x, 0f), Size(plank, size.height))
                }
                drawLine(Color(0x33000000), Offset(x, 0f), Offset(x, size.height), 2f)
                x += plank
                i++
            }
            drawRect(lampBrush)
            drawRect(vignette)
        }
    }

// Иконки рисуются вручную, чтобы не зависеть от шрифтов и доп. библиотек
@Composable
fun PlayerIcon(kind: String, color: Color, iconSize: Dp) {
    Canvas(Modifier.size(iconSize)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.09f
        val round = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (kind) {
            "play" -> drawPath(Path().apply {
                moveTo(w * 0.22f, h * 0.12f); lineTo(w * 0.88f, h * 0.5f)
                lineTo(w * 0.22f, h * 0.88f); close()
            }, color)
            "pause" -> {
                drawRoundRect(color, Offset(w * 0.2f, h * 0.14f), Size(w * 0.2f, h * 0.72f), CornerRadius(w * 0.05f))
                drawRoundRect(color, Offset(w * 0.6f, h * 0.14f), Size(w * 0.2f, h * 0.72f), CornerRadius(w * 0.05f))
            }
            "next" -> {
                drawPath(Path().apply {
                    moveTo(w * 0.15f, h * 0.15f); lineTo(w * 0.72f, h * 0.5f)
                    lineTo(w * 0.15f, h * 0.85f); close()
                }, color)
                drawRoundRect(color, Offset(w * 0.76f, h * 0.15f), Size(w * 0.1f, h * 0.7f), CornerRadius(w * 0.03f))
            }
            "prev" -> {
                drawPath(Path().apply {
                    moveTo(w * 0.85f, h * 0.15f); lineTo(w * 0.28f, h * 0.5f)
                    lineTo(w * 0.85f, h * 0.85f); close()
                }, color)
                drawRoundRect(color, Offset(w * 0.14f, h * 0.15f), Size(w * 0.1f, h * 0.7f), CornerRadius(w * 0.03f))
            }
            "rew" -> {
                drawPath(Path().apply {
                    moveTo(w * 0.50f, h * 0.2f); lineTo(w * 0.08f, h * 0.5f)
                    lineTo(w * 0.50f, h * 0.8f); close()
                }, color)
                drawPath(Path().apply {
                    moveTo(w * 0.92f, h * 0.2f); lineTo(w * 0.50f, h * 0.5f)
                    lineTo(w * 0.92f, h * 0.8f); close()
                }, color)
            }
            "down" -> {
                drawLine(color, Offset(w * 0.2f, h * 0.35f), Offset(w * 0.5f, h * 0.65f), strokeWidth = sw * 1.1f, cap = StrokeCap.Round)
                drawLine(color, Offset(w * 0.8f, h * 0.35f), Offset(w * 0.5f, h * 0.65f), strokeWidth = sw * 1.1f, cap = StrokeCap.Round)
            }
            "back" -> {
                drawLine(color, Offset(w * 0.62f, h * 0.2f), Offset(w * 0.32f, h * 0.5f), strokeWidth = sw * 1.1f, cap = StrokeCap.Round)
                drawLine(color, Offset(w * 0.32f, h * 0.5f), Offset(w * 0.62f, h * 0.8f), strokeWidth = sw * 1.1f, cap = StrokeCap.Round)
            }
            "heart", "heartFill" -> {
                val path = Path().apply {
                    moveTo(w * 0.5f, h * 0.88f)
                    cubicTo(w * 0.04f, h * 0.55f, w * 0.12f, h * 0.10f, w * 0.5f, h * 0.32f)
                    cubicTo(w * 0.88f, h * 0.10f, w * 0.96f, h * 0.55f, w * 0.5f, h * 0.88f)
                    close()
                }
                if (kind == "heartFill") drawPath(path, color) else drawPath(path, color, style = round)
            }
            "shuffle" -> {
                val l1 = Path().apply {
                    moveTo(w * 0.10f, h * 0.30f); lineTo(w * 0.38f, h * 0.30f)
                    lineTo(w * 0.62f, h * 0.70f); lineTo(w * 0.78f, h * 0.70f)
                }
                val l2 = Path().apply {
                    moveTo(w * 0.10f, h * 0.70f); lineTo(w * 0.38f, h * 0.70f)
                    lineTo(w * 0.62f, h * 0.30f); lineTo(w * 0.78f, h * 0.30f)
                }
                drawPath(l1, color, style = round)
                drawPath(l2, color, style = round)
                drawPath(Path().apply {
                    moveTo(w * 0.76f, h * 0.18f); lineTo(w * 0.94f, h * 0.30f)
                    lineTo(w * 0.76f, h * 0.42f); close()
                }, color)
                drawPath(Path().apply {
                    moveTo(w * 0.76f, h * 0.58f); lineTo(w * 0.94f, h * 0.70f)
                    lineTo(w * 0.76f, h * 0.82f); close()
                }, color)
            }
            "repeat" -> {
                drawRoundRect(
                    color, Offset(w * 0.12f, h * 0.28f), Size(w * 0.76f, h * 0.44f),
                    CornerRadius(w * 0.14f), style = round
                )
                drawPath(Path().apply {
                    moveTo(w * 0.60f, h * 0.12f); lineTo(w * 0.80f, h * 0.28f)
                    lineTo(w * 0.60f, h * 0.44f); close()
                }, color)
                drawPath(Path().apply {
                    moveTo(w * 0.40f, h * 0.56f); lineTo(w * 0.20f, h * 0.72f)
                    lineTo(w * 0.40f, h * 0.88f); close()
                }, color)
            }
            "gear" -> {
                val c0 = Offset(w * 0.5f, h * 0.5f)
                drawCircle(color, radius = w * 0.18f, center = c0, style = round)
                drawCircle(color, radius = w * 0.30f, center = c0, style = Stroke(width = sw * 0.7f))
                for (k in 0 until 8) {
                    val a = k * 0.7853982f
                    drawLine(
                        color,
                        Offset(c0.x + w * 0.30f * cos(a), c0.y + h * 0.30f * sin(a)),
                        Offset(c0.x + w * 0.43f * cos(a), c0.y + h * 0.43f * sin(a)),
                        strokeWidth = sw * 1.4f, cap = StrokeCap.Round
                    )
                }
            }
            "shop" -> {
                drawPath(Path().apply {
                    moveTo(w * 0.08f, h * 0.46f); lineTo(w * 0.5f, h * 0.12f)
                    lineTo(w * 0.92f, h * 0.46f); close()
                }, color)
                drawRect(color, Offset(w * 0.20f, h * 0.50f), Size(w * 0.60f, h * 0.38f), style = round)
                drawRect(color, Offset(w * 0.42f, h * 0.64f), Size(w * 0.16f, h * 0.24f))
            }
            "crate" -> {
                drawRoundRect(
                    color, Offset(w * 0.10f, h * 0.46f), Size(w * 0.80f, h * 0.42f),
                    CornerRadius(w * 0.06f), style = round
                )
                drawLine(color, Offset(w * 0.10f, h * 0.67f), Offset(w * 0.90f, h * 0.67f), strokeWidth = sw * 0.8f)
                for (x in listOf(0.24f, 0.42f, 0.60f, 0.78f)) {
                    drawLine(
                        color, Offset(w * x, h * 0.46f), Offset(w * (x + 0.05f), h * 0.14f),
                        strokeWidth = sw, cap = StrokeCap.Round
                    )
                }
            }
            "search" -> {
                drawCircle(color, radius = w * 0.27f, center = Offset(w * 0.42f, h * 0.42f), style = round)
                drawLine(color, Offset(w * 0.62f, h * 0.62f), Offset(w * 0.90f, h * 0.90f), strokeWidth = sw * 1.2f, cap = StrokeCap.Round)
            }
            "clock" -> {
                drawCircle(color, radius = w * 0.38f, center = Offset(w * 0.5f, h * 0.5f), style = round)
                drawLine(color, Offset(w * 0.5f, h * 0.5f), Offset(w * 0.5f, h * 0.28f), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(color, Offset(w * 0.5f, h * 0.5f), Offset(w * 0.68f, h * 0.60f), strokeWidth = sw, cap = StrokeCap.Round)
            }
        }
    }
}

// Кнопка режима (перемешать / повтор / любимое) с подсветкой активного состояния
@Composable
fun ModePill(label: String, active: Boolean, onClick: () -> Unit, icon: @Composable (Color) -> Unit) {
    val fg = if (active) Color.Black else Cream
    Row(
        Modifier.clip(RoundedCornerShape(50))
            .background(if (active) Accent else Color(0xFF241810))
            .clickable { UiSounds.click(); onClick() }.padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon(fg)
        Spacer(Modifier.width(5.dp))
        Text(label, color = fg, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
fun Pill(text: String, gold: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier.clip(RoundedCornerShape(50))
            .background(if (gold) Accent else Color(0x33FFFFFF))
            .clickable { UiSounds.click(); onClick() }.padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text, color = if (gold) Color.Black else Cream, fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold, maxLines = 1
        )
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Column(modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(text, color = Cream, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Box(Modifier.width(36.dp).height(2.dp).background(Accent))
    }
}

@Composable
fun ScreenTitle(title: String, subtitle: String, trailing: @Composable () -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Cream, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            Text(subtitle, color = Muted, fontSize = 12.sp, maxLines = 1)
        }
        trailing()
    }
}

@Composable
fun HintBox(text: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Text(text, color = Muted, fontSize = 14.sp, textAlign = TextAlign.Center)
    }
}

// Деревянная полка под рядом альбомов
@Composable
fun ShelfPlank(modifier: Modifier = Modifier) {
    Box(
        modifier.fillMaxWidth().height(14.dp)
            .shadow(8.dp, RoundedCornerShape(2.dp))
            .background(Brush.verticalGradient(listOf(WoodLight, WoodDark)))
            .drawBehind {
                drawLine(Color(0x55FFFFFF), Offset(0f, 1f), Offset(this.size.width, 1f), 2f)
            }
    )
}

// Карточка альбома на полке
@Composable
fun AlbumCard(
    album: Album, version: Int, isCur: Boolean, isPlaying: Boolean,
    onClick: () -> Unit, modifier: Modifier = Modifier
) {
    val ctx = LocalContext.current
    val shape = RoundedCornerShape(6.dp)
    Column(modifier.clickable { UiSounds.rustle(); onClick() }.padding(horizontal = 4.dp)) {
        Box(
            Modifier.fillMaxWidth().aspectRatio(1f).shadow(10.dp, shape).clip(shape)
                .then(if (isCur) Modifier.border(2.dp, Accent, shape) else Modifier)
        ) {
            CoverImage(albumCoverFile(ctx, album.id), version, Modifier.fillMaxSize())
            if (isCur) {
                Box(Modifier.align(Alignment.TopEnd).padding(8.dp)) { EqBars(isPlaying, Accent) }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            album.title, color = Cream, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        Text(album.artist, color = Muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun AlbumRow(album: Album, version: Int, onClick: () -> Unit) {
    val ctx = LocalContext.current
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CoverImage(
            albumCoverFile(ctx, album.id), version,
            Modifier.size(50.dp).clip(RoundedCornerShape(8.dp))
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                album.title, color = Cream, fontWeight = FontWeight.SemiBold,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Text(
                "${album.artist} · треков: ${album.tracks.size}", color = Muted, fontSize = 12.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// Строка трека с обложкой и сердечком «в избранное»
@Composable
fun TrackRow(
    track: Track, version: Int, user: UserState, isCur: Boolean, isPlaying: Boolean,
    onClick: () -> Unit, modifier: Modifier = Modifier
) {
    val ctx = LocalContext.current
    val id = track.uri.toString()
    val fav = user.isFav(id)
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .background(if (isCur) Color(0x26FFFFFF) else Color.Transparent)
            .clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CoverImage(coverFile(ctx, track), version, Modifier.size(50.dp).clip(RoundedCornerShape(8.dp)))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                track.title, color = if (isCur) Accent else Cream, fontWeight = FontWeight.SemiBold,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Text(
                "${track.artist} · ${track.album}", color = Muted, fontSize = 12.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
        if (isCur) EqBars(isPlaying, Accent)
        HeartButton(fav) { user.toggleFav(id) }
    }
}

@Composable
fun HeartButton(fav: Boolean, onClick: () -> Unit) {
    Box(Modifier.size(44.dp).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        PlayerIcon(if (fav) "heartFill" else "heart", if (fav) Accent else Muted, 20.dp)
    }
}

// Нижняя навигация в виде деревянной планки
@Composable
fun BottomNav(selected: Int, onSelect: (Int) -> Unit) {
    val items = listOf(
        "shop" to "Витрина", "crate" to "Ящик", "search" to "Поиск",
        "heartFill" to "Любимое", "clock" to "История"
    )
    Row(
        Modifier.fillMaxWidth().shadow(12.dp)
            .background(Brush.verticalGradient(listOf(WoodLight, WoodDark)))
            .drawBehind {
                drawLine(Color(0x66FFFFFF), Offset(0f, 2f), Offset(this.size.width, 2f), 3f)
            }
            .navigationBarsPadding().padding(vertical = 6.dp)
    ) {
        items.forEachIndexed { i, item ->
            val sel = i == selected
            val c by animateColorAsState(
                if (sel) Accent else Cream.copy(alpha = 0.65f), label = "nav"
            )
            Column(
                Modifier.weight(1f).clickable { UiSounds.click(); onSelect(i) }.padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PlayerIcon(item.first, c, 22.dp)
                Spacer(Modifier.height(2.dp))
                Text(item.second, color = c, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            }
        }
    }
}

@Composable
fun EmptyState(onAlbum: () -> Unit, onFiles: () -> Unit) {
    val spin = rememberSpin(true, 14000)
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Vinyl(Color(0xFF6B4FA0), { spin.value }, 200.dp, labelText = "SIDE A")
        Spacer(Modifier.height(28.dp))
        Text("Полки пусты", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            "Привезите пластинки в магазин: выберите папку с альбомом, и все треки встанут на полку вместе. Обложка подтянется из файла cover.jpg в папке или из тегов.",
            color = Muted, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        Box(
            Modifier.clip(RoundedCornerShape(50)).background(Accent).clickable(onClick = onAlbum)
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) { Text("Привезти альбом", color = Color.Black, fontWeight = FontWeight.SemiBold) }
        Spacer(Modifier.height(6.dp))
        Text(
            "или добавить отдельные файлы", color = Muted, fontSize = 13.sp,
            modifier = Modifier.clickable(onClick = onFiles).padding(10.dp)
        )
    }
}

@Composable
fun CoverImage(file: File?, version: Int, modifier: Modifier = Modifier) {
    val ok = remember(file, version) { file != null && file.exists() }
    if (ok) {
        AsyncImage(
            model = file, contentDescription = null,
            contentScale = ContentScale.Crop, modifier = modifier
        )
    } else {
        Box(
            modifier.background(Brush.linearGradient(listOf(Color(0xFF3B2F5C), Color(0xFF1C1A2B)))),
            contentAlignment = Alignment.Center
        ) { Text("♪", color = Color(0x88FFFFFF), fontSize = 20.sp) }
    }
}

@Composable
fun EqBars(active: Boolean, color: Color) {
    val t = rememberInfiniteTransition(label = "eq")
    val hs = (0..2).map { i ->
        t.animateFloat(
            0.3f, 1f,
            infiniteRepeatable(tween(500 + i * 170, easing = LinearEasing), RepeatMode.Reverse),
            label = "bar$i"
        )
    }
    Row(
        Modifier.height(16.dp).width(16.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        hs.forEach { h ->
            // высота столбика меняется на уровне слоя, без перекомпозиции 60 раз в секунду
            Box(
                Modifier.width(3.dp).fillMaxHeight()
                    .graphicsLayer {
                        scaleY = if (active) h.value else 0.3f
                        transformOrigin = TransformOrigin(0.5f, 1f)
                    }
                    .background(color, RoundedCornerShape(1.dp))
            )
        }
    }
}

@Composable
fun RoundButton(onClick: () -> Unit, d: Dp, bg: Color, content: @Composable () -> Unit) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) 0.88f else 1f,
        spring(dampingRatio = 0.5f, stiffness = 400f), label = "press"
    )
    Box(
        Modifier.size(d).graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(CircleShape).background(bg)
            .clickable(interactionSource = src, indication = null, onClick = { UiSounds.click(); onClick() }),
        contentAlignment = Alignment.Center
    ) { content() }
}
