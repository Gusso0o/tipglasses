package ui;

import math_engine.Analytics.Distribution;
import math_engine.Analytics.HandicapLine;
import math_engine.Analytics.MatchReport;
import math_engine.Analytics.TeamTotalLine;
import math_engine.Analytics.TotalLine;
import model.MatchInput;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Table {

    private static final double MIN_FAIR_PROBABILITY = 0.0001;
    private static final int SCOREBOARD_WIDTH = 52;

    private Table() {
    }

    public static void printReport(MatchInput match, MatchReport report) {
        printScoreboard(match, report.dist());
        printResultTable(match.home(), match.away(), report);
        printHandicapTable(match.home(), match.away(), report.handicaps());
        printTotalsTable(report.totals());
        printTeamTotalsTable(report.teamTotals());
    }

    private static void printScoreboard(MatchInput match, Distribution dist) {
        int projectedHome = (int) Math.round(dist.homeMean());
        int projectedAway = (int) Math.round(dist.awayMean());

        String status = match.isLive()
                ? String.format(Locale.US, "LIVE  %d-%d  |  %.1f' LEFT", match.liveHome(), match.liveAway(), match.minutesLeft())
                : "PROJECTED FINAL SCORE (PRE-GAME)";
        String matchup = String.format(
                "%s  %d  -  %d  %s",
                match.home().toUpperCase(Locale.ROOT), projectedHome, projectedAway, match.away().toUpperCase(Locale.ROOT)
        );

        int width = Math.max(SCOREBOARD_WIDTH, Math.max(status.length(), matchup.length()) + 4);
        String top = "+" + "=".repeat(width) + "+";
        String sep = "+" + "-".repeat(width) + "+";

        System.out.println();
        System.out.println(top);
        System.out.println("|" + center(status, width) + "|");
        System.out.println(sep);
        System.out.println("|" + center(matchup, width) + "|");
        System.out.println(top);
    }

    private static void printResultTable(String home, String away, MatchReport report) {
        System.out.println("\nT/T Result");
        List<List<String>> rows = List.of(
                List.of("1 - " + home, pct(report.homeWinProb()), fairOdd(report.homeWinProb())),
                List.of("2 - " + away, pct(report.awayWinProb()), fairOdd(report.awayWinProb()))
        );
        System.out.println(render(List.of("Team", "Prob", "Fair Odd"), rows, false, true, true));
    }

    private static void printHandicapTable(String home, String away, List<HandicapLine> handicaps) {
        System.out.println("\nT/T Handicap");
        List<List<String>> rows = new ArrayList<>();
        for (HandicapLine row : handicaps) {
            rows.add(List.of(
                    String.format(Locale.US, "%+.1f", row.homeLine()),
                    pct(row.homeProb()),
                    String.format(Locale.US, "%+.1f", row.awayLine()),
                    pct(row.awayProb())
            ));
        }
        System.out.println(render(List.of(home, "Prob", away, "Prob"), rows, true, true, true, true));
    }

    private static void printTotalsTable(List<TotalLine> totals) {
        System.out.println("\nTotal Points");
        List<List<String>> rows = new ArrayList<>();
        for (TotalLine row : totals) {
            rows.add(List.of(
                    String.format(Locale.US, "%.1f", row.line()),
                    pct(row.overProb()),
                    pct(row.underProb())
            ));
        }
        System.out.println(render(List.of("Line", "Over", "Under"), rows, true, true, true));
    }

    private static void printTeamTotalsTable(List<TeamTotalLine> teamTotals) {
        System.out.println("\nTeam Totals");
        List<List<String>> rows = new ArrayList<>();
        for (TeamTotalLine row : teamTotals) {
            rows.add(List.of(
                    row.team(),
                    String.format(Locale.US, "%.1f", row.line()),
                    pct(row.overProb()),
                    pct(row.underProb())
            ));
        }
        System.out.println(render(List.of("Team", "Line", "Over", "Under"), rows, false, true, true, true));
    }

    public static String render(List<String> headers, List<List<String>> rows, boolean... rightAlign) {
        int cols = headers.size();
        int[] widths = new int[cols];
        for (int c = 0; c < cols; c++) {
            widths[c] = headers.get(c).length();
        }
        for (List<String> row : rows) {
            for (int c = 0; c < cols; c++) {
                widths[c] = Math.max(widths[c], row.get(c).length());
            }
        }

        StringBuilder border = new StringBuilder("+");
        for (int w : widths) {
            border.append("-".repeat(w + 2)).append('+');
        }
        String line = border.toString();

        StringBuilder out = new StringBuilder();
        out.append(line).append('\n');
        appendRow(out, headers, widths, rightAlign);
        out.append(line).append('\n');
        for (List<String> row : rows) {
            appendRow(out, row, widths, rightAlign);
        }
        out.append(line);
        return out.toString();
    }

    private static void appendRow(StringBuilder out, List<String> cells, int[] widths, boolean[] rightAlign) {
        out.append('|');
        for (int c = 0; c < cells.size(); c++) {
            String cell = cells.get(c);
            int pad = Math.max(0, widths[c] - cell.length());
            boolean alignRight = c < rightAlign.length && rightAlign[c];
            out.append(' ');
            if (alignRight) {
                out.append(" ".repeat(pad)).append(cell);
            } else {
                out.append(cell).append(" ".repeat(pad));
            }
            out.append(" |");
        }
        out.append('\n');
    }

    private static String center(String text, int width) {
        int pad = Math.max(0, width - text.length());
        int left = pad / 2;
        return " ".repeat(left) + text + " ".repeat(pad - left);
    }

    private static String pct(double probability) {
        return String.format(Locale.US, "%.2f%%", probability * 100.0);
    }

    private static String fairOdd(double probability) {
        return probability <= MIN_FAIR_PROBABILITY ? "-" : String.format(Locale.US, "%.2f", 1.0 / probability);
    }
}
