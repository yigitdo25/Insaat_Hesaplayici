package com.example.insaathesaplayici

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.edit


/**
 * A simple [Fragment] subclass.
 * Use the [HomeFragment.newInstance] factory method to
 * create an instance of this fragment.
 */

class HomeFragment : Fragment() {
    private lateinit var tableLayout: TableLayout
    private lateinit var hesaplaButton: Button
    private lateinit var editTextM2: EditText
    private lateinit var processSpinner: Spinner
    private lateinit var groupSpinner: Spinner
    private lateinit var kaydetbutton : Button
    private var lastResults: List<Triple<String,Double,String>> = emptyList()
    private val savedCalculations = mutableListOf<SavedCalculation>()


    private val processMap = mapOf(
        "Çatı İmalatı" to listOf("Çatı Kereste Yapımı", "Çatı Kiremit Yapımı"),
        "Duvar İmalatı" to listOf("10 cm Priket Duvar Yapımı", "13.5 cm Priket Duvar Yapımı","20 cm Priket Duvar Yapımı","8.5 cm Tuğla Duvar Yapımı","13.5 cm Tuğla Duvar Yapımı"),
        "Sıva İmalatı" to listOf("İç Duvarlara Kaba Sıva Yapımı", "İç Cephe Kaba+İnce Sıva Yapımı","Dış Cephe Kaba+İnce Sıva Yapımı","Dış Cephe Mantolama Sıvası Yapımı","Dış  Cephe Sıva Ve Dekoratif Sıva Yapımı","Tuğla Duvar Ve Tavan Alçı Sıva Yapımı"),
        "Şap İmalatı" to listOf("Daire Zemininde Şap Yapımı", "Bodrum Zemininde Şap Yapımı"),
        "Fayans İmalatı" to listOf("30×90 Ebatında Duvar Fayansı Yapımı"),
        "Seramik İmalatı" to listOf("45×45 Ebatında Zemin Seramiği Yapımı","60×120 Ebatında Zemin Seramiği Yapımı","60.5×60.5 Ebatında Zemin Seramiği Yapımı"),
        "Kültür Taşı İmalatı" to listOf("Dış Cephe Kültür Taşı Kaplaması Yapımı"),
        "Boya İmalatı" to listOf("İç Cephe Boya Yapımı", "Dış Cephe Boya Yapımı","Tavan Boyası Yapımı","Dış Cephede Tavan Boyası Yapımı")
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val unitSpinner: Spinner = view.findViewById(R.id.unit_spinner)
        val units = listOf("m", "m²", "m³", "ton", "adet")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, units)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        unitSpinner.adapter = adapter

        groupSpinner = view.findViewById(R.id.main_spinner)
        processSpinner = view.findViewById(R.id.sub_spinner)
        kaydetbutton = view.findViewById(R.id.kaydet_button)

