package com.pegdesk.android.views.inventoryflow

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.*
import com.pegdesk.android.adapters.simple.JobsAdapter
import com.pegdesk.android.adapters.simple.UserItemAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.model.response.Product
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.model.retrofit.inner.UserItem
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.ItemsAdapter
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.viewmodels.TicketsViewModel
import kotlin.collections.ArrayList

class InventoryPullRequestFormActivity : AppCompatActivity() {
    var qtyCount = 0
    var addmoreItemCount = 0
    var productsList = arrayListOf<Product>()
    var itemAddedorNot: Boolean = true
    var error: String? = null
    var managerUserItemList: ArrayList<UserItem> = ArrayList<UserItem>()
    var approverUserItemList: ArrayList<UserItem> = ArrayList<UserItem>()
    var supervisorList: ArrayList<UserItem> = ArrayList<UserItem>()
    var selectedItemId: Int? = null


    protected val viewModel: TicketsViewModel by lazy {
        ViewModelProvider(this).get(TicketsViewModel::class.java)
    }


    private val approverListAdapter by lazy {
        UserItemAdapter(this, ArrayList())
    }
    private val supervisorListAdapter by lazy {
        UserItemAdapter(this, ArrayList())
    }


    private val managerUserListAdapter by lazy {
        UserItemAdapter(this, ArrayList())
    }

    private val itemsAdapter by lazy {
        ItemsAdapter(this, ArrayList())
    }

    protected val ticket: TicketItem by lazy {
        val string = intent.getStringExtra(PegDeskExtraIntent.TICKET_DATA)
        return@lazy if (string != null) JsonUtils.parseJson(string) else TicketItem()
    }

   /* private val moreItemsAdapter by lazy {
        val moreItemAdapter = MoreItemsAdapter(this.applicationContext)

        moreItemAdapter.qtyItems = {
            checkQtyItems(it)
        }
        moreItemAdapter.itemsAddedorNot = { itemsAddedorNot, error ->
            if (itemsAddedorNot) {
                showItemsNotAddedError(error)
            }
            this.itemAddedorNot = itemAddedorNot
            this.error = error
        }
        return@lazy moreItemAdapter
    }
*/

