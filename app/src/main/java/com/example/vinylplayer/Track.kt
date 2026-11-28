package com.example.vinylplayer

import android.Manifest
import android.graphics.Bitmap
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

@Immutable
data class Track(
    val uri: Uri, val title: String, val artist: String, val album: String,
    val albumId: String, val no: Int = 0, val durMs: Long = 0L
)

@Immutable
data class Album(val id: String, val title: String, val artist: String, val tracks: List<Track>)

const val UNKNOWN_ARTIST = "Неизвестный исполнитель"
const val UNKNOWN_ALBUM = "Неизвестный альбом"

fun effDur(t: Track): Long = if (t.durMs > 0) t.durMs else 180_000L

// Треки одного альбома (по albumId) собираются в одну пластинку
fun groupAlbums(list: List<Track>): List<Album> =
    list.groupBy { it.albumId }.map { (id, ts) ->
        val artists = ts.map { it.artist }.distinct()
        val first = ts.first()
        val title = if (ts.size == 1 && first.album == UNKNOWN_ALBUM) first.title else first.album
        Album(id, title, if (artists.size == 1) artists[0] else "Разные исполнители", ts)
    }

private fun sha16(s: String): String =
    java.security.MessageDigest.getInstance("SHA-1").digest(s.toByteArray())
        .joinToString("") { "%02x".format(it) }.take(16)

// путь к файлу обложки считается один раз на альбом (раньше — при каждой перерисовке списка)
private val coverCache = java.util.concurrent.ConcurrentHashMap<String, File>()

// Обложка хранится на альбом (по albumId): у одиночных файлов без тегов альбом свой, у папок общий
fun albumCoverFile(ctx: Context, albumId: String): File =
    coverCache.getOrPut(albumId) { File(ctx.filesDir, "c_${sha16(albumId)}.jpg") }

fun coverFile(ctx: Context, t: Track): File = albumCoverFile(ctx, t.albumId)

// Обложки уменьшаем до 1000 px: меньше памяти и места, быстрее списки, уведомление и виджет
fun saveCover(dest: File, bytes: ByteArray) {
    runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        val big = maxOf(bounds.outWidth, bounds.outHeight)
        if (bounds.outWidth <= 0 || big <= 1000) {
            dest.writeBytes(bytes)
            return
        }
        var sample = 1
        while (big / sample > 1000) sample *= 2
        val bmp = BitmapFactory.decodeByteArray(
            bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = sample }
        )
        if (bmp == null) {
            dest.writeBytes(bytes)
            return
        }
        dest.outputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        bmp.recycle()
    }.onFailure { runCatching { dest.writeBytes(bytes) } }
}

// Для уже добавленных треков: переносим старую обложку альбома (если альбом известен)
// или достаём обложку из тегов файла. Если обложки нет, ставим метку и больше не открываем файл.
// Возвращает true, если файл создан.
fun ensureCover(ctx: Context, t: Track): Boolean {
    val f = coverFile(ctx, t)
    if (f.exists()) return false
    val none = File(ctx.filesDir, "n_${sha16(t.uri.toString())}.none")
    if (none.exists()) return false
    if (t.artist != UNKNOWN_ARTIST && t.album != UNKNOWN_ALBUM) {
        val old = File(ctx.filesDir, "cover_${(t.artist + "|" + t.album).hashCode()}.jpg")
        if (old.exists()) {
            runCatching { old.copyTo(f) }
            if (f.exists()) return true
        }
    }
    val r = MediaMetadataRetriever()
    return try {
        r.setDataSource(ctx, t.uri)
        val b = r.embeddedPicture
        if (b != null) {
            saveCover(f, b)
            true
        } else {
            runCatching { none.createNewFile() }
            false
        }
    } catch (e: Exception) {
        false
    } finally {
        runCatching { r.release() }
    }
}

// Параллельное чтение тегов (4 потока): сканирование папки с альбомом идёт заметно быстрее
private val ioPool: java.util.concurrent.ExecutorService =
    java.util.concurrent.Executors.newFixedThreadPool(4) { r -> Thread(r).apply { isDaemon = true } }

fun <T, R> parallelMap(items: List<T>, transform: (T) -> R): List<R> {
    if (items.size < 3) return items.map(transform)
    val futures = items.map { item -> ioPool.submit(java.util.concurrent.Callable { transform(item) }) }
    return futures.map { it.get() }
}

