package ai;

import de.lmu.bio.ifi.Othello;
import szte.mi.Move;
import szte.mi.Player;

import java.util.List;
import java.util.Random;

public class OthelloAI implements Player {

    private Othello model;
    private boolean isFirstPlayer;
    private long timeRemaining;
    private Random random = new Random();

    public OthelloAI(Othello model) {
        this.model = model;
    }

    @Override
    public void init(int order, long t, Random rnd) {
        this.isFirstPlayer = (order == 0);
        this.timeRemaining = t;
        this.random = rnd;
    }

    @Override
    public Move nextMove(Move prevMove, long tOpponent, long t) {
        if (prevMove != null) {
            model.makeMove(!isFirstPlayer, prevMove.x, prevMove.y);
        }

        List<Move> moves = model.getPossibleMoves(isFirstPlayer);

        if (moves == null || moves.isEmpty()) {
            System.out.println("No possible moves!");
            return null;
        }

        Move rnd = moves.get(random.nextInt(moves.size()));

        return rnd;
    }
}
