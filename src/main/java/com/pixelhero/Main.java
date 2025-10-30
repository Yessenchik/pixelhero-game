package com.pixelhero;

import com.pixelhero.core.Game;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) {
        Canvas canvas = new Canvas(960, 540);
        Game game = new Game(canvas);

        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root);
        stage.setTitle("Pixel Hero");
        stage.setScene(scene);
        stage.show();

        game.attachInput(scene);
        game.attachRestart(scene);
        game.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}