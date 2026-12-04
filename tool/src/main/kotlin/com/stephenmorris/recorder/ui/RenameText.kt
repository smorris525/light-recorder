package com.stephenmorris.recorder.ui

import com.thelightphone.sdk.SimpleLightScreen
import com.thelightphone.sdk.textentry.LightTextEditResult

/**
 * Rename (spec §11): opens the system keyboard (or the SDK's embedded one where LightOS has none) on the current
 * name. DONE hands what was typed to [onRename]; back leaves the name as it was. As Drums'.
 */
fun SimpleLightScreen<*>.renameText(name: String, onRename: (String) -> Unit) {
    editText(title = "Rename", text = name, singleLine = true, submitLabel = "DONE") { result ->
        if (result is LightTextEditResult.Submitted) onRename(result.text)
    }
}