    private val jobsAdapter by lazy {
        JobsAdapter(this.applicationContext, ArrayList())
    }
    protected val configViewModel: ConfigViewModel by lazy {
        ViewModelProvider(this).get(ConfigViewModel::class.java)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inventory_pull_request_form)
      /*  setUpLoader(configViewModel)
        setUpLoader(viewModel)*/
       // initViews()
    }

    /*private fun initViews() {

        moreItemRV.adapter = moreItemsAdapter

        addmoreItemTxt.setOnClickListener {
            moreItemRV.visibility = View.VISIBLE
            moreItemsAdapter.updateItem(++addmoreItemCount, productsList)
        }
        removeItemTxt.setOnClickListener {
            moreItemRV.visibility = View.VISIBLE
            moreItemsAdapter.updateItem(--addmoreItemCount, productsList)
        }

        inventory_form_toolbar.toolbarTitle.text = getString(R.string.inventory_form)
        jobAutoTV.setAdapter(jobsAdapter)
        jobAutoTV.setOnClickListener {
            jobAutoTV.showDropDown()
        }
        jobAutoTV.onTextChanged {
            jobsAdapter.filter.filter(it)
        }

        jobAutoTV.setOnItemClickListener { parent, view, position, id ->
            showProgress()
            val selectedAccountInfo = jobsAdapter.getItemAt(position)
            ticket.accountId = selectedAccountInfo.id
            ticket.userId = null
            showProgress()
            configViewModel.getUsersItems(selectedAccountInfo.id!!)
        }

        dateDeliveryTV.setOnClickListener {
            val date = dateDeliveryTV.text.toString().getDateFromMonthFirst()
            showDueDatePicker(date)
        }

        addImg.setOnClickListener {
            qtyV.setText((++qtyCount).toString())
        }

        subImg.setOnClickListener {
            if (qtyCount != 0 && qtyCount != null) qtyV.setText((--qtyCount).toString())
            else if (qtyCount.toString().contains("-")) qtyV.setText("0")
            else qtyV.setText("0")

        }
        submitButton.setOnClickListener {
            ticket.isEmergency = yesButton.isSelected
            moreItemsAdapter.submitClicked(true)
            validateForm()
            moreItemsAdapter.notifyDataSetChanged()
            *//* val intent =Intent(this,PickingTicketsActivity::class.java)
             startActivity(intent)*//*
        }


        fullFillmentTV.setAdapter(managerUserListAdapter)
        fullFillmentTV.onTextChanged {
            managerUserListAdapter.filter.filter(it)
        }
        fullFillmentTV.setOnClickListener {
            fullFillmentTV.showDropDown()
        }

        fullFillmentTV.setOnItemClickListener { parent, view, position, id ->
            val selectedAccount = managerUserListAdapter.getItemAt(position)
            ticket.managerId = selectedAccount.id
        }

        selectApproveTV.setAdapter(approverListAdapter)
        selectApproveTV.onTextChanged {
            approverListAdapter.filter.filter(it)
        }
        selectApproveTV.setOnClickListener {
            selectApproveTV.showDropDown()
        }

        selectApproveTV.setOnItemClickListener { parent, view, position, id ->
            val selectedAccount = approverListAdapter.getItemAt(position)
            ticket.approverId = selectedAccount.id

        }

        selectSupervisorTV.setAdapter(supervisorListAdapter)
        selectSupervisorTV.onTextChanged {
            supervisorListAdapter.filter.filter(it)
        }
        selectSupervisorTV.setOnClickListener {
            selectSupervisorTV.showDropDown()
            hideKeyboard()
        }

        selectSupervisorTV.setOnItemClickListener { parent, view, position, id ->
            val selectedAccount = supervisorListAdapter.getItemAt(position)
            ticket.supervisorId = selectedAccount.id
        }

        noButton.setOnClickListener {
            selectApproveLabel.visibility = View.GONE
            selectApproveTV.visibility = View.GONE
        }

        yesButton.setOnClickListener {
            selectApproveLabel.visibility = View.VISIBLE
            selectApproveTV.visibility = View.VISIBLE
        }

        configViewModel.getItems()
        showProgress()
        itemAutoCompleteTv.setAdapter(itemsAdapter)
        itemAutoCompleteTv.setOnClickListener {
            itemAutoCompleteTv.showDropDown()
        }
        itemAutoCompleteTv.onTextChanged {
            itemsAdapter.filter.filter(it)
        }
        itemAutoCompleteTv.setOnItemClickListener { parent, view, position, id ->
            val selectedItem = itemsAdapter.getItemAt(position)
            selectedItemId = selectedItem.id
            PegLog.d(TAG, "Selected Items " + selectedItem.id)


        }
    }


    private fun validateForm() {
        if (jobAutoTV.text.toString().isNullOrEmpty()) {
            showError("Please select job".toSnackbarError())
            return
        }
        if (dateDeliveryTV.text.toString().isNullOrEmpty()) {
            showError("Please select Date of Delivery".toSnackbarError())
            return
        }
        if (itemAutoCompleteTv.text.toString().isNullOrEmpty()) {
            showError("Please select Item".toSnackbarError())
            return
        }
        if (qtyV.text.toString().isNullOrEmpty()) {
            showError("Please select Quantity".toSnackbarError())
            return

        }
        if (fullFillmentTV.text.toString().isNullOrEmpty()) {
            showError("Please Select FullFilment Manager".toSnackbarError())
            return
        }
        if (radioGroup.checkedRadioButtonId == -1) {
            showError("Please Select Emergency Request".toSnackbarError())
            return
        }
        if (selectApproveTV.text.toString().isNullOrEmpty() && !noButton.isChecked) {
            showError("Please Select Approver".toSnackbarError())
            return

        }
        if (selectSupervisorTV.text.toString().isNullOrEmpty()) {
            showError("Please Select Supervisor".toSnackbarError())
            return

        }
        if (!itemAddedorNot) {
            error?.toSnackbarError()?.let { showError(it) }
            return
        } else {

            var item = Item(
                selectedItemId, qtyV.text.toString()
            )
            var itemArrayList = ArrayList<Item>()
            itemArrayList.add(item)
            ticket.items = itemArrayList
            showProgress()
            viewModel.createInventoryRequest(ticket)

        }


    }

    override fun initObservers() {
        configViewModel.jobsLiveData.observe(this) {
            jobsAdapter.updateList(it)
        }

        configViewModel.userItemsLiveData.observe(this) {
            managerUserItemList.clear()
            approverUserItemList.clear()
            supervisorList.clear()
            it.forEach { userItem ->
                if (!userItem.inventoryAccess.isNullOrEmpty()) {
                    userItem.inventoryAccess.forEach {
                        if (it.equals("manager")) {
                            managerUserItemList.addAll(listOf(userItem))
                            managerUserListAdapter.updateList(managerUserItemList)
                        } else if (it.equals("approver")) {
                            approverUserItemList.addAll(listOf(userItem))
                            approverListAdapter.updateList(approverUserItemList)

                        } else if (it.equals("supervisor")) {
                            supervisorList.addAll(listOf(userItem))
                            supervisorListAdapter.updateList(supervisorList)

                        }
                    }
                }
            }

            hideProgress()

        }

        viewModel.inventoryLiveData.observe(this) {
            if (it?.success == true) {
                hideProgress()
                PegLog.d(TAG, "Inventory is Success")
            }
        }

        configViewModel.itemsandQuantityLiveData.observe(this) {
            if (it.success) {
                hideProgress()
                itemsAdapter.updateList(it.products)
                productsList.clear()
                productsList.addAll(it.products)

            }
        }

    }

    override fun onErrorCalled(it: ErrorModel?) {
        showSnackbar(it?.message)
    }

    private fun showDueDatePicker(currentSelection: Date?) {
        val c = Calendar.getInstance()
        *//* currentSelection?.let {
             c.time = it
         }*//*
        val yr = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)


        val dpd = DatePickerDialog(this, { view, year, monthOfYear, dayOfMonth ->

            val selectedCal = Calendar.getInstance()
            selectedCal.set(Calendar.YEAR, year)
            selectedCal.set(Calendar.MONTH, monthOfYear)
            selectedCal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            dateDeliveryTV.text = selectedCal.time.convertDateToReadableFormat()

        }, yr, month, day)
        dpd.datePicker.minDate = c.timeInMillis
        dpd.show()
    }

    private fun checkQtyItems(it: HashMap<Int, Any>) {

        val items = kotlin.collections.ArrayList(it.keys)
        val qty = kotlin.collections.ArrayList(it.values)
        var item = Item(
            it.keys.toString().replace("[", "")
                .replace("]", "").replace("\"", "").toInt(), it.values.toString().replace("[", "")
                .replace("]", "").replace("\"", "")
        )
        var itemArrayList = kotlin.collections.ArrayList<Item>()
        itemArrayList.add(item)
        ticket.items = itemArrayList
        if (!itemAutoCompleteTv.text.toString().isNullOrEmpty() && !qtyV.text.toString()
                .isNullOrEmpty()
        ) {
            it.put(selectedItemId ?: 0, qtyV.text.toString())
            item = Item(
                it.keys.toString().replace("[", "")
                    .replace("]", "").replace("\"", "").toInt(),
                it.values.toString().replace("[", "")
                    .replace("]", "").replace("\"", "")
            )
            var itemArrayList = kotlin.collections.ArrayList<Item>()
            itemArrayList.add(item)
        }
        val jsonObject = JSONObject()
        val jsonArray = JSONArray()
        val gson = Gson()
        PegLog.d("TAG", gson.toJson(it).toString())


        jsonObject.put(
            "id", gson.toJson(it.keys).replace("[", "")
                .replace("]", "").replace("\"", "")
        )
        jsonObject.put(
            "quantity", gson.toJson(it.values).replace("[", "")
                .replace("]", "").replace("\"", "")
        )
        PegLog.d(TAG, "JsonObject-->${jsonObject}")
        jsonArray.put(jsonObject)
        val totalItemsJsonObject = JSONObject()
        totalItemsJsonObject.put("items", jsonArray)
        PegLog.d(TAG, "TotalItems $totalItemsJsonObject")

    }
*/

}