import com.google.gson.annotations.SerializedName

data class QrUrl (
    @SerializedName("original" ) var original : String? = null,
    @SerializedName("medium"   ) var medium   : String? = null,
    @SerializedName("small"    ) var small    : String? = null


)