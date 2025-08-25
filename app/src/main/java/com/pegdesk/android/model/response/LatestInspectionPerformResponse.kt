package com.pegdesk.android.model.response

data class LatestInspectionPerformResponse(
    val inspections: List<Inspection>,
    val success: Boolean
) {
    data class Inspection(
        val account_id: String,
        val account_info: AccountInfo,
        val active_status: String,
        val address: Address,
        val app_created_at: String,
        val child_inspection_form_id: String,
        val created_at: String,
        val customer_status: Boolean,
        val end_time: String,
        val feedback_status: Boolean,
        val id: String,
        val inspected_by: InspectedBy,
        val inspection_form: InspectionForm,
        val inspection_form_id: String,
        val mode: String,
        val platform: String,
        val `private`: Boolean,
        val qqv_status: String,
        val quotes: List<Any>,
        val review_notes: Any,
        val score: Int,
        val start_time: Any,
        val timezone_config_id: Any,
        val updated: Boolean,
        val updated_at: String
    ) {
        data class AccountInfo(
            val account_location: String,
            val account_name: String,
            val account_number: String,
            val account_region: String,
            val branch: String,
            val id: String,
            val owner_user_id: Any,
            val timezone: String
        )

        data class Address(
            val end_location: EndLocation,
            val start_location: StartLocation
        ) {
            data class EndLocation(
                val address: Any,
                val city: String,
                val country: String,
                val created_at: String,
                val formatted_address: String,
                val id: String,
                val latitude: Double,
                val longitude: Double,
                val state: Any,
                val timezone: Any,
                val updated_at: String,
                val zip: String
            )

            data class StartLocation(
                val address: Any,
                val city: String,
                val country: String,
                val created_at: String,
                val formatted_address: String,
                val id: String,
                val latitude: Double,
                val longitude: Double,
                val state: Any,
                val timezone: Any,
                val updated_at: String,
                val zip: String
            )
        }

        data class InspectedBy(
            val account_timezone: String,
            val active_status: String,
            val first_name: String,
            val id: String,
            val last_name: String,
            val role: String
        )

        data class InspectionForm(
            val accounts: List<Any>,
            val active_status: String,
            val category: Category,
            val created_at: String,
            val criteria: String,
            val criteria_id: String,
            val department_id: String,
            val form_category: String,
            val hidden_status: Boolean,
            val hidden_value: Boolean,
            val id: String,
            val inventory: Boolean,
            val line_items_attributes_without_section: List<LineItemsAttributesWithoutSection>,
            val mode: String,
            val name: String,
            val `private`: Boolean,
            val sections_attributes: List<SectionsAttribute>,
            val updated_at: String
        ) {
            data class Category(
                val active_status: String,
                val created_at: String,
                val hide: Boolean,
                val id: String,
                val name: String,
                val updated_at: String
            )

            data class LineItemsAttributesWithoutSection(
                val active_status: String,
                val comment: Any,
                val created_at: String,
                val customer_rep_available: Boolean,
                val description: Any,
                val id: String,
                val inspection_form_id: String,
                val media_url: String,
                val n_a: Boolean,
                val name: String,
                val rating_option_id: String,
                val rating_type_id: String,
                val section_id: String,
                val sort: Int,
                val updated_at: String,
                val weight: Int
            )

            data class SectionsAttribute(
                val active_status: String,
                val created_at: String,
                val id: String,
                val inspection_form_id: String,
                val line_items_attributes: List<LineItemsAttribute>,
                val n_a: Boolean,
                val name: String,
                val sort: Int,
                val updated_at: String
            ) {
                data class LineItemsAttribute(
                    val active_status: String,
                    val attachments_attributes: List<AttachmentsAttribute>,
                    val comment: String,
                    val created_at: String,
                    val customer_rep_available: Boolean,
                    val description: Any,
                    val id: String,
                    val inspection_form_id: String,
                    val media_url: String,
                    val n_a: Boolean,
                    val name: String,
                    val quote_created_for_inspection: Boolean,
                    val rating_option: RatingOption,
                    val rating_option_id: String,
                    val rating_option_name: String,
                    val rating_options_attributes: RatingOptionsAttributes,
                    val rating_type: RatingType,
                    val rating_type_id: String,
                    val score: String,
                    val section_id: String,
                    val sort: Int,
                    val ticket_created_for_inspection: Boolean,
                    val updated_at: String,
                    val weight: Int
                ) {
                    data class AttachmentsAttribute(
                        val id: String,
                        val photo_urls: PhotoUrls
                    ) {
                        data class PhotoUrls(
                            val medium: String,
                            val original: String,
                            val small: String
                        )
                    }

                    data class RatingOption(
                        val active_status: String,
                        val choice: String,
                        val choice_name: String,
                        val color_code: String,
                        val created_at: String,
                        val default: Boolean,
                        val deficient: Boolean,
                        val id: String,
                        val name: String,
                        val rating_type_id: String,
                        val updated_at: String,
                        val value: Int
                    )

                    data class RatingOptionsAttributes(
                        val active_status: String,
                        val choice: String,
                        val choice_name: String,
                        val color_code: String,
                        val created_at: String,
                        val default: Boolean,
                        val deficient: Boolean,
                        val id: String,
                        val name: String,
                        val rating_type_id: String,
                        val updated_at: String,
                        val value: Int
                    )

                    data class RatingType(
                        val active_status: String,
                        val category: String,
                        val choice: String,
                        val created_at: String,
                        val hide: Boolean,
                        val id: String,
                        val inspector_choice: Int,
                        val name: String,
                        val prefix: String,
                        val suffix: String,
                        val updated_at: String
                    )
                }
            }
        }
    }

}