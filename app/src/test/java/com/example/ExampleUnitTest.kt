package com.example

import com.example.model.CurrencyUtils
import com.example.model.DateUtils
import com.example.model.ExpenseCategory
import com.example.model.YearMonthKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun parseAndFormatMeticalCurrency() {
    assertEquals(12550L, CurrencyUtils.parseAmountToCentavos("125,50"))
    assertEquals(123456L, CurrencyUtils.parseAmountToCentavos("1.234,56"))
    assertEquals(5000L, CurrencyUtils.parseAmountToCentavos("50"))
    assertEquals(999L, CurrencyUtils.parseAmountToCentavos("9.99"))
    assertEquals(45000L, CurrencyUtils.parseAmountToCentavos("450,00 MT"))
    assertNull(CurrencyUtils.parseAmountToCentavos(""))
    assertNull(CurrencyUtils.parseAmountToCentavos("0"))
    assertNull(CurrencyUtils.parseAmountToCentavos("abc"))

    val formatted = CurrencyUtils.formatMetical(12550L)
    assertTrue(formatted.endsWith("MT"))
    assertTrue(formatted.contains("125,50"))

    val formattedThousands = CurrencyUtils.formatMetical(123456L)
    assertEquals("1.234,56 MT", formattedThousands)
  }

  @Test
  fun dateAndYearMonthHelpersWorkCorrectly() {
    val millis = DateUtils.utcMidnightMillis(2026, 12, 14)
    val (y, m, d) = DateUtils.componentsFromUtcMillis(millis)
    assertEquals(2026, y)
    assertEquals(12, m)
    assertEquals(14, d)
    assertEquals("14/12/2026", DateUtils.formatDate(y, m, d))

    val dec = YearMonthKey(2026, 12)
    assertEquals("Dezembro de 2026", dec.formattedLabel())
    assertEquals(31, dec.daysInMonth())
  }

  @Test
  fun allSevenCategoriesAreDefined() {
    assertEquals(7, ExpenseCategory.entries.size)
    assertEquals(ExpenseCategory.ALIMENTACAO, ExpenseCategory.fromKey("ALIMENTACAO"))
    assertEquals(ExpenseCategory.OUTROS, ExpenseCategory.fromKey("UNKNOWN"))
  }
}
