package com.example.ar_demo.data

val modelNames = listOf("Bulb", "Fiagena", "Lungs", "Microscope", "solarsystem")

// Two copies of the same model have different IDs.
data class ArItem(val id: Int, val name: String) {
    val path = "models/$name.glb"
}
