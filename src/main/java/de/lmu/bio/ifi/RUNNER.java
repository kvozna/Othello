package de.lmu.bio.ifi;

public class RUNNER {
    public static void main(String[] args) {
        Othello othello1 = new Othello();

        othello1.getPossibleMoves(true);
        othello1.makeMove(true, 5,4);
        System.out.println(othello1.getPossibleMoves(false));
        othello1.makeMove(false, 5,3);
        othello1.getPossibleMoves(true);
        othello1.makeMove(true, 4,2);
        othello1.getPossibleMoves(false);
        othello1.makeMove(false, 5,5);
        othello1.getPossibleMoves(true);
        othello1.makeMove(true, 2,4);
        othello1.getPossibleMoves(false);
        othello1.makeMove(false, 2,3);
        othello1.getPossibleMoves(true);
        othello1.makeMove(true, 1,2);
        System.out.println(othello1);
    }
}
