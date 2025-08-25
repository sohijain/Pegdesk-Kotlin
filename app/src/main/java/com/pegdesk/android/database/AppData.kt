package com.pegdesk.android.database

import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.database.entities.*
import com.pegdesk.android.database.entities.combined.*
import com.pegdesk.android.database.entities.crossref.InspectionFormAccountInfoCrossRef
import com.pegdesk.android.database.entities.crossref.UserAccountInfoCrossRef
import com.pegdesk.android.enums.AttachmentLinkedTo
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.getExtensionFromMimeType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.InspectionFilter
import com.pegdesk.android.model.pojo.TicketFilter
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.response.Product
import com.pegdesk.android.model.response.fromEntity
import com.pegdesk.android.model.retrofit.inner.*
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.*
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.AccountEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamCheckListEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamCheckListLogEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamCheckListSupervisorEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamChecklistLineItemEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamChecklistSectionEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TrainingLogListEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.*
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CompanyData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.JobsData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.TeamCheckListManagerSummaryItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.TeamCheckListSupervisorSummaryItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreatedBy
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.ScheduleTicketItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.fromEntity
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.UserListData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.*
import com.pegdesk.android.utils.PegLog
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.*
import kotlin.collections.ArrayList

class AppData(ctx: Context) : ContextWrapper(ctx) {


    var shouldCreateBackgroundTask: Boolean = false
    val activeStatus = "pending"

    private val db by lazy {
        AppDatabase.getDatabase(ctx)
    }


    companion object {
        var INSTANCE: AppData? = null
        val TAG = AppData::class.java.simpleName
        fun getInstance(app: Context): AppData {
            if (INSTANCE == null) {
                INSTANCE = AppData(app.applicationContext)
            }
            return INSTANCE!!
        }

    }

    suspend fun saveCategoriesToLocalDB(categories: List<Category>) {
        db.categoryDao().insertAll(categories.map { it.toEntity() })
    }

    suspend fun saveCriteriaToLocalDB(criteria: ArrayList<com.pegdesk.android.model.retrofit.CriteriaItem>?) {
        criteria?.map { it.toEntity() }?.let { db.criteriaDao().insertAll(it) }
    }

    suspend fun saveAllRatingsToLocalDB(list: List<RatingTypeItem>) {
        val ratingOptionsAttributesList = list.filter { it.ratingOptionsAttributes != null }
            .flatMap { it.ratingOptionsAttributes!! }
        db.ratingTypeDao().insertAll(list.map { it.toEntity() })
        db.ratingOptionsAttributeDao().insertAll(ratingOptionsAttributesList.map { it.toEntity() })
    }

    fun saveUsersToLocalDB(usersItemList: List<UserEntity>) {
        db.userDao().insertAll(usersItemList)
    }

    fun updateUsersInLocalDBWithIgnore(usersItemList: List<UserListData>) {
        db.userDao().insertAllIgnore(usersItemList.map { it.toEntity() })
    }

    fun saveAccountsToLocalDB(completeList: List<AccountsInfoItem>) {
        //Fetch if already there in local db
        val count = db.accountInfoDao().count()
        val completeAccountsList = completeList.distinctBy { it.id }
        if (count == 0) {
            db.accountInfoDao().insertAll(completeAccountsList.map { it.toEntity() })
        } else {
            val length = 50

            var start = 0
            var range = start + length
            do {
                if (range > completeAccountsList.size) {
                    range = completeAccountsList.size
                }
                val accounts = completeAccountsList.subList(start, range)
                val presentEntities =
                    db.accountInfoDao().getAccountWithIds(accounts.map { it.id!! })
                val presentEntitiesIds: List<String> =
                    presentEntities.map { it.account_info_id ?: "" }

                val toInsertNewlyEntities =
                    accounts.filter { !presentEntitiesIds.contains(it.id) }.map { it.toEntity() }
                val toUpdateEntities = arrayListOf<AccountInfoEntity>()
                presentEntities.forEach { accountEntity ->
                    val account = accounts.find { it.id.equals(accountEntity.account_info_id) }
                    account?.let {
                        toUpdateEntities.add(accountEntity.merge(it))
                    }
                }
                db.accountInfoDao().updateAll(toUpdateEntities)
                db.accountInfoDao().insertAll(toInsertNewlyEntities)
                start = range
                range = start + length
            } while (range < completeAccountsList.size)
            /*
                        completeAccountsList.forEach { it->
                            PegLog.d(TAG,"Complete Account List "+it)
                        }
            */

        }

    }


    fun saveUserModesToLocalDB(userModes: List<UserMode>) {
        db.userModeDao().insertAll(userModes.map { it.toEntity() })
    }

    suspend fun saveAccountUsersToLocalDB(usersItemList: List<UserItem>) {
        val accountsList = usersItemList.filter { it.accounts != null }
        val accountsInfoEntityList: List<AccountsInfoItem> =
            accountsList.flatMap { userItem -> userItem.accounts!! }
        val userAccountInfoRelationList: List<UserAccountInfoCrossRef> =
            accountsList.flatMap { userItem ->
                userItem.accounts!!.map {
                    UserAccountInfoCrossRef(
                        userItem.id!!,
                        it.id!!
                    )
                }
            }
        saveUsersToLocalDB(usersItemList.map { it.toEntity() })
        saveAccountsToLocalDB(accountsInfoEntityList)
        db.userAccountInfoDao().insertAll(userAccountInfoRelationList)
    }


    fun saveOfflineInspectionFromsToLocalDB(inspectionForms: List<InspectionFormItem>) {
        val inspectionList = inspectionForms.filter { it.accounts != null }
        /*  val accountsInfoItemList: List<AccountsInfoItem> =
              inspectionList.flatMap { accountInfoItem -> accountInfoItem.accounts!! }
         */
        val inspectionFormAccountInfoRelationList: List<InspectionFormAccountInfoCrossRef> =
            inspectionList.flatMap { inspectionForm ->
                inspectionForm.accounts!!.map {
                    InspectionFormAccountInfoCrossRef(
                        inspectionForm.id!!,
                        it.toString()
                    )
                }
            }

        val attachmentEntitiesList = ArrayList<AttachmentEntity>()

        val sessionAttributesEntityList: List<SectionAttributeEntity> =
            inspectionForms.filter { it.sectionsAttributes != null }
                .flatMap { accountInfoItem -> accountInfoItem.sectionsAttributes!!.map { it.toEntity() } }
        val lineAttributesList: List<LineItemAttribute> =
            inspectionForms.filter { it.sectionsAttributes != null }
                .flatMap { accountInfoItem -> accountInfoItem.sectionsAttributes!! }
                .filter { it.lineItemsAttributes != null }.flatMap { it.lineItemsAttributes!! }


        lineAttributesList.forEach { lineItem ->
            lineItem.attachmentsAttributes?.let {
                attachmentEntitiesList.addAll(it.map {
                    it.toEntity(
                        lineItem.id!!,
                        AttachmentLinkedTo.line
                    )
                })
            }
        }
        PegLog.d(TAG, "${"After Adding AttachmentEnities-->" + attachmentEntitiesList.size}")

        val ratingTypeItems =
            lineAttributesList.filter { it.ratingType != null }.map { it.ratingType!! }
        val ratingTypeEntities = ratingTypeItems.distinctBy { it.id }.map { it.toEntity() }

        val ratingOptionItems =
            lineAttributesList.filter { it.ratingOption != null }.map { it.ratingOption!! }
        val ratingOptionAttributesItems =
            ratingTypeItems.filter { it.ratingOptionsAttributes != null }
                .flatMap { it.ratingOptionsAttributes!! }
        val ratingOptionEntities =
            ratingOptionItems.plus(ratingOptionAttributesItems).distinctBy { it.id }
                .map { it.toEntity() }

        val lineAttributesEntityList = lineAttributesList.map { it.toEntity() }

        db.inspectionFormDao().insertAll(inspectionForms.map { it.toEntity(it.category?.id) })
//        saveAccountsToLocalDB(accountsInfoItemList)
        db.inspectionFormAccountInfoDao().insertAll(inspectionFormAccountInfoRelationList)
        db.sessionAttributeDao().insertAll(sessionAttributesEntityList)
        db.lineAttributeDao().insertAll(lineAttributesEntityList)
        db.attachmentDao().insertAll(attachmentEntitiesList)
        db.ratingTypeDao().insertAll(ratingTypeEntities)
        db.ratingOptionsAttributeDao().insertAll(ratingOptionEntities)

    }

    //Config time and sync time
    suspend fun getConfigSyncDate(): Date? {
        val syncDate: Date? = db.databaseDao().getLastConfigSyncTime()?.configSyncDate
        return syncDate
    }

    suspend fun saveConfigSyncDate(date: Date) {
        db.databaseDao().insert(DatabaseEntity(0, null, date))
    }

    suspend fun getSyncDate(): Date? {
        val syncDate: Date? = db.databaseDao().getLastSyncTime()?.syncDate
        return syncDate
    }

    suspend fun saveSyncDate(date: Date) {
        db.databaseDao().insert(DatabaseEntity(0, date, null))
    }

    fun getJobs(getbyJobDataFlag: Boolean): List<AccountEntity> {
        if (getbyJobDataFlag) {
            val entities = db.accountDao().getJobByFlag("jobData")
            return entities
        } else {
            val entities = db.accountDao().getAll()
            return entities
        }

    }

    //Counts

    fun getOfflineInspectionFromsCount(): Int {
        return db.inspectionFormDao().count()
    }

    fun getAccountUsersCountFromLocalDB(): Int {
        return db.userDao().count()
    }

    fun getUserModesCountFromLocalDB(): Int {
        return db.userModeDao().count()
    }

    fun getTotalAccountsCount(): Int {
        return db.accountInfoDao().count()
    }

    fun getAllRatingTypesCount(): Int {
        return db.ratingTypeDao().count()
    }

    fun getAllCategoriesCount(): Int {
        return db.categoryDao().count()
    }

    fun getAllCategories(): List<CategoriesItem> {
        val categoryEntities = db.categoryDao().getAll()
        return categoryEntities.map { CategoriesItem(it.fromEntity()) }
    }

    fun getAllCriteria(): List<com.pegdesk.android.model.retrofit.CriteriaItem> {
        val criteriaEntities = db.criteriaDao().getAll()
        return criteriaEntities.map {
            com.pegdesk.android.model.retrofit.CriteriaItem(
                it.id,
                it.name,
                it.activeStatus,
                it.hide
            )
        }

    }

    suspend fun getAllAccountsFromLocalDB(): List<AccountsInfoItem> {
        val mode = PegDeskApp.selectedSessionType.key
        if (PegDeskApp.getRole(baseContext) == UserRole.superAdmin) {
            val items = db.accountInfoDao().getAllForSuperAdmin(mode)
            return items.filter { it.name?.trim()?.isNotEmpty() ?: false }.map { it.fromEntity() }
        } else {

            /*val modes = arrayListOf<String>()
            val userSession = PegDeskApp.getUserSessionMode(baseContext)
            if (userSession == SessionType.All) {
                modes.add(SessionType.External.key)
                modes.add(SessionType.Internal.key)
            } else if (userSession != SessionType.None) {
                modes.add(userSession.key)
            }

            val getAccountIdsLinked = db.userAccountInfoDao()
                .getForUser(PegDeskApp.getLoggedInUser(baseContext)?.id ?: "0")
            val accountIds = getAccountIdsLinked.map { it.account_info_id }

            val list: ArrayList<AccountsInfoItem> = arrayListOf()

            val length = 50

            var start = 0
            var range = start + length
            do {
                if (range > accountIds.size) {
                    range = accountIds.size
                }
                val ids = accountIds.subList(start, range)
                val entities = db.accountInfoDao().getForUser(mode, ids)
                list.addAll(entities.map { it.fromEntity() })

                start = range
                range = start + length
            } while (range < accountIds.size)*/
            val list = db.accountInfoDao().getAll().map { it.fromEntity() }
            return list
        }
    }

