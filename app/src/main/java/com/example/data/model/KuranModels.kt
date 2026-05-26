package com.example.data.model

data class Ayah(
    val number: Int,
    val arabic: String,
    val latinRead: String,
    val translation: String
)

data class KuranSure(
    val id: Int,
    val name: String,
    val ayahs: List<Ayah>,
    val sizeMb: Double,
    val isDownloaded: Boolean = false
)
