package com.eoza.studio

import android.Manifest
import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Ink = Color(0xFF030305)
private val Panel = Color(0xFF0D0D12)
private val Violet = Color(0xFF9B5CFF)
private val Cyan = Color(0xFF36D9E8)
private val Pink = Color(0xFFFF4FA3)
private val Lime = Color(0xFFB7F36B)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { EOZAApp(this) }
    }
}

private data class AudioTake(val file: File) {
    val name: String get() = file.nameWithoutExtension
    val sizeLabel: String get() = String.format(Locale.getDefault(), "%.1f MB", file.length() / 1_048_576f)
}

private fun recordingsDir(context: Context): File =
    File(context.filesDir, "recordings").apply { mkdirs() }

private fun loadTakes(context: Context): List<AudioTake> =
    recordingsDir(context).listFiles()
        ?.filter { it.isFile && (it.extension == "m4a" || it.extension == "mp3" || it.extension == "wav") }
        ?.sortedByDescending { it.lastModified() }
        ?.map { AudioTake(it) } ?: emptyList()

@Composable
fun EOZAApp(context: Context) {
    var page by remember { mutableStateOf("Accueil") }
    var takes by remember { mutableStateOf(loadTakes(context)) }
    MaterialTheme(colorScheme = darkColorScheme(background = Ink, surface = Panel, surfaceVariant = Color(0xFF15151D), primary = Violet, secondary = Cyan, tertiary = Pink, onBackground = Color.White, onSurface = Color.White)) {
        Scaffold(
            containerColor = Ink,
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF08080C), contentColor = Color.White) {
                    listOf("Accueil", "Studio", "Effets", "Réglages").forEach { item ->
                        NavigationBarItem(
                            selected = page == item,
                            onClick = { page = item },
                            icon = {
                                Icon(when (item) {
                                    "Studio" -> Icons.Default.MusicNote
                                    "Effets" -> Icons.Default.GraphicEq
                                    "Réglages" -> Icons.Default.Settings
                                    else -> Icons.Default.Home
                                }, contentDescription = item)
                            },
                            label = { Text(item) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = Cyan, selectedTextColor = Cyan, indicatorColor = Color(0xFF20202C), unselectedIconColor = Color(0xFF777783), unselectedTextColor = Color(0xFF777783))
                        )
                    }
                }
            }
        ) { padding ->
            when (page) {
                "Studio" -> StudioScreen(context, takes, { takes = loadTakes(context) }, Modifier.padding(padding))
                "Effets" -> EffectsScreen(Modifier.padding(padding))
                "Réglages" -> SettingsScreen(Modifier.padding(padding))
                else -> HomeScreen(takes.size, Modifier.padding(padding)) { page = "Studio" }
            }
        }
    }
}

@Composable
fun HomeScreen(takeCount: Int, modifier: Modifier = Modifier, openStudio: () -> Unit) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Spacer(Modifier.height(18.dp))
        Text("EOZA", color = Cyan, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
        Text("STUDIO", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Black)
        Text("Ton son. Ton studio. Tes règles.", color = Color(0xFF9B9BA8))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Waves, contentDescription = null, tint = Violet, modifier = Modifier.size(16.dp))
            Text("OFFLINE AUDIO WORKSPACE", color = Color(0xFF777783), fontSize = 10.sp, letterSpacing = 1.5.sp)
        }
        Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Violet, Pink, Color(0xFF392C83))), RoundedCornerShape(24.dp)).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("PRÊT À ENREGISTRER ?", color = Color.White, fontWeight = FontWeight.Bold)
            Text("Enregistre une prise vocale directement sur ton téléphone.", color = Color.White)
            Button(onClick = openStudio, colors = ButtonDefaults.buttonColors(containerColor = Ink)) {
                Icon(Icons.Default.Mic, null)
                Spacer(Modifier.width(8.dp))
                Text("Ouvrir le studio")
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.FolderOpen, contentDescription = null, tint = Cyan)
            Spacer(Modifier.width(8.dp))
            Text("TES ENREGISTREMENTS", color = Color.LightGray, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        }
        InfoCard("$takeCount prise(s) sauvegardée(s)", "Tes fichiers restent sur cet appareil.", Violet)
        Text("PROCHAINE ÉTAPE", color = Color.LightGray, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        InfoCard("Multipiste & effets", "La base d'enregistrement est en cours de construction.", Cyan)
    }
}

