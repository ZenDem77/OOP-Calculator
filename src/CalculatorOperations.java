public interface CalculatorOperations {

    // Arithmetic operations
    double add(double num1, double num2);
    double subtract(double num1, double num2);
    double multiply(double num1, double num2);
    double divide(double num1, double num2);

    // Scientific / special operations
    double percent(double num);
    double reciprocal(double num);
    double square(double num);
    double squareRoot(double num);

    // Sign toggle
    double negate(double num);

    // Memory operations
    void   memoryStore(double value);
    void   memoryAdd(double value);
    void   memorySubtract(double value);
    double memoryRecall();
    void   memoryClear();
    boolean hasMemory();

    // Display formatting
    String getResult(double value);
}