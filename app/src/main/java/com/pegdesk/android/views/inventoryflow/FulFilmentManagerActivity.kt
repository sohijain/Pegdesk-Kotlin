package com.pegdesk.android.repository.com.pegdesk.android.views.inventoryflow

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.JobsAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityFulFilmentManagerBinding
import com.pegdesk.android.enums.InventoryRole
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.response.Boxes
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.*
import com.pegdesk.android.toSnackbarError
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.viewmodels.TicketsViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import com.pegdesk.android.views.inventoryflow.Scan_InventoryFlow

class FulFilmentManagerActivity : MyAppCompatActivity() {
    var boxList = ArrayList<Boxes>()
    var boxId:Int ?=null
    var inventoryStatus:String ?=null

    var boxNumber:String ?=null

    var selectedTime: String? = null


    private val id: String by lazy {
        intent.getStringExtra(PegDeskExtraIntent.ID) ?: "0"
    }

    protected val viewModel: TicketsViewModel by lazy {
        ViewModelProvider(this).get(TicketsViewModel::class.java)
    }


    protected val configViewModel: ConfigViewModel by lazy {
        ViewModelProvider(this).get(ConfigViewModel::class.java)
    }


    private val qtyItemsAdapter by lazy {
        val qtyAdapter = FulFilmentQuantityAdapter(this.applicationContext)
        return@lazy qtyAdapter
    }

    private val requestedItemQuantityAdapter by lazy {
        val requestedItemQuantityAdapter =RequestedItemQuantityAdapter(this.applicationContext)
        return@lazy requestedItemQuantityAdapter
    }

    private val returnItemsQuantityAdapter by lazy {
        val returnItemsQuantityAdapter =ReturnItemsQuantityAdapter(this.applicationContext)
        return@lazy returnItemsQuantityAdapter
    }

    private val returnNewItemsQuantityAdapter by lazy {
        val returnNewItemsQuantityAdapter =ReturnNewItemsQuantityAdapter(this.applicationContext)
        return@lazy returnNewItemsQuantityAdapter
    }



    private val boxAdapter: BoxAdapter by lazy {
        BoxAdapter(this, ArrayList())
    }


    private val jobsAdapter by lazy {
        JobsAdapter(this.applicationContext, ArrayList())
    }


