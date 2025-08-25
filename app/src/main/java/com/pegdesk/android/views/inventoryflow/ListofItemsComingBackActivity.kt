package com.pegdesk.android.views.inventoryflow

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityListofItemsComingBackBinding
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.response.*
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.MoreItemsAdapter2
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.MoreItemsAuthorisedAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.SimpleItemsAdapter
import com.pegdesk.android.toSnackbarError
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.viewmodels.TicketsViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity


class ListofItemsComingBackActivity : MyAppCompatActivity() {

    var qtyCount = 0
    var addmoreItemCount = 0
    var addMoreItemCount = 0
    var selectedItemId: Int? = null
    var initialQty = 0
    var productsList = arrayListOf<Product>()
    var productList = arrayListOf<Product>()

    var itemAddedorNot: Boolean = true
    var error: String? = null
    var additionalQtyCount = 0
    var list: ArrayList<UriAttachmentPojo> = arrayListOf()
    var boxId: String? = null
    var itemArrayList = ArrayList<ItemX>()
    var itemsPosition: Int? = null
    var delievryItemArrayList = ArrayList<NewItem>()



    protected val viewModel: TicketsViewModel by lazy {
        ViewModelProvider(this).get(TicketsViewModel::class.java)
    }
    protected val ticket: TicketItem by lazy {
        return@lazy TicketItem()
    }

    protected val listofItemsComingBAckTicketItem: ListOfItemsComingBackResposne by lazy {
        return@lazy ListOfItemsComingBackResposne()
    }

    protected val configViewModel: ConfigViewModel by lazy {
        ViewModelProvider(this).get(ConfigViewModel::class.java)
    }

    private val id: String by lazy {
        intent.getStringExtra(PegDeskExtraIntent.ID) ?: "0"
    }

    private val itemsAdapter by lazy {
        SimpleItemsAdapter(this, ArrayList())
    }

    private val moreItemsAdapter by lazy {
        val moreItemAdapter = MoreItemsAdapter2(this, arrayListOf())

        moreItemAdapter.qtyItems = {
            checkQtyItems(it)
        }
        moreItemAdapter.positionItems = {
            this.itemsPosition = it
        }
        moreItemAdapter.itemsAddedorNot = { itemsAddedorNot, error ->
            if (!itemsAddedorNot) {
                this.itemAddedorNot = false
                this.itemAddedorNot = itemsAddedorNot
                this.error = error
                showItemsNotAddedError(error)
            } else {
                this.itemAddedorNot = true
                this.error = error
            }

        }

        return@lazy moreItemAdapter
    }

    private val moreItemsAuthorisedAdapter by lazy {
        val moreItemsAuthorisedAdapter = MoreItemsAuthorisedAdapter(this, arrayListOf())
        moreItemsAuthorisedAdapter.authorisedItemsAddedorNot = { itemsAddedorNot, error ->
            PegLog.d(TAG, "AuthorisedItemAddedValidation " + itemsAddedorNot + "ErrorMsg " + error)

            if (!itemsAddedorNot) {
                this.itemAddedorNot = false
                this.error = error
                PegLog.d(TAG, "AuthorisedItemAdded " + itemsAddedorNot + "ErrorMsg " + error)
                showItemsNotAddedError(error)
            } else {
                this.itemAddedorNot = true
                this.error = error
            }

        }
        moreItemsAuthorisedAdapter.positionItems ={
            this.itemsPosition =it
        }

        moreItemsAuthorisedAdapter.qtyAuthorisedItems = {
            checkAuthorisedItem(it)
        }

        return@lazy moreItemsAuthorisedAdapter
    }

