package com.pegdesk.android.views.main.inspections

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Selection
import android.view.View
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.UriAttachmentImageAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityCreateQuoteBinding
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.retrofit.inner.InspectionItem
import com.pegdesk.android.model.retrofit.inner.LineItemAttribute
import com.pegdesk.android.model.retrofit.inner.UserItem
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.viewmodels.QuotesViewModel
import com.pegdesk.android.views.base.AttachmentsActivity
import com.smartlook.android.core.api.Smartlook
import com.smartlook.android.core.api.model.Properties


class CreateQuoteActivity : AttachmentsActivity() {
    private lateinit var lineItemAttribute: LineItemAttribute

    private val inspectionItem: InspectionItem? by lazy {
        if (sharedPrefManager?.getPreference(PegDeskExtraIntent.INSPECTIONS_DATA)!=null) {
            val string = sharedPrefManager.getPreference(PegDeskExtraIntent.INSPECTIONS_DATA)
            string.let {
                return@lazy JsonUtils.parseJson(it?:"")
            }
            PegDeskApp.removePreferenceScrippsInspectionForm(this)
        }
        else{
            val string = intent.getStringExtra(PegDeskExtraIntent.INSPECTION_DATA)
            string?.let {
                return@lazy JsonUtils.parseJson(it)
            }
        }

        return@lazy null
    }


   /* private val lineItem: LineItemAttribute? by lazy {
        if (!sharedPrefManager.getPreference(PegDeskExtraIntent.LINE_ATTRIBUTES_DATA).isNullOrEmpty()){
            val string =sharedPrefManager.getPreference(PegDeskExtraIntent.LINE_ATTRIBUTES_DATA)
            string.let {
                return@lazy JsonUtils.parseJson(it?:"")
            }
            sharedPrefManager.removePreference(PegDeskExtraIntent.LINE_ATTRIBUTES_DATA)
        }
        else {
            val string = intent.getStringExtra(PegDeskExtraIntent.LINE_ATTRIBUTE_DATA)
            string?.let {
                return@lazy JsonUtils.parseJson(it)
            }
        }

        return@lazy null
    }
*/



    private val viewModel: QuotesViewModel by lazy {
        ViewModelProvider(this).get(QuotesViewModel::class.java)
    }

    private val galleryImagesAdapter:UriAttachmentImageAdapter by lazy {
        val adapter = UriAttachmentImageAdapter(true)
        adapter.itemRemoved = {uriAttachmentPojo, pos ->
        }
        return@lazy adapter
    }

    private val customerList = ArrayList<UserItem>()

    private val selectedCustomerList = ArrayList<UserItem>()


    private lateinit var binding: ActivityCreateQuoteBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateQuoteBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        initViews()
        showProgress()
        viewModel.getCustomers(inspectionItem?.accountId!!)
        lineItemAttribute =LineItemAttribute()