    fun clearAllData() {
        GlobalScope.launch {
            try {
                db.clearAllTables()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun getFormsByAccountId(accountId: String, mode: String): List<InspectionFormItem> {

        val inspectionFormsIds = mutableSetOf<String>()

        val inspectionFormsForCateg0 =
            db.inspectionFormDao().getFormsByHiddenAndCategory(false, "0")
        inspectionFormsIds.addAll(inspectionFormsForCateg0.map { it.form_id })
        PegLog.d(TAG, "Inspection Form Category " + "${inspectionFormsForCateg0}")

        val inspectionFormsForAccount =
            db.inspectionFormAccountInfoDao().getFormIdsForAccountID(accountId)
        inspectionFormsIds.addAll(inspectionFormsForAccount.map { it.account_info_id })
        PegLog.d(TAG, "InspectionFormId " + "${inspectionFormsIds}")

        val list =
            ArrayList<InspectionFormItem>()// db.inspectionFormDao().getFormsByAccountId(mode, inspectionFormsIds.toList())

        val length = 50

        var start = 0
        var range = start + length
        do {
            if (range > inspectionFormsIds.size) {
                range = inspectionFormsIds.size
            }
            val ids = inspectionFormsIds.toList().subList(start, range)
            val entities = db.inspectionFormDao().getFormsByAccountId(mode, ids)
            list.addAll(entities.map { it.fromEntity() })

            start = range
            range = start + length
        } while (range < inspectionFormsIds.size)


        return list
    }

    fun getOfflineFormById(mode: String, id: String): List<InspectionFormItem> {
        val entities = db.inspectionFormDao().getOfflineFormsById(mode, id)
        return entities.map { it.fromEntity() }
    }


    fun getFormsByAccountIdOffline(accountId: String, mode: String): List<InspectionFormItem> {

        val inspectionFormsIds = mutableSetOf<String>()

        val inspectionFormsForCateg0 =
            db.inspectionFormDao().getFormsByHiddenAndCategory(false, "0")
        inspectionFormsIds.addAll(inspectionFormsForCateg0.map { it.form_id })

        val inspectionFormsForAccount =
            db.inspectionFormAccountInfoDao().getFormIdsForAccountID(accountId)
        inspectionFormsIds.addAll(inspectionFormsForAccount.map { it.account_info_id })

        val list =
            ArrayList<InspectionFormItem>()// db.inspectionFormDao().getFormsByAccountId(mode, inspectionFormsIds.toList())

        val length = 50

        var start = 0
        var range = start + length
        do {
            if (range > inspectionFormsIds.size) {
                range = inspectionFormsIds.size
            }
            val ids = inspectionFormsIds.toList().subList(start, range)
            val entities = db.inspectionFormDao().getFormsByAccountId(mode, ids)
            list.addAll(entities.map { it.fromEntity() })

            start = range
            range = start + length
        } while (range < inspectionFormsIds.size)


        return list.distinctBy { it.name }.sortedBy { it.id?.toInt() }
    }


    fun getAllAccountUsersLocalDB(accountId: String?): List<UserItem> {
        val completeList = db.userDao().getUserWithAccountsInfos()
        var filteredList = completeList.filter { it.user.active_status.equals("active") }
        accountId?.let {
            filteredList = filteredList.filter {
                it.accounts.filter { it.account_info_id.equals(accountId) }.isNotEmpty()
            }
        }
        return filteredList.map { it.user.fromEntityToUserItem() }
    }

    suspend fun saveInspectionsToDatabase(
        inspectionItems: List<InspectionItem>,
        forceSync: Boolean
    ) {
        //TODO store all other inspection data other than inspection form
        val inspectionEntityItems = inspectionItems.map { it.toEntity() }
        if (forceSync) {
            db.inspectionDao().insertAll(inspectionEntityItems)
        } else {
            db.inspectionDao().insertAllIgnore(inspectionEntityItems)
        }

        //Save Notes Attachment to Db
        val attachmentEntityItems = arrayListOf<AttachmentEntity>()

        inspectionItems.forEach { inspectionItem ->
            inspectionItem.notesattachmentPath?.forEach {
                attachmentEntityItems.add(it.toEntity(inspectionItem.id, AttachmentLinkedTo.notes))
            }
        }

        if (attachmentEntityItems.isNotEmpty()) {
            db.attachmentDao().insertAll(attachmentEntityItems)
        }

        val accountInfosItems =
            inspectionItems.filter { it.accountInfo != null }.map { it.accountInfo!! }
        saveAccountsToLocalDB(accountInfosItems)

        val inspectedByEntity =
            inspectionItems.filter { it.inspectedBy != null }.map { it.inspectedBy }
                .map { it!!.toEntity() }
        db.inspectedByDao().insertAll(inspectedByEntity)

        val addressList = ArrayList<LocationEntity>()
        val startAddresses =
            inspectionItems.filter { it.address != null && it.address!!.startLocation != null }
                .map { it.address!!.startLocation!! }
        val endAddresses =
            inspectionItems.filter { it.address != null && it.address!!.endLocation != null }
                .map { it.address!!.endLocation!! }

        addressList.addAll(startAddresses.map { it.toEntity() })
        addressList.addAll(endAddresses.map { it.toEntity() })

        db.locationDao().insertAll(addressList)

        val inspectionFormItems =
            inspectionItems.filter { it.inspectionForm != null }.map { it.inspectionForm!! }
        PegLog.d(
            TAG,
            "OfflineEndTime " + inspectionItems.filter { it.inspectionForm != null }
                .map { it.endTime })
        PegLog.d(
            TAG,
            "OfflineStartTime " + inspectionItems.filter { it.inspectionForm != null }
                .map { it.startTime })

        saveOfflineInspectionFromsToLocalDB(inspectionFormItems)

        val feedbacks =
            inspectionItems.filter { it.feedback != null && !it.feedback!!.answer.isNullOrEmpty() }
                .map { it.feedback!! }
        if (feedbacks.isNotEmpty())
            saveFeedBackToDb(forceSync, *feedbacks.toTypedArray())
    }

    suspend fun getLocalInspections(
        inspectionFilter: InspectionFilter,
        isPendingInspection: Boolean,
        columnnForSort: String
    ): ArrayList<InspectionItem> {
        val list = arrayListOf<InspectionItem>()

        try {

            val inspectionEntities: List<InspectionWithInspectionForm>

            if (inspectionFilter.id != null) {
                inspectionEntities =
                    db.inspectionDao()
                        .getById(inspectionFilter.id!!, inspectionFilter.sessionType.key)
            } else if (isPendingInspection) {
                inspectionEntities =
                    db.inspectionDao()
                        .getAllPendingInspection(inspectionFilter.sessionType.key, activeStatus)
            } else if (inspectionFilter.fromDate != null && inspectionFilter.toDate != null) {
                inspectionEntities = db.inspectionDao().getDataBetweenTwoDates(
                    inspectionFilter.sessionType.key,
                    DateHelper.getStartDayFromDate(inspectionFilter.fromDate) ?: "",
                    DateHelper.getEndOfDayFromDate(inspectionFilter.toDate) ?: ""
                )
            } else {
                inspectionEntities = db.inspectionDao().getAll(inspectionFilter.sessionType.key)
            }


            var filteredList: List<InspectionWithInspectionForm> = inspectionEntities

            if (inspectionFilter.job != null) {
                filteredList =
                    filteredList.filter { it.inspection.account_id.equals(inspectionFilter.job!!.id!!) }
            }

            if (inspectionFilter.filterType != null) {
                filteredList =
                    filteredList.filter { it.inspection.active_status!!.equals(inspectionFilter.filterType!!.key) }
            }


            //TODO from date and to date filter and sortoption

            list.addAll(filteredList.map { it.fromEntity() })

        } catch (e: Exception) {
            e.printStackTrace()
            PegLog.d(TAG, e.localizedMessage)

        }
        return list
    }

    suspend fun getLocalInspection(id: String): InspectionItem {
        val inspection = db.inspectionDao().getOne(id)
        return inspection.fromEntity()
    }


    suspend fun getInspectionWithInspectionForm(id: String): InspectionWithInspectionForm {
        return db.inspectionDao().getOne(id)
    }


    suspend fun markInspectionAsDeletedLocally(inspectionId: String) {
        try {
            // Mark as deleted and not synced so it gets handled in background sync
            db.inspectionDao().markAsDeletedLocally(inspectionId)
            Log.d(TAG, "Marked inspection $inspectionId as deleted locally")
        } catch (e: Exception) {
            Log.e(TAG, "Error marking inspection $inspectionId as deleted: ${e.message}")
            e.printStackTrace()
        }
    }

    // Add to AppData class
    fun getDeletedInspections(): List<InspectionWithInspectionForm> {
        return db.inspectionDao().getDeletedInspections()
    }

    // Add to AppData class
    suspend fun deleteInspectionFromLocalDB(inspectionId: String) {
        try {
            db.inspectionDao().deleteByInspectionId(inspectionId)

            db.feedbackDao().deleteByInspectionId(inspectionId)

            Log.d(TAG, "Successfully deleted inspection $inspectionId from local DB")
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting inspection $inspectionId: ${e.message}")
            e.printStackTrace()
        }
    }


    suspend fun getOfflineTicketsFromDB(ticketFilter: TicketFilter): ArrayList<TicketItem> {

        val list = arrayListOf<TicketItem>()
        val entities: List<TicketWithAllAttributes>

        if (ticketFilter.id != null) {
            entities = db.ticketDao().getById(ticketFilter.id!!, ticketFilter.sessionType.key)
        } else {
            entities = db.ticketDao().getAll(ticketFilter.sessionType.key)
        }

        var filteredList: List<TicketWithAllAttributes> = entities

        filteredList = filteredList.filter { it.ticket.status.equals(ticketFilter.statusType.key) }

        if (ticketFilter.job != null) {
            filteredList =
                filteredList.filter { it.ticket.account_id.equals(ticketFilter.job!!.id!!) }
        }

        //TODO from date and to date filter to be added

        list.addAll(filteredList.map { it.fromEntity() })
        return list
    }

    suspend fun getOfflineEventsTicketsFromDB(
        ticketFilter: TicketFilter,
        eventId: String
    ): ArrayList<TicketItem> {

        val list = arrayListOf<TicketItem>()
        val entities: List<TicketWithAllAttributes>

        if (ticketFilter.id != null) {
            entities = db.ticketDao().getById(ticketFilter.id!!, ticketFilter.sessionType.key)
        } else {
            entities = db.ticketDao().getAll(ticketFilter.sessionType.key)
        }

        var filteredList: List<TicketWithAllAttributes> = entities

        filteredList = filteredList.filter { it.ticket.status.equals(ticketFilter.statusType.key) }

        if (ticketFilter.job != null) {
            filteredList =
                filteredList.filter { it.ticket.account_id.equals(ticketFilter.job!!.id!!) }
        }
        filteredList = filteredList.filter { it.ticket.ticket_event_id.equals(eventId) }

        //TODO from date and to date filter to be added
        val sortList = filteredList.sortedByDescending { it.ticket.id }

        list.addAll(sortList.map { it.fromEntity() })
        return list
    }


    suspend fun getOfflineScheduleTicketsFromDB(ticketFilter: TicketFilter): ArrayList<ScheduleTicketItem> {

        val list = arrayListOf<ScheduleTicketItem>()
        var entities: List<ScheduleTicketWithAllAttributes>

        if (ticketFilter.id != null) {
            entities =
                db.scheduleTicketsDao().getById(ticketFilter.id!!)
        } else if (ticketFilter.title != null) {
            entities = db.scheduleTicketsDao().getByTitle(ticketFilter.title ?: "")
        } else {
            entities = db.scheduleTicketsDao().getAll()

        }

        var filteredList: List<ScheduleTicketWithAllAttributes> = entities

        // filteredList = filteredList.filter { it.ticket.status.equals(ticketFilter.statusType.key) }

        if (ticketFilter.job != null) {
            filteredList =
                filteredList.filter { it.ticket.account_id.equals(ticketFilter.job!!.id!!) }
        }


        //TODO from date and to date filter to be added

        list.addAll(filteredList.map { it.fromEntity() })

        return list
    }


    suspend fun saveTicketsToLocalDB(
        ticketItems: List<TicketItem>,
        forceSync: Boolean
    ) {

        val ticketEntityItems = ticketItems.map { it.toEntity() }

        if (forceSync)
            db.ticketDao().insertAll(ticketEntityItems)
        else
            db.ticketDao().insertAllIgnore(ticketEntityItems)

        val commentAttributeItems =
            ticketItems.flatMap { it.commentsAttributes ?: arrayListOf() }.map { it.toEntity() }
        db.commentDao().insertAll(commentAttributeItems)

        val attachmentEntityItems = arrayListOf<AttachmentEntity>()

        ticketItems.forEach { ticketItem ->
            ticketItem.attachmentsAttributes?.forEach {
                attachmentEntityItems.add(it.toEntity(ticketItem.id, AttachmentLinkedTo.ticket))
            }
        }

        if (attachmentEntityItems.isNotEmpty()) {
            db.attachmentDao().insertAll(attachmentEntityItems)
        }

        val accountInfosItem =
            ticketItems.filter { it.accountInfo != null }.map { it.accountInfo!! }
        saveAccountsToLocalDB(accountInfosItem)

    }


    suspend fun saveScheduleAssociateTicketsToLocalDB(
        ticketItems: java.util.ArrayList<TicketItem>,
        forceSync: Boolean,
    ) {

        val ticketEntityItems = ticketItems.map { it.toEntity() }

        if (forceSync)
            db.ticketDao().insertAll(ticketEntityItems)
        else
            db.ticketDao().insertAllIgnore(ticketEntityItems)

        val commentAttributeItems =
            ticketItems.flatMap { it.commentsAttributes ?: arrayListOf() }.map { it.toEntity() }
        db.commentDao().insertAll(commentAttributeItems)

        val attachmentEntityItems = arrayListOf<AttachmentEntity>()

        ticketItems.forEach { ticketItem ->
            ticketItem.attachmentsAttributes?.forEach {
                attachmentEntityItems.add(it.toEntity(ticketItem.id, AttachmentLinkedTo.ticket))
            }
        }

        if (attachmentEntityItems.isNotEmpty()) {
            db.attachmentDao().insertAll(attachmentEntityItems)
        }

        val accountInfosItem =
            ticketItems.filter { it.accountInfo != null }.map { it.accountInfo!! }
        saveAccountsToLocalDB(accountInfosItem)

    }


    suspend fun saveScheduleTicketsToLocalDB(
        ticketItems: List<ScheduleTicketItem>,
        forceSync: Boolean
    ) {
        val ticketEntityItems = ticketItems.map { it.toEntity() }

        if (forceSync)
            db.scheduleTicketsDao().insertAll(ticketEntityItems)
        else
            db.scheduleTicketsDao().insertAllIgnore(ticketEntityItems)

        val commentAttributeItems =
            ticketItems.flatMap { it.commentsAttributes ?: arrayListOf() }.map { it.toEntity() }
        db.commentDao().insertAll(commentAttributeItems)

        val attachmentEntityItems = arrayListOf<AttachmentEntity>()

        ticketItems.forEach { ticketItem ->
            ticketItem.attachmentsAttributes?.forEach {
                attachmentEntityItems.add(it.toEntity(ticketItem.id, AttachmentLinkedTo.ticket))
            }
        }

        if (attachmentEntityItems.isNotEmpty()) {
            db.attachmentDao().insertAll(attachmentEntityItems)
        }

        val remainderAttributeItems =
            ticketItems.flatMap { it.reminders ?: arrayListOf() }.map { it.toEntity() }
        db.remaindersDao().insertAll(remainderAttributeItems)


        val ticketEventAttributeItems =
            ticketItems.flatMap { it.ticketEvents ?: arrayListOf() }.map { it.toEntity() }
        db.ticketEventsDao().insertAll(ticketEventAttributeItems)

        val createdByAttributes = arrayListOf<CreatedBy>()

        ticketItems.forEach {
            createdByAttributes.add(it.createdBy)
            db.createdByDao().insertAll(createdByAttributes.map { it.toEntity() })
        }


        val accountInfosItem =
            ticketItems.filter { it.accountInfo != null }.map { it.accountInfo!! }
        saveAccountsToLocalDB(accountInfosItem)

    }


    suspend fun saveTicketsWithAttachments(
        ticketItem: TicketItem,
        commentAttachmentEntities: ArrayList<AttachmentEntity>
    ) {

        db.ticketDao().insert(ticketItem.toEntity())

        val commentAttributeItems =
            ticketItem.commentsAttributes?.map { it.toEntity() }
        commentAttributeItems?.let {
            db.commentDao().insertAll(commentAttributeItems)
        }

        ticketItem.accountInfo?.let {
            saveAccountsToLocalDB(arrayListOf(it))
        }

        val attachmentsEntities = arrayListOf<AttachmentEntity>()

        commentAttachmentEntities.forEach {
            if (it.local_image_path == null && it.local_image_uri != null) {
                it.local_image_path = getFilePathFromUri(
                    it.comment_id ?: it.line_attribute_id ?: "noId",
                    Uri.parse(it.local_image_uri)
                )
                attachmentsEntities.add(it)
            } else if (it.local_image_path != null) {
                attachmentsEntities.add(it)
            }
        }

        if (attachmentsEntities.isNotEmpty()) {
            db.attachmentDao().insertAll(attachmentsEntities)
        }
        if (ticketItem.ticketEventId?.isNotEmpty() == true) {

        }
    }

    suspend fun saveAttachments(entities: ArrayList<AttachmentEntity>) {
        PegLog.d(TAG, "${"In Save Attachments" + entities.size}")
        val attachmentsEntities = arrayListOf<AttachmentEntity>()

        entities.forEach {
            if (it.local_image_path == null && it.local_image_uri != null) {
                it.local_image_path = getFilePathFromUri(
                    it.comment_id ?: it.line_attribute_id ?: it.ticket_id ?: it.quote_id ?: "noId",
                    Uri.parse(it.local_image_uri)
                )
                attachmentsEntities.add(it)
            } else if (it.local_image_path != null) {
                attachmentsEntities.add(it)
            }
        }
        PegLog.d(TAG, "${"Attachment Entities Size " + attachmentsEntities.size}")
        for (i in attachmentsEntities.indices) {
            PegLog.d(
                TAG,
                "${"Attachment Local Image Path" + attachmentsEntities[i].local_image_path}"
            )
        }


        if (attachmentsEntities.isNotEmpty()) {
            db.attachmentDao().insertAll(attachmentsEntities)
        }
    }

    suspend fun saveFeedBackToDb(forceSync: Boolean, vararg feedbackItems: FeedbackItem) {
        if (forceSync) {
            db.feedbackDao().insertAll(feedbackItems.map { it.toEntity() })
            val answerList = feedbackItems.filter { it.answer != null }.flatMap { it.answer!! }
            db.answerDao().insertAll(
                answerList.map { it.toEntity() })
            db.questionDao()
                .insertAll(answerList.filter { it.question != null }
                    .map { it.question!!.toEntity() })
        } else {
            db.feedbackDao().insertAllIgnore(feedbackItems.map { it.toEntity() })
            val answerList = feedbackItems.filter { it.answer != null }.flatMap { it.answer!! }
            db.answerDao().insertAllIgnore(
                answerList.map { it.toEntity() })
            db.questionDao()
                .insertAllIgnore(answerList.filter { it.question != null }
                    .map { it.question!!.toEntity() })
        }
    }

    fun getToSyncTickets(): List<TicketWithAllAttributes> {
        return db.ticketDao().getToSyncItems()
    }

    fun getToSyncInspections(): List<InspectionWithInspectionForm> {
        return db.inspectionDao().getToSyncItems()
    }


    fun getUserItems(accountId: String): List<UserItem> {
        val users = db.userDao().getUserItemsForAccount(accountId)
        return users.map { it.fromEntityToUserItem() }
    }

    fun getUserItems(): List<UserItem> {
        val users = db.userDao().getAll()
        return users.map { it.fromEntityToUserItem() }
    }

    fun inspectionRequiresSync(inspectionId: String) {
        db.inspectionDao().updateSync(inspectionId, false)
    }

    fun getFeedbackByInspection(inspectionId: String): FeedbackWithAnswer? {
        return db.feedbackDao().getByInspectionID(inspectionId)
    }

    fun deleteFeedback(feedback: FeedbackWithAnswer) {
        db.feedbackDao().delete(feedback.feedback)
        feedback.answer?.forEach {
            db.answerDao().delete(it.answer)
        }
    }


    fun setInspectionSynced(id: String, issync: Boolean) {
        db.inspectionDao().updateSync(id, issync)
    }

    suspend fun saveQuoteToDb(quoteEntity: QuoteEntity, list: List<UriAttachmentPojo>?) {
        db.quoteDao().insert(quoteEntity)
        val attachmentsEntities = arrayListOf<AttachmentEntity>()
        list?.let {
            it.forEach {
                if (it.path == null && it.uri != null) {
                    it.path = getFilePathFromUri(quoteEntity.id, it.uri)
                    attachmentsEntities.add(it.toEntity(quoteEntity.id, AttachmentLinkedTo.quote))
                } else if (it.path != null) {
                    attachmentsEntities.add(it.toEntity(quoteEntity.id, AttachmentLinkedTo.quote))
                }
            }
        }

        if (attachmentsEntities.isNotEmpty()) {
            db.attachmentDao().insertAll(attachmentsEntities)
        }
    }

    fun updateLineItem(it: LineItemAttribute) {
        val lineItemEntity = it.toEntity()
        db.lineAttributeDao().update(lineItemEntity)
    }

    fun getLocalQuotes(): List<QuoteEntity> {
        return db.quoteDao().getAll()
    }


    fun deleteQuote(it: QuoteEntity, list: List<AttachmentEntity>?) {
        db.quoteDao().delete(it)
        list?.let {
            deleteAttachments(list)
        }
    }

    fun getLocalFeedbacksNeedingSync(): List<FeedbackWithAnswer> {
        return db.feedbackDao().getUnSynced()
    }

    fun getLocalCommentsNeedingSync(): List<CommentWithAllAttributes> {
        return db.commentDao().getUnSynced()
    }

    fun getOfflineTicket(id: String): TicketWithAllAttributes {
        return db.ticketDao().getById(id)
    }

    fun deleteComment(commentEntity: List<CommentWithAllAttributes>) {
        commentEntity.forEach {
            db.commentDao().delete(it.comment)
        }
        val attachmentList = commentEntity.filter { it.attachmentAttributes != null }
            .flatMap { it.attachmentAttributes!! }
        deleteAttachments(attachmentList)
    }

    fun deleteTicket(localTicketAttribute: TicketWithAllAttributes) {
        db.ticketDao().delete(localTicketAttribute.ticket)
        localTicketAttribute.attachmentAttributes?.let {
            deleteAttachments(it)
        }
    }

    fun deleteInspection(inspectionWithInspectionForm: InspectionWithInspectionForm) {
        inspectionWithInspectionForm.inspectionForm?.sections?.let {
            it.forEach {
                it.lineAttributes.forEach {
                    db.lineAttributeDao().delete(it.lineAttribute)
                }
                db.sessionAttributeDao().delete(it.section)
            }
        }
        inspectionWithInspectionForm.inspectionForm?.inspection?.let {
            db.inspectionFormDao().delete(
                it
            )
        }
        inspectionWithInspectionForm.startLocation?.let {
            db.locationDao().delete(it)
        }
        inspectionWithInspectionForm.endLocation?.let {
            db.locationDao().delete(it)
        }
        db.inspectionDao().delete(inspectionWithInspectionForm.inspection)
    }

    fun deleteParticularId(inspectionItem: InspectionItem) {
        var id = ArrayList<String>()
        id.add(inspectionItem.id)
        db.inspectionDao().deleteById(id)
    }

    fun deleteOfflineInspectionForm(inspectionId: String) {
        var id = ArrayList<String>()
        id.add(inspectionId)
        db.inspectionDao().deleteById(id)

    }

    suspend fun getFilePathForN(uri: Uri): String? {
        val returnCursor = contentResolver.query(uri, null, null, null, null)
        /*
     * Get the column indexes of the data in the Cursor,
     *     * move to the first row in the Cursor, get the data,
     *     * and display it.
     * */
        val nameIndex = returnCursor!!.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        val sizeIndex = returnCursor.getColumnIndex(OpenableColumns.SIZE)
        returnCursor.moveToFirst()
        val name = returnCursor.getString(nameIndex)
        val size = java.lang.Long.toString(returnCursor.getLong(sizeIndex))
        val file = File(filesDir, name)
        try {
            val inputStream: InputStream? = contentResolver.openInputStream(uri)
            val outputStream = FileOutputStream(file)
            var read = 0
            val maxBufferSize = 1 * 1024 * 1024
            val bytesAvailable: Int = inputStream!!.available()

            //int bufferSize = 1024;
            val bufferSize = Math.min(bytesAvailable, maxBufferSize)
            val buffers = ByteArray(bufferSize)
            while (inputStream.read(buffers).also { read = it } != -1) {
                outputStream.write(buffers, 0, read)
            }
            Log.e("File Size", "Size " + file.length())
            inputStream.close()
            outputStream.close()
            Log.e("File Path", "Path " + file.getPath())
            Log.e("File Size", "Size " + file.length())
        } catch (e: Exception) {
            Log.e("Exception", e.message!!)
        }
        return file.getPath()
    }


    suspend fun getFilePathFromUri(id: String, uri: Uri): String {
        val extension = contentResolver.getType(uri)?.getExtensionFromMimeType(".png") ?: ".png"
        PegLog.d(TAG, "Extension" + extension)
        val inputStream = getContentResolver().openInputStream(uri)
        val file =
            File.createTempFile("${id}_${System.currentTimeMillis()}", extension, cacheDir)
        inputStream.use { input ->
            val outputStream = FileOutputStream(file)
            outputStream.use { output ->
                val buffer = ByteArray(4 * 1024) // buffer size
                while (true) {
                    val byteCount = input?.read(buffer) ?: 0
                    if (byteCount < 0) break
                    output.write(buffer, 0, byteCount)
                }
                output.flush()
            }
        }
        return file.absolutePath
    }

    fun getAttachmentsForQuote(id: String): List<AttachmentEntity> {
        return db.attachmentDao().getAllForQuote(id)
    }

    fun deleteAttachments(list: List<AttachmentEntity>) {
        list.forEach {
            db.attachmentDao().delete(it)
        }
    }

    fun getRecentInspectionForm(
        inspectionFilter: InspectionFilter,
        inspectionId: String,
        mode: String,
        formId: String?, formName: String
    ): ArrayList<InspectionItem> {
        val list = arrayListOf<InspectionItem>()
        val active_status = "completed"
        try {
            val inspectionEntities: List<InspectionWithInspectionForm>

            inspectionEntities =
                db.inspectionDao().getRecentInspectionForm(mode, formId ?: "", active_status)
            var filteredList: List<InspectionWithInspectionForm> = inspectionEntities
            filteredList =
                filteredList.filter { it.inspectionForm?.inspection?.name.equals(formName) }

            list.addAll(filteredList.map { it.fromEntity() })


        } catch (e: Exception) {
            e.printStackTrace()

        }
        return list
    }

    /*fun getOfflineFormsById(id: String): List<InspectionFormWithSectionAttributes> {

        val getOfflineForm =db.inspectionFormDao().getInspectionFormsWithSectionAttribues(id)
        return  getOfflineForm


    }*/

    /* fun getFormByFormId(id: String): List<InspectionWithInspectionForm>{
         val inspectionEntities: List<InspectionWithInspectionForm>

         if (id != null) {
             inspectionEntities =
                 db.inspectionDao()
                     .getById(id!!, FilterType.allInspections.key)
             return  inspectionEntities
         }
         return inspectionEntities
     }*/

    suspend fun saveTeamChecklistLogToLocalDB(
        items: List<TeamChecklistLogData>,
        forceSync: Boolean
    ) {

        val entityItems = items.map { it.toEntity() }

        if (forceSync)
            db.teamCheckListLogDao().insertAll(entityItems)
        else
            db.teamCheckListLogDao().insertAllIgnore(entityItems)

        val managerEntities = items.mapNotNull { it.manager?.toEntity() }
        db.userDao().insertAllIgnore(managerEntities)


    }

    suspend fun saveTeamChecklistToLocalDB(
        items: List<TeamCheckListData>,
        forceSync: Boolean,
        is_sync: Boolean
    ) {

        val allAccountItems = items.filter { it.account != null }.map { it.account!! }
        val allEmployeeItems = items.filter { it.employee != null }.map { it.employee!! }
        val allConductedByItems = items.filter { it.conductedBy != null }.map { it.conductedBy!! }
        val allSectionDatas =
            items.filter { it.sections != null }.flatMap { it.sections!! }.distinctBy { it.id }
        val allLineItems = allSectionDatas.filter { it.lineItems != null && it.lineItems.size > 0 }
            .flatMap { it.lineItems!! }.distinctBy { it.id }


        val allUserItems = (allEmployeeItems + allConductedByItems).distinctBy { it.id }

        val entityItems = items.map { it.toEntity(is_sync) }

        if (forceSync) {
            db.teamCheckListDao().insertAll(entityItems)
            db.teamCheckListSectionDao().insertAll(allSectionDatas.map { it.toEntity() })
            db.teamChecklistLineItemDao().insertAll(allLineItems.map { it.toEntity() })
        } else {
            db.teamCheckListDao().insertAllIgnore(entityItems)
            db.teamCheckListSectionDao().insertAllIgnore(allSectionDatas.map { it.toEntity() })
            db.teamChecklistLineItemDao().insertAllIgnore(allLineItems.map { it.toEntity() })
        }
        val jobsData = allAccountItems// Your list of CompanyData from the response
        allAccountItems.forEach { companyData ->
            companyData.flag = "fromChecklist" // Set the source identifier
        }
        db.accountDao().insertAllIgnore(jobsData.map { it.toEntity() })
        //  db.accountDao().insertAllIgnore(allAccountItems.map { it.toEntity() })
        db.userDao().insertAllIgnore(allUserItems.map { it.toEntity() })

        Log.d(TAG, "Saved Team Checklist to local db")
    }


    fun getLocalTeamCheckList(): List<TeamCheckListData> {
        val checkListEntities = db.teamCheckListDao().getAllWithAttributes()
        return checkListEntities.map { it.fromEntity() }
    }

    fun getLocalTeamCheckListUnsynced(): List<TeamCheckListData> {
        val checkListEntities = db.teamCheckListDao().getAllUnsyncedWithAttributes()
        return checkListEntities.map { it.fromEntity() }
    }

    fun getLocalTeamCheckListLog(): List<TeamChecklistLogData> {
        val checkListLogEntities = db.teamCheckListLogDao().getAll()
        return checkListLogEntities.map { it.fromEntity() }
    }

    fun getLocalTeamCheckListLogUnsynced(): List<TeamChecklistLogData> {
        val checkListLogEntities = db.teamCheckListLogDao().getUnSynced()
        return checkListLogEntities.map { it.fromEntity() }
    }


    fun getLocalTeamManagerListUnsynced(): List<TeamManagerCheckListDataWithAllAttributes> {
        return db.teamCheckListManagerDao().getUnSynced()
    }

    suspend fun saveCheckListLogToDb(list: List<TeamCheckListLogEntity>) {
        val id = db.teamCheckListLogDao().insertAll(list)
        Log.d(TAG, "savedDb..." + id)
    }

    suspend fun updateCheckListLogToDb(teamCheckListLogEntity: TeamCheckListLogEntity) {
        db.teamCheckListLogDao().updateEditableItems(
            teamCheckListLogEntity.id,
            teamCheckListLogEntity.tc_issued,
            teamCheckListLogEntity.tc_returned,
            teamCheckListLogEntity.returned,
            teamCheckListLogEntity.manager_id,
            teamCheckListLogEntity.is_sync
        )
    }


    fun deleteTeamChecklistLog(teamCheckListLogEntity: TeamCheckListLogEntity) {
        db.teamCheckListLogDao().delete(teamCheckListLogEntity)
    }

    fun createNewTeamChecklistLog(teamCheckListLogEntity: TeamCheckListLogEntity) {
        db.teamCheckListLogDao().insert(teamCheckListLogEntity)
    }

    fun getUsers(role: String): List<UserEntity> {
        return db.userDao().getUsersAsPerRole(role);
    }

    fun getUsersExcludingRole(role: String): List<UserEntity> {
        return db.userDao().getUsersExcludingRole(role);
    }

    fun getUsersExcludingRoles(roles: List<String>): List<UserEntity> {
        return db.userDao().getUsersExcludingRoles(roles);
    }

    fun getUsersAsPerRoles(role: List<String>): List<UserEntity> {
        return db.userDao().getUsersAsPerRoles(role);
    }

    fun getUsers(): List<UserEntity> {
        return db.userDao().getAll();
    }

    suspend fun saveTrainingLoglistToLocalDB(
        items: List<TrainingLogListData>,
        forceSync: Boolean
    ) {

        val ticketEntityItems = items.map { it.toEntity() }

        if (forceSync)
            db.traningLogListDao().insertAll(ticketEntityItems)
        else
            db.traningLogListDao().insertAllIgnore(ticketEntityItems)

    }

    fun getLocalTrainingLog(): List<TrainingLogListData> {
        val categoryEntities = db.traningLogListDao().getAll()
        return categoryEntities.map { it.fromEntity() }
    }

    suspend fun saveTrainingLogToDb(trainingLogListEntity: TrainingLogListEntity) {
        val id = db.traningLogListDao().insert(trainingLogListEntity)
        Log.d(TAG, "savedDb..." + id)
    }


    suspend fun updateTrainingLogToDb(trainingLogListEntity: TrainingLogListEntity) {
        val id = db.traningLogListDao().updateEditableItems(
            trainingLogListEntity.id,
            trainingLogListEntity.instructor,
            trainingLogListEntity.location,
            trainingLogListEntity.title,
            trainingLogListEntity.date,
            trainingLogListEntity.verification_number,
            trainingLogListEntity.is_sync
        )
        Log.d(TAG, "savedDb..." + id)
    }

    fun getLocalTrainingLogNeedingSync(): List<TrainingLogListEntity> {
        return db.traningLogListDao().getUnSynced()
    }

    fun deleteTrainingLog(trainingLogListEntity: TrainingLogListEntity) {
        db.traningLogListDao().delete(trainingLogListEntity)
    }

    fun createNewTrainingLog(trainingLogListEntity: TrainingLogListEntity) {
        db.traningLogListDao().insert(trainingLogListEntity)
    }

    suspend fun saveTeamChecklistSupervisorLogToLocalDB(
        items: List<TeamCheckListSupervisorData>,
        forceSync: Boolean
    ) {
        val allAttributesEntityItem = items.map { it.toEntity(true) }

        val allAccountItems =
            allAttributesEntityItem.filter { it.account != null }.map { it.account!! }
        val allManagerItems =
            allAttributesEntityItem.filter { it.manager != null }.map { it.manager!! }
        val allSupervisorItems =
            allAttributesEntityItem.filter { it.supervisor != null }.map { it.supervisor!! }
        val allCompanyItems =
            allAttributesEntityItem.filter { it.company != null }.map { it.company!! }
        val allSectionDatas =
            allAttributesEntityItem.map { it.sections }

        val allWorkerItems = allSectionDatas.filter { it.worker != null }.map { it.worker!! }

        val entityItems = allAttributesEntityItem.map { it.teamCheckListSupervisorEntity }

        if (forceSync)
            db.teamCheckListSupervisorDao().insertAll(entityItems)
        else
            db.teamCheckListSupervisorDao().insertAllIgnore(entityItems)

        val jobsData = allAccountItems// Your list of CompanyData from the response
        allAccountItems.forEach { accountData ->
            accountData.flag = "fromChecklistSupervisor" // Set the source identifier
        }
        db.accountDao().insertAllIgnore(jobsData)

        //  db.accountDao().insertAllIgnore(allAccountItems)

        db.userDao().insertAllIgnore(allManagerItems)
        db.userDao().insertAllIgnore(allSupervisorItems)
        db.userDao().insertAllIgnore(allWorkerItems)

        db.teamCheckListSupervisorSectionDao()
            .insertAll(allSectionDatas.map { it.teamCheckListSupervisorSectionEntity })
        val companies = allCompanyItems// Your list of CompanyData from the response
        companies.forEach { companyData ->
            companyData.flag = "fromSupervisor" // Set the source identifier
        }
        db.companyDao().insertAllIgnore(companies)
    }

    fun getLocalTeamSupervisorList(): List<TeamCheckListSupervisorData> {
        val checkListEntities = db.teamCheckListSupervisorDao().getAll()
        return checkListEntities.map { it.fromEntity() }
    }

    fun getLocalTeamSupervisorListUnsynced(): List<TeamSupervisorlistWithAllAttributes> {
        return db.teamCheckListSupervisorDao().getUnSynced()
    }

    /*
        suspend fun updateSupervisorListToDb(teamCheckListLogEntity: TeamCheckListSupervisorEntity) {
            val id = db.teamCheckListSupervisorDao().updateEditableItems(
                teamCheckListLogEntity.id,
                teamCheckListLogEntity.tc_issued,
                teamCheckListLogEntity.tc_returned,
                teamCheckListLogEntity.returned,
                teamCheckListLogEntity.is_sync
            )
            Log.d(TAG, "savedDb..." + id)
        }
    */
    fun updateCompanyInLocalDBWithIgnore(usersItemList: List<CompanyData>) {
        val companies = usersItemList// Your list of CompanyData from the response
        usersItemList.forEach { companyData ->
            companyData.flag = "companyData" // Set the source identifier
        }
        db.companyDao().insertAll(companies.map { it.toEntity() })
        val entities = db.companyDao().getCompaniesByFlag("companyData")
        Log.i(TAG, "entities..." + entities.size)
    }


    fun storeAccountsToDB(jobsList: ArrayList<JobsData>) {
        val jobsData = jobsList// Your list of CompanyData from the response
        jobsList.forEach { companyData ->
            companyData.flag = "jobData" // Set the source identifier
        }
        db.accountDao().insertAll(jobsData.map { it.toEntity() })
        /*  val companies =  usersItemList// Your list of CompanyData from the response
          usersItemList.forEach { companyData ->
              companyData.flag = "companyData" // Set the source identifier
          }
          db.companyDao().insertAll(companies.map { it.toEntity() })*/
        // db.accountDao().insertAllIgnore(jobsList.map { it.toEntity() })
    }

    fun saveManagerChecklistLogToLocalDB(
        toList: List<TeamManagerChecklistData>,
        forceSync: Boolean
    ) {
        val ticketEntityItems = toList.map { it.toEntity(true) }

        if (forceSync)
            db.teamCheckListManagerDao()
                .insertAll(ticketEntityItems.map { it.teamCheckListTeamCheckListManagerEntity })
        else
            db.teamCheckListManagerDao()
                .insertAllIgnore(ticketEntityItems.map { it.teamCheckListTeamCheckListManagerEntity })


        val managerEntities = toList.mapNotNull { it.manager?.toEntity() }
        db.userDao().insertAllIgnore(managerEntities)

        val userEntities = toList.mapNotNull { it.user?.toEntity() }
        db.userDao().insertAllIgnore(userEntities)

        val companyEntities = toList.mapNotNull { it.company?.toEntity() }
        db.companyDao().insertAllIgnore(companyEntities)

        val sectionEntities = toList.mapNotNull { it.sections?.toEntity() }
        db.teamCheckListManagerSectionDao().insertAll(sectionEntities)

        val supervisorEntities =
            toList.filter { it.sections != null && it.sections!!.supervisor != null }
                .map { it.sections!!.supervisor!! }
        db.userDao().insertAllIgnore(supervisorEntities.map { it.toEntity() })

        val accountEntities = toList.filter { it.sections != null && it.sections!!.account != null }
            .map { it.sections!!.account!! }
        val jobsData = accountEntities// Your list of CompanyData from the response
        accountEntities.forEach { companyData ->
            companyData.flag = "fromManagerChecklist" // Set the source identifier
        }
        db.accountDao().insertAllIgnore(jobsData.map { it.toEntity() })

        //db.accountDao().insertAllIgnore(accountEntities.map { it.toEntity() })
    }

    fun saveManagerChecklistNeedUpdateToDb(item: TeamManagerChecklistData) {
        val entity = item.toEntity(false)
        db.teamCheckListManagerDao().insert(entity.teamCheckListTeamCheckListManagerEntity)

        entity.teamManagerCheckListSectionEntity.teamManagerChecklistSection.let {
            db.teamCheckListManagerSectionDao().insert(it)
        }
    }

    fun deleteTeamChecklist(teamCheckListEntity: TeamCheckListEntity) {
        db.teamCheckListDao().delete(teamCheckListEntity)
    }

    fun deleteTeamChecklistSections(list: List<TeamChecklistSectionEntity>) {
        db.teamCheckListSectionDao().deleteAll(list)
    }

    fun deleteTeamChecklistLineItems(list: List<TeamChecklistLineItemEntity>) {
        db.teamChecklistLineItemDao().deleteAll(list)
    }

    fun getManagerCheckListLocal(): List<TeamManagerChecklistData>? {
        val checkListManagerEntity = db.teamCheckListManagerDao().getAll()
        return checkListManagerEntity.map { it.fromEntity() }

    }

    fun getCompanyList(): List<CompanyEntity> {
        val entities = db.companyDao().getAll() //.getCompaniesByFlag("companyData")
        return entities
    }

    fun saveTeamChecklistSupervisorRequestToLocalDb(list: ArrayList<TeamCheckListSupervisorSummaryItem>) {
        val checklists = arrayListOf<TeamCheckListSupervisorEntity>()
        val sections = arrayListOf<TeamChecklistSupervisorSectionEntity>()
        list.forEach {
            val item = it.toEntity(false, PegDeskApp.getLoggedInUser(applicationContext)?.id ?: "")
            checklists.add(item.teamCheckListSupervisorEntity)
            sections.add(item.sections.teamCheckListSupervisorSectionEntity)
        }
        db.teamCheckListSupervisorDao().insertAll(checklists)
        db.teamCheckListSupervisorSectionDao().insertAll(sections)
    }

    fun deleteTeamChecklistSupervisorItems(vararg entities: TeamSupervisorlistWithAllAttributes) {
        db.teamCheckListSupervisorSectionDao()
            .deleteAll(entities.map { it.sections.teamCheckListSupervisorSectionEntity })
        db.teamCheckListSupervisorDao().deleteAll(entities.map { it.teamCheckListSupervisorEntity })
    }

    fun saveCheckListManagerSummeryToDb(
        summaryItems: List<TeamCheckListManagerSummaryItem>,
        selectedMonth: String,
        selectedYear: String,
        managerId: String,
        companyId: String,
        userId: String
    ) {
        val saveList = summaryItems.map {
            it.toEntity(
                selectedMonth,
                selectedYear,
                managerId,
                companyId,
                userId
            )
        }
        val entities = saveList.map { it.teamCheckListTeamCheckListManagerEntity }
        val sectionEntities =
            saveList.map { it.teamManagerCheckListSectionEntity.teamManagerChecklistSection }
        db.teamCheckListManagerDao().insertAll(entities)
        db.teamCheckListManagerSectionDao().insertAll(sectionEntities)
    }

    fun deleteTeamChecklistManagerItems(createItemList: List<TeamManagerCheckListDataWithAllAttributes>) {
        db.teamCheckListManagerSectionDao()
            .deleteAll(createItemList.map { it.teamManagerCheckListSectionEntity.teamManagerChecklistSection })
        db.teamCheckListManagerDao()
            .deleteAll(createItemList.map { it.teamCheckListTeamCheckListManagerEntity })
    }

    fun deleteTeamChecklistManagerSection(entity: TeamManagerCheckListSectionEntity) {
        db.teamCheckListManagerSectionDao().delete(entity)
    }

    fun getLogbookRestroomDatas(): List<LogBookRestroomWithAllAttributes> {
        return db.logBookRestroomDao().getAll()
    }

    fun saveLogbookRestroomDatas(forceSync: Boolean, list: Array<LogBookRestroomData>) {

        val restroomData = list.map { it.toEntity(true) }
        val commentsData = list.map { it.comments.toEntity(true) }
        val shiftsData = list.flatMap { it.shifts }.map { it.toEntity(true) }
        val sectionsData = list.map { it.section.toEntity(true) }
        val linesData = list.map { it.section }.flatMap { it.lineItems }.map { it.toEntity(true) }
        val employeeDatas = list.flatMap { it.shifts }.filter { it.employee != null }
            .map { it.employee!!.toEntity() }

        val userDatas = list.filter { it.user != null }.map { it.user!!.toEntity() }
        val users = userDatas + employeeDatas
        db.userDao().insertAllIgnore(users)

        if (forceSync) {
            db.logBookRestroomDao().insertAll(restroomData)
            db.logBookRestroomCommentDao().insertAll(commentsData)
            db.logBookRestroomShiftDao().insertAll(shiftsData)
            db.logBookRestroomSectionDao().insertAll(sectionsData)
            db.logBookRestroomLineItemDao().insertAll(linesData)
        } else {
            db.logBookRestroomDao().insertAllIgnore(restroomData)
            db.logBookRestroomCommentDao().insertAllIgnore(commentsData)
            db.logBookRestroomShiftDao().insertAllIgnore(shiftsData)
            db.logBookRestroomSectionDao().insertAllIgnore(sectionsData)
            db.logBookRestroomLineItemDao().insertAllIgnore(linesData)
        }
    }

    fun saveLogbookRestroomCreateRequests(restroomDataList: ArrayList<CreateRestroomRequestData>): List<LogBookRestroomData> {
        val listOfIdsToFetch = arrayListOf<String>()

        restroomDataList.forEach {
            val restroomWithAllAttributesEntity = it.toEntity()
            db.userDao()
                .insertAll(restroomWithAllAttributesEntity.shifts.filter { it.employee != null }
                    .map { it.employee!! })
            db.logBookRestroomDao().insert(restroomWithAllAttributesEntity.logBookRestroom)
            db.logBookRestroomShiftDao()
                .insertAll(restroomWithAllAttributesEntity.shifts.map { it.logBookShift })
            db.logBookRestroomCommentDao().insert(restroomWithAllAttributesEntity.comment)
            db.logBookRestroomSectionDao()
                .insert(restroomWithAllAttributesEntity.section.logBookSection)
            db.logBookRestroomLineItemDao()
                .insertAll(restroomWithAllAttributesEntity.section.lineItems)
        }

        val savedEntities = db.logBookRestroomDao().getWithIds(listOfIdsToFetch.toList())

        return savedEntities.map { it.fromEntity() }
    }

    fun getLocalLogBookRestroomUnSynced(): List<LogBookRestroomWithAllAttributes> {
        return db.logBookRestroomDao().getUnSynced()
    }

    fun deleteLogBookRestroom(items: ArrayList<LogBookRestroomWithAllAttributes>) {
        db.logBookRestroomLineItemDao().deleteAll(items.map { it.section }.flatMap { it.lineItems })
        db.logBookRestroomSectionDao().deleteAll(items.map { it.section.logBookSection })
        db.logBookRestroomCommentDao().deleteAll(items.map { it.comment })
        db.logBookRestroomShiftDao().deleteAll(items.flatMap { it.shifts }.map { it.logBookShift })
        db.logBookRestroomDao().deleteAll(items.map { it.logBookRestroom })
    }

    fun updateLogbookRestroomForUpdateWhenOnline(restroomDataList: ArrayList<LogBookRestroomData>) {
        val restroomEntity = restroomDataList.map { it.toEntity(false) }
        db.logBookRestroomDao().updateAll(restroomEntity)

        val sectionEntity = restroomDataList.map { it.section.toEntity(false) }
        db.logBookRestroomSectionDao().updateAll(sectionEntity)

        val lineItemEntities =
            restroomDataList.map { it.section }.flatMap { it.lineItems }.map { it.toEntity(false) }
        db.logBookRestroomLineItemDao().updateAll(lineItemEntities)

        val commentEntity = restroomDataList.map { it.comments.toEntity(false) }
        commentEntity.forEach {
            db.logBookRestroomCommentDao().updateEditableItems(
                it.id,
                it.comments,
                it.measure_taken,
                it.restroom,
                it.discrepancies,
                false
            )
        }

        val shiftEntities = restroomDataList.flatMap { it.shifts }.map { it.toEntity(false) }
        db.logBookRestroomShiftDao().updateAll(shiftEntities)
    }

    fun saveRequestForm(restroomDataList: CreateRequestFormRequestData): List<RequestFormData> {

        val restroomEntity =
            restroomDataList.toEntity(PegDeskApp.getLoggedInUser(applicationContext)?.id ?: "");
        db.requestFormDao().insert(restroomEntity)

        val sectionData = restroomDataList.sections.toEntity(restroomEntity.id)
        db.requestFormSectionDao().insert(sectionData)
        val lineItemEntities =
            restroomDataList.sections.lineItems.map { it.toEntity(sectionData.id) }
        db.requestFormLineItemDao().insertAll(lineItemEntities)
        val savedEntities = db.requestFormDao().getAll()
        return savedEntities.map { it.fromEntity() }
    }

    fun updateRequestFormUpdateWhenOnline(restroomDataList: RequestFormData) {
        val restroomEntity = restroomDataList.toEntity(false)
        db.requestFormDao().insert(restroomEntity)

        val sectionEntity = restroomDataList.sections!!.toEntity(false)
        db.requestFormSectionDao().insert(sectionEntity)

    }

    fun getRequestFormDatas(): List<RequestFormWithAllAttributes> {
        return db.requestFormDao().getAll()
    }

    fun getRequestFormsUnsynced(): List<RequestFormWithAllAttributes> {
        return db.requestFormDao().getUnSynced()
    }

    fun saveRequestFormDatas(forceSync: Boolean, list: Array<RequestFormData>) {
        val requestFormData = list.map { it.toEntity(true) }
        val sectionsData = list.map { it.sections!!.toEntity(true) }
        val linesData =
            list.map { it.sections }.flatMap { it!!.lineItems!! }.map { it.toEntity(false) }

        val userDatas = list.map { it.user!!.toEntity() }
        val givenToDatas = list.map { it.givenTo!!.toEntity() }
        val users = userDatas + givenToDatas
        db.userDao().insertAllIgnore(users)

        if (forceSync) {
            db.requestFormDao().insertAll(requestFormData)
            db.requestFormSectionDao().insertAll(sectionsData)
            db.requestFormLineItemDao().insertAll(linesData)
        } else {
            db.requestFormDao().insertAllIgnore(requestFormData)
            db.requestFormSectionDao().insertAllIgnore(sectionsData)
            db.requestFormLineItemDao().insertAllIgnore(linesData)
        }
    }

    suspend fun saveFormAccessActions(item: FormAccessActions) {
        db.formAccessActionsDao()
            .insert(item.toEntity(PegDeskApp.getLoggedInUser(baseContext)?.id ?: "10000234"))
    }

    fun getFormAccessActions(): FormAccessActions? {
        val formAccessEntity = db.formAccessActionsDao()
            .getById(PegDeskApp.getLoggedInUser(baseContext)?.id ?: "10000234")
        return formAccessEntity?.fromEntity();
    }

    fun getFormPropertyValue(columnName: String): Boolean {
        val userId = PegDeskApp.getLoggedInUser(baseContext)?.id ?: "10000234"
        val formAccessValue = db.formAccessActionsDao().getPropertyValue(columnName, userId)
        Log.d("DebugTag", "ColumnName: $columnName, Value: $formAccessValue")
        return formAccessValue ?: false
    }

    fun updateTeamCheckListSupervisor(item: TeamCheckListSupervisorData) {
        val allAttributes = item.toEntity(false)
        db.teamCheckListSupervisorDao().update(allAttributes.teamCheckListSupervisorEntity)
        db.teamCheckListSupervisorSectionDao()
            .update(allAttributes.sections.teamCheckListSupervisorSectionEntity)
    }

    fun deleteRequestForm(item: RequestFormWithAllAttributes) {
        db.requestFormLineItemDao().deleteAll(item.section.lineItems)
        db.requestFormSectionDao().delete(item.section.sectonView)
        db.requestFormDao().delete(item.requestFormEntity)

    }

    suspend fun saveJobDataCardtoLocalDb(
        items: List<JobCardData>,
        forceSync: Boolean, isSync: Boolean
    ) {
        val entityItems = items.map { it.toEntity(isSync) }

        db.userDao().insertAllIgnore(entityItems.filter { it.userJobCardEntity != null }
            .map { it.userJobCardEntity!! })
        db.accountDao().insertAllIgnore(entityItems.filter { it.accountEntity != null }
            .map { it.accountEntity!! })

        if (forceSync) {
            db.jobCardDao().insertAll(entityItems.map { it.jobCardEntity })
            db.sectionDataJobCardDao()
                .insertAll(entityItems.flatMap { it.sectionDataJobCardListWithAllAttribute }
                    .map { it.sectionDataJobCardEntity })
            db.lineItemJobCardDao()
                .insertAll(entityItems.flatMap { it.sectionDataJobCardListWithAllAttribute }
                    .flatMap { it.lineItemJobCardEntity })
            db.taskDataJobCardDao().insertAll(entityItems.filter { it.taskJobCardEntity != null }
                .map { it.taskJobCardEntity!! })
            db.coreMapsJobCardDao()
                .insertAll(entityItems.filter { it.coreMapsJobCardDataWithAllAttribute != null }
                    .map { it.coreMapsJobCardDataWithAllAttribute!!.coreMapsJobCardEntity })
            db.notesDataJobCardDao()
                .insertAll(entityItems.filter { it.coreMapsJobCardDataWithAllAttribute != null }
                    .map { it.coreMapsJobCardDataWithAllAttribute!!.notesDataJobCardEntity })
        } else {
            db.jobCardDao().insertAllIgnore(entityItems.map { it.jobCardEntity })
            db.sectionDataJobCardDao()
                .insertAllIgnore(entityItems.flatMap { it.sectionDataJobCardListWithAllAttribute }
                    .map { it.sectionDataJobCardEntity })
            db.lineItemJobCardDao()
                .insertAllIgnore(entityItems.flatMap { it.sectionDataJobCardListWithAllAttribute }
                    .flatMap { it.lineItemJobCardEntity })
            db.taskDataJobCardDao()
                .insertAllIgnore(entityItems.filter { it.taskJobCardEntity != null }
                    .map { it.taskJobCardEntity!! })
            db.coreMapsJobCardDao()
                .insertAllIgnore(entityItems.filter { it.coreMapsJobCardDataWithAllAttribute != null }
                    .map { it.coreMapsJobCardDataWithAllAttribute!!.coreMapsJobCardEntity })
            db.notesDataJobCardDao()
                .insertAllIgnore(entityItems.filter { it.coreMapsJobCardDataWithAllAttribute != null }
                    .map { it.coreMapsJobCardDataWithAllAttribute!!.notesDataJobCardEntity })
        }
    }

    fun saveCreateJobCardTodb(
        jobCardEntity: JobCardEntity,
        coreMapEntity: JobCardCoreMapsEntity,
        taskEntity: JobCardTaskEntity
    ) {
        db.jobCardDao().insertAll(listOf(jobCardEntity))
        db.coreMapsJobCardDao().insertAll(listOf(coreMapEntity))
        db.taskDataJobCardDao().insertAll(listOf(taskEntity))

    }

    fun saveCreateJobCardTodb(createJobCardData: CreateJobCardData) {
        val jobCardEntityWithAllAttributes =
            createJobCardData.toEntity(PegDeskApp.getLoggedInUser(baseContext)?.id)

        db.jobCardDao().insert(jobCardEntityWithAllAttributes.jobCardEntity)
        db.sectionDataJobCardDao()
            .insertAll(jobCardEntityWithAllAttributes.sectionDataJobCardListWithAllAttribute.map { it.sectionDataJobCardEntity })
        db.lineItemJobCardDao()
            .insertAll(jobCardEntityWithAllAttributes.sectionDataJobCardListWithAllAttribute.flatMap { it.lineItemJobCardEntity })
        jobCardEntityWithAllAttributes.taskJobCardEntity?.let {
            db.taskDataJobCardDao().insert(jobCardEntityWithAllAttributes.taskJobCardEntity)
        }
        jobCardEntityWithAllAttributes.coreMapsJobCardDataWithAllAttribute?.coreMapsJobCardEntity?.let {
            db.coreMapsJobCardDao()
                .insert(it)
        }

        jobCardEntityWithAllAttributes.coreMapsJobCardDataWithAllAttribute?.notesDataJobCardEntity?.let {
            db.notesDataJobCardDao()
                .insert(it)
        }


    }

    suspend fun getJobCardFromLocal(): kotlin.collections.List<JobCardData> {
        val jobCardEntity = db.jobCardDao().getAllJobCards()
        return jobCardEntity.map { it.fromEntity() }
    }

    fun getJobCardListUnsync(): List<JobCardListWithAllAttribute> {
        return db.jobCardDao().getAllUnsyncedWithAttributes()
    }


    suspend fun saveCreateBuildingProfileToLocalDB(
        item: CreateBuildingProfileData,
        userId: String
    ) {
        val entity = item.toEntity(userId)

        db.buildingProfileDao().insert(entity.buildingProfileEntity)
        entity.buildingProfileSurveyItemEntity?.let {
            db.buildingProfileSurveyItemDao().insert(it)
        }
        entity.buildingProfileAccountEntity?.let {
            db.accountDao().insertIgnore(it)
        }
        entity.user?.let {
            db.userDao().insertIgnore(it)
        }
        entity.sections.let {
            db.buildingProfileSectionDao().insertAll(it.map { it.buildingProfileSectionEntity }.distinctBy { it.area_name })
            db.buildingProfileSectionLineItemDao().insertAll(it.flatMap { it.lineItems })
        }
        entity.buildingProfileLineItemEntity?.let {
            db.buildingProfileLineItemDao().insert(it)
        }

    }

    suspend fun saveBuildingProfilelistToLocalDB(
        items: List<BuildingProfileData>,
        forceSync: Boolean,
        is_sync: Boolean
    ) {

        val allAccountItems = items.filter { it.account != null }.map { it.account!! }
        val allSectionDatas =
            items.filter { it.sections != null }.flatMap { it.sections!! }.distinctBy { it.id }
        val allLineItems =
            allSectionDatas.filter { it.lineItems != null && it.lineItems!!.size > 0 }
                .flatMap { it.lineItems!! }.distinctBy { it.id }

        val entityItems = items.map { it.toEntity(is_sync) }

        if (forceSync) {
            db.buildingProfileDao().insertAll(entityItems)
            db.accountDao().insertAllIgnore(allAccountItems.map { it.toEntity() })

            val allSectionList = arrayListOf<BuildingProfileSectionEntity>()
            items.forEach {
                allSectionList.addAll(it.sections?.map { it.toEntity() }?.distinctBy { it.area_name } ?: arrayListOf())
            }
            db.buildingProfileSectionDao().insertAll(allSectionList)

            db.buildingProfileSectionLineItemDao().insertAll(allLineItems.map { it.toEntity() })
            db.buildingProfileLineItemDao().insertAll(items.filter { it.lineItems != null }
                .map { it.lineItems!!.toEntity(false) })
            db.buildingProfileSurveyItemDao().insertAll(items.filter { it.surveyItems != null }
                .map { it.surveyItems!!.toEntity() })
        } else {
            db.buildingProfileDao().insertAllIgnore(entityItems)
            db.accountDao().insertAllIgnore(allAccountItems.map { it.toEntity() })

            val allSectionList = arrayListOf<BuildingProfileSectionEntity>()
            items.forEach {
                allSectionList.addAll(it.sections?.map { it.toEntity() }?.distinctBy { it.area_name } ?: arrayListOf())
            }
            db.buildingProfileSectionDao().insertAllIgnore(allSectionList)

            db.buildingProfileSectionLineItemDao()
                .insertAllIgnore(allLineItems.map { it.toEntity() })
            db.buildingProfileLineItemDao().insertAllIgnore(items.filter { it.lineItems != null }
                .map { it.lineItems!!.toEntity(false) })
            db.buildingProfileSurveyItemDao()
                .insertAllIgnore(items.filter { it.surveyItems != null }
                    .map { it.surveyItems!!.toEntity() })
        }
        Log.d(TAG, "Saved Building Profile to local db")
    }

    fun getLocalBuildingProfileList(): List<BuildingProfileData> {
        val checkListEntities = db.buildingProfileDao().getAllWithAttributes()
        return checkListEntities.map { it.fromEntity() }
    }

    fun getBuildingProfileListUnsync(): List<BuildingProfileWithAllAttributes> {
        return db.buildingProfileDao().getAllUnsyncedWithAttributes()
    }

    fun deleteBuildingProfile(item: BuildingProfileWithAllAttributes) {
        db.buildingProfileDao().delete(item.buildingProfileEntity)
        item.buildingProfileLineItemEntity?.let {
            db.buildingProfileLineItemDao().delete(it)
        }
        db.buildingProfileSectionDao()
            .deleteAll(item.sections.map { it.buildingProfileSectionEntity })
        db.buildingProfileSectionLineItemDao().deleteAll(item.sections.flatMap { it.lineItems })
        item.buildingProfileSurveyItemEntity?.let {
            db.buildingProfileSurveyItemDao().delete(it)
        }
    }

    fun saveCreateJobCardTodb(
        jobCardEntity: JobCardEntity,
        userEntity: UserEntity,
        coreMapEntity: JobCardCoreMapsEntity,
        taskEntity: JobCardTaskEntity
    ) {
        db.jobCardDao().insertAll(listOf(jobCardEntity))
        db.userDao().insertAll(listOf(userEntity))
        db.coreMapsJobCardDao().insertAll(listOf(coreMapEntity))
        db.taskDataJobCardDao().insertAll(listOf(taskEntity))
    }

    fun deleteBuildingSectionsWithInnerItems(buildingProfileEntity: BuildingProfileEntity) {
        val id = buildingProfileEntity.id
        val allSections = db.buildingProfileSectionDao().getAllRelatedSections(id)
        val allSectionIds = allSections.map { it.id }
        for (sectionId in allSectionIds) {
            db.buildingProfileSectionLineItemDao().deleleAsPerSectionId(sectionId)
        }
        db.buildingProfileSectionDao().deleteAsPerBuildingProfileId(id)
    }

    fun saveDailyKittytoLocalDb(
        dailyKittyItem: List<DailyKittyData>,
        forceSync: Boolean,
        isSync: Boolean
    ) {
        PegLog.d(TAG, "DailyKittyData ${dailyKittyItem.size} items")

        val entityItems = dailyKittyItem.map { it.toEntity(isSync) }

        db.userDao().insertAllIgnore(
            entityItems.filter { it.dailyKittyUserEntity != null }
                .map { it.dailyKittyUserEntity!! }
        )

        db.accountDao().insertAllIgnore(
            entityItems.filter { it.dailyKittyAccountsEntity != null }
                .map { it.dailyKittyAccountsEntity!! }
        )

        if (forceSync) {
            db.dailyKittyDao().insertAll(entityItems.map { it.dailyKittyEntity })

            db.dailyKittyLogSectionDao().insertAll(
                entityItems.filter { it.dailyKitLogSectionwithAllAttributes?.dailyKitLogSectionEntity != null }
                    .map { it.dailyKitLogSectionwithAllAttributes!!.dailyKitLogSectionEntity }
            )

            db.dailyKittyInventoryProductDao().insertAll(
                entityItems.filter { it.dailyKitLogSectionwithAllAttributes?.inventoryProductEntity != null }
                    .map { it.dailyKitLogSectionwithAllAttributes!!.inventoryProductEntity!! }
            )
        } else {
            db.dailyKittyDao().insertAllIgnore(entityItems.map { it.dailyKittyEntity })

            db.dailyKittyLogSectionDao().insertAllIgnore(
                entityItems.filter { it.dailyKitLogSectionwithAllAttributes?.dailyKitLogSectionEntity != null }
                    .map { it.dailyKitLogSectionwithAllAttributes!!.dailyKitLogSectionEntity }
            )

            db.dailyKittyInventoryProductDao().insertAllIgnore(
                entityItems.filter { it.dailyKitLogSectionwithAllAttributes?.inventoryProductEntity != null }
                    .map { it.dailyKitLogSectionwithAllAttributes!!.inventoryProductEntity!! }
            )
        }
    }

    fun getDailyKittyFromDb(): List<DailyKittyData> {
        val dailyKitEntity = db.dailyKittyDao().getAllDailyKitty()
        PegLog.d(TAG, "DailyKittyFromEntity count: ${dailyKitEntity.size}")
        return dailyKitEntity.map { it.fromEntity() }
    }

    fun saveCreateDailyKittytoDb(dailyKittyList: ArrayList<DailyKittyItem>) {
        val user = PegDeskApp.getLoggedInUser(baseContext)
        val dailyKittyEntityWithAllAttributes = dailyKittyList.map { it.toEntity(user?.id) }

        PegLog.d(TAG, "Saving ${dailyKittyList.size} daily kitty items to DB")

        db.dailyKittyDao().insertAll(
            dailyKittyEntityWithAllAttributes.map { it.dailyKittyEntity }
        )

        db.dailyKittyLogSectionDao().insertAll(
            dailyKittyEntityWithAllAttributes.filter { it.dailyKitLogSectionwithAllAttributes != null }
                .map { it.dailyKitLogSectionwithAllAttributes!!.dailyKitLogSectionEntity }
        )

        db.dailyKittyInventoryProductDao().insertAll(
            dailyKittyEntityWithAllAttributes.filter {
                it.dailyKitLogSectionwithAllAttributes?.inventoryProductEntity != null
            }.map { it.dailyKitLogSectionwithAllAttributes!!.inventoryProductEntity!! }
        )
        PegLog.d(TAG, "Successfully saved daily kitty items to DB")
    }

    fun saveItemstoDb(product: Array<Product>) {
        val productEntity = product.map { it.toEntity() }
        db.productDao().insertAll(productEntity)

    }

    suspend fun saveSelfAuditListToLocalDB(
        items: List<SelfAuditData>,
        forceSync: Boolean,
        is_sync: Boolean
    ) {

        val allSubmittedby = items.filter { it.submitted_by != null }.map { it.submitted_by!! }
        val allAccountItems = items.filter { it.account != null }.map { it.account!! }
        val allCustomerItems = items.filter { it.customer != null }.map { it.customer!! }
        val allSectionDatas =
            items.filter { it.auditorSections != null }.flatMap { it.auditorSections!! }
                .distinctBy { it.id }
        val allLineItems =
            allSectionDatas.filter { it.auditorSectionsLineItems != null && it.auditorSectionsLineItems.size > 0 }
                .flatMap { it.auditorSectionsLineItems!! }.distinctBy { it.id }
        val allAuditorMainTableItems = allSectionDatas.filter { it.auditorMainTable != null }
            .map { it.auditorMainTable!! }

        val entityItems = items.map { it.toEntity(is_sync) }

        if (forceSync) {
            db.selfAuditListDao().insertAll(entityItems)
            db.selfAuditSectionDao().insertAll(allSectionDatas.map { it.toEntity() })
            db.selfAuditLineItemDao().insertAll(allLineItems.map { it.toEntity() })
            db.selfAuditAuditorMainTableDao()
                .insertAll(allAuditorMainTableItems.map { it.toEntity() })
        } else {
            db.selfAuditListDao().insertAllIgnore(entityItems)
            db.selfAuditSectionDao().insertAllIgnore(allSectionDatas.map { it.toEntity() })
            db.selfAuditLineItemDao().insertAllIgnore(allLineItems.map { it.toEntity() })
            db.selfAuditAuditorMainTableDao()
                .insertAll(allAuditorMainTableItems.map { it.toEntity() })
        }
        val jobsData = allAccountItems// Your list of CompanyData from the response
        allAccountItems.forEach { companyData ->
            companyData.flag = "fromSelfAudit" // Set the source identifier
        }
        db.accountDao().insertAllIgnore(jobsData.map { it.toEntity() })
        db.companyDao().insertAll(allCustomerItems.map { it.toEntity() })
        db.userDao().insertAllIgnore(allSubmittedby.map { it.toEntity() })
        //  db.accountDao().insertAllIgnore(allAccountItems.map { it.toEntity() })
        //   db.userDao().insertAllIgnore(allUserItems.map { it.toEntity() })

        Log.d(TAG, "Saved Team Checklist to local db")
    }

    fun saveSelfAuditCollectionsDataToDb(
        completeList: ArrayList<CollectionSpecialistData>,
        forceSync: Boolean
    ) {
        val entities = completeList.map { it.toEntity() }
        val allQuestionItems = completeList.filter { it.questions != null && it.questions.size > 0 }
            .flatMap { it.questions!! }.distinctBy { it.id }

        if (forceSync) {
            db.selfAuditSpecialistDataDao().insertAll(entities)
            db.SslfAuditAllQuestionsDao().insertAll(allQuestionItems.map { it.toEntity() })
        } else {
            db.selfAuditSpecialistDataDao().insertAll(entities)
            db.SslfAuditAllQuestionsDao().insertAll(allQuestionItems.map { it.toEntity() })
        }
    }

    fun getLocalSelfAuditList(): List<SelfAuditData> {
        val selfAuditData = db.selfAuditListDao().getAllWithAttributes()
        return selfAuditData.map { it.fromEntity() }
    }

    fun getSelfAuditQuestionDataFromLocal(): List<SelfAuditCollectionDataWithQuestions> {
        return db.selfAuditSpecialistDataDao().getAll()
    }

    /*
        fun saveSelfAuditCreateRequests(restroomDataList: CreateSelfAuditData): List<SelfAuditData> {

            val restroomEntity =
                restroomDataList.toEntity(PegDeskApp.getLoggedInUser(applicationContext)?.id ?: "");
            db.requestFormDao().insert(restroomEntity)

            val sectionData = restroomDataList.sections.toEntity(restroomEntity.id)
            db.requestFormSectionDao().insert(sectionData)
            val lineItemEntities =
                restroomDataList.sections.lineItems.map { it.toEntity(sectionData.id) }
            db.requestFormLineItemDao().insertAll(lineItemEntities)
            val savedEntities = db.requestFormDao().getAll()
            return savedEntities.map { it.fromEntity() }
        }
    */


    fun getItems(): List<Product> {
        val product = db.productDao().getAll()
        return product.map { it.fromEntity() }

    }

    fun deleteDailyKitting(dailyKittyList: ArrayList<DailyKittyItem>) {
        val entities = dailyKittyList.map { it.toEntity(null) }
        db.dailyKittyDao().deleteAll(entities.map { it.dailyKittyEntity })
        db.dailyKittyLogSectionDao()
            .deleteAll(entities.filter { it.dailyKitLogSectionwithAllAttributes != null }
                .map { it.dailyKitLogSectionwithAllAttributes }
                .map { it!!.dailyKitLogSectionEntity })
        db.dailyKittyInventoryProductDao()
            .deleteAll(entities.filter { it.dailyKitLogSectionwithAllAttributes != null }
                .map { it.dailyKitLogSectionwithAllAttributes }
                .filter { it!!.inventoryProductEntity != null }
                .map { it!!.inventoryProductEntity!! })
    }


    fun deleteJobCard(item: JobCardListWithAllAttribute) {
        db.jobCardDao().delete(item.jobCardEntity)
        db.sectionDataJobCardDao()
            .deleteAll(item.sectionDataJobCardListWithAllAttribute.map { it.sectionDataJobCardEntity })
        db.lineItemJobCardDao()
            .deleteAll(item.sectionDataJobCardListWithAllAttribute.flatMap { it.lineItemJobCardEntity })
        item.taskJobCardEntity?.let {
            db.taskDataJobCardDao().delete(it)
        }
        item.coreMapsJobCardDataWithAllAttribute?.coreMapsJobCardEntity?.let {
            db.coreMapsJobCardDao()
                .delete(it)
        }

        item.coreMapsJobCardDataWithAllAttribute?.notesDataJobCardEntity?.let {
            db.notesDataJobCardDao()
                .delete(it)
        }


    }

    fun savePerformanceAuditorToDb(
        completeList: ArrayList<PerformanceAuditorData>,
        isForce: Boolean,
        isSync: Boolean
    ) {
        val entity = completeList.map { it.toEntity(isSync) }
        val sectionWithDetailsEntity =
            entity.filter { it.sections != null }.flatMap { it.sections!! }

        db.userDao()
            .insertAllIgnore(entity.filter { it.submittedBy != null }.map { it.submittedBy!! })

        if (isForce) {
            db.performanceAuditorDao().insertAll(entity.map { it.performanceAuditorEntity })
            db.performanceAuditorSectionDao()
                .insertAll(sectionWithDetailsEntity.map { it.performanceAuditorSectionEntity })
            db.performanceAuditorMainTableDao()
                .insertAll(sectionWithDetailsEntity.filter { it.performanceAuditorMainTableEntity != null }
                    .map { it.performanceAuditorMainTableEntity!! })
            db.performanceAuditorSectionLineItemDao()
                .insertAll(sectionWithDetailsEntity.flatMap { it.lineItems })
        } else {
            db.performanceAuditorDao().insertAllIgnore(entity.map { it.performanceAuditorEntity })
            db.performanceAuditorSectionDao()
                .insertAllIgnore(sectionWithDetailsEntity.map { it.performanceAuditorSectionEntity })
            db.performanceAuditorMainTableDao()
                .insertAllIgnore(sectionWithDetailsEntity.filter { it.performanceAuditorMainTableEntity != null }
                    .map { it.performanceAuditorMainTableEntity!! })
            db.performanceAuditorSectionLineItemDao()
                .insertAllIgnore(sectionWithDetailsEntity.flatMap { it.lineItems })
        }
    }

    fun getPerformanceAuditorData(
        fromDate: String,
        toDate: String
    ): List<PerformanceAuditorWithAllAttributes> {
        return db.performanceAuditorDao().getAll(fromDate, toDate)
    }

    fun getPerformanceAuditorData(): List<PerformanceAuditorWithAllAttributes> {
        return db.performanceAuditorDao().getAll()
    }

    fun savePerformanceAuditDataToDb(
        completeList: ArrayList<PerformanceAuditData>,
        forceSync: Boolean
    ) {
        val entities = completeList.map { it.toEntity() }

        if (forceSync) {
            db.performanceAuditDataDao().insertAll(entities.map { it.entity })
            db.performanceAuditQuestionDao()
                .insertAll(entities.filter { it.questions != null }.flatMap { it.questions!! })
        } else {
            db.performanceAuditDataDao().insertAllIgnore(entities.map { it.entity })
            db.performanceAuditQuestionDao()
                .insertAllIgnore(entities.filter { it.questions != null }
                    .flatMap { it.questions!! })
        }
    }

    fun getAuditDataFromLocal(): List<PerformanceAuditDataWithQuestions> {
        return db.performanceAuditDataDao().getAll()
    }

    fun getPerformanceAuditorUnsynced(): List<PerformanceAuditorWithAllAttributes> {
        return db.performanceAuditorDao().getUnSynced()
    }

    fun deletePerformanceData(it: PerformanceAuditorWithAllAttributes) {
        db.performanceAuditorDao().delete(it.performanceAuditorEntity)
        it.sections?.let {
            db.performanceAuditorSectionDao()
                .deleteAll(it.map { it.performanceAuditorSectionEntity })
            db.performanceAuditorMainTableDao()
                .deleteAll(it.filter { it.performanceAuditorMainTableEntity != null }
                    .map { it.performanceAuditorMainTableEntity!! })
            db.performanceAuditorSectionLineItemDao().deleteAll(it.flatMap { it.lineItems })
        }
    }

    fun getSelfAuditorUnsynced(): List<SelfAuditListWithAllAttributes> {
        return db.selfAuditListDao().getUnSynced()
    }

    fun deleteAuditData(it: SelfAuditListWithAllAttributes) {
        db.selfAuditListDao().delete(it.selfAuditListEntity)
        db.selfAuditSectionDao().deleteAll(it.sections.map { it.section })
        db.selfAuditLineItemDao().deleteAll(it.sections.flatMap { it.lineItems })
        db.selfAuditAuditorMainTableDao().deleteAll(it.sections.map { it.selftAuditMainTable })
    }

    fun deleteDailyKitting(dailyKittyList: DailyKittyListwithAllAttribute) {
        db.dailyKittyDao().delete(dailyKittyList.dailyKittyEntity)
        db.dailyKittyLogSectionDao().delete(dailyKittyList.dailyKitLogSectionwithAllAttributes?.dailyKitLogSectionEntity!!)
        db.dailyKittyInventoryProductDao().delete(dailyKittyList.dailyKitLogSectionwithAllAttributes?.inventoryProductEntity!!)
    }

    fun getDailyKitttingUnsync():kotlin.collections.List<DailyKittyListwithAllAttribute>{
        return db.dailyKittyDao().getAllUnsyncedDailyKittingAttributes()
    }


}

