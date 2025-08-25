package com.pegdesk.android

import android.app.Activity
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.AutoCompleteTextView
import android.widget.EditText
import android.widget.SearchView
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.findViewTreeLifecycleOwner
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.TAG
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.onStart
import org.json.JSONArray
import org.json.JSONObject
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit
import okhttp3.RequestBody
import okio.BufferedSink
import java.io.IOException
import java.nio.Buffer
import java.time.LocalDate


//To round off double to 1 decimal place
fun Double.roundOffDecimal(): String {
    val df = DecimalFormat("#.#")
    df.roundingMode = RoundingMode.CEILING
    return df.format(this)
}

//Instead of handler.postDelayed we use this extention function to be lifecycle aware and not cause unexpected crashes
fun View.delayOnLifecycle(
    durationInMillis: Long,
    block: () -> Unit,
    dispatcher: CoroutineDispatcher = Dispatchers.Main,
): Job? = findViewTreeLifecycleOwner()?.let { lifecycleOwner ->
    lifecycleOwner.lifecycle.coroutineScope.launch(dispatcher) {
        delay(durationInMillis)
        block()
    }

}

fun Date.convertToTZFormat(): String {
    val dateFormat = SimpleDateFormat(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault()
    )
    // dateFormat.timeZone =TimeZone.getTimeZone("UTC")
    val string = dateFormat.format(this)
    return string
}

fun Date.convertToPSTTZFormat(): String {


    val dateFormat = SimpleDateFormat(
        "yyyy-MM-dd'T'HH:mm:ss.SSSZZZZZ", Locale.getDefault()
    )
    // dateFormat.timeZone =TimeZone.getTimeZone("UTC")
    val string = dateFormat.format(this)

//    date with correct timezone....

    val myDate = dateFormat.parse(string)
    val sydneyTime = Calendar.getInstance(TimeZone.getTimeZone(TimeZoneType.PST.zoneId))
//    PegLog.d("TAG", "myDate }")
    sydneyTime.setTime(myDate);


    val utcTime = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
    utcTime.time = this


    for (i in 0 until Calendar.FIELD_COUNT) {
        sydneyTime.set(i, utcTime.get(i));
    }

    val date = sydneyTime.time

    val pstTimezoneCalendar =
        DateHelper.setNewTimeZoneCopyOldTime(utcTime, TimeZone.getTimeZone(TimeZoneType.PST.zoneId))
    // dateFormat.timeZone =TimeZone.getTimeZone("UTC")

    val hellDate = pstTimezoneCalendar?.time
    return dateFormat.format(hellDate)


    return string

    /*
 */
}


fun Date.doSomeAmazingStuff(): String {
    val dateFormat = SimpleDateFormat(
        "yyyy-MM-dd'T'HH:mm:ss.SSSZZZZZ", java.util.Locale.getDefault()
    )

//    dateFormat.timeZone = java.util.TimeZone.getTimeZone("UTC")
    val string = dateFormat.format(this)
    return string

}

fun Date.convertToUtcTzFormat(): String {
    val dateFormat = SimpleDateFormat(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault()
    )
    dateFormat.timeZone = TimeZone.getTimeZone("UTC")
    val string = dateFormat.format(this)
    return string
}

fun Date.convertDateToTZFormat(): String {
    val dateFormat = SimpleDateFormat(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault()
    )
    // dateFormat.timeZone =TimeZone.getTimeZone("UTC")
    val string = dateFormat.format(this)
    return string
}
fun Date.convertDateToUtcTZFormat(): String {
    val dateFormat = SimpleDateFormat(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault()
    )
    dateFormat.timeZone =TimeZone.getTimeZone("UTC")
    val string = dateFormat.format(this)
    return string
}


fun Date.offsetTime(fromDate: Date): String {
    val diff: Long = this.getTime() - fromDate.getTime()
    val daysDifference = TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS)
    if (daysDifference > 0) {
        return if (daysDifference == 1L) "1 day ago" else "${daysDifference} days ago"
    } else {
        val hoursDifference = TimeUnit.HOURS.convert(diff, TimeUnit.MILLISECONDS)
        if (hoursDifference > 0) {
            return if (hoursDifference == 1L) "1 hour ago" else "${hoursDifference} hours ago"
        } else {
            val minutesDifference = TimeUnit.MINUTES.convert(diff, TimeUnit.MILLISECONDS)
            return if (minutesDifference == 1L) "1 minute ago" else "${minutesDifference} mintues ago"
        }
    }
}

