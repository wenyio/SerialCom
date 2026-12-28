package com.iscolt.serialcom.ui.focus

import android.view.View
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

fun dismissFocusAndKeyboard(
    focusManager: FocusManager,
    keyboardController: SoftwareKeyboardController?,
    view: View
) {
    focusManager.clearFocus(force = true)
    keyboardController?.hide()
    ViewCompat.getWindowInsetsController(view)?.hide(WindowInsetsCompat.Type.ime())
    view.post {
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
        ViewCompat.getWindowInsetsController(view)?.hide(WindowInsetsCompat.Type.ime())
    }
}

fun Modifier.clearFocusAndHideKeyboardOnTap(): Modifier = composed {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val view = LocalView.current

    pointerInput(Unit) {
        detectTapGestures {
            dismissFocusAndKeyboard(focusManager, keyboardController, view)
        }
    }
}
