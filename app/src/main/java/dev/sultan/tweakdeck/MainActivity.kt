package dev.sultan.tweakdeck

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlin.concurrent.thread

private val Ink = Color(0xFF10233F)
private val Panel = Color(0xFF1B3358)
private val Paper = Color(0xFFEAF1FF)
private val Ok = Color(0xFF66E0C2)
private val Bad = Color(0xFFFFB454)

class MainActivity : ComponentActivity() {
    private var root by mutableStateOf<Boolean?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        @Suppress("DEPRECATION")
        val prefs: SharedPreferences? = try {
            getSharedPreferences("tweaks", Context.MODE_WORLD_READABLE)
        } catch (e: SecurityException) { null }
        check()
        setContent {
            MaterialTheme(darkColorScheme(primary = Ok, background = Ink, onBackground = Paper, onSurface = Paper)) {
                Surface(Modifier.fillMaxSize(), color = Ink, contentColor = Paper) { Screen(prefs) }
            }
        }
    }

    private fun check() {
        root = null
        thread { val r = Status.hasRoot(); runOnUiThread { root = r } }
    }

    @Composable
    private fun Screen(prefs: SharedPreferences?) {
        val lsp = Status.moduleActive() && prefs != null
        Column(Modifier.systemBarsPadding().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("TweakDeck", fontSize = 40.sp, fontWeight = FontWeight.Black)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Light("Root", root, Modifier.weight(1f))
                Light("LSPosed", lsp, Modifier.weight(1f))
            }
            OutlinedButton({ check() }, Modifier.fillMaxWidth()) { Text("Проверить root снова") }
            if (root == true && lsp) Tweaks(prefs!!)
            else if (root != null) Text(
                (if (root != true) "Выдайте приложению root в менеджере root.\n" else "") +
                (if (!lsp) "Включите модуль в LSPosed, отметьте лаунчер и перезапустите приложение." else ""))
        }
    }

    @Composable
    private fun Light(name: String, on: Boolean?, m: Modifier) {
        val color = when (on) { true -> Ok; false -> Bad; null -> Color.Gray }
        Column(m.background(Panel, RoundedCornerShape(20.dp)).padding(16.dp)) {
            Box(Modifier.fillMaxWidth().height(6.dp).background(color, RoundedCornerShape(3.dp)))
            Spacer(Modifier.height(16.dp))
            Text(name, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(when (on) { true -> "Включён"; false -> "Нет доступа"; null -> "Проверка…" }, color = color)
        }
    }

    @Composable
    private fun Tweaks(prefs: SharedPreferences) {
        var scale by remember { mutableFloatStateOf(prefs.getInt("scale", 100).toFloat()) }
        var hide by remember { mutableStateOf(prefs.getBoolean("hideLabels", false)) }
        Text("Размер иконок: ${scale.toInt()}%")
        Slider(scale, { scale = it }, valueRange = 70f..130f)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Скрыть подписи", Modifier.padding(top = 12.dp))
            Switch(hide, { hide = it })
        }
        Button({
            prefs.edit().putInt("scale", scale.toInt()).putBoolean("hideLabels", hide).commit()
            thread { Status.su("am force-stop com.android.launcher") }
        }, Modifier.fillMaxWidth()) { Text("Применить и перезапустить лаунчер") }
    }
}
