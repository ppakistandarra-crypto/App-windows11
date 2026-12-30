package com.example.ui.apps

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalFluentColors
import java.text.DecimalFormat
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

@Composable
fun CalculatorApp(onCopied: (String) -> Unit) {
    val fluent = LocalFluentColors.current
    val clipboard = LocalClipboardManager.current

    var display by remember { mutableStateOf("0") }
    var expression by remember { mutableStateOf("") }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var accumulator by remember { mutableStateOf<Double?>(null) }
    var resetOnNextDigit by remember { mutableStateOf(false) }
    var scientific by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    val historyList = remember { mutableStateListOf<String>() }

    val fmt = remember { DecimalFormat("#,##0.########") }

    fun formatValue(v: Double): String {
        if (v.isNaN() || v.isInfinite()) return "خطأ"
        return fmt.format(v)
    }

    fun currentDouble(): Double = display.replace(",", "").toDoubleOrNull() ?: 0.0

    fun compute(a: Double, b: Double, op: String): Double = when (op) {
        "+" -> a + b
        "−" -> a - b
        "×" -> a * b
        "÷" -> if (b == 0.0) Double.NaN else a / b
        "^" -> a.pow(b)
        else -> b
    }

    fun onDigit(d: String) {
        if (resetOnNextDigit || display == "0" || display == "خطأ") {
            display = if (d == ".") "0." else d
            resetOnNextDigit = false
        } else {
            if (d == "." && display.contains(".")) return
            display += d
        }
    }

    fun onOperator(op: String) {
        val value = currentDouble()
        if (accumulator != null && pendingOp != null && !resetOnNextDigit) {
            val res = compute(accumulator!!, value, pendingOp!!)
            accumulator = res
            display = formatValue(res)
        } else {
            accumulator = value
        }
        pendingOp = op
        expression = "${formatValue(accumulator ?: value)} $op"
        resetOnNextDigit = true
    }

    fun onEquals() {
        val op = pendingOp ?: return
        val a = accumulator ?: return
        val b = currentDouble()
        val res = compute(a, b, op)
        val resStr = formatValue(res)
        historyList.add(0, "${formatValue(a)} $op ${formatValue(b)} = $resStr")
        expression = "${formatValue(a)} $op ${formatValue(b)} ="
        display = resStr
        accumulator = null
        pendingOp = null
        resetOnNextDigit = true
    }

    fun onUnary(fnName: String, fn: (Double) -> Double) {
        val v = currentDouble()
        val res = fn(v)
        val resStr = formatValue(res)
        historyList.add(0, "$fnName(${formatValue(v)}) = $resStr")
        expression = "$fnName(${formatValue(v)})"
        display = resStr
        resetOnNextDigit = true
    }

    Column(modifier = Modifier.fillMaxSize().background(fluent.windowSurface).padding(10.dp)) {
        // Top header toggles
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (scientific) "علمية" else "قياسية",
                style = MaterialTheme.typography.titleMedium,
                color = fluent.textPrimary
            )
            Row {
                IconButton(onClick = { scientific = !scientific }) {
                    Icon(Icons.Rounded.Science, "وضع علمي", tint = if (scientific) fluent.accent else fluent.textSecondary)
                }
                IconButton(onClick = {
                    clipboard.setText(AnnotatedString(display))
                    onCopied("تم نسخ النتيجة")
                }) {
                    Icon(Icons.Rounded.ContentCopy, "نسخ", tint = fluent.textPrimary)
                }
                IconButton(onClick = { showHistory = !showHistory }) {
                    Icon(Icons.Rounded.History, "السجل", tint = if (showHistory) fluent.accent else fluent.textPrimary)
                }
            }
        }

        // Display area (LTR for natural numbers)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = expression,
                    style = MaterialTheme.typography.bodySmall,
                    color = fluent.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = display,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold,
                    color = fluent.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("calculator_display")
                )
            }
        }

        if (showHistory) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = fluent.card,
                modifier = Modifier.fillMaxSize()
            ) {
                if (historyList.isEmpty()) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("لا يوجد سجل عمليات بعد", color = fluent.textSecondary)
                    }
                } else {
                    LazyColumn(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(historyList) { entry ->
                            Text(
                                text = entry,
                                style = MaterialTheme.typography.bodyLarge,
                                color = fluent.textPrimary,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        } else {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (scientific) {
                        val sciRow = listOf(
                            "sin" to { onUnary("sin") { sin(Math.toRadians(it)) } },
                            "cos" to { onUnary("cos") { cos(Math.toRadians(it)) } },
                            "tan" to { onUnary("tan") { tan(Math.toRadians(it)) } },
                            "log" to { onUnary("log") { log10(it) } },
                            "ln" to { onUnary("ln") { ln(it) } }
                        )
                        Row(Modifier.fillMaxWidth().height(42.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            sciRow.forEach { (lbl, act) ->
                                CalcBtn(lbl, fluent.card, fluent.textPrimary, Modifier.weight(1f), act)
                            }
                        }
                        Row(Modifier.fillMaxWidth().height(42.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            CalcBtn("x²", fluent.card, fluent.textPrimary, Modifier.weight(1f)) { onUnary("sqr") { it * it } }
                            CalcBtn("√x", fluent.card, fluent.textPrimary, Modifier.weight(1f)) { onUnary("√") { sqrt(it) } }
                            CalcBtn("xʸ", fluent.card, fluent.textPrimary, Modifier.weight(1f)) { onOperator("^") }
                            CalcBtn("π", fluent.card, fluent.textPrimary, Modifier.weight(1f)) {
                                display = formatValue(PI); resetOnNextDigit = true
                            }
                            CalcBtn("1/x", fluent.card, fluent.textPrimary, Modifier.weight(1f)) {
                                onUnary("1/") { if (it == 0.0) Double.NaN else 1.0 / it }
                            }
                        }
                    }

                    Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CalcBtn("C", fluent.card, fluent.danger, Modifier.weight(1f)) {
                            display = "0"; expression = ""; accumulator = null; pendingOp = null; resetOnNextDigit = false
                        }
                        CalcBtn("CE", fluent.card, fluent.textPrimary, Modifier.weight(1f)) { display = "0" }
                        CalcBtn("%", fluent.card, fluent.textPrimary, Modifier.weight(1f)) {
                            display = formatValue(currentDouble() / 100.0); resetOnNextDigit = true
                        }
                        CalcBtn("÷", fluent.card, fluent.accent, Modifier.weight(1f)) { onOperator("÷") }
                    }
                    Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CalcBtn("7", fluent.titleBar, fluent.textPrimary, Modifier.weight(1f)) { onDigit("7") }
                        CalcBtn("8", fluent.titleBar, fluent.textPrimary, Modifier.weight(1f)) { onDigit("8") }
                        CalcBtn("9", fluent.titleBar, fluent.textPrimary, Modifier.weight(1f)) { onDigit("9") }
                        CalcBtn("×", fluent.card, fluent.accent, Modifier.weight(1f)) { onOperator("×") }
                    }
                    Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CalcBtn("4", fluent.titleBar, fluent.textPrimary, Modifier.weight(1f)) { onDigit("4") }
                        CalcBtn("5", fluent.titleBar, fluent.textPrimary, Modifier.weight(1f)) { onDigit("5") }
                        CalcBtn("6", fluent.titleBar, fluent.textPrimary, Modifier.weight(1f)) { onDigit("6") }
                        CalcBtn("−", fluent.card, fluent.accent, Modifier.weight(1f)) { onOperator("−") }
                    }
                    Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CalcBtn("1", fluent.titleBar, fluent.textPrimary, Modifier.weight(1f)) { onDigit("1") }
                        CalcBtn("2", fluent.titleBar, fluent.textPrimary, Modifier.weight(1f)) { onDigit("2") }
                        CalcBtn("3", fluent.titleBar, fluent.textPrimary, Modifier.weight(1f)) { onDigit("3") }
                        CalcBtn("+", fluent.card, fluent.accent, Modifier.weight(1f)) { onOperator("+") }
                    }
                    Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = fluent.card,
                            border = BorderStroke(0.5.dp, fluent.border),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    display = if (display.length > 1) display.dropLast(1) else "0"
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Backspace, "مسح", tint = fluent.textPrimary, modifier = Modifier.size(18.dp))
                            }
                        }
                        CalcBtn("0", fluent.titleBar, fluent.textPrimary, Modifier.weight(1f)) { onDigit("0") }
                        CalcBtn(".", fluent.titleBar, fluent.textPrimary, Modifier.weight(1f)) { onDigit(".") }
                        CalcBtn("=", fluent.accent, fluent.windowSurface, Modifier.weight(1f)) { onEquals() }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalcBtn(
    text: String,
    bgColor: androidx.compose.ui.graphics.Color,
    textColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val fluent = LocalFluentColors.current
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        border = BorderStroke(0.5.dp, fluent.border),
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = textColor
            )
        }
    }
}
