package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.Gson
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import java.lang.reflect.Type

class PDFDetailsApiResponse : BaseApiResponse() {

    var pdfDetailsLiveData : PDFDetailsData?=null

    class pdfDetailsDeserilaizer : JsonDeserializer<PDFDetailsApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): PDFDetailsApiResponse {
            val getResponse = PDFDetailsApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")){
                getResponse.success = jsonObject.get("success").asBoolean
            }
            if(jsonObject.has("logbook")){
                val obj = jsonObject.get("logbook").asJsonObject
                getResponse.pdfDetailsLiveData = Gson().fromJson(obj, PDFDetailsData::class.java)
            }
            if(jsonObject.has("code")){
                getResponse.code = jsonObject.get("code").asString
            }
            if(jsonObject.has("message")){
                getResponse.message = jsonObject.get("message").asString
            }
            return getResponse
        }

    }
}