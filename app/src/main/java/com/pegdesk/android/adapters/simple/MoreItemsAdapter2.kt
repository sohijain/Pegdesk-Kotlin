package com.pegdesk.android.repository.com.pegdesk.android.adapters.simple

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.adapters.simple.TAG
import com.pegdesk.android.databinding.ItemMoreitemsBinding
import com.pegdesk.android.model.response.Product
import com.pegdesk.android.model.response.ScheduleResponse
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.utils.PegLog

import kotlin.Int

class MoreItemsAdapter2(context: Context, val list: ArrayList<Product>) :
    RecyclerView.Adapter<MoreItemsAdapter2.MoreItemsViewHolder>() {
    private var moreItemCount: Int? = 0
    var count = 0
    var itemPos = 0
    var initialQty = 0

    var submitClicked: Boolean = false
    var context = context
    var qtyItems: ((HashMap<String, Any>) -> Unit)? = null
    var positionItems: ((Int) -> Unit)? = null
    var itemsAddedorNot: ((Boolean, String) -> Unit)? = null
    var inUseClicked: ((ScheduleResponse.PendingSchedule) -> Unit)? = null
    var productList: ArrayList<Product>? = null
    var itemsAdapter: SimpleItemsAdapter? = null
    var itemsRemoved: Boolean = false
    var itemsAdded: Boolean = false

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoreItemsViewHolder {
        val binding = ItemMoreitemsBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return MoreItemsViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MoreItemsViewHolder, position: Int) {
        holder.bindItem(position)
    }

    override fun getItemCount(): Int {
        return moreItemCount ?: 0

    }

    /*  fun updateItem(count: Int, itemList: ArrayList<Product>?) {
          this.moreItemCount = count
          productList =itemList
          PegLog.d("MoreItemAdapter_Product",itemList?.size.toString())
          PegLog.d("MoreItemAdapter ",productList?.size.toString())
          notifyDataSetChanged()
      }
  */

    fun updateProductList(itemList: ArrayList<Product>?) {
        itemList?.let {
            productList = itemList
            notifyDataSetChanged()
        }
    }

    fun updateItem(count: Int) {
        PegLog.d(TAG, "Addded $count")
        this.moreItemCount = count
        this.itemsAdded = true
        notifyDataSetChanged()
    }


    fun removeItem(count: Int) {
        PegLog.d(TAG, "Removed $count")

        this.moreItemCount = count
        this.itemsRemoved = true
        notifyDataSetChanged()
    }


    fun submitClicked(clicked: Boolean) {
        this.submitClicked = clicked
        notifyDataSetChanged()

    }


    inner class MoreItemsViewHolder(val binding: ItemMoreitemsBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bindItem(position: Int) {
            Log.i("Position", "$moreItemCount , $itemsAdded , $itemsRemoved , $position")
            if (position + 1 == moreItemCount && itemsAdded) {
                Log.i("Position", "Views Cleared")
                binding.qtyV.setText("0")
                binding.itemAutoTv.setText("")
                itemsAdded = false
                itemsRemoved = false
            }

            if (submitClicked) {
                if (binding.qtyV.text.toString().trim()
                        .isNullOrEmpty() && (binding.itemAutoTv.text.toString().trim()
                        .isNullOrEmpty() && binding.itemAutoTv.text.toString().equals(""))
                ) {
                    itemsAddedorNot?.invoke(false, "Please Select Items & Quantity")

                } else if (binding.itemAutoTv.text.toString()
                        .isNullOrEmpty() && binding.itemAutoTv.text.toString().equals("")
                ) {
                    itemsAddedorNot?.invoke(false, "Please Select Items")
                } else {
                    val hashMap = HashMap<String, Any>()

                    hashMap.put(
                        binding.itemAutoTv.text.toString(),
                        binding.qtyV.text.toString()
                    )
                    PegLog.d(TAG, "ItemsAdded " + hashMap)
                    positionItems?.invoke((position + 1))
                    itemsAddedorNot?.invoke(true, "")
                    qtyItems?.invoke(hashMap)
                    PegLog.d(TAG, "If last size ItemsAdded " + (position + 1))


                }
            }

            itemsAdapter = SimpleItemsAdapter(itemView.context, arrayListOf())
            binding.itemAutoTv.setAdapter(itemsAdapter)
            itemsAdapter?.updateProductList(productList)

            binding.itemAutoTv.setOnClickListener {
                binding.itemAutoTv.showDropDown()
                binding.itemAutoTv.requestFocus()
                binding.itemAutoTv.isFocusable = false
                binding.itemAutoTv.isCursorVisible = false
                binding.itemAutoTv.isFocusableInTouchMode = false
            }


            binding.itemAutoTv.onTextChanged {
                itemsAdapter?.filter?.filter(it)
            }

            try {

                binding.itemAutoTv.setOnItemClickListener { parent, view, position, id ->
                    val selectedItem = itemsAdapter!!.getItemAt(position)
                    initialQty = selectedItem.item?.initial_quantity ?: 0
                    productList?.removeAt(position)
                    itemsAdapter!!.updateProductList(productList)
                    PegLog.d(TAG, "Selected Items " + selectedItem.id)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }


            binding.addImg.setOnClickListener {

                var qtyNumb = binding.qtyV.text.toString().toInt()
                binding.qtyV.setText((++qtyNumb).toString())
                binding.qtyV.requestFocus()
                binding.qtyV.isFocusable = false
                binding.qtyV.isCursorVisible = false
                binding.qtyV.isFocusableInTouchMode = false

                /* if (!itemView.qtyV.text.toString().isNullOrEmpty() &&!itemView.qtyV.text.toString().equals(""))
                 if (itemView.qtyV.text.toString().toInt() < initialQty) {
                     var qtyNumb = itemView.qtyV.text.toString().toInt()
                     itemView.qtyV.setText((++qtyNumb).toString())
                     itemView.qtyV.requestFocus()
                     itemView.qtyV.isFocusable = false
                     itemView.qtyV.isCursorVisible = false
                     itemView.qtyV.isFocusableInTouchMode = false
                 }

                 if (itemView.qtyV.text.toString().equals("0")) {
                     Log.d("message", "my message")
                     Snackbar.make(itemView, "Items not available! Please select other Items", Snackbar.LENGTH_LONG).show();
                 } else {
                     Log.d("message", "my message2")
                 }*/

            }
            binding.subImg.setOnClickListener {
                var qtyNumb = binding.qtyV.text.toString().toInt()
                if (qtyNumb > 0) binding.qtyV.setText("" + --qtyNumb)
                    .toString() else if (qtyNumb == -1) binding.qtyV.setText("0")
                else binding.qtyV.setText("0")

                binding.qtyV.requestFocus()
                binding.qtyV.isFocusable = true
                binding.qtyV.isCursorVisible = true
                binding.qtyV.isFocusableInTouchMode = true
            }
        }


    }
}
