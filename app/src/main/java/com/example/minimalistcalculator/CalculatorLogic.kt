package com.example.minimalistcalculator

import java.util.*
import kotlin.math.pow

object CalculatorLogic {

    fun evaluate(expression: String): String {
        return try {
            val tokens = tokenize(expression)
            val rpn = shuntingYard(tokens)
            val result = evaluateRPN(rpn)
            if (result == result.toLong().toDouble()) {
                result.toLong().toString()
            } else {
                result.toString()
            }
        } catch (e: ArithmeticException) {
            "Error: ${e.message}"
        } catch (e: Exception) {
            "Syntax Error"
        }
    }

    private fun tokenize(expression: String): List<String> {
        val tokens = mutableListOf<String>()
        var i = 0
        while (i < expression.length) {
            val c = expression[i]
            when {
                c.isWhitespace() -> i++
                c.isDigit() || c == '.' -> {
                    val sb = StringBuilder()
                    while (i < expression.length && (expression[i].isDigit() || expression[i] == '.')) {
                        sb.append(expression[i])
                        i++
                    }
                    tokens.add(sb.toString())
                }
                c == '+' || c == '-' || c == '*' || c == '/' || c == '%' || c == '(' || c == ')' -> {
                    tokens.add(c.toString())
                    i++
                }
                else -> i++
            }
        }
        return tokens
    }

    private fun shuntingYard(tokens: List<String>): List<String> {
        val output = mutableListOf<String>()
        val operators = Stack<String>()
        val precedence = mapOf("+" to 1, "-" to 1, "*" to 2, "/" to 2, "%" to 2)

        for (token in tokens) {
            when {
                token.toDoubleOrNull() != null -> output.add(token)
                token == "(" -> operators.push(token)
                token == ")" -> {
                    while (operators.isNotEmpty() && operators.peek() != "(") {
                        output.add(operators.pop())
                    }
                    if (operators.isNotEmpty()) operators.pop()
                }
                else -> {
                    while (operators.isNotEmpty() && operators.peek() != "(" &&
                        (precedence[operators.peek()] ?: 0) >= (precedence[token] ?: 0)
                    ) {
                        output.add(operators.pop())
                    }
                    operators.push(token)
                }
            }
        }
        while (operators.isNotEmpty()) {
            output.add(operators.pop())
        }
        return output
    }

    private fun evaluateRPN(tokens: List<String>): Double {
        val stack = Stack<Double>()
        for (token in tokens) {
            val value = token.toDoubleOrNull()
            if (value != null) {
                stack.push(value)
            } else {
                if (stack.size < 2) throw Exception("Invalid expression")
                val b = stack.pop()
                val a = stack.pop()
                val result = when (token) {
                    "+" -> a + b
                    "-" -> a - b
                    "*" -> a * b
                    "/" -> {
                        if (b == 0.0) throw ArithmeticException("Divide by zero")
                        a / b
                    }
                    "%" -> a % b
                    else -> throw Exception("Unknown operator")
                }
                stack.push(result)
            }
        }
        return if (stack.isNotEmpty()) stack.pop() else 0.0
    }
}
