package com.example.mycalc

import android.content.SharedPreferences
import android.os.Bundle
import android.content.Context
import android.graphics.Canvas as AndroidCanvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.view.MotionEvent
import android.view.View

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

import androidx.compose.animation.core.animateFloatAsState

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Settings

import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

// ============================================================
// MAIN ACTIVITY
// ============================================================

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CalculatorApp(this)
        }
    }
}

// ============================================================
// DATA
// ============================================================

data class CalculatorTheme(
    val backgroundTop: Color,
    val backgroundBottom: Color,

    val numberButton: Color,
    val numberText: Color,

    val specialButton: Color,
    val specialText: Color,

    val operatorButton: Color,
    val operatorText: Color,

    val displayNumber: Color,

    val settingsButton: Color
)

data class CalculationHistory(
    val expression: String,
    val result: String
)

// ============================================================
// DEFAULT THEME
// ============================================================

fun defaultTheme(): CalculatorTheme {
    return CalculatorTheme(
        backgroundTop = Color(0xFF151515),
        backgroundBottom = Color(0xFF050505),

        numberButton = Color(0xFF2B2B2B),
        numberText = Color.White,

        specialButton = Color(0xFF6B6B6B),
        specialText = Color.White,

        operatorButton = Color(0xFFFF9500),
        operatorText = Color.White,

        displayNumber = Color.White,

        settingsButton = Color(0xFF333333)
    )
}

// ============================================================
// SAVE THEME
// ============================================================

fun saveTheme(
    preferences: SharedPreferences,
    theme: CalculatorTheme
) {
    preferences.edit()
        .putInt("backgroundTop", theme.backgroundTop.toArgb())
        .putInt("backgroundBottom", theme.backgroundBottom.toArgb())
        .putInt("numberButton", theme.numberButton.toArgb())
        .putInt("numberText", theme.numberText.toArgb())
        .putInt("specialButton", theme.specialButton.toArgb())
        .putInt("specialText", theme.specialText.toArgb())
        .putInt("operatorButton", theme.operatorButton.toArgb())
        .putInt("operatorText", theme.operatorText.toArgb())
        .putInt("displayNumber", theme.displayNumber.toArgb())
        .putInt("settingsButton", theme.settingsButton.toArgb())
        .apply()
}

// ============================================================
// LOAD THEME
// ============================================================

fun loadTheme(
    preferences: SharedPreferences
): CalculatorTheme {

    val default = defaultTheme()

    return CalculatorTheme(

        backgroundTop = Color(
            preferences.getInt(
                "backgroundTop",
                default.backgroundTop.toArgb()
            )
        ),

        backgroundBottom = Color(
            preferences.getInt(
                "backgroundBottom",
                default.backgroundBottom.toArgb()
            )
        ),

        numberButton = Color(
            preferences.getInt(
                "numberButton",
                default.numberButton.toArgb()
            )
        ),

        numberText = Color(
            preferences.getInt(
                "numberText",
                default.numberText.toArgb()
            )
        ),

        specialButton = Color(
            preferences.getInt(
                "specialButton",
                default.specialButton.toArgb()
            )
        ),

        specialText = Color(
            preferences.getInt(
                "specialText",
                default.specialText.toArgb()
            )
        ),

        operatorButton = Color(
            preferences.getInt(
                "operatorButton",
                default.operatorButton.toArgb()
            )
        ),

        operatorText = Color(
            preferences.getInt(
                "operatorText",
                default.operatorText.toArgb()
            )
        ),

        displayNumber = Color(
            preferences.getInt(
                "displayNumber",
                default.displayNumber.toArgb()
            )
        ),

        settingsButton = Color(
            preferences.getInt(
                "settingsButton",
                default.settingsButton.toArgb()
            )
        )
    )
}

// ============================================================
// SAVE HISTORY
// ============================================================

fun saveCalculationHistory(
    preferences: SharedPreferences,
    calculation: CalculationHistory
) {

    val separator = "\u001F"
    val fieldSeparator = "\u001E"

    val existing = preferences.getString(
        "calculation_history",
        ""
    ) ?: ""

    val encoded =
        calculation.expression +
                fieldSeparator +
                calculation.result

    val updated = if (existing.isEmpty()) {
        encoded
    } else {
        encoded + separator + existing
    }

    val entries = updated
        .split(separator)
        .take(100)

    preferences.edit()
        .putString(
            "calculation_history",
            entries.joinToString(separator)
        )
        .apply()
}

// ============================================================
// LOAD HISTORY
// ============================================================

fun loadCalculationHistory(
    preferences: SharedPreferences
): List<CalculationHistory> {

    val separator = "\u001F"
    val fieldSeparator = "\u001E"

    val saved = preferences.getString(
        "calculation_history",
        ""
    ) ?: ""

    if (saved.isEmpty()) {
        return emptyList()
    }

    return saved
        .split(separator)
        .mapNotNull { entry ->

            val parts = entry.split(fieldSeparator)

            if (parts.size >= 2) {
                CalculationHistory(
                    expression = parts[0],
                    result = parts[1]
                )
            } else {
                null
            }
        }
}

