package de.lmu.bio.ifi;

public class RUNNER {
    public static void main(String[] args) {
        Othello othello1 = new Othello();
        othello1.makeMove(true, 1,0);
        System.out.println(othello1);

        othello1.makeMove(false, 5,3);
        System.out.println(othello1);

        othello1.makeMove(false, 4,5);
        System.out.println(othello1);
    }
}
