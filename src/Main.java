import java.util.*;

public class Main {
    public static void main(String[] args) {
        // ===== Демонстрация класса Polynomial =====
        System.out.println("=== Polynomial ===");
        Polynomial p1 = new Polynomial(3.0, 2.0, 1.0); // 3 + 2x + x^2
        Polynomial p2 = new Polynomial(1.0, -1.0);      // 1 - x

        System.out.println("p1 = " + p1);
        System.out.println("p2 = " + p2);
        System.out.println("p1 + p2 = " + p1.plus(p2));
        System.out.println("p1 - p2 = " + p1.minus(p2));
        System.out.println("p1 * p2 = " + p1.times(p2));
        System.out.println("p1 * 2  = " + p1.times(2));
        System.out.println("p1 / 2  = " + p1.div(2));
        System.out.println("p1(2)   = " + p1.calc(2));
        System.out.println("Степень p1: " + p1.degree());

        // ===== Демонстрация интерполяции Ньютона =====
        System.out.println("\n=== Интерполяция Ньютона ===");
        InterpolatingPolynomial newton = new InterpolatingPolynomial();
        newton.addPoint(1, 2);
        newton.addPoint(2, 3);
        newton.addPoint(3, 5);
        System.out.println("Значение в x=2.5: " + newton.interpolate(2.5));

        // ===== Демонстрация полинома Лагранжа =====
        System.out.println("\n=== Полином Лагранжа ===");
        LagrangePolynomial lagrange = new LagrangePolynomial();
        lagrange.addPoint(1, 2);
        lagrange.addPoint(2, 3);
        lagrange.addPoint(3, 5);
        System.out.println("Значение в x=2.5: " + lagrange.interpolate(2.5));

        // ===== Замеры времени =====
        System.out.println("\n=== Замеры времени ===");
        int degree = 15;    // степень полинома (количество точек)
        int count = 5000;   // сколько полиномов строить

        System.out.println("Степень полинома: " + degree);
        System.out.println("Количество полиномов: " + count);

        // Подготовим точки
        List<Double> xs = new ArrayList<>();
        List<Double> ys = new ArrayList<>();
        for (int i = 0; i <= degree; i++) {
            xs.add((double) i);
            ys.add(Math.sin(i)); // используем sin как тестовую функцию
        }

        // Замер Ньютона — построение полиномов
        long startNewton = System.currentTimeMillis();
        for (int i = 0; i < count; i++) {
            InterpolatingPolynomial p = new InterpolatingPolynomial(xs, ys);
            p.interpolate(7.5);
        }
        long timeNewton = System.currentTimeMillis() - startNewton;
        System.out.println("Время Ньютона (" + count + " полиномов): " + timeNewton + " мс");

        // Замер Лагранжа — построение полиномов
        long startLagrange = System.currentTimeMillis();
        for (int i = 0; i < count; i++) {
            LagrangePolynomial p = new LagrangePolynomial(xs, ys);
            p.interpolate(7.5);
        }
        long timeLagrange = System.currentTimeMillis() - startLagrange;
        System.out.println("Время Лагранжа (" + count + " полиномов): " + timeLagrange + " мс");

        // Замер добавления точки (Ньютон)
        long startAdd = System.currentTimeMillis();
        InterpolatingPolynomial addTest = new InterpolatingPolynomial();
        for (int i = 0; i <= degree; i++) {
            addTest.addPoint(xs.get(i), ys.get(i));
        }
        for (int i = 0; i < count; i++) {
            addTest.addPoint(degree + 1 + i, Math.sin(degree + 1 + i));
        }
        long timeAdd = System.currentTimeMillis() - startAdd;
        System.out.println("Время добавления " + count + " точек (Ньютон): " + timeAdd + " мс");
    }
}