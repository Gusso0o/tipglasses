package math_engine;

import model.MatchInput;

import java.util.ArrayList;
import java.util.List;

public final class Analytics {

    private static final int[] HANDICAP_STEPS = {-9, -6, -3, 0, 3, 6, 9};
    private static final int[] TOTAL_STEPS = {-12, -8, -4, 0, 4, 8, 12};
    private static final int[] TEAM_TOTAL_STEPS = {-6, -3, 0, 3, 6};

    public record Distribution(
            double marginMean,
            double marginSd,
            double totalMean,
            double totalSd,
            double homeMean,
            double awayMean,
            double teamSd
    ) {
    }

    public record HandicapLine(double homeLine, double homeProb, double awayLine, double awayProb) {
    }

    public record TotalLine(double line, double overProb, double underProb) {
    }

    public record TeamTotalLine(String team, double line, double overProb, double underProb) {
    }

    public record MatchReport(
            Distribution dist,
            double homeWinProb,
            double awayWinProb,
            List<HandicapLine> handicaps,
            List<TotalLine> totals,
            List<TeamTotalLine> teamTotals
    ) {
    }

    private Analytics() {
    }

    public static Distribution computeDistribution(MatchInput match) {
        double homeFull = match.expectedHomeFull();
        double awayFull = match.expectedAwayFull();

        double remainingFraction = 1.0;
        double currentMargin = 0.0;
        double currentTotal = 0.0;
        double trendAdjustment = 0.0;

        if (match.isLive()) {
            remainingFraction = Math.max(0.0, Math.min(1.0, match.minutesLeft() / match.minutes()));
            currentMargin = match.liveHome() - match.liveAway();
            currentTotal = match.liveHome() + match.liveAway();
            if (remainingFraction > 0.0) {
                trendAdjustment = match.liveTrend();
            }
        }

        double marginMean = currentMargin + (homeFull - awayFull) * remainingFraction + trendAdjustment;
        double totalMean = currentTotal + (homeFull + awayFull) * remainingFraction;

        double timeScale = Math.sqrt(remainingFraction);
        double marginSd = match.sigmaMargin() * timeScale;
        double totalSd = match.sigmaTotal() * timeScale;

        double homeMean = (totalMean + marginMean) / 2.0;
        double awayMean = (totalMean - marginMean) / 2.0;
        double teamSd = 0.5 * Math.sqrt(totalSd * totalSd + marginSd * marginSd);

        return new Distribution(marginMean, marginSd, totalMean, totalSd, homeMean, awayMean, teamSd);
    }

    public static MatchReport analyze(MatchInput match) {
        Distribution dist = computeDistribution(match);

        double homeWinProb = NormalMath.probabilityGreaterThan(dist.marginMean(), dist.marginSd(), 0.0);
        double awayWinProb = 1.0 - homeWinProb;

        double centerHomeLine = nearestHalfPoint(-dist.marginMean());
        List<HandicapLine> handicaps = new ArrayList<>();
        for (int offset : HANDICAP_STEPS) {
            double homeLine = centerHomeLine + offset;
            double homeProb = NormalMath.probabilityGreaterThan(dist.marginMean(), dist.marginSd(), -homeLine);
            handicaps.add(new HandicapLine(homeLine, homeProb, -homeLine, 1.0 - homeProb));
        }

        double centerTotalLine = nearestHalfPoint(dist.totalMean());
        List<TotalLine> totals = new ArrayList<>();
        for (int offset : TOTAL_STEPS) {
            double line = centerTotalLine + offset;
            double overProb = NormalMath.probabilityGreaterThan(dist.totalMean(), dist.totalSd(), line);
            totals.add(new TotalLine(line, overProb, 1.0 - overProb));
        }

        List<TeamTotalLine> teamTotals = new ArrayList<>();
        teamTotals.addAll(buildTeamTotals(match.home(), dist.homeMean(), dist.teamSd()));
        teamTotals.addAll(buildTeamTotals(match.away(), dist.awayMean(), dist.teamSd()));

        return new MatchReport(dist, homeWinProb, awayWinProb, handicaps, totals, teamTotals);
    }

    private static List<TeamTotalLine> buildTeamTotals(String team, double teamMean, double teamSd) {
        double centerLine = nearestHalfPoint(teamMean);
        List<TeamTotalLine> rows = new ArrayList<>();
        for (int offset : TEAM_TOTAL_STEPS) {
            double line = centerLine + offset;
            double overProb = NormalMath.probabilityGreaterThan(teamMean, teamSd, line);
            rows.add(new TeamTotalLine(team, line, overProb, 1.0 - overProb));
        }
        return rows;
    }

    private static double nearestHalfPoint(double value) {
        return Math.floor(value) + 0.5;
    }
}
