package model;

public record MatchInput(
        // PREMATCH
        String home,
        String away,
        double homePointsFor, 
        double homePointsAgainst,
        double awayPointsFor,
        double awayPointsAgainst,
        double homeAdvantage,
        double homeAdjust,
        double awayAdjust,
        double estimatedPace,
        double sigmaMargin, // standard deviation σ for final result
        double sigmaTotal, // standard deviation σ for points total sum
        double minutes, // complete match duration
        double otMinutes, // overtime duration (used only for Montecarlo simulation)

        // LIVE
        Integer liveHome,
        Integer liveAway,
        Double minutesLeft,
        double liveTrend
) {

    public static MatchInput preGame(
            String home,
            String away,
            double homePointsFor,
            double homePointsAgainst,
            double awayPointsFor,
            double awayPointsAgainst,
            double minutes
    ) {
        boolean isNba = minutes >= 48.0;
        return new MatchInput(
                home,
                away,
                homePointsFor,
                homePointsAgainst,
                awayPointsFor,
                awayPointsAgainst,
                3.0,
                0.0,
                0.0,
                1.0,
                isNba ? 12.5 : 11.5,
                isNba ? 16.0 : 14.5,
                minutes,
                5.0,
                null,
                null,
                null,
                0.0
        );
    }

    public boolean isLive() {
        return liveHome != null && liveAway != null && minutesLeft != null;
    }

    public double expectedHomeFull() {
        return ((homePointsFor + awayPointsAgainst) / 2.0 + homeAdvantage / 2.0 + homeAdjust) * estimatedPace;
    }

    public double expectedAwayFull() {
        return ((awayPointsFor + homePointsAgainst) / 2.0 - homeAdvantage / 2.0 + awayAdjust) * estimatedPace;
    }

    public MatchInput withLive(int homeScore, int awayScore, double minLeft, double trend) {
        return new MatchInput(
                home, away, homePointsFor, homePointsAgainst, awayPointsFor, awayPointsAgainst,
                homeAdvantage, homeAdjust, awayAdjust, estimatedPace,
                sigmaMargin, sigmaTotal, minutes, otMinutes,
                homeScore, awayScore, minLeft, trend
        );
    }

    public MatchInput clearLive() {
        return new MatchInput(
                home, away, homePointsFor, homePointsAgainst, awayPointsFor, awayPointsAgainst,
                homeAdvantage, homeAdjust, awayAdjust, estimatedPace,
                sigmaMargin, sigmaTotal, minutes, otMinutes,
                null, null, null, 0.0
        );
    }

    public MatchInput withParameters(
            double homeAdvantage,
            double homeAdjust,
            double awayAdjust,
            double estimatedPace,
            double sigmaMargin,
            double sigmaTotal
    ) {
        return new MatchInput(
                home, away, homePointsFor, homePointsAgainst, awayPointsFor, awayPointsAgainst,
                homeAdvantage, homeAdjust, awayAdjust, estimatedPace,
                sigmaMargin, sigmaTotal, minutes, otMinutes,
                liveHome, liveAway, minutesLeft, liveTrend
        );
    }
}
