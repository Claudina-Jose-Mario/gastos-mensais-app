package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class ExpenseEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val description: String,
  val amountCentavos: Long,
  val category: String,
  val year: Int,
  val month: Int,
  val day: Int,
  val dateMillis: Long,
  val createdAtMillis: Long = System.currentTimeMillis(),
)
