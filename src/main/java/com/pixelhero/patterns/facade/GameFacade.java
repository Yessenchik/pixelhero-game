package com.pixelhero.patterns.facade;

import com.pixelhero.core.Game;
import com.pixelhero.core.GameConfig;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.stage.Stage;

public class GameFacade {

    private final Stage stage;
    private final GameConfig config = GameConfig.get();

    private Scene scene;
    private Canvas canvas;
    private Game game;

    public GameFacade(Stage stage) {
        this.stage = stage;
    }

    public void initWindow() {
        canvas = new Canvas(config.W, config.H);
        Group root = new Group(canvas);
        scene = new Scene(root);

        stage.setTitle("Pixel Hero");
        stage.setScene(scene);
        stage.show();

        root.requestFocus();
    }

    public void startNewGame() {
        if (game != null) {
            game.stopLoop();
        }

        game = new Game(canvas);
        game.attachInput(scene);
        game.startLoop();
    }

    public void restartGame() {
        if (game == null) {
            startNewGame();
            return;
        }

        if (game.canReset()) {
            game.resetState();
        } else {
            startNewGame();
        }
    }

    public void shutdown() {
        if (game != null) {
            game.stopLoop();
        }
        stage.close();
    }

    public Game getGame() {
        return game;
    }
}