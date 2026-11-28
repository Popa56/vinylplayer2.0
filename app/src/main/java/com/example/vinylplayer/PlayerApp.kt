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

@Composable
fun PlayerApp() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val player = remember { PlayerHolder.player(ctx) }
    val fx = remember { PlayerHolder.fx(ctx) }
    val user = remember { PlayerHolder.user(ctx) }
    val tracks = remember { mutableStateListOf<Track>() }
    var currentId by remember { mutableStateOf<String?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var pendingPlay by remember { mutableStateOf(false) }
    var reversing by remember { mutableStateOf(false) }
    var resumeAfter by remember { mutableStateOf(false) }
    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var showNow by remember { mutableStateOf(false) }
    var eqOpen by remember { mutableStateOf(false) }
    var tab by remember { mutableIntStateOf(0) }
    var openAlbumId by remember { mutableStateOf<String?>(null) }
    var query by remember { mutableStateOf("") }
    var shuffleOn by remember { mutableStateOf(player.shuffleModeEnabled) }
    var repeatMode by remember { mutableIntStateOf(player.repeatMode) }
    var picker by remember { mutableStateOf<Track?>(null) }
    var coverVersion by remember { mutableIntStateOf(0) }
    var tint by remember { mutableStateOf(Color(0xFF2A2140)) }
    var coverColor by remember { mutableStateOf<Color?>(null) }
    var loading by remember { mutableStateOf(false) }
    var loadingText by remember { mutableStateOf("Сканирую пластинки…") }
    var settingsOpen by remember { mutableStateOf(false) }
    var recordOut by remember { mutableStateOf(false) }
    var appVisible by remember { mutableStateOf(true) }

    val albums by remember { derivedStateOf { groupAlbums(tracks) } }
    val byId by remember { derivedStateOf { tracks.associateBy { it.uri.toString() } } }
    val albumById by remember { derivedStateOf { albums.associateBy { it.id } } }
    val current = currentId?.let { byId[it] }
    val curAlbum = current?.let { albumById[it.albumId] }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    DisposableEffect(player) {
        val l = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) { isPlaying = playing }
            override fun onMediaItemTransition(item: MediaItem?, reason: Int) {
                currentId = item?.mediaId
            }
            override fun onShuffleModeEnabledChanged(on: Boolean) { shuffleOn = on }
            override fun onRepeatModeChanged(mode: Int) { repeatMode = mode }
        }
        player.addListener(l)
        onDispose { player.removeListener(l) }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        runCatching { ctx.startService(Intent(ctx, PlaybackService::class.java)) }

        val saved = loadLibrary(ctx)
        tracks.addAll(saved)
        scope.launch {
            val t0 = System.currentTimeMillis()
            if (saved.isNotEmpty()) {
                loadingText = "Сканирую пластинки…"
                loading = true
            }
            val created = withContext(Dispatchers.IO) { saved.map { ensureCover(ctx, it) }.any { it } }
            if (created) coverVersion++
            // у старых записей нет длительности: дочитываем её
            val missing = saved.filter { it.durMs == 0L }
            if (missing.isNotEmpty()) {
                val durs = withContext(Dispatchers.IO) { readDurations(ctx, missing.map { it.uri }) }
                var changed = false
                val updated = tracks.map { t ->
                    val d = durs[t.uri]
                    if (t.durMs == 0L && d != null && d > 0L) {
                        changed = true
                        t.copy(durMs = d)
                    } else t
                }
                if (changed) {
                    tracks.clear()
                    tracks.addAll(updated)
                    saveLibrary(ctx, tracks)
                }
            }
            val rest = 900L - (System.currentTimeMillis() - t0)
            if (rest > 0) delay(rest)
            loading = false
        }
        if (player.mediaItemCount == 0) {
            player.setMediaItems(saved.map { mediaItem(ctx, it) })
        }
        if (player.playbackState == Player.STATE_IDLE) player.prepare()
        currentId = player.currentMediaItem?.mediaId
        isPlaying = player.isPlaying
    }

    // Позиция обновляется только пока открыта кабинка прослушивания (раньше — всегда, 4 раза в секунду)
    LaunchedEffect(showNow) {
        while (showNow) {
            position = player.currentPosition
            duration = player.duration.coerceAtLeast(0L)
            delay(250)
        }
    }

    LaunchedEffect(currentId, coverVersion) {
        val t = tracks.firstOrNull { it.uri.toString() == currentId }
        val c = if (t != null) withContext(Dispatchers.IO) { dominantColor(coverFile(ctx, t)) } else null
        coverColor = c
        tint = if (c != null) lerp(c, Color.Black, 0.55f) else Color(0xFF2A2140)
    }
    // Реверс: быстрая перемотка назад (звук на это время выключен)
    LaunchedEffect(reversing) {
        if (reversing) {
            player.pause()
            while (true) {
                val p = player.currentPosition
                if (p <= 0L) {
                    reversing = false
                    if (resumeAfter) player.play()
                    break
                }
                player.seekTo((p - 400L).coerceAtLeast(0L))
                delay(120)
            }
        }
    }
    val bg by animateColorAsState(tint, tween(900), label = "bg")
    val labelColor = lerp(bg, Color.White, 0.35f)
    val curStyle = user.vinylStyle[current?.albumId ?: ""] ?: 0
    val discColor = discColorFor(curStyle, coverColor)

    // Плейлист плеера = все треки библиотеки подряд (альбомы идут друг за другом)
    fun rebuildPlaylist() {
        val curId = player.currentMediaItem?.mediaId
        val pos = player.currentPosition
        val items = tracks.map { mediaItem(ctx, it) }
        val idx = tracks.indexOfFirst { it.uri.toString() == curId }
        if (idx >= 0) {
            player.setMediaItems(items, idx, pos)
        } else {
            player.setMediaItems(items)
            player.pause()
        }
        if (player.playbackState == Player.STATE_IDLE) player.prepare()
    }

    fun addTracks(added: List<Track>) {
        val existing = tracks.map { it.uri }.toSet()
        val fresh = added.filter { it.uri !in existing }
        if (fresh.isEmpty()) return
        val knownAlbums = tracks.map { it.albumId }.toSet()
        if (fresh.none { it.albumId in knownAlbums }) {
            // только новые альбомы: дописываем в конец, текущая музыка не прерывается
            val ordered = fresh.groupBy { it.albumId }.values.flatMap { grp -> grp.sortedBy { it.no } }
            tracks.addAll(ordered)
            player.addMediaItems(ordered.map { mediaItem(ctx, it) })
            if (player.playbackState == Player.STATE_IDLE) player.prepare()
        } else {
            val merged = (tracks.toList() + fresh)
                .groupBy { it.albumId }.values
                .flatMap { grp -> grp.sortedBy { it.no } }
            tracks.clear()
            tracks.addAll(merged)
            rebuildPlaylist()
        }
        saveLibrary(ctx, tracks)
        coverVersion++
    }

    // Новая обложка попадает в уведомление у всех треков альбома, кроме играющего сейчас
    fun refreshArtwork(albumId: String) {
        val curId = player.currentMediaItem?.mediaId
        tracks.forEachIndexed { i, t ->
            if (t.albumId == albumId && t.uri.toString() != curId && i < player.mediaItemCount) {
                player.replaceMediaItem(i, mediaItem(ctx, t))
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                loadingText = "Привожу файлы в порядок…"
                loading = true
                val read = withContext(Dispatchers.IO) {
                    parallelMap(uris) { u ->
                        runCatching {
                            ctx.contentResolver.takePersistableUriPermission(
                                u, Intent.FLAG_GRANT_READ_URI_PERMISSION
                            )
                        }
                        readTrack(ctx, u)
                    }
                }
                addTracks(read)
                loading = false
            }
        }
    }

    val folderLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { tree ->
        if (tree != null) {
            scope.launch {
                runCatching {
                    ctx.contentResolver.takePersistableUriPermission(
                        tree, Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
                loadingText = "Сканирую папку с альбомом…"
                loading = true
                val read = withContext(Dispatchers.IO) { scanFolder(ctx, tree) }
                loading = false
                if (read.isEmpty()) {
                    Toast.makeText(ctx, "В папке нет аудиофайлов", Toast.LENGTH_SHORT).show()
                } else {
                    addTracks(read)
                }
            }
        }
    }

    // Музыка стартует, когда пластинка достана и игла опущена
    fun releasePending() {
        if (pendingPlay) {
            pendingPlay = false
            player.play()
        }
    }

    fun playIndex(i: Int) {
        if (i < 0 || i >= tracks.size) return
        reversing = false
        pendingPlay = !user.manual
        player.pause()
        player.seekTo(i, 0L)
        currentId = tracks[i].uri.toString()
        showNow = true
    }

    fun playTrack(t: Track) = playIndex(tracks.indexOf(t))

    fun playAlbum(a: Album) {
        if (a.id == current?.albumId) {
            showNow = true
        } else {
            playIndex(tracks.indexOf(a.tracks.first()))
        }
    }

    fun playAlbumFromStart(a: Album) = playIndex(tracks.indexOf(a.tracks.first()))

    fun shuffleAlbum(a: Album) {
        player.shuffleModeEnabled = true
        playIndex(tracks.indexOf(a.tracks.random()))
    }

    // Следующий / предыдущий трек. Если альбом сменился, пластинку достают заново.
    fun skip(next: Boolean) {
        reversing = false
        if (!next && player.currentPosition > 3000L) {
            player.seekTo(0L)
            return
        }
        val oldAlbum = current?.albumId
        if (next) player.seekToNextMediaItem() else player.seekToPreviousMediaItem()
        val newId = player.currentMediaItem?.mediaId
        val newAlbum = tracks.firstOrNull { it.uri.toString() == newId }?.albumId
        if (showNow && newAlbum != null && newAlbum != oldAlbum) {
            pendingPlay = !user.manual
            player.pause()
        } else {
            pendingPlay = false
            player.play()
        }
    }

    fun scratchBy(deltaMs: Long) {
        val dur = player.duration
        val target = (player.currentPosition + deltaMs).coerceAtLeast(0L)
        player.seekTo(if (dur > 0) minOf(target, dur - 100L).coerceAtLeast(0L) else target)
    }

    fun removeAlbum(a: Album) {
        val idxs = tracks.indices.filter { tracks[it].albumId == a.id }
        for (i in idxs.asReversed()) {
            if (i < player.mediaItemCount) player.removeMediaItem(i)
            tracks.removeAt(i)
        }
        a.tracks.forEach { user.removeFav(it.uri.toString()) }
        if (openAlbumId == a.id) openAlbumId = null
        saveLibrary(ctx, tracks)
    }

    fun toggle() {
        reversing = false
        pendingPlay = false
        if (player.isPlaying) player.pause() else player.play()
    }

    fun doPlay() {
        if (user.manual && showNow && !recordOut) {
            Toast.makeText(ctx, "Сначала достаньте пластинку из конверта", Toast.LENGTH_SHORT).show()
            return
        }
        reversing = false
        pendingPlay = false
        player.play()
    }

    fun doPause() {
        reversing = false
        pendingPlay = false
        player.pause()
    }

    fun toggleReverse() {
        if (reversing) {
            reversing = false
            if (resumeAfter) player.play()
        } else {
            resumeAfter = player.isPlaying || pendingPlay
            pendingPlay = false
            reversing = true
        }
    }

    fun needleLift() {
        reversing = false
        pendingPlay = false
        player.pause()
    }

    // Игла лежит на всей пластинке-альбоме: место на канавках = трек и время в нём
    fun needleDrop(frac: Float) {
        reversing = false
        pendingPlay = false
        val alb = curAlbum
        if (alb == null) {
            player.play()
            return
        }
        val total = alb.tracks.sumOf { effDur(it) }
        var t = (frac * total).toLong()
        var idx = alb.tracks.lastIndex
        for ((i, tr) in alb.tracks.withIndex()) {
            val d = effDur(tr)
            if (t < d) {
                idx = i
                break
            }
            t -= d
        }
        t = t.coerceAtMost((effDur(alb.tracks[idx]) - 1500L).coerceAtLeast(0L))
        val flat = tracks.indexOf(alb.tracks[idx])
        if (flat >= 0) player.seekTo(flat, t.coerceAtLeast(0L))
        player.play()
    }

    fun cycleRepeat() {
        player.repeatMode = when (player.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
    }

    fun closeNow() {
        showNow = false
        recordOut = false
        if (reversing) {
            reversing = false
            if (resumeAfter) player.play()
        }
        releasePending()
    }

    // страховка: если анимация не вызвала старт, пластинка всё равно заиграет
    LaunchedEffect(pendingPlay) {
        if (pendingPlay) {
            delay(4500)
            releasePending()
        }
    }

    // звук помещения: только когда не играет музыка и приложение на экране
    val lifecycleOwner = ctx as? androidx.lifecycle.LifecycleOwner
    DisposableEffect(lifecycleOwner) {
        val obs = object : androidx.lifecycle.LifecycleEventObserver {
            override fun onStateChanged(
                source: androidx.lifecycle.LifecycleOwner,
                event: androidx.lifecycle.Lifecycle.Event
            ) {
                if (event == androidx.lifecycle.Lifecycle.Event.ON_STOP) appVisible = false
                if (event == androidx.lifecycle.Lifecycle.Event.ON_START) appVisible = true
            }
        }
        lifecycleOwner?.lifecycle?.addObserver(obs)
        onDispose {
            lifecycleOwner?.lifecycle?.removeObserver(obs)
            UiSounds.setAmbience(false)
        }
    }
    LaunchedEffect(isPlaying, appVisible, user.sounds, user.ambience) {
        UiSounds.setAmbience(appVisible && !isPlaying)
    }

    BackHandler(enabled = settingsOpen) { settingsOpen = false }
    BackHandler(enabled = showNow && picker == null) { closeNow() }
    BackHandler(enabled = eqOpen) { eqOpen = false }
    BackHandler(enabled = openAlbumId != null && !showNow && !eqOpen && picker == null) {
        openAlbumId = null
    }

    val pickerTrack = picker
    if (pickerTrack != null) {
        BackHandler { picker = null }
        CoverPicker(pickerTrack, onBack = { picker = null }) { imageUrl ->
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        val bytes = URL(imageUrl).openStream().use { it.readBytes() }
                        saveCover(coverFile(ctx, pickerTrack), bytes)
                    }.isSuccess
                }
                if (!ok) Toast.makeText(ctx, "Не удалось скачать картинку", Toast.LENGTH_SHORT).show()
                coverVersion++
                if (ok) refreshArtwork(pickerTrack.albumId)
                picker = null
            }
        }
    } else {
        val openAlbum = openAlbumId?.let { albumById[it] }
        val favTracks = user.favorites.mapNotNull { byId[it] }
        val histTracks = user.history.mapNotNull { byId[it] }
        val recentAlbums = histTracks.map { it.albumId }.distinct()
            .mapNotNull { id -> albumById[id] }.take(10)
        val curAlbumId = current?.albumId

        Box(Modifier.fillMaxSize().storeWall(bg)) {
            Column(Modifier.fillMaxSize()) {
                Column(Modifier.weight(1f).statusBarsPadding()) {
                    StoreHeader(
                        albums.size,
                        onEq = { eqOpen = true },
                        onSettings = { settingsOpen = true },
                        onAddAlbum = { folderLauncher.launch(null) },
                        onAddFiles = { importLauncher.launch(arrayOf("audio/*")) }
                    )
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        if (openAlbum != null) {
                            AlbumScreen(
                                album = openAlbum, version = coverVersion, user = user,
                                currentId = currentId, isPlaying = isPlaying,
                                onBack = { openAlbumId = null },
                                onPlayAlbum = { playAlbumFromStart(openAlbum) },
                                onShuffleAlbum = { shuffleAlbum(openAlbum) },
                                onPlayTrack = { playTrack(it) },
                                onCoverWeb = { picker = openAlbum.tracks.first() },
                                vinylStyleIdx = user.vinylStyle[openAlbum.id] ?: 0,
                                onVinylStyle = { user.updateVinylStyle(openAlbum.id, it) },
                                onRemove = { removeAlbum(openAlbum) },
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            when (tab) {
                                0 -> StoreHome(
                                    albums = albums, newest = remember(albums) { albums.takeLast(10).reversed() },
                                    recent = recentAlbums, currentAlbumId = curAlbumId,
                                    isPlaying = isPlaying, version = coverVersion,
                                    onOpen = { openAlbumId = it.id },
                                    onAddAlbum = { folderLauncher.launch(null) },
                                    onAddFiles = { importLauncher.launch(arrayOf("audio/*")) },
                                    modifier = Modifier.fillMaxSize()
                                )
                                1 -> if (albums.isEmpty()) {
                                    EmptyState(
                                        onAlbum = { folderLauncher.launch(null) },
                                        onFiles = { importLauncher.launch(arrayOf("audio/*")) }
                                    )
                                } else {
                                    Crate(
                                        albums, curAlbumId, isPlaying, coverVersion,
                                        onPlay = { albums.getOrNull(it)?.let { a -> playAlbum(a) } },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                2 -> SearchScreen(
                                    query = query, onQuery = { query = it }, tracks = tracks,
                                    albums = albums, user = user, version = coverVersion,
                                    currentId = currentId, isPlaying = isPlaying,
                                    onOpenAlbum = { openAlbumId = it.id },
                                    onPlay = { playTrack(it) },
                                    modifier = Modifier.fillMaxSize()
                                )
                                3 -> FavoritesScreen(
                                    favTracks, user, coverVersion, currentId, isPlaying,
                                    onPlay = { playTrack(it) }, modifier = Modifier.fillMaxSize()
                                )
                                else -> HistoryScreen(
                                    histTracks, user, coverVersion, currentId, isPlaying,
                                    onPlay = { playTrack(it) }, modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = current != null && !showNow,
                    enter = expandVertically(tween(300)) + fadeIn(),
                    exit = shrinkVertically(tween(250)) + fadeOut()
                ) {
                    current?.let {
                        Box(Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                            MiniPlayer(
                                it, coverFile(ctx, it), coverVersion, isPlaying, labelColor, discColor,
                                onOpen = { showNow = true }, onToggle = { toggle() }
                            )
                        }
                    }
                }
                BottomNav(tab) {
                    tab = it
                    openAlbumId = null
                }
            }

            AnimatedVisibility(
                visible = showNow && current != null,
                enter = slideInVertically(tween(450)) { it } + fadeIn(),
                exit = slideOutVertically(tween(350)) { it } + fadeOut()
            ) {
                current?.let { cur ->
                    NowPlaying(
                        track = cur, file = coverFile(ctx, cur), version = coverVersion,
                        isPlaying = isPlaying, waiting = pendingPlay, reversing = reversing,
                        positionOf = { position }, durationOf = { duration },
                        albumDurs = curAlbum?.tracks?.map { effDur(it) } ?: listOf(effDur(cur)),
                        trackIdx = curAlbum?.tracks?.indexOf(cur)?.coerceAtLeast(0) ?: 0,
                        tint = bg, labelColor = labelColor, discColor = discColor,
                        vinylStyleIdx = curStyle, manual = user.manual, recordOut = recordOut,
                        isFav = user.isFav(cur.uri.toString()),
                        shuffleOn = shuffleOn, repeatMode = repeatMode,
                        onClose = { closeNow() },
                        onCoverWeb = {
                            releasePending()
                            picker = cur
                        },
                        onVinylStyle = { user.updateVinylStyle(cur.albumId, it) },
                        onEq = { eqOpen = true },
                        onFav = { user.toggleFav(cur.uri.toString()) },
                        onShuffle = { player.shuffleModeEnabled = !player.shuffleModeEnabled },
                        onRepeat = { cycleRepeat() },
                        onPlay = { doPlay() },
                        onPause = { doPause() },
                        onReverse = { toggleReverse() },
                        onNext = { skip(true) },
                        onPrev = { skip(false) },
                        onSeek = { ms -> player.seekTo(ms) },
                        onPulled = { releasePending() },
                        onRecordOut = { recordOut = it },
                        onScratch = { d -> scratchBy(d) },
                        onNeedleLift = { needleLift() },
                        onNeedleDrop = { f -> needleDrop(f) }
                    )
                }
            }

            AnimatedVisibility(
                visible = eqOpen,
                enter = slideInVertically(tween(350)) { it } + fadeIn(),
                exit = slideOutVertically(tween(300)) { it } + fadeOut()
            ) {
                EqualizerPanel(fx) { eqOpen = false }
            }

            AnimatedVisibility(
                visible = settingsOpen,
                enter = slideInVertically(tween(350)) { it } + fadeIn(),
                exit = slideOutVertically(tween(300)) { it } + fadeOut()
            ) {
                SettingsPanel(user) { settingsOpen = false }
            }

            LoadingOverlay(loading, loadingText)
        }
    }
}
