package com.shashanthnetha.radius.ui.theme.chat

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shashanthnetha.radius.data.local.Message
import com.shashanthnetha.radius.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(viewModel: ChatViewModel, onBack: () -> Unit) {
    val messages by viewModel.allMessages.collectAsState(initial = emptyList())
    var textInput by remember { mutableStateOf("") }
    val photoPickerLauncher = rememberLauncherForActivityResult(contract = ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.sendImage(uri)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Group Chat", fontSize = 18.sp) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = Color.White) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = RadiusGreen, titleContentColor = Color.White)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(ChatBackground)) {
            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth().padding(8.dp), reverseLayout = true) {
                items(messages) { message ->
                    val isMe = message.isFromMe
                    val time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(message.timestamp))
                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalAlignment = if (isMe) Alignment.End else Alignment.Start) {
                        Surface(
                            color = if (isMe) ChatBubbleSelf else ChatBubbleOther,
                            shape = RoundedCornerShape(8.dp),
                            shadowElevation = 1.dp,
                            modifier = Modifier.widthIn(max = 300.dp)
                        ) {
                            Column(modifier = Modifier.padding(4.dp)) {
                                if (!isMe) Text(message.senderName, fontSize = 11.sp, color = RadiusGreen, modifier = Modifier.padding(start = 8.dp))
                                if (message.type == "image" && message.imageUri != null) {
                                    val bitmap = remember(message.imageUri) {
                                        try {
                                            val bytes = Base64.decode(message.imageUri, Base64.DEFAULT)
                                            BitmapFactory.decodeByteArray(bytes, 0, bytes.size).asImageBitmap()
                                        } catch (e: Exception) { null }
                                    }
                                    if (bitmap != null) Image(bitmap = bitmap, contentDescription = null, modifier = Modifier.height(200.dp).fillMaxWidth(), contentScale = ContentScale.Crop)
                                } else {
                                    Text(text = message.content, modifier = Modifier.padding(8.dp), fontSize = 16.sp)
                                }
                                Text(text = time, fontSize = 10.sp, color = Color.Gray, modifier = Modifier.align(Alignment.End))
                            }
                        }
                    }
                }
            }
            Row(modifier = Modifier.background(Color.Transparent).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                    Icon(Icons.Default.Image, "Photo", tint = RadiusGreen)
                }
                TextField(
                    value = textInput, onValueChange = { textInput = it },
                    modifier = Modifier.weight(1f), placeholder = { Text("Message") },
                    colors = TextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White)
                )
                IconButton(onClick = { if (textInput.isNotBlank()) { viewModel.sendMessage(textInput); textInput = "" } }) {
                    Icon(Icons.AutoMirrored.Filled.Send, "Send", tint = RadiusGreen)
                }
            }
        }
    }
}