fun View.hideKeyBoard() {
    val imm = this.context.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager

    //Find the currently focused view, so we can grab the correct window token from it.
//      var view = this.getCurrentFocus()
    //If no view currently has focus, create a new one, just so we can grab a window token from it
    imm.hideSoftInputFromWindow(windowToken, 0)
}





fun Date.convertDateToServerFormat(): String? {
    try {
        val dateFormat = SimpleDateFormat(
            "MM-dd-yyyy hh:mm a", Locale.getDefault()
        )
        //dateFormat.timeZone = TimeZone.getTimeZone("UTC")
        val string = dateFormat.format(this)
        return string
    } catch (e: Exception) {
        e.printStackTrace()
        return null
    }
}

fun Date.convertDateToUTCServerFormat(): String? {
    try {
        val dateFormat = SimpleDateFormat(
            "MM-dd-yyyy hh:mm a", Locale.getDefault()
        )
        dateFormat.timeZone = TimeZone.getTimeZone("UTC")
        val string = dateFormat.format(this)
        return string
    } catch (e: Exception) {
        e.printStackTrace()
        return null
    }
}

fun Date.convertDateToReadableFormat(): String {
    val dateFormat = SimpleDateFormat(
        "MM-dd-yyyy", Locale.getDefault()
    )
    //dateFormat.timeZone =TimeZone.getTimeZone("UTC")
    val string = dateFormat.format(this)
    return string
}

fun Date.convertDatetoLocalTimeFormat(): String {
    val dateFormat = SimpleDateFormat(
        "yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()
    )
    //dateFormat.timeZone =TimeZone.getTimeZone("UTC")
    val string = dateFormat.format(this)
    return string

}

fun Date.readableFormat(): String {
    val dateFormat = SimpleDateFormat(
        "MMM yyyy", Locale.getDefault()
    )
    //dateFormat.timeZone =TimeZone.getTimeZone("UTC")
    val string = dateFormat.format(this)
    return string
}

fun Date.convertDateToMonthFirst(): String {
    val formateDate: String = SimpleDateFormat("MM-dd-yyyy").format(this)
    return formateDate
}

fun Date.convertDateToMMddyyyySlashFormat(): String {
    val formateDate: String = SimpleDateFormat("MM/dd/yyyy").format(this)
    return formateDate
}

fun String.toDate(): Date? {
    try {
        val dateFormat = SimpleDateFormat(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault()
        )
        return dateFormat.parse(this)
    } catch (e: Exception) {
        e.printStackTrace()
        return Date()
    }
}

fun String.getDateFromMonthFirst(): Date {
    try {
        if (this.isNotEmpty()) {
            return (SimpleDateFormat("MM-dd-yyyy")).parse(this)
        } else {
            return Date()
        }
    } catch (e: Exception) {
        e.printStackTrace()
        return Date()
    }


}


fun Date.daysAgo(): String {
    val today = Calendar.getInstance()
    val fromDate = Calendar.getInstance()
    fromDate.time = this
    val differenceMillis: Long = today.timeInMillis - fromDate.timeInMillis
    val daysAgo = (differenceMillis / (1000 * 60 * 60 * 24)).toInt()
    return daysAgo.toString()
}

fun Date.startOfDay(): Date {
    val now = Calendar.getInstance()
    now.time = this
    now.set(Calendar.HOUR_OF_DAY, 0)
    now.set(Calendar.MINUTE, 0)
    now.set(Calendar.SECOND, 0)
    return now.time
}

fun Date.endOfDay(): Date {
    val now = Calendar.getInstance()
    now.time = this
    now.set(Calendar.HOUR_OF_DAY, 23)
    now.set(Calendar.MINUTE, 59)
    now.set(Calendar.SECOND, 59)
    return now.time
}

fun Long.toTimeText(): String {
    val seconds = TimeUnit.MILLISECONDS.toSeconds(this)
    PegLog.d(TAG, "After Converting ms to sec $seconds")
    if (seconds <= 60) {
        PegLog.d(TAG, "Min Called")
        return "Half of a minute"
    }/* else if (seconds <= 60) {
        return "A minute"
    }*/ else if (seconds < 3600) {
        PegLog.d(TAG, "Sec Called " + seconds / 60)

        return "${seconds / 60}M"
    } else {
        return "${seconds / 3600}H : ${(seconds % 3600) / 60}M"
    }
}

