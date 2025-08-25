package com.pegdesk.android.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.pegdesk.android.database.entities.AccountInfoEntity
import androidx.room.TypeConverters
import com.pegdesk.android.database.typeconverters.StringListTypeConverter

@Dao
@TypeConverters(StringListTypeConverter::class) // Add TypeConverter for List<String>
interface AccountInfoDao : BaseDao<AccountInfoEntity> {

    @Query("SELECT COUNT(*) FROM AccountInfoEntity")
    fun count(): Int

    @Query("SELECT * FROM AccountInfoEntity")
    fun getAll(): List<AccountInfoEntity>

    @Query("SELECT account_info_id, name,active_status,mode, timezone,account_number FROM AccountInfoEntity where mode= :mode order by name asc")
    fun getAllForSuperAdmin(mode: String): List<AccountInfoEntity>

    @Query("SELECT aie.account_info_id, aie.name,aie.active_status,mode, aie.timezone,aie.account_number FROM AccountInfoEntity aie inner join UserAccountInfoCrossRef uac on uac.user_id = :userId where aie.mode in (:modes) order by aie.account_number asc")
    fun getAllForUser(modes: List<String>, userId: String): List<AccountInfoEntity>

    @Query("SELECT account_info_id, name,active_status,mode,timezone,account_number FROM AccountInfoEntity where mode = :mode and account_info_id in (:accountIds) order by name asc")
    fun getForUser(mode: String, accountIds: List<String>): List<AccountInfoEntity>

    @Query("SELECT * FROM AccountInfoEntity where account_info_id in (:ids)")
    fun getAccountWithIds(ids: List<String>): List<AccountInfoEntity>
}
