package com.pegdesk.android.database.dao

import androidx.room.Dao
import com.pegdesk.android.database.entities.QuestionEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.AuditQuestionEntity

@Dao
interface QuestionDao:BaseDao<QuestionEntity> {
}