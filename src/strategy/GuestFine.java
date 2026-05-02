package strategy;

public class GuestFine implements FineCalculator {
    @Override
    public double calculateFine(long daysLate) {
        return 100.0 * daysLate;
    }
}
