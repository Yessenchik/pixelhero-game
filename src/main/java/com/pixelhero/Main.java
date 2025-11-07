package com.pixelhero;

import com.pixelhero.core.Game;
import com.pixelhero.core.GameConfig;
import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) {
        GameConfig C = GameConfig.get();

        Canvas canvas = new Canvas(C.W, C.H);
        Scene scene = new Scene(new Group(canvas));

        Game game = new Game(canvas);

        stage.setScene(scene);
        stage.setTitle("Pixel Hero");
        stage.show();
        scene.getRoot().requestFocus();

        game.attachInput(scene);
        game.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}