import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class InterpolatingPolynomialTest {

    // --- Конструкторы ---

    @Test
    void testDefaultConstructor() {
        InterpolatingPolynomial p = new InterpolatingPolynomial();
        assertEquals(0, p.getPointCount());
        assertTrue(p.getPoints().isEmpty());
    }

    @Test
    void testConstructorWithPoints() {
        List<Double> xs = Arrays.asList(1.0, 2.0, 3.0);
        List<Double> ys = Arrays.asList(1.0, 4.0, 9.0);
        InterpolatingPolynomial p = new InterpolatingPolynomial(xs, ys);
        assertEquals(3, p.getPointCount());
    }

    @Test
    void testConstructorMismatchedLists() {
        List<Double> xs = Arrays.asList(1.0, 2.0);
        List<Double> ys = Arrays.asList(1.0);
        assertThrows(IllegalArgumentException.class, () -> new InterpolatingPolynomial(xs, ys));
    }

    // --- addPoint ---

    @Test
    void testAddPoint() {
        InterpolatingPolynomial p = new InterpolatingPolynomial();
        p.addPoint(1.0, 2.0);
        p.addPoint(2.0, 4.0);
        assertEquals(2, p.getPointCount());
    }

    @Test
    void testAddPointUpdatesInterpolation() {
        InterpolatingPolynomial p = new InterpolatingPolynomial();
        p.addPoint(0.0, 0.0);
        p.addPoint(1.0, 1.0);
        p.addPoint(2.0, 4.0);
        // x^2: значение в 1.5 должно быть 2.25
        assertEquals(2.25, p.interpolate(1.5), 1e-9);
    }

    // --- removePoint ---

    @Test
    void testRemovePoint() {
        InterpolatingPolynomial p = new InterpolatingPolynomial();
        p.addPoint(1.0, 1.0);
        p.addPoint(2.0, 4.0);
        p.addPoint(3.0, 9.0);
        p.removePoint(2.0);
        assertEquals(2, p.getPointCount());
    }

    @Test
    void testRemoveNonExistentPoint() {
        InterpolatingPolynomial p = new InterpolatingPolynomial();
        p.addPoint(1.0, 1.0);
        // не должен бросать исключение
        assertDoesNotThrow(() -> p.removePoint(99.0));
        assertEquals(1, p.getPointCount());
    }

    // --- interpolate ---

    @Test
    void testInterpolateLinear() {
        // Линейная функция y = 2x + 1
        InterpolatingPolynomial p = new InterpolatingPolynomial();
        p.addPoint(0.0, 1.0);
        p.addPoint(1.0, 3.0);
        assertEquals(5.0, p.interpolate(2.0), 1e-9);
    }

    @Test
    void testInterpolateQuadratic() {
        // y = x^2
        InterpolatingPolynomial p = new InterpolatingPolynomial(
                Arrays.asList(0.0, 1.0, 2.0),
                Arrays.asList(0.0, 1.0, 4.0)
        );
        assertEquals(9.0, p.interpolate(3.0), 1e-9);
    }

    @Test
    void testInterpolateAtKnownPoint() {
        InterpolatingPolynomial p = new InterpolatingPolynomial();
        p.addPoint(1.0, 2.0);
        p.addPoint(2.0, 5.0);
        p.addPoint(3.0, 10.0);
        // В известной точке должно совпадать
        assertEquals(2.0, p.interpolate(1.0), 1e-9);
        assertEquals(5.0, p.interpolate(2.0), 1e-9);
        assertEquals(10.0, p.interpolate(3.0), 1e-9);
    }

    @Test
    void testInterpolateNoPoints() {
        InterpolatingPolynomial p = new InterpolatingPolynomial();
        assertThrows(IllegalStateException.class, () -> p.interpolate(1.0));
    }

    @Test
    void testInterpolateOnePoint() {
        InterpolatingPolynomial p = new InterpolatingPolynomial();
        p.addPoint(3.0, 7.0);
        // Единственная точка — константа
        assertEquals(7.0, p.interpolate(0.0), 1e-9);
        assertEquals(7.0, p.interpolate(3.0), 1e-9);
    }

    // --- getPoints возвращает копию ---

    @Test
    void testGetPointsCopy() {
        InterpolatingPolynomial p = new InterpolatingPolynomial();
        p.addPoint(1.0, 1.0);
        List<Double> copy = p.getPoints();
        copy.add(99.0);
        assertEquals(1, p.getPointCount()); // оригинал не изменился
    }

    // --- Сравнение Ньютона и Лагранжа ---

    @Test
    void testNewtonMatchesLagrange() {
        List<Double> xs = Arrays.asList(1.0, 2.0, 3.0, 4.0);
        List<Double> ys = Arrays.asList(1.0, 8.0, 27.0, 64.0); // x^3

        InterpolatingPolynomial newton = new InterpolatingPolynomial(xs, ys);
        LagrangePolynomial lagrange = new LagrangePolynomial(xs, ys);

        double x = 2.5;
        assertEquals(lagrange.interpolate(x), newton.interpolate(x), 1e-6);
    }

    // --- Замеры времени ---

    @Test
    void testTimingComparison() {
        int degree = 15;
        int count = 2000;

        List<Double> xs = new ArrayList<>();
        List<Double> ys = new ArrayList<>();
        for (int i = 0; i <= degree; i++) {
            xs.add((double) i);
            ys.add(Math.sin(i));
        }

        // Замер Ньютона
        long startN = System.currentTimeMillis();
        for (int i = 0; i < count; i++) {
            InterpolatingPolynomial p = new InterpolatingPolynomial(xs, ys);
            p.interpolate(7.5);
        }
        long timeN = System.currentTimeMillis() - startN;

        // Замер Лагранжа
        long startL = System.currentTimeMillis();
        for (int i = 0; i < count; i++) {
            LagrangePolynomial p = new LagrangePolynomial(xs, ys);
            p.interpolate(7.5);
        }
        long timeL = System.currentTimeMillis() - startL;

        System.out.println("Ньютон: " + timeN + " мс, Лагранж: " + timeL + " мс");

        // Просто проверяем, что оба завершились
        assertTrue(timeN >= 0);
        assertTrue(timeL >= 0);
    }

    @Test
    void testTimingAddPoint() {
        int count = 1000;

        long start = System.currentTimeMillis();
        InterpolatingPolynomial p = new InterpolatingPolynomial();
        for (int i = 0; i < count; i++) {
            p.addPoint(i, Math.sin(i));
        }
        long time = System.currentTimeMillis() - start;

        System.out.println("Добавление " + count + " точек: " + time + " мс");
        assertTrue(time >= 0);
    }

    @Test
    void testLagrangeRebuildAfterAddPoint() {
        LagrangePolynomial p = new LagrangePolynomial();
        p.addPoint(0, 0);
        p.addPoint(1, 1);
        p.addPoint(2, 4);

        assertEquals(2.25, p.interpolate(1.5), 1e-9);
    }
    @Test
    void testNewtonRebuildAfterRemovePoint() {
        InterpolatingPolynomial p = new InterpolatingPolynomial(
                Arrays.asList(0.0, 1.0, 2.0),
                Arrays.asList(0.0, 1.0, 4.0)
        );

        p.removePoint(2.0);

        assertEquals(0.5, p.interpolate(0.5), 1e-9);
    }
}
