# TipGlasses

A lightweight Java CLI tool for basketball match probability estimation (pre-game and live).

## Requirements

- Java 17 or higher (tested on Java 20 / 25)

## How to Run

Compile from the project root:

```bash
javac -d out -sourcepath src src/Main.java
```

Run the interactive CLI:

```bash
java -cp out Main
```

From the main menu you can:
- **[1] New match simulation** — enter team averages (European 40' or NBA 48' preset) to get projected score, `T/T Result` (with fair odds), `T/T Handicap`, `Total Points`, and `Team Totals`.
- **[2] New live match simulation** — update an ongoing match with current score and minutes left to recalculate probabilities live.
- **[3] Edit parameters** — adjust home advantage, injury/form adjustments, pace, or standard deviations on the fly.

### Example Output

```text
+====================================================+
|          PROJECTED FINAL SCORE (PRE-GAME)          |
+----------------------------------------------------+
|           APU UDINE  85  -  86  TRIESTE            |
+====================================================+

T/T Result
+---------------+--------+----------+
| Team          |   Prob | Fair Odd |
+---------------+--------+----------+
| 1 - APU Udine | 47.92% |     2.09 |
| 2 - Trieste   | 52.08% |     1.92 |
+---------------+--------+----------+

T/T Handicap
+-----------+--------+---------+--------+
| APU Udine |   Prob | Trieste |   Prob |
+-----------+--------+---------+--------+
|      -5.5 | 29.79% |    +5.5 | 70.21% |
|      -2.5 | 39.37% |    +2.5 | 60.63% |
|      +0.5 | 49.65% |    -0.5 | 50.35% |
...
```

## Input Parameters

| Parameter | Description |
| :--- | :--- |
| `Points For / Against` | Season average points scored and allowed per game |
| `Home advantage` | Expected margin boost for the home team (default `3.0` pts) |
| `Adjustment` | Manual +/- points for injuries, suspensions, or form |
| `Pace multiplier` | Game tempo scaling (`1.0` = average, `> 1.0` faster, `< 1.0` slower) |
| `Live score / Minutes left` | Current score and remaining game clock for in-play projections |

## How It Works

### 1. Expected Score
Each team's expected full-game score blends its offensive average with the opponent's defensive average, then applies home-court advantage, manual adjustments, and pace:

$$\text{Home} = \left(\frac{\text{HomePF} + \text{AwayPA}}{2} + \frac{\text{HomeAdv}}{2} + \text{HomeAdj}\right) \times \text{Pace}$$

$$\text{Away} = \left(\frac{\text{AwayPF} + \text{HomePA}}{2} - \frac{\text{HomeAdv}}{2} + \text{AwayAdj}\right) \times \text{Pace}$$

From these two numbers we derive the expected **margin** ($\text{Home} - \text{Away}$) and **total points** ($\text{Home} + \text{Away}$).

### 2. Normal Distribution Model
Because basketball games involve a large number of possessions, final margin and total points closely follow Normal distributions with empirical standard deviations:
- **European (40 min):** $\sigma_{\text{margin}} = 11.5$, $\sigma_{\text{total}} = 14.5$
- **NBA (48 min):** $\sigma_{\text{margin}} = 12.5$, $\sigma_{\text{total}} = 16.0$

Market probabilities (Moneyline, Handicap, Over/Under, Team Totals) are computed via the Standard Normal CDF $\Phi(z)$, implemented using the Abramowitz & Stegun approximation of $\text{erf}(x)$. Fair odds are simply $1 / p$.

## Disclaimer

This project is for statistical analysis purposes only. Bet at your own risk.
