package connectFour;

/*
Copyright (CC) [YEAR] 
This software was developed as part of a project for CS1360 course at Imam Mohammad ibn Saud Islamic University.

Permission is granted to use, copy, and modify this software for educational and non-commercial research purposes only, provided that proper attribution is given to the authors and the university.
Commercial use, sublicensing, or redistribution for profit is prohibited without prior written approval from Imam Mohammad ibn Saud Islamic University.
This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  
The above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.

*/

import java.util.Scanner;



public class Main {

 static Scanner in = new Scanner(System.in);

 public static void main(String[] args) {
     while (true) {
         System.out.println();
         System.out.println("=================================");
         System.out.println("        CONNECT FOUR w (AI)       ");
         System.out.println("=================================");
         System.out.println("1. Human vs AI");
         System.out.println("2. AI vs AI (choose the settings)");
         System.out.println("3. Run all experiments (Task 3)");
         System.out.println("0. Exit");
         System.out.print("Choose: ");

         String choice = in.nextLine().trim();

         if (choice.equals("1")) {
             humanVsAI();
         } else if (choice.equals("2")) {
             aiVsAI();
         } else if (choice.equals("3")) {
            // System.out.println("This can take a while (the depth 10 games are slow). Please wait...");
             new Experiments().runAll();
         } else if (choice.equals("0")) {
             System.out.println("Bye!");
             break;
         } else {
             System.out.println("Wrong choice, try again.");
         }
     }
 }

 // human vs ai
 static void humanVsAI() {
     Player ai = askForAI("the AI");

     System.out.print("Do you want to play Yellow (goes first) or Red? (y/r): ");
     String side = in.nextLine().trim().toLowerCase();

     Player human = new HumanPlayer(in);
     Game game = new Game();
     if (side.startsWith("r")) {
         System.out.println("You are Red (R).");
         game.play(ai, human, true);
     } else {
         System.out.println("You are Yellow (Y).");
         game.play(human, ai, true);
     }
 }

 // ai vs ai 
 static void aiVsAI() {
     System.out.println("--- Yellow player ---");
     Player yellow = askForAI("Yellow");
     System.out.println("--- Red player ---");
     Player red = askForAI("Red");

     Game game = new Game();
     game.play(yellow, red, true);
 }

 // asks which algorithm and which k / s to use
 static Player askForAI(String who) {
     System.out.println("Pick the algorithm for " + who + ":");
     System.out.println("  1. Alpha-Beta (depth limited)");
     System.out.println("  2. MCTS");
     System.out.print("Choose: ");
     String algo = in.nextLine().trim();

     if (algo.equals("2")) {
         int s = askNumber("Number of simulations (100, 1000 or 2000): ", 1, 1000000, 1000);
         return new MCTSPlayer(s);
     } else {
         int k = askNumber("Search depth k (2, 6 or 10): ", 1, 20, 6);
         return new AlphaBetaPlayer(k);
     }
 }

 static int askNumber(String message, int min, int max, int defaultValue) {
     System.out.print(message);
     String line = in.nextLine().trim();
     try {
         int n = Integer.parseInt(line);
         if (n >= min && n <= max) return n;
     } catch (NumberFormatException e) {
         // ignore we use the default 
     }
     System.out.println("Not valid, using " + defaultValue);
     return defaultValue;
 }
}
