package com.fantom.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.fantom.app.MainViewModel
import com.fantom.app.ui.theme.FantomYellow
import java.io.File

@Composable
fun SendSnapScreen(
    viewModel: MainViewModel,
    onDone: () -> Unit
) {
    val friends by viewModel.friends.collectAsState()
    var selected by remember { mutableStateOf(setOf<Long>()) }
    val snapPath = viewModel.pendingSnapPath

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onDone) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour", tint = Color.White)
            }
            Text("Envoyer à…", color = Color.White, fontSize = 20.sp)
        }

        if (snapPath != null && File(snapPath).exists()) {
            AsyncImage(
                model = File(snapPath),
                contentDescription = "Snap à envoyer",
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(16.dp)
            )
        } else {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Aperçu indisponible", color = Color(0xFF8A8A8A))
            }
        }

        Text(
            "Mes amis",
            color = Color(0xFF8A8A8A),
            fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        ) {
            items(friends, key = { it.id }) { friend ->
                val isSelected = friend.id in selected
                Row(
                    modifier = Modifier
                        .padding(6.dp)
                        .clickable {
                            selected = if (isSelected) selected - friend.id else selected + friend.id
                        }
                        .background(
                            if (isSelected) Color(0xFF1F2A1F) else Color(0xFF161616),
                            RoundedCornerShape(14.dp)
                        )
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FriendAvatar(friend, size = 40)
                    Text(
                        friend.name,
                        color = Color.White,
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f)
                    )
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .background(FantomYellow, androidx.compose.foundation.shape.CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = "Sélectionné",
                                tint = Color.Black,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = {
                snapPath?.let { viewModel.sendSnap(selected.toList(), it) }
                viewModel.pendingSnapPath = null
                onDone()
            },
            enabled = selected.isNotEmpty() && snapPath != null,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = FantomYellow,
                contentColor = Color.Black,
                disabledContainerColor = Color(0xFF3A3A3A),
                disabledContentColor = Color(0xFF8A8A8A)
            )
        ) {
            Text("Envoyer à ${selected.size} ami${if (selected.size > 1) "s" else ""}")
        }
    }
}
