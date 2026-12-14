package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ExpenseCategory
import com.example.viewmodel.ExpenseFormState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseFormModalSheet(
  formState: ExpenseFormState,
  onDescriptionChanged: (String) -> Unit,
  onAmountChanged: (String) -> Unit,
  onCategorySelected: (ExpenseCategory) -> Unit,
  onDateSelected: (Long) -> Unit,
  onSubmit: () -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    ExpenseFormContent(
      formState = formState,
      onDescriptionChanged = onDescriptionChanged,
      onAmountChanged = onAmountChanged,
      onCategorySelected = onCategorySelected,
      onDateSelected = onDateSelected,
      onSubmit = onSubmit,
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = 24.dp)
          .navigationBarsPadding(),
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseFormContent(
  formState: ExpenseFormState,
  onDescriptionChanged: (String) -> Unit,
  onAmountChanged: (String) -> Unit,
  onCategorySelected: (ExpenseCategory) -> Unit,
  onDateSelected: (Long) -> Unit,
  onSubmit: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var categoryDropdownExpanded by remember { mutableStateOf(false) }
  var showDatePicker by remember { mutableStateOf(false) }

  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Text(
      text = stringResource(R.string.add_expense_title),
      style = MaterialTheme.typography.headlineSmall,
      color = MaterialTheme.colorScheme.onSurface,
    )

    OutlinedTextField(
      value = formState.description,
      onValueChange = onDescriptionChanged,
      label = { Text(stringResource(R.string.field_description)) },
      placeholder = { Text(stringResource(R.string.field_description_hint)) },
      isError = formState.descriptionError != null,
      supportingText = formState.descriptionError?.let { error -> { Text(error) } },
      singleLine = true,
      keyboardOptions =
        KeyboardOptions(
          capitalization = KeyboardCapitalization.Sentences,
          imeAction = ImeAction.Next,
        ),
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier.fillMaxWidth().testTag("input_description"),
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.Top,
    ) {
      OutlinedTextField(
        value = formState.amountInput,
        onValueChange = onAmountChanged,
        label = { Text(stringResource(R.string.field_amount)) },
        placeholder = { Text(stringResource(R.string.field_amount_hint)) },
        suffix = { Text(" MT") },
        isError = formState.amountError != null,
        supportingText = formState.amountError?.let { error -> { Text(error) } },
        singleLine = true,
        keyboardOptions =
          KeyboardOptions(
            keyboardType = KeyboardType.Decimal,
            imeAction = ImeAction.Done,
          ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.weight(1.1f).testTag("input_amount"),
      )

      Column(modifier = Modifier.weight(0.9f)) {
        Text(
          text = stringResource(R.string.field_date),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(start = 4.dp, bottom = 4.dp),
        )
        OutlinedButton(
          onClick = { showDatePicker = true },
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().height(56.dp).testTag("button_pick_date"),
        ) {
          Icon(
            imageVector = Icons.Rounded.CalendarToday,
            contentDescription = stringResource(R.string.field_date),
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = formState.formattedDate,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
          )
        }
      }
    }

    ExposedDropdownMenuBox(
      expanded = categoryDropdownExpanded,
      onExpandedChange = { categoryDropdownExpanded = it },
      modifier = Modifier.fillMaxWidth(),
    ) {
      OutlinedTextField(
        value = formState.category.label,
        onValueChange = {},
        readOnly = true,
        label = { Text(stringResource(R.string.field_category)) },
        leadingIcon = {
          Icon(
            imageVector = formState.category.icon,
            contentDescription = null,
            tint = formState.category.accentColor,
          )
        },
        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryDropdownExpanded) },
        shape = RoundedCornerShape(14.dp),
        modifier =
          Modifier.fillMaxWidth()
            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
            .testTag("dropdown_category"),
      )

      ExposedDropdownMenu(
        expanded = categoryDropdownExpanded,
        onDismissRequest = { categoryDropdownExpanded = false },
      ) {
        ExpenseCategory.entries.forEach { category ->
          DropdownMenuItem(
            text = { Text(category.label) },
            leadingIcon = {
              Icon(
                imageVector = category.icon,
                contentDescription = null,
                tint = category.accentColor,
              )
            },
            onClick = {
              categoryDropdownExpanded = false
              onCategorySelected(category)
            },
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(4.dp))

    Button(
      onClick = onSubmit,
      shape = RoundedCornerShape(14.dp),
      colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
      modifier = Modifier.fillMaxWidth().height(52.dp).testTag("button_submit_expense"),
    ) {
      Icon(
        imageVector = Icons.Rounded.Add,
        contentDescription = null,
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = stringResource(R.string.add_expense_button),
        style = MaterialTheme.typography.labelLarge,
      )
    }
  }

  if (showDatePicker) {
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = formState.dateMillis)
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            datePickerState.selectedDateMillis?.let { onDateSelected(it) }
            showDatePicker = false
          }
        ) {
          Text("OK")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) {
          Text(stringResource(R.string.action_cancel))
        }
      },
    ) {
      DatePicker(state = datePickerState)
    }
  }
}
