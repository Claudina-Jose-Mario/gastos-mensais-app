package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ExpenseRepository
import com.example.model.CurrencyUtils
import com.example.model.DateUtils
import com.example.model.Expense
import com.example.model.ExpenseCategory
import com.example.model.YearMonthKey
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CategorySummary(
  val category: ExpenseCategory,
  val totalCentavos: Long,
  val count: Int,
  val percentage: Float,
)

data class ExpenseFormState(
  val description: String = "",
  val amountInput: String = "",
  val category: ExpenseCategory = ExpenseCategory.ALIMENTACAO,
  val year: Int,
  val month: Int,
  val day: Int,
  val dateMillis: Long,
  val descriptionError: String? = null,
  val amountError: String? = null,
) {
  val formattedDate: String
    get() = DateUtils.formatDate(year, month, day)
}

data class ExpenseUiState(
  val isLoading: Boolean = true,
  val selectedYearMonth: YearMonthKey? = null,
  val selectedCategory: ExpenseCategory? = null,
  val availableYearMonths: List<YearMonthKey> = emptyList(),
  val periodExpenses: List<Expense> = emptyList(),
  val filteredExpenses: List<Expense> = emptyList(),
  val totalPeriodCentavos: Long = 0L,
  val dailyAverageCentavos: Long = 0L,
  val periodExpenseCount: Int = 0,
  val filteredTotalCentavos: Long = 0L,
  val categorySummaries: List<CategorySummary> = emptyList(),
  val totalAllExpensesCount: Int = 0,
  val formState: ExpenseFormState,
)

sealed interface UiFeedbackEvent {
  data class Added(val description: String) : UiFeedbackEvent

  data class Deleted(val deletedExpense: Expense) : UiFeedbackEvent

  data object ClearedAll : UiFeedbackEvent
}

class ExpenseViewModel(private val repository: ExpenseRepository) : ViewModel() {

  private val today = DateUtils.todayComponents()
  private val currentYearMonth = YearMonthKey(today.first, today.second)

  private val selectedYearMonthFlow = MutableStateFlow<YearMonthKey?>(currentYearMonth)
  private val selectedCategoryFlow = MutableStateFlow<ExpenseCategory?>(null)

  private val formStateFlow =
    MutableStateFlow(
      ExpenseFormState(
        year = today.first,
        month = today.second,
        day = today.third,
        dateMillis = DateUtils.utcMidnightMillis(today.first, today.second, today.third),
      )
    )

  private val _feedbackEvents = MutableSharedFlow<UiFeedbackEvent>()
  val feedbackEvents: SharedFlow<UiFeedbackEvent> = _feedbackEvents.asSharedFlow()

