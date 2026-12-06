package ui;

import math_engine.Analytics;
import math_engine.Analytics.MatchReport;
import model.MatchInput;

import java.util.Locale;
import java.util.Scanner;

public class Menu {

    private static final double FIBA_MINUTES = 40.0;
    private static final double NBA_MINUTES = 48.0;
    private static final double FIBA_SIGMA_MARGIN = 11.5;
    private static final double FIBA_SIGMA_TOTAL = 14.5;
    private static final double NBA_SIGMA_MARGIN = 12.5;
    private static final double NBA_SIGMA_TOTAL = 16.0;

    private static final String BANNER = """
                                         .         .
           d888888o.    8 8888          ,8.       ,8.           ,o888888o.    8 8888                  .8.            d888888o.      d888888o.   8 8888888888     d888888o.
         .`8888:' `88.  8 8888         ,888.     ,888.         8888     `88.  8 8888                 .888.         .`8888:' `88.  .`8888:' `88. 8 8888         .`8888:' `88.
         8.`8888.   Y8  8 8888        .`8888.   .`8888.     ,8 8888       `8. 8 8888                :88888.        8.`8888.   Y8  8.`8888.   Y8 8 8888         8.`8888.   Y8
         `8.`8888.      8 8888       ,8.`8888. ,8.`8888.    88 8888           8 8888               . `88888.       `8.`8888.      `8.`8888.     8 8888         `8.`8888.
          `8.`8888.     8 8888      ,8'8.`8888,8^8.`8888.   88 8888           8 8888              .8. `88888.       `8.`8888.      `8.`8888.    8 888888888888  `8.`8888.
           `8.`8888.    8 8888     ,8' `8.`8888' `8.`8888.  88 8888           8 8888             .8`8. `88888.       `8.`8888.      `8.`8888.   8 8888           `8.`8888.
            `8.`8888.   8 8888    ,8'   `8.`88'   `8.`8888. 88 8888   8888888 8 8888            .8' `8. `88888.       `8.`8888.      `8.`8888.  8 8888            `8.`8888.
        8b   `8.`8888.  8 8888   ,8'     `8.`'     `8.`8888.`8 8888       .8' 8 8888           .8'   `8. `88888.  8b   `8.`8888. 8b   `8.`8888. 8 8888        8b   `8.`8888.
        `8b.  ;8.`8888  8 8888  ,8'       `8        `8.`8888.  8888     ,88'  8 8888          .888888888. `88888. `8b.  ;8.`8888 `8b.  ;8.`8888 8 8888        `8b.  ;8.`8888
         `Y8888P ,88P'  8 8888 ,8'         `         `8.`8888.  `8888888P'    8 888888888888 .8'       `8. `88888. `Y8888P ,88P'  `Y8888P ,88P' 8 888888888888 `Y8888P ,88P'
        """;

    private static final String GLASSES = """
               /\\     /\\
                \\ _____\\
                 (_)-(_)   v1.0  Made by gusso0o
        """;

    private final Scanner scanner = new Scanner(System.in);

    private double defaultHomeAdvantage = 3.0;
    private double defaultPace = 1.0;
    private double defaultSigmaMargin = FIBA_SIGMA_MARGIN;
    private double defaultSigmaTotal = FIBA_SIGMA_TOTAL;

    private MatchInput activeMatch;

    public void start() {
        printHeader();

        while (true) {
            printMainMenu();
            String choice = nextLine();
            if (choice == null) {
                return;
            }

            switch (choice) {
                case "1" -> runPreGameWizard();
                case "2" -> runLiveWizard();
                case "3" -> editParameters();
                case "0" -> {
                    System.out.println("\nGoodbye!");
                    return;
                }
                default -> System.out.println("\nYour choice could not be recognized. Please try again.");
            }
        }
    }

    private void printHeader() {
        System.out.println(BANNER);
        System.out.println(GLASSES);
    }

    private void printMainMenu() {
        System.out.println("\n-- Main Menu --");
        if (activeMatch != null) {
            String mode = activeMatch.isLive()
                    ? String.format(Locale.US, "LIVE %d-%d, %.1f' left", activeMatch.liveHome(), activeMatch.liveAway(), activeMatch.minutesLeft())
                    : "Pre-game";
            System.out.printf("Active match: %s vs %s (%s)%n", activeMatch.home(), activeMatch.away(), mode);
        }
        System.out.println("  [1] New match simulation");
        System.out.println("  [2] New live match simulation");
        System.out.println("  [3] Edit parameters");
        System.out.println("  [0] Exit");
        System.out.print("\nInput: ");
    }

    private void runPreGameWizard() {
        System.out.println("\n-- New Match Simulation --");
        activeMatch = promptMatchBase();
        printAnalysis();
    }

