package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.CategoryBreakdownCard
import com.example.ui.components.CategoryFilterChipsRow
import com.example.ui.components.ExpenseFormModalSheet
import com.example.ui.components.ExpenseTableCard
import com.example.ui.components.HeroSummaryCard
import com.example.ui.components.MonthFilterSelector
import com.example.viewmodel.ExpenseUiState
import com.example.viewmodel.ExpenseViewModel
import com.example.viewmodel.UiFeedbackEvent

private enum class AppTab {
  SUMMARY,
  EXPENSES,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GastosMensaisApp(viewModel: ExpenseViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val context = LocalContext.current

  var currentTab by rememberSaveable { mutableStateOf(AppTab.SUMMARY) }
  var showAddSheet by rememberSaveable { mutableStateOf(false) }
  var showClearDialog by rememberSaveable { mutableStateOf(false) }

  if (currentTab == AppTab.EXPENSES) {
    BackHandler { currentTab = AppTab.SUMMARY }
  }

  LaunchedEffect(Unit) {
    viewModel.feedbackEvents.collect { event ->
      when (event) {
        is UiFeedbackEvent.Added -> {
          snackbarHostState.showSnackbar(
            message = "${context.getString(R.string.feedback_added)} (${event.description})",
            duration = SnackbarDuration.Short,
          )
        }
        is UiFeedbackEvent.Deleted -> {
          val result =
            snackbarHostState.showSnackbar(
              message = context.getString(R.string.feedback_deleted),
              actionLabel = context.getString(R.string.action_undo),
              duration = SnackbarDuration.Short,
            )
          if (result == SnackbarResult.ActionPerformed) {
            viewModel.restoreExpense(event.deletedExpense)
          }
        }
        UiFeedbackEvent.ClearedAll -> {
          snackbarHostState.showSnackbar(
            message = context.getString(R.string.feedback_cleared),
            duration = SnackbarDuration.Short,
          )
        }
      }
    }
  }

  val descRequiredMsg = stringResource(R.string.error_description_required)
  val amountInvalidMsg = stringResource(R.string.error_amount_invalid)

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val isExpanded = maxWidth >= 840.dp
    val isMedium = maxWidth >= 600.dp

    Scaffold(
      containerColor = MaterialTheme.colorScheme.background,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      topBar = {
        TopAppBar(
          title = {
            Column {
              Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = stringResource(R.string.app_subtitle),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          },
          actions = {
            if (uiState.totalAllExpensesCount > 0) {
              IconButton(
                onClick = { showClearDialog = true },
                modifier = Modifier.testTag("button_clear_all"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.DeleteSweep,
                  contentDescription = stringResource(R.string.action_clear_all),
                  tint = MaterialTheme.colorScheme.error,
                )
              }
            }
          },
          colors =
            TopAppBarDefaults.topAppBarColors(
              containerColor = MaterialTheme.colorScheme.background,
              scrolledContainerColor = MaterialTheme.colorScheme.surface,
            ),
        )
      },
      bottomBar = {
        if (!isMedium) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            windowInsets = WindowInsets.navigationBars,
          ) {
            NavigationBarItem(
              selected = currentTab == AppTab.SUMMARY,
              onClick = { currentTab = AppTab.SUMMARY },
              icon = {
                Icon(
                  imageVector =
                    if (currentTab == AppTab.SUMMARY) Icons.Rounded.PieChart
                    else Icons.Outlined.PieChart,
                  contentDescription = stringResource(R.string.tab_summary),
                )
              },
              label = { Text(stringResource(R.string.tab_summary)) },
              modifier = Modifier.testTag("nav_tab_summary"),
            )
            NavigationBarItem(
              selected = currentTab == AppTab.EXPENSES,
              onClick = { currentTab = AppTab.EXPENSES },
              icon = {
                Icon(
                  imageVector =
                    if (currentTab == AppTab.EXPENSES) Icons.Rounded.ReceiptLong
                    else Icons.Outlined.ReceiptLong,
                  contentDescription = stringResource(R.string.tab_expenses),
                )
              },
              label = { Text(stringResource(R.string.tab_expenses)) },
              modifier = Modifier.testTag("nav_tab_expenses"),
            )
          }
        }
      },
      floatingActionButton = {
        ExtendedFloatingActionButton(
          onClick = { showAddSheet = true },
          icon = { Icon(imageVector = Icons.Rounded.Add, contentDescription = null) },
          text = { Text(stringResource(R.string.add_expense_title)) },
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
          modifier = Modifier.testTag("fab_add_expense"),
        )
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier.fillMaxSize().padding(innerPadding),
      ) {
        if (isMedium && !isExpanded) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxHeight(),
          ) {
            Spacer(modifier = Modifier.height(12.dp))
            NavigationRailItem(
              selected = currentTab == AppTab.SUMMARY,
              onClick = { currentTab = AppTab.SUMMARY },
              icon = {
                Icon(
                  imageVector =
                    if (currentTab == AppTab.SUMMARY) Icons.Rounded.PieChart
                    else Icons.Outlined.PieChart,
                  contentDescription = stringResource(R.string.tab_summary),
                )
              },
              label = { Text(stringResource(R.string.tab_summary)) },
              modifier = Modifier.testTag("nav_tab_summary"),
            )
            NavigationRailItem(
              selected = currentTab == AppTab.EXPENSES,
              onClick = { currentTab = AppTab.EXPENSES },
              icon = {
                Icon(
                  imageVector =
                    if (currentTab == AppTab.EXPENSES) Icons.Rounded.ReceiptLong
                    else Icons.Outlined.ReceiptLong,
                  contentDescription = stringResource(R.string.tab_expenses),
                )
              },
              label = { Text(stringResource(R.string.tab_expenses)) },
              modifier = Modifier.testTag("nav_tab_expenses"),
            )
          }
        }

