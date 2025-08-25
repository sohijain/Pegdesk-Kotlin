package com.example.example

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.retrofit.inner.AccountsInfoItem


data class Logbook(

    @SerializedName("id") var id: Int? = null,
    @SerializedName("name") var name: String? = null,
    @SerializedName("account_id") var accountId: String? = null,
    @SerializedName("log_number") var logNumber: String? = null,
    @SerializedName("critical") var critical: Boolean? = null,
    @SerializedName("playbook") var playbook: List<PlaybookItem>? = null,
    @SerializedName("account") var account: AccountsInfoItem? = AccountsInfoItem(),
    // @SerializedName("qr_code_urls" ) var qrCodeUrls : QrCodeUrls? = QrCodeUrls()
)


data class PlaybookItem(

    @SerializedName("id") var id: Int? = null,
    @SerializedName("title") var title: String? = null,
    @SerializedName("description") var description: String? = null,
    @SerializedName("pdf_path") var pdf_path: String? = null,
)