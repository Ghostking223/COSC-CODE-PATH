package com.example.peoject2

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

// FourLetterWordList is now in its own file in the same package

class MainActivity : AppCompatActivity() {

    private var guessesLeft = 3
    private lateinit var targetWord: String

    private lateinit var guessInput: EditText
    private lateinit var submitButton: Button
    private lateinit var resetButton: Button
    private lateinit var guess1ResultText: TextView
    private lateinit var guess2ResultText: TextView
    private lateinit var guess3ResultText: TextView
    private lateinit var guessesLeftText: TextView
    private lateinit var targetWordText: TextView
    private lateinit var gameStatusText: TextView

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        guessInput = findViewById(R.id.guessEditText)
        submitButton = findViewById(R.id.submitGuessButton)
        resetButton = findViewById(R.id.resetButton)

        guess1ResultText = findViewById(R.id.guess1ResultTextView)
        guess2ResultText = findViewById(R.id.guess2ResultTextView)
        guess3ResultText = findViewById(R.id.guess3ResultTextView)

        guessesLeftText = findViewById(R.id.guessesLeftTextView)
        targetWordText = findViewById(R.id.targetWordTextView)
        gameStatusText = findViewById(R.id.gameStatusTextView)

        startGame()

        submitButton.setOnClickListener {
            handleSubmitGuess()
        }

        resetButton.setOnClickListener {
            startGame()
        }
    }

    private fun startGame() {
        targetWord = FourLetterWordList.getRandomFourLetterWord()
        guessesLeft = 3

        guessInput.text.clear()
        guessInput.isEnabled = true
        submitButton.isEnabled = true
        resetButton.visibility = View.GONE
        submitButton.visibility = View.VISIBLE

        guess1ResultText.text = ""
        guess2ResultText.text = ""
        guess3ResultText.text = ""
        targetWordText.text = ""
        gameStatusText.text = ""
        updateGuessesLeftDisplay()
    }

    private fun handleSubmitGuess() {
        val guessedWord = guessInput.text.toString().uppercase()

        if (guessedWord.length != 4) {
            Toast.makeText(this, "Please enter a 4-letter word.", Toast.LENGTH_SHORT).show()
            return
        }

        if (guessesLeft > 0) {
            guessesLeft--
            updateGuessesLeftDisplay()

            val resultString = checkGuess(guessedWord, targetWord)
            displayGuessResult(resultString, guessedWord) // Pass guessedWord for display

            if (guessedWord == targetWord) {
                gameStatusText.text = "You Win!"
                endGame()
            } else if (guessesLeft == 0) {
                gameStatusText.text = "You Lose!"
                endGame()
            }
        }

        guessInput.text.clear()
    }

    // Updated to take the actual guess to display, not re-read from EditText
    private fun displayGuessResult(result: String, displayedGuess: String) {
        when (3 - guessesLeft) {
            1 -> guess1ResultText.text = "Guess 1: ${displayedGuess.uppercase()} -> $result"
            2 -> guess2ResultText.text = "Guess 2: ${displayedGuess.uppercase()} -> $result"
            3 -> guess3ResultText.text = "Guess 3: ${displayedGuess.uppercase()} -> $result"
        }
    }

    private fun updateGuessesLeftDisplay() {
        guessesLeftText.text = "Guesses Left: $guessesLeft"
    }

    private fun endGame() {
        guessInput.isEnabled = false
        submitButton.isEnabled = false
        submitButton.visibility = View.GONE
        resetButton.visibility = View.VISIBLE

        targetWordText.text = "The word was: $targetWord"
        Toast.makeText(this, "Game Over! The word was $targetWord", Toast.LENGTH_LONG).show()
    }

    /**
     * Parameters / Fields:
     *   wordToGuess - target word the user is trying to guess
     *   guess - what the user entered as their guess
     *
     * Returns a String of 'O', '+', and 'X' characters based on the correctness of the guess.
     *   'O' - right letter, right place
     *   '+' - right letter, wrong place
     *   'X' - wrong letter
     *
     * Example:
     *   wordToGuess = "STAR", guess = "STAI", return "OOOX"
     *   wordToGuess = "TEAL", guess = "LATE", return "X+O+"
     */
    private fun checkGuess(guess: String, wordToGuess: String): String {
        val result = CharArray(4) { ' ' } // Initialize with spaces
        val guessUpper = guess.uppercase()
        val targetUpper = wordToGuess.uppercase()

        val targetLetterCounts = mutableMapOf<Char, Int>()
        for (char in targetUpper) {
            targetLetterCounts[char] = targetLetterCounts.getOrDefault(char, 0) + 1
        }

        // 1. Check for correct letter in correct position ('O')
        for (i in 0..3) {
            if (guessUpper[i] == targetUpper[i]) {
                result[i] = 'O'
                targetLetterCounts[guessUpper[i]] = targetLetterCounts.getOrDefault(guessUpper[i], 0) - 1
            }
        }

        // 2. Check for correct letter in wrong position ('+')
        for (i in 0..3) {
            if (result[i] == ' ') { // Only if not already 'O'
                if (targetLetterCounts.getOrDefault(guessUpper[i], 0) > 0) {
                    result[i] = '+'
                    targetLetterCounts[guessUpper[i]] = targetLetterCounts.getOrDefault(guessUpper[i], 0) - 1
                } else {
                    result[i] = 'X' // Not in word or already fully matched
                }
            }
        }
        return String(result)
    }
}
