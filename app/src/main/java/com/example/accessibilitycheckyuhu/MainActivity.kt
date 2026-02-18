package com.example.accessibilitycheckyuhu

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.example.accessibilitycheckyuhu.ui.theme.AccessibilityCheckYuhuTheme

data class AccessibilityEventInfo(val capturedText: String, val packageName: String)

class MainActivity : ComponentActivity() {

    private lateinit var accessibilityEventReceiver: BroadcastReceiver
    private var eventList by mutableStateOf<List<AccessibilityEventInfo>>(emptyList())
    private val listState = LazyListState()

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        /**
         * enable code di bawah yntyj overlay
         * ***/

        if (Settings.canDrawOverlays(this)) {
            startService(Intent(this, OverlayServices::class.java))
        } else {
            // Minta izin ke user
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
            startActivity(intent)
        }

        /**
         * enable code di bawah untuk delegation key logger
         * ***/

        accessibilityEventReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                intent?.let {
                    val capturedText = it.getStringExtra("captured_text") ?: "N/A"
                    val packageName = it.getStringExtra("package_from") ?: "N/A"
                    eventList = eventList + AccessibilityEventInfo(capturedText, packageName)
                }
            }
        }

        val filter = IntentFilter("com.example.accessibilitycheckyuhu.ACCESSIBILITY_EVENT")
        registerReceiver(accessibilityEventReceiver, filter, RECEIVER_EXPORTED) // For Android 14+
        // For older Android versions, use: registerReceiver(accessibilityEventReceiver, filter)

        setContent {
            LaunchedEffect(eventList.size) {
                if (eventList.isNotEmpty()) {
                    listState.animateScrollToItem(eventList.size - 1)
                }
            }

            AccessibilityCheckYuhuTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AccessibilityEventList(
                        events = eventList,
                        listState = listState,
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
fun AccessibilityEventList(events: List<AccessibilityEventInfo>, listState: LazyListState, modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier, state = listState) {
        items(events) { event ->
            Text(text = "Captured: ${event.capturedText}, From: ${event.packageName}")
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )

}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    AccessibilityCheckYuhuTheme {
        AccessibilityEventList(
            listState = remember { LazyListState() },
            events = listOf(
                AccessibilityEventInfo("Hello", "com.example.app1"),
                AccessibilityEventInfo("World", "com.example.app2")
            )
        )
    }
}



