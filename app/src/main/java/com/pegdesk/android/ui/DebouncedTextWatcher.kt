package com.pegdesk.android.repository.com.pegdesk.android.ui

import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText

class DebouncedTextWatcher(
    private val editText: EditText,
    private val debounceDelayInMillis: Long,
    private val onDebouncedTextChanged: (String) -> Unit
) : TextWatcher {

    private var handler = Handler(Looper.getMainLooper())
    private var runnable: Runnable? = null

    init {
        editText.addTextChangedListener(this)
    }

    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
        // No implementation needed here for debounce
    }

    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
        // Cancel any previous runnable that hasn't started yet
        runnable?.let { handler.removeCallbacks(it) }

        // Define a new runnable that calls your method after the specified delay
        runnable = Runnable {
            onDebouncedTextChanged(s.toString())
        }.also {
            handler.postDelayed(it, debounceDelayInMillis)
        }
    }

    override fun afterTextChanged(s: Editable?) {
        // No implementation needed here for debounce
    }

    fun detach() {
        editText.removeTextChangedListener(this)
    }
}