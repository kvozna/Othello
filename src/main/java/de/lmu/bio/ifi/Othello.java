package de.lmu.bio.ifi;

import szte.mi.Move;

import java.util.ArrayList;
import java.util.List;

public class Othello implements Game {

    private static final int SIZE = 8;
    private static final int BLACK = 1;
    private static final int WHITE = 2;
    private static final int EMPTY = 0;
    private boolean playerOneturn = true;
    private final int[] dxArray = new int[] {1, 1, 1, 0, 0, -1, -1, -1};
    private final int[] dyArray = new int[] {-1, 0, 1, -1, 1, -1, 0, 1};
    private final int[][] board;
    private int blackStones = 0;
    private int whiteStones = 0;

    //int array -> bite array
    //bits board
    //2mit der score-matrix
    //monte calro
    //mini max alpha beta (2zuerst scoring function optimieren)

    public Othello() {
        board = new int[SIZE][SIZE];

        board[3][3] = WHITE;
        board[4][4] = WHITE;
        board[4][3] = BLACK;
        board[3][4] = BLACK;
    }

    public int[][] getBoard () {
        return board;
    }


    @Override
    public boolean makeMove(boolean playerOne, int x, int y) {
        boolean validMove = false;

        if (playerOneturn != playerOne) {
            System.out.println("It's not your turn!");
            return false;
        }

        if (getPossibleMoves(playerOne).isEmpty()) {
            System.out.println("You have to pass!");
            playerOneturn = !playerOneturn;
            return false;
        }


        if (!isInBounds(x, y)) {
            System.out.println("(" + x + "," + y + ")" + " are invalid coordinates!");
            return false;

        } else if (board[y][x] != EMPTY) {
            System.out.println("(" + x + "," + y + ")" + " field is occupied!");
            return false;
        }

        if (playerOne) {
            for (int i = 0; i < dxArray.length; i++) {
                if (checkDirection(x, y, dxArray[i], dyArray[i], BLACK, WHITE)) {
                    flipDirection(x, y, dxArray[i], dyArray[i], BLACK, WHITE);
                    validMove = true;
                }
            }
            if (validMove) {
                this.board[y][x] = BLACK;
                blackStones += 1;
                System.out.println("Player One (X) took a position " + "(" + x + "," + y + ")");
            }

        } else {
            for (int i = 0; i < dxArray.length; i++) {
                if (checkDirection(x, y, dxArray[i], dyArray[i], WHITE, BLACK)) {
                    flipDirection(x, y, dxArray[i], dyArray[i], WHITE, BLACK);

                    validMove = true;
                }
            }

            if (validMove) {
                this.board[y][x] = WHITE;
                whiteStones += 1;
                System.out.println("Player Two (O) took a position " + "(" + x + "," + y + ")");
            }

        }


        if (validMove) {
            playerOneturn = !playerOneturn;
            return true;
        } else {
            System.out.println("Invalid move!");
            return false;
        }

    }

    public boolean checkDirection(int x, int y, int dx, int dy, int ownColour, int enemyColour) {
        int nx = x + dx;
        int ny = y + dy;

        if (!isInBounds(nx, ny) || (board[ny][nx] != enemyColour)) {
            return false;
        }

        while (true) {
            nx += dx;
            ny += dy;

            if (!isInBounds(nx, ny) || board[ny][nx] == EMPTY) {
                return false;
            }

            if (board[ny][nx] == ownColour) {
                return true;
            }

        }

    }

    public boolean isInBounds(int x, int y) {
        return x < SIZE && x >= 0 && y < SIZE && y >= 0;
    }

    public void flipDirection(int x, int y, int dx, int dy, int ownColour, int enemyColour) {
        int nx = x + dx;
        int ny = y + dy;

       while (isInBounds(nx, ny) && board[ny][nx] == enemyColour) {
           board[ny][nx] = ownColour;
           nx += dx;
           ny += dy;

           if (!isInBounds(nx, ny) || board[ny][nx] == ownColour || board[ny][nx] == EMPTY) {
               break;
           }
       }
    }

    @Override
    public GameStatus gameStatus() {

        List<Move> blackMoves = getPossibleMoves(true);
        List<Move> whiteMoves = getPossibleMoves(false);

        boolean blackCanMove = (blackMoves != null && !blackMoves.isEmpty());
        boolean whiteCanMove = (whiteMoves != null && !whiteMoves.isEmpty());

        if (!blackCanMove && !whiteCanMove) {
            if (whiteStones == blackStones) {
                return GameStatus.DRAW;
            } else if (whiteStones > blackStones) {
                return GameStatus.PLAYER_2_WON;
            } else {
                return GameStatus.PLAYER_1_WON;
            }
        }
        return GameStatus.RUNNING;
    }

    @Override
    public List<Move> getPossibleMoves(boolean playerOne) {
        List<Move> possibleMovesList = new ArrayList<>();
        int ownColour = playerOne ? BLACK : WHITE;
        int enemyColour = playerOne ? WHITE : BLACK;

        if (playerOne != playerOneturn) {
            return null;
        }

        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                if (board[y][x] == EMPTY) {
                    for (int i = 0; i < dxArray.length; i++) {
                        if (checkDirection(x, y, dxArray[i], dyArray[i], ownColour, enemyColour)) {
                            possibleMovesList.add(new Move(x, y));
                            break;
                        }
                    }
                }
            }

        }
        if (possibleMovesList.isEmpty()) {
            System.out.println("No possible moves for " + (playerOne ? "X" : "O"));
        } else {
            System.out.print("Possible moves for " + (playerOne ? "X" : "O"));
            for (Move m : possibleMovesList) {
                System.out.print(" (" + m.x + "/" + m.y + ")");
            }
            System.out.println();
        }

        return possibleMovesList;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                char symbol;
                if (board[y][x] == BLACK) {
                    symbol = 'X';
                } else if (board[y][x] == WHITE) {
                    symbol = 'O';
                } else {
                    symbol = '.';
                }
                sb.append(symbol);

                if (x < SIZE - 1) {
                    sb.append(" ");
                }
            }

            sb.append("\n");
        }
        return sb.toString();
    }

}
