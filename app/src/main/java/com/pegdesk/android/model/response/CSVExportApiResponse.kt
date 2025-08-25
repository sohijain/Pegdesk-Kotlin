package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import java.lang.reflect.Type

class CSVExportApiResponse : BaseApiResponse() {
    class CSVExportApiDeserializer : JsonDeserializer<CSVExportApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): CSVExportApiResponse {
            val CSVExport = CSVExportApiResponse()
            val jsonObject = json!!.asJsonObject
            if (jsonObject.has("success")){
                CSVExport.success = jsonObject.get("success").asBoolean
            }else{
                if (jsonObject.has("code")){
                    CSVExport.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")){
                    CSVExport.message = jsonObject.get("message").asString
                }
            }
            return CSVExport
        }
    }
}