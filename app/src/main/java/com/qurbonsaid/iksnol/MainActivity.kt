package com.qurbonsaid.iksnol

import android.content.res.ColorStateList
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {

    private lateinit var buttons: List<MaterialButton>
    private lateinit var tvStatus: TextView
    private lateinit var tvScoreX: TextView
    private lateinit var tvScoreO: TextView
    private lateinit var tvScoreDraw: TextView

    private val board = Array(9) { "" }
    private var currentPlayer = "X"
    private var gameActive = true
    private var scoreX = 0
    private var scoreO = 0
    private var scoreDraw = 0

    private val winningPositions = arrayOf(
        intArrayOf(0, 1, 2),
        intArrayOf(3, 4, 5),
        intArrayOf(6, 7, 8),
        intArrayOf(0, 3, 6),
        intArrayOf(1, 4, 7),
        intArrayOf(2, 5, 8),
        intArrayOf(0, 4, 8),
        intArrayOf(2, 4, 6)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)
        tvScoreX = findViewById(R.id.tvScoreX)
        tvScoreO = findViewById(R.id.tvScoreO)
        tvScoreDraw = findViewById(R.id.tvScoreDraw)

        buttons = listOf(
            findViewById(R.id.btn0),
            findViewById(R.id.btn1),
            findViewById(R.id.btn2),
            findViewById(R.id.btn3),
            findViewById(R.id.btn4),
            findViewById(R.id.btn5),
            findViewById(R.id.btn6),
            findViewById(R.id.btn7),
            findViewById(R.id.btn8)
        )

        buttons.forEachIndexed { index, button ->
            button.setOnClickListener { onCellClicked(index) }
        }

        findViewById<MaterialButton>(R.id.btnRestart).setOnClickListener {
            resetBoard()
        }

        findViewById<MaterialButton>(R.id.btnResetScore).setOnClickListener {
            scoreX = 0
            scoreO = 0
            scoreDraw = 0
            updateScoreBoard()
            resetBoard()
        }
    }

    private fun onCellClicked(index: Int) {
        if (!gameActive || board[index].isNotEmpty()) return

        board[index] = currentPlayer
        buttons[index].text = currentPlayer
        val colorRes = if (currentPlayer == "X") R.color.x_color else R.color.o_color
        buttons[index].setTextColor(ContextCompat.getColor(this, colorRes))

        val winLine = findWinningLine()
        if (winLine != null) {
            gameActive = false
            highlightWin(winLine)
            if (currentPlayer == "X") {
                scoreX++
                tvStatus.text = getString(R.string.win_x)
            } else {
                scoreO++
                tvStatus.text = getString(R.string.win_o)
            }
            updateScoreBoard()
            return
        }

        if (board.all { it.isNotEmpty() }) {
            gameActive = false
            scoreDraw++
            tvStatus.text = getString(R.string.draw)
            updateScoreBoard()
            return
        }

        currentPlayer = if (currentPlayer == "X") "0" else "X"
        tvStatus.text = if (currentPlayer == "X") {
            getString(R.string.turn_x)
        } else {
            getString(R.string.turn_o)
        }
    }

    private fun findWinningLine(): IntArray? {
        for (line in winningPositions) {
            val a = board[line[0]]
            if (a.isNotEmpty() && a == board[line[1]] && a == board[line[2]]) {
                return line
            }
        }
        return null
    }

    private fun highlightWin(line: IntArray) {
        val winBg = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.cell_win_bg))
        for (idx in line) {
            buttons[idx].backgroundTintList = winBg
        }
    }

    private fun resetBoard() {
        val defaultBg = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.cell_bg))
        for (i in board.indices) {
            board[i] = ""
            buttons[i].text = ""
            buttons[i].backgroundTintList = defaultBg
        }
        currentPlayer = "X"
        gameActive = true
        tvStatus.text = getString(R.string.turn_x)
    }

    private fun updateScoreBoard() {
        tvScoreX.text = scoreX.toString()
        tvScoreO.text = scoreO.toString()
        tvScoreDraw.text = scoreDraw.toString()
    }
}
