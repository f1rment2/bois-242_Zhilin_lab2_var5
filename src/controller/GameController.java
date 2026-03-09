package controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.input.MouseEvent;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.geometry.Point2D;

import model.GameModel;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.Timer;
import java.util.TimerTask;

public class GameController implements Initializable {

    @FXML
    private Pane gamePane;

    @FXML
    private Circle ball;

    @FXML
    private Label scoreLabel;

    @FXML
    private Label statusLabel;

    private GameModel model = new GameModel();

    private Timer timer;
    private int remainingSeconds = 60;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        // Привязка позиции шарика
        ball.centerXProperty().bind(model.ballXProperty());
        ball.centerYProperty().bind(model.ballYProperty());

        // Привязка счета
        scoreLabel.textProperty().bind(model.scoreProperty().asString("Score: %d"));

        // Привязка статуса с таймером
        statusLabel.textProperty().bind(
                Bindings.when(model.gameActiveProperty())
                        .then(Bindings.concat("Game running: ", model.timeProperty().asString("%d sec")))
                        .otherwise("Paused")
        );

        startGameLoop();
        startCountdown();

        // События мыши
        gamePane.setOnMouseMoved(this::handleMouseMove);
        gamePane.setOnMouseClicked(this::handleMouseClick);
    }

    private void startGameLoop() {
        timer = new Timer(true);
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                if (model.gameActiveProperty().get()) {
                    Platform.runLater(() -> model.moveBall(gamePane.getWidth(), gamePane.getHeight()));
                }
            }
        }, 0, 50);
    }

    private void startCountdown() {
        Timer countdownTimer = new Timer(true);
        model.setTime(remainingSeconds);

        countdownTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (remainingSeconds > 0) {
                    remainingSeconds--;
                    Platform.runLater(() -> model.setTime(remainingSeconds));
                } else {
                    Platform.runLater(() -> {
                        model.setGameActive(false);
                        statusLabel.textProperty().unbind();
                        statusLabel.setText("Игра окончена!");
                    });
                    countdownTimer.cancel();
                }
            }
        }, 1000, 1000);
    }

    private void handleMouseClick(MouseEvent event) {

        if (event.getClickCount() == 2) {
            // Пауза/возобновление только если игра ещё идёт
            if (model.getTime() > 0) {
                model.toggleGame();
            }
            return;
        }

        if (!model.gameActiveProperty().get()) return;

        double dx = event.getX() - ball.getCenterX();
        double dy = event.getY() - ball.getCenterY();
        double distance = Math.sqrt(dx*dx + dy*dy);

        if (distance <= ball.getRadius()) {
            model.addScore();
        }
    }

    private void handleMouseMove(MouseEvent event) {
        if (!model.gameActiveProperty().get()) return;
        model.runAwayFromMouse(new Point2D(event.getX(), event.getY()));
    }
}