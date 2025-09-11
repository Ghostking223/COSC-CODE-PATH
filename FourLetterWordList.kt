package com.example.peoject2

object FourLetterWordList {
    private val words = listOf(
        "ABLE", "ACID", "AGED", "ALSO", "AREA", "ARMY", "AWAY", "BABY",
        "BACK", "BALL", "BAND", "BANK", "BASE", "BATH", "BEAR", "BEAT",
        // ... Add many more 4-letter words
        "ZERO", "ZONE"
    )

    fun getRandomFourLetterWord(): String {
        if (words.isEmpty()) return "TEST" // Fallback
        return words.random().uppercase()
    }
}