package com.example.insaathesaplayici

data class MaterialRequirement(
    val name: String,
    val unit:String,
    val formula: (Double) -> Double //m'2 ye bağlımiktar hesabı
)
