package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CurrencyUtils
import com.example.model.Expense
import com.example.model.ExpenseCategory
import com.example.ui.theme.MoneyCompactTextStyle

@Composable
fun CategoryFilterChipsRow(
  selectedCategory: ExpenseCategory?,
  onSelectCategory: (ExpenseCategory?) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    FilterChip(
      selected = selectedCategory == null,
      onClick = { onSelectCategory(null) },
      label = { Text(stringResource(R.string.filter_all_categories)) },
      leadingIcon =
        if (selectedCategory == null) {
          {
            Icon(
              imageVector = Icons.Rounded.Done,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
          }
        } else {
          null
        },
      colors =
        FilterChipDefaults.filterChipColors(
          selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
          selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    )

    ExpenseCategory.entries.forEach { category ->
      val isSelected = selectedCategory == category
      FilterChip(
        selected = isSelected,
        onClick = { onSelectCategory(if (isSelected) null else category) },
        label = { Text(category.label) },
        leadingIcon = {
          Icon(
            imageVector = category.icon,
            contentDescription = null,
            tint = if (isSelected) category.accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
          )
        },
        colors =
          FilterChipDefaults.filterChipColors(
            selectedContainerColor = category.containerColor,
            selectedLabelColor = category.accentColor,
          ),
      )
    }
  }
}

@Composable
fun ExpenseTableCard(
  expenses: List<Expense>,
  filteredTotalCentavos: Long,
  onDeleteExpense: (Expense) -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = stringResource(R.string.list_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${expenses.size} ${if (expenses.size == 1) "despesa" else "despesas"}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.secondaryContainer,
        ) {
          Text(
            text = CurrencyUtils.formatMetical(filteredTotalCentavos),
            style = MoneyCompactTextStyle,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      if (expenses.isEmpty()) {
        EmptyExpensesPlaceholder(modifier = Modifier.fillMaxWidth().padding(24.dp))
      } else {
        // Table column header
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
              .padding(horizontal = 16.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "${stringResource(R.string.col_description)} / ${stringResource(R.string.col_date)}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
          )
          Text(
            text = stringResource(R.string.col_amount),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 44.dp),
          )
        }

        expenses.forEachIndexed { index, expense ->
          AnimatedVisibility(visible = true, enter = fadeIn(), exit = fadeOut()) {
            ExpenseRowItem(
              expense = expense,
              onDelete = { onDeleteExpense(expense) },
            )
          }
          if (index < expenses.lastIndex) {
            HorizontalDivider(
              color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
              modifier = Modifier.padding(horizontal = 16.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ExpenseRowItem(
  expense: Expense,
  onDelete: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier =
        Modifier.size(40.dp)
          .clip(CircleShape)
          .background(expense.category.containerColor),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = expense.category.icon,
        contentDescription = expense.category.label,
        tint = expense.category.accentColor,
        modifier = Modifier.size(20.dp),
      )
    }

    Spacer(modifier = Modifier.width(12.dp))

    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
      Text(
        text = expense.description,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = expense.category.containerColor.copy(alpha = 0.7f),
        ) {
          Text(
            text = expense.category.label,
            style = MaterialTheme.typography.labelSmall,
            color = expense.category.accentColor,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
          )
        }
        Text(
          text = expense.formattedDate,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    Spacer(modifier = Modifier.width(8.dp))

    Text(
      text = CurrencyUtils.formatMetical(expense.amountCentavos),
      style = MoneyCompactTextStyle,
      color = MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
    )

    IconButton(
      onClick = onDelete,
      modifier = Modifier.testTag("delete_expense_${expense.id}").size(48.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.DeleteOutline,
        contentDescription = "${stringResource(R.string.action_delete)} ${expense.description}",
        tint = MaterialTheme.colorScheme.error,
      )
    }
  }
}

@Composable
fun EmptyExpensesPlaceholder(modifier: Modifier = Modifier) {
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_empty_rose_1797281399570),
      contentDescription = stringResource(R.string.empty_expenses_title),
      modifier = Modifier.size(width = 180.dp, height = 135.dp).clip(RoundedCornerShape(14.dp)),
      contentScale = ContentScale.Crop,
    )
    Text(
      text = stringResource(R.string.empty_expenses_title),
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurface,
      textAlign = TextAlign.Center,
    )
    Text(
      text = stringResource(R.string.empty_expenses_subtitle),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(4.dp))
  }
}
