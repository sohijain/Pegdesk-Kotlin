package com.pegdesk.android.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import com.kizitonwose.calendar.core.Week
import com.kizitonwose.calendar.core.yearMonth
import java.io.FileDescriptor
import java.io.IOException
import java.net.URL
import java.time.DayOfWeek
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.*


val <T> T.exhaustive: T
    get() = this

sealed class Result<out T : Any> {
    data class Success<out T : Any>(val data: T) : Result<T>()
    data class Error(val exception: Exception) : Result<Nothing>()
    object InProgress : Result<Nothing>()
}

fun View.visible(isVisible: Boolean) {
    visibility = if (isVisible) View.VISIBLE else View.GONE
}

// extension function to get bitmap from url
fun String.toBitmap(photoUrl:String): Bitmap? {
    run {
        try {
            val url = URL(photoUrl)
            val bitmapImage = BitmapFactory.decodeStream(url.openStream())
            return bitmapImage
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }
    return null
}

fun String.toString(string: String, delimiter: String = " ", separator: String = " "): String {
    return string.split(delimiter).joinToString(separator = separator) {
        it.lowercase().replaceFirstChar { char -> char.titlecase() }
    }
}

fun String.capitalizeWords(): String =
    split(" ").joinToString(" ") { w -> w.replaceFirstChar { c ->  c.uppercaseChar() } }

fun String.capitalized(): String {
    return this.replaceFirstChar {
        if (it.isLowerCase())
            it.titlecase(Locale.getDefault())
        else it.toString()
    }
}

fun DayOfWeek.displayText(uppercase: Boolean = false): String {
    return getDisplayName(TextStyle.SHORT, Locale.ENGLISH).let { value ->
        if (uppercase) value.uppercase(Locale.ENGLISH) else value
    }
}

fun Int.checkValidText(number:Int):Boolean{
    if (number != null && number in 0..24) {
        return true
    }
    else return false

}



fun getCapturedImage(selectedPhotoUri: Uri?,context:Context): Bitmap {
     val bitmap = when {
         Build.VERSION.SDK_INT < 28 -> return MediaStore.Images.Media.getBitmap(
             context.contentResolver,
             selectedPhotoUri
         )
         else -> {
             val source = ImageDecoder.createSource(context.contentResolver, selectedPhotoUri?: Uri.EMPTY)
             return ImageDecoder.decodeBitmap(source)
         }
     }
 }

@Throws(IOException::class)
 fun getBitmapFromUri(uri: Uri?,context: Context): Bitmap? {
    try{
    if (uri!=null) {
        val parcelFileDescriptor: ParcelFileDescriptor? =
            uri?.let { context.contentResolver.openFileDescriptor(it, "r") }
        val fileDescriptor: FileDescriptor? = parcelFileDescriptor?.fileDescriptor
        if (fileDescriptor != null) {
            val image: Bitmap = BitmapFactory.decodeFileDescriptor(fileDescriptor)
            parcelFileDescriptor?.close()
            return image
        } else
            return null
    }
    }
    catch (e:Exception){
        e.printStackTrace()
    }
    return null
}


fun getWeekPageTitle(week: Week): String {
    val firstDate = week.days.first().date
    val lastDate = week.days.last().date
    return when {
        firstDate.yearMonth == lastDate.yearMonth -> {
            firstDate.yearMonth.displayText()
        }
        firstDate.year == lastDate.year -> {
            "${firstDate.month.displayText(short = false)} - ${lastDate.yearMonth.displayText()}"
        }
        else -> {
            "${firstDate.yearMonth.displayText()} - ${lastDate.yearMonth.displayText()}"
        }
    }
}

fun YearMonth.displayText(short: Boolean = false): String {
    return "${this.month.displayText(short = short)} ${this.year}"
}

fun Month.displayText(short: Boolean = true): String {
    val style = if (short) TextStyle.SHORT else TextStyle.FULL
    return getDisplayName(style, Locale.ENGLISH)
}



// extension function to get bitmap from url
fun URL.toBitmap(): Bitmap?{
    return try {
        BitmapFactory.decodeStream(openStream())
    }catch (e:IOException){
        null
    }
}





