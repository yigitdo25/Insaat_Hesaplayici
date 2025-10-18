package com.example.insaathesaplayici

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class UnitCostAdapter(
    private val items: List<UnitCostItem>
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        const val TYPE_HEADER = 99
        const val TYPE_TEXT = 0
        const val TYPE_RADIO = 1
        const val TYPE_SPINNER = 2
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position].type) {
            InputType.HEADER -> TYPE_HEADER
            InputType.TEXT_ONLY -> TYPE_TEXT
            InputType.RADIO_GROUP -> TYPE_RADIO
            InputType.SPINNER -> TYPE_SPINNER
            else -> throw IllegalArgumentException("Unknown input type")
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_HEADER-> {
                val view = inflater.inflate(R.layout.row_header, parent,false)
                HeaderViewHolder(view)
            }
            TYPE_TEXT -> {
                val view = inflater.inflate(R.layout.row_text_input, parent, false)
                TextViewHolder(view)
            }
            TYPE_RADIO -> {
                val view = inflater.inflate(R.layout.row_radio_input, parent, false)
                RadioViewHolder(view)
            }
            TYPE_SPINNER -> {
                val view = inflater.inflate(R.layout.row_spinner_input, parent, false)
                SpinnerViewHolder(view)
            }
            else -> throw IllegalArgumentException("Unknown view type")
        }
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        when (holder) {
            is HeaderViewHolder -> holder.bind(item)
            is TextViewHolder -> holder.bind(item)
            is RadioViewHolder -> holder.bind(item)
            is SpinnerViewHolder -> holder.bind(item)
        }
    }

    class HeaderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val title: TextView = view.findViewById(R.id.header_texts)
        private val desc: TextView = view.findViewById(R.id.tv_title)
        fun bind(item: UnitCostItem) {
            title.text = item.name
            desc.text = item.options.firstOrNull() ?: ""
        }
    }

    class TextViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val label: TextView = view.findViewById(R.id.labelTextView)
        private val input: EditText = view.findViewById(R.id.inputEditText)
        fun bind(item: UnitCostItem) {
            label.text = item.name
        }
    }

    class RadioViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val label: TextView = view.findViewById(R.id.labelTextView)
        private val radioGroup: RadioGroup = view.findViewById(R.id.radioGroup)
        fun bind(item: UnitCostItem) {
            label.text = item.name
            radioGroup.removeAllViews()
            item.options?.forEach { option ->
                val radioButton = RadioButton(radioGroup.context).apply {
                    text = option
                }
                radioGroup.addView(radioButton)
            }
        }
    }

    class SpinnerViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val label: TextView = view.findViewById(R.id.labelTextView)
        private val spinner: Spinner = view.findViewById(R.id.spinner)
        fun bind(item: UnitCostItem) {
            label.text = item.name
            val adapter = ArrayAdapter(
                spinner.context,
                android.R.layout.simple_spinner_dropdown_item,
                item.options ?: emptyList()
            )
            spinner.adapter = adapter
        }
    }
}

