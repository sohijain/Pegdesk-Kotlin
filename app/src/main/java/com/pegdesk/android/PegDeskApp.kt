

package com.pegdesk.android

import android.app.Application
import android.content.Context
import com.pegdesk.android.constants.PegDeskConstants
import com.pegdesk.android.constants.PegDeskEnv
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.enums.InventoryRole
import com.pegdesk.android.enums.SessionType
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.managers.SharedPrefManager
import com.pegdesk.android.model.retrofit.inner.InspectionItem
import com.pegdesk.android.model.retrofit.inner.UserItem
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.livedata.NetworkLiveData
import io.branch.referral.Branch


class PegDeskApp : Application() {


    companion object {
        var DEBUG = true
        var wasOffline = false

        private var refreshToken: String? = null
        private var userLoggedIn: Boolean = false
        private var user: UserItem? = null
        private var crownStatus: Boolean = false
        private var inspectionItem: InspectionItem? = null
        var locId: Long = 1
            private set(value) {
                field = value
            }
        //var needsSync = AtomicBoolean(false)

        var selectedSessionType: SessionType = SessionType.External


        fun getInventoryRole(context: Context): InventoryRole {

            val currentRole = SharedPrefManager.getInstance(context)
                .getPreference(PegDeskConstants.CURRENT_INVENTORY_ROLE)

            return InventoryRole.from(currentRole) ?: InventoryRole.manager

        }


        fun setInventoryRole(context: Context, role: InventoryRole) {

            SharedPrefManager.getInstance(context)
                .setPreference(PegDeskConstants.CURRENT_INVENTORY_ROLE, role.rawValue)
        }


        fun isUserLogin(context: Context): Boolean {
            userLoggedIn = SharedPrefManager.getInstance(context)
                .getBooleanPreference(PegDeskConstants.IS_USER_LOGIN)

            return userLoggedIn
        }
        fun isUserJobOwner(context: Context): Boolean {
            userLoggedIn = SharedPrefManager.getInstance(context)
                .getBooleanPreference(PegDeskConstants.IS_USER_OWNER)

            return userLoggedIn
        }

        fun getRefreshToken(context: Context): String? {
            if (refreshToken == null) {
                refreshToken = SharedPrefManager.getInstance(context)
                    .getPreferenceDefNull(PegDeskConstants.REFRESH_TOKEN)
            }
            return refreshToken
        }

        fun getLoggedInUser(context: Context): UserItem? {
            if (user == null) {
                val userString = SharedPrefManager.getInstance(context).getPreference(
                    PegDeskConstants.LOGGEDIN_USER_DATA
                )

                userString?.let {
                    user = JsonUtils.parseJson<UserItem>(it)
                }
            }

            return user

        }

        fun getCrownStatus(context: Context): Boolean {
            crownStatus = SharedPrefManager.getInstance(context)
                .getBooleanPreference(PegDeskConstants.IS_ACCOUNT_HAS_CROWN)
            return crownStatus
        }

        fun getUserSessionMode(context: Context): SessionType {
            val user = getLoggedInUser(context)
            if (user != null) {
                if (user.mode == null) {
                    return SessionType.External
                } else
                    return SessionType.from(user.mode)
            }
            return SessionType.None
        }


        fun clearAllData() {
            refreshToken = null
            userLoggedIn = false
            user = null
        }

        fun setScrippsInspectionFormData(context: Context, inspectionItem: InspectionItem) {
            inspectionItem == null
            SharedPrefManager.getInstance(context)
                .setPreference(
                    PegDeskExtraIntent.INSPECTIONS_DATA,
                    JsonUtils.toJson(inspectionItem)
                )

        }

        fun getScrippsInspectionFormData(context: Context): InspectionItem {

            inspectionItem =
                JsonUtils.parseJson(
                    SharedPrefManager.getInstance(context)
                        .getPreferenceDefNull(PegDeskExtraIntent.INSPECTIONS_DATA)!!
                )


            return inspectionItem!!
        }

        fun removePreferenceScrippsInspectionForm(context: Context) {
            SharedPrefManager.getInstance(context)
                .removePreference(PegDeskExtraIntent.INSPECTIONS_DATA)
        }

        fun removePreferenceLineItemAttr(context: Context) {
            SharedPrefManager.getInstance(context)
                .removePreference(PegDeskExtraIntent.LINE_ATTRIBUTES_DATA)


        }


        fun getRole(context: Context): UserRole {
            return UserRole.from(getLoggedInUser(context)?.role)
        }

        fun getLocalID(): String {
            locId = locId + 1
            return "loc_${locId}"
        }


    }


    override fun onCreate() {
        super.onCreate()
        registerActivityLifecycleCallbacks(PegAppLifeCycleTracker())
        NetworkLiveData.init(this)
        Branch.enableLogging();
        Branch.getAutoInstance(this);
//        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
//        registerActivityLifecycleCallbacks(PegLifeCycleOwner())
        DEBUG = PegDeskEnv.PROD_MODE != getString(R.string.environment)
        locId = SharedPrefManager.getInstance(this).getLongPreference(PegDeskConstants.LOCAL_ID, 1)
        PegLog.d("LocId is", locId.toString())
    }


}