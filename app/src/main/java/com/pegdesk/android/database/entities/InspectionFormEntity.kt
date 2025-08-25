package com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.TAG


@Entity
data class InspectionFormEntity (

    @PrimaryKey
    val form_id: String,

    val category_id:String?,

    val mode: String?,

    val is_private: Boolean?,

    val form_category: String?,

    val name: String?,

    val hidden_value: Boolean?,

    val hidden_status:Boolean?,

    val created_at: String?,

    val updated_at: String?,

    val active_status: String?,

    val criteria_id:String?=null,



    /*

    @field:SerializedName("sections_attributes")
    val sectionsAttributes: List<SectionsAttributesItem>?,

    @field:SerializedName("accounts")
    val accounts: List<AccountsItem>?


    @field:SerializedName("category")
    val category: Category? = null,

    //TODO
     @field:SerializedName("line_items_attributes_without_section")
    val lineItemsAttributesWithoutSection: List<LineItemsAttributesWithoutSectionItem>? = null,

   */
    ) {
    fun getServerId(): String? {
        val index = form_id.indexOf("-")
        if(index> -1 && index< form_id.length){
            return form_id.substring(index+1)
        }
        return null
    }
}