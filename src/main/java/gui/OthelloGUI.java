package gui;

import ai.OthelloAI;
import de.lmu.bio.ifi.GameStatus;
import de.lmu.bio.ifi.Othello;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import szte.mi.Move;

import java.util.List;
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
    private final static double TITLE_SIZE = 60;

    public OthelloGUI() {
        this.model = new Othello();
        this.ai = new OthelloAI();
        ai.setModel(model);
        ai.init(1, 0L, new Random());

    }


    @Override
    public void start(Stage stage) throws Exception {
        BorderPane mainLayout = new BorderPane();
        StackPane gameStack = new StackPane();
        Canvas starCanvas = new Canvas(SIZE * TITLE_SIZE, SIZE * TITLE_SIZE);
        drawStarryBackground(starCanvas);
        GridPane layout = new GridPane();
        layout.setAlignment(Pos.CENTER);

        model = new Othello();
        ai = new OthelloAI();
        ai.setModel(model);
        ai.init(WHITE,0L, new Random());

        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                Button b1 = new Button();
                b1.setPrefSize(TITLE_SIZE,TITLE_SIZE);
                b1.setStyle("-fx-background-color: transparent; -fx-border-color: #444444; -fx-border-width: 0.5px;");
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
                                PlayerOneTurn = !PlayerOneTurn;
                                updateView();
                                checkGameStatus();

                            }
                        }

                    } else {
                        statusLabel.setText("Invalid move!");
                        statusLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: white; -fx-font-weight: bold;");
                    }
                });
            }
        }

        buttons[3][3].setGraphic(createMoon(Color.WHITE, Color.LIGHTGRAY));
        buttons[4][4].setGraphic(createMoon(Color.WHITE, Color.LIGHTGRAY));
        buttons[4][3].setGraphic(createMoon(Color.DARKSLATEBLUE, Color.BLACK));
        buttons[3][4].setGraphic(createMoon(Color.DARKSLATEBLUE, Color.BLACK));
        if (PlayerOneTurn) {
            buttons[5][4].setGraphic(createHologram());
            buttons[4][5].setGraphic(createHologram());
            buttons[2][3].setGraphic(createHologram());
            buttons[3][2].setGraphic(createHologram());
        } else {
            buttons[5][4].setGraphic(createHologram());
            buttons[4][5].setGraphic(createHologram());
            buttons[2][3].setGraphic(createHologram());
            buttons[3][2].setGraphic(createHologram());
        }

        Button b2 = new Button("Reset game");
        b2.setPrefSize(120,30);
        b2.setStyle("-fx-font-size: 16px; -fx-text-fill: black; -fx-font-weight: bold;");
        b2.setOnAction(e -> resetGame());

        Label titleLabel = new Label("Othello");
        titleLabel.setStyle("-fx-font-size: 40px; -fx-text-fill: white; -fx-font-weight: bold;");
        StackPane topPane = new StackPane(titleLabel);
        topPane.setPrefHeight(40);
        topPane.setStyle("-fx-background-color: #111;");
        mainLayout.setTop(topPane);

        statusLabel = new Label("");
        statusLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

        VBox bottomBox = new VBox(10); // 5 = Abstand
        bottomBox.setAlignment(Pos.CENTER);
        bottomBox.getChildren().addAll(statusLabel, b2);
        bottomBox.setStyle("-fx-background-color: #111; -fx-padding: 10px;");
        mainLayout.setBottom(bottomBox);

        gameStack.getChildren().addAll(starCanvas, layout);
        mainLayout.setCenter(gameStack);

        mainLayout.setStyle("-fx-background-color: black;");

        Scene scene = new Scene(mainLayout, SIZE * TITLE_SIZE + 40, SIZE * TITLE_SIZE + 150);
        stage.setTitle("Othello Moon Edition");
        stage.setScene(scene);
        stage.show();
        stage.show();
    }

    public void updateView() {
        int[][] board = model.getBoard();

        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {

                int value = board[y][x];
                Button button = buttons[y][x];

                if (value == BLACK) {
                    button.setGraphic(createMoon(Color.DARKSLATEBLUE, Color.BLACK));
                } else if (value == WHITE){
                    button.setGraphic(createMoon(Color.WHITE, Color.LIGHTGRAY));
                } else {
                    button.setGraphic(null);
                }
            }
        }

        if (PlayerOneTurn) {
            List<Move> possibleMoves = model.getPossibleMoves(true);

            if (possibleMoves != null) {
                for (Move m : possibleMoves) {

                    if (m.x >= 0 && m.x < SIZE && m.y >= 0 && m.y < SIZE) {
                        Button targetButton = buttons[m.y][m.x];
                        targetButton.setGraphic(createHologram());
                    }

                }
            }
        }

    }

    private Circle createMoon(Color lightColor, Color darkColor) {
        double radius = (TITLE_SIZE / 2) - 8; //a bit smaller than backround field
        Circle moon = new Circle(radius);

        //3D Effekt: Licht kommt von oben links
        RadialGradient gradient = new RadialGradient(
                135,      //focusAngle (Lichtwinkel)
                0.5,      //focusDistance
                0.3, 0.3, //centerX, centerY
                0.8,      //radius
                true,     //proportional
                CycleMethod.NO_CYCLE,
                new Stop(0, lightColor),
                new Stop(1, darkColor)
        );

        moon.setFill(gradient);

        //Shadow behind the moon
        moon.setEffect(new DropShadow(5, Color.BLACK));

        return moon;
    }

    private void drawStarryBackground(Canvas canvas) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        Random rand = new Random();
        int starCount = 200; //Number of stars

        for (int i = 0; i < starCount; i++) {
            double x = rand.nextDouble() * canvas.getWidth();
            double y = rand.nextDouble() * canvas.getHeight();
            double size = rand.nextDouble() * 2 + 0.5; //Size between 0,5 and 2,5 pixels

            //Random colour
            if (rand.nextBoolean()) {
                gc.setFill(Color.WHITE);
            } else if (rand.nextBoolean()) {
                gc.setFill(Color.LIGHTBLUE);
            } else {
                gc.setFill(Color.LIGHTYELLOW);
            }

            gc.fillOval(x, y, size, size);
        }
    }

    public void checkGameStatus() {
        GameStatus currentStatus = model.gameStatus();
        if (currentStatus == GameStatus.RUNNING) {

            /*if (PlayerOneTurn) {
                statusLabel.setText("YOUR turn!(X)");
            } else {
                statusLabel.setText("AI(O) is thinking...");
            }*/

        } else if (currentStatus == GameStatus.PLAYER_1_WON) {
            statusLabel.setText("YOU(X) WON!");
            statusLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");
            disableButtons();

        } else if (currentStatus == GameStatus.PLAYER_2_WON) {
            statusLabel.setText("AI(O) WON!");
            statusLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");
            disableButtons();

        } else if (currentStatus == GameStatus.DRAW) {
            statusLabel.setText("It's a DRAW!");
            statusLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");
            disableButtons();
        }

    }


    public void resetGame() {
        model = new Othello();
        ai = new OthelloAI();
        ai.setModel(model);
        ai.init(1, 0L, new Random());


        for (Button[] button : buttons) {
            for (int j = 0; j < button.length; j++) {
                button[j].setGraphic(null);
                button[j].setText("");
                button[j].setDisable(false);
            }
        }

        PlayerOneTurn = true;
        statusLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: white; -fx-font-weight: bold;");;
        updateView();
    }

    private void disableButtons() {
        for (Button[] button : buttons) {
            for (int j = 0; j < button.length; j++) {
                button[j].setDisable(true);
                button[j].setOpacity(1.0);
            }
        }
    }

    private Circle createHologram() {
        double radius = (TITLE_SIZE / 2) - 12; //Smaller than the moons
        Circle hologram = new Circle(radius);

        hologram.setFill(Color.rgb(0, 255, 255, 0.2));
        hologram.setStroke(Color.CYAN);
        hologram.setStrokeWidth(1);

        DropShadow glow = new DropShadow();
        glow.setColor(Color.CYAN);
        glow.setRadius(10);
        glow.setSpread(0.5);
        hologram.setEffect(glow);

        hologram.setMouseTransparent(true);

        return hologram;
    }

}
