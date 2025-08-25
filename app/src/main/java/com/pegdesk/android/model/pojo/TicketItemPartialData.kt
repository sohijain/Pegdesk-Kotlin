package com.pegdesk.android.repository.com.pegdesk.android.model.pojo


data class TicketItemPartialData(
    var description: String? = null,
    var id: Int? = null,
    var packaged: String? = null,
    var quantity: Int? = null,
    var showDelete: Boolean = true,
)
{
    fun checkAllDataPresentOrReturnError(): String? {
        if(id == null){
            return "Please select Item"
        }else if(quantity == null){
            return "Please enter Quantity"
        }
        else if(description == null || description!!.isBlank()){
            return "Please enter Description"
        }
        else if(packaged == null || packaged!!.isBlank()){
            return "Please select Package"
        }
        return null
    }
}
