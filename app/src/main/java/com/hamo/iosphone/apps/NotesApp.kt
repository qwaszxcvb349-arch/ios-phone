package com.hamo.iosphone.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.hamo.iosphone.ui.CcGlyph
import com.hamo.iosphone.ui.CcGlyphView
import com.hamo.iosphone.ui.IosTopBar
import com.hamo.iosphone.ui.IosType
import com.hamo.iosphone.ui.LocalIos
import com.hamo.iosphone.ui.tr
import com.hamo.iosphone.util.NotesRepo
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotesApp(onClose: () -> Unit) {
    val context = LocalContext.current
    val colors = LocalIos.current
    var notes by remember { mutableStateOf(NotesRepo.load(context)) }
    var editing by remember { mutableStateOf<NotesRepo.Note?>(null) }
    var creating by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(colors.bg)) {
        IosTopBar(
            title = tr("ملاحظات", "Notes"),
            onBack = onClose,
            trailing = {
                Box(
                    Modifier.size(34.dp).clip(CircleShape).clickable { creating = true }.testTag("notesAdd"),
                    contentAlignment = Alignment.Center
                ) { CcGlyphView(CcGlyph.PLUS, 16.dp, colors.orange) }
            }
        )
        if (notes.isEmpty()) {
            Column(Modifier.fillMaxSize().padding(30.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(tr("مفيش ملاحظات", "No notes yet"), style = IosType.headline, color = colors.secondary)
                Spacer(Modifier.height(6.dp))
                Text(tr("اضغط + لكتابة أول ملاحظة", "Tap + to write your first note"), style = IosType.footnote, color = colors.tertiary)
            }
        } else {
            LazyColumn(Modifier.fillMaxSize()) {
                items(notes, key = { it.id }) { note ->
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clickable { editing = note }
                            .padding(horizontal = 18.dp, vertical = 12.dp)
                    ) {
                        Text(note.title.ifBlank { tr("بدون عنوان", "Untitled") }, style = IosType.headline, color = colors.text)
                        Text(
                            note.body.take(60),
                            style = IosType.footnote,
                            color = colors.secondary,
                            maxLines = 1
                        )
                        Text(
                            SimpleDateFormat("d MMM · H:mm", Locale.US).format(Date(note.updatedAt)),
                            style = IosType.caption,
                            color = colors.tertiary
                        )
                    }
                    Box(Modifier.fillMaxWidth().padding(start = 18.dp).height(0.6.dp).background(colors.separator))
                }
            }
        }
    }

    if (creating || editing != null) {
        val current = editing
        NoteEditor(
            initialTitle = current?.title ?: "",
            initialBody = current?.body ?: "",
            onDismiss = { creating = false; editing = null },
            onSave = { title, body ->
                val updated = if (current == null) {
                    notes + NotesRepo.Note(
                        id = System.currentTimeMillis().toString(),
                        title = title,
                        body = body,
                        updatedAt = System.currentTimeMillis()
                    )
                } else {
                    notes.map {
                        if (it.id == current.id) it.copy(title = title, body = body, updatedAt = System.currentTimeMillis()) else it
                    }
                }
                NotesRepo.save(context, updated)
                notes = updated
                creating = false
                editing = null
            },
            onDelete = current?.let {
                {
                    val updated = notes.filter { n -> n.id != it.id }
                    NotesRepo.save(context, updated)
                    notes = updated
                    editing = null
                }
            }
        )
    }
}

@Composable
private fun NoteEditor(
    initialTitle: String,
    initialBody: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
    onDelete: (() -> Unit)?,
) {
    val colors = LocalIos.current
    var title by remember { mutableStateOf(initialTitle) }
    var body by remember { mutableStateOf(initialBody) }
    Box(
        Modifier
            .fillMaxSize()
            .background(colors.bg)
            .clickable(indication = null, interactionSource = androidx.compose.foundation.interaction.MutableInteractionSource()) {}
    ) {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            Row(
                Modifier.fillMaxWidth().height(46.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    tr("ملاحظات", "Notes"),
                    style = IosType.headline,
                    color = colors.orange,
                    modifier = Modifier.clickable { onSave(title, body) }.padding(vertical = 8.dp).testTag("noteSave")
                )
                if (onDelete != null) {
                    Text(
                        tr("حذف", "Delete"),
                        style = IosType.body,
                        color = colors.red,
                        modifier = Modifier.clickable { onDelete() }.padding(vertical = 8.dp)
                    )
                } else {
                    Spacer(Modifier.size(1.dp))
                }
            }
            Text(
                SimpleDateFormat("d MMMM yyyy  H:mm", Locale("ar")).format(Date()),
                style = IosType.caption,
                color = colors.tertiary,
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
            )
            BasicTextField(
                value = title,
                onValueChange = { title = it },
                singleLine = true,
                textStyle = IosType.title.copy(color = colors.text),
                cursorBrush = SolidColor(colors.orange),
                modifier = Modifier.fillMaxWidth().testTag("noteTitle")
            )
            Spacer(Modifier.height(10.dp))
            BasicTextField(
                value = body,
                onValueChange = { body = it },
                textStyle = IosType.body.copy(color = colors.text),
                cursorBrush = SolidColor(colors.orange),
                modifier = Modifier.fillMaxWidth().weight(1f).testTag("noteBody")
            )
        }
    }
}
