package com.example.fitdaily

import android.content.SharedPreferences
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay
import java.time.LocalDate

// Figures are drawn on a 100 x 100 grid: head "x,y", then limbs separated by ";".
private class Figure(val head: String, val lines: String)

private val pray = Figure("50,17", "50,25 50,55 50,90; 50,32 60,46 53,34")
private val raised = Figure("42,22", "52,90 50,56 47,30; 47,32 39,19 28,10")
private val fold = Figure("68,77", "50,90 45,50 65,68; 64,68 58,90")
private val lunge = Figure("59,31", "10,90 28,85 45,68 65,68 65,90; 45,68 55,40 60,90")
private val plank = Figure("77,58", "12,89 68,64 70,90")
private val eight = Figure("77,82", "12,90 30,89 42,72 64,86; 62,85 52,73 64,90")
private val cobra = Figure("71,56", "10,90 50,88 66,66 68,90")
private val dog = Figure("68,79", "20,90 48,42 68,70 80,90")

private class Pose(val name: String, val how: String, val breath: String, val figure: Figure)

private val poses = listOf(
    Pose("Pranamasana (prayer pose)", "Stand tall, feet together, palms joined at the chest.", "Breathe out", pray),
    Pose("Hasta Uttanasana (raised arms)", "Lift your arms and arch back gently.", "Breathe in", raised),
    Pose("Hasta Padasana (forward bend)", "Bend from the hips, hands beside your feet. Bend your knees if needed.", "Breathe out", fold),
    Pose("Ashwa Sanchalanasana (lunge)", "Step your right leg back and look forward.", "Breathe in", lunge),
    Pose("Dandasana (plank)", "Take the left leg back. Keep your body in one line.", "Hold briefly", plank),
    Pose("Ashtanga Namaskara (eight points)", "Lower knees, chest and chin. Keep hips slightly raised.", "Breathe out", eight),
    Pose("Bhujangasana (cobra)", "Slide forward and lift your chest, elbows soft.", "Breathe in", cobra),
    Pose("Parvatasana (mountain)", "Lift your hips into an upside-down V.", "Breathe out", dog),
    Pose("Ashwa Sanchalanasana (lunge)", "Bring your right foot forward between your hands.", "Breathe in", lunge),
    Pose("Hasta Padasana (forward bend)", "Bring the left foot forward and fold.", "Breathe out", fold),
    Pose("Hasta Uttanasana (raised arms)", "Rise up, arms overhead, and arch gently.", "Breathe in", raised),
    Pose("Pranamasana (prayer pose)", "Return your palms to your chest and relax.", "Breathe out", pray)
)

private fun point(s: String) = s.trim().split(",").let { Offset(it[0].toFloat(), it[1].toFloat()) }

@Composable
private fun PoseImage(f: Figure, label: String) {
    val color = MaterialTheme.colorScheme.primary
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(220.dp).semantics { contentDescription = label }) {
            val k = size.width / 100f
            drawLine(Color.LightGray, Offset(0f, 93 * k), Offset(100 * k, 93 * k), 2 * k)
            drawCircle(color, 7 * k, point(f.head) * k)
            f.lines.split(";").forEach { limb ->
                limb.trim().split(" ").map { point(it) * k }.zipWithNext().forEach { (a, b) ->
                    drawLine(color, a, b, 4 * k, StrokeCap.Round)
                }
            }
        }
    }
}

@Composable
fun YogaScreen(prefs: SharedPreferences) {
    val key = "yoga-${LocalDate.now()}"
    var i by remember { mutableIntStateOf(0) }
    var rounds by remember(key) { mutableIntStateOf(prefs.getInt(key, 0)) }
    var playing by remember { mutableStateOf(false) }
    fun next() {
        if (i == poses.lastIndex) {
            rounds++; prefs.edit().putInt(key, rounds).apply(); i = 0; playing = false
        } else i++
    }
    LaunchedEffect(playing, i) { if (playing) { delay(6000); next() } }

    val p = poses[i]
    Text("Surya Namaskar, rounds today: $rounds", fontWeight = FontWeight.Bold)
    LinearProgressIndicator(progress = { (i + 1) / 12f }, modifier = Modifier.fillMaxWidth())
    PoseImage(p.figure, p.name)
    Text("Step ${i + 1} of 12: ${p.name}", fontWeight = FontWeight.Bold)
    Text(p.how)
    Text(p.breath)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(enabled = i > 0, onClick = { playing = false; i-- }) { Text("Back") }
        Button(onClick = { playing = !playing }) { Text(if (playing) "Pause" else "Auto play") }
        OutlinedButton(onClick = { playing = false; next() }) { Text(if (i == 11) "Finish" else "Next") }
    }
    Text("Start with 2–3 rounds, leading with the other leg on alternate rounds. Stop if you feel pain or dizziness. " +
        "Ask a doctor first if you are pregnant, over 60, or have back, neck, wrist, heart or blood pressure problems.")
}
