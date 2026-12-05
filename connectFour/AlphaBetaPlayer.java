package connectFour;

/*
Copyright (CC) [YEAR] 
This software was developed as part of a project for CS1360 course at Imam Mohammad ibn Saud Islamic University.

Permission is granted to use, copy, and modify this software for educational and non-commercial research purposes only, provided that proper attribution is given to the authors and the university.
Commercial use, sublicensing, or redistribution for profit is prohibited without prior written approval from Imam Mohammad ibn Saud Islamic University.
This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  
The above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.

*/

//Minimax with alpha-beta pruning and a depth limit k
//Yellow = MAX, Red = MIN The board.evaluate() score is always from yellow view
public class AlphaBetaPlayer implements Player {

 private static final int WIN_SCORE = 100000;

 private int depth;           // k
 private long nodesVisited;   
 private long totalNodes = 0; 

 public AlphaBetaPlayer(int depth) {
     this.depth = depth;
 }

 public int getDepth() { return depth; }
 public long getTotalNodes() { return totalNodes; }

 public String getName() {
     return "AlphaBeta(k=" + depth + ")";
 }

 public int chooseMove(Board board) {
     nodesVisited = 0;
     boolean maximizing = (board.getCurrentPlayer() == Board.YELLOW);

     int[] moves = board.getLegalMoves();
     int bestMove = moves[0];
     int bestScore;
     if (maximizing) {
         bestScore = Integer.MIN_VALUE;
     } else {
         bestScore = Integer.MAX_VALUE;
     }
     int alpha = Integer.MIN_VALUE;
     int beta = Integer.MAX_VALUE;

     for (int col : moves) {
         board.drop(col);
         int score = search(board, depth - 1, alpha, beta);
         board.undo(col);

         if (maximizing) {
             if (score > bestScore) {
                 bestScore = score;
                 bestMove = col;
             }
             alpha = Math.max(alpha, bestScore);
         } else {
             if (score < bestScore) {
                 bestScore = score;
                 bestMove = col;
             }
             beta = Math.min(beta, bestScore);
         }
     }
     totalNodes += nodesVisited;
     return bestMove;
 }

 // the recursive part
 private int search(Board board, int depthLeft, int alpha, int beta) {
     nodesVisited++;

     // terminal tests first
     if (board.lastMoveWon()) {
         // the player that just moved won. Adding depthLeft means faster wins are better
         if (board.getWinner() == Board.YELLOW) return WIN_SCORE + depthLeft;
         else return -WIN_SCORE - depthLeft;
     }
     if (board.isFull()) return 0; // draw

     // depth cutoff = use the heuristic
     if (depthLeft == 0) {
         return board.evaluate();
     }

     int[] moves = board.getLegalMoves();

     if (board.getCurrentPlayer() == Board.YELLOW) { // MAX
         int best = Integer.MIN_VALUE;
         for (int col : moves) {
             board.drop(col);
             int score = search(board, depthLeft - 1, alpha, beta);
             board.undo(col);
             best = Math.max(best, score);
             alpha = Math.max(alpha, best);
             if (alpha >= beta) break; // prune
         }
         return best;
     } else { // MIN
         int best = Integer.MAX_VALUE;
         for (int col : moves) {
             board.drop(col);
             int score = search(board, depthLeft - 1, alpha, beta);
             board.undo(col);
             best = Math.min(best, score);
             beta = Math.min(beta, best);
             if (alpha >= beta) break; // prune
         }
         return best;
     }
 }
}
