public class CalculatorEngine implements CalculatorOperations {

    private double memory = 0.0;
    private boolean memoryHasValue = false;

    // ── Arithmetic ────────────────────────────────────────────────────────────

    @Override
    public double add(double num1, double num2) {
        return num1 + num2;
    }

    @Override
    public double subtract(double num1, double num2) {
        return num1 - num2;
    }

    @Override
    public double multiply(double num1, double num2) {
        return num1 * num2;
    }

    @Override
    public double divide(double num1, double num2) {
        if (num2 == 0) throw new ArithmeticException("Cannot divide by zero");
        return num1 / num2;
    }

    // ── Scientific / Special ──────────────────────────────────────────────────

    @Override
    public double percent(double num) {
        return num / 100.0;
    }

    @Override
    public double reciprocal(double num) {
        if (num == 0) throw new ArithmeticException("Cannot divide by zero");
        return 1.0 / num;
    }

    @Override
    public double square(double num) {
        return num * num;
    }

    @Override
    public double squareRoot(double num) {
        if (num < 0) throw new ArithmeticException("Invalid input");
        return Math.sqrt(num);
    }

    // ── Sign ──────────────────────────────────────────────────────────────────

    @Override
    public double negate(double num) {
        return -num;
    }

    // ── Memory (Setters) ──────────────────────────────────────────────────────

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

    @Override
    public String getResult(double value) {
        if (Double.isInfinite(value)) return "Cannot divide by zero";
        if (Double.isNaN(value))      return "Invalid input";

        // Check if value is effectively an integer
        if (Math.abs(value - Math.round(value)) < 1e-12) { // tolerance for floating-point
            // Return as integer (no decimal point)
            return String.valueOf((long) Math.round(value));
        } else {
            // Format with exactly two decimal places
            return String.format("%.2f", value);
        }
    }
}