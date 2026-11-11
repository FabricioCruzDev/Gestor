package br.com.gestor;

import br.com.gestor.controller.MainController;
import br.com.gestor.service.ApiClient;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class Main extends Application {

    @Override
    public void start(Stage stage) {

        MainController controller = new MainController();

        Scene scene = new Scene(
                controller.createScene(),
                1000,
                650
        );

        stage.setTitle("Gestor | Gestão de Investimentos");
        stage.setScene(scene);
        stage.setMinWidth(800);

        stage.setOnCloseRequest(event ->
                controller.stopConnectionMonitoring());

        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
