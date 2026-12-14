package com.example.sikobar

import android.app.Application
import com.example.sikobar.data.AppContainer

class StokWarungApplication : Application() {
    val container by lazy { AppContainer(this) }
}
