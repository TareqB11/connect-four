package connectFour;


/*
 Copyright (CC) [YEAR] 
This software was developed as part of a project for CS1360 course at Imam Mohammad ibn Saud Islamic University.

Permission is granted to use, copy, and modify this software for educational and non-commercial research purposes only, provided that proper attribution is given to the authors and the university.
Commercial use, sublicensing, or redistribution for profit is prohibited without prior written approval from Imam Mohammad ibn Saud Islamic University.
This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  
The above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.

 */



//Runs the 3 experiments from Task 3
public class Experiments {

 static final int[] DEPTHS = {2, 6, 10};
 static final int[] SIMS = {100, 1000, 2000};

 // MCTS is random so we play the same match a few times
 static final int MCTS_GAMES_PER_MATCH = 3;



 public void runAll() {


     // Experiment A: AlphaBeta vs AlphaBeta
     System.out.println("\n===== Experiment A: Alpha-Beta vs Alpha-Beta =====");
     int[] abPoints = new int[DEPTHS.length]; // points x2 so we can use ints (win=2, draw=1)
     // Alpha-beta has no randomness so one game per pair is enough
     for (int i = 0; i < DEPTHS.length; i++) {
         for (int j = 0; j < DEPTHS.length; j++) {
             Player y = new AlphaBetaPlayer(DEPTHS[i]);
             Player r = new AlphaBetaPlayer(DEPTHS[j]);
             Game g = runGame( y, r);
             addPoints(abPoints, i, j, g);
         }
     }
     int bestAB = bestIndex(abPoints);
     printStandings("Alpha-Beta", abPoints, DEPTHS, "k=");

     // Experiment B: MCTS vs MCTS 
     System.out.println("\n===== Experiment B: MCTS vs MCTS (" + MCTS_GAMES_PER_MATCH + " games per match-up) =====");
     int[] mctsPoints = new int[SIMS.length];
     for (int i = 0; i < SIMS.length; i++) {
         for (int j = 0; j < SIMS.length; j++) {
             for (int n = 0; n < MCTS_GAMES_PER_MATCH; n++) {
                 Player y = new MCTSPlayer(SIMS[i]);
                 Player r = new MCTSPlayer(SIMS[j]);
                 Game g = runGame( y, r);
                 addPoints(mctsPoints, i, j, g);
             }
         }
     }
     int bestMCTS = bestIndex(mctsPoints);
     printStandings("MCTS", mctsPoints, SIMS, "s=");

     // Experiment C: best AB vs best MCTS
     System.out.println("\n===== Experiment C: best Alpha-Beta (k=" + DEPTHS[bestAB]
             + ") vs best MCTS (s=" + SIMS[bestMCTS] + ") =====");
     int abWins = 0, mctsWins = 0, draws = 0;
     // play both colors, MCTS is random so repeat
     for (int n = 0; n < MCTS_GAMES_PER_MATCH; n++) {
         // AB is yellow
         Game g1 = runGame( new AlphaBetaPlayer(DEPTHS[bestAB]), new MCTSPlayer(SIMS[bestMCTS]));
         if (g1.winner == Board.YELLOW) abWins++;
         else if (g1.winner == Board.RED) mctsWins++;
         else draws++;
         // MCTS is yellow
         Game g2 = runGame( new MCTSPlayer(SIMS[bestMCTS]), new AlphaBetaPlayer(DEPTHS[bestAB]));
         if (g2.winner == Board.YELLOW) mctsWins++;
         else if (g2.winner == Board.RED) abWins++;
         else draws++;
     }
     System.out.println("\nExperiment C summary: AlphaBeta wins = " + abWins
             + ", MCTS wins = " + mctsWins + ", draws = " + draws);


 }

 // plays one game, prints one line and writes it to the csv
 private Game runGame(Player y, Player r) {
     Game g = new Game();
     g.play(y, r, false);

     System.out.printf("%-17s (Y) vs %-17s (R) -> %-11s | %2d moves | Y %6d ms | R %6d ms | total %6d ms%n",
             y.getName(), r.getName(), g.resultText(), g.moves, g.yellowTimeMs, g.redTimeMs, g.totalTimeMs);


     return g;
 }

 // win = 2 points, draw = 1 point for each side (so everything stays an int)
 private void addPoints(int[] points, int yi, int ri, Game g) {
     if (g.winner == Board.YELLOW) points[yi] += 2;
     else if (g.winner == Board.RED) points[ri] += 2;
     else { points[yi] += 1; points[ri] += 1; }
 }

 // best = most points, if tied take the bigger parameter
 private int bestIndex(int[] points) {
     int best = 0;
     for (int i = 1; i < points.length; i++) {
         if (points[i] >= points[best]) best = i;
     }
     return best;
 }

 private void printStandings(String name, int[] points, int[] params, String prefix) {
     System.out.println("\n" + name + " standings (win = 1 point, draw = 0.5):");
     for (int i = 0; i < params.length; i++) {
         System.out.println("  " + prefix + params[i] + " : " + (points[i] / 2.0) + " points");
     }
 }
}
