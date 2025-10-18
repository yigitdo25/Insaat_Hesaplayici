package com.example.insaathesaplayici

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class HistoryAdapter(
    private val context: Context,
    private val groups: MutableList<CalculationGroup>
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        const val VIEW_TYPE_GROUP = 0
        const val VIEW_TYPE_CHILD = 1
    }

    private val displayList = mutableListOf<Any>()

    init {
        updateDisplayList()
    }

    private fun updateDisplayList() {
        displayList.clear()
        groups.forEach { group ->
            displayList.add(group)
            if (group.isExpanded) {
                displayList.addAll(group.calculations)
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return when (displayList[position]) {
            is CalculationGroup -> VIEW_TYPE_GROUP
            is CalculationItem -> VIEW_TYPE_CHILD
            else -> throw IllegalArgumentException("Unknown type")
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            VIEW_TYPE_GROUP -> {
                val view = inflater.inflate(R.layout.item_group, parent, false)
                GroupViewHolder(view)
            }
            VIEW_TYPE_CHILD -> {
                val view = inflater.inflate(R.layout.item_child, parent, false)
                ChildViewHolder(view)
            }
            else -> throw IllegalArgumentException("Invalid view type")
        }
    }

    override fun getItemCount(): Int = displayList.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        Log.d("HistoryAdapter", "Adapter pozisyon: $position - ${displayList[position]}")
        when (holder) {
            is GroupViewHolder -> holder.bind(displayList[position] as CalculationGroup)
            is ChildViewHolder -> holder.bind(displayList[position] as CalculationItem)
        }
    }

    inner class GroupViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val title: TextView = itemView.findViewById(R.id.groupTitle)
        private val expandIcon: ImageView = itemView.findViewById(R.id.expandIcon)

        fun bind(group: CalculationGroup) {
            title.text = group.groupName
            expandIcon.rotation = if (group.isExpanded) 180f else 0f

            itemView.setOnClickListener {
                group.isExpanded = !group.isExpanded
                updateDisplayList()
                notifyDataSetChanged()
            }
        }
    }

    inner class ChildViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val processName: TextView = itemView.findViewById(R.id.processName)
        private val tableLayout: TableLayout = itemView.findViewById(R.id.childTable)
        private val checkbox: CheckBox = itemView.findViewById(R.id.checkbox_select)

        fun bind(item: CalculationItem) {
            processName.text = item.processName

            checkbox.setOnCheckedChangeListener(null)
            checkbox.isChecked = item.isSelected
            checkbox.setOnCheckedChangeListener { _, isChecked ->
                item.isSelected = isChecked
            }

            tableLayout.removeAllViews()

            val headerRow = TableRow(itemView.context)
            listOf("Malzeme", "Miktar", "Birim").forEach { header ->
                val headerCell = TextView(itemView.context)
                headerCell.text = header
                headerCell.setPadding(8, 8, 8, 8)
                headerRow.addView(headerCell)
            }
            tableLayout.addView(headerRow)

            item.results.forEach { (material, amount, unit) ->
                val row = TableRow(itemView.context)

                val materialView = TextView(itemView.context)
                materialView.text = material
                materialView.setPadding(8, 8, 8, 8)

                val amountView = TextView(itemView.context)
                amountView.text = amount.toString()
                amountView.setPadding(8, 8, 8, 8)

                val unitView = TextView(itemView.context)
                unitView.text = unit
                unitView.setPadding(8, 8, 8, 8)

                row.addView(materialView)
                row.addView(amountView)
                row.addView(unitView)

                tableLayout.addView(row)
            }
        }
    }

    fun refresh() {
        updateDisplayList()
        notifyDataSetChanged()
    }

    fun deleteAllItems() {
        val sharedPreferences = context.getSharedPreferences("SavedCalculations", Context.MODE_PRIVATE)
        sharedPreferences.edit().clear().apply()

        groups.clear()
        updateDisplayList()
        notifyDataSetChanged()
    }

    fun deleteSelectedItems() {
        val sharedPreferences = context.getSharedPreferences("SavedCalculations", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()

        val groupIterator = groups.iterator()
        while (groupIterator.hasNext()) {
            val group = groupIterator.next()

            val remainingItems = group.calculations.filterNot { it.isSelected }

            if (remainingItems.isEmpty()) {
                editor.remove(group.groupName)
                groupIterator.remove()
            } else {
                val resultString = remainingItems.joinToString(";") { calculation ->
                    val resultPart = calculation.results.joinToString(";") { (mat, amt, unit) ->
                        "$mat,$amt,$unit"
                    }
                    "${calculation.processName}|$resultPart"
                }
                editor.putString(group.groupName, resultString)
                // Güncelleme: mevcut group's calculation list'ini değiştir
                group.calculations.toMutableList().clear()
                group.calculations.toMutableList().addAll(remainingItems)
            }
        }

        editor.apply()
        updateDisplayList()
        notifyDataSetChanged()
    }
}
