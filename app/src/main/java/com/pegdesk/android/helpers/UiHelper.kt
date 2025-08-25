package com.pegdesk.android.repository.com.pegdesk.android.helpers

import android.view.ViewGroup
import android.widget.EditText
import android.widget.Spinner

object UiHelper {
    fun disableAllEditTexts(parent: ViewGroup) {
        for (i in 0 until parent.childCount) {
            val child = parent.getChildAt(i)
            if (child is EditText || child is Spinner) {
                child.isEnabled = false
            }
            if (child is ViewGroup) {
                disableAllEditTexts(child)
            }
        }
    }

}