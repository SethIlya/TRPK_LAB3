package main;

public interface CalculateListener {
    void onCalculate(double radiusR, double radiusRMinor); // Два параметра
    void onCalculationError();
}