package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CurrencyUtils
import com.example.model.ExpenseCategory
import com.example.model.YearMonthKey
import com.example.ui.theme.MoneyCompactTextStyle
import com.example.ui.theme.MoneyTextStyle
import com.example.viewmodel.CategorySummary

@Composable
fun MonthFilterSelector(
  selectedYearMonth: YearMonthKey?,
  availableYearMonths: List<YearMonthKey>,
  onSelectMonth: (YearMonthKey?) -> Unit,
  modifier: Modifier = Modifier,
) {
  var expanded by remember { mutableStateOf(false) }
  val selectedLabel = selectedYearMonth?.formattedLabel() ?: stringResource(R.string.filter_all_months)

  Box(modifier = modifier) {
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      modifier =
        Modifier.testTag("dropdown_month_filter")
          .clickable { expanded = true },
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Rounded.CalendarMonth,
          contentDescription = stringResource(R.string.filter_month_label),
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = selectedLabel,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.width(6.dp))
        Icon(
          imageVector = Icons.Rounded.KeyboardArrowDown,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(18.dp),
        )
      }
    }

    DropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
    ) {
      DropdownMenuItem(
        text = {
          Text(
            text = stringResource(R.string.filter_all_months),
            fontWeight = if (selectedYearMonth == null) FontWeight.Bold else FontWeight.Normal,
          )
        },
        onClick = {
          expanded = false
          onSelectMonth(null)
        },
      )
      availableYearMonths.forEach { monthKey ->
        DropdownMenuItem(
          text = {
            Text(
              text = monthKey.formattedLabel(),
              fontWeight =
                if (selectedYearMonth == monthKey) FontWeight.Bold else FontWeight.Normal,
            )
          },
          onClick = {
            expanded = false
            onSelectMonth(monthKey)
          },
        )
      }
    }
  }
}

@Composable
fun HeroSummaryCard(
  periodLabel: String,
  totalCentavos: Long,
  dailyAverageCentavos: Long,
  expenseCount: Int,
  modifier: Modifier = Modifier,
) {
  val primaryColor = MaterialTheme.colorScheme.primary
  val gradientEnd = Color(0xFF7D1E46)

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(22.dp))
        .background(
          brush = Brush.linearGradient(colors = listOf(primaryColor, gradientEnd))
        )
  ) {
    Canvas(modifier = Modifier.matchParentSize()) {
      drawCircle(
        color = Color.White.copy(alpha = 0.08f),
        radius = size.height * 0.65f,
        center = Offset(size.width * 0.92f, size.height * 0.15f),
      )
      drawCircle(
        color = Color.White.copy(alpha = 0.05f),
        radius = size.height * 0.45f,
        center = Offset(size.width * 0.78f, size.height * 0.95f),
      )
    }

    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.summary_total_month),
          style = MaterialTheme.typography.labelLarge,
          color = Color.White.copy(alpha = 0.88f),
        )
        Surface(
          shape = RoundedCornerShape(50),
          color = Color.White.copy(alpha = 0.18f),
        ) {
          Text(
            text = periodLabel,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      Text(
        text = CurrencyUtils.formatMetical(totalCentavos),
        style = MoneyTextStyle,
        color = Color.White,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        SummarySubMetric(
          icon = Icons.Rounded.TrendingUp,
          label = stringResource(R.string.summary_daily_average),
          value = CurrencyUtils.formatMetical(dailyAverageCentavos),
          modifier = Modifier.weight(1f),
        )
        SummarySubMetric(
          icon = Icons.Rounded.ReceiptLong,
          label = stringResource(R.string.summary_expense_count),
          value = "$expenseCount",
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun SummarySubMetric(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    color = Color.White.copy(alpha = 0.14f),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = Color.White,
        modifier = Modifier.size(18.dp),
      )
      Column {
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = Color.White.copy(alpha = 0.8f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = value,
          style = MoneyCompactTextStyle,
          color = Color.White,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
fun CategoryBreakdownCard(
  summaries: List<CategorySummary>,
  selectedCategory: ExpenseCategory?,
  onCategoryClick: (ExpenseCategory) -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.chart_title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (selectedCategory != null) {
          Text(
            text = "Filtro: ${selectedCategory.label}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
          )
        }
      }

      val hasExpenses = summaries.any { it.totalCentavos > 0L }
      if (!hasExpenses) {
        Text(
          text = "Registre despesas no período para visualizar o gráfico e os totais por categoria.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(vertical = 8.dp),
        )
      } else {
        summaries.forEach { item ->
          CategoryBarRow(
            summary = item,
            isSelected = selectedCategory == item.category,
            onClick = { onCategoryClick(item.category) },
          )
        }
      }
    }
  }
}

@Composable
private fun CategoryBarRow(
  summary: CategorySummary,
  isSelected: Boolean,
  onClick: () -> Unit,
) {
  val animatedProgress by
    animateFloatAsState(
      targetValue = summary.percentage.coerceIn(0f, 1f),
      animationSpec = tween(durationMillis = 450),
      label = "category_bar_${summary.category.name}",
    )
  val percentDisplay = (summary.percentage * 100).toInt()

  Surface(
    shape = RoundedCornerShape(12.dp),
    color =
      if (isSelected) summary.category.containerColor.copy(alpha = 0.45f)
      else Color.Transparent,
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .clickable(onClick = onClick),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          Box(
            modifier =
              Modifier.size(30.dp)
                .clip(CircleShape)
                .background(summary.category.containerColor),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = summary.category.icon,
              contentDescription = summary.category.label,
              tint = summary.category.accentColor,
              modifier = Modifier.size(16.dp),
            )
          }
          Column {
            Text(
              text = summary.category.label,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "${summary.count} ${if (summary.count == 1) "item" else "itens"} • $percentDisplay%",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        Text(
          text = CurrencyUtils.formatMetical(summary.totalCentavos),
          style = MoneyCompactTextStyle,
          color =
            if (summary.totalCentavos > 0L) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant)
      ) {
        if (animatedProgress > 0f) {
          Box(
            modifier =
              Modifier.fillMaxWidth(fraction = animatedProgress.coerceAtLeast(0.02f))
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(summary.category.accentColor)
          )
        }
      }
    }
  }
}
