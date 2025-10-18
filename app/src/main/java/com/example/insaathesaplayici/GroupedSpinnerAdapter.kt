package com.example.insaathesaplayici

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView

class GroupedSpinnerAdapter(
    context: Context,
    private val items: List<SpinnerItem>
) : ArrayAdapter<SpinnerItem>(context, android.R.layout.simple_spinner_item, items) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val item = items[position]
        val label = TextView(context)
        label.setPadding(16, 16, 16, 16)

        label.text = when (item) {
            is SpinnerItem.GroupHeader -> "⚫ ${item.title}" // Seçilemez ama gösterilir
            is SpinnerItem.OptionItem -> item.name
        }

        return label
    }

    override fun isEnabled(position: Int): Boolean {
        // Grup başlıkları seçilemesin:
        return items[position] is SpinnerItem.OptionItem
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        val item = items[position]
        val view = LayoutInflater.from(context)
            .inflate(android.R.layout.simple_spinner_dropdown_item, parent, false) as TextView

        view.text = when (item) {
            is SpinnerItem.GroupHeader -> item.title
            is SpinnerItem.OptionItem -> "  ${item.name}"
        }

        if (item is SpinnerItem.GroupHeader) {
            view.setTypeface(null, Typeface.BOLD)
            view.setTextColor(Color.GRAY)
        }

        return view
    }
}