        if (!sharedPrefManager.getPreference(PegDeskExtraIntent.LINE_ATTRIBUTES_DATA).isNullOrEmpty()){
            val string =sharedPrefManager.getPreference(PegDeskExtraIntent.LINE_ATTRIBUTES_DATA)
            string.let {
                lineItemAttribute =JsonUtils.parseJson(it!!)
            }
            PegDeskApp.removePreferenceLineItemAttr(this)
        }
        else{
            val string = intent.getStringExtra(PegDeskExtraIntent.LINE_ATTRIBUTE_DATA)
            string?.let {
               lineItemAttribute =JsonUtils.parseJson(it!!)
            }
        }

    }


    private fun initViews() {

        binding.createQuoteToolbar.toolbarTitle.text = "Create Quote"
        binding.createQuoteToolbar.imgClose.setOnClickListener {
            onBackPressed()
        }
        binding.cancelButton.setOnClickListener {
            onBackPressed()
        }


        binding.jobTV.text = inspectionItem?.accountInfo?.name ?: inspectionItem?.accountInfo?.accountName

        binding.amountET.onTextChanged {
            if(!it.startsWith("$")){
                binding.amountET.setText("$")
                Selection.setSelection(binding.amountET.getText(), binding.amountET.getText().length);
            }
        }

        binding.customerTV.setOnClickListener {
           val customerFragment = CustomerDialogFragment.newInstance(customerList,selectedCustomerList)
            customerFragment.usersSelected ={
                selectedCustomerList.clear()
                selectedCustomerList.addAll(it)

                binding.customerTV.setText(selectedCustomerList.joinToString{ it.fullName() })
            }

            customerFragment.show(
                supportFragmentManager, "customerFragment")

        }
        binding.cancelButton.setOnClickListener(){
            onBackPressed()
        }

        binding.submitButton.setOnClickListener {
            validateFields(true)
        }

        binding.submitLaterButton.setOnClickListener {
            validateFields(false)
        }

        binding.attachmentRV.adapter = galleryImagesAdapter

        updateGalleryImages(null, null,null)

        binding.attachmentLabel.setOnClickListener {
            if(checkPermissionForCamera()){
                selectImages("quote_${lineItemAttribute?.id}")
            }
            else{
                requestPermission()
            }

        }
    }



    override fun initObservers() {
        viewModel.usersItemLiveData.observe(this, Observer {
            hideProgress()
            it?.let {
                customerList.clear()
                customerList.addAll(it)
            }
        })

        viewModel.createQuoteLiveData.observe(this, Observer {
           hideProgress()
            it?.let {
                lineItemAttribute?.quoteCreatedForInspection = true
                sendBackUpdatedQuote()
            }
        })

        viewModel.errorMediatorLiveData.observe(this, Observer {
            it?.let {
                hideProgress()
                showError(it)
            }
        })
    }

    private fun validateFields(submitNow: Boolean) {
        if(binding.amountET.text.toString().length < 2){
            showError(ErrorModel("Please enter amount!",ErrorMessageType.toast))
            return
        }

       /* if(customerTV.text.toString().isEmpty()){
            showError(ErrorModel("Please select customers",ErrorMessageType.toast))
            return
        }*/

        createQuote(submitNow)
    }

    private fun createQuote(submitNow: Boolean) {
        showProgress()
        val createQuoteProperties =Properties()
        createQuoteProperties.putString("job_name",inspectionItem?.accountInfo?.name ?: inspectionItem?.accountInfo?.accountName)
        createQuoteProperties.putString("amount",binding.amountET.text.toString())
        createQuoteProperties.putString("description",binding.descriptionET.text.toString())
        createQuoteProperties.putString("customer",selectedCustomerList.joinToString{ it.fullName()})
        createQuoteProperties.putString("approved_mail",binding.approvalMailCB.isChecked.toString())
        Smartlook.instance.trackEvent("create_quote_event",createQuoteProperties)

        viewModel.createQuote(submitNow,binding.amountET.text.toString(),binding.descriptionET.text.toString(),
            inspectionItem!!,
            lineItemAttribute!!,selectedCustomerList,binding.approvalMailCB.isChecked,galleryImagesAdapter.list.filter { it.uri!=null })

    }

    private fun sendBackUpdatedQuote() {
        val intent = Intent()
        intent.putExtra(PegDeskExtraIntent.LINE_ATTRIBUTE_DATA,JsonUtils.toJson(lineItemAttribute))
        setResult(RESULT_OK,intent)
        finish()
    }


    override fun updateGalleryImages(photosList: ArrayList<Uri>?, cameraImage: Pair<Uri, String>?, tag:Any?) {
        photosList?.let {
            galleryImagesAdapter.addToList(it.map { UriAttachmentPojo(it,null,null) })
        }
        cameraImage?.let {
            galleryImagesAdapter.addToList(listOf(UriAttachmentPojo(it.first,null,it.second)))
        }
        binding.attachmentRV?.visibility = if(galleryImagesAdapter.list.isEmpty()) View.GONE else View.VISIBLE
    }


    override fun onErrorCalled(it: ErrorModel?) {
       it?.let {
           hideProgress()
           showError(it)
       }
    }
}