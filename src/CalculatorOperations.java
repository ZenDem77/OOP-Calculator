public interface CalculatorOperations {

    // Arithmetic operations
    double add(double a, double b);
    double subtract(double a, double b);
    double multiply(double a, double b);
    double divide(double a, double b);

    // Scientific / special operations
    double percent(double a);
    double reciprocal(double a);
    double square(double a);
    double squareRoot(double a);

    // Sign toggle
    double negate(double a);

    // Memory operations
    void   memoryStore(double value);
    void   memoryAdd(double value);
    void   memorySubtract(double value);
    double memoryRecall();
    void   memoryClear();
    boolean hasMemory();

    // Display formatting
    String formatResult(double value);
}