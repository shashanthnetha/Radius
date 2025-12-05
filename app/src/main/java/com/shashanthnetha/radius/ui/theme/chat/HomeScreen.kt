package com.shashanthnetha.radius.ui.theme.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shashanthnetha.radius.ui.theme.RadiusGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: ChatViewModel, onDeviceClick: () -> Unit) {
    val devices = viewModel.nearbyDevices.value

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Radius", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = RadiusGreen, titleContentColor = Color.White)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(Color.White)) {
            if (devices.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = RadiusGreen)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Scanning for nearby devices...", color = Color.Gray)
                    }
                }
            } else {
                LazyColumn {
                    item { Text("NEARBY (${devices.size})", fontSize = 14.sp, color = RadiusGreen, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp)) }
                    items(devices) { device ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { onDeviceClick() }.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(50.dp).clip(CircleShape).background(Color.LightGray), contentAlignment = Alignment.Center) {
                                Text(text = device.name.take(1).uppercase(), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(text = device.name, fontSize = 17.sp, fontWeight = FontWeight.Medium)
                                Text(text = "Tap to chat", fontSize = 14.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }
}