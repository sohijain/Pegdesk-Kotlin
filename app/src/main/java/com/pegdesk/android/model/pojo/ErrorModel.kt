package com.pegdesk.android.model.pojo

import com.pegdesk.android.enums.ErrorMessageType
import java.util.*

class ErrorModel(message: String, val messageType: ErrorMessageType, val code:Int = 0){
    var message :String = message
    get() = field.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
}