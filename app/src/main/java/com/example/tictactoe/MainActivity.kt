package com.example.tictactoe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ColorfulTicTacToeApp() }
    }
}

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ColorfulTicTacToeApp() {
    var board by remember { mutableStateOf(List(3) { MutableList(3) { "" } }) }
    var currentPlayer by remember { mutableStateOf("X") }
    var winner by remember { mutableStateOf("") }
    var vsComputer by remember { mutableStateOf(false) }

    fun reset() {
        board = List(3) { MutableList(3) { "" } }
        currentPlayer = "X"
        winner = ""
    }

    fun checkWinner(): String {
        val lines = listOf(
            listOf(0 to 0, 0 to 1, 0 to 2),
            listOf(1 to 0, 1 to 1, 1 to 2),
            listOf(2 to 0, 2 to 1, 2 to 2),
            listOf(0 to 0, 1 to 0, 2 to 0),
            listOf(0 to 1, 1 to 1, 2 to 1),
            listOf(0 to 2, 1 to 2, 2 to 2),
            listOf(0 to 0, 1 to 1, 2 to 2),
            listOf(0 to 2, 1 to 1, 2 to 0)
        )
        for (line in lines) {
            val (a, b, c) = line
            val symbol = board[a.first][a.second]
            if (symbol.isNotEmpty() &&
                symbol == board[b.first][b.second] &&
                symbol == board[c.first][c.second]
            ) return symbol
        }
        return if (board.all { row -> row.all { it.isNotEmpty() } }) "Draw" else ""
    }

    fun computerMove() {
        val emptyCells = mutableListOf<Pair<Int, Int>>()
        for (i in 0..2)
            for (j in 0..2)
                if (board[i][j].isEmpty()) emptyCells.add(i to j)
        if (emptyCells.isNotEmpty()) {
            val (r, c) = emptyCells.random()
            board = board.toMutableList().apply { this[r][c] = "O" }
            winner = checkWinner()
            currentPlayer = "X"
        }
    }

    fun makeMove(i: Int, j: Int) {
        if (board[i][j].isEmpty() && winner.isEmpty()) {
            board = board.toMutableList().apply { this[i][j] = currentPlayer }
            winner = checkWinner()
            if (winner.isEmpty()) {
                currentPlayer = if (currentPlayer == "X") "O" else "X"
                if (vsComputer && currentPlayer == "O") computerMove()
            }
        }
    }

    Brush.linearGradient(listOf(Color(0xFF4A00E0), Color(0xFF8E2DE2)))

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tic Tac Toe+", fontWeight = FontWeight.Bold, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF8E2DE2))
            )
        },
        containerColor = Color(0xFF1E1E2E)
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = when {
                    winner == "Draw" -> "It's a Draw!"
                    winner.isNotEmpty() -> "Winner: $winner 🎉"
                    else -> "Turn: $currentPlayer"
                },
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(8.dp)
            )

            Spacer(Modifier.height(12.dp))

            for (i in 0..2) {
                Row {
                    for (j in 0..2) {
                        Card(
                            modifier = Modifier
                                .size(100.dp)
                                .padding(6.dp)
                                .shadow(8.dp, shape = CircleShape)
                                .background(Color.Transparent)
                                .clickable { makeMove(i, j) },
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF2E2E3E))
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                AnimatedContent(
                                    targetState = board[i][j],
                                    transitionSpec = {
                                        fadeIn(animationSpec = tween(300)).togetherWith(fadeOut(animationSpec = tween(300)))
                                    }
                                ) { symbol ->
                                    if (symbol.isNotEmpty()) {
                                        Text(
                                            symbol,
                                            color = if (symbol == "X") Color.Cyan else Color.Magenta,
                                            fontSize = 42.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { reset() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4A00E0),
                        contentColor = Color.White
                    ),
                    modifier = Modifier.shadow(4.dp, CircleShape)
                ) {
                    Text("Restart", fontSize = 16.sp)
                }

                Button(
                    onClick = { vsComputer = !vsComputer; reset() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF8E2DE2),
                        contentColor = Color.White
                    ),
                    modifier = Modifier.shadow(4.dp, CircleShape)
                ) {
                    Text(if (vsComputer) "Mode: PvC 🤖" else "Mode: PvP 👥", fontSize = 16.sp)
                }
            }
        }
    }
}
