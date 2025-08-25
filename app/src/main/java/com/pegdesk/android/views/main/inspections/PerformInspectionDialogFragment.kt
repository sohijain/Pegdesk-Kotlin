package com.pegdesk.android.views.main.inspections

import android.content.Context
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.FormsAdapter
import com.pegdesk.android.adapters.simple.JobsAdapter
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.model.retrofit.inner.AccountsInfoItem
import com.pegdesk.android.model.retrofit.inner.InspectionFormItem
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.views.base.BaseDialogFragment
import android.text.TextUtils
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.lifecycle.lifecycleScope
import com.pegdesk.android.databinding.DialogPerformInspectionBinding
import kotlinx.coroutines.Dispatchers.Main
import kotlinx.coroutines.launch
import java.lang.Exception
import kotlin.collections.ArrayList


class PerformInspectionDialogFragment : BaseDialogFragment() {

    private val viewModel by lazy {
        ViewModelProvider(this).get(ConfigViewModel::class.java)
    }

    private val jobsAdapter by lazy {
        JobsAdapter(requireContext().applicationContext, ArrayList())
    }
    private val configViewModel by lazy {
        ViewModelProvider(this).get(ConfigViewModel::class.java)
    }


    private val formsAdapter by lazy {
        FormsAdapter(requireContext(), ArrayList())
    }
    var isSelect : Boolean=false


    private var selectedForm: InspectionFormItem? = null
    private var selectedAccountInfo: AccountsInfoItem? = null

    private var selectedFormOffline: InspectionFormItem? = null
    private var selectedAccountInfoOffline: AccountsInfoItem? = null
    private var offlineForm: InspectionFormItem? = null


    var formSelectedForPerform: ((InspectionFormItem, AccountsInfoItem) -> (Unit))? = null
    var latestInspectionForm: ((formName: String, inspectionFormId: String, accountId: String) -> (Unit))? =
        null

    var formSelectedForPerformOffline: ((InspectionFormItem, AccountsInfoItem) -> (Unit))? = null