        if (uiState.isLoading) {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
          }
        } else if (isExpanded) {
          ExpandedDashboardLayout(
            uiState = uiState,
            viewModel = viewModel,
          )
        } else {
          CompactSinglePaneLayout(
            uiState = uiState,
            currentTab = currentTab,
            viewModel = viewModel,
            onNavigateToExpenses = { currentTab = AppTab.EXPENSES },
          )
        }
      }
    }
  }

  if (showAddSheet) {
    ExpenseFormModalSheet(
      formState = uiState.formState,
      onDescriptionChanged = viewModel::onDescriptionChanged,
      onAmountChanged = viewModel::onAmountChanged,
      onCategorySelected = viewModel::onFormCategorySelected,
      onDateSelected = viewModel::onFormDateSelected,
      onSubmit = {
        viewModel.submitExpense(
          descriptionRequiredMsg = descRequiredMsg,
          amountInvalidMsg = amountInvalidMsg,
          onSuccess = { showAddSheet = false },
        )
      },
      onDismiss = { showAddSheet = false },
    )
  }

  if (showClearDialog) {
    AlertDialog(
      onDismissRequest = { showClearDialog = false },
      title = { Text(stringResource(R.string.clear_dialog_title)) },
      text = { Text(stringResource(R.string.clear_dialog_message)) },
      confirmButton = {
        TextButton(
          onClick = {
            viewModel.clearAllExpenses()
            showClearDialog = false
          },
          colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
          modifier = Modifier.testTag("dialog_confirm_clear"),
        ) {
          Text(stringResource(R.string.action_confirm_clear))
        }
      },
      dismissButton = {
        TextButton(
          onClick = { showClearDialog = false },
          modifier = Modifier.testTag("dialog_cancel_clear"),
        ) {
          Text(stringResource(R.string.action_cancel))
        }
      },
    )
  }
}

@Composable
private fun CompactSinglePaneLayout(
  uiState: ExpenseUiState,
  currentTab: AppTab,
  viewModel: ExpenseViewModel,
  onNavigateToExpenses: () -> Unit,
) {
  val periodLabel =
    uiState.selectedYearMonth?.formattedLabel() ?: stringResource(R.string.filter_all_months)

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 640.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          MonthFilterSelector(
            selectedYearMonth = uiState.selectedYearMonth,
            availableYearMonths = uiState.availableYearMonths,
            onSelectMonth = viewModel::selectYearMonth,
          )
        }
      }

      if (currentTab == AppTab.SUMMARY) {
        item {
          HeroSummaryCard(
            periodLabel = periodLabel,
            totalCentavos = uiState.totalPeriodCentavos,
            dailyAverageCentavos = uiState.dailyAverageCentavos,
            expenseCount = uiState.periodExpenseCount,
          )
        }
        item {
          CategoryBreakdownCard(
            summaries = uiState.categorySummaries,
            selectedCategory = uiState.selectedCategory,
            onCategoryClick = { category ->
              viewModel.selectCategoryFilter(category)
              onNavigateToExpenses()
            },
          )
        }
      } else {
        item {
          CategoryFilterChipsRow(
            selectedCategory = uiState.selectedCategory,
            onSelectCategory = viewModel::selectCategoryFilter,
          )
        }
        item {
          ExpenseTableCard(
            expenses = uiState.filteredExpenses,
            filteredTotalCentavos = uiState.filteredTotalCentavos,
            onDeleteExpense = viewModel::deleteExpense,
          )
        }
      }
    }
  }
}

@Composable
private fun ExpandedDashboardLayout(
  uiState: ExpenseUiState,
  viewModel: ExpenseViewModel,
) {
  val periodLabel =
    uiState.selectedYearMonth?.formattedLabel() ?: stringResource(R.string.filter_all_months)

  Row(
    modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 12.dp),
    horizontalArrangement = Arrangement.spacedBy(20.dp),
  ) {
    LazyColumn(
      modifier = Modifier.weight(0.45f).fillMaxHeight(),
      contentPadding = PaddingValues(bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        MonthFilterSelector(
          selectedYearMonth = uiState.selectedYearMonth,
          availableYearMonths = uiState.availableYearMonths,
          onSelectMonth = viewModel::selectYearMonth,
        )
      }
      item {
        HeroSummaryCard(
          periodLabel = periodLabel,
          totalCentavos = uiState.totalPeriodCentavos,
          dailyAverageCentavos = uiState.dailyAverageCentavos,
          expenseCount = uiState.periodExpenseCount,
        )
      }
      item {
        CategoryBreakdownCard(
          summaries = uiState.categorySummaries,
          selectedCategory = uiState.selectedCategory,
          onCategoryClick = viewModel::toggleCategoryFilter,
        )
      }
    }

    LazyColumn(
      modifier = Modifier.weight(0.55f).fillMaxHeight(),
      contentPadding = PaddingValues(bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        CategoryFilterChipsRow(
          selectedCategory = uiState.selectedCategory,
          onSelectCategory = viewModel::selectCategoryFilter,
        )
      }
      item {
        ExpenseTableCard(
          expenses = uiState.filteredExpenses,
          filteredTotalCentavos = uiState.filteredTotalCentavos,
          onDeleteExpense = viewModel::deleteExpense,
        )
      }
    }
  }
}
