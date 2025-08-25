package com.pegdesk.android.views.inventoryflow

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.pegdesk.android.*
import com.pegdesk.android.adapters.simple.JobsAdapter
import com.pegdesk.android.adapters.simple.UserItemAdapter
import com.pegdesk.android.databinding.FragmentInventoryPullRequestBinding
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.enums.MainFragmentType
import com.pegdesk.android.model.response.Item
import com.pegdesk.android.model.response.Product
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.model.retrofit.inner.UserItem
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.LocationItemsAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.MoreItemsAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.SimpleItemsAdapter
import com.pegdesk.android.repository.com.pegdesk.android.views.inventoryflow.PickingTicketsFragment
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.viewmodels.TicketsViewModel
import com.pegdesk.android.views.base.BaseFragment
import com.pegdesk.android.views.main.MainActivity
import kotlinx.coroutines.launch
import okio.IOException
import java.text.SimpleDateFormat
import java.util.*

class InventoryPullRequestFragment : BaseFragment() {
    var qtyCount = 0
    var addmoreItemCount = 0
    var initialQty = 0
    var productsList = arrayListOf<Product>()
    var productList = arrayListOf<Product>()

    var itemAddedorNot: Boolean = true
    var error: String? = null
    var managerUserItemList: ArrayList<UserItem> = ArrayList<UserItem>()
    var approverUserItemList: ArrayList<UserItem> = ArrayList<UserItem>()
    var supervisorList: ArrayList<UserItem> = ArrayList<UserItem>()
    var selectedItemId: Int? = null
    var positions: String? = null
    var itemsPosition:Int?=null
    var itemArrayList = kotlin.collections.ArrayList<Item>()


    protected val viewModel: TicketsViewModel by lazy {
        ViewModelProvider(this).get(TicketsViewModel::class.java)
    }


    private val approverListAdapter by lazy {
        UserItemAdapter(requireActivity(), ArrayList())
    }
    private val supervisorListAdapter by lazy {
        UserItemAdapter(requireActivity(), ArrayList())
    }
    private val locationAdapter by lazy {
        LocationItemsAdapter(requireActivity(), ArrayList())
    }


    private val managerUserListAdapter by lazy {
        UserItemAdapter(requireActivity(), ArrayList())
    }

    private val itemsAdapter by lazy {
        SimpleItemsAdapter(requireActivity(), ArrayList())
    }

    protected val ticket: TicketItem by lazy {
        return@lazy TicketItem()
    }

    private val moreItemsAdapter by lazy {
        val moreItemAdapter = MoreItemsAdapter(requireActivity(), arrayListOf())

        moreItemAdapter.qtyItems = {
            checkQtyItems(it)
        }
        moreItemAdapter.itemsAddedorNot = { itemsAddedorNot, error ->
            if (itemsAddedorNot) {
                showItemsNotAddedError(error)
            }
            this.itemAddedorNot = itemsAddedorNot
            this.error = error
        }
        moreItemAdapter.positionItems ={
            this.itemsPosition =it
        }
        return@lazy moreItemAdapter
    }


    private val jobsAdapter by lazy {
        JobsAdapter(requireActivity(), ArrayList())
    }
    protected val configViewModel: ConfigViewModel by lazy {
        ViewModelProvider(this).get(ConfigViewModel::class.java)
    }

    private var _binding: FragmentInventoryPullRequestBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        activity?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)

        // Initialize ViewBinding
        _binding = FragmentInventoryPullRequestBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
        initObservers()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }


    private fun initViews() {

        binding.moreItemRV.adapter = moreItemsAdapter

        binding.noButton.setChecked(true)
        viewModel.getInventoryLocations()
        configViewModel.getItems()
        showProgress()


        if (binding.noButton.isChecked()) {
            binding.selectApproveLabel.visibility = View.GONE
            binding.selectApproveTV.visibility = View.GONE
        }

        binding.addmoreItemTxt.setOnClickListener {
            binding.moreItemRV.visibility = View.VISIBLE
            binding.jobAutoTV.isCursorVisible = false
            binding.jobAutoTV.isFocusable = false
            binding.jobAutoTV.isFocusableInTouchMode = false
            moreItemsAdapter.updateItem(++addmoreItemCount)

        }
        binding.removeItemTxt.setOnClickListener {
            binding.jobAutoTV.isCursorVisible = false
            binding.jobAutoTV.isFocusable = false
            binding.jobAutoTV.isFocusableInTouchMode = false
            moreItemsAdapter.removeItem(--addmoreItemCount)
        }

        binding.jobAutoTV.setAdapter(jobsAdapter)
        binding.jobAutoTV.setOnClickListener {
            binding.jobAutoTV.showDropDown()
        }
        binding.jobAutoTV.onTextChanged {
            jobsAdapter.filter.filter(it)
        }

        binding.jobAutoTV.setOnItemClickListener { parent, view, position, id ->

            val selectedAccountInfo = jobsAdapter.getItemAt(position)
            ticket.accountId = selectedAccountInfo.id
            ticket.userId = null
            configViewModel.getUsersItems(selectedAccountInfo.id!!)


        }

        binding.dateDeliveryTV.setOnClickListener {

            if (binding.noButton.isChecked()) {
                val date = binding.dateDeliveryTV.text.toString().getDateFromMonthFirst()
                showDueDatePicker(date)

            } else if (binding.yesButton.isChecked()) {
                val date = binding.dateDeliveryTV.text.toString().getDateFromMonthFirst()
                showDueDatePicker1(date)
            }

        }

        binding.addImg.setOnClickListener {
            if (qtyCount < initialQty) {
                binding.qtyV.setText((++qtyCount).toString())
            } else if (binding.qtyV.text.toString() == "") {
                showError(
                    "Items not available Please select other Items",
                    ErrorMessageType.snackbar
                )
            } else if (binding.qtyV.text.toString() == "0") {
                showError(
                    "Items not available Please select other Items",
                    ErrorMessageType.snackbar
                )
            }

        }

        binding.cancelButton.setOnClickListener(View.OnClickListener {

            binding.jobAutoTV.setText("")
            binding.dateDeliveryTV.setText("")
            binding.itemAutoCompleteTv.setText("")
            binding.qtyV.setText("")
            binding.selectSupervisorTV.setText("")
            binding.selectLocationTV.setText("")
            binding.selectApproveTV.setText("")

            // onBackPressed()

            NavigateTicketList()


        })

        binding.subImg.setOnClickListener {
            if (qtyCount != 0 && qtyCount != null) binding.qtyV.setText((--qtyCount).toString())
            else if (qtyCount.toString().contains("-")) binding.qtyV.setText("0")
            else binding.qtyV.setText("0")

        }
        binding.submitButton.setOnClickListener {

            try {
                if (!validateForm()) {
                    Log.d("message", "my message")
                } else {

                    binding.submitButton.setEnabled(false)
                    if (binding.yesButton.isChecked()) {
                        ticket.isEmergency = true
                        moreItemsAdapter.submitClicked(true)

                    } else if (binding.noButton.isChecked()) {
                        ticket.isEmergency = false
                        moreItemsAdapter.submitClicked(true)
                    }
//                    val intent =Intent(requireContext(),PickingTicketsActivity::class.java)
//                    startActivity(intent)
//                lifecycleScope.launch {
//                    showProgress()
//                    delay(2000)
//                }
                }
                moreItemsAdapter.notifyDataSetChanged()
            } catch (e: IOException) {
                Log.d("message", "my message" + e.toString())
            }


            /* val intent =Intent(this,PickingTicketsActivity::class.java)
             startActivity(intent)*/
        }




        binding.fullFillmentTV.setAdapter(managerUserListAdapter)
        binding.fullFillmentTV.onTextChanged {
            managerUserListAdapter.filter.filter(it)
        }
        binding.fullFillmentTV.setOnClickListener {
            binding.fullFillmentTV.showDropDown()
        }

        binding.fullFillmentTV.setOnItemClickListener { parent, view, position, id ->
            val selectedAccount = managerUserListAdapter.getItemAt(position)
            ticket.managerId = selectedAccount.id
        }

        binding.selectApproveTV.setAdapter(approverListAdapter)
        binding.selectApproveTV.onTextChanged {
            approverListAdapter.filter.filter(it)
        }
        binding.selectApproveTV.setOnClickListener {
            binding.selectApproveTV.showDropDown()
        }

        binding.selectApproveTV.setOnItemClickListener { parent, view, position, id ->
            val selectedAccount = approverListAdapter.getItemAt(position)
            ticket.approverId = selectedAccount.id

        }

        binding.selectSupervisorTV.setAdapter(supervisorListAdapter)
        binding.selectSupervisorTV.onTextChanged {
            supervisorListAdapter.filter.filter(it)
        }
        binding.selectSupervisorTV.setOnClickListener {
            binding.selectSupervisorTV.showDropDown()
        }

        binding.selectSupervisorTV.setOnItemClickListener { parent, view, position, id ->
            val selectedAccount = supervisorListAdapter.getItemAt(position)
            ticket.supervisorId = selectedAccount.id
        }

        binding.selectLocationTV.setAdapter(locationAdapter)
        binding.selectLocationTV.setOnClickListener {
            binding.selectLocationTV.showDropDown()
        }
        binding.selectLocationTV.onTextChanged {
            locationAdapter.filter.filter(it)
        }

        binding.selectLocationTV.setOnItemClickListener { parent, view, position, id ->
            ticket.locationId = id.toString()
        }

        binding.noButton.setOnClickListener {
            binding.selectApproveLabel.visibility = View.GONE
            binding.selectApproveTV.visibility = View.GONE

            val c = Calendar.getInstance()
            c.add(Calendar.DATE, 7)

            System.out.println("Current time => " + c.time)

            val df = SimpleDateFormat("MM-dd-yyyy")
            val formattedDate: String = df.format(c.time)

            Log.d("NEXT DATE : ", "My time message" + formattedDate.toString())

            binding.dateDeliveryTV.setText(formattedDate)
        }

        binding.yesButton.setOnClickListener {
            binding.selectApproveLabel.visibility = View.VISIBLE
            binding.selectApproveTV.visibility = View.VISIBLE

            val c = Calendar.getInstance()
            c.add(Calendar.DATE, 1)

            System.out.println("Current time => " + c.time)

            val df = SimpleDateFormat("MM-dd-yyyy")

            val formattedDate: String = df.format(c.time)

            Log.d("NEXT DATE : ", "My time message" + formattedDate.toString())

            binding.dateDeliveryTV.setText(formattedDate)

            positions = formattedDate.toString()

            /*  val c = Calendar.getInstance()
              c.add(Calendar.DATE, 1);
              *//* currentSelection?.let {
                 c.time = it
             }*//*
            val yr = c.get(Calendar.YEAR)
            val month = c.get(Calendar.MONTH)
            val day = c.get(Calendar.DAY_OF_MONTH)


            val dpd = DatePickerDialog(requireContext(), { view, year, monthOfYear, dayOfMonth ->

                val selectedCal = Calendar.getInstance()
                selectedCal.set(Calendar.YEAR, year)
                selectedCal.set(Calendar.MONTH, monthOfYear)
                selectedCal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                dateDeliveryTV.text = selectedCal.time.convertDateToReadableFormat()

            }, yr, month, day)
            dpd.datePicker.minDate = c.timeInMillis
            dpd.show()*/
        }


        binding.itemAutoCompleteTv.setAdapter(itemsAdapter)
        binding.itemAutoCompleteTv.setOnClickListener {
            binding.itemAutoCompleteTv.showDropDown()
        }
        binding.itemAutoCompleteTv.onTextChanged {
            itemsAdapter.filter.filter(it)
        }
        binding.itemAutoCompleteTv.setOnItemClickListener { parent, view, position, id ->
            val selectedItem = itemsAdapter.getItemAt(position)
            selectedItemId = selectedItem.id
            initialQty = selectedItem.item?.initial_quantity ?: 0
            productsList.removeAt(position)
            itemsAdapter.updateList(productsList)
        }
    }

    private fun onBackPressed() {

        val intent = Intent(requireContext(), MainActivity::class.java)
        startActivity(intent)

    }

    private fun EmptyItems(error: String) {
        showError(error, ErrorMessageType.snackbar)
        hideProgress()
        itemAddedorNot = false

    }

    private fun NavigateTicketList() {

//        val fragment = PickingTicketsFragment()
//        getParentFragmentManager().beginTransaction().replace(R.id.fragmentContainer, fragment).commit()

        requireActivity().supportFragmentManager.beginTransaction().replace(
            R.id.fragmentContainer,
            PickingTicketsFragment()
        ).commit()
    }

    /*private fun onBackPressed() {
        activity?.onBackPressed()
    }*/


    private fun validateForm(): Boolean {
        if (binding.jobAutoTV.text.toString().isNullOrEmpty()) {
            showError("Please select job", ErrorMessageType.snackbarError)
            return false
        }
        if (binding.dateDeliveryTV.text.toString().isNullOrEmpty()) {

            showError("Please select Date of Delivery", ErrorMessageType.snackbarError)
            return false
        }
        if (binding.itemAutoCompleteTv.text.toString().isNullOrEmpty()) {
            showError("Please select Item", ErrorMessageType.snackbarError)
            return false
        }
        if (binding.qtyV.text.toString().isNullOrEmpty()) {
            showError("Please select Quantity", ErrorMessageType.snackbarError)
            return false
        }

        if (binding.qtyV.text.toString() == "0") {
            showError(
                "Items not available Please select other Items",
                ErrorMessageType.snackbarError
            )
            return false
        }

        /*if (fullFillmentTV.text.toString().isNullOrEmpty()) {
            showError("Please Select FullFilment Manager", ErrorMessageType.snackbarError)
            return false
        }*/
        if (binding.radioGroup.checkedRadioButtonId == -1) {
            showError("Please Select Emergency Request", ErrorMessageType.snackbarError)
            return false
        }
        if (binding.selectApproveTV.text.toString().isNullOrEmpty() && !binding.noButton.isChecked) {
            showError("Please Select Approver", ErrorMessageType.snackbarError)
            return false

        }
        if (binding.selectSupervisorTV.text.toString().isNullOrEmpty()) {
            showError("Please Select Supervisor", ErrorMessageType.snackbarError)
            return false

        }
        if (!itemAddedorNot) {
            error?.toSnackbarError()
                ?.let { showError(it.message.toString(), ErrorMessageType.snackbarError) }
            return false
        } else {
            if (!binding.moreItemRV.isVisible) {
                var item = Item(
                    selectedItemId, binding.qtyV.text.toString()
                )
                var itemArrayList = ArrayList<Item>()
                itemArrayList.add(item)
                ticket.items = itemArrayList

                viewModel.createInventoryRequest(ticket)
                showProgress()
            }
        }
        return true
    }

    fun initObservers() {
        configViewModel.jobsLiveData.observe(viewLifecycleOwner) {
            hideProgress()
            jobsAdapter.updateList(it)
        }

        configViewModel.userItemsLiveData.observe(viewLifecycleOwner) {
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

        viewModel.inventoryLiveData.observe(viewLifecycleOwner) {

            if (it?.success == true) {
                lifecycleScope.launch {
                    hideProgress()
                    val containingActivity = activity
                    containingActivity?.let {
                        if (it is MainActivity) {
                            it.updateToolbarTitle(
                                "${getString(R.string.picking_tickets)}",
                                MainFragmentType.tickets
                            )
                            requireActivity().supportFragmentManager.beginTransaction().replace(
                                R.id.fragmentContainer,
                                PickingTicketsFragment()
                            ).commit()

                        }
                    }
                }
            }
        }

        configViewModel.itemsandQuantityLiveData.observe(viewLifecycleOwner) {
            if (it.success) {
                hideProgress()
                productsList.clear()
                productList.clear()
                PegLog.i(TAG,"itemList --- "+it.products.size)

                val filteredProducts = it.products.filter { product -> !product.os1 }
                productsList.addAll(filteredProducts)
                productList.addAll(productsList)
                PegLog.i(TAG,"itemList --- Without OS1-- "+filteredProducts.size)
                itemsAdapter.updateList(it.products)
                /* productsList.addAll(it.products)
                 productList.addAll(it.products)*/
                moreItemsAdapter.updateProductList(productsList)

            }
        }

        viewModel.locationDetailsLiveData.observe(viewLifecycleOwner, androidx.lifecycle.Observer {
            if (it.success) {
                locationAdapter.updateList(it.locations)

            }
        })

    }


    private fun showDueDatePicker(currentSelection: Date?) {
        val c = Calendar.getInstance()
        c.add(Calendar.DATE, 7);
        /* currentSelection?.let {
             c.time = it
         }*/
        val yr = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)


        val dpd = DatePickerDialog(requireContext(), { view, year, monthOfYear, dayOfMonth ->

            val selectedCal = Calendar.getInstance()
            selectedCal.set(Calendar.YEAR, year)
            selectedCal.set(Calendar.MONTH, monthOfYear)
            selectedCal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            binding.dateDeliveryTV.text = selectedCal.time.convertDateToReadableFormat()
            ticket.deliveryAt = selectedCal.time.convertDateToReadableFormat()
        }, yr, month, day)
        dpd.datePicker.minDate = c.timeInMillis
        dpd.show()
    }

    private fun showDueDatePicker1(currentSelection: Date?) {
        val c = Calendar.getInstance()
        c.add(Calendar.DATE, 1);
        /* currentSelection?.let {
             c.time = it
         }*/
        val yr = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)


        val dpd = DatePickerDialog(requireContext(), { view, year, monthOfYear, dayOfMonth ->

            val selectedCal = Calendar.getInstance()
            selectedCal.set(Calendar.YEAR, year)
            selectedCal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            selectedCal.set(Calendar.MONTH, monthOfYear)

            binding.dateDeliveryTV.text = selectedCal.time.convertDateToReadableFormat()
            ticket.deliveryAt = selectedCal.time.convertDateToReadableFormat()
        }, yr, month, day)
        dpd.datePicker.minDate = c.timeInMillis
        dpd.show()
    }

    private fun checkQtyItems(it: HashMap<String, Any>) {
        PegLog.d(TAG, "RecyclerViewPos ${itemsPosition.toString()}" +addmoreItemCount)

        var item = Item()
        if (!binding.itemAutoCompleteTv.text.toString().isNullOrEmpty() && !binding.qtyV.text.toString()

                .isNullOrEmpty()
        ) {
            item = Item(
                selectedItemId,
                binding.qtyV.text.toString())
            itemArrayList.add(item)
            ticket.items = itemArrayList

        }
        PegLog.d(TAG, "HAshMap " + it)

        val itemId = getItemId(
            it.keys.toString().replace("[", "")
                .replace("]", "").replace("\"", "")
        )

        var moreItem = Item(
            itemId.toString().replace("[", "")
                .replace("]", "").replace("\"", "").toInt(),
            it.values.toString().replace("[", "")
                .replace("]", "").replace("\"", "")
        )
        PegLog.d(TAG, "ItemAdded " + moreItem)
        itemArrayList.add(moreItem)
        PegLog.d(TAG, "After Adding ItemArrayList " + itemArrayList)

        ticket.items = itemArrayList
        PegLog.d(TAG, "Total Item Size $itemArrayList")

        PegLog.d(TAG, "Create Inventory Ticket Called$ticket" +"HashMapSize "+it.size)
        if (itemsPosition==addmoreItemCount) {
            viewModel.createInventoryRequest(ticket)
            showProgress()
        }
    }

    private fun showItemsNotAddedError(error: String) {
        showError(error, ErrorMessageType.snackbar)
        hideProgress()
        itemAddedorNot = false

    }

    override fun onResume() {
        super.onResume()

        Log.d("message", "My message OnResume is started.")

//        jobAutoTV.setText("")
//        dateDeliveryTV.setText("")
//        itemAutoCompleteTv.setText("")
//        qtyV.setText("")
//        selectSupervisorTV.setText("")
//        selectLocationTV.setText("")
//        selectApproveTV.setText("")
//        noButton.setChecked(true)

    }

    fun getItemId(name: String): Int {
        productList.forEach {

            if (it.name?.contains(name) == true) {
                return it.id
            }
        }
        return 0
    }
}