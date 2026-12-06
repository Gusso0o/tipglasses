package math_engine;

public final class NormalMath {

    // Abramowitz & Stegun approximation coefficents
    private static final double ABRAMOWITZ_P = 0.3275911;
    private static final double ABRAMOWITZ_A1 = 0.254829592;
    private static final double ABRAMOWITZ_A2 = -0.284496736;
    private static final double ABRAMOWITZ_A3 = 1.421413741;
    private static final double ABRAMOWITZ_A4 = -1.453152027;
    private static final double ABRAMOWITZ_A5 = 1.061405429;

    private static final double ZERO_SIGMA_EPSILON = 1e-9;
    private static final double SQRT_TWO = Math.sqrt(2.0);

    private NormalMath() {
    }

    public static double errorFunction(double value) {
        double sign = value < 0 ? -1.0 : 1.0;
        double absoluteValue = Math.abs(value);

        double decayFactor = 1.0 / (1.0 + ABRAMOWITZ_P * absoluteValue);
        double polynomialTerm = (((((ABRAMOWITZ_A5 * decayFactor + ABRAMOWITZ_A4) * decayFactor)
                + ABRAMOWITZ_A3) * decayFactor + ABRAMOWITZ_A2) * decayFactor + ABRAMOWITZ_A1) * decayFactor;

        double gaussianTail = Math.exp(-absoluteValue * absoluteValue);
        return sign * (1.0 - polynomialTerm * gaussianTail);
    }

    public static double standardNormalCdf(double zScore) {
        return 0.5 * (1.0 + errorFunction(zScore / SQRT_TWO));
    }

    public static double probabilityGreaterThan(double mean, double standardDeviation, double threshold) {
        if (standardDeviation <= ZERO_SIGMA_EPSILON) {
            return mean > threshold ? 1.0 : 0.0;
        }
        double zScore = (threshold - mean) / standardDeviation;
        return 1.0 - standardNormalCdf(zScore);
    }

    public static double probabilityLessThan(double mean, double standardDeviation, double threshold) {
        return 1.0 - probabilityGreaterThan(mean, standardDeviation, threshold);
    }
}
