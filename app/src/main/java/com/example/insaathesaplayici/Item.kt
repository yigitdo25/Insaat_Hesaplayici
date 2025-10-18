package com.example.insaathesaplayici

data class Item(
    val name:String,
    val items: MutableList<CalculationItem>,
    var isChecked: Boolean = false
)
