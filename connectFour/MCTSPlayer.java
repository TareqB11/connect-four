package connectFour;

/*
Copyright (CC) [YEAR] 
This software was developed as part of a project for CS1360 course at Imam Mohammad ibn Saud Islamic University.

Permission is granted to use, copy, and modify this software for educational and non-commercial research purposes only, provided that proper attribution is given to the authors and the university.
Commercial use, sublicensing, or redistribution for profit is prohibited without prior written approval from Imam Mohammad ibn Saud Islamic University.
This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  
The above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.

*/

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

//Monte Carlo Tree Search with UCT. The number of simulations (s) is the limit.
public class MCTSPlayer implements Player {

 private static final double C = 1.41; // exploration constant (about sqrt(2))

 private int simulations;
 private Random rand = new Random();

 public MCTSPlayer(int simulations) {
     this.simulations = simulations;
 }

 public int getSimulations() { return simulations; }

 public String getName() {
     return "MCTS(s=" + simulations + ")";
 }

 // one node of the search tree
 private static class Node {
     Board board;
     Node parent;
     int move;               // the column that led to this node
     int playerJustMoved;    // who made that move
     List<Node> children = new ArrayList<Node>();
     List<Integer> untried = new ArrayList<Integer>();
     int visits = 0;
     double wins = 0;        // wins from the view of playerJustMoved (draw = 0.5 )

     Node(Board board, Node parent, int move, int playerJustMoved) {
         this.board = board;
         this.parent = parent;
         this.move = move;
         this.playerJustMoved = playerJustMoved;
         if (!board.isGameOver()) {
             for (int c : board.getLegalMoves()) {
                 untried.add(c);
             }
         }
     }
 }

 public int chooseMove(Board board) {
     // opposite of the player who has to move now
	 int opponent;
	 if (board.getCurrentPlayer() == Board.YELLOW) {
	     opponent = Board.RED;
	 } else {
	     opponent = Board.YELLOW;
	 }
     Node root = new Node(board.copy(), null, -1, opponent);

     for (int i = 0; i < simulations; i++) {
         // 1. selection
         Node node = root;
         while (node.untried.isEmpty() && !node.children.isEmpty()) {
             node = bestUCTChild(node);
         }

         // 2. expansion
         if (!node.untried.isEmpty()) {
             int idx = rand.nextInt(node.untried.size());
             int col = node.untried.remove(idx);
             Board newBoard = node.board.copy();
             int mover = newBoard.getCurrentPlayer();
             newBoard.drop(col);
             Node child = new Node(newBoard, node, col, mover);
             node.children.add(child);
             node = child;
         }

         // 3. simulation (random playout)
         int winner = randomPlayout(node.board.copy());

         // 4. backpropagation
         while (node != null) {
             node.visits++;
             if (winner == node.playerJustMoved) {
                 node.wins += 1.0;
             } else if (winner == Board.EMPTY) {
                 node.wins += 0.5;
             }
             node = node.parent;
         }
     }

     // pick the child that was visited the most
     Node best = null;
     for (Node child : root.children) {
         if (best == null || child.visits > best.visits) {
             best = child;
         }
     }
     return best.move;
 }

 private Node bestUCTChild(Node node) {
     Node best = null;
     double bestValue = -1;
     for (Node child : node.children) {
         double winRate = child.wins / child.visits;
         double explore = C * Math.sqrt(Math.log(node.visits) / child.visits);
         double value = winRate + explore;
         if (value > bestValue) {
             bestValue = value;
             best = child;
         }
     }
     return best;
 }

 // play random moves until the game ends, returns the winner ( EMPTY = draw)
 private int randomPlayout(Board b) {
     while (!b.isGameOver()) {
         int[] moves = b.getLegalMoves();
         b.drop(moves[rand.nextInt(moves.length)]);
     }
     return b.getWinner();
 }
}