fun mediaItem(ctx: Context, t: Track): MediaItem {
    val f = coverFile(ctx, t)
    val md = MediaMetadata.Builder()
        .setTitle(t.title).setArtist(t.artist).setAlbumTitle(t.album)
    if (f.exists()) md.setArtworkUri(Uri.fromFile(f))
    return MediaItem.Builder()
        .setUri(t.uri).setMediaId(t.uri.toString()).setMediaMetadata(md.build()).build()
}

fun fmt(ms: Long): String {
    val s = (ms / 1000).coerceAtLeast(0)
    return "%d:%02d".format(s / 60, s % 60)
}

fun fileName(ctx: Context, uri: Uri): String {
    var n: String? = null
    runCatching {
        ctx.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { c -> if (c.moveToFirst()) n = c.getString(0) }
    }
    return (n ?: "Трек").substringBeforeLast('.')
}

fun readTrack(
    ctx: Context, uri: Uri,
    forcedAlbumId: String? = null, fallbackAlbum: String? = null, nameHint: String? = null
): Track {
    val r = MediaMetadataRetriever()
    // имя файла запрашиваем только если нет тега названия (лишний запрос к системе на каждый файл)
    fun name(): String = (nameHint ?: fileName(ctx, uri)).substringBeforeLast('.')
    return try {
        r.setDataSource(ctx, uri)
        fun tag(key: Int): String? = r.extractMetadata(key)?.trim()?.takeIf { it.isNotEmpty() }
        val title = tag(MediaMetadataRetriever.METADATA_KEY_TITLE) ?: name()
        val artist = tag(MediaMetadataRetriever.METADATA_KEY_ALBUMARTIST)
            ?: tag(MediaMetadataRetriever.METADATA_KEY_ARTIST) ?: UNKNOWN_ARTIST
        val albumTag = tag(MediaMetadataRetriever.METADATA_KEY_ALBUM)
        val album = albumTag ?: fallbackAlbum ?: UNKNOWN_ALBUM
        val no = tag(MediaMetadataRetriever.METADATA_KEY_CD_TRACK_NUMBER)
            ?.substringBefore('/')?.trim()?.toIntOrNull() ?: 0
        val dur = tag(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
        val albumId = forcedAlbumId
            ?: if (albumTag != null && artist != UNKNOWN_ARTIST) "tag:$artist|$albumTag" else uri.toString()
        val t = Track(uri, title, artist, album, albumId, no, dur)
        val f = coverFile(ctx, t)
        if (!f.exists()) r.embeddedPicture?.let { saveCover(f, it) }
        t
    } catch (e: Exception) {
        Track(uri, name(), UNKNOWN_ARTIST, fallbackAlbum ?: UNKNOWN_ALBUM, forcedAlbumId ?: uri.toString())
    } finally {
        runCatching { r.release() }
    }
}

fun readDuration(ctx: Context, uri: Uri): Long {
    val r = MediaMetadataRetriever()
    return try {
        r.setDataSource(ctx, uri)
        r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
    } catch (e: Exception) {
        0L
    } finally {
        runCatching { r.release() }
    }
}

fun readDurations(ctx: Context, uris: List<Uri>): Map<Uri, Long> =
    uris.zip(parallelMap(uris) { readDuration(ctx, it) }).toMap()

private val AUDIO_EXT = setOf("mp3", "flac", "m4a", "aac", "ogg", "opus", "wav", "wma", "aiff", "alac")
private val IMAGE_EXT = setOf("jpg", "jpeg", "png")
private val COVER_NAMES = setOf("cover", "folder", "front", "album", "artwork")

private class ReadJob(val uri: Uri, val albumId: String, val dirName: String, val name: String)

// Папка = альбом. Вложенные папки с музыкой становятся отдельными альбомами.
fun scanFolder(ctx: Context, tree: Uri): List<Track> {
    val jobs = mutableListOf<ReadJob>()
    val resolver = ctx.contentResolver
    val rootId = DocumentsContract.getTreeDocumentId(tree)
    var rootName = rootId.substringAfterLast(':').substringAfterLast('/')
    runCatching {
        resolver.query(
            DocumentsContract.buildDocumentUriUsingTree(tree, rootId),
            arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null
        )?.use { c ->
            if (c.moveToFirst()) c.getString(0)?.let { rootName = it }
        }
    }

    fun walk(docId: String, dirName: String) {
        val files = mutableListOf<Pair<Uri, String>>()
        val images = mutableListOf<Pair<Uri, String>>()
        val dirs = mutableListOf<Pair<String, String>>()
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, docId)
        runCatching {
            resolver.query(
                children,
                arrayOf(
                    DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                    DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                    DocumentsContract.Document.COLUMN_MIME_TYPE
                ), null, null, null
            )?.use { c ->
                while (c.moveToNext()) {
                    val id = c.getString(0) ?: continue
                    val name = c.getString(1) ?: ""
                    val mime = c.getString(2) ?: ""
                    val ext = name.substringAfterLast('.', "").lowercase()
                    val docUri = DocumentsContract.buildDocumentUriUsingTree(tree, id)
                    when {
                        mime == DocumentsContract.Document.MIME_TYPE_DIR -> dirs += id to name
                        mime.startsWith("audio/") || ext in AUDIO_EXT -> files += docUri to name
                        mime.startsWith("image/") || ext in IMAGE_EXT -> images += docUri to name
                    }
                }
            }
        }
        if (files.isNotEmpty()) {
            val albumId = "dir:$docId"
            val img = images.firstOrNull { it.second.substringBeforeLast('.').lowercase() in COVER_NAMES }
            if (img != null) {
                val cf = albumCoverFile(ctx, albumId)
                if (!cf.exists()) {
                    runCatching {
                        resolver.openInputStream(img.first)?.use { it.readBytes() }
                            ?.let { saveCover(cf, it) }
                    }
                }
            }
            files.sortedBy { it.second.lowercase() }.forEach { (u, n) ->
                jobs += ReadJob(u, albumId, dirName, n)
            }
        }
        dirs.sortedBy { it.second.lowercase() }.forEach { (id, name) -> walk(id, name) }
    }

    walk(rootId, rootName)
    // теги читаются параллельно, порядок файлов сохраняется
    return parallelMap(jobs) { j -> readTrack(ctx, j.uri, j.albumId, j.dirName, j.name) }
}

