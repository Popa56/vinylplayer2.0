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

// Шапка магазина: вывеска, эквалайзер и меню добавления
@Composable
fun StoreHeader(
    albumCount: Int, onEq: () -> Unit, onSettings: () -> Unit,
    onAddAlbum: () -> Unit, onAddFiles: () -> Unit
) {
    var menu by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            NeonSign("VINYL SHOP", Color(0xFFFFC760), 24.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                NeonSign("OPEN", Cream, 11.sp)
                Text("  ·  альбомов: $albumCount", color = Muted, fontSize = 12.sp)
            }
        }
        RoundButton(onSettings, 40.dp, Color(0x22FFFFFF)) { PlayerIcon("gear", Cream, 20.dp) }
        Spacer(Modifier.width(8.dp))
        Pill("EQ", false, onEq)
        Spacer(Modifier.width(8.dp))
        Box {
            Box(
                Modifier.size(42.dp).clip(CircleShape).background(Accent).clickable { menu = true },
                contentAlignment = Alignment.Center
            ) { Text("+", color = Color.Black, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(
                    text = { Text("Добавить альбом (папку)") },
                    onClick = {
                        menu = false
                        onAddAlbum()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Добавить файлы") },
                    onClick = {
                        menu = false
                        onAddFiles()
                    }
                )
            }
        }
    }
}

