package com.example.insaathesaplayici

data class CalculationGroup(
    val groupName: String,
    val calculations: List<CalculationItem>,
    var isExpanded: Boolean = false // Başlangıçta kapalı
)

data class CalculationItem(
    val processName: String,
    val results: List<Triple<String,Double,String>>,
    var isSelected: Boolean = false //Chceckbox durumu
)
