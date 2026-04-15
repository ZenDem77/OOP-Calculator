public class CalculatorEngine implements CalculatorOperations {

    private double memory = 0.0;
    private boolean memoryHasValue = false;

    // ── Arithmetic ────────────────────────────────────────────────────────────

    @Override
    public double add(double a, double b) {
        return a + b;
    }

    @Override
    public double subtract(double a, double b) {
        return a - b;
    }

    @Override
    public double multiply(double a, double b) {
        return a * b;
    }

    @Override
    public double divide(double a, double b) {
        if (b == 0) throw new ArithmeticException("Cannot divide by zero");
        return a / b;
    }

    // ── Scientific / Special ──────────────────────────────────────────────────

    @Override
    public double percent(double a) {
        return a / 100.0;
    }

    @Override
    public double reciprocal(double a) {
        if (a == 0) throw new ArithmeticException("Cannot divide by zero");
        return 1.0 / a;
    }

    @Override
    public double square(double a) {
        return a * a;
    }

    @Override
    public double squareRoot(double a) {
        if (a < 0) throw new ArithmeticException("Invalid input");
        return Math.sqrt(a);
    }

    // ── Sign ──────────────────────────────────────────────────────────────────

    @Override
    public double negate(double a) {
        return -a;
    }

    // ── Memory ────────────────────────────────────────────────────────────────

    @Override
    public void memoryStore(double value) {
        memory = value;
        memoryHasValue = true;
    }

    @Override
    public void memoryAdd(double value) {
        memory += value;
        memoryHasValue = true;
    }

    @Override
    public void memorySubtract(double value) {
        memory -= value;
        memoryHasValue = true;
    }

    @Override
    public double memoryRecall() {
        return memory;
    }

    @Override
    public void memoryClear() {
        memory = 0.0;
        memoryHasValue = false;
    }

    @Override
    public boolean hasMemory() {
        return memoryHasValue;
    }

    // ── Display formatting ────────────────────────────────────────────────────

    /**
     * If the result is a whole number (e.g. 23.0), return "23".
     * Otherwise return up to 10 significant digits, stripping trailing zeros.
     */
    @Override
    public String formatResult(double value) {
        if (Double.isInfinite(value)) return "Cannot divide by zero";
        if (Double.isNaN(value))      return "Invalid input";

        if (value == Math.floor(value) && !Double.isInfinite(value)
                && Math.abs(value) < 1e15) {
            return String.valueOf((long) value);
        }

        // Up to 10 significant digits; strip trailing zeros
        String s = String.format("%.10g", value);
        if (s.contains(".")) {
            s = s.replaceAll("0+$", "").replaceAll("\\.$", "");
        }
        return s;
    }
}