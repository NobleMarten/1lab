import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class PolynomialTest {

    // --- Конструкторы ---

    @Test
    void testDefaultConstructor() {
        Polynomial p = new Polynomial();
        assertEquals(0, p.degree());
        assertEquals(List.of(0.0), p.getCoefficients());
    }

    @Test
    void testConstructorWithList() {
        Polynomial p = new Polynomial(Arrays.asList(1.0, 2.0, 3.0));
        assertEquals(Arrays.asList(1.0, 2.0, 3.0), p.getCoefficients());
    }

    @Test
    void testConstructorVarArgs() {
        Polynomial p = new Polynomial(1.0, 2.0, 3.0);
        assertEquals(Arrays.asList(1.0, 2.0, 3.0), p.getCoefficients());
    }

    @Test
    void testConstructorWithArray() {
        double[] arr = {1.0, 2.0, 3.0};
        Polynomial p = new Polynomial(arr);
        assertEquals(Arrays.asList(1.0, 2.0, 3.0), p.getCoefficients());
    }

    @Test
    void testTrimLeadingZeros() {
        // коэффициенты: [1.0, 2.0, 0.0, 0.0] = 1 + 2x + 0x^2 + 0x^3
        // после trim остаётся [1.0, 2.0], степень = 1
        Polynomial p = new Polynomial(1.0, 2.0, 0.0, 0.0);
        assertEquals(1, p.degree());
        assertEquals(Arrays.asList(1.0, 2.0), p.getCoefficients());
    }

    @Test
    void testTrimKeepsAtLeastOne() {
        Polynomial p = new Polynomial(0.0, 0.0);
        assertEquals(0, p.degree());
    }

    // --- Степень ---

    @Test
    void testDegree() {
        assertEquals(2, new Polynomial(1.0, 2.0, 3.0).degree());
        assertEquals(0, new Polynomial(5.0).degree());
        assertEquals(0, new Polynomial().degree());
    }

    // --- getCoefficients возвращает копию ---

    @Test
    void testGetCoefficientsCopy() {
        Polynomial p = new Polynomial(1.0, 2.0);
        List<Double> copy = p.getCoefficients();
        copy.add(99.0);
        assertEquals(2, p.getCoefficients().size()); // оригинал не изменился
    }

    // --- Арифметика ---

    @Test
    void testPlus() {
        Polynomial p1 = new Polynomial(1.0, 2.0); // 1 + 2x
        Polynomial p2 = new Polynomial(3.0, 4.0); // 3 + 4x
        Polynomial result = p1.plus(p2);
        assertEquals(new Polynomial(4.0, 6.0), result);
    }

    @Test
    void testPlusDifferentDegrees() {
        Polynomial p1 = new Polynomial(1.0, 2.0, 3.0); // степень 2
        Polynomial p2 = new Polynomial(1.0);             // степень 0
        Polynomial result = p1.plus(p2);
        assertEquals(new Polynomial(2.0, 2.0, 3.0), result);
    }

    @Test
    void testMinus() {
        Polynomial p1 = new Polynomial(4.0, 6.0);
        Polynomial p2 = new Polynomial(1.0, 2.0);
        assertEquals(new Polynomial(3.0, 4.0), p1.minus(p2));
    }

    @Test
    void testMinusResultZero() {
        Polynomial p1 = new Polynomial(1.0, 2.0);
        Polynomial p2 = new Polynomial(1.0, 2.0);
        // результат = 0
        assertEquals(0, p1.minus(p2).degree());
    }

    @Test
    void testTimesPolynomial() {
        // (1 + x) * (1 + x) = 1 + 2x + x^2
        Polynomial p1 = new Polynomial(1.0, 1.0);
        Polynomial result = p1.times(p1);
        assertEquals(new Polynomial(1.0, 2.0, 1.0), result);
    }

    @Test
    void testTimesScalar() {
        Polynomial p = new Polynomial(1.0, 2.0, 3.0);
        assertEquals(new Polynomial(2.0, 4.0, 6.0), p.times(2.0));
    }

    @Test
    void testDivScalar() {
        Polynomial p = new Polynomial(2.0, 4.0, 6.0);
        assertEquals(new Polynomial(1.0, 2.0, 3.0), p.div(2.0));
    }

    @Test
    void testDivByZero() {
        Polynomial p = new Polynomial(1.0, 2.0);
        assertThrows(ArithmeticException.class, () -> p.div(0));
    }

    // --- calc ---

    @Test
    void testCalc() {
        // p = 3 + 2x + x^2, p(2) = 3 + 4 + 4 = 11
        Polynomial p = new Polynomial(3.0, 2.0, 1.0);
        assertEquals(11.0, p.calc(2.0), 1e-9);
    }

    @Test
    void testCalcAtZero() {
        Polynomial p = new Polynomial(5.0, 3.0, 1.0);
        assertEquals(5.0, p.calc(0.0), 1e-9);
    }

    // --- toString ---

    @Test
    void testToStringZero() {
        assertEquals("0", new Polynomial().toString());
    }

    @Test
    void testToStringSimple() {
        Polynomial p = new Polynomial(-1.0, -1.0, 1.0); // x^2
        System.out.println(p);
        assertTrue(p.toString().contains("x^2"));
    }

    @Test
    void testToStringNegativeCoef() {
        Polynomial p = new Polynomial(1.0, -2.0); // 1 - 2x
        String s = p.toString();
        assertTrue(s.contains("-") || s.contains("- "));
    }

    // --- equals и hashCode ---

    @Test
    void testEquals() {
        Polynomial p1 = new Polynomial(1.0, 2.0);
        Polynomial p2 = new Polynomial(1.0, 2.0);
        assertEquals(p1, p2);
    }

    @Test
    void testNotEquals() {
        Polynomial p1 = new Polynomial(1.0, 2.0);
        Polynomial p2 = new Polynomial(1.0, 3.0);
        assertNotEquals(p1, p2);
    }

    @Test
    void testHashCode() {
        Polynomial p1 = new Polynomial(1.0, 2.0);
        Polynomial p2 = new Polynomial(1.0, 2.0);
        assertEquals(p1.hashCode(), p2.hashCode());
    }

    @Test
    void testEqualsWithNull() {
        Polynomial p = new Polynomial(1.0);
        assertNotEquals(null, p);
    }

    @Test
    void testEqualsWithSelf() {
        Polynomial p = new Polynomial(1.0, 2.0);
        assertEquals(p, p);
    }
}