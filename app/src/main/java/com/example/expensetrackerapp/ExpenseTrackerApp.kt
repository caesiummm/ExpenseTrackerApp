package com.example.expensetrackerapp

import android.app.Application
import com.example.expensetrackerapp.core.AppContainer

class ExpenseTrackerApp : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
