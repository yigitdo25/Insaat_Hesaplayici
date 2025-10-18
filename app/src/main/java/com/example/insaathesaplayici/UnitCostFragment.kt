package com.example.insaathesaplayici

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView


/**
 * A simple [Fragment] subclass.
 * Use the [UnitCostFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class UnitCostFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: UnitCostAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_unit_cost, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recycler_unit_cost)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        val items = listOf(
            UnitCostItem("Rayiç Girişi", InputType.HEADER, listOf("Bu bölümde rayiç bilgilerinizi ya manuel olarak kendiniz ya da önceden oluşturmuş olduğunuz excel dosyasını yükleyerek hesaplamanıza başlayabilirsiniz")),
            UnitCostItem("Kırma Taş Duvar Kumu", InputType.TEXT_ONLY),
            UnitCostItem("Çimento", InputType.TEXT_ONLY),
            UnitCostItem("Bims Priket(20 cm)", InputType.TEXT_ONLY),
            UnitCostItem("Bims Beton", InputType.RADIO_GROUP, listOf("10 cm", "13.5 cm")),
            UnitCostItem("Kireç", InputType.TEXT_ONLY),
            UnitCostItem("Tuğla", InputType.RADIO_GROUP, listOf("8.5 cm", "13.5 cm")),
            UnitCostItem("Kum", InputType.TEXT_ONLY),
            UnitCostItem(
                "Elenmiş Şap Kumu",
                InputType.RADIO_GROUP,
                listOf("6 cm kalınlık", "10 cm kalınlık")
            ),
            UnitCostItem("Karbonlu 5 cm 14-16 Dns. strafor(1 pkt: 5 m²)", InputType.TEXT_ONLY),
            UnitCostItem("Yalıtım Yapıştırıcısı(1 torba:25kg)", InputType.TEXT_ONLY),
            UnitCostItem("Yalıtım Sıvası", InputType.TEXT_ONLY),
            UnitCostItem(
                "Sıva Filesi(1 top: 50 m²",
                InputType.RADIO_GROUP,
                listOf("160 kg/m²", "75 kg/m²")
            ),
            UnitCostItem("Dübel 1 paket:500 adet", InputType.TEXT_ONLY),
            UnitCostItem("Köşe Profil(baklava dilimli)", InputType.TEXT_ONLY),
            UnitCostItem("Makineli Sıva Alçısı(1 torba:35kg)", InputType.TEXT_ONLY),
            UnitCostItem("Saten Alçı Sıva(1 torba:25kg)", InputType.TEXT_ONLY),
            UnitCostItem("Astat Sıva Altı(Aderans için)(1 kutu 12 kg)", InputType.TEXT_ONLY),
            UnitCostItem("Duvar Fayans Malzemesi(30*90)", InputType.TEXT_ONLY),
            UnitCostItem("Fayans Yapıştırıcı(25kg)", InputType.TEXT_ONLY),
            UnitCostItem("Derz Dolgusu(20 kg)", InputType.TEXT_ONLY),
            UnitCostItem("Derz Artısı(%2)", InputType.TEXT_ONLY),
            UnitCostItem("Kültür Taş Malzemesi", InputType.TEXT_ONLY),
            UnitCostItem("Granit Yapıştırıcı(25kg)", InputType.TEXT_ONLY),
            UnitCostItem("Yer Seramik Malzemesi", InputType.RADIO_GROUP, listOf("45×45", "60×60")),
            UnitCostItem("Köşe Çıta Malzemesi", InputType.TEXT_ONLY),
            UnitCostItem("Boya", InputType.RADIO_GROUP, listOf("İç Cephe", "Dış Cephe")),
            UnitCostItem("Astar", InputType.RADIO_GROUP, listOf("İç Cephe", "Dış Cephe")),
            UnitCostItem("Rulo ve Diğer (%15)", InputType.TEXT_ONLY),
            UnitCostItem("İşçilik", InputType.SPINNER, listOf("Priket Duvar 20 cm Yapılması"))
        )

        adapter = UnitCostAdapter(items)
        recyclerView.adapter = adapter
    }
}