        kaydetbutton.setOnClickListener{
            if(lastResults.isEmpty()){
                Toast.makeText(requireContext(),"Kaydedilecek bir hesaplama yok!",Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            // Kullanıcıdan isim isteme
            val input = EditText(requireContext())
            val dialog = AlertDialog.Builder(requireContext())
                .setTitle("Kaydet")
                .setMessage("Bu hesaplamaya bir isim verin:")
                .setView(input)
                .setPositiveButton("Kaydet") {_,_ ->
                    val name = input.text.toString()
                    if(name.isNotEmpty()){
                        val selectedProcessName = processSpinner.selectedItem?.toString() ?: ""
                        val savedCalculation = SavedCalculation(name, selectedProcessName, lastResults)

                        saveCalculation(savedCalculation)

                        Toast.makeText(requireContext(), "Hesaplama kaydedildi.", Toast.LENGTH_SHORT).show()
                    }else{
                        Toast.makeText(requireContext(), "Lütfen hesaplamanıza isim verin!", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("İptal",null)
                .create()

            dialog.show()
        }


        val groupList = listOf("İmalat Özelliği Seçiniz") + processMap.keys.toList()
        val emptyProcessList = listOf("İşlem Seçiniz")
        val groupAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, groupList)
        groupAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        groupSpinner.adapter = groupAdapter

        groupSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedGroup = groupList[position]

                val processList = if (selectedGroup == "İmalat Özelliğini Seçiniz") {
                    emptyProcessList
                } else {
                    listOf("İşlem Seçiniz") + (processMap[selectedGroup] ?: emptyList())
                }

                //val processList = processMap[selectedGroup] ?: emptyList()
                val processAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, processList)
                processAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                processSpinner.adapter = processAdapter
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        tableLayout = view.findViewById(R.id.table_results)
        hesaplaButton = view.findViewById(R.id.hesapla_button)
        editTextM2 = view.findViewById(R.id.editTextArea)



        hesaplaButton.setOnClickListener {
            val m2Text = editTextM2.text.toString()
            val selectedItem = processSpinner.selectedItem
            val selectedUnit = unitSpinner.selectedItem.toString()


            val selectedProcessName = selectedItem.toString()

           // val selectedGroup = getGroupForProcess(selectedProcessName)

            fun checkRequiredUnitForGroup(processName: String, selectedUnit: String): Boolean {
                val groupUnitMap = mapOf(
                    "Çatı İmalatı" to "m²",
                    "Duvar İmalatı" to "m²",
                    "Sıva İmalatı" to "m²",
                    "Şap İmalatı" to "m²",
                    "Fayans İmalatı" to "m²",
                    "Seramik İmalatı" to "m²",
                    "Kültür Taşı İmalatı" to "m²"
                    // gerekirse başka gruplar da buraya eklenebilir
                )

                val selectedGroup = getGroupForProcess(processName)
                val requiredUnit = groupUnitMap[selectedGroup]

                if (requiredUnit != null && selectedUnit != requiredUnit) {
                    Toast.makeText(
                        requireContext(),
                        "$selectedGroup için birim $requiredUnit olmalıdır!",
                        Toast.LENGTH_LONG
                    ).show()
                    return false
                }
                return true
            }

            if (!checkRequiredUnitForGroup(selectedProcessName, selectedUnit)) {
                return@setOnClickListener
            }

            val selectedGroup = groupSpinner.selectedItem.toString()
            if (selectedGroup == "İmalat Özelliği Seçiniz") {
                Toast.makeText(requireContext(), "Lütfen bir imalat seçiniz!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val selectedProcessname = processSpinner.selectedItem?.toString() ?: ""
            if (selectedProcessname == "İşlem Seçiniz" || selectedProcessName.isEmpty()) {
                Toast.makeText(requireContext(), "Lütfen bir işlem seçiniz!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }


            val m2 = m2Text.toDoubleOrNull()
            if (m2 == null || m2 <= 0.0) {
                Toast.makeText(requireContext(), "Geçerli m² değeri giriniz!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            tableLayout.removeAllViews()

            val materials = getMaterialsForSelectedItem(selectedProcessName)
            val results = calculateRequirements(m2, materials)

            lastResults = results

            addTableRow("Malzeme", "Miktar", "Birim")

            results.forEach { (name, amount, unit) ->
                addTableRow(name, amount.toString(), unit)
            }
        }
    }

    private fun saveCalculation(savedCalculation: SavedCalculation) {
        val sharedPreferences = requireActivity().getSharedPreferences("SavedCalculations",
            Context.MODE_PRIVATE)

        sharedPreferences.edit() {
            val resultString =
                savedCalculation.results.joinToString(";") { "${it.first},${it.second},${it.third}" }
            putString(savedCalculation.name, "${savedCalculation.processName}|$resultString")
        }
        Log.d("SharedPreferences", sharedPreferences.all.toString())
    }


    private fun getMaterialsForSelectedItem(selectedItem: String): List<MaterialRequirement> {

        return when (selectedItem) {

            "Çatı Kereste Yapımı" -> listOf(
                MaterialRequirement(
                    name = "Kaplama Tahtası Malzemesi(2 cm)",
                    unit = "m³",
                    formula = {  sqm -> 1.0 * 0.02 * sqm }
                ),
                MaterialRequirement(
                    name = "Kereste Malzemesi(5×10)",
                    unit = "adet",
                    formula = { sqm -> 1 * sqm }
                ),
                MaterialRequirement(
                    name = "Kereste Malzemesi(10×10) Ve Dikme",
                    unit = "adet",
                    formula = { sqm -> 0.3 * sqm}
                )
            )

            "Çatı Kiremit Yapımı" -> listOf(
                MaterialRequirement(
                    name = "Çatı Kiremit Malzemesi(Beton Kiremit)",
                    unit = "adet",
                    formula = {  sqm -> 9.5 * sqm }
                ),
                MaterialRequirement(
                    name = "Çatı Mahyası(Mahya Metrajı 64 m)",
                    unit = "adet",
                    formula = { sqm -> 1 / 1.59 * sqm }
                ),
                MaterialRequirement(
                    name = "Çatı Mahya Sonlama -üçyol-Havalandırma",
                    unit = "adet",
                    formula = { sqm -> 1.0 / 19.0 * sqm}
                ),
                MaterialRequirement(
                    name = "Çatı Mahyası Bandajı(Mahya Metrajı 64 m)",
                    unit = "m",
                    formula = { sqm -> 1 / 4.4 * sqm}
                ),
                MaterialRequirement(
                    name = "Çatı Mahyası Kancası(Mahya Metrajı 64 m)",
                    unit = "adet",
                    formula = { sqm -> 1 / 1.73 * sqm}
                ),
                MaterialRequirement(
                    name = "Kiremit Altı",
                    unit = "adet",
                    formula = { sqm -> 1.0 / 11.0 * sqm}
                ),
                MaterialRequirement(
                    name = "Çıta Malzemesi(3/5)",
                    unit = "m³",
                    formula = { sqm -> (0.03 * 0.05 * 3) * 1.3 * sqm}
                )
            )

            "10 cm Priket Duvar Yapımı" -> listOf(
                MaterialRequirement(
                    name = "Elenmiş Kum",
                    unit = "ton",
                    formula = {  sqm -> 1*1.8*(0.015) * sqm }
                ),
                MaterialRequirement(
                    name = "Çimento",
                    unit = "adet",
                    formula = { sqm ->(0.25 * 1000 / 50) * 0.01 * sqm }
                ),
                MaterialRequirement(
                    name = "Kireç",
                    unit = "adet",
                    formula = { sqm -> (0.076 * 1000 / 35) * 0.015 * sqm}
                ),
                MaterialRequirement(
                    name = "Bims Priket 10 cm",
                    unit = "adet",
                    formula = { sqm -> 12.5 * sqm }
                )
            )

            "13.5 cm Priket Duvar Yapımı" -> listOf(
                MaterialRequirement(
                    "Elenmiş Kum",
                    "ton",
                    formula = { sqm -> 1*1.8*(0.017) * sqm }
                ),
                MaterialRequirement(
                    "Çimento",
                    "adet",
                    formula = { sqm -> (0.25 * 1000 / 50) * 0.016 * sqm }
                ),
                MaterialRequirement(
                    "Kireç",
                    "adet",
                    formula = { sqm -> (0.076 * 1000 / 35) * 0.019 * sqm }
                ),
                MaterialRequirement(
                    "Bims Priket 20 cm",
                    "adet",
                    formula = { sqm -> 12.5 * sqm }
                )
            )

            "20 cm Priket Duvar Yapımı" -> listOf(
                MaterialRequirement(
                    "Kırma Taş Duvar Kumu",
                    "ton",
                    formula = { sqm -> 1 * 1.8 * 0.0235 * sqm }
                ),
                MaterialRequirement(
                     "Çimento",
                     "adet",
                    formula = { sqm -> (0.25 * 1000 / 50) * 0.0225 * sqm }
                ),
                MaterialRequirement(
                    "Kireç",
                    "adet",
                    formula = { sqm -> (0.076 * 1000 / 35) * 0.024 * sqm }
                ),
                MaterialRequirement(
                    "Bims Priket 20 cm",
                    "adet",
                    formula = { sqm -> 12.5 * sqm }
                )
            )

            "8.5 cm Tuğla Duvar Yapımı" -> listOf(
                MaterialRequirement(
                    "Elenmiş Kum",
                    "ton",
                    formula = { sqm -> 1 * 1.8 * 0.01 * sqm }
                ),
                MaterialRequirement(
                    "Çimento",
                    "adet",
                    formula = { sqm -> (0.25 * 1000 / 50) * 0.01 * sqm }
                ),
                MaterialRequirement(
                    "Kireç",
                    "adet",
                    formula = { sqm -> (0.076 * 1000 / 35) * 0.017 * sqm }
                ),
                MaterialRequirement(
                    "Tuğla 8.5 cm",
                    "adet",
                    formula = { sqm -> 26 * sqm }
                )
            )

            "13.5 cm Tuğla Duvar Yapımı" -> listOf(
                MaterialRequirement(
                    "Elenmiş Kum",
                    "ton",
                    formula = { sqm -> 1 * 1.8 * 0.016 * sqm }
                ),
                MaterialRequirement(
                    "Çimento",
                    "adet",
                    formula = { sqm -> (0.25 * 1000 / 50) * 0.016 * sqm }
                ),
                MaterialRequirement(
                    "Kireç",
                    "adet",
                    formula = { sqm -> (0.076 * 1000 / 35) * 0.016 * sqm }
                ),
                MaterialRequirement(
                    "Tuğla 8.5 cm",
                    "adet",
                    formula = { sqm -> 26 * sqm }
                )
            )

            "İç Duvarlara Kaba Sıva Yapımı" -> listOf(
                MaterialRequirement(
                    name = "Elenmiş Kum",
                    unit = "ton",
                    formula = {  sqm -> 1*1.8*(0.025) * sqm }
                ),
                MaterialRequirement(
                    "Çimento",
                    "adet",
                    formula = { sqm -> (0.2 * 1000 / 50) * 0.018 * sqm }
                ),
                MaterialRequirement(
                    "Kireç",
                    "adet",
                    formula = { sqm -> (0.128 * 1000 / 35) * 0.016 * sqm }
                )
            )

            "İç Cephe Kaba+İnce Sıva Yapımı" -> listOf(
                MaterialRequirement(
                    name = "Elenmiş Kum",
                    unit = "ton",
                    formula = {  sqm -> 1*1.8*(0.025) * sqm }
                ),
                MaterialRequirement(
                    name = "İnce Sıva Kum",
                    unit ="ton",
                    formula = {sqm -> 1*2*(0.01) * sqm}
                ),
                MaterialRequirement(
                    "Çimento",
                    "adet",
                    formula = { sqm -> 0.122 * sqm}
                ),
                MaterialRequirement(
                    "Kireç",
                    "adet",
                    formula = { sqm -> 0.08 * sqm }
                )
            )

            "Dış Cephe Kaba+İnce Sıva Yapımı" -> listOf(
                MaterialRequirement(
                    name = "Elenmiş Kum",
                    unit = "ton",
                    formula = {  sqm -> 1*1.8*(0.023) * sqm }
                ),
                MaterialRequirement(
                    name = "İnce Sıva Kum",
                    unit ="ton",
                    formula = {sqm -> 1*2*(0.01) * sqm}
                ),
                MaterialRequirement(
                    "Çimento",
                    "adet",
                    formula = { sqm -> 0.18 * sqm}
                ),
                MaterialRequirement(
                    "Kireç",
                    "adet",
                    formula = { sqm -> 0.1 * sqm}
                ),

            )

            "Dış Cephe Mantolama Sıvası Yapımı" -> listOf(
                MaterialRequirement(
                    "Karbonlu 5 cm 14-16 Dns. strafor",
                    "paket",
                    formula = {sqm -> 1.0/5.0 * sqm}
                ),
                MaterialRequirement(
                    "Yalıtım Yapıştırıcısı(1 torba:25kg)",
                    "adet",
                    formula = {sqm -> (4.4 / 25) * sqm}
                ),
                MaterialRequirement(
                    "Yalıtım Sıvası(1 torba:25kg)",
                    "adet",
                    formula = {sqm -> (4.5 / 25) * sqm}
                ),
                MaterialRequirement(
                    "Dekoratif Sıvası(1 torba:25kg)",
                    "adet",
                    formula = {sqm -> (2.5 / 25) * sqm}
                ),
                MaterialRequirement(
                    "Sıva Filesi(160 kg/m²) 1 top:50 m²",
                    "adet",
                    formula = {sqm -> (1.2 / 50) * sqm}
                ),
                MaterialRequirement(
                    "Dübel 1 paket:500 adet",
                    "adet",
                    formula = {sqm -> (4.5 / 500) * sqm}
                ),
            )
            "Dış  Cephe Sıva Ve Dekoratif Sıva Yapımı" -> listOf(
                MaterialRequirement(
                    "Yalıtım Sıvası(1 torba:25kg)",
                    "adet",
                    formula = {sqm -> (4.0 / 25.0) * sqm}
                ),
                MaterialRequirement(
                    "Dekoratif Sıvası(1 torba:25kg)",
                    "adet",
                    formula = {sqm -> (4 / 25) * sqm}
                ),
                MaterialRequirement(
                    "Köşe Profil L:2.5 m",
                    "adet",
                    formula = {sqm -> (2.0 / 10.0) * sqm}
                )
            )

            "Tuğla Duvar Ve Tavan Alçı Sıva Yapımı" -> listOf(
                MaterialRequirement(
                    "Makineli Sıva Alçısı (1 torba:35 kg)",
                    "adet",
                    formula = {sqm -> 16.0 / 35.0 * sqm}
                ),
                MaterialRequirement(
                    "Saten Alçı Sıva (1 torba:25 kg)",
                    "adet",
                    formula = {sqm -> 0.68 / 25 * sqm}
                ),
                MaterialRequirement(
                    "Köşe Profil L:2.7 m",
                    "adet",
                    formula = {sqm -> 0.11 * sqm}
                ),
                MaterialRequirement(
                    "Sıva Filesi (75 kg /m²)(1 top:50 m²)",
                    "adet",
                    formula = {sqm -> 0.05 / 50 * sqm}
                ),
                MaterialRequirement(
                    "Astar Sıva Altı(Aderans için)(1 kutu:12kg)",
                    "adet",
                    formula = {sqm -> 1 / (12 / 0.02) * sqm}
                )
            )

            "Daire Zemininde Şap Yapımı" -> listOf(
                MaterialRequirement(
                    "Elenmiş Şap Kumu(Kalınlık:6 cm)",
                    "ton",
                    formula = {sqm -> (1 * 1.8 * (0.035)) * 2.2 * sqm}
                ),
                MaterialRequirement(
                    "Çimento",
                    "adet",
                    formula = {sqm -> (0.2 * 1000 / 50 * (0.035)) * 1.5 * sqm}
                )

            )

            "Bodrum Zemininde Şap Yapımı" -> listOf(
                MaterialRequirement(
                    "Elenmiş Şap Kumu(Kalınlık:10 cm)",
                    "ton",
                    formula = {sqm -> (1 * 1.8 * (0.035)) * 2.4 * sqm}
                ),
                MaterialRequirement(
                    "Çimento",
                    "adet",
                    formula = {sqm -> (0.2 * 1000 / 50 * (0.035)) * 1.5 * sqm}
                )

            )

            "30×90 Ebatında Duvar Fayansı Yapımı" -> listOf(
                MaterialRequirement(
                    "Duvar Fayansı Malzemesi 30×90",
                    "m²",
                    formula = {sqm -> 1.06 * sqm}
                ),
                MaterialRequirement(
                    "Fayans Yapıştırıcı(25 kg)",
                    "adet",
                    formula = {sqm -> 1 / 3.5 * sqm}
                ),
                MaterialRequirement(
                    "Derz Dolgusu(20 kg)",
                    "adet",
                    formula = {sqm -> 1.0 / 80.0 * sqm}
                ),
                MaterialRequirement(
                    "Köşe Çıta Malzemesi",
                    "adet",
                    formula = {sqm -> 0.3 * sqm}
                ),
                MaterialRequirement(
                    "Derz Artısı(%2)",
                    "adet",
                    formula = {sqm -> 0.025 * sqm}
                )
            )

            "45×45 Ebatında Zemin Seramiği Yapımı" -> listOf(
                MaterialRequirement(
                    "Yer Seramik Malzemesi 45×45",
                    "m²",
                    formula = {sqm -> 1.07 * sqm}
                ),
                MaterialRequirement(
                    "Fayans Yapıştırıcı(25 kg)",
                    "adet",
                    formula = {sqm -> 1 / 3.5 * sqm}
                ),
                MaterialRequirement(
                    "Derz Dolgusu(20 kg)",
                    "adet",
                    formula = {sqm -> 1.0 / 80.0 * sqm}
                ),
                MaterialRequirement(
                    "Derz Artısı(%2)",
                    "adet",
                    formula = {sqm -> 0.015 * sqm}
                )
            )

            "60×120 Ebatında Zemin Seramiği Yapımı" -> listOf(
                MaterialRequirement(
                    "Yer Seramik Malzemesi 60×60",
                    "m²",
                    formula = {sqm -> 1.08 * sqm}
                ),
                MaterialRequirement(
                    "Fayans Yapıştırıcı(25 kg)",
                    "adet",
                    formula = {sqm -> 1 / 3.5 * sqm}
                ),
                MaterialRequirement(
                    "Derz Dolgusu(20 kg)",
                    "adet",
                    formula = {sqm -> 1.0 / 80.0 * sqm}
                ),
                MaterialRequirement(
                    "Derz Artısı(%2)",
                    "adet",
                    formula = {sqm -> 0.015 * sqm}
                )
            )

            "60.5×60.5 Ebatında Zemin Seramiği Yapımı" -> listOf(
                MaterialRequirement(
                    "Yer Seramik Malzemesi 60×60",
                    "m²",
                    formula = {sqm -> 1.1 * sqm}
                ),
                MaterialRequirement(
                    "Fayans Yapıştırıcı(25 kg)",
                    "adet",
                    formula = {sqm -> 1 / 3.5 * sqm}
                ),
                MaterialRequirement(
                    "Derz Dolgusu(20 kg)",
                    "adet",
                    formula = {sqm -> 1.0 / 80.0 * sqm}
                ),
                MaterialRequirement(
                    "Derz Artısı(%2)",
                    "adet",
                    formula = {sqm -> 0.015 * sqm}
                )
            )

            "Dış Cephe Kültür Taşı Kaplaması Yapımı" -> listOf(
                MaterialRequirement(
                    "Kültür Taşı Malzemesi",
                    "m²",
                    formula = {sqm -> 1.03 * sqm}
                ),
                MaterialRequirement(
                    "Granit Yapıştırıcı(25 kg)",
                    "adet",
                    formula = {sqm -> 1 / 3.01 * sqm}
                ),
                MaterialRequirement(
                    "Derz Dolgusu(20 kg)",
                    "adet",
                    formula = {sqm -> 1 / 4.2 * sqm}
                )

            )

            "İç Cephe Boya Yapımı" -> listOf(
                MaterialRequirement(
                    "İç Cephe Boyası",
                    "adet",
                    formula = {sqm -> 1.0 / 115.0 * sqm}
                ),
                MaterialRequirement(
                    "İç Cephe Astarı",
                    "adet",
                    formula = {sqm -> 1.0 / 158.0 * sqm}
                )
            )

            "Dış Cephe Boya Yapımı" -> listOf(
                MaterialRequirement(
                    "Dış Cephe Boyası",
                    "adet",
                    formula = {sqm -> 1.0 / 80.0 * sqm}
                ),
                MaterialRequirement(
                    "Dış Cephe Astarı",
                    "adet",
                    formula = {sqm -> 1.0 / 150.0 * sqm}
                )
            )

            "Tavan Boyası Yapımı" -> listOf(
                MaterialRequirement(
                    "Tavan Boyası",
                    "adet",
                    formula = {sqm -> 1.0 / 80.0 * sqm}
                )
            )

            "Dış Cephede Tavan Boyası Yapımı" -> listOf(
                MaterialRequirement(
                    "Dış Cephe Boyası",
                    "adet",
                    formula = {sqm -> 1.0 / 35.0 * sqm}
                ),
                MaterialRequirement(
                    "Dış Cephe Astarı",
                    "adet",
                    formula = {sqm -> 1.0 / 150.0 * sqm}
                )
            )

            else -> emptyList()
        }
    }

    private fun getGroupedSpinnerItems(): List<SpinnerItem> {
        return listOf(
            SpinnerItem.GroupHeader("Çatı İmalatı"),
            SpinnerItem.OptionItem("Çatı Kereste Yapımı"),
            SpinnerItem.OptionItem("Çatı Kiremit Yapımı"),
            SpinnerItem.GroupHeader("Duvar İmalatı"),
            SpinnerItem.OptionItem("10 cm Priket Duvar Yapımı"),
            SpinnerItem.OptionItem("13.5 cm Priket Duvar Yapımı"),
            SpinnerItem.OptionItem("20 cm Priket Duvar Yapımı"),
            SpinnerItem.OptionItem("8.5 cm Tuğla Duvar Yapımı"),
            SpinnerItem.OptionItem("13.5 cm Tuğla Duvar Yapımı"),
            SpinnerItem.GroupHeader("Sıva İmalatı"),
            SpinnerItem.OptionItem("İç Duvarlara Kaba Sıva Yapımı"),
            SpinnerItem.OptionItem("İç Cephe Kaba+İnce Sıva Yapımı"),
            SpinnerItem.OptionItem("Dış Cephe Kaba+İnce Sıva Yapımı"),
            SpinnerItem.OptionItem("Dış Cephe Mantolama Sıvası Yapımı"),
            SpinnerItem.OptionItem("Dış  Cephe Sıva Ve Dekoratif Sıva Yapımı"),
            SpinnerItem.OptionItem("Tuğla Duvar Ve Tavan Alçı Sıva Yapımı"),
            SpinnerItem.GroupHeader("Şap İmalatı"),
            SpinnerItem.OptionItem("Daire Zemininde Şap Yapımı"),
            SpinnerItem.OptionItem("Bodrum Zemininde Şap Yapımı"),
            SpinnerItem.GroupHeader("Fayans İmalatı"),
            SpinnerItem.OptionItem("30×90 Ebatında Duvar Fayansı Yapımı"),
            SpinnerItem.GroupHeader("Seramik İmalatı"),
            SpinnerItem.OptionItem("45×45 Ebatında Zemin Seramiği Yapımı"),
            SpinnerItem.OptionItem("60×120 Ebatında Zemin Seramiği Yapımı") ,
            SpinnerItem.OptionItem("60.5×60.5 Ebatında Zemin Seramiği Yapımı"),
            SpinnerItem.GroupHeader("Kültür Taşı İmalatı"),
            SpinnerItem.OptionItem("Dış Cephe Kültür Taşı Kaplaması Yapımı"),
            SpinnerItem.GroupHeader("Boya İmalatı"),
            SpinnerItem.OptionItem("İç Cephe Boya Yapımı"),
            SpinnerItem.OptionItem("Dış Cephe Boya Yapımı"),
            SpinnerItem.OptionItem("Tavan Boyası Yapımı"),
            SpinnerItem.OptionItem("Dış Cephede Tavan Boyası Yapımı")
        )
    }

    private fun roundToFirstDecimal(value: Double): Double {
        return String.format("%.1f", value).toDouble()
    }

    private fun calculateRequirements(
        m2: Double,
        materials: List<MaterialRequirement>
    ): List<Triple<String, Double, String>> {
        return materials.map { material ->
            val result = material.formula(m2)

            val roundedResult = when (material.name) {
                "Kırma Taş Duvar Kumu" -> String.format("%.2f", result).replace(",", ".").toDouble()

                "Makineli Sıva Alçısı (1 torba:35 kg)" -> String.format("%.4f", result).replace(",", ".").toDouble()

                "Fayans Yapıştırıcı(25 kg)", "Derz Dolgusu(20 kg)" -> String.format("%.4f", result).replace(",", ".").toDouble()

                "Rulo ve Diğer(%15" -> String.format("%.1f", result).replace(",", ".").toDouble()

                "Kültür Taşı Malzemesi" -> String.format("%.1f", result).replace(",", ".").toDouble()

                "Çıta Malzemesi(3/5" -> String.format("%.4f", result).replace(",", ".").toDouble()

                else -> String.format("%.4f", result).replace(",", ".").toDouble()
            }

            Triple(material.name, roundedResult, material.unit)
        }
    }


    private fun addTableRow(name: String, amount: String, unit: String) {
        val row = TableRow(requireContext())

        val nameView = TextView(requireContext())
        nameView.text = name
        nameView.setPadding(8, 8, 8, 8)

        val amountView = TextView(requireContext())
        amountView.text = amount
        amountView.setPadding(8, 8, 8, 8)

        val unitView = TextView(requireContext())
        unitView.text = unit
        unitView.setPadding(8, 8, 8, 8)

        row.addView(nameView)
        row.addView(amountView)
        row.addView(unitView)

        tableLayout.addView(row)
    }

    fun getGroupForProcess(processName: String): String {
        return when (processName) {
            "Çatı Kereste Yapımı",
            "Çatı Kiremit Yapımı" -> "Çatı İmalatı"

            "10 cm Priket Duvar Yapımı",
            "13.5 cm Priket Duvar Yapımı",
            "20 cm Priket Duvar Yapımı",
            "8.5 cm Tuğla Duvar Yapımı",
            "13.5 cm Tuğla Duvar Yapımı" -> "Duvar İmalatı"

            "İç Duvarlara Kaba Sıva Yapımı",
            "İç Cephe Kaba+İnce Sıva Yapımı",
            "Dış Cephe Kaba+İnce Sıva Yapımı",
            "Dış Cephe Mantolama Sıvası Yapımı",
            "Dış  Cephe Sıva Ve Dekoratif Sıva Yapımı",
            "Tuğla Duvar Ve Tavan Alçı Sıva Yapımı" -> "Sıva İmalatı"

            "Daire Zemininde Şap Yapımı",
            "Bodrum Zemininde Şap Yapımı" -> "Şap İmalatı"

            "30×90 Ebatında Duvar Fayansı Yapımı" -> "Fayans İmalatı"

            "45×45 Ebatında Zemin Seramiği Yapımı",
            "60×120 Ebatında Zemin Seramiği Yapımı",
            "60.5×60.5 Ebatında Zemin Seramiği Yapımı" -> "Seramik İmalatı"

            "Dış Cephe Kültür Taşı Kaplaması Yapımı" -> "Kültür Taşı İmalatı"

            "İç Cephe Boya Yapımı",
            "Dış Cephe Boya Yapımı",
            "Tavan Boyası Yapımı",
            "Dış Cephede Tavan Boyası Yapımı" -> "Boya İmalatı"

            // ileride farklı gruplar eklersen buraya eklersin
            else -> "Bilinmiyor"
        }
    }
}
