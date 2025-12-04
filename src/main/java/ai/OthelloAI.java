package ai;

import de.lmu.bio.ifi.GameStatus;
import de.lmu.bio.ifi.Othello;
import szte.mi.Move;
import szte.mi.Player;
import java.util.List;
import java.util.Random;


public class OthelloAI implements Player {

    private static final int BLACK = 1;
    private static final int WHITE = 2;
    private static final int SIZE = 8;
    private Othello model;
    private boolean isFirstPlayer;
    private long timeRemaining;
    private Random random = new Random();
    private boolean isGameStart = true;

    private static final int[][] SCORE_MATRIX = {
            {120, -20, 20, 5, 5, 20, -20, 120},
            {-20, -40, -5, -5, -5, -5, -40, -20},
            {20, -5, 15, 3, 3, 15, -5, 20},
            {5, -5, 3, 3, 3, 3, -5, 5},
            {5, -5, 3, 3, 3, 3, -5, 5},
            {20, -5, 15, 3, 3, 15, -5, 20},
            {-20, -40, -5, -5, -5, -5, -40, -20},
            {120, -20, 20, 5, 5, 20, -20, 120}
    };

    public OthelloAI() {
    }

    public void setModel(Othello model) {
        this.model = model;
    }


    @Override
    public void init(int order, long t, Random rnd) {
        this.isFirstPlayer = (order == 0);
        this.timeRemaining = t;
        this.random = rnd;
        this.model = new Othello();
        this.isGameStart = true;
    }

    @Override
    public Move nextMove(Move prevMove, long tOpponent, long t) {
        if (prevMove != null) {
            boolean isPass = (prevMove.x == -1 && prevMove.y == -1);

            if (isPass) {
                model.switchTurn();
            } else {
                model.newMakeMove(!isFirstPlayer, prevMove.x, prevMove.y);
            }
            isGameStart = false;
        } else {
            if (isFirstPlayer && isGameStart) {
                isGameStart = false;
            } else {
                model.switchTurn();
            }
        }

        model.setTurn(isFirstPlayer);

        List<Move> moves = model.getPossibleMoves(isFirstPlayer);

        if (moves == null || moves.isEmpty()) {
            System.out.println("No possible moves!");
            return null;
        }

        int depth = 5;

        Move bestMove = findBestMove(depth);

        if (bestMove == null && !moves.isEmpty()) {
            bestMove = moves.get(0);
        }

        if (bestMove != null) {
            model.newMakeMove(isFirstPlayer, bestMove.x, bestMove.y);
        }

        return bestMove;
        /*for (Move move : moves) {
            int[][] internBoard = copyBoard(model.getBoard());
            Othello internModel = new Othello(internBoard);

            internModel.makeMove(isFirstPlayer, move.x, move.y);
        }
        Move rnd = moves.get(random.nextInt(moves.size()));
        return rnd;*/
    }

    public Move findBestMove(int depth) {
        List<Move> moves = model.getPossibleMoves(isFirstPlayer);

        if (moves == null || moves.isEmpty()) {
            System.out.println("No possible moves!");
            return null;
        }

        int bestScore = Integer.MIN_VALUE;
        Move bestMove = moves.get(0);

        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;

        for (Move move : moves) {
            Othello internModel = new Othello(copyBoard(model.getBoard()));
            internModel.setTurn(isFirstPlayer);
            internModel.newMakeMove(isFirstPlayer, move.x, move.y);

            int newScore = MiniMax(internModel, depth - 1, alpha, beta, false);
            if (newScore > bestScore) {
                bestScore = newScore;
                bestMove = move;
            }

            alpha = Math.max(alpha, bestScore);
        }

        return bestMove;
    }

    public int MiniMax(Othello model, int depth, int alpha, int beta, boolean isMaximizingPlayer) {
        if (depth == 0) {
            return evaluateBoard(model, isFirstPlayer);
        }

        GameStatus currentStatus = model.gameStatus();
        if (currentStatus == GameStatus.PLAYER_1_WON) {
            return isFirstPlayer ? 1000000 : -1000000;
        } else if (currentStatus == GameStatus.PLAYER_2_WON) {
            return isFirstPlayer ? -1000000 : 1000000;
        } else if (currentStatus == GameStatus.DRAW) {
            return 0;
        }

        boolean currentPlayerParams = (isMaximizingPlayer == isFirstPlayer);
        List<Move> moves = model.getPossibleMoves(currentPlayerParams);

        if (moves == null || moves.isEmpty()) {
            return MiniMax(model, depth - 1, alpha, beta, !isMaximizingPlayer);
        }


        if (isMaximizingPlayer) {
            int maxEval = Integer.MIN_VALUE;

            for (Move move : moves) {
                Othello newModel = new Othello(copyBoard(model.getBoard()));
                newModel.setTurn(currentPlayerParams);
                newModel.newMakeMove(currentPlayerParams, move.x, move.y);
                int eval = MiniMax(newModel, depth - 1, alpha, beta, false);

                maxEval = Math.max(eval, maxEval);
                alpha = Math.max(alpha, eval);

                if (beta <= alpha) {
                    break;
                }
            }

            return maxEval;

        } else {

            int minEval = Integer.MAX_VALUE;

            for (Move move : moves) {
                Othello newModel = new Othello(copyBoard(model.getBoard()));
                newModel.setTurn(currentPlayerParams);
                newModel.newMakeMove(currentPlayerParams, move.x, move.y);
                int eval = MiniMax(newModel, depth - 1, alpha, beta,true);

                minEval = Math.min(eval, minEval);
                beta = Math.min(beta, eval);

                if (beta <= alpha) {
                    break;
                }
            }

            return minEval;

        }
    }

    public int[][] copyBoard(int[][] board) {
        int[][] copiedBoard = new int[SIZE][SIZE];

        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                copiedBoard[y][x] = board[y][x];
            }
        }
        return copiedBoard;
    }

    int evaluateBoard(Othello position, boolean playerOne) {
        int ownColour = playerOne ? BLACK : WHITE;
        int enemyColour = playerOne ? WHITE : BLACK;

        int score = 0;

        int[][] board = position.getBoard();
        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 8; x++) {
                if (board[y][x] == ownColour) {
                    score += SCORE_MATRIX[y][x];
                } else if (board[y][x] == enemyColour) {
                    score -= SCORE_MATRIX[y][x];
                }
            }
        }
        
        return score;
    }

}