    private lateinit var binding: ActivityFulFilmentManagerBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFulFilmentManagerBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        initViews()
    }

    private fun initViews() {

        if (PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.fulfillmentMananger.rawValue)){
            binding.selectBoxTV.visibility =View.VISIBLE
            binding.selectBoxLabel.visibility =View.VISIBLE

            binding.pickupButton.setText(R.string.configure_box)

            //fullfilmentManager_toolbar.toolbarTitle.text = getString(R.string.fullfilmentManagerTitle)

            binding.fullfilmentManagerToolbar.toolbarTitle.text = getString(R.string.box_association)
        }
        else if(PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.superVisor.rawValue)){
            binding.pickupButton.setText(R.string.start_pickup)
            binding.fullfilmentManagerToolbar.toolbarTitle.text = getString(R.string.pick_up_details)
        }

        else{
            binding.selectBoxTV.visibility =View.GONE
            binding.selectBoxLabel.visibility =View.GONE
            binding.fullfilmentManagerToolbar.toolbarTitle.text = "Picking Tickets"

        }
        binding.fullfilmentManagerToolbar.imgClose.setOnClickListener {
            finish()
        }

     /*   jobAutoCompleteTV.setAdapter(jobsAdapter)
        jobAutoCompleteTV.setOnClickListener {
            jobAutoCompleteTV.showDropDown()
        }
        jobAutoCompleteTV.onTextChanged {
            jobsAdapter.filter.filter(it)
        }*/
        configViewModel.resetBox()
        configViewModel.getAllBoxes()
        showProgress()
        binding.selectBoxTV.setAdapter(boxAdapter)
        binding.selectBoxTV.setOnClickListener {
            boxAdapter.updateList(boxList)
            binding.selectBoxTV.requestFocus()
            binding.selectBoxTV.showDropDown()
        }

        boxAdapter?.onConnected = {
            Log.d("message", "my mesage" + it)
            selectedTime = it
        }

        binding.selectBoxTV.onTextChanged {
            boxAdapter.filter.filter(it)
        }

        binding.selectBoxTV.setOnItemClickListener { parent, view, position, id ->
            val selectedBox = boxAdapter.getItemAt(position)
           // boxId =selectedBox.id

            boxId =selectedBox.id
            boxNumber =selectedBox.number

            Log.d("message", " my mesage"+ boxId)
        }

        viewModel.fetchInventoryTicketDetail(id)
        showProgress()

        Log.d("message", " my mesage ticket"+ id)

        binding.pickupIdTv.visibility =View.VISIBLE

        binding.pickupIdLabel.visibility =View.VISIBLE

        binding.pickupIdTv.setText(id.toString())

        binding.pickupIdTv.isEnabled = false


        binding.totalItemRv.adapter = qtyItemsAdapter
        binding.requestedItemRv.adapter =requestedItemQuantityAdapter
        binding.returnItemRv.adapter =returnItemsQuantityAdapter
        binding.returnNewItemRv.adapter =returnNewItemsQuantityAdapter



        binding.pickupButton.setOnClickListener {
            //validateFields()

            val role = PegDeskApp.getInventoryRole(this)

            if (role == InventoryRole.fulfillmentMananger) {

                Log.d("My message", "mathes fulfillmentMananger ")

                validatefulfilmentmanagerFields()

            } else if (role == InventoryRole.superVisor) {

                Log.d("My message", "mathes superVisor ")

                validateFields()
            }

        }

        binding.scanforWareHouseBtn.setOnClickListener {
            validateFields()
        }


    }

    private fun validateFields() {
        if (binding.jobAutoCompleteTV.text.toString().isNullOrEmpty()) {
            showError("Please select job".toSnackbarError())
            return
        }

            if (PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.superVisor.rawValue) || PegDeskApp.getInventoryRole(
                    this
                ).rawValue.equals(InventoryRole.fulfillmentMananger.rawValue)
            ) {
                PegLog.d(TAG,"InventoryStatus "+inventoryStatus)

                val intent = Intent(this, Scan_InventoryFlow::class.java)
                intent.putExtra(PegDeskExtraIntent.ID, id)
                intent.putExtra(PegDeskExtraIntent.BOX_ID, boxId.toString())
                intent.putExtra(PegDeskExtraIntent.BOX_NUMBER, boxNumber.toString())
                intent.putExtra(PegDeskExtraIntent.INVENTORY_STATUS, inventoryStatus)
                startActivity(intent)
                finish()
            }
        }

    private fun validatefulfilmentmanagerFields() {
        if (binding.jobAutoCompleteTV.text.toString().isNullOrEmpty()) {
            showError("Please select job".toSnackbarError())
            return
        }

        if (binding.selectBoxTV.text.toString().isNullOrEmpty()) {
            showError("Please select box".toSnackbarError())
            return
        }

        if (PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.superVisor.rawValue) || PegDeskApp.getInventoryRole(
                this
            ).rawValue.equals(InventoryRole.fulfillmentMananger.rawValue)
        ) {

            val intent = Intent(this, Scan_InventoryFlow::class.java)
            intent.putExtra(PegDeskExtraIntent.ID, id)
            intent.putExtra(PegDeskExtraIntent.BOX_ID, boxId.toString())
            intent.putExtra(PegDeskExtraIntent.BOX_NUMBER, boxNumber.toString())
            intent.putExtra(PegDeskExtraIntent.INVENTORY_STATUS, inventoryStatus)
            startActivity(intent)
            finish()
        }
    }


    override fun initObservers() {
      /*  configViewModel.jobsLiveData.observe(this) {
            jobsAdapter.updateList(it)
        }*/

        configViewModel.boxLiveData.observe(this) {
            if (it != null && it.success) {
                hideProgress()
                boxList.addAll(it.boxes)
            }

        }

        viewModel.inventoryTicketDetailLiveData.observe(this) {
            it?.let {
                hideProgress()
                inventoryStatus =it.ticket.status
                PegLog.d(TAG, "InventoryStatus $inventoryStatus")
                if (inventoryStatus.equals(getString(R.string.picked))){
                    binding.pickupButton.setText(R.string.scan_for_delivery)
                    binding.pickupIdLabel.visibility =View.VISIBLE
                    binding.pickupIdTv.visibility =View.VISIBLE
                    binding.pickupIdTv.setText(it.ticket.id.toString())
                    binding.itemDetailsCardView.visibility =View.GONE
                    binding.itemCard.visibility =View.VISIBLE

                }
                else if (inventoryStatus.equals("delivered")){
                    binding.pickupButton.visibility =View.GONE
                    binding.itemDetailsCardView.visibility =View.GONE
                    binding.requestedItemCard.visibility =View.VISIBLE

                    requestedItemQuantityAdapter.updateItems(it.ticket.items.distinctBy { it.name })
                    if (it.ticket.returnItems!=null&& it.ticket.returnItems!!.size>0) {

                        binding.returnProductCard.visibility =View.VISIBLE

                        it.ticket.returnItems?.let { it1 -> returnItemsQuantityAdapter.updateItems(it1.distinctBy { it.product.name }) }}


                    if (it.ticket.returnNewItem!=null&& it.ticket.returnNewItem!!.size>0){
                        binding.returnNewProductCard.visibility=View.VISIBLE
                        it.ticket.returnNewItem?.let { it1 ->
                            returnNewItemsQuantityAdapter.updateItems(
                                it1.distinctBy { it.newItem }
                            ) }}

                    binding.itemCard.visibility =View.GONE
                    binding.pickupIdLabel.visibility =View.VISIBLE
                    binding.pickupIdTv.visibility =View.VISIBLE
                    binding. pickupIdTv.setText(it.ticket.id.toString())
                    binding.scanforWareHouseBtn.visibility = View.VISIBLE
                    binding.itemValueTxt.setText(it.ticket.items.get(0).name)
                    binding.manufacturerValueTxt.setText(it.ticket.items.get(0).manufacture)
                    binding.skuDetailsValueTxt.setText(it.ticket.items.get(0).skuDetail)
                    binding.expirationValueTxt.text = DateHelper.getUpdateDeliveryDate(it.ticket.items.get(0).expirationDate ?: "") + " (PST)"
                    binding.supplierValueTxt.setText(it.ticket.items.get(0).supplier)
                    binding.quantityValueTxt.setText(it.ticket.items.get(0).quantity.toString())

                   // DateHelper.getScannedDate(it.ticket.items.get(0).expirationDate ?: "") + "(PST)"

                   // itemView.fullfilmentManagScanTV.text = DateHelper.getScannedDate(ticketItem.createdAt ?: "") + "(PST)"
                }
                else if (inventoryStatus.equals("readyForPickup")){
                    binding.pickupIdLabel.visibility =View.VISIBLE
                    binding.pickupIdTv.visibility =View.VISIBLE
                    binding.pickupIdTv.setText(it.ticket.id.toString())

                }

                else if (inventoryStatus.equals("returned")){
                    binding.pickupIdLabel.visibility =View.VISIBLE
                    binding.pickupIdTv.visibility =View.VISIBLE
                    binding.pickupIdTv.setText(it.ticket.id.toString())

                }
//                else{
//                    pickupIdLabel.visibility =View.GONE
//                    pickupIdTv.visibility =View.GONE
//
//                }
                if (it.ticket.items != null) {
                    qtyItemsAdapter.updateItems(it.ticket.items)
                    qtyItemsAdapter.notifyDataSetChanged()
                }
                if (it.ticket.account!=null){
                    binding.jobAutoCompleteTV.setText(it.ticket.account.name.toString())
                    binding.jobAutoCompleteTV.isEnabled = false
                    binding.jobAutoCompleteTV.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0)
                }

            }

        }
    }


    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }
}