  val uiState: StateFlow<ExpenseUiState> =
    combine(
        repository.observeExpenses(),
        selectedYearMonthFlow,
        selectedCategoryFlow,
        formStateFlow,
      ) { allExpenses, selectedMonth, selectedCategory, form ->
        val monthSet = buildSet {
          add(currentYearMonth)
          allExpenses.forEach { add(YearMonthKey(it.year, it.month)) }
        }
        val availableMonths = monthSet.sortedDescending()

        val effectiveMonth =
          if (selectedMonth != null && availableMonths.contains(selectedMonth)) {
            selectedMonth
          } else if (selectedMonth == null) {
            null
          } else {
            currentYearMonth
          }

        val periodExpenses =
          if (effectiveMonth == null) {
            allExpenses
          } else {
            allExpenses.filter { it.year == effectiveMonth.year && it.month == effectiveMonth.month }
          }

        val filteredExpenses =
          if (selectedCategory == null) {
            periodExpenses
          } else {
            periodExpenses.filter { it.category == selectedCategory }
          }

        val totalPeriodCentavos = periodExpenses.sumOf { it.amountCentavos }
        val filteredTotalCentavos = filteredExpenses.sumOf { it.amountCentavos }

        val divisorDays = computeDailyAverageDivisor(effectiveMonth, periodExpenses)
        val dailyAverageCentavos =
          if (divisorDays > 0 && totalPeriodCentavos > 0L) {
            totalPeriodCentavos / divisorDays
          } else {
            0L
          }

        val summaries =
          ExpenseCategory.entries
            .map { cat ->
              val items = periodExpenses.filter { it.category == cat }
              val catTotal = items.sumOf { it.amountCentavos }
              val pct =
                if (totalPeriodCentavos > 0L) {
                  catTotal.toFloat() / totalPeriodCentavos.toFloat()
                } else {
                  0f
                }
              CategorySummary(
                category = cat,
                totalCentavos = catTotal,
                count = items.size,
                percentage = pct,
              )
            }
            .sortedByDescending { it.totalCentavos }

        ExpenseUiState(
          isLoading = false,
          selectedYearMonth = effectiveMonth,
          selectedCategory = selectedCategory,
          availableYearMonths = availableMonths,
          periodExpenses = periodExpenses,
          filteredExpenses = filteredExpenses,
          totalPeriodCentavos = totalPeriodCentavos,
          dailyAverageCentavos = dailyAverageCentavos,
          periodExpenseCount = periodExpenses.size,
          filteredTotalCentavos = filteredTotalCentavos,
          categorySummaries = summaries,
          totalAllExpensesCount = allExpenses.size,
          formState = form,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ExpenseUiState(isLoading = true, formState = formStateFlow.value),
      )

  private fun computeDailyAverageDivisor(
    month: YearMonthKey?,
    periodExpenses: List<Expense>,
  ): Int {
    if (periodExpenses.isEmpty()) return 0
    return if (month != null) {
      if (month == currentYearMonth) {
        today.third.coerceAtLeast(1)
      } else {
        month.daysInMonth()
      }
    } else {
      val distinctDates = periodExpenses.map { "${it.year}-${it.month}-${it.day}" }.toSet().size
      distinctDates.coerceAtLeast(1)
    }
  }

  fun selectYearMonth(yearMonth: YearMonthKey?) {
    selectedYearMonthFlow.value = yearMonth
  }

  fun selectCategoryFilter(category: ExpenseCategory?) {
    selectedCategoryFlow.value = category
  }

  fun toggleCategoryFilter(category: ExpenseCategory) {
    selectedCategoryFlow.value = if (selectedCategoryFlow.value == category) null else category
  }

  fun onDescriptionChanged(value: String) {
    formStateFlow.value = formStateFlow.value.copy(description = value, descriptionError = null)
  }

  fun onAmountChanged(value: String) {
    val sanitized = value.filter { it.isDigit() || it == ',' || it == '.' }
    formStateFlow.value = formStateFlow.value.copy(amountInput = sanitized, amountError = null)
  }

  fun onFormCategorySelected(category: ExpenseCategory) {
    formStateFlow.value = formStateFlow.value.copy(category = category)
  }

  fun onFormDateSelected(utcMillis: Long) {
    val (y, m, d) = DateUtils.componentsFromUtcMillis(utcMillis)
    formStateFlow.value =
      formStateFlow.value.copy(
        year = y,
        month = m,
        day = d,
        dateMillis = DateUtils.utcMidnightMillis(y, m, d),
      )
  }

  fun submitExpense(
    descriptionRequiredMsg: String,
    amountInvalidMsg: String,
    onSuccess: () -> Unit = {},
  ) {
    val current = formStateFlow.value
    val trimmedDesc = current.description.trim()
    val centavos = CurrencyUtils.parseAmountToCentavos(current.amountInput)

    val descErr = if (trimmedDesc.isEmpty()) descriptionRequiredMsg else null
    val amtErr = if (centavos == null) amountInvalidMsg else null

    if (descErr != null || amtErr != null) {
      formStateFlow.value = current.copy(descriptionError = descErr, amountError = amtErr)
      return
    }

    val validCentavos = centavos ?: return
    val expenseMonth = YearMonthKey(current.year, current.month)

    viewModelScope.launch {
      repository.addExpense(
        description = trimmedDesc,
        amountCentavos = validCentavos,
        category = current.category,
        year = current.year,
        month = current.month,
        day = current.day,
        dateMillis = current.dateMillis,
      )
      // Automatically switch filter to the month of the added expense if currently viewing a different month
      if (selectedYearMonthFlow.value != null && selectedYearMonthFlow.value != expenseMonth) {
        selectedYearMonthFlow.value = expenseMonth
      }
      // Reset text fields, keep today's date as default
      val now = DateUtils.todayComponents()
      formStateFlow.value =
        ExpenseFormState(
          category = current.category,
          year = now.first,
          month = now.second,
          day = now.third,
          dateMillis = DateUtils.utcMidnightMillis(now.first, now.second, now.third),
        )
      _feedbackEvents.emit(UiFeedbackEvent.Added(trimmedDesc))
      onSuccess()
    }
  }

  fun deleteExpense(expense: Expense) {
    viewModelScope.launch {
      repository.deleteExpense(expense.id)
      _feedbackEvents.emit(UiFeedbackEvent.Deleted(expense))
    }
  }

  fun restoreExpense(expense: Expense) {
    viewModelScope.launch {
      repository.addExpense(
        description = expense.description,
        amountCentavos = expense.amountCentavos,
        category = expense.category,
        year = expense.year,
        month = expense.month,
        day = expense.day,
        dateMillis = expense.dateMillis,
      )
    }
  }

  fun clearAllExpenses() {
    viewModelScope.launch {
      repository.clearAll()
      selectedCategoryFlow.value = null
      _feedbackEvents.emit(UiFeedbackEvent.ClearedAll)
    }
  }

  class Factory(private val repository: ExpenseRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return ExpenseViewModel(repository) as T
    }
  }
}
