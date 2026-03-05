import java.util.*;

// Интерполяционный полином Ньютона
public class InterpolatingPolynomial extends Polynomial {
    private final List<Double> xValues;
    private final List<Double> yValues;

    // Конструктор по умолчанию
    public InterpolatingPolynomial() {
        this.xValues = new ArrayList<>();
        this.yValues = new ArrayList<>();
    }

    // Конструктор с коллекцией точек
    public InterpolatingPolynomial(List<Double> xValues, List<Double> yValues) {
        if (xValues.size() != yValues.size())
            throw new IllegalArgumentException("Размеры списков не совпадают");
        this.xValues = new ArrayList<>(xValues);
        this.yValues = new ArrayList<>(yValues);
    }

    // Получить копию списка x-значений точек
    public List<Double> getPoints() {
        return new ArrayList<>(xValues);
    }

    // Получить копию списка y-значений точек
    public List<Double> getYValues() {
        return new ArrayList<>(yValues);
    }

    // Добавить точку и пересчитать полином
    public void addPoint(double x, double y) {
        xValues.add(x);
        yValues.add(y);
    }

    // Удалить точку по x-значению
    public void removePoint(double x) {
        int index = xValues.indexOf(x);
        if (index != -1) {
            xValues.remove(index);
            yValues.remove(index);
        }
    }

    // Вычисление таблицы разделённых разностей
    private double[][] calculateDividedDifferences() {
        int n = xValues.size();
        if (n == 0) return new double[0][0];

        double[][] table = new double[n][n];
        for (int i = 0; i < n; i++) {
            table[i][0] = yValues.get(i);
        }
        for (int j = 1; j < n; j++) {
            for (int i = 0; i < n - j; i++) {
                table[i][j] = (table[i + 1][j - 1] - table[i][j - 1])
                        / (xValues.get(i + j) - xValues.get(i));
            }
        }
        return table;
    }

    // Вычислить значение интерполяционного полинома в точке x
    public double interpolate(double x) {
        if (xValues.isEmpty())
            throw new IllegalStateException("Нет точек для интерполяции");

        double[][] table = calculateDividedDifferences();
        double result = table[0][0];
        double term = 1.0;
        for (int i = 1; i < xValues.size(); i++) {
            term *= (x - xValues.get(i - 1));
            result += table[0][i] * term;
        }
        return result;
    }

    public int getPointCount() {
        return xValues.size();
    }
}