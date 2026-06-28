package com.olanrewajusamuelayomide.myfirstapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.olanrewajusamuelayomide.myfirstapp.ui.theme.MyFirstAppTheme
import kotlin.math.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyFirstAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CalculatorApp()
                }
            }
        }
    }
}

@Composable
fun CalculatorApp() {
    var displayText by remember { mutableStateOf("0") }
    var isScientificMode by remember { mutableStateOf(false) }
    var firstOperand by remember { mutableStateOf<Double?>(null) }
    var currentOperation by remember { mutableStateOf<String?>(null) }
    var shouldResetScreen by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .statusBarsPadding()
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Mode Toggle Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = { isScientificMode = !isScientificMode }) {
                Text(if (isScientificMode) "Standard" else "Scientific")
            }
        }

        // Display
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(8.dp),
            contentAlignment = Alignment.BottomEnd
        ) {
            Text(
                text = displayText,
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                lineHeight = 56.sp,
                maxLines = 2
            )
        }

        // Buttons
        val standardButtons = listOf(
            "C", "(", ")", "/",
            "7", "8", "9", "*",
            "4", "5", "6", "-",
            "1", "2", "3", "+",
            "0", ".", "DEL", "="
        )

        val scientificButtons = listOf(
            "sin", "cos", "tan", "log",
            "ln", "sqrt", "^", "pi",
            "e", "abs", "inv", "fact"
        )

        val buttons = if (isScientificMode) scientificButtons + standardButtons else standardButtons

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(buttons) { label ->
                CalculatorButton(
                    label = label,
                    onClick = {
                        val result = handleButtonClick(
                            label,
                            displayText,
                            firstOperand,
                            currentOperation,
                            shouldResetScreen
                        )
                        displayText = result.display
                        firstOperand = result.firstOperand
                        currentOperation = result.currentOperation
                        shouldResetScreen = result.shouldReset
                    },
                    color = getButtonColor(label)
                )
            }
        }
    }
}

data class CalculationState(
    val display: String,
    val firstOperand: Double?,
    val currentOperation: String?,
    val shouldReset: Boolean
)

fun handleButtonClick(
    label: String,
    currentDisplay: String,
    firstOp: Double?,
    operation: String?,
    reset: Boolean
): CalculationState {
    var display = currentDisplay
    var fOp = firstOp
    var op = operation
    var shouldReset = reset

    when (label) {
        "C" -> {
            display = "0"
            fOp = null
            op = null
            shouldReset = false
        }
        "DEL" -> {
            display = if (display.length > 1) display.dropLast(1) else "0"
        }
        "=" -> {
            if (op != null && fOp != null) {
                val secondOp = display.toDoubleOrNull() ?: 0.0
                val result = calculate(fOp, secondOp, op)
                display = formatResult(result)
                fOp = null
                op = null
                shouldReset = true
            }
        }
        "+", "-", "*", "/" -> {
            fOp = display.toDoubleOrNull()
            op = label
            shouldReset = true
        }
        "sin", "cos", "tan", "log", "ln", "sqrt", "abs", "inv", "fact" -> {
            val num = display.toDoubleOrNull() ?: 0.0
            val result = calculateScientific(num, label)
            display = formatResult(result)
            shouldReset = true
        }
        "pi" -> {
            display = PI.toString()
            shouldReset = false
        }
        "e" -> {
            display = E.toString()
            shouldReset = false
        }
        "^" -> {
            fOp = display.toDoubleOrNull()
            op = "^"
            shouldReset = true
        }
        else -> {
            if (shouldReset) {
                display = label
                shouldReset = false
            } else {
                display = if (display == "0") label else display + label
            }
        }
    }

    return CalculationState(display, fOp, op, shouldReset)
}

fun calculate(first: Double, second: Double, op: String): Double {
    return when (op) {
        "+" -> first + second
        "-" -> first - second
        "*" -> first * second
        "/" -> if (second != 0.0) first / second else Double.NaN
        "^" -> first.pow(second)
        else -> 0.0
    }
}

fun calculateScientific(num: Double, op: String): Double {
    return when (op) {
        "sin" -> sin(Math.toRadians(num))
        "cos" -> cos(Math.toRadians(num))
        "tan" -> tan(Math.toRadians(num))
        "log" -> log10(num)
        "ln" -> ln(num)
        "sqrt" -> sqrt(num)
        "abs" -> abs(num)
        "inv" -> 1.0 / num
        "fact" -> factorial(num)
        else -> 0.0
    }
}

fun factorial(n: Double): Double {
    if (n < 0) return Double.NaN
    var res = 1.0
    for (i in 1..n.toInt()) res *= i
    return res
}

fun formatResult(result: Double): String {
    return if (result.isNaN()) "Error"
    else if (result % 1 == 0.0) result.toLong().toString()
    else result.toString()
}

@Composable
fun CalculatorButton(
    label: String,
    onClick: () -> Unit,
    color: Color = MaterialTheme.colorScheme.secondaryContainer
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .aspectRatio(1f)
            .clip(CircleShape),
        colors = ButtonDefaults.buttonColors(containerColor = color),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(
            text = label,
            fontSize = if (label.length > 2) 14.sp else 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}

@Composable
fun getButtonColor(label: String): Color {
    return when (label) {
        "=" -> MaterialTheme.colorScheme.primaryContainer
        "C", "DEL" -> MaterialTheme.colorScheme.errorContainer
        "+", "-", "*", "/", "^" -> MaterialTheme.colorScheme.tertiaryContainer
        "sin", "cos", "tan", "log", "ln", "sqrt", "pi", "e", "abs", "inv", "fact" -> MaterialTheme.colorScheme.surfaceVariant
        else -> MaterialTheme.colorScheme.secondaryContainer
    }
}
