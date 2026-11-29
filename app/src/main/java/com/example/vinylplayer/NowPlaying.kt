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

// Кабинка прослушивания: проигрыватель с конвертом, иглой, перемоткой и режимами
@Composable
fun NowPlaying(
    track: Track, file: File, version: Int,
    isPlaying: Boolean, waiting: Boolean, reversing: Boolean,
    positionOf: () -> Long, durationOf: () -> Long, albumDurs: List<Long>, trackIdx: Int,
    tint: Color, labelColor: Color, discColor: Color, vinylStyleIdx: Int,
    manual: Boolean, recordOut: Boolean,
    isFav: Boolean, shuffleOn: Boolean, repeatMode: Int,
    onClose: () -> Unit, onCoverWeb: () -> Unit, onVinylStyle: (Int) -> Unit, onEq: () -> Unit,
    onFav: () -> Unit, onShuffle: () -> Unit, onRepeat: () -> Unit,
    onPlay: () -> Unit, onPause: () -> Unit, onReverse: () -> Unit,
    onNext: () -> Unit, onPrev: () -> Unit,
    onSeek: (Long) -> Unit, onPulled: () -> Unit, onRecordOut: (Boolean) -> Unit,
    onScratch: (Long) -> Unit, onNeedleLift: () -> Unit, onNeedleDrop: (Int, Long) -> Unit
) {
    // позиция читается здесь, поэтому 4 раза в секунду перерисовывается только кабинка, а не всё приложение
    val position = positionOf()
    val duration = durationOf()
    var dragValue by remember { mutableStateOf<Float?>(null) }
    var vinylMenu by remember { mutableStateOf(false) }
    val progress = (dragValue ?: if (duration > 0) position.toFloat() / duration else 0f).coerceIn(0f, 1f)
    val dim = Color(0x33FFFFFF)
    val key = Color(0xFF241810)
    val paused = !isPlaying && !reversing
    val counterShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    val hint = when {
        manual && !recordOut -> "Ручной режим: потяните конверт вправо, чтобы достать пластинку"
        manual && !isPlaying && !reversing -> "Теперь опустите иглу: потяните рычаг на пластинку"
        else -> "Крутите пластинку — перемотка. Иглу можно ставить на любую дорожку: промежутки на пластинке — границы треков"
    }

    Column(
        Modifier.fillMaxSize().storeWall(tint).statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RoundButton(onClose, 40.dp, dim) { PlayerIcon("down", Color.White, 18.dp) }
            Spacer(Modifier.weight(1f))
            Pill("EQ", false, onEq)
            Spacer(Modifier.width(6.dp))
            Pill("Обложка", false, onCoverWeb)
            Spacer(Modifier.width(6.dp))
            Box {
                Pill("Винил", false, { vinylMenu = true })
                DropdownMenu(expanded = vinylMenu, onDismissRequest = { vinylMenu = false }) {
                    VinylStyles.forEachIndexed { i, st ->
                        DropdownMenuItem(
                            text = {
                                Text(if (i == vinylStyleIdx) st.name + "  ✓" else st.name)
                            },
                            leadingIcon = {
                                Box(
                                    Modifier.size(18.dp).clip(CircleShape)
                                        .background(st.color ?: Color(0xFF777777))
                                )
                            },
                            onClick = {
                                vinylMenu = false
                                onVinylStyle(i)
                            }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.weight(1f))

        SleeveStage(
            track, file, version, isPlaying, waiting, reversing, position, duration,
            albumDurs, trackIdx,
            labelColor, discColor, manual, onPulled, onRecordOut, onScratch, onNeedleLift, onNeedleDrop
        )

        Spacer(Modifier.height(4.dp))
        Text(
            hint, color = Color(0x88B8A58A), fontSize = 11.sp, textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        Spacer(Modifier.height(10.dp))

        AnimatedContent(targetState = track, label = "title") { t ->
            PriceTag(
                t.title,
                "${t.artist} · ${t.album}" +
                    (if (albumDurs.size > 1) "  ·  ${trackIdx + 1}/${albumDurs.size}" else ""),
                20.sp, Modifier.padding(horizontal = 24.dp)
            )
        }

        Spacer(Modifier.weight(1f))

        // прилавок: ползунок, клавиши и режимы
        Column(
            Modifier.fillMaxWidth().shadow(16.dp, counterShape).clip(counterShape)
                .background(Brush.verticalGradient(listOf(WoodLight, WoodDark)))
                .drawBehind {
                    val plank = 64.dp.toPx()
                    var x = plank
                    while (x < this.size.width) {
                        drawLine(Color(0x33000000), Offset(x, 0f), Offset(x, this.size.height), 2f)
                        x += plank
                    }
                    drawLine(Color(0x66FFFFFF), Offset(0f, 2f), Offset(this.size.width, 2f), 3f)
                }
                .navigationBarsPadding().padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Slider(
                value = progress,
                onValueChange = { dragValue = it },
                onValueChangeFinished = {
                    dragValue?.let { onSeek((it * duration).toLong()) }
                    dragValue = null
                },
                colors = SliderDefaults.colors(
                    thumbColor = Cream, activeTrackColor = Accent,
                    inactiveTrackColor = Color(0x66000000)
                )
            )
            Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                Text(fmt((progress * duration).toLong()), color = Cream, fontSize = 12.sp)
                Spacer(Modifier.weight(1f))
                Text(fmt(duration), color = Cream, fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                DeckKey("НАЗАД", 44.dp, key, onPrev) { PlayerIcon("prev", Cream, 20.dp) }
                DeckKey("РЕВЕРС", 50.dp, if (reversing) Accent else key, onReverse) {
                    PlayerIcon("rew", if (reversing) Color.Black else Cream, 24.dp)
                }
                DeckKey("ПАУЗА", 56.dp, if (paused) Color(0xFF8A6A2E) else key, onPause) {
                    PlayerIcon("pause", Cream, 24.dp)
                }
                DeckKey("ИГРАТЬ", 66.dp, if (isPlaying) Accent else Color(0xFFB88A3A), onPlay) {
                    PlayerIcon("play", Color.Black, 28.dp)
                }
                DeckKey("ДАЛЕЕ", 44.dp, key, onNext) { PlayerIcon("next", Cream, 20.dp) }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ModePill("Мешать", shuffleOn, onShuffle) { c -> PlayerIcon("shuffle", c, 18.dp) }
                ModePill(
                    when (repeatMode) {
                        Player.REPEAT_MODE_ONE -> "Повтор: трек"
                        Player.REPEAT_MODE_ALL -> "Повтор: всё"
                        else -> "Повтор: выкл"
                    },
                    repeatMode != Player.REPEAT_MODE_OFF, onRepeat
                ) { c ->
                    Box(contentAlignment = Alignment.Center) {
                        PlayerIcon("repeat", c, 18.dp)
                        if (repeatMode == Player.REPEAT_MODE_ONE) {
                            Text("1", color = c, fontSize = 8.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
                ModePill("Любимое", isFav, onFav) { c ->
                    PlayerIcon(if (isFav) "heartFill" else "heart", c, 18.dp)
                }
            }
        }
    }
}
