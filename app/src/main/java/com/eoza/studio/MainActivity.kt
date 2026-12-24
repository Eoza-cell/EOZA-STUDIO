package com.eoza.studio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF101018)
private val Panel = Color(0xFF1B1B29)
private val Violet = Color(0xFF9B5CFF)
private val Cyan = Color(0xFF36D9E8)
private val Pink = Color(0xFFFF4FA3)
private val Lime = Color(0xFFB7F36B)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { EOZAApp() }
    }
}

@Composable
fun EOZAApp() {
    var page by remember { mutableStateOf("Accueil") }
    MaterialTheme(colorScheme = darkColorScheme(background = Ink, surface = Panel, primary = Violet, secondary = Cyan, tertiary = Pink)) {
        Scaffold(
            containerColor = Ink,
            bottomBar = {
                NavigationBar(containerColor = Panel) {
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
                            label = { Text(item) }
                        )
                    }
                }
            }
        ) { padding ->
            when (page) {
                "Studio" -> StudioScreen(Modifier.padding(padding))
                "Effets" -> EffectsScreen(Modifier.padding(padding))
                "Réglages" -> SettingsScreen(Modifier.padding(padding))
                else -> HomeScreen(Modifier.padding(padding)) { page = "Studio" }
            }
        }
    }
}

@Composable
fun HomeScreen(modifier: Modifier = Modifier, openStudio: () -> Unit) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Spacer(Modifier.height(18.dp))
        Text("EOZA", color = Cyan, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
        Text("STUDIO", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Black)
        Text("Your sound. Your studio. Your rules.", color = Color.LightGray)
        Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Violet, Pink, Color(0xFF392C83))), RoundedCornerShape(24.dp)).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("PRÊT À ENREGISTRER ?", color = Color.White, fontWeight = FontWeight.Bold)
            Text("Lance une session et construis ton prochain morceau.", color = Color.White)
            Button(onClick = openStudio, colors = ButtonDefaults.buttonColors(containerColor = Ink)) {
                Icon(Icons.Default.Mic, null)
                Spacer(Modifier.width(8.dp))
                Text("Ouvrir le studio")
            }
        }
        Text("TES PROJETS", color = Color.LightGray, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        InfoCard("Aucun projet pour le moment", "Tes morceaux apparaîtront ici.", Violet)
        Text("ACCÈS RAPIDE", color = Color.LightGray, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            InfoCard("Enregistrer", "Nouvelle prise vocale", Cyan, Modifier.weight(1f))
            InfoCard("Mes presets", "Couleurs vocales", Pink, Modifier.weight(1f))
        }
    }
}

@Composable
fun StudioScreen(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("STUDIO", color = Cyan, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
        Text("Nouvelle session", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("TIMELINE", color = Color.LightGray, fontWeight = FontWeight.Bold)
            Track("INSTRUMENTAL", Violet)
            Track("VOIX PRINCIPALE", Cyan)
            Track("DOUBLAGE / AD-LIBS", Pink)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = {}, modifier = Modifier.weight(1f)) { Icon(Icons.Default.Mic, null); Text(" Enregistrer") }
            OutlinedButton(onClick = {}, modifier = Modifier.weight(1f)) { Text("Importer audio") }
        }
        Text("Prototype : les commandes audio seront connectées au moteur natif dans le prochain jalon.", color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable
fun EffectsScreen(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("VOCAL FX", color = Pink, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
        Text("Ta couleur vocale", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        InfoCard("Correction de tonalité", "Mode naturel et robotique", Cyan)
        InfoCard("Égaliseur", "Graves • Médiums • Aigus", Violet)
        InfoCard("Reverb & Delay", "Espace et profondeur", Pink)
        InfoCard("Compression", "Contrôle dynamique", Lime)
        Text("Les effets affichés sont des modules prévus, pas encore des traitements audio actifs.", color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("RÉGLAGES", color = Cyan, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
        Text("Performance & audio", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        InfoCard("Mode économie", "Réduire la charge CPU sur les téléphones modestes", Lime)
        InfoCard("Qualité d'enregistrement", "Fréquence et format audio", Violet)
        InfoCard("Sauvegarde locale", "Projets stockés sur l'appareil", Cyan)
        InfoCard("Services connectés", "Facultatifs et désactivables", Pink)
    }
}

@Composable
fun Track(label: String, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth().height(30.dp).background(color.copy(alpha = .12f), RoundedCornerShape(7.dp)).padding(5.dp), horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
            repeat(28) { i ->
                Box(Modifier.weight(1f).fillMaxHeight(if (i % 4 == 0) .9f else if (i % 3 == 0) .4f else .65f).background(color.copy(alpha = .8f), RoundedCornerShape(2.dp)))
            }
        }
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