// ============================================================
// MAIN APP
// ============================================================

@Composable
fun CalculatorApp(context: Context) {

    val preferences = remember {
        context.getSharedPreferences(
            "mycalc_theme",
            Context.MODE_PRIVATE
        )
    }

    var theme by remember {
        mutableStateOf(loadTheme(preferences))
    }

    var showCustomizer by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var restoredResult by remember { mutableStateOf<String?>(null) }

    if (showCustomizer) {

        ThemeCustomizer(
            theme = theme,
            onThemeChanged = { updatedTheme ->
                // Update the UI immediately. Persistence is committed
                // when the user taps Done, keeping color dragging smooth.
                theme = updatedTheme
            },
            onReset = {
                val reset = defaultTheme()
                theme = reset
                saveTheme(preferences, reset)
            },
            onBack = {
                saveTheme(preferences, theme)
                showCustomizer = false
            }
        )

    } else if (showHistory) {

        HistoryScreen(
            theme = theme,
            preferences = preferences,
            onBack = {
                showHistory = false
            },
            onSelectResult = { result ->
                restoredResult = result
                showHistory = false
            }
        )

    } else {

        CalculatorScreen(
            theme = theme,
            preferences = preferences,
            restoredResult = restoredResult,
            onRestoredResultUsed = {
                restoredResult = null
            },
            onCustomize = {
                showCustomizer = true
            },
            onHistory = {
                showHistory = true
            }
        )
    }
}

// ============================================================
// CALCULATOR
// ============================================================

