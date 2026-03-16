import java.util.*;

public class InterpolatingPolynomial extends Polynomial {
    private final List<Double> xValues;
    private final List<Double> yValues;
    private Polynomial cachedPolynomial;

    public InterpolatingPolynomial() {
        super();
        this.xValues = new ArrayList<>();
        this.yValues = new ArrayList<>();
        this.cachedPolynomial = new Polynomial();
    }

    public InterpolatingPolynomial(List<Double> xValues, List<Double> yValues) {
        super();
        if (xValues.size() != yValues.size()) {
            throw new IllegalArgumentException("Размеры списков не совпадают");
        }
        this.xValues = new ArrayList<>(xValues);
        this.yValues = new ArrayList<>(yValues);
        rebuildPolynomial();
    }

    public List<Double> getPoints() {
        return new ArrayList<>(xValues);
    }

    public List<Double> getYValues() {
        return new ArrayList<>(yValues);
    }

    public void addPoint(double x, double y) {
        xValues.add(x);
        yValues.add(y);
        rebuildPolynomial();
    }

    public void removePoint(double x) {
        int index = xValues.indexOf(x);
        if (index != -1) {
            xValues.remove(index);
            yValues.remove(index);
            rebuildPolynomial();
        }
    }

    private double[][] calculateDividedDifferences() {//таблица для ньютона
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

    private void rebuildPolynomial() {
        if (xValues.isEmpty()) {
            cachedPolynomial = new Polynomial();
            return;
        }

        double[][] table = calculateDividedDifferences();

        Polynomial result = new Polynomial(table[0][0]); // a0
        Polynomial factor = new Polynomial(1.0);         // 1

        for (int i = 1; i < xValues.size(); i++) {
            factor = factor.times(new Polynomial(-xValues.get(i - 1), 1.0)); // (x - x_{i-1})
            result = result.plus(factor.times(table[0][i]));
        }

        cachedPolynomial = result;
    }

    public double interpolate(double x) {
        if (xValues.isEmpty()) {
            throw new IllegalStateException("Нет точек для интерполяции");
        }
        return cachedPolynomial.calc(x);
    }

    public Polynomial getPolynomial() {
        return new Polynomial(cachedPolynomial.getCoefficients());
    }

    public int getPointCount() {
        return xValues.size();
    }
}