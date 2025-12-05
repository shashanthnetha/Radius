package com.shashanthnetha.radius

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shashanthnetha.radius.ui.theme.chat.*
import com.shashanthnetha.radius.ui.theme.RadiusTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val database = (application as RadiusApplication).database

        setContent {
            RadiusTheme {
                RequirePermissions {
                    val viewModel: ChatViewModel = viewModel(factory = ChatViewModelFactory(application, database.messageDao()))
                    var currentScreen by remember { mutableStateOf(0) }

                    LaunchedEffect(Unit) {
                        if (viewModel.isUserLoggedIn.value) currentScreen = 1
                    }

                    when (currentScreen) {
                        0 -> WelcomeScreen(onJoinClick = { name -> viewModel.joinChat(name); currentScreen = 1 })
                        1 -> HomeScreen(viewModel = viewModel, onDeviceClick = { currentScreen = 2 })
                        2 -> {
                            BackHandler { currentScreen = 1 }
                            ChatScreen(viewModel = viewModel, onBack = { currentScreen = 1 })
                        }
                    }
                }
            }
        }
    }
}