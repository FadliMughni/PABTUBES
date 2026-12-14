package com.example.sikobar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.sikobar.ui.SikobarApp
import com.example.sikobar.ui.theme.SIKOBARTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as StokWarungApplication).container
        setContent {
            SIKOBARTheme {
                SikobarApp(container)
            }
        }
    }
}