@Composable
fun ShelfRow(
    list: List<Album>, currentAlbumId: String?, isPlaying: Boolean, version: Int,
    onOpen: (Album) -> Unit
) {
    Column {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(list, key = { it.id }) { a ->
                AlbumCard(
                    a, version, a.id == currentAlbumId, isPlaying,
                    { onOpen(a) }, Modifier.width(132.dp)
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        ShelfPlank(Modifier.padding(horizontal = 6.dp))
        Spacer(Modifier.height(10.dp))
    }
}

// Витрина: полки с новыми поступлениями, недавними альбомами и всей коллекцией
@Composable
fun StoreHome(
    albums: List<Album>, newest: List<Album>, recent: List<Album>,
    currentAlbumId: String?, isPlaying: Boolean, version: Int,
    onOpen: (Album) -> Unit, onAddAlbum: () -> Unit, onAddFiles: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (albums.isEmpty()) {
        Box(modifier) { EmptyState(onAddAlbum, onAddFiles) }
        return
    }
    val rows = remember(albums) { albums.chunked(2) }
    LazyColumn(modifier, contentPadding = PaddingValues(bottom = 16.dp)) {
        item { SectionTitle("Новые поступления") }
        item { ShelfRow(newest, currentAlbumId, isPlaying, version, onOpen) }
        if (recent.isNotEmpty()) {
            item { SectionTitle("Недавно играли") }
            item { ShelfRow(recent, currentAlbumId, isPlaying, version, onOpen) }
        }
        item { SectionTitle("Все альбомы") }
        items(rows, key = { it.first().id }) { pair ->
            Column {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (a in pair) {
                        AlbumCard(
                            a, version, a.id == currentAlbumId, isPlaying,
                            { onOpen(a) }, Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(4.dp))
                ShelfPlank(Modifier.padding(horizontal = 6.dp))
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

// Страница альбома: большая обложка, кнопки, список треков
@Composable
fun AlbumScreen(
    album: Album, version: Int, user: UserState, currentId: String?, isPlaying: Boolean,
    onBack: () -> Unit, onPlayAlbum: () -> Unit, onShuffleAlbum: () -> Unit,
    onPlayTrack: (Track) -> Unit, onCoverWeb: () -> Unit,
    vinylStyleIdx: Int, onVinylStyle: (Int) -> Unit,
    onRemove: () -> Unit, modifier: Modifier = Modifier
) {
    val ctx = LocalContext.current
    var confirm by remember(album.id) { mutableStateOf(false) }
    val totalMs = album.tracks.sumOf { it.durMs }
    val shape = RoundedCornerShape(8.dp)
    LazyColumn(modifier, contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoundButton(onBack, 40.dp, Color(0x33FFFFFF)) { PlayerIcon("back", Cream, 18.dp) }
                Spacer(Modifier.width(12.dp))
                Text("Альбом", color = Muted, fontSize = 13.sp)
            }
        }
        item {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier.size(210.dp).shadow(16.dp, shape).clip(shape)
                        .border(1.dp, Color(0x33FFFFFF), shape)
                ) { CoverImage(albumCoverFile(ctx, album.id), version, Modifier.fillMaxSize()) }
                Spacer(Modifier.height(16.dp))
                PriceTag(
                    album.title,
                    "${album.artist} · треков: ${album.tracks.size}" +
                        (if (totalMs > 0) " · ${fmt(totalMs)}" else ""),
                    20.sp
                )
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Pill("Слушать альбом", true, onPlayAlbum)
                    Pill("Перемешать", false, onShuffleAlbum)
                }
                Spacer(Modifier.height(10.dp))
                Pill("Найти обложку на сайте", false, onCoverWeb)
                Spacer(Modifier.height(14.dp))
                Text("Цвет винила", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                VinylColorRow(vinylStyleIdx, onVinylStyle)
                Spacer(Modifier.height(12.dp))
            }
        }
        itemsIndexed(album.tracks, key = { _, t -> t.uri.toString() }) { i, t ->
            val id = t.uri.toString()
            val isCur = id == currentId
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp).clip(RoundedCornerShape(12.dp))
                    .background(if (isCur) Color(0x26FFFFFF) else Color.Transparent)
                    .clickable { onPlayTrack(t) }.padding(start = 10.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${i + 1}", Modifier.width(28.dp), color = Muted, fontSize = 12.sp)
                Text(
                    t.title, Modifier.weight(1f), color = if (isCur) Accent else Cream,
                    fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                if (isCur) EqBars(isPlaying, Accent)
                if (t.durMs > 0) {
                    Text("  " + fmt(t.durMs), color = Muted, fontSize = 12.sp)
                }
                HeartButton(user.isFav(id)) { user.toggleFav(id) }
            }
        }
        item {
            Box(Modifier.fillMaxWidth().padding(top = 16.dp), contentAlignment = Alignment.Center) {
                Text(
                    if (confirm) "Нажмите ещё раз, чтобы удалить альбом" else "Удалить альбом из магазина",
                    color = Color(0xFFD9826B), fontSize = 13.sp,
                    modifier = Modifier.clickable {
                        if (confirm) onRemove() else confirm = true
                    }.padding(12.dp)
                )
            }
        }
    }
}

// Поиск по названию трека, исполнителю и альбому; результаты обновляются по мере ввода
@Composable
fun SearchScreen(
    query: String, onQuery: (String) -> Unit, tracks: List<Track>, albums: List<Album>,
    user: UserState, version: Int, currentId: String?, isPlaying: Boolean,
    onOpenAlbum: (Album) -> Unit, onPlay: (Track) -> Unit, modifier: Modifier = Modifier
) {
    val q = query.trim().lowercase()
    // строка для поиска считается один раз на изменение библиотеки, а не на каждую букву
    val keys = remember(tracks.size) {
        tracks.map { (it.title + "\n" + it.artist + "\n" + it.album).lowercase() }
    }
    val trackHits = remember(q, keys) {
        if (q.isEmpty()) emptyList()
        else tracks.filterIndexed { i, _ -> i < keys.size && keys[i].contains(q) }.take(100)
    }
    val albumHits = remember(q, albums) {
        if (q.isEmpty()) emptyList()
        else albums.filter {
            it.title.lowercase().contains(q) || it.artist.lowercase().contains(q)
        }.take(30)
    }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }

    Column(modifier) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)
                .clip(RoundedCornerShape(50)).background(Color(0x33000000))
                .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(50))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PlayerIcon("search", Muted, 20.dp)
            Spacer(Modifier.width(10.dp))
            Box(Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text("Трек, исполнитель или альбом", color = Muted, fontSize = 15.sp, maxLines = 1)
                }
                BasicTextField(
                    value = query, onValueChange = onQuery, singleLine = true,
                    textStyle = TextStyle(color = Cream, fontSize = 16.sp),
                    cursorBrush = SolidColor(Accent),
                    modifier = Modifier.fillMaxWidth().focusRequester(focus)
                )
            }
            if (query.isNotEmpty()) {
                Box(Modifier.clickable { onQuery("") }.padding(4.dp)) { Text("✕", color = Muted) }
            }
        }
        when {
            q.isEmpty() -> HintBox("Начните вводить название трека, исполнителя или альбома")
            trackHits.isEmpty() && albumHits.isEmpty() -> HintBox("Ничего не найдено")
            else -> LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
                if (albumHits.isNotEmpty()) {
                    item { SectionTitle("Альбомы") }
                    items(albumHits, key = { "a" + it.id }) { a ->
                        AlbumRow(a, version) { onOpenAlbum(a) }
                    }
                }
                if (trackHits.isNotEmpty()) {
                    item { SectionTitle("Треки") }
                    items(trackHits, key = { "t" + it.uri.toString() }) { t ->
                        TrackRow(t, version, user, t.uri.toString() == currentId, isPlaying, { onPlay(t) })
                    }
                }
            }
        }
    }
}