    private var _binding: DialogPerformInspectionBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = DialogPerformInspectionBinding.inflate(inflater, container, false)

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
        initObservers()
        setupKeyboardHandling()
    }

    private fun setupKeyboardHandling() {
        // Set up IME options and actions for jobAutoTV
        binding.jobAutoTV.apply {
            imeOptions = EditorInfo.IME_ACTION_NEXT
            setRawInputType(InputType.TYPE_CLASS_TEXT)

            setOnEditorActionListener { _, actionId, _ ->
                when (actionId) {
                    EditorInfo.IME_ACTION_NEXT -> {
                        // Move focus to formAutoTV
                        binding.formAutoTV.requestFocus()
                        true
                    }
                    else -> false
                }
            }
        }

        // Set up IME options and actions for formAutoTV
        binding.formAutoTV.apply {
            imeOptions = EditorInfo.IME_ACTION_DONE
            setRawInputType(InputType.TYPE_CLASS_TEXT)

            setOnEditorActionListener { _, actionId, _ ->
                when (actionId) {
                    EditorInfo.IME_ACTION_DONE -> {
                        // Hide keyboard when done is pressed
                        hidingKeyboard()
                        clearFocus()
                        true
                    }
                    else -> false
                }
            }
        }
    }

     fun hidingKeyboard() {
        val inputMethodManager = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.hideSoftInputFromWindow(binding.root.windowToken, 0)
    }


    private fun initViews() {
        try {
            configViewModel.getJobs()

            binding.jobAutoTV.setAdapter(jobsAdapter)
            binding.jobAutoTV.onTextChanged {
                jobsAdapter.filter.filter(it)
                jobsAdapter.notifyDataSetChanged()


            }
            binding.jobAutoTV.setOnItemClickListener { parent, view, position, id ->
                val jobName = parent.getItemAtPosition(position).toString()
                val width: Int =
                    binding.jobAutoTV.getMeasuredWidth() - (binding.jobAutoTV.getPaddingLeft() + binding.jobAutoTV.getPaddingRight())

                val truncatedText = TextUtils.ellipsize(
                    jobName,
                    binding.jobAutoTV.getPaint(),
                    width.toFloat(),
                    TextUtils.TruncateAt.END
                ).toString()
                if (truncatedText != null && truncatedText.length > 0) {
                    binding.jobAutoTV.setText(truncatedText)
                }
                binding.progressContainer.visibility = View.VISIBLE
                selectedAccountInfo = jobsAdapter.getItemAt(position)
                selectedAccountInfoOffline = jobsAdapter.getItemAt(position)

                viewModel.fetchFormsByAccountId(selectedAccountInfo?.id ?: "")
                viewModel.fetchFormsByAccountIdOffline(selectedAccountInfoOffline?.id ?: "")

                binding.submitButton.isEnabled = false
                selectedForm = null
                binding.formAutoTV.setText("")
            }

            binding.jobAutoTV.setOnClickListener {
                binding.jobAutoTV.showDropDown()
            }
            binding.formAutoTV.setOnClickListener {
             //   hideKeyboard()
/*
                if(isSelect){
                    formAutoTV.setText("")
                    isSelect= false
                }
*/
                binding.formAutoTV.showDropDown()
            }

            binding.formAutoTV.setAdapter(formsAdapter)
            binding.formAutoTV.onTextChanged {
                formsAdapter.filter.filter(it)
            }
            binding.formAutoTV.setOnItemClickListener { parent, view, position, id ->
                isSelect =true
                selectedForm = formsAdapter.getItemAt(position)
                selectedFormOffline = formsAdapter.getItemAt(position)

                viewModel.fetchFormsByFormId(selectedFormOffline?.id ?: "")
                binding.progressContainer.visibility = View.VISIBLE

                viewModel.offlineFormLiveData.observe(viewLifecycleOwner) {
                    it?.let {
                        binding.progressContainer.visibility = View.GONE
                        for (i in it.indices) {
                            offlineForm = it[i]
                        }
                    }
                }

                if (selectedForm?.jsonMemberPrivate!!) {
                    binding.privateCB.isChecked = true
                    binding.privateCB.isEnabled = false
                }
                binding.submitButton.isEnabled = true
                binding.formAutoTV.setSelection(0)
               // formAutoTV.clearFocus()
            }

            binding.cancelButton.setOnClickListener {
                dialog?.dismiss()
            }

            binding.submitButton.setOnClickListener {
                selectedForm?.let {
                    var inspectionItem = it
                    latestInspectionForm?.invoke(
                        it.name ?: "",
                        it.id ?: "",
                        selectedAccountInfo?.id ?: ""
                    )
                    dialog?.dismiss()
                    formSelectedForPerform?.invoke(inspectionItem, selectedAccountInfo!!)
                    offlineForm?.let { offlineForm ->
                        formSelectedForPerformOffline?.invoke(
                            offlineForm,
                            selectedAccountInfoOffline!!
                        )
                    }

                }

                if (!isOnline()) {
                    offlineForm?.let {
                        formSelectedForPerformOffline?.invoke(it, selectedAccountInfoOffline!!)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    private fun initObservers() {
        viewModel.jobsLiveData.observe(viewLifecycleOwner) {
            viewLifecycleOwner.lifecycleScope.launch(Main) {
                jobsAdapter.updateList(it)
            }
        }

        viewModel.formsLiveData.observe(viewLifecycleOwner) {
            var inspectionFormItem = it
            binding.progressContainer.visibility = View.GONE
            if (isOnline()) {
                viewLifecycleOwner.lifecycleScope.launch(Main) {
                    formsAdapter.updateList(inspectionFormItem)
                    formsAdapter.notifyDataSetChanged()

                }
            }
        }

        viewModel.formsLiveDataOffline.observe(viewLifecycleOwner) {
            var inspectionFormItem = it
            binding.progressContainer.visibility = View.GONE
            if (!isOnline()) {
                viewLifecycleOwner.lifecycleScope.launch(Main) {
                    formsAdapter.updateList(inspectionFormItem)
                    formsAdapter.notifyDataSetChanged()

                }
            }
        }

        viewModel.errorMediatorLiveData.observe(viewLifecycleOwner) {
            it?.let {
                binding.progressContainer.visibility = View.GONE
                showError(it.message, ErrorMessageType.toast)

            }
        }
    }

}