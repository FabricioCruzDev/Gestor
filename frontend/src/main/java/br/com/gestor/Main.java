package br.com.gestor;

import br.com.gestor.service.ApiClient;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import br.com.gestor.service.ApiClient;

public class Main extends Application {

    @Override
    public void start(Stage stage) {

        ApiClient apiClient = new ApiClient();

        Label message = new Label("Bem vindo ao Gestor!");

        Label connectionStatus = new Label("Backend: não verificado");

        Button checkConnection = new Button("Verificar conexão");

        checkConnection.setOnAction( event -> {

            connectionStatus.setText("Verificando conexão...");
            checkConnection.setDisable(true);

            apiClient.healthCheck().whenComplete((body, error) -> {
                Platform.runLater(() -> {
                    checkConnection.setDisable(false);
                    if (error != null) {

                        Throwable cause = error.getCause() != null
                                ? error.getCause()
                                : error;

                        connectionStatus.setText(
                                "Falha na conexão: " + cause.getMessage()
                        );
                    } else {
                        connectionStatus.setText(
                                "Backend conectado! Resposta: " + body
                        );
                    }
                });
            });
        });

        VBox root = new VBox(
                15,
                message,
                connectionStatus,
                checkConnection
        );

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));

        Scene scene = new Scene(root, 1000, 650);

        stage.setTitle("Gestor | Gestão de Investimentos");
        stage.setScene(scene);
        stage.setMinWidth(800);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