@Composable
fun FavoritesScreen(
    tracks: List<Track>, user: UserState, version: Int, currentId: String?, isPlaying: Boolean,
    onPlay: (Track) -> Unit, modifier: Modifier = Modifier
) {
    Column(modifier) {
        ScreenTitle("Любимое", "треков: ${tracks.size}")
        if (tracks.isEmpty()) {
            HintBox("Здесь будут ваши любимые треки.\nНажмите на сердечко рядом с треком, чтобы добавить его.")
        } else {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
                items(tracks, key = { it.uri.toString() }) { t ->
                    TrackRow(t, version, user, t.uri.toString() == currentId, isPlaying, { onPlay(t) })
                }
            }
        }
    }
}

@Composable
fun HistoryScreen(
    tracks: List<Track>, user: UserState, version: Int, currentId: String?, isPlaying: Boolean,
    onPlay: (Track) -> Unit, modifier: Modifier = Modifier
) {
    Column(modifier) {
        ScreenTitle("История", "недавно играли: ${tracks.size}") {
            if (tracks.isNotEmpty()) Pill("Очистить", false, { user.clearHistory() })
        }
        if (tracks.isEmpty()) {
            HintBox("Пока пусто.\nТреки, которые вы послушаете, появятся здесь.")
        } else {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
                items(tracks, key = { it.uri.toString() }) { t ->
                    TrackRow(t, version, user, t.uri.toString() == currentId, isPlaying, { onPlay(t) })
                }
            }
        }
    }
}

@Composable
fun VinylColorRow(selected: Int, onSelect: (Int) -> Unit) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        VinylStyles.forEachIndexed { i, st ->
            val sel = i == selected
            Box(
                Modifier.size(34.dp).clip(CircleShape)
                    .background(st.color ?: Color(0xFF6B6B72))
                    .border(if (sel) 3.dp else 1.dp, if (sel) Accent else Color(0x55FFFFFF), CircleShape)
                    .clickable {
                        UiSounds.click()
                        onSelect(i)
                    },
                contentAlignment = Alignment.Center
            ) {
                if (st.color == null) {
                    Text("A", color = Cream, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SettingRow(title: String, desc: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, color = Cream, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Text(desc, color = Muted, fontSize = 12.sp)
        }
        Switch(
            checked = checked, onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = Accent, checkedThumbColor = Color.Black)
        )
    }
}

// Настройки: ручной режим, звуки, подсказка про виджет
@Composable
fun SettingsPanel(user: UserState, onClose: () -> Unit) {
    Column(
        Modifier.fillMaxSize().storeWall(Color(0xFF3B2A1A))
            .statusBarsPadding().navigationBarsPadding()
            .verticalScroll(rememberScrollState()).padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundButton(onClose, 40.dp, Color(0x22FFFFFF)) { PlayerIcon("down", Color.White, 18.dp) }
            Text(
                "Настройки", Modifier.padding(start = 16.dp),
                color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(20.dp))
        SettingRow(
            "Ручной режим",
            "Самому достать пластинку из конверта и опустить иглу. Музыка начнётся, когда игла ляжет на пластинку.",
            user.manual
        ) { user.updateManual(it) }
        SettingRow(
            "Звуки интерфейса", "Тихий щелчок кнопок и шуршание конверта.", user.sounds
        ) { user.updateSounds(it) }
        SettingRow(
            "Звук помещения", "Лёгкий шум магазина с потрескиванием, пока не играет музыка.", user.ambience
        ) { user.updateAmbience(it) }
        Spacer(Modifier.height(16.dp))
        Text("Виджет", color = Cream, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(Modifier.height(4.dp))
        Text(
            "Добавьте Vinyl Shop на рабочий стол: долгое нажатие на пустом месте → Виджеты. " +
                "В нём обложка, название трека и кнопки «назад», «пауза», «далее».",
            color = Muted, fontSize = 13.sp
        )
    }
}

// Анимация загрузки библиотеки: пластинка вращается, пока приложение сканирует музыку
@Composable
fun LoadingOverlay(visible: Boolean, text: String) {
    AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut()) {
        val spin = rememberSpin(true, 1800)
        Box(
            Modifier.fillMaxSize().background(Color(0xE60B0705)).clickable(onClick = {}),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Vinyl(Color(0xFFE2B454), { spin.value }, 150.dp, labelText = "SIDE A")
                Spacer(Modifier.height(18.dp))
                Text(text, color = Cream, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
