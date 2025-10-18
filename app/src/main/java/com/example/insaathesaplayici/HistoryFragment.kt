package com.example.insaathesaplayici

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HistoryFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var historyAdapter: HistoryAdapter
    private val savedCalculations = mutableListOf<CalculationGroup>()
    private lateinit var deleteButton: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_history, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.historyRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        deleteButton = view.findViewById(R.id.button_delete)

        historyAdapter = HistoryAdapter(requireContext(), savedCalculations)
        recyclerView.adapter = historyAdapter

        loadSavedCalculations()

        deleteButton.setOnClickListener {
            val anySelected = savedCalculations.any { group ->
                group.calculations.any { it.isSelected }
            }

            if (!anySelected) {
                Toast.makeText(requireContext(), "Silmek için lütfen seçim yapın.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            historyAdapter.deleteSelectedItems()
            Toast.makeText(requireContext(), "Seçilen hesaplamalar silindi.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadSavedCalculations() {
        val sharedPreferences = requireActivity().getSharedPreferences("SavedCalculations", Context.MODE_PRIVATE)
        val allEntries = sharedPreferences.all

        savedCalculations.clear()

        for ((key, value) in allEntries) {
            val splitValue = (value as String).split("|")
            val processName = splitValue[0]
            val resultsPart = splitValue.getOrNull(1) ?: ""

            val resultList = resultsPart.split(";").mapNotNull { resultEntry ->
                val parts = resultEntry.split(",")
                if (parts.size == 3) {
                    val material = parts[0]
                    val amount = parts[1].toDoubleOrNull() ?: 0.0
                    val unit = parts[2]
                    Triple(material, amount, unit)
                } else {
                    null
                }
            }

            val calculationItem = CalculationItem(processName, resultList)
            val calculationGroup = CalculationGroup(key, mutableListOf(calculationItem))

            savedCalculations.add(calculationGroup)
            Log.d("HistoryFragment", "Yüklenen Kayıtlar: $savedCalculations")
        }

        historyAdapter.refresh()
    }
}
