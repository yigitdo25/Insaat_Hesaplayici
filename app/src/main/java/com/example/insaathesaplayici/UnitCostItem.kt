package com.example.insaathesaplayici


data class UnitCostItem(
    val name: String,
    val type: InputType,
    val options: List<String> = emptyList() // RadioButton veya Spinner seçenekleri
)

enum class InputType {
    HEADER,
    TEXT_ONLY, // Sadece TextView
    RADIO_GROUP, // Sadece RadioGroup
    SPINNER // Spinner içeren

}