package com.hamo.iosphone.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hamo.iosphone.ui.IosType
import com.hamo.iosphone.ui.Plex
import java.math.BigDecimal
import java.math.RoundingMode

class CalcEngine {
    var display: String = "0"
        private set
    private var accumulator: Double = 0.0
    private var pendingOp: String? = null
    private var freshEntry = true

    fun press(key: String) {
        when {
            key == "AC" -> reset()
            key == "±" -> toggleSign()
            key == "%" -> percent()
            key == "÷" || key == "×" || key == "−" || key == "+" -> setOp(key)
            key == "=" -> equals()
            key == "." -> decimal()
            key == "⌫" -> backspace()
            key.length == 1 && key[0].isDigit() -> digit(key)
        }
    }

    private fun reset() {
        display = "0"; accumulator = 0.0; pendingOp = null; freshEntry = true
    }

    private fun digit(d: String) {
        display = if (freshEntry || display == "0") d else display + d
        freshEntry = false
    }

    private fun decimal() {
        if (freshEntry) { display = "0."; freshEntry = false; return }
        if (!display.contains(".")) display += "."
    }

    private fun toggleSign() {
        display = if (display.startsWith("-")) display.removePrefix("-") else if (display == "0") display else "-$display"
    }

    private fun percent() {
        val value = display.toDoubleOrNull() ?: return
        val result = value / 100.0
        display = format(result)
        freshEntry = true
    }

    private fun backspace() {
        if (freshEntry) return
        display = when {
            display.length <= 1 || (display.length == 2 && display.startsWith("-")) -> "0"
            else -> display.dropLast(1)
        }
    }

    private fun setOp(op: String) {
        val current = display.toDoubleOrNull() ?: return
        if (pendingOp != null && !freshEntry) {
            val result = apply(accumulator, current, pendingOp!!)
            display = format(result)
            accumulator = result
        } else {
            accumulator = current
        }
        pendingOp = op
        freshEntry = true
    }

    private fun equals() {
        val current = display.toDoubleOrNull() ?: return
        val op = pendingOp
        if (op != null) {
            val result = apply(accumulator, current, op)
            display = format(result)
            accumulator = result
            pendingOp = null
        }
        freshEntry = true
    }

    private fun apply(a: Double, b: Double, op: String): Double = when (op) {
        "+" -> a + b
        "−" -> a - b
        "×" -> a * b
        "÷" -> if (b == 0.0) Double.NaN else a / b
        else -> b
    }

    fun format(value: Double): String {
        if (value.isNaN()) return "خطأ"
        if (value.isInfinite()) return "خطأ"
        val rounded = BigDecimal(value).setScale(8, RoundingMode.HALF_UP).stripTrailingZeros()
        var text = rounded.toPlainString()
        if (text.length > 12) {
            text = BigDecimal(value).setScale(4, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
        }
        return text
    }
}

@Composable
fun CalculatorApp(onClose: () -> Unit) {
    val engine = remember { CalcEngine() }
    var display by remember { mutableStateOf(engine.display) }

    fun tap(key: String) {
        engine.press(key)
        display = engine.display
    }

    // iOS keeps the calculator LTR even in Arabic; numbers read left to right.
    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr
    ) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(horizontal = 14.dp)
            .padding(top = 30.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = display,
            color = Color.White,
            fontFamily = Plex,
            fontSize = 74.sp,
            maxLines = 1,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp).testTag("calcDisplay")
        )
        val rows = listOf(
            listOf("AC", "±", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "−"),
            listOf("1", "2", "3", "+"),
            listOf("0", ".", "=")
        )
        rows.forEachIndexed { rowIndex, row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { key ->
                    val isOperator = key in listOf("÷", "×", "−", "+", "=")
                    val isTop = rowIndex == 0
                    val bg = when {
                        isOperator -> Color(0xFFFF9F0A)
                        isTop -> Color(0xFFA5A5A5)
                        else -> Color(0xFF333333)
                    }
                    val textColor = if (isTop) Color.Black else Color.White
                    Box(
                        Modifier
                            .weight(if (key == "0") 2f else 1f)
                            .aspectRatio(if (key == "0") 2.1f else 1f)
                            .clip(CircleShape)
                            .background(bg)
                            .clickable { tap(key) }
                            .testTag("calcKey$key"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(key, color = textColor, fontFamily = Plex, fontSize = 30.sp)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
    }
}
