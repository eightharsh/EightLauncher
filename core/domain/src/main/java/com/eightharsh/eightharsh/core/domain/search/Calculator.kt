package com.eightharsh.eightharsh.core.domain.search

import java.text.DecimalFormat
import kotlin.math.abs
import kotlin.math.pow

/**
 * Answers simple sums typed into search: + − × ÷, ^ for powers, % for percent ("200*15%"), and brackets.
 * Returns null for anything that isn't a complete calculation, including a bare number.
 */
object Calculator {
    private val allowed = Regex("[0-9.+\\-*/^%()]+")
    private val timesX = Regex("(?<=[0-9)])x(?=[0-9(])")

    fun evaluate(input: String): Double? {
        val expression = input.replace(",", "").replace('×', '*').replace('÷', '/').replace('−', '-')
            .filterNot { it.isWhitespace() }
            .replace(timesX, "*")
        if (expression.isEmpty() || expression.length > 100 || !expression.matches(allowed) || expression.none { it.isDigit() }) return null
        val parser = Parser(expression)
        val value = runCatching { parser.parse() }.getOrNull() ?: return null
        return value.takeIf { parser.operated && it.isFinite() }
    }

    /** "2,988", "0.333333333", "1.2E20". */
    fun format(value: Double): String {
        val size = abs(value)
        val pattern = if (size != 0.0 && (size >= 1e15 || size < 1e-6)) "0.######E0" else "#,##0.#########"
        return DecimalFormat(pattern).format(if (value == -0.0) 0.0 else value)
    }

    // expression := term (('+' | '-') term)*; term := unary (('*' | '/') unary)*
    // unary := '-' unary | power; power := postfix ('^' unary)?; postfix := primary '%'*
    private class Parser(private val s: String) {
        private var i = 0
        var operated = false
            private set

        fun parse(): Double = expression().also { require(i == s.length) }

        private fun peek(c: Char) = i < s.length && s[i] == c

        private fun expression(): Double {
            var value = term()
            while (peek('+') || peek('-')) {
                val op = s[i++]
                val right = term()
                operated = true
                value = if (op == '+') value + right else value - right
            }
            return value
        }

        private fun term(): Double {
            var value = unary()
            while (peek('*') || peek('/')) {
                val op = s[i++]
                val right = unary()
                operated = true
                value = if (op == '*') value * right else {
                    require(right != 0.0)
                    value / right
                }
            }
            return value
        }

        private fun unary(): Double = when {
            peek('-') -> { i++; -unary() }
            peek('+') -> { i++; unary() }
            else -> power()
        }

        private fun power(): Double {
            val base = postfix()
            if (!peek('^')) return base
            i++
            operated = true
            return base.pow(unary())
        }

        private fun postfix(): Double {
            var value = primary()
            while (peek('%')) {
                i++
                operated = true
                value /= 100
            }
            return value
        }

        private fun primary(): Double {
            if (peek('(')) {
                i++
                val value = expression()
                require(peek(')'))
                i++
                return value
            }
            val start = i
            while (i < s.length && (s[i].isDigit() || s[i] == '.')) i++
            require(i > start)
            return s.substring(start, i).toDouble()
        }
    }
}