fun AutoCompleteTextView.onTextChanged(onTextChanged: (String) -> Unit) {
    this.addTextChangedListener(object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
        }

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            onTextChanged.invoke(s.toString())
        }

        override fun afterTextChanged(editable: Editable?) {
        }
    })
}

fun EditText.onTextChanged(onTextChanged: (String) -> Unit) {
    this.addTextChangedListener(object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
        }

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            onTextChanged.invoke(s.toString())
        }

        override fun afterTextChanged(editable: Editable?) {
        }
    })
}

@ExperimentalCoroutinesApi
fun EditText.textChanges(): Flow<CharSequence?> {
    return callbackFlow<CharSequence?> {
        val listener = object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = Unit
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) =
                Unit

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                trySend(s)
            }
        }
        addTextChangedListener(listener)
        awaitClose { removeTextChangedListener(listener) }
    }.onStart { emit(text) }
}

fun SearchView.onTextChanged(onTextChanged: (String?) -> Unit) {
    this.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
        override fun onQueryTextSubmit(query: String?): Boolean {
            return false
        }

        override fun onQueryTextChange(newText: String?): Boolean {
            onTextChanged.invoke(newText)
            return false
        }

    })
}

fun JSONObject.toGson(): JsonObject {
    return JsonParser.parseString(this.toString()).getAsJsonObject()
}

fun JSONArray.toGson(): JsonArray {
    return JsonParser.parseString(this.toString()).asJsonArray
}

fun JSONObject.removeNulls(): JSONObject {
    val iterator = this.keys()
    while (iterator.hasNext()) {
        val key = iterator.next();
        val o = this.get(key);
        if (o == JSONObject.NULL) {
            iterator.remove()
        } else {
            if (o is JSONObject) {
                o.removeNulls()
            } else if (o is JSONArray) {
                o.removeNulls()
            }
        }
    }
    return this
}

fun JSONArray.removeNulls() {
    for (i in 0 until this.length()) {
        val o = this.get(i);
        if (o == null || o == JSONObject.NULL) {
            this.remove(i);
        } else {
            if (o is JSONObject) {
                o.removeNulls()
            } else if (o is JSONArray) {
                o.removeNulls()
            }
        }
    }
}

fun String.getExtensionFromMimeType(default: String): String {
    val index: Int = this.indexOf("/")
    val extension: String
    if (index > -1)
        extension = ".${this.substring(index + 1, this.length)}"
    else
        extension = default

    return extension
}

fun String.toSnackbarError(): ErrorModel {
    return ErrorModel(this, ErrorMessageType.snackbar)
}

fun RequestBody?.toRawBodyData(): String {
    try {
        this?.let {
            val buffer = okio.Buffer()
            it.writeTo(buffer)
            return buffer.readUtf8()
        }
    } catch (e: IOException) {
        return "did not work"
    }
    return "request body empty"

}

fun String.convertDateToIsoMillis(): String {
    return try {
        val inputFormat: SimpleDateFormat
        if (this.contains("-")) {
            inputFormat = SimpleDateFormat("MM-dd-yyyy", Locale.getDefault())
        } else {
            inputFormat = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())

        }
        val outputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
        inputFormat.parse(this)?.let { outputFormat.format(it) } ?: ""
    } catch (e: Exception) {
        ""
    }
}

fun String.convertDateToIso(): String {
    return try {
        val inputFormat: SimpleDateFormat
        if (this.contains("-")) {
            inputFormat = SimpleDateFormat("MM-dd-yyyy", Locale.getDefault())
        } else {
            inputFormat = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())

        }
        val outputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
        inputFormat.parse(this)?.let { outputFormat.format(it) } ?: ""
    } catch (e: Exception) {
        ""
    }
}

fun String.convertDateToServerUploadFormat(): String {
    return try {
        if (this.contains("T")) {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
            val outputFormat = SimpleDateFormat("MM-dd-yyyy", Locale.getDefault())
            inputFormat.parse(this)?.let { outputFormat.format(it) } ?: this
        } else {
            return this
        }
    } catch (e: Exception) {
        this
    }

}


