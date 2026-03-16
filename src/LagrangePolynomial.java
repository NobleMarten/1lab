import java.util.*;

public class LagrangePolynomial {
    private final List<Double> xValues;
    private final List<Double> yValues;
    private Polynomial cachedPolynomial;

    public LagrangePolynomial() {
        this.xValues = new ArrayList<>();
        this.yValues = new ArrayList<>();
        this.cachedPolynomial = new Polynomial();
    }

    public LagrangePolynomial(List<Double> xValues, List<Double> yValues) {
        if (xValues.size() != yValues.size()) {
            throw new IllegalArgumentException("Размеры списков не совпадают");
        }

        this.xValues = new ArrayList<>(xValues);
        this.yValues = new ArrayList<>(yValues);
        rebuildPolynomial();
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

    public double interpolate(double x) {
        if (xValues.isEmpty()) {
            throw new IllegalStateException("Нет точек для интерполяции");
        }
        return cachedPolynomial.calc(x);
    }

    public int getPointCount() {
        return xValues.size();
    }

    public List<Double> getPoints() {
        return new ArrayList<>(xValues);
    }

    public List<Double> getYValues() {
        return new ArrayList<>(yValues);
    }

    public Polynomial getPolynomial() {
        return new Polynomial(cachedPolynomial.getCoefficients());
    }

    private void rebuildPolynomial() {
        if (xValues.isEmpty()) {
            cachedPolynomial = new Polynomial();
            return;
        }

        Polynomial result = new Polynomial();

        for (int i = 0; i < xValues.size(); i++) {
            Polynomial basis = new Polynomial(1.0); // 1
            double denominator = 1.0;

            for (int j = 0; j < xValues.size(); j++) {
                if (i != j) {
                    // basis *= (x - xj)
                    basis = basis.times(new Polynomial(-xValues.get(j), 1.0));
                    denominator *= (xValues.get(i) - xValues.get(j));
                }
            }

            basis = basis.times(yValues.get(i) / denominator);
            result = result.plus(basis);
        }

        cachedPolynomial = result;
    }
}