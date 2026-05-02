package strategy;

public class FacultyFine implements FineCalculator {
    @Override
    public double calculateFine(long daysLate) {
        return 20.0 * daysLate;
    }
}