@Composable
fun CalculatorScreen(
    theme: CalculatorTheme,
    preferences: SharedPreferences,
    restoredResult: String?,
    onRestoredResultUsed: () -> Unit,
    onCustomize: () -> Unit,
    onHistory: () -> Unit
) {

    var display by remember { mutableStateOf("0") }

    // Example:
    // 25 × 4 + 50 − 20
    // The list stores the entered numbers and operators in order.
    var expressionParts by remember { mutableStateOf(emptyList<String>()) }

    var resetDisplay by remember { mutableStateOf(false) }
    var justCalculated by remember { mutableStateOf(false) }
    var expressionText by remember { mutableStateOf("") }

    val haptic = LocalHapticFeedback.current

    // --------------------------------------------------------
    // RESTORE HISTORY RESULT
    // --------------------------------------------------------

    LaunchedEffect(restoredResult) {
        if (restoredResult != null) {
            display = restoredResult
            expressionParts = emptyList()
            resetDisplay = false
            justCalculated = true
            expressionText = ""
            onRestoredResultUsed()
        }
    }

    // --------------------------------------------------------
    // NUMBER
    // --------------------------------------------------------

    fun inputNumber(number: String) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)

        // Starting a completely new calculation after pressing =.
        if (justCalculated) {
            expressionParts = emptyList()
            expressionText = ""
            display = number
            justCalculated = false
            resetDisplay = false
            return
        }

        if (resetDisplay || display == "0") {
            display = number
            resetDisplay = false
        } else {
            display += number
        }
    }

    // --------------------------------------------------------
    // DECIMAL
    // --------------------------------------------------------

    fun inputDecimal() {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)

        if (justCalculated) {
            expressionParts = emptyList()
            expressionText = ""
            display = "0."
            justCalculated = false
            resetDisplay = false
        } else if (resetDisplay) {
            display = "0."
            resetDisplay = false
        } else if (!display.contains(".")) {
            display += "."
        }
    }

    // --------------------------------------------------------
    // CLEAR
    // --------------------------------------------------------

    fun clear() {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)

        display = "0"
        expressionParts = emptyList()
        resetDisplay = false
        justCalculated = false
        expressionText = ""
    }

    // --------------------------------------------------------
    // BACKSPACE
    // --------------------------------------------------------

    fun backspace() {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)

        if (justCalculated) {
            display = "0"
            expressionParts = emptyList()
            expressionText = ""
            justCalculated = false
            resetDisplay = false
            return
        }

        if (resetDisplay) return

        display = if (display.length > 1) {
            display.dropLast(1)
        } else {
            "0"
        }
    }

    // --------------------------------------------------------
    // SIGN
    // --------------------------------------------------------

    fun toggleSign() {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)

        if (display != "0") {
            display = if (display.startsWith("-")) {
                display.removePrefix("-")
            } else {
                "-$display"
            }
        }
    }

    // --------------------------------------------------------
    // PERCENT
    // --------------------------------------------------------

    fun percentage() {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)

        val value = display.toDoubleOrNull()
        if (value != null) {
            display = formatNumber(value / 100)
        }
    }

    // --------------------------------------------------------
    // OPERATION
    // --------------------------------------------------------

    fun chooseOperation(selectedOperation: String) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)

        // After =, continue using the result as the first number.
        if (justCalculated) {
            expressionParts = listOf(display, selectedOperation)
            expressionText = "$display $selectedOperation"
            justCalculated = false
            resetDisplay = true
            return
        }

        // If the user taps operators repeatedly, replace the last operator
        // instead of creating an invalid expression such as 25 × +.
        if (resetDisplay && expressionParts.isNotEmpty()) {
            val last = expressionParts.last()
            if (isCalculatorOperator(last)) {
                expressionParts =
                    expressionParts.dropLast(1) + selectedOperation

                expressionText = expressionParts.joinToString(" ")
                return
            }
        }

        val updatedParts = if (expressionParts.isEmpty()) {
            listOf(display, selectedOperation)
        } else {
            expressionParts + display + selectedOperation
        }

        expressionParts = updatedParts
        expressionText = updatedParts.joinToString(" ")
        resetDisplay = true
    }

    // --------------------------------------------------------
    // CALCULATE
    // --------------------------------------------------------

    fun calculate() {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)

        if (expressionParts.isEmpty()) return

        // If the last action was an operator, there is no second
        // number yet, so do nothing. Once the user enters a number,
        // resetDisplay becomes false and calculation can continue.
        if (resetDisplay &&
            expressionParts.isNotEmpty() &&
            isCalculatorOperator(expressionParts.last())
        ) return

        val completeExpression = expressionParts + display
        val result = evaluateExpression(completeExpression)

        if (result == null) {
            expressionText = completeExpression.joinToString(" ") + " ="
            display = "Error"
            expressionParts = emptyList()
            resetDisplay = true
            justCalculated = true
            return
        }

        val resultText = formatNumber(result)
        val fullExpression = completeExpression.joinToString(" ")

        expressionText = "$fullExpression ="
        display = resultText
        expressionParts = emptyList()
        resetDisplay = true
        justCalculated = true

        saveCalculationHistory(
            preferences,
            CalculationHistory(
                expression = fullExpression,
                result = resultText
            )
        )
    }

    // ========================================================
    // UI — iPhone-style calculator layout
    // ========================================================

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(theme.backgroundTop, theme.backgroundBottom)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header: history, centered title, settings.
            Row(
                modifier = Modifier.fillMaxWidth().height(54.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(48.dp)
                        .background(theme.settingsButton, RoundedCornerShape(16.dp))
                        .clickable { onHistory() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "◴", color = theme.displayNumber, fontSize = 29.sp)
                }

                Text(
                    text = "M Y   C A L C",
                    color = theme.displayNumber.copy(alpha = 0.62f),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Box(
                    modifier = Modifier.size(48.dp)
                        .background(theme.settingsButton, RoundedCornerShape(16.dp))
                        .clickable { onCustomize() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "☷", color = theme.displayNumber, fontSize = 30.sp)
                }
            }

            // Breathing space between the header and display, like the reference.
            Spacer(modifier = Modifier.weight(0.9f))

            // Rounded display panel.
            Column(
                modifier = Modifier.fillMaxWidth()
                    .border(1.dp, Color.White.copy(alpha = 0.055f), RoundedCornerShape(30.dp))
                    .background(Color.White.copy(alpha = 0.055f), RoundedCornerShape(30.dp))
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                if (expressionText.isNotEmpty()) {
                    Text(
                        text = expressionText,
                        color = theme.displayNumber.copy(alpha = 0.48f),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.End,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                val resultFontSize = when {
                    display.length <= 8 -> 64.sp
                    display.length <= 11 -> 52.sp
                    display.length <= 15 -> 42.sp
                    display.length <= 19 -> 34.sp
                    else -> 28.sp
                }
                Text(
                    text = display,
                    color = theme.displayNumber,
                    fontSize = resultFontSize,
                    fontWeight = FontWeight.Light,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Five rows and four columns, with backspace at bottom-left.
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CalculatorRow {
                    CalculatorButton(text = "AC", background = theme.specialButton, textColor = theme.specialText, onClick = { clear() })
                    CalculatorButton(text = "+/−", background = theme.specialButton, textColor = theme.specialText, onClick = { toggleSign() })
                    CalculatorButton(text = "%", background = theme.specialButton, textColor = theme.specialText, onClick = { percentage() })
                    CalculatorButton(text = "÷", background = theme.operatorButton, textColor = theme.operatorText, onClick = { chooseOperation("÷") })
                }
                CalculatorRow {
                    CalculatorButton(text = "7", background = theme.numberButton, textColor = theme.numberText, onClick = { inputNumber("7") })
                    CalculatorButton(text = "8", background = theme.numberButton, textColor = theme.numberText, onClick = { inputNumber("8") })
                    CalculatorButton(text = "9", background = theme.numberButton, textColor = theme.numberText, onClick = { inputNumber("9") })
                    CalculatorButton(text = "×", background = theme.operatorButton, textColor = theme.operatorText, onClick = { chooseOperation("×") })
                }
                CalculatorRow {
                    CalculatorButton(text = "4", background = theme.numberButton, textColor = theme.numberText, onClick = { inputNumber("4") })
                    CalculatorButton(text = "5", background = theme.numberButton, textColor = theme.numberText, onClick = { inputNumber("5") })
                    CalculatorButton(text = "6", background = theme.numberButton, textColor = theme.numberText, onClick = { inputNumber("6") })
                    CalculatorButton(text = "−", background = theme.operatorButton, textColor = theme.operatorText, onClick = { chooseOperation("-") })
                }
                CalculatorRow {
                    CalculatorButton(text = "1", background = theme.numberButton, textColor = theme.numberText, onClick = { inputNumber("1") })
                    CalculatorButton(text = "2", background = theme.numberButton, textColor = theme.numberText, onClick = { inputNumber("2") })
                    CalculatorButton(text = "3", background = theme.numberButton, textColor = theme.numberText, onClick = { inputNumber("3") })
                    CalculatorButton(text = "+", background = theme.operatorButton, textColor = theme.operatorText, onClick = { chooseOperation("+") })
                }
                CalculatorRow {
                    CalculatorButton(text = "⌫", background = theme.specialButton, textColor = theme.specialText, onClick = { backspace() })
                    CalculatorButton(text = "0", background = theme.numberButton, textColor = theme.numberText, onClick = { inputNumber("0") })
                    CalculatorButton(text = ".", background = theme.numberButton, textColor = theme.numberText, onClick = { inputDecimal() })
                    CalculatorButton(text = "=", background = theme.operatorButton, textColor = theme.operatorText, onClick = { calculate() })
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

// ============================================================
// EXPRESSION HELPERS
// ============================================================

fun isCalculatorOperator(value: String): Boolean {
    return value == "+" ||
            value == "-" ||
            value == "×" ||
            value == "÷"
}

// Evaluates multiplication/division before addition/subtraction,
// just like a normal calculator.
fun evaluateExpression(parts: List<String>): Double? {
    if (parts.isEmpty()) return null

    val values = mutableListOf<Double>()
    val operators = mutableListOf<String>()

    for (part in parts) {
        if (isCalculatorOperator(part)) {
            operators.add(part)
        } else {
            val number = part.toDoubleOrNull() ?: return null
            values.add(number)
        }
    }

    if (values.size != operators.size + 1) return null

    // First resolve × and ÷.
    val reducedValues = mutableListOf<Double>()
    val reducedOperators = mutableListOf<String>()

    var current = values[0]

    for (index in operators.indices) {
        val operator = operators[index]
        val next = values[index + 1]

        when (operator) {
            "×" -> current *= next
            "÷" -> {
                if (next == 0.0) return null
                current /= next
            }
            "+", "-" -> {
                reducedValues.add(current)
                reducedOperators.add(operator)
                current = next
            }
            else -> return null
        }
    }

    reducedValues.add(current)

    // Then resolve + and - from left to right.
    var result = reducedValues[0]

    for (index in reducedOperators.indices) {
        result = when (reducedOperators[index]) {
            "+" -> result + reducedValues[index + 1]
            "-" -> result - reducedValues[index + 1]
            else -> return null
        }
    }

    return if (result.isFinite()) result else null
}

// ============================================================
// CALCULATOR ROW
// ============================================================

@Composable
fun CalculatorRow(
    content: @Composable RowScope.() -> Unit
) {

    Row(

        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 0.dp),

        horizontalArrangement =
            Arrangement.spacedBy(8.dp),

        content = content
    )
}

// ============================================================
// CALCULATOR BUTTON
// ============================================================

@Composable
fun RowScope.CalculatorButton(

    text: String,

    background: Color,

    textColor: Color,

    modifier: Modifier =
        Modifier.weight(1f),

    onClick: () -> Unit

) {

    var pressed by remember {
        mutableStateOf(false)
    }

    val scale by animateFloatAsState(

        targetValue =
            if (pressed) 0.92f else 1f,

        label = "buttonScale"
    )

    Box(

        modifier = modifier
            .height(68.dp)
            .scale(scale)
            .background(
                color = background,
                shape = RoundedCornerShape(24.dp)
            )
            .clickable {

                pressed = true

                onClick()

                pressed = false
            },

        contentAlignment =
            Alignment.Center
    ) {

        androidx.compose.material3.Text(

            text = text,

            color = textColor,

            fontSize = 26.sp,

            fontWeight =
                FontWeight.Medium
        )
    }
}

// ============================================================
// HISTORY SCREEN
// ============================================================

@Composable
fun HistoryScreen(

    theme: CalculatorTheme,

    preferences: SharedPreferences,

    onBack: () -> Unit,

    onSelectResult: (String) -> Unit

) {

    val haptic =
        LocalHapticFeedback.current

    var history by remember {

        mutableStateOf(
            loadCalculationHistory(
                preferences
            )
        )
    }

    Box(

        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        theme.backgroundTop,
                        theme.backgroundBottom
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
    ) {

        Column(
            modifier =
                Modifier.fillMaxSize()
        ) {

            Row(

                modifier =
                    Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceBetween,

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                androidx.compose.material3.Text(

                    text = "History",

                    color =
                        theme.displayNumber,

                    fontSize = 32.sp,

                    fontWeight =
                        FontWeight.Bold
                )

                Row {

                    androidx.compose.material3.Text(

                        text = "Clear",

                        color =
                            theme.operatorButton,

                        fontSize = 16.sp,

                        modifier = Modifier
                            .clickable {

                                haptic.performHapticFeedback(
                                    HapticFeedbackType.LongPress
                                )

                                preferences
                                    .edit()
                                    .remove(
                                        "calculation_history"
                                    )
                                    .apply()

                                history =
                                    emptyList()
                            }
                            .padding(12.dp)
                    )

                    androidx.compose.material3.Text(

                        text = "✕",

                        color =
                            theme.displayNumber,

                        fontSize = 24.sp,

                        modifier = Modifier
                            .clickable {
                                onBack()
                            }
                            .padding(12.dp)
                    )
                }
            }

            Spacer(
                modifier =
                    Modifier.height(16.dp)
            )

            if (history.isEmpty()) {

                Box(

                    modifier =
                        Modifier.fillMaxSize(),

                    contentAlignment =
                        Alignment.Center
                ) {

                    androidx.compose.material3.Text(

                        text =
                            "No calculations yet",

                        color =
                            theme.displayNumber.copy(
                                alpha = 0.6f
                            ),

                        fontSize = 20.sp
                    )
                }

            } else {

                LazyColumn(

                    modifier =
                        Modifier.fillMaxSize(),

                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    items(history) { item ->

                        HistoryItem(

                            item = item,

                            theme = theme,

                            onClick = {

                                haptic.performHapticFeedback(
                                    HapticFeedbackType.LongPress
                                )

                                onSelectResult(
                                    item.result
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

// ============================================================
// HISTORY ITEM
// ============================================================

@Composable
fun HistoryItem(

    item: CalculationHistory,

    theme: CalculatorTheme,

    onClick: () -> Unit

) {

    Column(

        modifier = Modifier
            .fillMaxWidth()
            .background(
                color =
                    theme.numberButton,
                shape =
                    RoundedCornerShape(18.dp)
            )
            .clickable {
                onClick()
            }
            .padding(18.dp)
    ) {

        androidx.compose.material3.Text(

            text =
                item.expression,

            color =
                theme.displayNumber.copy(
                    alpha = 0.65f
                ),

            fontSize = 17.sp
        )

        Spacer(
            modifier =
                Modifier.height(5.dp)
        )

        androidx.compose.material3.Text(

            text =
                "= ${item.result}",

            color =
                theme.displayNumber,

            fontSize = 27.sp,

            fontWeight =
                FontWeight.SemiBold
        )
    }
}

// ============================================================
// THEME CUSTOMIZER
// ============================================================

@Composable
fun ThemeCustomizer(
    theme: CalculatorTheme,
    onThemeChanged: (CalculatorTheme) -> Unit,
    onReset: () -> Unit,
    onBack: () -> Unit
) {

    var editableTheme by remember(theme) {
        mutableStateOf(theme)
    }

    var selectedColorName by remember {
        mutableStateOf("Background Top")
    }

    var selectedColor by remember {
        mutableStateOf(theme.backgroundTop)
    }

    var colorPickerDragging by remember { mutableStateOf(false) }
    var hexInput by remember { mutableStateOf(colorHex(theme.backgroundTop)) }
    var hexError by remember { mutableStateOf(false) }


    val colorOptions = listOf(
        "Background Top" to editableTheme.backgroundTop,
        "Background Bottom" to editableTheme.backgroundBottom,
        "Number Buttons" to editableTheme.numberButton,
        "Number Text" to editableTheme.numberText,
        "AC / ± / % Buttons" to editableTheme.specialButton,
        "AC / ± / % Text" to editableTheme.specialText,
        "Operator Buttons" to editableTheme.operatorButton,
        "Operator Text" to editableTheme.operatorText,
        "Display Number" to editableTheme.displayNumber,
        "Settings Button" to editableTheme.settingsButton
    )

    fun updateSelectedColor(color: Color) {
        selectedColor = color
        hexInput = colorHex(color)
        hexError = false

        editableTheme = when (selectedColorName) {
            "Background Top" ->
                editableTheme.copy(backgroundTop = color)

            "Background Bottom" ->
                editableTheme.copy(backgroundBottom = color)

            "Number Buttons" ->
                editableTheme.copy(numberButton = color)

            "Number Text" ->
                editableTheme.copy(numberText = color)

            "AC / ± / % Buttons" ->
                editableTheme.copy(specialButton = color)

            "AC / ± / % Text" ->
                editableTheme.copy(specialText = color)

            "Operator Buttons" ->
                editableTheme.copy(operatorButton = color)

            "Operator Text" ->
                editableTheme.copy(operatorText = color)

            "Display Number" ->
                editableTheme.copy(displayNumber = color)

            "Settings Button" ->
                editableTheme.copy(settingsButton = color)

            else -> editableTheme
        }

        onThemeChanged(editableTheme)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        editableTheme.backgroundTop,
                        editableTheme.backgroundBottom
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {

        // --------------------------------------------------------
        // HEADER
        // --------------------------------------------------------

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 18.dp,
                    vertical = 14.dp
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column {
                Text(
                    text = "Appearance",
                    color = editableTheme.displayNumber,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Make your calculator yours",
                    color = editableTheme.displayNumber.copy(alpha = 0.55f),
                    fontSize = 14.sp
                )
            }

            Box(
                modifier = Modifier
                    .background(
                        color = editableTheme.operatorButton.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .clickable { onBack() }
                    .padding(
                        horizontal = 16.dp,
                        vertical = 10.dp
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Done",
                    color = editableTheme.operatorButton,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        val colorScrollState = rememberScrollState()

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(
                    state = colorScrollState,
                    enabled = !colorPickerDragging
                )
                .padding(horizontal = 16.dp)
        ) {

            // ----------------------------------------------------
            // LIVE PREVIEW CARD
            // ----------------------------------------------------

            Text(
                text = "Live Preview",
                color = editableTheme.displayNumber,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(10.dp))

            ThemePreview(theme = editableTheme)

            Spacer(modifier = Modifier.height(24.dp))

            // ----------------------------------------------------
            // COLOR SELECTION
            // ----------------------------------------------------

            Text(
                text = "Customize Colors",
                color = editableTheme.displayNumber,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Select an element, then use the picker below.",
                color = editableTheme.displayNumber.copy(alpha = 0.55f),
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            colorOptions.forEach { option ->
                val name = option.first
                val color = option.second
                val selected = selectedColorName == name

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = if (selected) {
                                editableTheme.operatorButton.copy(alpha = 0.13f)
                            } else {
                                Color.White.copy(alpha = 0.045f)
                            },
                            shape = RoundedCornerShape(16.dp)
                        )
                        .border(
                            width = if (selected) 1.dp else 0.dp,
                            color = if (selected) {
                                editableTheme.operatorButton.copy(alpha = 0.65f)
                            } else {
                                Color.Transparent
                            },
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable {
                            selectedColorName = name
                            selectedColor = color
                            hexInput = colorHex(color)
                            hexError = false
                        }
                        .padding(
                            horizontal = 13.dp,
                            vertical = 11.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(
                                color = color,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = 0.20f),
                                shape = RoundedCornerShape(12.dp)
                            )
                    )

                    Spacer(modifier = Modifier.width(13.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = name,
                            color = editableTheme.displayNumber,
                            fontSize = 15.sp,
                            fontWeight = if (selected) {
                                FontWeight.SemiBold
                            } else {
                                FontWeight.Normal
                            }
                        )

                        Text(
                            text = colorHex(color),
                            color = editableTheme.displayNumber.copy(alpha = 0.45f),
                            fontSize = 12.sp
                        )
                    }

                    if (selected) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .background(
                                    color = editableTheme.operatorButton,
                                    shape = RoundedCornerShape(50)
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(7.dp))
            }

            Spacer(modifier = Modifier.height(18.dp))

            // ----------------------------------------------------
            // COLOR PICKER CARD
            // ----------------------------------------------------

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = Color.White.copy(alpha = 0.055f),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .padding(14.dp)
            ) {

                Column {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = selectedColorName,
                                color = editableTheme.displayNumber,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                text = colorHex(selectedColor),
                                color = editableTheme.displayNumber.copy(alpha = 0.50f),
                                fontSize = 12.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(
                                    color = selectedColor,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = Color.White.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Enter a HEX colour code",
                        color = editableTheme.displayNumber,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = hexInput,
                            onValueChange = { value ->
                                hexInput = value.filter { it.isDigit() || it.lowercaseChar() in 'a'..'f' || it == '#' }
                                    .take(7)
                                hexError = false
                            },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            label = { Text("HEX code") },
                            placeholder = { Text("FF9500") },
                            isError = hexError
                        )

                        Box(
                            modifier = Modifier
                                .height(54.dp)
                                .background(
                                    color = editableTheme.operatorButton,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    val normalized = hexInput.trim().removePrefix("#")
                                    if (normalized.length == 6 && normalized.all { it.isDigit() || it.lowercaseChar() in 'a'..'f' }) {
                                        val parsed = runCatching {
                                            Color(android.graphics.Color.parseColor("#$normalized"))
                                        }.getOrNull()
                                        if (parsed != null) {
                                            updateSelectedColor(parsed)
                                        } else {
                                            hexError = true
                                        }
                                    } else {
                                        hexError = true
                                    }
                                }
                                .padding(horizontal = 18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Apply",
                                color = editableTheme.operatorText,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    if (hexError) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Enter a valid 6-digit HEX code, e.g. #FF9500",
                            color = Color(0xFFFF6B6B),
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    ColorPicker(
                        color = selectedColor,
                        onColorChanged = { newColor ->
                            updateSelectedColor(newColor)
                        },
                        onDraggingChanged = { dragging ->
                            colorPickerDragging = dragging
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // --------------------------------------------------------
        // RESET
        // --------------------------------------------------------

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 16.dp,
                    vertical = 12.dp
                )
                .height(54.dp)
                .background(
                    color = editableTheme.specialButton.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(17.dp)
                )
                .clickable {
                    val reset = defaultTheme()

                    editableTheme = reset
                    selectedColorName = "Background Top"
                    selectedColor = reset.backgroundTop
                    hexInput = colorHex(reset.backgroundTop)
                    hexError = false

                    onReset()
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Reset to Default Theme",
                color = editableTheme.specialText,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

// ============================================================
// THEME PREVIEW
// ============================================================

@Composable
fun ThemePreview(
    theme: CalculatorTheme
) {

    Column(

        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.10f),
                shape = RoundedCornerShape(24.dp)
            )
            .background(

                Brush.verticalGradient(

                    colors = listOf(
                        theme.backgroundTop,
                        theme.backgroundBottom
                    )
                ),

                shape =
                    RoundedCornerShape(24.dp)
            )
            .padding(14.dp)
    ) {

        androidx.compose.material3.Text(

            text = "1234.56",

            color =
                theme.displayNumber,

            fontSize = 34.sp,

            modifier =
                Modifier.fillMaxWidth(),

            textAlign =
                TextAlign.End
        )

        Spacer(
            modifier =
                Modifier.height(10.dp)
        )

        Row(

            modifier =
                Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.spacedBy(7.dp)
        ) {

            PreviewButton(
                text = "AC",
                background =
                    theme.specialButton,
                textColor =
                    theme.specialText
            )

            PreviewButton(
                text = "7",
                background =
                    theme.numberButton,
                textColor =
                    theme.numberText
            )

            PreviewButton(
                text = "8",
                background =
                    theme.numberButton,
                textColor =
                    theme.numberText
            )

            PreviewButton(
                text = "+",
                background =
                    theme.operatorButton,
                textColor =
                    theme.operatorText
            )
        }
    }
}

// ============================================================
// PREVIEW BUTTON
// ============================================================

@Composable
fun RowScope.PreviewButton(

    text: String,

    background: Color,

    textColor: Color

) {

    Box(

        modifier = Modifier
            .weight(1f)
            .height(45.dp)
            .background(
                color = background,
                shape =
                    RoundedCornerShape(12.dp)
            ),

        contentAlignment =
            Alignment.Center
    ) {

        androidx.compose.material3.Text(

            text = text,

            color = textColor,

            fontSize = 15.sp,

            fontWeight =
                FontWeight.Medium
        )
    }
}

// ============================================================
// COLOR PICKER
// ============================================================

class ColorPickerAndroidView(
    context: Context
) : View(context) {

    var onColorChanged: ((Color) -> Unit)? = null
    var onDraggingChanged: ((Boolean) -> Unit)? = null

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var hsv = floatArrayOf(0f, 1f, 1f)
    private var currentColor = Color.Red

    init {
        isClickable = true
        isFocusable = true
        paint.isAntiAlias = true
    }

    fun setColor(color: Color) {
        if (currentColor.toArgb() == color.toArgb()) return
        currentColor = color
        hsv = rgbToHsv(color)
        invalidate()
    }

    private fun updateFromPosition(x: Float, y: Float, hueOnly: Boolean) {
        val w = width.toFloat().coerceAtLeast(1f)
        val h = height.toFloat().coerceAtLeast(1f)

        if (hueOnly) {
            hsv[0] = ((x / w).coerceIn(0f, 1f)) * 360f
        } else {
            hsv[1] = (x / w).coerceIn(0f, 1f)
            hsv[2] = (1f - y / h).coerceIn(0f, 1f)
        }

        currentColor = Color.hsv(hsv[0], hsv[1], hsv[2])
        onColorChanged?.invoke(currentColor)
        invalidate()
    }

    override fun onDraw(canvas: AndroidCanvas) {
        super.onDraw(canvas)

        val w = width.toFloat()
        val h = height.toFloat()

        if (w <= 0f || h <= 0f) return

        // Top area: saturation / brightness.
        val pickerHeight = h - 46.dpToPx(context)
        val hueTop = pickerHeight + 14.dpToPx(context)
        val hueHeight = h - hueTop

        paint.shader = null
        paint.color = android.graphics.Color.HSVToColor(
            floatArrayOf(hsv[0], 1f, 1f)
        )
        canvas.drawRoundRect(
            0f,
            0f,
            w,
            pickerHeight,
            16.dpToPx(context),
            16.dpToPx(context),
            paint
        )

        paint.shader = LinearGradient(
            0f,
            0f,
            w,
            0f,
            android.graphics.Color.WHITE,
            android.graphics.Color.TRANSPARENT,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, pickerHeight, paint)

        paint.shader = LinearGradient(
            0f,
            0f,
            0f,
            pickerHeight,
            android.graphics.Color.TRANSPARENT,
            android.graphics.Color.BLACK,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, pickerHeight, paint)
        paint.shader = null

        // Saturation / brightness selector.
        val selectorX = hsv[1] * w
        val selectorY = (1f - hsv[2]) * pickerHeight

        paint.color = android.graphics.Color.BLACK
        canvas.drawCircle(
            selectorX,
            selectorY,
            12.dpToPx(context),
            paint
        )

        paint.color = android.graphics.Color.WHITE
        canvas.drawCircle(
            selectorX,
            selectorY,
            8.dpToPx(context),
            paint
        )

        // Hue bar.
        val hueColors = intArrayOf(
            android.graphics.Color.HSVToColor(floatArrayOf(0f, 1f, 1f)),
            android.graphics.Color.HSVToColor(floatArrayOf(30f, 1f, 1f)),
            android.graphics.Color.HSVToColor(floatArrayOf(60f, 1f, 1f)),
            android.graphics.Color.HSVToColor(floatArrayOf(90f, 1f, 1f)),
            android.graphics.Color.HSVToColor(floatArrayOf(120f, 1f, 1f)),
            android.graphics.Color.HSVToColor(floatArrayOf(150f, 1f, 1f)),
            android.graphics.Color.HSVToColor(floatArrayOf(180f, 1f, 1f)),
            android.graphics.Color.HSVToColor(floatArrayOf(210f, 1f, 1f)),
            android.graphics.Color.HSVToColor(floatArrayOf(240f, 1f, 1f)),
            android.graphics.Color.HSVToColor(floatArrayOf(270f, 1f, 1f)),
            android.graphics.Color.HSVToColor(floatArrayOf(300f, 1f, 1f)),
            android.graphics.Color.HSVToColor(floatArrayOf(330f, 1f, 1f)),
            android.graphics.Color.HSVToColor(floatArrayOf(360f, 1f, 1f))
        )

        paint.shader = LinearGradient(
            0f,
            hueTop,
            w,
            hueTop,
            hueColors,
            null,
            Shader.TileMode.CLAMP
        )

        canvas.drawRoundRect(
            0f,
            hueTop,
            w,
            hueTop + hueHeight,
            16.dpToPx(context),
            16.dpToPx(context),
            paint
        )
        paint.shader = null

        val hueX = (hsv[0] / 360f) * w
        val hueY = hueTop + hueHeight / 2f

        paint.color = android.graphics.Color.BLACK
        canvas.drawCircle(
            hueX,
            hueY,
            10.dpToPx(context),
            paint
        )

        paint.color = android.graphics.Color.WHITE
        canvas.drawCircle(
            hueX,
            hueY,
            7.dpToPx(context),
            paint
        )
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        // This is the important part:
        // the Android View explicitly prevents the parent Compose
        // ScrollView/verticalScroll from stealing the gesture.
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)

                val pickerHeight = height.toFloat() -
                        46.dpToPx(context)
                val hueTop = pickerHeight +
                        14.dpToPx(context)

                val hueOnly = event.y >= hueTop

                updateFromPosition(
                    event.x,
                    event.y - if (hueOnly) hueTop else 0f,
                    hueOnly
                )

                onDraggingChanged?.invoke(true)
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                parent?.requestDisallowInterceptTouchEvent(true)

                val pickerHeight = height.toFloat() -
                        46.dpToPx(context)
                val hueTop = pickerHeight +
                        14.dpToPx(context)

                val hueOnly = event.y >= hueTop

                updateFromPosition(
                    event.x,
                    event.y - if (hueOnly) hueTop else 0f,
                    hueOnly
                )

                return true
            }

            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                onDraggingChanged?.invoke(false)
                return true
            }
        }

        return true
    }

    private fun Number.dpToPx(context: Context): Float {
        return this.toFloat() * context.resources.displayMetrics.density
    }
}

@Composable
fun ColorPicker(
    color: Color,
    onColorChanged: (Color) -> Unit,
    onDraggingChanged: (Boolean) -> Unit
) {
    AndroidView(
        modifier = Modifier
            .fillMaxWidth()
            .height(272.dp),
        factory = { context ->
            ColorPickerAndroidView(context).apply {
                setColor(color)
                this.onColorChanged = onColorChanged
                this.onDraggingChanged = onDraggingChanged
            }
        },
        update = { view ->
            view.onColorChanged = onColorChanged
            view.onDraggingChanged = onDraggingChanged
            view.setColor(color)
        }
    )
}

// ============================================================
// COLOR HEX
// ============================================================

fun colorHex(
    color: Color
): String {

    return Integer
        .toHexString(
            color.toArgb()
        )
        .takeLast(6)
        .uppercase()
}

// ============================================================
// RGB → HSV
// ============================================================

fun rgbToHsv(
    color: Color
): FloatArray {

    val r = color.red
    val g = color.green
    val b = color.blue

    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)

    val delta = max - min

    var hue = 0f

    if (delta != 0f) {

        hue = when (max) {

            r -> {
                60f *
                        (
                                ((g - b) / delta)
                                    .mod(6f)
                                )
            }

            g -> {
                60f *
                        (
                                ((b - r) / delta) +
                                        2f
                                )
            }

            else -> {
                60f *
                        (
                                ((r - g) / delta) +
                                        4f
                                )
            }
        }
    }

    if (hue < 0f) {
        hue += 360f
    }

    val saturation =

        if (max == 0f) {
            0f
        } else {
            delta / max
        }

    val brightness = max

    return floatArrayOf(
        hue,
        saturation,
        brightness
    )
}

// ============================================================
// FORMAT NUMBER
// ============================================================

fun formatNumber(
    number: Double
): String {

    if (
        number.isNaN() ||
        number.isInfinite()
    ) {
        return "Error"
    }

    if (
        number ==
        number.toLong().toDouble()
    ) {

        return number
            .toLong()
            .toString()
    }

    return "%.10f"
        .format(number)
        .trimEnd('0')
        .trimEnd('.')
}
