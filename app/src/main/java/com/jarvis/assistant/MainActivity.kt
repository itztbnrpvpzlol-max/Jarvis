package com.jarvis.assistant

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.launch
import java.util.Locale

private val Void = Color(0xFF050A10)
private val Panel = Color(0xFF0C1822)
private val Cyan = Color(0xFF36D9E8)
private data class Message(val from: String, val text: String)

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var onRecognized: ((String) -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        setContent { JarvisScreen(
            onSpeak = { speak(it) },
            onListen = { callback -> listen(callback) },
            hasRecognizer = SpeechRecognizer.isRecognitionAvailable(this)
        ) }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) tts?.language = Locale.getDefault()
    }

    private fun speak(text: String) {
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jarvis-response")
    }

    private fun listen(callback: (String) -> Unit) {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            callback("Speech recognition is unavailable on this device.")
            return
        }
        onRecognized = callback
        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this).also { recognizer ->
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {}
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onError(error: Int) { callback("I couldn't hear that. Please try again.") }
                override fun onResults(results: Bundle?) {
                    val phrase = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                    if (phrase != null) callback(phrase)
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            }
            recognizer.startListening(intent)
        }
    }

    override fun onDestroy() {
        speechRecognizer?.destroy()
        tts?.shutdown()
        super.onDestroy()
    }
}

@Composable
private fun JarvisScreen(
    onSpeak: (String) -> Unit,
    onListen: ((String) -> Unit) -> Unit,
    hasRecognizer: Boolean
) {
    var listening by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("SYSTEM STANDBY") }
    var input by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf(Message("JARVIS", "Good evening. JARVIS systems are online. How may I assist you?")) }
    val scope = rememberCoroutineScope()

    fun process(phrase: String) {
        listening = false
        val cleaned = phrase.trim()
        if (cleaned.isBlank()) { status = "SYSTEM STANDBY"; return }
        if (cleaned.equals("hey jarvis", true) || cleaned.startsWith("hey jarvis ", true)) {
            val command = cleaned.removePrefix("Hey Jarvis").trim().ifBlank { "I'm listening." }
            messages.add(Message("YOU", command))
            val reply = if (command == "I'm listening.") "At your service." else "I heard you say: $command. Connect an AI API in Settings to enable intelligent responses."
            messages.add(Message("JARVIS", reply))
            onSpeak(reply)
        } else {
            messages.add(Message("YOU", cleaned))
            val reply = "Say “Hey Jarvis” to get my attention."
            messages.add(Message("JARVIS", reply))
            onSpeak(reply)
        }
        status = "SYSTEM STANDBY"
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Void, surface = Panel, primary = Cyan,
        onBackground = Color(0xFFE7F8FC), onSurface = Color(0xFFE7F8FC)
    )) {
        Column(Modifier.fillMaxSize().background(Void).padding(20.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("STARK INDUSTRIES", color = Cyan, fontSize = 11.sp, letterSpacing = 3.sp)
                    Text("J.A.R.V.I.S.", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Light, letterSpacing = 5.sp)
                }
                Text("ONLINE", color = Cyan, fontSize = 11.sp)
            }
            Spacer(Modifier.height(24.dp))
            Box(Modifier.fillMaxWidth().weight(0.85f), contentAlignment = Alignment.Center) {
                Box(Modifier.size(210.dp).background(Panel, CircleShape), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(174.dp).background(Color(0xFF102B37), CircleShape), contentAlignment = Alignment.Center) {
                        Text("J", color = Cyan, fontSize = 94.sp, fontWeight = FontWeight.Thin)
                    }
                }
                Column(Modifier.align(Alignment.BottomCenter), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(status, color = Cyan, fontSize = 12.sp, letterSpacing = 2.sp)
                    Text("VOICE INTERFACE", color = Color.Gray, fontSize = 10.sp, letterSpacing = 2.sp)
                }
            }
            Text("COMMUNICATION LOG", color = Cyan, fontSize = 11.sp, letterSpacing = 2.sp)
            LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(vertical = 10.dp)) {
                items(messages) { message ->
                    Column(Modifier.fillMaxWidth().padding(vertical = 5.dp).background(Panel, RoundedCornerShape(10.dp)).padding(12.dp)) {
                        Text(message.from, color = Cyan, fontSize = 10.sp, letterSpacing = 1.sp)
                        Text(message.text, color = Color.White, fontSize = 14.sp)
                    }
                }
            }
            OutlinedTextField(value = input, onValueChange = { input = it }, modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Say “Hey Jarvis”...") }, singleLine = true)
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = {
                    if (!hasRecognizer) { status = "SPEECH RECOGNITION UNAVAILABLE"; return@Button }
                    listening = true
                    status = "LISTENING..."
                    onListen { result -> process(result) }
                }, modifier = Modifier.weight(1f)) {
                    Text(if (listening) "LISTENING..." else "ACTIVATE VOICE")
                }
                Button(onClick = { process(input); input = "" }, modifier = Modifier.weight(1f)) { Text("SEND") }
            }
            Text("MICROPHONE ACTIVE ONLY DURING VOICE ACTIVATION", color = Color.Gray, fontSize = 9.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 12.dp))
        }
    }
}