fun saveLibrary(ctx: Context, list: List<Track>) {
    val arr = JSONArray()
    list.forEach {
        arr.put(
            JSONObject().put("u", it.uri.toString()).put("t", it.title)
                .put("a", it.artist).put("b", it.album)
                .put("i", it.albumId).put("n", it.no).put("d", it.durMs)
        )
    }
    ctx.getSharedPreferences("lib", Context.MODE_PRIVATE)
        .edit().putString("tracks", arr.toString()).apply()
}

fun loadLibrary(ctx: Context): List<Track> {
    val s = ctx.getSharedPreferences("lib", Context.MODE_PRIVATE)
        .getString("tracks", null) ?: return emptyList()
    return runCatching {
        val arr = JSONArray(s)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            val uri = o.getString("u")
            val artist = o.getString("a")
            val album = o.getString("b")
            // у старых записей нет albumId: группируем по тегам, иначе трек остаётся отдельной пластинкой
            val albumId = o.optString("i", "").ifEmpty {
                if (artist != UNKNOWN_ARTIST && album != UNKNOWN_ALBUM) "tag:$artist|$album" else uri
            }
            Track(
                Uri.parse(uri), o.getString("t"), artist, album,
                albumId, o.optInt("n", 0), o.optLong("d", 0L)
            )
        }
    }.getOrDefault(emptyList())
        .let { l -> l.groupBy { it.albumId }.values.flatMap { g -> g.sortedBy { it.no } } }
}

fun dominantColor(f: File): Color? {
    if (!f.exists()) return null
    val opts = BitmapFactory.Options().apply { inSampleSize = 32 }
    val bmp = BitmapFactory.decodeFile(f.path, opts) ?: return null
    var r = 0L
    var g = 0L
    var b = 0L
    var n = 0
    for (x in 0 until bmp.width) for (y in 0 until bmp.height) {
        val p = bmp.getPixel(x, y)
        r += (p shr 16) and 0xFF
        g += (p shr 8) and 0xFF
        b += p and 0xFF
        n++
    }
    bmp.recycle()
    return if (n == 0) null else Color((r / n).toInt(), (g / n).toInt(), (b / n).toInt())
}
