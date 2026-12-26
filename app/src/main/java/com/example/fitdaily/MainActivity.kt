package com.example.fitdaily

import android.Manifest
import android.content.*
import android.content.pm.PackageManager
import android.hardware.*
import android.os.*
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import java.time.LocalDate

private val Teal = Color(0xFF0F5257)
private val Track = Color(0xFFE4572E)

class MainActivity : ComponentActivity(), SensorEventListener {
    private val prefs by lazy { getSharedPreferences("fit", Context.MODE_PRIVATE) }
    private val sensors by lazy { getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    private var steps by mutableIntStateOf(0)
    private var status by mutableStateOf("")
    private val ask = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        if (it) listen() else status = "Allow Physical activity in Settings to count steps."
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = lightColorScheme(primary = Teal)) { App() } }
        if (!allowed()) ask.launch(Manifest.permission.ACTIVITY_RECOGNITION)
    }

    private fun allowed() = Build.VERSION.SDK_INT < 29 ||
        checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED

    private fun listen() {
        val sensor = sensors.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        if (sensor == null) { status = "This device has no step sensor."; return }
        status = ""
        sensors.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI)
    }

    override fun onResume() {
        super.onResume()
        steps = if (prefs.getString("date", "") == LocalDate.now().toString()) prefs.getInt("steps", 0) else 0
        if (allowed()) listen()
    }

    override fun onPause() { super.onPause(); sensors.unregisterListener(this) }

    // The sensor reports a running total since the last reboot, so we add differences.
    override fun onSensorChanged(e: SensorEvent) {
        val total = e.values[0].toInt()
        val today = LocalDate.now().toString()
        val sameDay = prefs.getString("date", "") == today
        val last = prefs.getInt("last", total)
        steps = if (!sameDay) 0 else prefs.getInt("steps", 0) + if (total >= last) total - last else total
        prefs.edit().putString("date", today).putInt("steps", steps).putInt("last", total).apply()
    }

    override fun onAccuracyChanged(s: Sensor?, a: Int) {}

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun App() {
        var tab by rememberSaveable { mutableIntStateOf(0) }
        var age by remember { mutableStateOf(AgeGroup.entries[prefs.getInt("age", 1)]) }
        var goal by remember { mutableIntStateOf(prefs.getInt("goal", age.goal)) }
        val tabs = listOf("Today" to "👟", "Workout" to "💪", "Diet" to "🥗", "Yoga" to "🧘", "Tips" to "💡")

        Scaffold(
            topBar = { TopAppBar(title = { Text("FitDaily", fontWeight = FontWeight.Bold) }) },
            bottomBar = {
                NavigationBar {
                    tabs.forEachIndexed { i, (name, icon) ->
                        NavigationBarItem(selected = tab == i, onClick = { tab = i }, icon = { Text(icon) }, label = { Text(name) })
                    }
                }
            }
        ) { pad ->
            Column(
                Modifier.padding(pad).padding(20.dp).fillMaxSize().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (tab) {
                    0 -> {
                        Text("Your age group")
                        Row(Modifier.horizontalScroll(rememberScrollState()), Arrangement.spacedBy(8.dp)) {
                            AgeGroup.entries.forEach { g ->
                                FilterChip(selected = g == age, label = { Text(g.label) }, onClick = {
                                    age = g; goal = g.goal
                                    prefs.edit().putInt("age", g.ordinal).putInt("goal", goal).apply()
                                })
                            }
                        }
                        StepTrack(steps, goal)
                        Text("Daily goal: $goal steps")
                        Slider(value = goal.toFloat(), valueRange = 2000f..20000f,
                            onValueChange = { goal = (it / 500).toInt() * 500 },
                            onValueChangeFinished = { prefs.edit().putInt("goal", goal).apply() })
                        Text("About %.2f km walked".format(steps * 0.00075))
                        if (status.isNotEmpty()) Text(status, color = Track)
                    }
                    1 -> {
                        val today = LocalDate.now().dayOfWeek.value - 1
                        listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
                            .forEachIndexed { i, day ->
                                val key = "done-${LocalDate.now().minusDays((today - i).toLong())}"
                                var done by remember(key) { mutableStateOf(prefs.getBoolean(key, false)) }
                                Item(if (i == today) "$day (today)" else day, age.workouts[i]) {
                                    Checkbox(done, enabled = i <= today, onCheckedChange = {
                                        done = it; prefs.edit().putBoolean(key, it).apply()
                                    })
                                }
                            }
                    }
                    2 -> {
                        listOf("Breakfast", "Lunch", "Snack", "Dinner").zip(age.meals).forEach { Item(it.first, it.second) }
                        Text("General ideas only. Check with a doctor or dietitian if you have a health condition or allergy.")
                    }
                    3 -> YogaScreen(prefs)
                    else -> tips(steps, goal).forEach { Item("Tip", it) }
                }
            }
        }
    }

    @Composable
    private fun Item(title: String, body: String, end: @Composable () -> Unit = {}) {
        Card(Modifier.fillMaxWidth()) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { Text(title, fontWeight = FontWeight.Bold); Text(body) }
                end()
            }
        }
    }

    // Progress drawn as laps of a running track.
    @Composable
    private fun StepTrack(steps: Int, goal: Int) {
        Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize().padding(12.dp)) {
                val line = Stroke(18.dp.toPx(), cap = StrokeCap.Round)
                val path = Path().apply { addRoundRect(RoundRect(Rect(Offset.Zero, size), CornerRadius(size.height / 2))) }
                drawPath(path, Color(0xFFDDE7E7), style = line)
                val measure = PathMeasure().apply { setPath(path, false) }
                val part = Path()
                measure.getSegment(0f, measure.length * (steps.toFloat() / goal).coerceIn(0f, 1f), part, true)
                if (steps > 0) drawPath(part, Track, style = line)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$steps", fontSize = 52.sp, fontWeight = FontWeight.Black, color = Teal)
                Text("steps today")
            }
        }
    }
}
