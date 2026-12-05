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

//The human types a column number 1-7.
public class HumanPlayer implements Player {

 private Scanner in;

 public HumanPlayer(Scanner in) {
     this.in = in;
 }

 public String getName() {
     return "Human";
 }

 public int chooseMove(Board board) {
     while (true) {
         System.out.print("Your move (column 1-7): ");
         String line = in.nextLine().trim();
         try {
             int col = Integer.parseInt(line) - 1;
             if (board.isLegal(col)) {
                 return col;
             }
             System.out.println("That column is full or not valid, try again.");
         } catch (NumberFormatException e) {
             System.out.println("Please type a number between 1 and 7.");
         }
     }
 }
}

