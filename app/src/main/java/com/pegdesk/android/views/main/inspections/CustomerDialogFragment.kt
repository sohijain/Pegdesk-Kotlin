package com.pegdesk.android.views.main.inspections

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.adapters.inspections.CustomerMultiAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.DialogCustomerBinding
import com.pegdesk.android.model.retrofit.inner.UserItem
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.views.base.BaseDialogFragment

class CustomerDialogFragment : BaseDialogFragment() {

    private val customerList: ArrayList<UserItem> by lazy{
        val customerString = arguments?.getString(PegDeskExtraIntent.USER_LIST)
        customerString?.let {
            return@lazy  JsonUtils.parseJsonToList(it)
        }
        return@lazy arrayListOf()
    }

    private val selectedList: ArrayList<UserItem> by lazy{
        val customerString = arguments?.getString(PegDeskExtraIntent.SELECTED_USER_LIST)
        customerString?.let {
            return@lazy  JsonUtils.parseJsonToList(it)
        }
        return@lazy arrayListOf()
    }

    private val customerAdapter by lazy {
        CustomerMultiAdapter(customerList,ArrayList(selectedList.filter {  it.id!=null}.map { it.id!! }))
    }

    companion object {
        fun newInstance(list: ArrayList<UserItem>, selectedlist: ArrayList<UserItem>) =
            CustomerDialogFragment().apply {
                arguments = Bundle().apply {
                    putString(PegDeskExtraIntent.USER_LIST,JsonUtils.toJson(list) )
                    putString(PegDeskExtraIntent.SELECTED_USER_LIST,JsonUtils.toJson(selectedlist) )
                }
            }
    }

    var usersSelected: ((List<UserItem>) -> (Unit))? = null


    private lateinit var binding: DialogCustomerBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DialogCustomerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
    }

    private fun initViews() {
        binding.customerRV.adapter = customerAdapter
       /* customerSV.setQueryHint("Enter Customer Name");
        customerSV.setIconified(false);
        customerSV.clearFocus();
        customerSV.setOnClickListener(){
            customerSV.setIconified(false);
        }
        customerSV.setOnFocusChangeListener { view, b ->
            if(!b){
                customerSV.setIconified(true);
               // customerSV.clearFocus();
            }
        }
        val closeButton: View? = customerSV.findViewById(androidx.appcompat.R.id.search_close_btn)
        closeButton?.setOnClickListener {
            customerSV.setIconified(false);
        }
        customerSV.setOnTouchListener { v, event ->
            customerSV.isIconified == false
        }*//*    customerSV.setOnClickListener(new OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                searchView.onActionViewExpanded();
                OR
                searchView.setIconified(false);
            }
        });

        searchView.setOnQueryTextFocusChangeListener(new View.OnFocusChangeListener()
        {
            @Override
            public void onFocusChange(View view, boolean b)
            {
                if(!b)
                {
                    if(searchView.getQuery().toString().length() < 1)
                    {
                        searchView.setIconified(true); //close the search editor and make search icon again
                        OR
                        searchView.onActionViewCollapsed();
                    }

                    searchView.clearFocus();

                }
            }
        });*/
        binding.submitButton.setOnClickListener {
            dialog?.dismiss()
            usersSelected?.invoke(customerAdapter.getSelectedList())
        }


        binding.cancelButton.setOnClickListener {
            dialog?.dismiss()
        }
       /* ivClose.setOnClickListener {
            etText.setText("")
        }*/

        binding.customerSV.setOnClickListener {
            binding.customerSV.onActionViewExpanded()
        }

        binding.customerSV.onTextChanged {
            customerAdapter.filter.filter(it)
        }
    }
}