package com.pegdesk.android.repository.com.pegdesk.android.model.response

import android.util.Log
import com.google.gson.*
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import java.lang.reflect.Type

class PresignedApiResponse : BaseApiResponse() {

    var urlList : ArrayList<Presigned> = ArrayList()

    class PresignedApiDeserializer : JsonDeserializer<PresignedApiResponse>{
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): PresignedApiResponse {
            val presignedApiResponse = PresignedApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")){
                presignedApiResponse.success = jsonObject.get("success").asBoolean
                if (presignedApiResponse.success==true){
                    if(jsonObject.get("presigned_urls") is JsonArray){
                        if(jsonObject.has("presigned_urls")){
                            val obj = jsonObject.get("presigned_urls").asJsonArray
                            for(i in obj){
                                val presignedData : Presigned = Gson().fromJson(i, Presigned::class.java)
                                if(presignedData!=null){
                                    presignedApiResponse.urlList.add(presignedData)
                                }
                            }
                        }
                    }
                }
            }
            else{
                if(jsonObject.has("code")){
                    presignedApiResponse.code = jsonObject.get("code").asString
                }
                if(jsonObject.has("message")){
                    presignedApiResponse.message = jsonObject.get("message").asString
                }
            }


            Log.d("TAG", "Presigned: ${presignedApiResponse.urlList}")
            return presignedApiResponse
        }

    }

}