    private lateinit var binding: ActivityListofItemsComingBackBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityListofItemsComingBackBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(configViewModel)
        setUpLoader(viewModel)
        list =
            intent.getSerializableExtra(PegDeskExtraIntent.ATTACHMENT_LIST) as ArrayList<UriAttachmentPojo>
        boxId = intent.getStringExtra(PegDeskExtraIntent.BOX_ID)
        initViews()

    }

    private fun initViews() {
        binding.itemComingbackToolbar.toolbarTitle.text =
            getString(R.string.list_of_items_coming_back_title)
        binding.itemComingbackToolbar.imgClose.setOnClickListener {
            finish()
        }
        configViewModel.getItems()


        binding.moreItemRV.adapter = moreItemsAdapter
        binding.moreItemAuthorisedRV.adapter = moreItemsAuthorisedAdapter

        binding.addmoreItemTxt.setOnClickListener {
            binding.itemTV.isCursorVisible = false
            binding.itemTV.isFocusable = false
            binding.itemTV.isFocusableInTouchMode = false
            binding.moreItemRV.visibility = View.VISIBLE
            moreItemsAdapter.updateItem(++addmoreItemCount)

        }
        binding.removeTxt.setOnClickListener {
            binding.itemTV.isCursorVisible = false
            binding.itemTV.isFocusable = false
            binding.itemTV.isFocusableInTouchMode = false
            binding.moreItemRV.visibility = View.VISIBLE
            moreItemsAdapter.removeItem(--addmoreItemCount)
        }

        binding.addImage.setOnClickListener {
            binding.qtyTV.setText((++qtyCount).toString())
        }

        binding.addMoreItemsTxt.setOnClickListener {
            moreItemsAuthorisedAdapter.updateItem(++addMoreItemCount)
            binding.moreItemAuthorisedRV.visibility = View.VISIBLE
            moreItemsAuthorisedAdapter.submitClicked(false)
            moreItemsAuthorisedAdapter.notifyDataSetChanged()


        }
        binding.removeItemsTxt.setOnClickListener {
            moreItemsAuthorisedAdapter.removeItem(--addMoreItemCount)
            binding.moreItemAuthorisedRV.visibility = View.VISIBLE
            moreItemsAuthorisedAdapter.submitClicked(false)
            moreItemsAuthorisedAdapter.notifyDataSetChanged()


        }

        binding.subImage.setOnClickListener {
            if (qtyCount != 0 && qtyCount != null) binding.qtyTV.setText((--qtyCount).toString())
            else if (qtyCount.toString().contains("-")) binding.qtyTV.setText("0")
            else binding.qtyTV.setText("0")

        }

        binding.addImg1.setOnClickListener {
            if (!binding.additionalItemTV.text.toString().isNullOrEmpty())
               // additionalQtyV.setText((++additionalQtyCount).toString())
                binding.additionalQtyV.setText((++qtyCount).toString())
            else showSnackbar("Please Add Items")
        }

        binding.subImg1.setOnClickListener {
            if (qtyCount != 0 && qtyCount != null) binding.additionalQtyV.setText((--qtyCount).toString())
            else if (qtyCount.toString().contains("-")) binding.additionalQtyV.setText("0")
            else binding.additionalQtyV.setText("0")

        }

        binding.submitBut.setOnClickListener {
            if (binding.moreItemAuthorisedRV.isVisible) {
                moreItemsAuthorisedAdapter.submitClicked(true)
                moreItemsAuthorisedAdapter.notifyDataSetChanged()
            }
            val formValidation = validateForm()


            if (binding.moreItemRV.isVisible && formValidation) {
                moreItemsAdapter.submitClicked(true)
            }

        }

        binding.itemTV.setAdapter(itemsAdapter)
        binding.itemTV.setOnClickListener {
            binding.itemTV.showDropDown()
        }
        binding.itemTV.onTextChanged {
            itemsAdapter.filter.filter(it)
        }
        binding.itemTV.setOnItemClickListener { parent, view, position, id ->
            val selectedItem = itemsAdapter.getItemAt(position)
            selectedItemId = selectedItem.id
            initialQty = selectedItem.item?.initial_quantity ?: 0
            productsList.removeAt(position)
            itemsAdapter.updateList(productsList)
        }
    }

    private fun checkQtyItems(it: HashMap<String, Any>) {

        try {

            val items = kotlin.collections.ArrayList(it.keys)
            val qty = kotlin.collections.ArrayList(it.values)
            val itemId = getItemId(
                it.keys.toString().replace("[", "")
                    .replace("]", "").replace("\"", "")
            )

            var moreItem = ItemX(
                itemId.toString().replace("[", "")
                    .replace("]", "").replace("\"", "").toInt(),
                it.values.toString().replace("[", "")
                    .replace("]", "").replace("\"", "")
            )
            itemArrayList.add(moreItem)
            if (!binding.moreItemAuthorisedRV.isVisible && itemAddedorNot) {
                showProgress()

                var delivery = com.pegdesk.android.model.response.Delivery()
                var additionalItemTxt = if (binding.additionalItemTV.text.toString()
                        .isNullOrEmpty()
                ) null else binding.additionalItemTV.text.toString()
                var additionalQtyTxt = if (binding.additionalQtyV.text.toString()
                        .isNullOrEmpty()
                ) null else binding.additionalQtyV.text.toString()
                var listOfItemsComingBackResposne = TicketXX()
                listOfItemsComingBackResposne.status = "delivered"
                listOfItemsComingBackResposne.is_extras = true
                var item2 = ItemX(
                    selectedItemId!!, binding.qtyTV.text.toString()
                )
                itemArrayList.add(item2)

                val yesauthorised =
                    if (binding.authorisedRadioGroup.checkedRadioButtonId == -1) null else true
                var is_authorised: Boolean? = null

                if (yesauthorised != null && yesauthorised) {
                    if (binding.yesAuthorisedButton.isChecked) {
                        is_authorised = true
                        PegLog.d(TAG, "IsAuthorised  true or not" + is_authorised)
                    } else (binding.noAuthorisedButton.isChecked)
                    is_authorised = false
                    PegLog.d(TAG, "IsAuthorised  true or not" + is_authorised)

                }


                var newDelivertyItem = NewItem(
                    is_authorised,
                    additionalItemTxt,
                    additionalQtyTxt
                )

                var delievryItemArrayList = ArrayList<NewItem>()
                delievryItemArrayList.add(newDelivertyItem)
                if (is_authorised == null && additionalItemTxt.equals(null) && additionalQtyTxt.equals(
                        null
                    )
                ) {
                    PegLog.d(TAG, "Delivery Item is Empty ")
                    delivery = Delivery(itemArrayList)
                } else delivery = Delivery(itemArrayList, delievryItemArrayList)
                PegLog.d(TAG, "Delivery Item is Not Empty " + delievryItemArrayList)


                listOfItemsComingBackResposne.delivery = delivery
                viewModel.changeAssociateInventoryTicketStatus(
                    listOfItemsComingBackResposne,
                    id,
                    boxId ?: "",
                    list
                )
            }

        } catch (e: NumberFormatException) {

            Log.d("message", "my error message" + e)
        }

    }

    private fun checkAuthorisedItem(it: HashMap<String, Any>) {
        PegLog.d(TAG, "MoreItemsPos $itemsPosition$addMoreItemCount")
            var delivery = com.pegdesk.android.model.response.Delivery()
            val yesauthorised = if (binding.authorisedRadioGroup.checkedRadioButtonId == -1) null else true
            var is_authorised: Boolean? = null
            var additionalItemTxt = if (binding.additionalItemTV.text.toString()
                    .isNullOrEmpty()
            ) null else binding.additionalItemTV.text.toString()
            var additionalQtyTxt = if (binding.additionalQtyV.text.toString()
                    .isNullOrEmpty()
            ) null else binding.additionalQtyV.text.toString()

            if (yesauthorised != null && yesauthorised) {
                if (binding.yesAuthorisedButton.isChecked) {
                    is_authorised = true
                    PegLog.d(TAG, "IsAuthorised  true or not" + is_authorised)
                } else (binding.noAuthorisedButton.isChecked)
                is_authorised = false
                PegLog.d(TAG, "IsAuthorised  true or not" + is_authorised)

            }


            var newDelivertyItem = NewItem(
                is_authorised,
                additionalItemTxt,
                additionalQtyTxt
            )


            var newDelivertyAdditionalItem = NewItem(
                toBoolean(it.get("Authorised Is Checked or Not").toString()),
                it.get("AdditionalItem").toString(),
                it.get("Additional Qty").toString()
            )

            var listOfItemsComingBackResposne = TicketXX()
            listOfItemsComingBackResposne.status = "delivered"
            listOfItemsComingBackResposne.is_extras = true
            var item2 = ItemX(
                selectedItemId!!, binding.qtyTV.text.toString()
            )
            itemArrayList.add(item2)

            if (yesauthorised != null && yesauthorised) {
                if (binding.yesAuthorisedButton.isChecked) {
                    is_authorised = true
                } else (binding.noAuthorisedButton.isChecked)
                is_authorised = false

            }


            delievryItemArrayList.add(newDelivertyItem)
            delievryItemArrayList.add(newDelivertyAdditionalItem)
        PegLog.d(TAG, "NewDeliveryAdditionalItem $newDelivertyAdditionalItem")
            if (is_authorised == null && additionalItemTxt.equals(null) && additionalQtyTxt.equals(
                    null
                )
            ) {
                PegLog.d(TAG, "Delivery Item is Empty ")
                delivery = Delivery(itemArrayList)
            } else delivery = Delivery(itemArrayList, delievryItemArrayList)
            PegLog.d(TAG, "Delivery Item is Not Empty " + delievryItemArrayList)


            listOfItemsComingBackResposne.delivery = delivery

           if ( itemsPosition==addMoreItemCount&&itemAddedorNot) {
               viewModel.changeAssociateInventoryTicketStatus(
                   listOfItemsComingBackResposne,
                   id,
                   boxId ?: "",
                   list
               )
               showProgress()
           }
        }

    private fun showItemsNotAddedError(error: String) {
        if (!error.isNullOrEmpty()) {
            showSnackbar(error, ErrorMessageType.snackbarError)
            hideProgress()
            itemAddedorNot = false
        }

    }


    override fun initObservers() {
        configViewModel.itemsandQuantityLiveData.observe(this) {
            if (it.success) {
                hideProgress()
                productsList.clear()
                PegLog.i(TAG,"itemList --- "+it.products.size)

                val filteredProducts = it.products.filter { product -> !product.os1 }
                productsList.addAll(filteredProducts)
                productList.addAll(filteredProducts)
                PegLog.i(TAG,"itemList --- Without OS1-- "+filteredProducts.size)
                /* productsList.addAll(it.products)
                 productList.addAll(it.products)*/
                itemsAdapter.updateList(productsList)
                moreItemsAdapter.updateProductList(productsList)
            }
        }

        viewModel.inventoryLiveData.observe(this) {
            if (it?.success == true) {
                val intent = Intent(this, PickingTicketsActivity::class.java)
                startActivity(intent)

            }
        }

    }


    private fun validateForm(): Boolean {


        if (binding.itemTV.text.toString().isNullOrEmpty()) {
            showSnackbar("Please select Item", ErrorMessageType.snackbarError)
            return false
        }
        if (binding.qtyTV.text.toString().isNullOrEmpty()) {
            showSnackbar("Please select Quantity", ErrorMessageType.snackbarError)
            return false
        }

        if (binding.qtyTV.text.toString() == "0") {
            showSnackbar(
                "Items not available Please select other Items",
                ErrorMessageType.snackbarError
            )
            return false
        }

      /*  if (additionalItemTV.text.toString().isNullOrEmpty()) {
            showSnackbar("Please select Item", ErrorMessageType.snackbarError)
            return false
        }
        if (additionalQtyV.text.toString().isNullOrEmpty()) {
            showSnackbar("Please select Quantity", ErrorMessageType.snackbarError)
            return false
        }

        if (authorisedRadioGroup.checkedRadioButtonId == -1) {
            showSnackbar(
                "Please select the authorization of the product",
                ErrorMessageType.snackbarError
            )
            return false

        }*/

        if (!itemAddedorNot) {
            error?.toSnackbarError()
                ?.let { showSnackbar(it.message, ErrorMessageType.snackbarError) }
            return false
        } else {

            if (!binding.moreItemRV.isVisible) {

                var delivery = com.pegdesk.android.model.response.Delivery()
                var additionalItemTxt = if (binding.additionalItemTV.text.toString()
                        .isNullOrEmpty()
                ) null else binding.additionalItemTV.text.toString()
                var additionalQtyTxt = if (binding.additionalQtyV.text.toString()
                        .isNullOrEmpty()
                ) null else binding.additionalQtyV.text.toString()
                var listOfItemsComingBackResposne = TicketXX()
                listOfItemsComingBackResposne.status = "delivered"
                listOfItemsComingBackResposne.is_extras = true
                var item = ItemX(
                    selectedItemId!!, binding.qtyTV.text.toString()
                )
                itemArrayList.add(item)

                val yesauthorised =
                    if (binding.authorisedRadioGroup.checkedRadioButtonId == -1) null else true
                var is_authorised: Boolean? = null

                if (yesauthorised != null && yesauthorised) {
                    if (binding.yesAuthorisedButton.isChecked) {
                        is_authorised = true
                        PegLog.d(TAG, "IsAuthorised  true or not" + is_authorised)
                    } else (binding.noAuthorisedButton.isChecked)
                    is_authorised = false
                    PegLog.d(TAG, "IsAuthorised  true or not" + is_authorised)

                }


                var newDelivertyItem = NewItem(
                    is_authorised,
                    additionalItemTxt,
                    additionalQtyTxt
                )

                var delievryItemArrayList = ArrayList<NewItem>()
                delievryItemArrayList.add(newDelivertyItem)
                if (is_authorised == null && additionalItemTxt.equals(null) && additionalQtyTxt.equals(
                        null
                    )
                ) {
                    PegLog.d(TAG, "Delivery Item is Empty ")
                    delivery = Delivery(itemArrayList)
                } else delivery = Delivery(itemArrayList, delievryItemArrayList)
                PegLog.d(TAG, "Delivery Item is Not Empty " + delievryItemArrayList)


                listOfItemsComingBackResposne.delivery = delivery
                viewModel.changeAssociateInventoryTicketStatus(
                    listOfItemsComingBackResposne,
                    id,
                    boxId ?: "",
                    list
                )
                showProgress()
            }
            return true
        }


    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    fun toBoolean(s: String): Boolean {
        return s.toBoolean()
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