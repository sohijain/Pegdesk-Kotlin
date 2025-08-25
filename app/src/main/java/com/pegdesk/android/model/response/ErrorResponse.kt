package com.pegdesk.android.model.response

import com.pegdesk.android.utils.JsonUtils


import org.json.JSONObject

class ErrorResponse (jsonString: String) {
    var data : LoginData ?= null
    var errorCode: String? = null
    var message: String? = null

    init {
        val jsonObject = JSONObject(jsonString)
        if(jsonObject.has("data"))
            data = JsonUtils.parseJson(jsonObject.getString("data"))

        if(data != null){
            if(jsonObject.has("message"))
                message = jsonObject.getString("message")

            if(jsonObject.has("errorCode"))
                errorCode = jsonObject.getString("errorCode")
        }else{
            if(jsonObject.has("message"))
                message = jsonObject.getString("message")
            if(jsonObject.has("errorCode"))
                errorCode = jsonObject.getString("errorCode")
        }
    }
}