package com.example.calculator

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import kotlin.math.*

class MainActivity : AppCompatActivity() {

    private lateinit var tvInput: TextView
    private var currentInput = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvInput = findViewById(R.id.tvInput)

        // 🔹 Digits + Operators
        val buttons = listOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9,
            R.id.btnPlus, R.id.btnMinus, R.id.btnMultiply, R.id.btnDivide,
            R.id.btnDot, R.id.btnPercent, R.id.btnPower
        )

        buttons.forEach { id ->
            val btn = findViewById<Button>(id)
            btn.setOnClickListener {
                animateButton(btn)
                val value = btn.text.toString()
                currentInput += value
                tvInput.text = currentInput
            }
        }

        // 🔹 Brackets
        findViewById<Button>(R.id.btnOpenBracket).setOnClickListener {
            animateButton(it as Button)
            currentInput += "("
            tvInput.text = currentInput
        }
        findViewById<Button>(R.id.btnCloseBracket).setOnClickListener {
            animateButton(it as Button)
            currentInput += ")"
            tvInput.text = currentInput
        }

        // 🔹 Scientific Functions
        findViewById<Button>(R.id.btnSin).setOnClickListener { addFunction("sin(") }
        findViewById<Button>(R.id.btnCos).setOnClickListener { addFunction("cos(") }
        findViewById<Button>(R.id.btnTan).setOnClickListener { addFunction("tan(") }
        findViewById<Button>(R.id.btnLog).setOnClickListener { addFunction("log(") }
        findViewById<Button>(R.id.btnLn).setOnClickListener { addFunction("ln(") }
        findViewById<Button>(R.id.btnSqrt).setOnClickListener { addFunction("√(") }

        // 🔹 Clear
        findViewById<Button>(R.id.btnClear).setOnClickListener {
            animateButton(it as Button)
            currentInput = ""
            tvInput.text = "0"
        }

        // 🔹 Delete
        findViewById<Button>(R.id.btnDelete).setOnClickListener {
            animateButton(it as Button)
            if (currentInput.isNotEmpty()) {
                currentInput = currentInput.dropLast(1)
                tvInput.text = if (currentInput.isEmpty()) "0" else currentInput
            }
        }

        // 🔹 Equals
        findViewById<Button>(R.id.btnEquals).setOnClickListener {
            animateButton(it as Button)
            try {
                val expression = currentInput
                    .replace("×", "*")
                    .replace("÷", "/")
                    .replace("√", "sqrt")

                val result = eval(expression)
                tvInput.text = result.toString()
                currentInput = result.toString()
            } catch (e: Exception) {
                tvInput.text = "Error"
                currentInput = ""
            }
        }
    }

    // 🔹 Add function helper
    private fun addFunction(func: String) {
        val btn = when (func) {
            "sin(" -> findViewById<Button>(R.id.btnSin)
            "cos(" -> findViewById<Button>(R.id.btnCos)
            "tan(" -> findViewById<Button>(R.id.btnTan)
            "log(" -> findViewById<Button>(R.id.btnLog)
            "ln(" -> findViewById<Button>(R.id.btnLn)
            "√(" -> findViewById<Button>(R.id.btnSqrt)
            else -> null
        }
        btn?.let { animateButton(it) }
        currentInput += func
        tvInput.text = currentInput
    }

    // 🔹 Button animation
    private fun animateButton(button: Button) {
        button.animate().apply {
            duration = 120
            scaleX(0.9f)
            scaleY(0.9f)
            withEndAction {
                button.animate().scaleX(1f).scaleY(1f).duration = 120
            }
        }
    }

    // 🔹 Expression evaluator with scientific functions
    private fun eval(expr: String): Double {
        return object : Any() {
            var pos = -1
            var ch: Int = 0

            fun nextChar() {
                ch = if (++pos < expr.length) expr[pos].code else -1
            }

            fun eat(charToEat: Int): Boolean {
                while (ch == ' '.code) nextChar()
                if (ch == charToEat) {
                    nextChar()
                    return true
                }
                return false
            }

            fun parse(): Double {
                nextChar()
                val x = parseExpression()
                if (pos < expr.length) throw RuntimeException("Unexpected: " + expr[pos])
                return x
            }

            fun parseExpression(): Double {
                var x = parseTerm()
                while (true) {
                    when {
                        eat('+'.code) -> x += parseTerm()
                        eat('-'.code) -> x -= parseTerm()
                        else -> return x
                    }
                }
            }

            fun parseTerm(): Double {
                var x = parseFactor()
                while (true) {
                    when {
                        eat('*'.code) -> x *= parseFactor()
                        eat('/'.code) -> x /= parseFactor()
                        else -> return x
                    }
                }
            }

            fun parseFactor(): Double {
                if (eat('+'.code)) return parseFactor()
                if (eat('-'.code)) return -parseFactor()

                var x: Double
                val startPos = pos

                if (eat('('.code)) { // Parentheses
                    x = parseExpression()
                    eat(')'.code)
                } else if ((ch in '0'.code..'9'.code) || ch == '.'.code) { // Numbers
                    while ((ch in '0'.code..'9'.code) || ch == '.'.code) nextChar()
                    x = expr.substring(startPos, pos).toDouble()
                } else if (ch in 'a'.code..'z'.code) { // Functions
                    while (ch in 'a'.code..'z'.code) nextChar()
                    val func = expr.substring(startPos, pos)
                    x = parseFactor()
                    x = when (func) {
                        "sqrt" -> sqrt(x)
                        "sin" -> sin(Math.toRadians(x))
                        "cos" -> cos(Math.toRadians(x))
                        "tan" -> tan(Math.toRadians(x))
                        "log" -> log10(x)
                        "ln" -> ln(x)
                        else -> throw RuntimeException("Unknown function: $func")
                    }
                } else {
                    throw RuntimeException("Unexpected: " + ch.toChar())
                }

                if (eat('^'.code)) x = x.pow(parseFactor()) // Power
                if (eat('%'.code)) x /= 100.0 // Percent

                return x
            }
        }.parse()
    }
}
