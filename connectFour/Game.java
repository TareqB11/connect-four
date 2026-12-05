package connectFour;

/*
Copyright (CC) [YEAR] 
This software was developed as part of a project for CS1360 course at Imam Mohammad ibn Saud Islamic University.

Permission is granted to use, copy, and modify this software for educational and non-commercial research purposes only, provided that proper attribution is given to the authors and the university.
Commercial use, sublicensing, or redistribution for profit is prohibited without prior written approval from Imam Mohammad ibn Saud Islamic University.
This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  
The above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.

*/

//Plays one full game between two players and records the stats.
public class Game {

 public static final long TIME_LIMIT_MS = 30L * 60 * 1000; // 30 minutes max per game

 // results of the game
 public int winner = Board.EMPTY;  // YELLOW, RED or EMPTY (draw)
 public boolean timedOut = false;
 public int moves = 0;
 public long yellowTimeMs = 0;
 public long redTimeMs = 0;
 public long totalTimeMs = 0;

 public void play(Player yellow, Player red, boolean show) {
     Board board = new Board();
     long start = System.currentTimeMillis();

     if (show) {
         System.out.println("Yellow (Y, MAX): " + yellow.getName());
         System.out.println("Red    (R, MIN): " + red.getName());
         board.print();
     }

     while (!board.isGameOver()) {
         // check the 30 min limit
         if (System.currentTimeMillis() - start > TIME_LIMIT_MS) {
             timedOut = true;
             break;
         }

         boolean yellowTurn = (board.getCurrentPlayer() == Board.YELLOW);
         Player current;
         if (yellowTurn) {
             current = yellow;
         } else {
             current = red;
         }

         long t1 = System.currentTimeMillis();
         int col = current.chooseMove(board);
         long t2 = System.currentTimeMillis();

         if (yellowTurn) yellowTimeMs += (t2 - t1);
         else redTimeMs += (t2 - t1);

         board.drop(col);
         moves++;

         if (show) {
             System.out.println((yellowTurn ? "Yellow" : "Red") + " (" + current.getName()
                     + ") played column " + (col + 1) + "  [" + (t2 - t1) + " ms]");
             board.print();
         }
     }

     totalTimeMs = System.currentTimeMillis() - start;
     winner = board.getWinner();

     if (show) {
         if (timedOut) System.out.println("Time limit reached (30 min). Game stopped.");
         else if (winner == Board.YELLOW) System.out.println("YELLOW wins!");
         else if (winner == Board.RED) System.out.println("RED wins!");
         else System.out.println("It's a draw!");
         System.out.println("Moves: " + moves + ", total time: " + totalTimeMs + " ms");
     }
 }

 public String resultText() {
     if (timedOut) return "Timeout";
     if (winner == Board.YELLOW) return "Yellow wins";
     if (winner == Board.RED) return "Red wins";
     return "Draw";
 }
}

