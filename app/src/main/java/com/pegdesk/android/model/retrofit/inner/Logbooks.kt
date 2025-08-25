package com.example.example

import com.google.gson.annotations.SerializedName


data class Logbooks (

  @SerializedName("id"            ) var id           : Int?        = null,
  @SerializedName("log_number"    ) var logNumber    : String?     = null,
  @SerializedName("name"          ) var name         : String?     = null,
  @SerializedName("active_status" ) var activeStatus : String?     = null,
  //@SerializedName("qr_code_urls"  ) var qrCodeUrls   : QrCodeUrls? = QrCodeUrls()

)