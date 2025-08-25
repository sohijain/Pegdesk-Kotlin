package com.pegdesk.android.repository.com.pegdesk.android.database.dao

import androidx.room.Dao
import com.pegdesk.android.database.dao.BaseDao
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.SelfAuditAuditorMainTableEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.SelfAuditAuditorSectionsListEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamChecklistSectionEntity
@Dao
interface SelfAuditAuditorMainTableDao : BaseDao<SelfAuditAuditorMainTableEntity>{
}