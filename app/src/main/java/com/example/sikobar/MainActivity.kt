package com.example.sikobar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.sikobar.ui.AppViewModel
import com.example.sikobar.ui.SikobarApp
import com.example.sikobar.ui.theme.SIKOBARTheme

class MainActivity : ComponentActivity() {

    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SIKOBARTheme {
                SikobarApp(viewModel)
            }
        }
    }
}
