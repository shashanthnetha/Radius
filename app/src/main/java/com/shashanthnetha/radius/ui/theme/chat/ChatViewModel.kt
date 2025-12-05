package com.shashanthnetha.radius.ui.theme.chat

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.shashanthnetha.radius.data.BluetoothManager
import com.shashanthnetha.radius.data.Device
import com.shashanthnetha.radius.data.UserStore
import com.shashanthnetha.radius.data.local.Message
import com.shashanthnetha.radius.data.local.MessageDao
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream

class ChatViewModel(
    private val application: Application,
    private val dao: MessageDao
) : AndroidViewModel(application) {

    val allMessages = dao.getAllMessages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val userStore = UserStore(application)
    var isUserLoggedIn = mutableStateOf(userStore.getUsername() != null)
    var nearbyDevices = mutableStateOf<List<Device>>(emptyList())

    private val bluetoothManager = BluetoothManager(
        context = application,
        onMessageReceived = { senderName, content, type ->
            val finalType = if (type == "TXT") "text" else "image"
            val imageUri = if (type == "IMG") content else null
            val textContent = if (type == "TXT") content else "Image"

            val newMessage = Message(
                content = textContent, senderName = senderName, timestamp = System.currentTimeMillis(),
                isFromMe = false, type = finalType, imageUri = imageUri
            )
            viewModelScope.launch { dao.insertMessage(newMessage) }
        },
        onDeviceListChange = { devices -> nearbyDevices.value = devices }
    )

    init {
        userStore.getUsername()?.let { name -> bluetoothManager.startRadio(name) }
    }

    fun joinChat(name: String) {
        userStore.saveUsername(name)
        isUserLoggedIn.value = true
        bluetoothManager.startRadio(name)
    }

    fun sendMessage(text: String) {
        val myName = userStore.getUsername() ?: "Me"
        val newMessage = Message(content = text, senderName = myName, timestamp = System.currentTimeMillis(), isFromMe = true)
        viewModelScope.launch { dao.insertMessage(newMessage) }
        bluetoothManager.broadcastMessage(myName, text)
    }

    fun sendImage(uri: Uri) {
        val myName = userStore.getUsername() ?: "Me"
        try {
            val inputStream = application.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            val stream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 50, stream)
            val encoded = Base64.encodeToString(stream.toByteArray(), Base64.DEFAULT)

            val newMessage = Message(content = "Image", senderName = myName, timestamp = System.currentTimeMillis(), isFromMe = true, type = "image", imageUri = encoded)
            viewModelScope.launch { dao.insertMessage(newMessage) }
            bluetoothManager.broadcastImage(myName, encoded)
        } catch (e: Exception) { e.printStackTrace() }
    }

    override fun onCleared() {
        super.onCleared()
        bluetoothManager.killRadio()
    }
}

class ChatViewModelFactory(private val app: Application, private val dao: MessageDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T = ChatViewModel(app, dao) as T
}