    private void runLiveWizard() {
        System.out.println("\n-- Live Match Simulation --");
        if (activeMatch != null) {
            String reuse = readString("Reuse " + activeMatch.home() + " vs " + activeMatch.away() + "? [y/n]", "y");
            if (!reuse.equalsIgnoreCase("y") && !reuse.equalsIgnoreCase("yes")) {
                activeMatch = promptMatchBase();
            }
        } else {
            activeMatch = promptMatchBase();
        }

        int liveHome = readInt(activeMatch.home() + " score", activeMatch.liveHome() != null ? activeMatch.liveHome() : 0);
        int liveAway = readInt(activeMatch.away() + " score", activeMatch.liveAway() != null ? activeMatch.liveAway() : 0);
        double defaultMinutesLeft = activeMatch.minutesLeft() != null ? activeMatch.minutesLeft() : activeMatch.minutes() / 2.0;
        double minutesLeft = readDoubleInRange("Minutes left", 0.0, activeMatch.minutes(), defaultMinutesLeft);
        double liveTrend = readDouble("Live trend for " + activeMatch.home() + " (pts)", activeMatch.liveTrend());

        activeMatch = activeMatch.withLive(liveHome, liveAway, minutesLeft, liveTrend);
        printAnalysis();
    }

    private MatchInput promptMatchBase() {
        String league = readString("League preset (1: European 40', 2: NBA 48')", "1");
        boolean isNba = "2".equals(league);
        double minutes = isNba ? NBA_MINUTES : FIBA_MINUTES;
        double sigmaMargin = isNba ? NBA_SIGMA_MARGIN : defaultSigmaMargin;
        double sigmaTotal = isNba ? NBA_SIGMA_TOTAL : defaultSigmaTotal;

        String home = readString("Home team", "Home");
        String away = readString("Away team", "Away");

        double homePf = readDouble(home + " avg points for", null);
        double homePa = readDouble(home + " avg points against", null);
        double awayPf = readDouble(away + " avg points for", null);
        double awayPa = readDouble(away + " avg points against", null);

        double homeAdv = readDouble("Home advantage (pts)", defaultHomeAdvantage);
        double homeAdj = readDouble(home + " adjustment (injuries/form)", 0.0);
        double awayAdj = readDouble(away + " adjustment (injuries/form)", 0.0);
        double pace = readDouble("Pace multiplier", defaultPace);

        return MatchInput.preGame(home, away, homePf, homePa, awayPf, awayPa, minutes)
                .withParameters(homeAdv, homeAdj, awayAdj, pace, sigmaMargin, sigmaTotal);
    }

    private void editParameters() {
        if (activeMatch == null) {
            System.out.println("\n-- Edit Default Parameters --");
            defaultHomeAdvantage = readDouble("Home advantage", defaultHomeAdvantage);
            defaultPace = readDouble("Pace multiplier", defaultPace);
            defaultSigmaMargin = readDouble("Margin sigma (40' leagues)", defaultSigmaMargin);
            defaultSigmaTotal = readDouble("Total sigma (40' leagues)", defaultSigmaTotal);
            System.out.println("Defaults updated.");
            return;
        }

        System.out.println("\n-- Edit Active Match --");
        double homeAdv = readDouble("Home advantage", activeMatch.homeAdvantage());
        double homeAdj = readDouble(activeMatch.home() + " adjustment", activeMatch.homeAdjust());
        double awayAdj = readDouble(activeMatch.away() + " adjustment", activeMatch.awayAdjust());
        double pace = readDouble("Pace multiplier", activeMatch.estimatedPace());
        double sigmaM = readDouble("Margin sigma", activeMatch.sigmaMargin());
        double sigmaT = readDouble("Total sigma", activeMatch.sigmaTotal());

        activeMatch = activeMatch.withParameters(homeAdv, homeAdj, awayAdj, pace, sigmaM, sigmaT);

        if (activeMatch.isLive()) {
            String clear = readString("Reset match back to pre-game? [y/n]", "n");
            if (clear.equalsIgnoreCase("y") || clear.equalsIgnoreCase("yes")) {
                activeMatch = activeMatch.clearLive();
            }
        }
        printAnalysis();
    }

    private void printAnalysis() {
        MatchReport report = Analytics.analyze(activeMatch);
        Table.printReport(activeMatch, report);
    }

    private String nextLine() {
        return scanner.hasNextLine() ? scanner.nextLine().trim() : null;
    }

    private String readString(String label, String defaultValue) {
        System.out.printf("%s [%s]: ", label, defaultValue);
        String line = nextLine();
        return (line == null || line.isEmpty()) ? defaultValue : line;
    }

    private double readDouble(String label, Double defaultValue) {
        while (true) {
            if (defaultValue != null) {
                System.out.printf(Locale.US, "%s [%.2f]: ", label, defaultValue);
            } else {
                System.out.print(label + ": ");
            }
            String line = nextLine();
            if (line == null) {
                return defaultValue != null ? defaultValue : 0.0;
            }
            if (line.isEmpty() && defaultValue != null) {
                return defaultValue;
            }
            try {
                return Double.parseDouble(line.replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("  Invalid number.");
            }
        }
    }

    private double readDoubleInRange(String label, double min, double max, double defaultValue) {
        while (true) {
            double value = readDouble(label, defaultValue);
            if (value >= min && value <= max) {
                return value;
            }
            System.out.printf(Locale.US, "  Must be between %.1f and %.1f.%n", min, max);
        }
    }

    private int readInt(String label, int defaultValue) {
        while (true) {
            System.out.printf("%s [%d]: ", label, defaultValue);
            String line = nextLine();
            if (line == null || line.isEmpty()) {
                return defaultValue;
            }
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("  Invalid integer.");
            }
        }
    }
}
