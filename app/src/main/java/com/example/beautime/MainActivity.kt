package com.example.beautime

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.beautime.ui.theme.BeauTimeTheme
import com.example.beautime.view.controllNavigasi.HostNavigasi

class MainActivity : ComponentActivity() {

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {

            BeauTimeTheme {

                HostNavigasi()
            }
        }
    }
}