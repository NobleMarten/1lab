import java.util.*;

// Класс для представления полинома
public class Polynomial {
    protected final List<Double> coefficients;

    // Конструктор по умолчанию — полином равный 0
    public Polynomial() {
        this.coefficients = new ArrayList<>(Collections.singletonList(0.0));
    }

    // Конструктор с параметром-списком коэффициентов
    public Polynomial(List<Double> coefficients) {
        this.coefficients = new ArrayList<>(coefficients);
        trim();
    }

    // Конструктор с переменным числом параметров
    public Polynomial(Double... coefficients) {
        this(Arrays.asList(coefficients));
    }

    // Конструктор с массивом коэффициентов
    public Polynomial(double[] coefficients) {
        this.coefficients = new ArrayList<>();
        for (double coef : coefficients) {
            this.coefficients.add(coef);
        }
        trim();
    }

    // Удаление лишних нулей в конце (старшие коэффициенты)
    private void trim() {
        while (coefficients.size() > 1 && coefficients.get(coefficients.size() - 1) == 0.0) {
            coefficients.remove(coefficients.size() - 1);
        }
    }

    // Получить копию списка коэффициентов
    public List<Double> getCoefficients() {
        return new ArrayList<>(coefficients);
    }

    // Степень полинома
    public int degree() {
        return coefficients.size() - 1;
    }

    // Сложение полиномов
    public Polynomial plus(Polynomial other) {
        int maxSize = Math.max(this.coefficients.size(), other.coefficients.size());
        List<Double> result = new ArrayList<>(Collections.nCopies(maxSize, 0.0));

        for (int i = 0; i < this.coefficients.size(); i++) {
            result.set(i, this.coefficients.get(i));
        }
        for (int i = 0; i < other.coefficients.size(); i++) {
            result.set(i, result.get(i) + other.coefficients.get(i));
        }
        return new Polynomial(result);
    }

    // Вычитание полиномов
    public Polynomial minus(Polynomial other) {
        int maxSize = Math.max(this.coefficients.size(), other.coefficients.size());
        List<Double> result = new ArrayList<>(Collections.nCopies(maxSize, 0.0));

        for (int i = 0; i < this.coefficients.size(); i++) {
            result.set(i, this.coefficients.get(i));
        }
        for (int i = 0; i < other.coefficients.size(); i++) {
            result.set(i, result.get(i) - other.coefficients.get(i));
        }
        return new Polynomial(result);
    }

    // Умножение двух полиномов
    public Polynomial times(Polynomial other) {
        int newSize = this.coefficients.size() + other.coefficients.size() - 1;
        List<Double> result = new ArrayList<>(Collections.nCopies(newSize, 0.0));

        for (int i = 0; i < this.coefficients.size(); i++) {
            for (int j = 0; j < other.coefficients.size(); j++) {
                result.set(i + j, result.get(i + j) + this.coefficients.get(i) * other.coefficients.get(j));
            }
        }
        return new Polynomial(result);
    }

    // Умножение полинома на число
    public Polynomial times(double scalar) {
        List<Double> result = new ArrayList<>();
        for (double coef : coefficients) {
            result.add(coef * scalar);
        }
        return new Polynomial(result);
    }

    // Деление полинома на число
    public Polynomial div(double scalar) {
        if (scalar == 0) throw new ArithmeticException("Деление на ноль!");
        List<Double> result = new ArrayList<>();
        for (double coef : coefficients) {
            result.add(coef / scalar);
        }
        return new Polynomial(result);
    }

    // Вычисление значения полинома в точке x
    public double calc(double x) {
        double result = 0;
        double power = 1;
        for (double coef : coefficients) {
            result += coef * power;
            power *= x;
        }
        return result;
    }

    // Строковое представление полинома (от старшей степени к младшей)
    @Override
    public String toString() {
        if (coefficients.isEmpty()) return "0";

        StringBuilder sb = new StringBuilder();
        for (int i = coefficients.size() - 1; i >= 0; i--) {
            double coef = coefficients.get(i);
            if (coef == 0) continue;

            // Знак
            if (sb.length() > 0) {
                if (coef > 0) sb.append(" + ");
                else sb.append(" - ");
            } else {
                if (coef < 0) sb.append("-");
            }

            double absCoef = Math.abs(coef);

            // Формируем слагаемое
            if (i == 0) {
                sb.append(absCoef);
            } else if (i == 1) {
                if (absCoef != 1.0) sb.append(absCoef);
                sb.append("x");
            } else {
                if (absCoef != 1.0) sb.append(absCoef);
                sb.append("x^").append(i);
            }
        }

        return sb.length() == 0 ? "0" : sb.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Polynomial)) return false;
        Polynomial other = (Polynomial) obj;
        return this.coefficients.equals(other.coefficients);
    }

    @Override
    public int hashCode() {
        return Objects.hash(coefficients);
    }
}