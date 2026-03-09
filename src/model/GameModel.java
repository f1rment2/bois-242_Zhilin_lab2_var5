package model;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Point2D;

public class GameModel {

    private BooleanProperty gameActive = new SimpleBooleanProperty(true);
    private IntegerProperty score = new SimpleIntegerProperty(0);
    private IntegerProperty time = new SimpleIntegerProperty(60);

    private DoubleProperty ballX = new SimpleDoubleProperty(100);
    private DoubleProperty ballY = new SimpleDoubleProperty(100);

    private double dx = 3; // скорость по X
    private double dy = 3; // скорость по Y

    public GameModel() { }

    // Свойства
    public BooleanProperty gameActiveProperty() { return gameActive; }
    public IntegerProperty scoreProperty() { return score; }
    public IntegerProperty timeProperty() { return time; }
    public DoubleProperty ballXProperty() { return ballX; }
    public DoubleProperty ballYProperty() { return ballY; }

    // Методы управления
    public void setGameActive(boolean active) { gameActive.set(active); }
    public void toggleGame() { gameActive.set(!gameActive.get()); }

    public void setTime(int t) { time.set(t); }
    public int getTime() { return time.get(); }

    public void addScore() {
        score.set(score.get() + 1);
    }

    // Плавное движение шарика с проверкой границ
    public void moveBall(double paneWidth, double paneHeight) {
        double newX = ballX.get() + dx;
        double newY = ballY.get() + dy;

        // Проверка границ и отражение
        if (newX < 10) {
            newX = 10;
            dx = -dx;
        } else if (newX > paneWidth - 10) {
            newX = paneWidth - 10;
            dx = -dx;
        }

        if (newY < 10) {
            newY = 10;
            dy = -dy;
        } else if (newY > paneHeight - 10) {
            newY = paneHeight - 10;
            dy = -dy;
        }

        ballX.set(newX);
        ballY.set(newY);
    }

    // Шарик убегает от мыши
    public void runAwayFromMouse(Point2D mouse) {
        double dxMouse = ballX.get() - mouse.getX();
        double dyMouse = ballY.get() - mouse.getY();
        double distance = Math.sqrt(dxMouse*dxMouse + dyMouse*dyMouse);

        if (distance < 50) {
            ballX.set(ballX.get() + dxMouse/2);
            ballY.set(ballY.get() + dyMouse/2);
        }
    }
}
