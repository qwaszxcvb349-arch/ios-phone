package com.hamo.iosphone.apps

import android.app.Activity
import android.content.Intent
import android.graphics.BitmapFactory
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.hamo.iosphone.ui.IosTopBar
import com.hamo.iosphone.ui.IosType
import com.hamo.iosphone.ui.LocalIos
import com.hamo.iosphone.ui.tr

@Composable
fun CameraApp(onClose: () -> Unit) {
    val context = LocalContext.current
    val colors = LocalIos.current
    var bitmap by remember { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            val image = data?.extras?.get("data") as? android.graphics.Bitmap
            bitmap = image?.asImageBitmap()
        }
    }

    Column(Modifier.fillMaxSize().background(Color.Black)) {
        IosTopBar(title = tr("كاميرا", "Camera"), onBack = onClose)
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            val current = bitmap
            if (current != null) {
                Image(bitmap = current, contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(tr("الكاميرا بتفتح من تطبيق الكاميرا بتاع الجهاز", "Opens your device camera app"), style = IosType.body, color = Color.White.copy(alpha = 0.8f))
                    Spacer(Modifier.height(16.dp))
                    Box(
                        Modifier
                            .size(74.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable {
                                val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                                runCatching { launcher.launch(intent) }
                            }
                            .testTag("cameraCapture")
                    )
                }
            }
        }
    }
}
