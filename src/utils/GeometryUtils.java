package utils;

public class GeometryUtils {
    public static double calculateShadedArea(double radiusR, double radiusRMinor) {
        if (radiusR <= 0 || radiusRMinor <= 0) {
            return 0;
        }
        // Геометрическая корректность: 2*r <= R
        if (2 * radiusRMinor > radiusR) {
            return -1; // Или выбросить исключение, или вернуть признак ошибки
        }

        double areaQuarterCircle = (1.0 / 4.0) * Math.PI * radiusR * radiusR;
        double areaSemiCircle = (1.0 / 2.0) * Math.PI * radiusRMinor * radiusRMinor;

        return areaQuarterCircle - areaSemiCircle;
    }
}