package com.pegdesk.android.repository.com.pegdesk.android.adapters.simple

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import com.pegdesk.android.R
import com.pegdesk.android.enums.PriorityOption

class SpinnerWithUnselectedAdapter (context: Context,
                                    private val list: List<String>
) : ArrayAdapter<String>(context,R.layout.item_disabled_spinner_item, list){


    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        if (position == 0) {
            return initialSelection(true);
        }
        return getCustomView(position, convertView, parent);
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        if (position == 0) {
            return initialSelection(false);
        }
        return getCustomView(position, convertView, parent);
    }


    override fun getCount(): Int {
        return super.getCount() + 1  // Adjust for initial selection item
    }

    private fun initialSelection(dropdown: Boolean): View {
        val view = TextView(getContext());
        view.setText("Select");
        val spacing = getContext().getResources().getDimensionPixelSize(R.dimen.spacing_smaller);
        view.setPadding(0, spacing, 0, spacing);

        if (dropdown) { // Hidden when the dropdown is opened
            view.setHeight(0);
        }


        return view;
    }

    private fun getCustomView(pos: Int, convertView: View?, parent: ViewGroup): View {
        // Distinguish "real" spinner items (that can be reused) from initial selection item
        val row = if (convertView != null && !(convertView is TextView))
            convertView else
            LayoutInflater.from(getContext()).inflate(R.layout.item_disabled_spinner_item, parent, false);

        val textView = row.findViewById(android.R.id.text1) as TextView

        val position = pos - 1; // Adjust for initial selection item
        val item = getItem(position)!!;

        textView.text = item
        return row;
    }

    fun getItemAtPosition(pos: Int): String? {
        val position = pos - 1
        if (position > -1 && position < list.size)
            return list.get(pos - 1)
        else
            return null
    }

    fun getThisItemPosition(it: String): Int {
        return list.indexOf(it) + 1
    }

    fun getThisItemApproxPosition(it: String) : Int {
        return list.indexOf(it.replace(".","").trim()) + 1
    }



}