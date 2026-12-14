package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.ExpenseRepository
import com.example.ui.GastosMensaisApp
import com.example.ui.theme.GastosMensaisTheme
import com.example.viewmodel.ExpenseViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val database = AppDatabase.getInstance(applicationContext)
    val repository = ExpenseRepository(database.expenseDao())

    setContent {
      GastosMensaisTheme {
        val viewModel: ExpenseViewModel =
          viewModel(factory = ExpenseViewModel.Factory(repository))
        GastosMensaisApp(viewModel = viewModel)
      }
    }
  }
}
