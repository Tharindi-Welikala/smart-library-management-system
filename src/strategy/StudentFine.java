package strategy;

public class StudentFine implements FineCalculator {
    @Override
    public double calculateFine(long daysLate) {
        return 50.0 * daysLate;
    }
}
