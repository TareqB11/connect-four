package connectFour;

/*
Copyright (CC) [YEAR] 
This software was developed as part of a project for CS1360 course at Imam Mohammad ibn Saud Islamic University.

Permission is granted to use, copy, and modify this software for educational and non-commercial research purposes only, provided that proper attribution is given to the authors and the university.
Commercial use, sublicensing, or redistribution for profit is prohibited without prior written approval from Imam Mohammad ibn Saud Islamic University.
This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  
The above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.

*/

//The physical board
//grid[0] is TOP and grid[5] is BOTTOM 
public class Board {

 public static final int ROWS = 6;
 public static final int COLS = 7;

 public static final int EMPTY = 0;
 public static final int YELLOW = 1; // MAX
 public static final int RED = 2;    // MIN

 private int[][] grid = new int[ROWS][COLS];
 private int[] heights = new int[COLS]; // how many tokens are in each column
 private int movesPlayed = 0;
 private int currentPlayer = YELLOW;    // yellow start first

 // last dropped token f ( for win check )
 private int lastRow = -1;
 private int lastCol = -1;

 

 public int getCurrentPlayer() { return currentPlayer; }
 public int getMovesPlayed() { return movesPlayed; }
 public int getCell(int r, int c) { return grid[r][c]; }
 public int getLastRow() { return lastRow; }
 public int getLastCol() { return lastCol; }

 // for MCTS
 public Board copy() {
     Board b = new Board();
     for (int r = 0; r < ROWS; r++) {
         b.grid[r] = grid[r].clone();
     }
     b.heights = heights.clone();
     b.movesPlayed = movesPlayed;
     b.currentPlayer = currentPlayer;
     b.lastRow = lastRow;
     b.lastCol = lastCol;
     return b;
 }

 // legal moves

 // Top cell empty = legal
 public boolean isLegal(int col) {
     return col >= 0 && col < COLS && heights[col] < ROWS;
 }

 // returns the legal columns, center first because it usually is the best
 // (alpha beta prunes more when it looks at best moves first)
 public int[] getLegalMoves() {
     int[] order = {3, 2, 4, 1, 5, 0, 6};
     int count = 0;
     int[] temp = new int[COLS];
     for (int c : order) {
         if (isLegal(c)) {
             temp[count++] = c;
         }
     }
     int[] moves = new int[count];
     for (int i = 0; i < count; i++) {
         moves[i] = temp[i];
     }
     return moves;
 }

 // ---------- making / undoing moves ----------

 // drops a token for the current player, returns the row it landed in
 public int drop(int col) {
     int row = ROWS - 1 - heights[col]; // lowest empty space
     grid[row][col] = currentPlayer;
     heights[col]++;
     movesPlayed++;
     lastRow = row;
     lastCol = col;
     if (currentPlayer == YELLOW) {
    	    currentPlayer = RED;
    	} else {
    	    currentPlayer = YELLOW;
    	}
     return row;
 }

 // takes back the last token in this column (alpha-beta uses this so we dont copy the board all the time)
 public void undo(int col) {
     int row = ROWS - heights[col];
     grid[row][col] = EMPTY;
     heights[col]--;
     movesPlayed--;
     if (currentPlayer == YELLOW) {
    	    currentPlayer = RED;
    	} else {
    	    currentPlayer = YELLOW;
    	}
 }

 // ---------- terminal test ----------

 // checks if the token at current cell made 4 in a row
 // we only look at the 4 lines going through that token, so its fast
 public boolean isWinningMove(int row, int col) {
     int player = grid[row][col];
     if (player == EMPTY) return false;

     int[][] directions = { {0, 1}, {1, 0}, {1, 1}, {1, -1} }; // horizontal, vertical, 2 diagonals down right and down left
     for (int[] d : directions) {
         int count = 1;
         // go one way
         int r = row + d[0], c = col + d[1];
         while (r >= 0 && r < ROWS && c >= 0 && c < COLS && grid[r][c] == player) {
             count++;
             r += d[0];
             c += d[1];
         }
         // go the other way
         r = row - d[0];
         c = col - d[1];
         while (r >= 0 && r < ROWS && c >= 0 && c < COLS && grid[r][c] == player) {
             count++;
             r -= d[0];
             c -= d[1];
         }
         if (count >= 4) return true;
     }
     return false;
 }

 // is last move a winning move 
 public boolean lastMoveWon() {
     if (lastRow == -1) return false;
     return isWinningMove(lastRow, lastCol);
 }

 public boolean isFull() {
     return movesPlayed == ROWS * COLS;
 }

 // returns YELLOW or RED if someone won, EMPTY if nobody (yet)
 public int getWinner() {
     if (lastMoveWon()) {
         return grid[lastRow][lastCol];
     }
     return EMPTY;
 }

 public boolean isGameOver() {
     return lastMoveWon() || isFull();
 }

 // evaluation function from YELLOW point of view
 // positive = yellow is doing good, negative red is doing good 
 public int evaluate() {
     int score = 0;

     // 1) center column is worth more, tokens there are part of more lines
     for (int r = 0; r < ROWS; r++) {
         if (grid[r][3] == YELLOW) score += 3;
         else if (grid[r][3] == RED) score -= 3;
     }

     // 2) look at every window of 4 cells
     // horizontal
     for (int r = 0; r < ROWS; r++) {
         for (int c = 0; c <= COLS - 4; c++) {
             score += scoreWindow(grid[r][c], grid[r][c + 1], grid[r][c + 2], grid[r][c + 3]);
         }
     }
     // vertical
     for (int c = 0; c < COLS; c++) {
         for (int r = 0; r <= ROWS - 4; r++) {
             score += scoreWindow(grid[r][c], grid[r + 1][c], grid[r + 2][c], grid[r + 3][c]);
         }
     }
     // diagonal down-right
     for (int r = 0; r <= ROWS - 4; r++) {
         for (int c = 0; c <= COLS - 4; c++) {
             score += scoreWindow(grid[r][c], grid[r + 1][c + 1], grid[r + 2][c + 2], grid[r + 3][c + 3]);
         }
     }
     // diagonal down-left
     for (int r = 0; r <= ROWS - 4; r++) {
         for (int c = 3; c < COLS; c++) {
             score += scoreWindow(grid[r][c], grid[r + 1][c - 1], grid[r + 2][c - 2], grid[r + 3][c - 3]);
         }
     }
     return score;
 }

 // score of ONE window of 4 cells
 private int scoreWindow(int a, int b, int c, int d) {
     int yellow = 0, red = 0, empty = 0;
     int[] cells = {a, b, c, d};
     for (int x : cells) {
         if (x == YELLOW) yellow++;
         else if (x == RED) red++;
         else empty++;
     }
     // a window with both colors is not useful, nobody can win there
     if (yellow > 0 && red > 0) return 0;

     if (yellow == 3 && empty == 1) return 5;
     if (yellow == 2 && empty == 2) return 2;
     if (red == 3 && empty == 1) return -5;
     if (red == 2 && empty == 2) return -2;
     return 0;
 }

 // display

 public void print() {
     System.out.println();
     System.out.println("  1   2   3   4   5   6   7");
     for (int r = 0; r < ROWS; r++) {
         System.out.print("|");
         for (int c = 0; c < COLS; c++) {
             char ch = '.';
             if (grid[r][c] == YELLOW) ch = 'Y';
             else if (grid[r][c] == RED) ch = 'R';
             System.out.print(" " + ch + " |");
         }
         System.out.println();
     }
     System.out.println("+---+---+---+---+---+---+---+");
 }
}
