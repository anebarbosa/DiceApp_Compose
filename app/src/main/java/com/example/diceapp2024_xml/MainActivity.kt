package com.example.diceapp2024_xml

import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlin.random.Random

class MainActivity : ComponentActivity() {

    private lateinit var soundPool: SoundPool
    private var soundId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(1)
            .setAudioAttributes(audioAttributes)
            .build()

        soundId = soundPool.load(this, R.raw.dice_roll, 1)

        setContent {
            DiceScreen {
                soundPool.play(soundId, 1f, 1f, 1, 0, 1f)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        soundPool.release()
    }
}

@Composable
fun DiceScreen(onRoll: () -> Unit) {

    var d1 by rememberSaveable { mutableStateOf(1) }
    var d2 by rememberSaveable { mutableStateOf(1) }
    var d3 by rememberSaveable { mutableStateOf(1) }
    var d4 by rememberSaveable { mutableStateOf(1) }

    var ultimaFace by rememberSaveable { mutableStateOf(0) }
    var soma by rememberSaveable { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f)),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Row {
            DiceImage(d1, true)
            DiceImage(d2, true)
        }

        Button(onClick = {
            onRoll()

            d1 = rollDice()
            d2 = rollDice()
            d3 = rollDice()
            d4 = rollDice()

            ultimaFace = d4
            soma = d1 + d2 + d3 + d4
        }) {
            Text("Jogar Dados")
        }

        Row {
            DiceImage(d3, false)
            DiceImage(d4, false)
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Última face sorteada: $ultimaFace", color = Color.White)
            Text("Soma dos valores: $soma", color = Color.White)
        }
    }
}

@Composable
fun DiceImage(value: Int, isYellow: Boolean) {

    val resId = if (isYellow) {
        when (value) {
            1 -> R.drawable.dice_yellow_1
            2 -> R.drawable.dice_yellow_2
            3 -> R.drawable.dice_yellow_3
            4 -> R.drawable.dice_yellow_4
            5 -> R.drawable.dice_yellow_5
            6 -> R.drawable.dice_yellow_6
            else -> R.drawable.empty_dice
        }
    } else {
        when (value) {
            1 -> R.drawable.dice_red_1
            2 -> R.drawable.dice_red_2
            3 -> R.drawable.dice_red_3
            4 -> R.drawable.dice_red_4
            5 -> R.drawable.dice_red_5
            6 -> R.drawable.dice_red_6
            else -> R.drawable.empty_dice
        }
    }

    Image(
        painter = painterResource(id = resId),
        contentDescription = "Dice",
        modifier = Modifier
            .size(140.dp)
            .padding(8.dp)
    )
}

fun rollDice(): Int {
    return Random.nextInt(6) + 1
}