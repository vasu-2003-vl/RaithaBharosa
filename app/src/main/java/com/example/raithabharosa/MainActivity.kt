package com.example.raithabharosa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.raithabharosa.navigation.NavGraph
import com.example.raithabharosa.ui.theme.RaithaBharosaTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            RaithaBharosaTheme {
                NavGraph()
            }
        }
    }
}