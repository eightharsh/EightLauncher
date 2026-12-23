package com.eightharsh.eightharsh.core.domain.search

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CalculatorTest {
    private fun calc(s: String) = Calculator.evaluate(s)

    @Test fun `basic sums follow precedence`() {
        assertEquals(2988.0, calc("249*12")!!, 0.0)
        assertEquals(14.0, calc("2+3*4")!!, 0.0)
        assertEquals(20.0, calc("(2+3)*4")!!, 0.0)
        assertEquals(2.5, calc("10 / 4")!!, 0.0)
    }
    @Test fun `symbols people type work`() {
        assertEquals(36.0, calc("12x3")!!, 0.0)
        assertEquals(36.0, calc("12×3")!!, 0.0)
        assertEquals(4.0, calc("12÷3")!!, 0.0)
        assertEquals(2000.0, calc("1,000*2")!!, 0.0)
    }
    @Test fun `percent powers and signs`() {
        assertEquals(30.0, calc("200*15%")!!, 1e-9)
        assertEquals(1024.0, calc("2^10")!!, 0.0)
        assertEquals(-4.0, calc("-2^2")!!, 0.0)
        assertEquals(0.25, calc("2^-2")!!, 0.0)
        assertEquals(-1.0, calc("2-3")!!, 0.0)
    }
    @Test fun `anything that is not a full calculation is ignored`() {
        assertNull(calc("123"))
        assertNull(calc("-5"))
        assertNull(calc("12*"))
        assertNull(calc("(2+3"))
        assertNull(calc("whatsapp"))
        assertNull(calc("x"))
        assertNull(calc("1.2.3+1"))
        assertNull(calc("5/0"))
        assertNull(calc(""))
    }
    @Test fun `results are formatted for reading`() {
        assertEquals("2,988", Calculator.format(2988.0))
        assertEquals("0.333333333", Calculator.format(1.0 / 3))
        assertEquals("1.5E20", Calculator.format(1.5e20))
        assertEquals("0", Calculator.format(-0.0))
    }
}
