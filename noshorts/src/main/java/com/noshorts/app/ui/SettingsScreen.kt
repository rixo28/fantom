package com.noshorts.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noshorts.app.MainViewModel
import com.noshorts.app.Settings
import com.noshorts.app.ui.theme.NoShortsRed
import com.noshorts.app.ui.theme.TextDim

private val REGIONS = listOf(
    "FR" to "France",
    "BE" to "Belgique",
    "CA" to "Canada",
    "CH" to "Suisse",
    "US" to "États-Unis",
    "GB" to "Royaume-Uni"
)

@Composable
fun SettingsScreen(viewModel: MainViewModel) {
    val initial = viewModel.currentSettings()
    var apiKey by remember { mutableStateOf(initial.apiKey) }
    var filterShorts by remember { mutableStateOf(initial.filterShorts) }
    var region by remember { mutableStateOf(initial.region) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text("Réglages", fontSize = 22.sp, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(20.dp))

        Text("Clé API YouTube Data v3", fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = apiKey,
            onValueChange = { apiKey = it },
            singleLine = true,
            placeholder = { Text("AIza…", color = TextDim) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NoShortsRed,
                cursorColor = NoShortsRed
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "Stockée uniquement sur cet appareil (SharedPreferences). Crée-la gratuitement sur console.cloud.google.com : active « YouTube Data API v3 » puis génère une clé.",
            color = TextDim,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 6.dp)
        )

        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Masquer les vidéos ≤ 60 s", fontWeight = FontWeight.SemiBold)
                Text(
                    "Filtre anti-Shorts : exclut le format vertical court des résultats et des catégories. Recommandé.",
                    color = TextDim,
                    fontSize = 12.sp
                )
            }
            Switch(
                checked = filterShorts,
                onCheckedChange = { filterShorts = it },
                colors = SwitchDefaults.colors(checkedTrackColor = NoShortsRed)
            )
        }

        Spacer(Modifier.height(24.dp))

        Text("Pays du contenu « À la une »", fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(10.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            REGIONS.forEach { (code, _) ->
                FilterChip(
                    selected = region == code,
                    onClick = { region = code },
                    label = { Text(code) }
                )
            }
        }

        Spacer(Modifier.height(32.dp))

        Button(
            onClick = { viewModel.saveSettings(Settings(apiKey, filterShorts, region)) },
            colors = ButtonDefaults.buttonColors(containerColor = NoShortsRed),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Enregistrer", fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Cette application ne contient ni bouton Shorts, ni onglet Shorts, " +
                "ni défilement vertical de vidéos courtes — par conception.",
            color = TextDim,
            fontSize = 12.sp
        )
    }
}
