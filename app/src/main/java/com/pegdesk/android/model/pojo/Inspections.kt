package com.pegdesk.android.model.pojo

data class Inspections(
    val all_inspection_email: Boolean,
    val contains_deficiency: Boolean,
    val has_comments: Boolean,
    val has_photos: Boolean,
    val no_deficiency: Boolean,
    val no_inspection_email: Boolean
)