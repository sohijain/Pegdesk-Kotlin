package com.pegdesk.android.repository.com.pegdesk.android.adapters.simple

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import com.pegdesk.android.R
import com.pegdesk.android.repository.com.pegdesk.android.enums.IsEmergencyType
import com.pegdesk.android.repository.com.pegdesk.android.enums.ShiftType

class ShiftStatusAdapter(context:Context, private  val list:List<ShiftType> = ShiftType.values().asList().filter { !it.title.isEmpty() }): ArrayAdapter<ShiftType>(context,
    R.layout.item_black_textview,list) {


    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        return getCustomDropView(position, convertView, parent);
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        /*if (position == 0) {
            return initialSelection(false);
        }*/
        return getCustomView(position, convertView, parent);
    }

    override fun getCount(): Int {
        return super.getCount()
    }

    private fun getCustomView(pos:Int, convertView: View?, parent:ViewGroup):View {
        // Distinguish "real" spinner items (that can be reused) from initial selection item
        val row = if(convertView != null && !(convertView is TextView))
            convertView else
            LayoutInflater.from(getContext()).inflate(R.layout.item_primary_textview, parent, false);

        val textView = row.findViewById(R.id.itemTV) as TextView

        val position = pos

        if (position == getCount()) {
            // Set the hint text color gray
           // textView.setText("dgdfg")
            textView.setTextColor(Color.GRAY);
        } else {
            textView.setTextColor(Color.BLACK);
        }

        val item  = getItem(position)!!;

        textView.text = capitalizeString(item.title)
        return row;
    }



    private fun getCustomDropView(pos:Int, convertView: View?, parent:ViewGroup):View {
        // Distinguish "real" spinner items (that can be reused) from initial selection item
        val row = if(convertView != null && !(convertView is TextView))
            convertView else
            LayoutInflater.from(getContext()).inflate(R.layout.item_black_textview, parent, false);

        val textView = row.findViewById(R.id.itemTV) as TextView

        val position = pos
        val item  = getItem(position)!!;

        textView.text = capitalizeString(item.title)
        return row;
    }

    fun getThisItemPosition(it: String): Int {
        return list.indexOf(ShiftType.from(it))
    }

    fun capitalizeString(str: String): String {
        var retStr = str
        try { // We can face index out of bound exception if the string is null
            retStr = str.substring(0, 1).toUpperCase() + str.substring(1)
        } catch (e: Exception) {
        }
        return retStr
    }
}