package gui;

import ai.OthelloAI;
import de.lmu.bio.ifi.GameStatus;
import de.lmu.bio.ifi.Othello;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import szte.mi.Move;

import java.util.Random;


public class OthelloGUI extends Application {
    boolean PlayerOneTurn = true;
    Othello model;
    OthelloAI ai;
    Button[][] buttons = new Button[8][8];
    private Label statusLabel;
    private final static int SIZE = 8;
    private final static int BLACK = 1;
    private final static int WHITE = 2;

    public OthelloGUI() {
        this.model = new Othello();
        this.ai = new OthelloAI(model);
    }


    @Override
    public void start(Stage stage) throws Exception {
        BorderPane mainLayout = new BorderPane();
        GridPane layout = new GridPane();

        model = new Othello();
        ai = new OthelloAI(model);
        ai.init(WHITE,0L, new Random());

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Button b1 = new Button();
                b1.setPrefSize(50,50);
                layout.add(b1, i, j);

                buttons[i][j] = b1;

                int row = i;
                int col = j;

                b1.setOnAction((eventHandler) -> {
                    if (model.makeMove(PlayerOneTurn, col, row)) {

                        PlayerOneTurn = !PlayerOneTurn;

                        updateView();
                        checkGameStatus();
                        if(model.gameStatus() == GameStatus.RUNNING) {
                            Move prev = new Move(col, row);
                            Move aiMove = ai.nextMove(prev, 0L,0L);

                            if (aiMove != null) {
                                model.makeMove(PlayerOneTurn, aiMove.x, aiMove.y);
                                updateView();
                                PlayerOneTurn = !PlayerOneTurn;
                                checkGameStatus();

                            }
                        }

                    } else {
                        statusLabel.setText("Invalid move!");
                    }
                });
            }
        }

        buttons[3][3].setText("O");
        buttons[4][4].setText("O");
        buttons[4][3].setText("X");
        buttons[3][4].setText("X");


        Button b2 = new Button("Reset game");
        b2.setPrefSize(100,20);
        mainLayout.setBottom(new StackPane(b2));
        b2.setOnAction(e -> resetGame());

        mainLayout.setTop(new StackPane(new Label("Othello")));
        statusLabel = new Label("");
        VBox bottomBox = new VBox(5); // 5 = Abstand
        bottomBox.setAlignment(Pos.CENTER);
        bottomBox.getChildren().addAll(statusLabel, b2);
        mainLayout.setBottom(bottomBox);

        mainLayout.setCenter(layout);
        stage.setScene(new Scene(mainLayout, 320, 360));
        stage.show();
    }

    public void updateView() {
        int[][] board = model.getBoard();

        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {

                int value = board[y][x];
                Button button = buttons[y][x];

                if (value == BLACK) {
                    button.setText("X");
                } else if (value == WHITE){
                    button.setText("O");
                } else {
                    button.setText("");
                }
            }
        }
    }

    public void checkGameStatus() {
        GameStatus currentStatus = model.gameStatus();
        if (currentStatus == GameStatus.RUNNING) {

            if (PlayerOneTurn) {
                statusLabel.setText("YOUR turn!(X)");
            } else {
                statusLabel.setText("AI(O) is thinking...");
            }

        } else if (currentStatus == GameStatus.PLAYER_1_WON) {
            statusLabel.setText("YOU(X) WON!");
            disableButtons();

        } else if (currentStatus == GameStatus.PLAYER_2_WON) {
            statusLabel.setText("AI(O) WON!");
            disableButtons();

        } else if (currentStatus == GameStatus.DRAW) {
            statusLabel.setText("It's a DRAW!");
            disableButtons();
        }

    }

    public void resetGame() {
        model = new Othello();
        ai = new OthelloAI(model);

        for (Button[] button : buttons) {
            for (int j = 0; j < button.length; j++) {
                button[j].setText("");
                button[j].setDisable(false);
            }
        }

        PlayerOneTurn = true;
        statusLabel.setText("YOUR turn!(X)");
        updateView();
    }

    private void disableButtons() {
        for (Button[] button : buttons) {
            for (int j = 0; j < button.length; j++) {
                button[j].setDisable(true);
            }
        }
    }

}
