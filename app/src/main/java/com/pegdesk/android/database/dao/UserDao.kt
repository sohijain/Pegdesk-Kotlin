package com.pegdesk.android.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.pegdesk.android.database.entities.UserEntity
import com.pegdesk.android.database.entities.combined.UserWithAccountInfo

@Dao
interface UserDao :BaseDao<UserEntity>{

    @Transaction
    @Query("SELECT * FROM UserEntity")
    fun getUserWithAccountsInfos(): List<UserWithAccountInfo>

    @Query("SELECT ue.mode,ue.user_id,ue.first_name,ue.last_name,ue.email FROM UserEntity ue inner join UserAccountInfoCrossRef uac on ue.user_id = uac.user_id where uac.account_info_id = :acountId")
    fun getUserItemsForAccount(acountId:String): List<UserEntity>

    @Query("SELECT COUNT(*) FROM UserEntity")
    fun count(): Int

    @Query("SELECT * FROM UserEntity where role = :role")
    fun getUsersAsPerRole(role: String): List<UserEntity>

    @Query("SELECT * FROM UserEntity")
    fun getAll(): List<UserEntity>

    @Query("SELECT * FROM UserEntity WHERE role IN (:roles)")
    fun getUsersAsPerRoles(roles: List<String>): List<UserEntity>

    @Query("SELECT * FROM UserEntity WHERE role NOT IN (:excludeRoles)")
    fun getUsersExcludingRoles(excludeRoles: List<String>): List<UserEntity>

    @Query("SELECT * FROM UserEntity WHERE role != :excludeRole")
    fun getUsersExcludingRole(excludeRole: String): List<UserEntity>
}