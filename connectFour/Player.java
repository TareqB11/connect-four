package connectFour;

/*
Copyright (CC) [YEAR] 
This software was developed as part of a project for CS1360 course at Imam Mohammad ibn Saud Islamic University.

Permission is granted to use, copy, and modify this software for educational and non-commercial research purposes only, provided that proper attribution is given to the authors and the university.
Commercial use, sublicensing, or redistribution for profit is prohibited without prior written approval from Imam Mohammad ibn Saud Islamic University.
This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  
The above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.

*/

//Anything that can pick a move (AI or human).
public interface Player {
 // returns the column (0-6) to play
 int chooseMove(Board board);

 String getName();
}
