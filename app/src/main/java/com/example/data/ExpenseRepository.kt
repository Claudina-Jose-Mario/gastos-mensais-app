package com.example.data

import com.example.model.Expense
import com.example.model.ExpenseCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ExpenseRepository(private val expenseDao: ExpenseDao) {
  fun observeExpenses(): Flow<List<Expense>> =
    expenseDao.observeAllExpenses().map { entities ->
      entities.map { entity ->
        Expense(
          id = entity.id,
          description = entity.description,
          amountCentavos = entity.amountCentavos,
          category = ExpenseCategory.fromKey(entity.category),
          year = entity.year,
          month = entity.month,
          day = entity.day,
          dateMillis = entity.dateMillis,
          createdAtMillis = entity.createdAtMillis,
        )
      }
    }

  suspend fun addExpense(
    description: String,
    amountCentavos: Long,
    category: ExpenseCategory,
    year: Int,
    month: Int,
    day: Int,
    dateMillis: Long,
  ) {
    expenseDao.insertExpense(
      ExpenseEntity(
        description = description.trim(),
        amountCentavos = amountCentavos,
        category = category.name,
        year = year,
        month = month,
        day = day,
        dateMillis = dateMillis,
      )
    )
  }

  suspend fun deleteExpense(id: Long) {
    expenseDao.deleteExpenseById(id)
  }

  suspend fun clearAll() {
    expenseDao.clearAllExpenses()
  }
}
