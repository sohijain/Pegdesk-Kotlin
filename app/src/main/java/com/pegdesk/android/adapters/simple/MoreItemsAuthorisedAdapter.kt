package com.pegdesk.android.repository.com.pegdesk.android.adapters.simple

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.adapters.simple.TAG
import com.pegdesk.android.databinding.ItemMoreitemsAuthorisedBinding
import com.pegdesk.android.model.response.Product
import com.pegdesk.android.utils.PegLog


class MoreItemsAuthorisedAdapter(context: Context, val list: ArrayList<Product>) :
    RecyclerView.Adapter<MoreItemsAuthorisedAdapter.MoreItemsAuthorisedViewHolder>() {
    private var moreItemCount: Int? = 0
    var initialQty = 0

    var authorisedItemsAddedorNot: ((Boolean, String) -> Unit)? = null

    var productList: ArrayList<Product>? = null
    var itemsAdapter: SimpleItemsAdapter? = null
    var itemsRemoved: Boolean = false
    var submitClicked: Boolean = false
    var qtyAuthorisedItems: ((HashMap<String, Any>) -> Unit)? = null
    var additionalQtyCount = 0
    var itemsAdded: Boolean = false
    var returnItems:Boolean =false
    var positionItems :((Int)->Unit)?=null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoreItemsAuthorisedViewHolder {
        val binding = ItemMoreitemsAuthorisedBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MoreItemsAuthorisedViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return moreItemCount ?: 0
    }

    override fun onBindViewHolder(holder: MoreItemsAuthorisedViewHolder, position: Int) {
        holder.bindItem(position)

    }


    fun updateItem(count: Int) {
        this.moreItemCount = count
        this.itemsAdded = true

    }


    fun removeItem(count: Int) {
        this.moreItemCount = count
        this.itemsRemoved = true

    }

    fun submitClicked(clicked: Boolean) {
        this.submitClicked = clicked

    }


    inner class MoreItemsAuthorisedViewHolder(private val binding: ItemMoreitemsAuthorisedBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bindItem(position: Int) {

            Log.i("Position", "$moreItemCount, $itemsRemoved, $position")
            if (position + 1 == moreItemCount && itemsAdded) {
                Log.i("Position", "Views Cleared")
                binding.additionalQtyV.setText("0")
                binding.additionalItemTV.setText("")
                itemsRemoved = false
                itemsAdded = false
            }

            if (submitClicked) {
                PegLog.d(TAG,"Submit Clicked "+submitClicked)
                if (binding.additionalItemTV.text.toString().trim()
                        .isNullOrEmpty() && binding.additionalQtyV.text.toString().equals("0")
                ) {
                    authorisedItemsAddedorNot?.invoke(false, "Please Select Items & Quantity")

                } else if (binding.additionalItemTV.text.toString()
                        .isNullOrEmpty() && binding.additionalItemTV.text.toString().equals("")
                ) {
                    authorisedItemsAddedorNot?.invoke(false, "Please Select Items")
                } else if (binding.additionalQtyV.text.toString().equals("0")
                ) {
                    authorisedItemsAddedorNot?.invoke(false, "Please Select Quantity")


                } else if (binding.radioGroup.checkedRadioButtonId == -1) {
                    authorisedItemsAddedorNot?.invoke(false, "Please select  authorization of the product")

                } else {
                    val hashMap = HashMap<String, Any>()

                    hashMap.put(
                        "Authorised Is Checked or Not",
                        binding.authorisedYesButton.isChecked
                    )
                    hashMap.put("AdditionalItem", binding.additionalItemTV.text.toString())
                    hashMap.put("Additional Qty", binding.additionalQtyV.text.toString())
                    positionItems?.invoke((position+1))

                    authorisedItemsAddedorNot?.invoke(true, "")
                    qtyAuthorisedItems?.invoke(hashMap)


                }
            }
            binding.addQuantity.setOnClickListener {
                //itemView.additionalQtyV.setText((++additionalQtyCount).toString())

                //   if (itemView.additionalQtyV.text.toString().toInt() < initialQty) {
                var qtyNumb = binding.additionalQtyV.text.toString().toInt()
                binding.additionalQtyV.setText((++qtyNumb).toString())
                binding.additionalQtyV.requestFocus()
                binding.additionalQtyV.isFocusable = false
                binding.additionalQtyV.isCursorVisible = false
                binding.additionalQtyV.isFocusableInTouchMode = false
                //   }

            }
//            itemView.subQuantity.setOnClickListener {
//                itemView.additionalQtyV.setText((--additionalQtyCount).toString())
//            }

            binding.subQuantity.setOnClickListener {
                var qtyNumb = binding.additionalQtyV.text.toString().toInt()
                if (qtyNumb>0) binding.additionalQtyV.setText(""+--qtyNumb).toString() else if (qtyNumb==-1) binding.additionalQtyV.setText("0")
                else binding.additionalQtyV.setText("0")

                binding.additionalQtyV.requestFocus()
                binding.additionalQtyV.isFocusable = true
                binding.additionalQtyV.isCursorVisible = true
                binding.additionalQtyV.isFocusableInTouchMode = true
            }

        }

    }
}


