package com.example.insaathesaplayici

data class SavedCalculation(
    val name: String, // Kullanıcının verdiği kayıt ismi
    val processName: String,
    val results: List<Triple<String,Double,String>> // Malzeme listesi: Adı, Miktar, Birim
)
