package com.stephenmorris.recorder.notes

import android.content.ActivityNotFoundException
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewModelScope
import com.stephenmorris.recorder.platform.Recorder
import com.stephenmorris.recorder.platform.RecorderViewModel
import com.stephenmorris.recorder.ui.SCREEN_MARGIN
import com.stephenmorris.recorder.ui.ScreenFrame
import com.stephenmorris.recorder.ui.backButton
import com.thelightphone.lp3Keyboard.textentry.TextEntryAction
import com.thelightphone.lp3Keyboard.textentry.TextEntryIcon
import com.thelightphone.lp3Keyboard.textentry.TextEntryMode
import com.thelightphone.lp3Keyboard.textentry.TextEntryPosition
import com.thelightphone.lp3Keyboard.textentry.TextEntryRequest
import com.thelightphone.sdk.LightScreen
import com.thelightphone.sdk.SealedLightActivity
import com.thelightphone.sdk.SealedLightContext
import com.thelightphone.sdk.ui.LightScrollView
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.LightTopBar
import com.thelightphone.sdk.ui.LightTopBarCenter
import com.thelightphone.sdk.ui.lightClickable
import kotlinx.coroutines.launch

/** The Notes screen's view model. */
class NotesViewModel(private val context: SealedLightContext) : RecorderViewModel<Unit>(context) {

    /**
     * Edits the notes in LightOS's system keyboard (spec §12), or calls [fallback] to open [NotesEditorScreen] where
     * LightOS has none. Back and DONE both save; only the system's own back gesture, if the keyboard treats it as a
     * cancel, leaves the notes as they were.
     */
    fun editNotes(fallback: () -> Unit) {
        val ready = ready.value ?: return
        if (context.textEntry.isKeyboardAvailable == false) return fallback()
        viewModelScope.launch {
            val result = try {
                context.textEntry.enterText(ready.model.song.notes, NOTES_ENTRY)
            } catch (_: ActivityNotFoundException) {
                return@launch fallback()
            }
            result?.let { ready.editing.setNotes(it.text) }
        }
    }

    private companion object {
        /** Multi-line, so the text scrolls and return starts a new line. Unlike the SDK's editText, back saves. */
        val NOTES_ENTRY = TextEntryRequest(
            title = "Notes",
            mode = TextEntryMode.Multi,
            actions = listOf(
                TextEntryAction("back", TextEntryPosition.TopLeft, TextEntryAction.Content.Icon(TextEntryIcon.Back), "Back"),
                TextEntryAction("done", TextEntryPosition.BottomCenter, TextEntryAction.Content.Text("DONE"), "DONE"),
            ),
            returnActionId = null,
        )
    }
}

/** The song's notes (spec §12), as plain text; tapping them opens the system keyboard, or the editor without one. */
class NotesScreen(sealedActivity: SealedLightActivity) : LightScreen<Unit, NotesViewModel>(sealedActivity) {

    override val viewModelClass: Class<NotesViewModel>
        get() = NotesViewModel::class.java

    override fun createViewModel() = NotesViewModel(lightContext)

    @Composable
    override fun Content() {
        val ready by viewModel.ready.collectAsState()
        ScreenFrame {
            ready?.let { Notes(it) }
        }
    }

    @Composable
    private fun androidx.compose.foundation.layout.ColumnScope.Notes(ready: Recorder.Ready) {
        ready.model.songs.collectAsState().value
        val notes = ready.model.song.notes
        LightTopBar(leftButton = backButton { goBack() }, center = LightTopBarCenter.Text("Notes"))
        LightScrollView(modifier = Modifier.weight(1f).fillMaxWidth()) {
            LightText(
                notes.ifEmpty { "tap to write notes" },
                LightTextVariant.Paragraph,
                modifier = Modifier
                    .fillMaxWidth()
                    .lightClickable(onClickLabel = "Edit notes") {
                        viewModel.editNotes { navigateTo({ NotesEditorScreen(it, ready.model.song.notes) }) }
                    }
                    .padding(horizontal = SCREEN_MARGIN, vertical = 12.dp),
            )
        }
    }
}
