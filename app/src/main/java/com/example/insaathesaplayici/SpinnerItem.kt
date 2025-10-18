package com.example.insaathesaplayici

 sealed class SpinnerItem {
    data class GroupHeader(val title: String) : SpinnerItem()
    data class OptionItem(val name: String) : SpinnerItem()
}