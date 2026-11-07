package br.com.gestor;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) {
        Label message = new Label("Bem vindo ao Gestor!");

        StackPane root = new StackPane(message);

        Scene scene = new Scene(root, 1000, 650);

        stage.setTitle("Gestor | Gestão de Investimentos");
        stage.setScene(scene);
        stage.setMinWidth(800);
        stage.setMaxWidth(550);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