@Composable
fun StudioScreen(context: Context, takes: List<AudioTake>, refreshTakes: () -> Unit, modifier: Modifier = Modifier) {
    var recording by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Prêt à enregistrer") }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var currentFile by remember { mutableStateOf<File?>(null) }
    var playingFile by remember { mutableStateOf<String?>(null) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    val scope = rememberCoroutineScope()

    fun stopPlayback() {
        try { player?.stop() } catch (_: Exception) {}
        try { player?.release() } catch (_: Exception) {}
        player = null
        playingFile = null
    }

    fun startRecording() {
        try {
            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val output = File(recordingsDir(context), "EOZA_$stamp.m4a")
            val newRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(context) else MediaRecorder()
            newRecorder.setAudioSource(MediaRecorder.AudioSource.MIC)
            newRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            newRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            newRecorder.setAudioSamplingRate(44100)
            newRecorder.setAudioEncodingBitRate(128000)
            newRecorder.setOutputFile(output.absolutePath)
            newRecorder.prepare()
            newRecorder.start()
            recorder = newRecorder
            currentFile = output
            recording = true
            status = "Enregistrement en cours…"
        } catch (e: Exception) {
            recorder?.release()
            recorder = null
            recording = false
            status = "Erreur micro : ${e.localizedMessage ?: "impossible de démarrer"}"
        }
    }

    fun stopRecording() {
        try {
            recorder?.stop()
            status = "Prise sauvegardée"
        } catch (_: Exception) {
            currentFile?.delete()
            status = "Prise trop courte, recommence"
        } finally {
            recorder?.release()
            recorder = null
            currentFile = null
            recording = false
            refreshTakes()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startRecording() else status = "Autorise le micro pour enregistrer."
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        val name = "IMPORT_${System.currentTimeMillis()}_${uri.lastPathSegment?.substringAfterLast('/')?.take(30) ?: "audio"}"
                        val target = File(recordingsDir(context), if (name.contains('.')) name else "$name.audio")
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            target.outputStream().use { output -> input.copyTo(output) }
                        } ?: error("Fichier inaccessible")
                    }
                    refreshTakes()
                    status = "Audio importé dans tes prises"
                } catch (e: Exception) {
                    status = "Import impossible : ${e.localizedMessage}"
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try { recorder?.stop() } catch (_: Exception) {}
            try { recorder?.release() } catch (_: Exception) {}
            try { player?.release() } catch (_: Exception) {}
        }
    }

    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Headphones, contentDescription = null, tint = Cyan)
            Spacer(Modifier.width(8.dp))
            Text("EOZA / STUDIO", color = Cyan, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
        }
        Text("Session vocale", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("ENREGISTREMENT", color = Color.LightGray, fontWeight = FontWeight.Bold)
            Box(Modifier.fillMaxWidth().height(64.dp).background(Color(0xFF111118), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                Text(if (recording) "●  REC" else "●  ●  ●  ●  ●  ●  ●  ●", color = if (recording) Pink else Cyan, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Text(status, color = if (recording) Pink else Color.LightGray, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        if (recording) stopRecording()
                        else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = if (recording) Pink else Violet)
                ) {
                    Icon(if (recording) Icons.Default.Stop else Icons.Default.Mic, null)
                    Text(if (recording) " Arrêter" else " Enregistrer")
                }
                OutlinedButton(
                    onClick = { importLauncher.launch(arrayOf("audio/*")) },
                    modifier = Modifier.weight(1f),
                    enabled = !recording
                ) { Text("Importer audio") }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("MES FICHIERS AUDIO", color = Color.LightGray, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, modifier = Modifier.weight(1f))
            Text("${takes.size} fichier(s)", color = Color.Gray, fontSize = 12.sp)
        }
        if (takes.isEmpty()) {
            InfoCard("Aucune prise pour le moment", "Appuie sur Enregistrer pour créer ta première voix.", Cyan)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                items(takes, key = { it.file.absolutePath }) { take ->
                    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(take.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text(take.sizeLabel, color = Color.Gray, fontSize = 11.sp)
                            }
                            IconButton(onClick = {
                                if (playingFile == take.file.absolutePath) {
                                    stopPlayback()
                                } else {
                                    stopPlayback()
                                    try {
                                        player = MediaPlayer().apply {
                                            setDataSource(take.file.absolutePath)
                                            setOnCompletionListener { stopPlayback() }
                                            prepare()
                                            start()
                                        }
                                        playingFile = take.file.absolutePath
                                    } catch (e: Exception) {
                                        stopPlayback()
                                        status = "Lecture impossible pour ce fichier"
                                    }
                                }
                            }) {
                                Icon(if (playingFile == take.file.absolutePath) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = "Lire", tint = Cyan)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EffectsScreen(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.GraphicEq, contentDescription = null, tint = Pink)
            Spacer(Modifier.width(8.dp))
            Text("EOZA / VOCAL FX", color = Pink, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
        }
        Text("Ta couleur vocale", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        InfoCard("Correction de tonalité", "Mode naturel et robotique — à connecter au moteur DSP", Cyan)
        InfoCard("Égaliseur", "Graves • Médiums • Aigus — module à venir", Violet)
        InfoCard("Reverb & Delay", "Espace et profondeur — module à venir", Pink)
        InfoCard("Compression", "Contrôle dynamique — module à venir", Lime)
        Text("Les effets ne modifient pas encore le son. La priorité actuelle est une capture vocale fiable.", color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("EOZA / CONFIGURATION", color = Cyan, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
        Text("Performance & audio", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        InfoCard("Mode économie", "Optimisation CPU prévue pour les téléphones modestes", Lime)
        InfoCard("Qualité d'enregistrement", "AAC • 44,1 kHz • 128 kbit/s", Violet)
        InfoCard("Sauvegarde locale", "Les prises sont conservées dans le stockage privé de l'application.", Cyan)
        InfoCard("Services connectés", "Aucun compte ni connexion requis pour enregistrer.", Pink)
    }
}

@Composable
fun InfoCard(title: String, subtitle: String, accent: Color, modifier: Modifier = Modifier) {
    Card(modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(9.dp).background(accent, RoundedCornerShape(50)))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, color = Color.White, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}
