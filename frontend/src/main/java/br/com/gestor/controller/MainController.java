package br.com.gestor.controller;

import br.com.gestor.service.ApiClient;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.animation.Timeline;
import javafx.util.Duration;

public class MainController {

        private final ApiClient apiClient;

        private final Label connectionStatus;
        private final Label statusIndicator;
        private final Button btnCheckConnection;

        private Timeline connectionMonitoring;
        private boolean checkingConnection = false;

        public MainController() {

            this.apiClient = new ApiClient();
            this.connectionStatus = new Label("Backend: não verificado");
            this.statusIndicator = new Label("\uD83D\uDFE2");
            this.btnCheckConnection = new Button("Verificar conexão");

            eventsConfig();
        }

        private void eventsConfig() {

            btnCheckConnection.setOnAction(event -> checkConnection());
        }

        private void checkConnection() {
            if (checkingConnection) {
                return;
            }

            checkingConnection = true;

            updateStatus(
                    "Verificando conexão...",
                    "#131314"
            );

            btnCheckConnection.setDisable(true);

            apiClient.healthCheck().whenComplete((body, error) -> {
                Platform.runLater(() -> {
                    checkingConnection = false;
                    btnCheckConnection.setDisable(false);
                    if (error != null) {

                        updateStatus(
                                "Backend indisponível",
                                "#D91F06"
                        );
                    } else {
                        updateStatus(
                                "Backend conectado",
                                "#13801E"
                        );
                    }
                });
            });
        }

        private void updateStatus(String message, String color) {
            connectionStatus.setText(message);
            connectionStatus.setStyle(
                    "-fx-text-fill: " + color + "; -fx-font-size: 14px; -fx-font-weight: bold;"
            );
            statusIndicator.setStyle(
                    "-fx-text-fill: " + color + "; -fx-font-size: 14px;"
            );
        }

        public BorderPane createScene() {

            Label message = new Label("Bem-vindo ao Gestor!");

            VBox content = new VBox(
                    15,
                    message,
                    btnCheckConnection
            );

            content.setAlignment(Pos.CENTER);
            content.setPadding(new Insets(20));

            HBox statusBar = new HBox(
                    8,
                    statusIndicator,
                    connectionStatus
            );

            statusBar.setAlignment(Pos.CENTER_LEFT);
            statusBar.setPadding(new Insets(8, 15, 8, 15));
            statusBar.setStyle("-fx-background-color: #eeeeee;");

            BorderPane root = new BorderPane();

            root.setCenter(content);
            root.setBottom(statusBar);

            checkConnection();

            connectionMonitoring = new Timeline(
                    new KeyFrame(
                            Duration.seconds(30),
                            event -> checkConnection()
                    )
            );

            connectionMonitoring.setCycleCount(Animation.INDEFINITE);
            connectionMonitoring.play();

            return root;
        }

        public void stopConnectionMonitoring(){
            if (connectionMonitoring != null) {
                connectionMonitoring.stop();
            }
        }
}
