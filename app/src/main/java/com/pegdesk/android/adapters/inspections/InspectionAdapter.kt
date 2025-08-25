
package com.pegdesk.android.adapters.inspections

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.View.GONE
import android.view.View.VISIBLE
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.diffutils.InspectionsDiffCallback
import com.pegdesk.android.databinding.ItemInspectionBinding
import com.pegdesk.android.enums.FilterType
import com.pegdesk.android.enums.SessionType
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.helpers.FormValidator
import com.pegdesk.android.model.pojo.EditButtonValidator
import com.pegdesk.android.model.pojo.InspectionFilter
import com.pegdesk.android.model.retrofit.inner.InspectionItem
import com.pegdesk.android.toTimeText

class InspectionAdapter(
    val loggedInUserRole: String,
    val list: ArrayList<InspectionItem> = ArrayList()
) : RecyclerView.Adapter<InspectionAdapter.InspectionViewHolder>() {

    var deleteItem: ((InspectionItem) -> Unit)? = null
    var viewItem: ((InspectionItem) -> Unit)? = null
    var editItem: ((InspectionItem) -> Unit)? = null
    var getInspectionFilter: (() -> InspectionFilter)? = null

    private var cardBgColor: Int? = null

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): InspectionAdapter.InspectionViewHolder {
        cardBgColor = ContextCompat.getColor(parent.context, R.color.card_background_color)
        return InspectionViewHolder(
            ItemInspectionBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }


    override fun onBindViewHolder(holder: InspectionAdapter.InspectionViewHolder, position: Int) {
        val item = list.get(position)
        item?.let { holder.bindInspection(it, position) }

    }

    override fun getItemCount(): Int {
        return list.size
    }

    fun setData(newList: List<InspectionItem>) {
        val diffCallback = InspectionsDiffCallback(list, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        list.clear()
        list.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }


    inner class InspectionViewHolder(private val binding: ItemInspectionBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {

            if (PegDeskApp.getLoggedInUser(itemView.context)?.role.equals(UserRole.superAdmin.rawValue)) {
                binding.deleteButton.visibility = VISIBLE
            } else {
                binding.deleteButton.visibility = GONE
            }

            binding.viewButtonCustomer.setOnClickListener {
                viewItem?.invoke(list[bindingAdapterPosition])
            }

            binding.deleteButton.setOnClickListener {
                deleteItem?.invoke(list[bindingAdapterPosition])
            }

            binding.editButton.setOnClickListener {
                editItem?.invoke(list[bindingAdapterPosition])
            }
        }

        fun bindInspection(item: InspectionItem, position: Int) = with(binding) {
            val timeZone =PegDeskApp.getLoggedInUser(idvalueTxt.context)

            idvalueTxt.text = if (item.id.contains("loc_")) "" else item.id


            txtDate.text = item.parseReadableEndTime(false).uppercase()


            jobValueTxt.text = item.accountInfo?.accountName ?:item.accountInfo?.name
            formValueTxt.text = item.inspectionForm?.name ?: " N/A "
            if (item.id.contains("loc_"))
                scoreValueTxt.text = item.score?.toString() ?: " 0 "
            else {
                if (item.isRatingTypeOther())
                    scoreValueTxt.text = item.score?.toString() ?: " N/A "
                else
                    scoreValueTxt.text = item.score?.toString() ?: " 0 "
            }


            val inspector =
                "${item.inspectedBy?.firstName ?: ""} ${item.inspectedBy?.lastName ?: ""}"
            txtInspectorValue.text = inspector
            txtRegionValue.text = item.accountInfo?.branch ?: "N/A"
            txtStatusValue.text = FormValidator.capitalizeFirstLetter(item.activeStatus?:"")
            txtQQVValue.text = if (item.feedbackStatus ?: false) "Yes" else "No"
            val timeInterval = DateHelper.getTimeInterval(item.endTime, item.startTime)
            if (item.activeStatus.equals("completed")) txtMins.visibility = VISIBLE else txtMins.visibility = GONE
            txtMins.text = timeInterval.toTimeText()


            //Filter related view changes
            val filter = getInspectionFilter?.invoke()

            filter?.let {
                if (it.filterType == FilterType.drafts) viewButtonCustomer.visibility =
                    GONE else VISIBLE

                if (it.sessionType == SessionType.Internal) {
                    txtQQV.visibility = GONE
                    txtQQVValue.visibility = GONE
                } else {
                    txtQQV.visibility = VISIBLE
                    txtQQVValue.visibility = VISIBLE
                }
            }





            if (item.isPrivate ?: false) {
                //TODO
                /*lockImageHeight.constant = enable ? 25 : 0
                lockImage.isHidden = !enable*/

                imgLock.visibility = VISIBLE
            }

            if (!item.checkItsDraftInsection) {
                binding.inspectionCardView.setCardBackgroundColor(Color.WHITE)
            } else {
                binding.inspectionCardView.setCardBackgroundColor(cardBgColor ?: Color.YELLOW)
            }

            if (PegDeskApp.getLoggedInUser(itemView.context)?.role.equals(UserRole.superAdmin.rawValue)) {
                binding.deleteButton.visibility = VISIBLE
            } else {
                binding.deleteButton.visibility = GONE
            }

            val editButtonVisibility =
                EditButtonValidator(UserRole.from(loggedInUserRole), item)

            if (editButtonVisibility.shouldShowEditButtonOnInspectionScreen()) {
                binding.editButton.visibility = VISIBLE
            } else {
                binding.editButton.visibility = GONE
            }
            /* if (PegDeskApp.getRole(itemView.context) == (UserRole.client)) {

             } else {

             }

             if (!item.isDraftInspection || item.activeStatus.equals(FilterType.completed.key))
                 binding.editButton.visibility = View.GONE*/
        }


    }


}