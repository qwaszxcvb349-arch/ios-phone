package com.hamo.iosphone.apps

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.hamo.iosphone.ui.CcGlyph
import com.hamo.iosphone.ui.CcGlyphView
import com.hamo.iosphone.ui.IosTopBar
import com.hamo.iosphone.ui.IosType
import com.hamo.iosphone.ui.LocalIos
import com.hamo.iosphone.ui.PermissionCard
import com.hamo.iosphone.ui.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class PhotoItem(val id: Long, val uri: android.net.Uri, val date: Long)

@Composable
fun PhotosApp(onClose: () -> Unit) {
    val context = LocalContext.current
    val colors = LocalIos.current
    val permission = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_IMAGES else Manifest.permission.READ_EXTERNAL_STORAGE
    var granted by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED) }
    var photos by remember { mutableStateOf<List<PhotoItem>>(emptyList()) }
    var fullscreen by remember { mutableStateOf<PhotoItem?>(null) }
    var bitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it }

    LaunchedEffect(granted) {
        if (granted) {
            photos = withContext(Dispatchers.IO) {
                val out = mutableListOf<PhotoItem>()
                runCatching {
                    context.contentResolver.query(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                        arrayOf(MediaStore.Images.Media._ID, MediaStore.Images.Media.DATE_ADDED),
                        null, null,
                        MediaStore.Images.Media.DATE_ADDED + " DESC"
                    )?.use { cursor ->
                        while (cursor.moveToNext() && out.size < 300) {
                            val id = cursor.getLong(0)
                            val uri = android.content.ContentUris.withAppendedId(
                                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id
                            )
                            out.add(PhotoItem(id, uri, cursor.getLong(1)))
                        }
                    }
                }
                out
            }
        }
    }

    LaunchedEffect(fullscreen) {
        val item = fullscreen ?: return@LaunchedEffect
        bitmap = withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.openInputStream(item.uri)?.use { stream ->
                    android.graphics.BitmapFactory.decodeStream(stream)?.let { bmp ->
                        val scale = 1080f / maxOf(bmp.width, bmp.height)
                        val scaled = if (scale < 1f) android.graphics.Bitmap.createScaledBitmap(
                            bmp, (bmp.width * scale).toInt().coerceAtLeast(1), (bmp.height * scale).toInt().coerceAtLeast(1), true
                        ) else bmp
                        scaled.asImageBitmap()
                    }
                }
            }.getOrNull()
        }
    }

    Column(Modifier.fillMaxSize().background(colors.bg)) {
        IosTopBar(title = tr("الصور", "Photos"), onBack = { if (fullscreen != null) fullscreen = null else onClose() })
        val current = fullscreen
        if (current != null) {
            Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
                val image = bitmap
                if (image != null) {
                    Image(bitmap = image, contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
                }
                Box(
                    Modifier.align(Alignment.BottomCenter).padding(20.dp)
                ) {
                    Text(
                        tr("مشاركة", "Share"),
                        style = IosType.headline,
                        color = Color.White,
                        modifier = Modifier
                            .clickable {
                                com.hamo.iosphone.util.Intents.shareUri(context, current.uri, "image/*")
                            }
                            .padding(12.dp)
                            .testTag("photoShare")
                    )
                }
            }
            return@Column
        }
        if (!granted) {
            PermissionCard(
                title = tr("محتاج صلاحية الصور", "Photos permission needed"),
                message = tr("عشان نعرض صورك من المعرض", "To show photos from your gallery"),
                actionLabel = tr("منح الصلاحية", "Allow"),
                onAction = { launcher.launch(permission) }
            )
            return@Column
        }
        if (photos.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CcGlyphView(CcGlyph.SEARCH, 30.dp, colors.tertiary)
                    Text(tr("مفيش صور", "No photos"), style = IosType.headline, color = colors.secondary)
                }
            }
            return@Column
        }
        val sections = remember(photos) {
            photos.groupBy { monthLabel(it.date) }.toList()
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxSize().testTag("photosGrid"),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 20.dp)
        ) {
            sections.forEach { (label, list) ->
                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                    Text(
                        label,
                        style = IosType.headline,
                        color = colors.text,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)
                    )
                }
                items(list, key = { it.id }) { photo ->
                    PhotoThumb(photo) { fullscreen = photo }
                }
            }
        }
    }
}

private fun monthLabel(epochSeconds: Long): String {
    val locale = if (com.hamo.iosphone.data.Prefs.arabic) java.util.Locale("ar") else java.util.Locale.US
    val fmt = java.text.SimpleDateFormat("MMMM yyyy", locale)
    return fmt.format(java.util.Date(epochSeconds * 1000L))
}

@Composable
private fun PhotoThumb(photo: PhotoItem, onClick: () -> Unit) {
    val context = LocalContext.current
    var image by remember(photo.id) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(photo.id) {
        image = withContext(Dispatchers.IO) {
            runCatching {
                val options = android.graphics.BitmapFactory.Options().apply { inSampleSize = 8 }
                context.contentResolver.openInputStream(photo.uri)?.use { stream ->
                    android.graphics.BitmapFactory.decodeStream(stream, null, options)?.let {
                        it.asImageBitmap()
                    }
                }
            }.getOrNull()
        }
    }
    Box(
        Modifier
            .aspectRatio(1f)
            .fillMaxWidth()
            .background(Color(0xFF1C1C1E))
            .clickable { onClick() }
    ) {
        val bitmap = image
        if (bitmap != null) {
            Image(bitmap = bitmap, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        }
    }
}
