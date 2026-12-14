package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToLong

enum class ExpenseCategory(
  val label: String,
  val icon: ImageVector,
  val accentColor: Color,
  val containerColor: Color,
) {
  ALIMENTACAO(
    label = "Alimentação",
    icon = Icons.Rounded.Restaurant,
    accentColor = Color(0xFFD96B52),
    containerColor = Color(0xFFFFE6DF),
  ),
  TRANSPORTE(
    label = "Transporte",
    icon = Icons.Rounded.DirectionsCar,
    accentColor = Color(0xFF7E47B8),
    containerColor = Color(0xFFF0E6FF),
  ),
  MORADIA(
    label = "Moradia",
    icon = Icons.Rounded.Home,
    accentColor = Color(0xFFB83B6A),
    containerColor = Color(0xFFFCE4EE),
  ),
  LAZER(
    label = "Lazer",
    icon = Icons.Rounded.SportsEsports,
    accentColor = Color(0xFFC026D3),
    containerColor = Color(0xFFFAE8FF),
  ),
  SAUDE(
    label = "Saúde",
    icon = Icons.Rounded.LocalHospital,
    accentColor = Color(0xFFE11D48),
    containerColor = Color(0xFFFFE4E6),
  ),
  EDUCACAO(
    label = "Educação",
    icon = Icons.Rounded.School,
    accentColor = Color(0xFF0D9488),
    containerColor = Color(0xFFCCFBF1),
  ),
  OUTROS(
    label = "Outros",
    icon = Icons.Rounded.Category,
    accentColor = Color(0xFF7C5E6B),
    containerColor = Color(0xFFF3E8ED),
  );

  companion object {
    fun fromKey(key: String): ExpenseCategory =
      entries.firstOrNull { it.name == key } ?: OUTROS
  }
}

data class Expense(
  val id: Long,
  val description: String,
  val amountCentavos: Long,
  val category: ExpenseCategory,
  val year: Int,
  val month: Int,
  val day: Int,
  val dateMillis: Long,
  val createdAtMillis: Long,
) {
  val formattedDate: String
    get() = String.format(Locale("pt", "MZ"), "%02d/%02d/%04d", day, month, year)
}

data class YearMonthKey(val year: Int, val month: Int) : Comparable<YearMonthKey> {
  override fun compareTo(other: YearMonthKey): Int {
    val yearDiff = year.compareTo(other.year)
    return if (yearDiff != 0) yearDiff else month.compareTo(other.month)
  }

  fun formattedLabel(): String {
    val monthName =
      when (month) {
        1 -> "Janeiro"
        2 -> "Fevereiro"
        3 -> "Março"
        4 -> "Abril"
        5 -> "Maio"
        6 -> "Junho"
        7 -> "Julho"
        8 -> "Agosto"
        9 -> "Setembro"
        10 -> "Outubro"
        11 -> "Novembro"
        12 -> "Dezembro"
        else -> "Mês $month"
      }
    return "$monthName de $year"
  }

  fun shortLabel(): String = String.format(Locale("pt", "MZ"), "%02d/%04d", month, year)

  fun daysInMonth(): Int {
    val cal = Calendar.getInstance(Locale("pt", "MZ"))
    cal.set(Calendar.YEAR, year)
    cal.set(Calendar.MONTH, month - 1)
    cal.set(Calendar.DAY_OF_MONTH, 1)
    return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
  }
}

object DateUtils {
  fun todayComponents(): Triple<Int, Int, Int> {
    val cal = Calendar.getInstance()
    return Triple(
      cal.get(Calendar.YEAR),
      cal.get(Calendar.MONTH) + 1,
      cal.get(Calendar.DAY_OF_MONTH),
    )
  }

  fun utcMidnightMillis(year: Int, month: Int, day: Int): Long {
    val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    cal.clear()
    cal.set(year, month - 1, day, 0, 0, 0)
    return cal.timeInMillis
  }

  fun componentsFromUtcMillis(utcMillis: Long): Triple<Int, Int, Int> {
    val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    cal.timeInMillis = utcMillis
    return Triple(
      cal.get(Calendar.YEAR),
      cal.get(Calendar.MONTH) + 1,
      cal.get(Calendar.DAY_OF_MONTH),
    )
  }

  fun formatDate(year: Int, month: Int, day: Int): String =
    String.format(Locale("pt", "MZ"), "%02d/%02d/%04d", day, month, year)
}

object CurrencyUtils {
  private val ptMzLocale = Locale("pt", "MZ")

  fun formatMetical(centavos: Long): String {
    val symbols =
      DecimalFormatSymbols(ptMzLocale).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
      }
    val formatter = DecimalFormat("#,##0.00", symbols)
    return "${formatter.format(centavos / 100.0)} MT"
  }

  fun parseAmountToCentavos(rawInput: String): Long? {
    val cleaned =
      rawInput
        .trim()
        .replace("MZN", "", ignoreCase = true)
        .replace("MTn", "", ignoreCase = true)
        .replace("MT", "", ignoreCase = true)
        .replace("R$", "")
        .replace(" ", "")
    if (cleaned.isEmpty()) return null

    // Handle formats like "1.234,56" or "125,50" or standard "125.50"
    val normalized =
      if (cleaned.contains(",")) {
        cleaned.replace(".", "").replace(",", ".")
      } else {
        cleaned
      }

    val value = normalized.toDoubleOrNull() ?: return null
    if (value.isNaN() || value.isInfinite() || value <= 0.0) return null
    val centavos = (value * 100.0).roundToLong()
    return if (centavos > 0L) centavos else null
  }
}
