package br.com.gestor.controller;

import br.com.gestor.service.ApiClient;
import br.com.gestor.model.Asset;
import br.com.gestor.view.AssetForm;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.stage.Window;

import java.security.cert.TrustAnchor;
import java.util.List;


public class MainController {


//      Declaração
        private final ApiClient apiClient;

        private final Label connectionStatus;
        private final Label statusIndicator;
        private final Label assetsStatus;

        private final Button btnCheckConnection;
        private final Button btnRefreshAssets;
        private final Button btnNewAsset;
        private final Button btnEditAsset;
        private final Button btnDeleteAsset;

        private final TableView<Asset> assetsTable;
        private final ObservableList<Asset> assetsData;

        private Timeline connectionMonitoring;
        private boolean checkingConnection = false;
        private boolean loadingAssets = false;

        public MainController() {

            this.apiClient = new ApiClient();
            this.connectionStatus = new Label("Backend: não verificado");
            this.statusIndicator = new Label("\uD83D\uDFE2");
            this.btnCheckConnection = new Button("Verificar conexão");
            this.btnRefreshAssets = new Button("Atualizar ativos");
            this.btnNewAsset = new Button("Novo ativo");
            this.btnEditAsset = new Button("Editar");
            this.btnDeleteAsset = new Button("Excluir");

            this.assetsTable = new TableView<>();
            this.assetsData = FXCollections.observableArrayList();
            this.assetsStatus = new Label("Nenhum ativo carregado");

            configureAssetsTable();
            eventsConfig();
        }


//      Atribuição
        private void eventsConfig() {

            btnCheckConnection.setOnAction(event -> checkConnection());
            btnRefreshAssets.setOnAction(event -> loadAssets());
            btnNewAsset.setOnAction(event -> openAssetForm());
            btnEditAsset.setOnAction(event -> openEditAssetForm());
            btnDeleteAsset.setOnAction(event -> deleteSelectedAsset());
        }

//      Configuração
        private void configureAssetsTable() {
            TableColumn<Asset, Integer> idColumn = new TableColumn<>("ID");
            idColumn.setCellValueFactory( new PropertyValueFactory<>("id"));

            TableColumn<Asset, String> tickerColumn = new TableColumn<>("Ticker");
            tickerColumn.setCellValueFactory( new PropertyValueFactory<>("ticker"));

            TableColumn<Asset, String> nameColumn = new TableColumn<>("Nome");
            nameColumn.setCellValueFactory( new PropertyValueFactory<>("name"));

            TableColumn<Asset, String> typeColumn = new TableColumn<>("Tipo");
            typeColumn.setCellValueFactory( new PropertyValueFactory<>("assetType"));

            TableColumn<Asset, String> sectorColumn = new TableColumn<>("Setor");
            sectorColumn.setCellValueFactory( new PropertyValueFactory<>("sector"));

            TableColumn<Asset, Boolean> isActiveColumn = new TableColumn<>("Ativo");
            isActiveColumn.setCellValueFactory( new PropertyValueFactory<>("active"));

            assetsTable.getSelectionModel()
                    .selectedItemProperty()
                    .addListener((observable, oldValue, newValue) -> {
                        btnEditAsset.setDisable(newValue == null);
                        btnDeleteAsset.setDisable(newValue == null);
                    });

            btnEditAsset.setDisable(true);
            btnDeleteAsset.setDisable(true);

            assetsTable.getColumns().addAll(
                    idColumn,
                    tickerColumn,
                    nameColumn,
                    typeColumn,
                    sectorColumn,
                    isActiveColumn
            );

            assetsTable.setItems(assetsData);
            assetsTable.setColumnResizePolicy(
                    TableView.UNCONSTRAINED_RESIZE_POLICY
            );

            assetsTable.setPlaceholder(
                    new Label("Nenhum ativo encontrado.")
            );

            assetsTable.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2) openEditAssetForm();
            });
        }


//      Load
        private void loadAssets() {
            if (loadingAssets) {
                return;
            }

            loadingAssets = true;
            btnRefreshAssets.setDisable(true);
            assetsStatus.setText("Carregando ativos...");

            apiClient.getAssets().whenComplete((assets, error) -> {
                Platform.runLater(() -> {
                    loadingAssets = false;
                    btnRefreshAssets.setDisable(false);

                    if (error != null) {
                        assetsStatus.setText(
                                "Erro ao carregar ativos" +
                                        error.getMessage()
                        );
                    } else {
                        assetsData.setAll(assets);

                        assetsStatus.setText(
                                assets.size() + " ativo(s) encontrado(s)."
                        );
                    }
                });
            });
        }


//  Montagem Layout
    public BorderPane createScene() {

        Label title = new Label("Gestão de ativos");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        HBox toolbar = new HBox(
                10,
                btnNewAsset,
                btnEditAsset,
                btnDeleteAsset,
                btnRefreshAssets
        );

        toolbar.setAlignment(Pos.CENTER_LEFT);

        VBox content = new VBox(
                15,
                title,
                toolbar,
                assetsTable,
                assetsStatus
        );

        content.setPadding(new Insets(20));
        content.setFillWidth(true);

        VBox.setVgrow(assetsTable, Priority.ALWAYS);

        HBox statusBar = new HBox(
                8,
                statusIndicator,
                connectionStatus,
                btnCheckConnection
        );

        statusBar.setAlignment(Pos.CENTER_LEFT);
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setStyle("-fx-background-color: #eeeeee;");

        BorderPane root = new BorderPane();

        root.setCenter(content);
        root.setBottom(statusBar);

        checkConnection();
        loadAssets();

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


//      Métodos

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

        public void stopConnectionMonitoring(){
            if (connectionMonitoring != null) {
                connectionMonitoring.stop();
            }
        }

        private void openAssetForm() {
            AssetForm form = new AssetForm(apiClient, this::loadAssets);

            Window owner = assetsTable.getScene().getWindow();
            form.show(owner);
        }

        private void openEditAssetForm() {
            Asset selectedAsset = assetsTable
                    .getSelectionModel()
                    .getSelectedItem();

            if (selectedAsset == null) {
                return;
            }

            AssetForm form = new AssetForm(
                    apiClient,
                    this::loadAssets,
                    selectedAsset
            );

            Window owner = assetsTable.getScene().getWindow();
            form.show(owner);
        }

        private void showMessage(
                Alert.AlertType type,
                String title,
                String message) {

            Alert alert = new Alert(type);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        }
        
        private void deleteSelectedAsset() {
            Asset selectedAsset = assetsTable
                    .getSelectionModel()
                    .getSelectedItem();

            if (selectedAsset == null) {
                return;
            }

            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);

            confirmation.setTitle("Confirmar exclusão");
            confirmation.setHeaderText("Desativar ativo");
            confirmation.setContentText(
                    "Deseja realmente retirar o ativo "
                    + selectedAsset.getTicker()
                    + " da carteira?"
            );

            confirmation.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {

                    btnDeleteAsset.setDisable(true);
                    btnEditAsset.setDisable(true);

                    apiClient.deleteAsset(selectedAsset.getId())
                            .whenComplete((result, error) -> {
                                Platform.runLater( () -> {

                                    if (error != null) {
                                        showMessage(
                                                Alert.AlertType.ERROR,
                                                "Erro ao excluir",
                                                error.getMessage()
                                        );
                                    } else {
                                        showMessage(
                                                Alert.AlertType.INFORMATION,
                                                "Sucesso",
                                                "Ativo retirado da carteira. "
                                                    + "Histórico preservado"
                                        );

                                        loadAssets();
                                    }
                                });
                            });
                }
            });
        }
}
