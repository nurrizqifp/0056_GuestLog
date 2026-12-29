package com.rizqi.guestlog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.rizqi.guestlog.ui.theme.GuestLogTheme
import com.rizqi.guestlog.uicontroller.GuestLogApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GuestLogTheme {
                GuestLogApp()
            }
        }
    }
}
