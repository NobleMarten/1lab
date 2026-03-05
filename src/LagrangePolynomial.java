import java.util.*;

// Интерполяционный полином Лагранжа
public class LagrangePolynomial {
    private final List<Double> xValues;
    private final List<Double> yValues;

    public LagrangePolynomial() {
        this.xValues = new ArrayList<>();
        this.yValues = new ArrayList<>();
    }

    public LagrangePolynomial(List<Double> xValues, List<Double> yValues) {
        if (xValues.size() != yValues.size())
            throw new IllegalArgumentException("Размеры списков не совпадают");
        this.xValues = new ArrayList<>(xValues);
        this.yValues = new ArrayList<>(yValues);
    }

    public void addPoint(double x, double y) {
        xValues.add(x);
        yValues.add(y);
    }

    // Вычислить значение полинома Лагранжа в точке x
    public double interpolate(double x) {
        if (xValues.isEmpty())
            throw new IllegalStateException("Нет точек для интерполяции");

        int n = xValues.size();
        double result = 0.0;

        for (int i = 0; i < n; i++) {
            double term = yValues.get(i);
            for (int j = 0; j < n; j++) {
                if (j != i) {
                    term *= (x - xValues.get(j)) / (xValues.get(i) - xValues.get(j));
                }
            }
            result += term;
        }
        return result;
    }

    public int getPointCount() {
        return xValues.size();
    }
}