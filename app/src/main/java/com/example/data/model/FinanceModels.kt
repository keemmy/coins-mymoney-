package com.example.data.model

import androidx.annotation.Keep
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Calendar
import java.util.Locale
import kotlin.math.round

@Keep
@IgnoreExtraProperties
data class MoneyTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = TYPE_EXPENSE,
    val category: String = "",
    val note: String = "",
    val amount: Double = 0.0,
    val dateStr: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    companion object {
        const val TYPE_INCOME = "income"
        const val TYPE_EXPENSE = "expense"

        fun createPayload(
            userId: String,
            type: String,
            category: String,
            note: String,
            amount: Double,
            dateStr: String,
        ): Map<String, Any> = mapOf(
            "userId" to userId,
            "type" to type,
            "category" to category.trim().take(50),
            "note" to note.trim().take(120),
            "amount" to amount,
            "dateStr" to dateStr,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
    }
}

@Keep
@IgnoreExtraProperties
data class FinancialPlan(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateStr: String = "",
    val title: String = "",
    val amount: Double = 0.0,
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    companion object {
        fun createPayload(
            userId: String,
            dateStr: String,
            title: String,
            amount: Double,
        ): Map<String, Any> = mapOf(
            "userId" to userId,
            "dateStr" to dateStr,
            "title" to title.trim().take(120),
            "amount" to amount,
            "completed" to false,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
    }
}

data class CategoryOption(
    val name: String,
    val icon: ImageVector,
    val accentColor: Color,
)

object FinanceCategories {
    val incomeCategories = listOf(
        CategoryOption("เงินเดือน", Icons.Rounded.Work, Color(0xFF10B981)),
        CategoryOption("งานพิเศษ", Icons.Rounded.AutoAwesome, Color(0xFF8B5CF6)),
        CategoryOption("รายได้อื่นๆ", Icons.Rounded.CardGiftcard, Color(0xFFF59E0B)),
        CategoryOption("การลงทุน", Icons.AutoMirrored.Rounded.TrendingUp, Color(0xFF06B6D4)),
    )

    val expenseCategories = listOf(
        CategoryOption("ค่าอาหาร", Icons.Rounded.Restaurant, Color(0xFFEF4444)),
        CategoryOption("ค่าห้อง/บ้าน", Icons.Rounded.Home, Color(0xFFF97316)),
        CategoryOption("เดินทาง", Icons.Rounded.DirectionsCar, Color(0xFF3B82F6)),
        CategoryOption("ช้อปปิ้ง", Icons.Rounded.ShoppingBag, Color(0xFFEC4899)),
        CategoryOption("ความบันเทิง", Icons.Rounded.SportsEsports, Color(0xFFA855F7)),
        CategoryOption("อื่นๆ", Icons.Rounded.MoreHoriz, Color(0xFF64748B)),
    )

    fun listForType(type: String): List<CategoryOption> =
        if (type == MoneyTransaction.TYPE_INCOME) incomeCategories else expenseCategories

    fun defaultForType(type: String): String =
        if (type == MoneyTransaction.TYPE_INCOME) "เงินเดือน" else "ค่าอาหาร"
}

object ThaiDateUtils {
    private val thaiMonths = listOf(
        "มกราคม", "กุมภาพันธ์", "มีนาคม", "เมษายน", "พฤษภาคม", "มิถุนายน",
        "กรกฎาคม", "สิงหาคม", "กันยายน", "ตุลาคม", "พฤศจิกายน", "ธันวาคม"
    )

    private val thaiShortMonths = listOf(
        "ม.ค.", "ก.พ.", "มี.ค.", "เม.ย.", "พ.ค.", "มิ.ย.",
        "ก.ค.", "ส.ค.", "ก.ย.", "ต.ค.", "พ.ย.", "ธ.ค."
    )

    fun todayIso(): String {
        val cal = Calendar.getInstance()
        return formatIso(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun formatIso(year: Int, monthZeroBased: Int, day: Int): String {
        return String.format(Locale.US, "%04d-%02d-%02d", year, monthZeroBased + 1, day)
    }

    fun monthYearThai(year: Int, monthZeroBased: Int): String {
        val monthName = thaiMonths.getOrElse(monthZeroBased) { "" }
        return "$monthName ${year + 543}"
    }

    fun formatFullThaiDate(isoDate: String): String {
        val parts = isoDate.split("-")
        if (parts.size != 3) return isoDate
        val y = parts[0].toIntOrNull() ?: return isoDate
        val m = parts[1].toIntOrNull() ?: return isoDate
        val d = parts[2].toIntOrNull() ?: return isoDate
        val monthName = thaiMonths.getOrElse(m - 1) { "" }
        return "$d $monthName ${y + 543}"
    }

    fun formatShortThaiDate(isoDate: String): String {
        val parts = isoDate.split("-")
        if (parts.size != 3) return isoDate
        val y = parts[0].toIntOrNull() ?: return isoDate
        val m = parts[1].toIntOrNull() ?: return isoDate
        val d = parts[2].toIntOrNull() ?: return isoDate
        val monthName = thaiShortMonths.getOrElse(m - 1) { "" }
        return "$d $monthName ${y + 543}"
    }

    fun formatCurrency(amount: Double): String {
        val rounded = round(amount * 100.0) / 100.0
        return if (rounded % 1.0 == 0.0) {
            String.format(Locale.US, "%,.0f", rounded)
        } else {
            String.format(Locale.US, "%,.2f", rounded)
        }
    }
}

object CalculatorEngine {
    private val operators = setOf('+', '-', '*', '/')

    fun appendInput(current: String, token: String): String {
        if (token.isEmpty()) return current
        if (current.length >= 32) return current
        val ch = token.first()
        if (ch in operators) {
            if (current.isEmpty()) return if (ch == '-') "-" else "0$ch"
            val last = current.last()
            return if (last in operators) {
                current.dropLast(1) + ch
            } else if (last == '.') {
                current.dropLast(1) + ch
            } else {
                current + ch
            }
        }
        if (ch == '.') {
            val lastSegment = current.split('+', '-', '*', '/').lastOrNull().orEmpty()
            if (lastSegment.contains('.')) return current
            return if (current.isEmpty() || current.last() in operators) "${current}0." else "$current."
        }
        if (ch.isDigit()) {
            if (current == "0") return token
            val lastSegment = current.split('+', '-', '*', '/').lastOrNull().orEmpty()
            if (lastSegment == "0") {
                return current.dropLast(1) + token
            }
            return current + token
        }
        return current
    }

    fun backspace(current: String): String {
        return if (current.length <= 1) "0" else current.dropLast(1)
    }

    fun evaluate(expression: String): Double? {
        val sanitized = expression.trim()
            .replace("×", "*")
            .replace("÷", "/")
            .trimEnd('+', '-', '*', '/', '.')
        if (sanitized.isEmpty()) return 0.0

        return try {
            val result = parseExpression(sanitized)
            if (result.isNaN() || result.isInfinite()) null
            else round(result * 100.0) / 100.0
        } catch (_: Exception) {
            null
        }
    }

    fun formatEvaluated(value: Double): String {
        val rounded = round(value * 100.0) / 100.0
        if (rounded % 1.0 == 0.0) {
            return rounded.toLong().toString()
        }
        val formatted = String.format(Locale.US, "%.2f", rounded)
        return formatted.trimEnd('0').trimEnd('.')
    }

    private fun parseExpression(expr: String): Double {
        var idx = 0

        fun skipSpaces() {
            while (idx < expr.length && expr[idx] == ' ') idx++
        }

        fun parseFactor(): Double {
            skipSpaces()
            var sign = 1.0
            if (idx < expr.length && (expr[idx] == '+' || expr[idx] == '-')) {
                if (expr[idx] == '-') sign = -1.0
                idx++
            }
            val start = idx
            while (idx < expr.length && (expr[idx].isDigit() || expr[idx] == '.')) {
                idx++
            }
            if (start == idx) throw IllegalArgumentException("Expected number")
            return sign * expr.substring(start, idx).toDouble()
        }

        fun parseTerm(): Double {
            var value = parseFactor()
            while (true) {
                skipSpaces()
                if (idx >= expr.length) break
                when (expr[idx]) {
                    '*' -> {
                        idx++
                        value *= parseFactor()
                    }
                    '/' -> {
                        idx++
                        val divisor = parseFactor()
                        if (divisor == 0.0) throw ArithmeticException("Division by zero")
                        value /= divisor
                    }
                    else -> break
                }
            }
            return value
        }

        var value = parseTerm()
        while (true) {
            skipSpaces()
            if (idx >= expr.length) break
            when (expr[idx]) {
                '+' -> {
                    idx++
                    value += parseTerm()
                }
                '-' -> {
                    idx++
                    value -= parseTerm()
                }
                else -> throw IllegalArgumentException("Unexpected character: ${expr[idx]}")
            }
        }
        return value
    }
}
