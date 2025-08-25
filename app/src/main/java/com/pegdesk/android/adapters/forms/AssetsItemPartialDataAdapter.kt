package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.app.DatePickerDialog
import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.databinding.AddMoreAssetBinding
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateAssets
import java.util.*
import kotlin.collections.ArrayList

class AssetsItemPartialDataAdapter(
    val context: Context,
    private val list: ArrayList<CreateAssets>) : RecyclerView.Adapter<AssetsItemPartialDataAdapter.ViewHolder>() {

    var onDeleteClicked : ((Int) -> (Unit))? = null
    var onInTimeClicked: ((Int) -> (Unit))? = null
    var onOutTimeClicked: ((Int) -> (Unit))? = null
    private lateinit var autoCompleteAdapter: ArrayAdapter<String>
    private lateinit var packagedAdapter: ArrayAdapter<String>
    private var availableQuantity = 0

    private val packagedDummyData =
        arrayOf("Carton", "Case", "Each")

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = AddMoreAssetBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }


    override fun onBindViewHolder(holder: AssetsItemPartialDataAdapter.ViewHolder, position: Int) {
        holder.bind(position)
      // holder.onlyUpdateTextViews(position)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int, payloads: MutableList<Any>) {
            super.onBindViewHolder(holder, position, payloads)
    }

    override fun getItemCount(): Int {
        return list.size
    }


    inner class ViewHolder(private val binding: AddMoreAssetBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(position: Int) {
            binding.etAssetName.addTextChangedListener{
                list.get(position).name = it?.toString()
            }
            binding.etSerialNumber.addTextChangedListener{
                list.get(position).serialNumber = it?.toString()
            }
            binding.etQuantity.addTextChangedListener{
                if(!it.isNullOrEmpty())
                list.get(position).initialQuantity = it?.toString()!!.toInt()
            }
            binding.etManufacturer.addTextChangedListener{
                list.get(position).manufacture = it?.toString()
            }
            binding.etSuppliers.addTextChangedListener{
                list.get(position).supplier = it?.toString()
            }
            binding.etInitialCost.addTextChangedListener{
                if(!it.isNullOrEmpty())
                list.get(position).initialCost = it?.toString()!!.toDouble()
            }
            binding.etFacility.addTextChangedListener{
                list.get(position).facility = it?.toString()
            }
            binding.etLocation.addTextChangedListener{
                list.get(position).location = it?.toString()
            }
            binding.etLifeExpectancy.addTextChangedListener{
                list.get(position).lifeExpectancy = it?.toString()
            }
            binding.etCostAtReplacement.addTextChangedListener{
                if(!it.isNullOrEmpty())
                list.get(position).costAtReplacement = it?.toString()!!.toDouble()
            }
            binding.etManufacturerSerialNumber.addTextChangedListener{
                list.get(position).manufacturerSerialNumber = it?.toString()
            }

            binding.etNextServiceDate.setOnClickListener {
                val calendar = Calendar.getInstance()
                val datePicker = DatePickerDialog(
                    itemView.context,
                    { _, year, month, dayOfMonth ->
                        // Update the date in your arrTrainingLog and refresh the adapter
                        val selectedDate = String.format("%02d-%02d-%d", month + 1, dayOfMonth, year)
                        binding.etNextServiceDate.setText(selectedDate)
                        list.get(position).expirationDate = selectedDate
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                )

                // Set a minimum date to restrict past dates
                val currentDate = Calendar.getInstance()
                datePicker.datePicker.minDate = currentDate.timeInMillis
                datePicker.show()
            }
            binding.etPurchaseDate.setOnClickListener {
                val calendar = Calendar.getInstance()
                val datePicker = DatePickerDialog(
                    itemView.context,
                    { _, year, month, dayOfMonth ->
                        // Update the date in your arrTrainingLog and refresh the adapter
                        val selectedDate = String.format("%02d-%02d-%d", month + 1, dayOfMonth, year)
                        binding.etPurchaseDate.setText(selectedDate)
                        list.get(position).purchaseDate = selectedDate
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                )

                // Set a minimum date to restrict past dates
                val currentDate = Calendar.getInstance()
                datePicker.datePicker.minDate = currentDate.timeInMillis
                datePicker.show()
            }
            binding.etSalvageDate.setOnClickListener {
                val calendar = Calendar.getInstance()
                val datePicker = DatePickerDialog(
                    itemView.context,
                    { _, year, month, dayOfMonth ->
                        // Update the date in your arrTrainingLog and refresh the adapter
                        val selectedDate = String.format("%02d-%02d-%d", month + 1, dayOfMonth, year)
                        binding.etSalvageDate.setText(selectedDate)
                        list.get(position).salvageDate = selectedDate
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                )

                // Set a minimum date to restrict past dates
                val currentDate = Calendar.getInstance()
                datePicker.datePicker.minDate = currentDate.timeInMillis
                datePicker.show()
            }

/*
            setTextWithWatcher(itemView.quantityEt) {
                if(it.equals("")){
                    list[position].quantity= null
                }
                else{
                    list[position].quantity= it.toInt()
                }
               // list[position].quantity = itemView.quantityEt.toString().toInt()
            }
*/


/*
            itemView.itemDescriptionEt.addTextChangedListener{
                list.get(position).description = it?.toString()
            }
*/


            list.get(position).let {
                binding.deleteAsset.visibility = if(it.showDelete ) View.VISIBLE else View.GONE

/*                val adapter = LogbookCheckboxItemAdapter(null, it.lineItemsList,true, object: LogbookCheckboxItemAdapter.OnItemCLick{
                    override fun onCheckboxCheck(
                        teamCheckListData: CreateRestroomLineItemRequestData?,
                        pos: Int,
                        isCheck: Boolean
                    ) {
                    }

                } )

                itemView.rvCheckBoxes.adapter = adapter*/

            }

            binding.deleteAsset.setOnClickListener {
                onDeleteClicked?.invoke(position)
            }

          /*  itemView.etInTime.setOnClickListener{
                onInTimeClicked?.invoke(position)
            }
            itemView.etOutTime.setOnClickListener{
                onOutTimeClicked?.invoke(position)

            }*/

        }


    }
    private fun setTextWithWatcher(
        editText: EditText,
        afterTextChanged: (String) -> Unit
    ) {
        editText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                val inputQuantity = s?.toString()?.toIntOrNull() ?: 0
                // Check if the input quantity is greater than the available quantity
                if (availableQuantity < inputQuantity) {
                    // If it's greater, set the quantity EditText to the available quantity
                    editText.setText(availableQuantity.toString())
                }
                afterTextChanged(editText.text.toString())
            }

            // ... other methods ...
        })
    }

}