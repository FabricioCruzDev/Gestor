package br.com.gestor.view;

import br.com.gestor.model.Asset;
import br.com.gestor.service.ApiClient;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.util.concurrent.CompletableFuture;

public class AssetForm {
    private final ApiClient apiClient;
    private final Runnable onSuccess;

    private final TextField tickerField = new TextField();
    private final TextField nameField = new TextField();
    private final ComboBox<String> assetTypeCombo = new ComboBox<>();
    private final TextField sectorField = new TextField();

    private final Button btnSave = new Button("Salvar");
    private final Button btnCancel = new Button("Cancelar");

    private final Asset assetToEdit;

    public AssetForm(ApiClient apiClient, Runnable onSuccess) {
        this(apiClient, onSuccess, null);
    }

    public AssetForm(
            ApiClient apiClient,
            Runnable onSuccess,
            Asset assetToEdit) {
        this.apiClient = apiClient;
        this.onSuccess = onSuccess;
        this.assetToEdit = assetToEdit;
        }

    public void show(Window owner) {

        Stage stage = new Stage();

        stage.setTitle(assetToEdit == null ? "Cadastro de ativo" : "Editar ativo");

        stage.initOwner(owner);
        stage.initModality(Modality.WINDOW_MODAL);

        tickerField.setPromptText("Ex.: ACAO4");
        nameField.setPromptText("Nome do ativo");
        assetTypeCombo.setPromptText("Selecione o tipo");
        assetTypeCombo.setMaxWidth(Double.MAX_VALUE);
        assetTypeCombo.setEditable(false);
        sectorField.setPromptText("Ex.: Energia");

        if (assetToEdit != null) {
            tickerField.setText(assetToEdit.getTicker());
            tickerField.setDisable(true);

            nameField.setText(assetToEdit.getName());
            sectorField.setText(assetToEdit.getSector() == null ? "" : assetToEdit.getSector());
        }

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(12);

        grid.add(new Label("Ticker:"), 0,0 );
        grid.add(tickerField, 1,0);

        grid.add(new Label("Nome:"), 0, 1);
        grid.add(nameField, 1, 1);

        grid.add(new Label("Tipo:"), 0, 2);
        grid.add(assetTypeCombo, 1, 2);

        grid.add(new Label("Setor:"), 0, 3);
        grid.add(sectorField, 1, 3);

        grid.add(btnSave, 0, 4);
        grid.add(btnCancel, 1, 4);

        btnSave.setOnAction(event -> saveAsset(stage));
        btnCancel.setOnAction(event -> stage.close());

        stage.setScene(new Scene(grid, 380, 250));
        stage.setResizable(false);
        stage.show();
        loadAssetTypes();
    }

    private void loadAssetTypes() {
        btnSave.setDisable(true);
        assetTypeCombo.setDisable(true);

        apiClient.getAssetTypes().whenComplete((types, error) -> {
            Platform.runLater( () -> {
                if (error != null) {
                    showAlert(
                            Alert.AlertType.ERROR,
                            "Erro ao carregar tipos",
                            "Não foi possível consultar os tipos de ativos: "
                            + error.getMessage()
                    );
                } else if (types == null || types.isEmpty()) {
                    showAlert(
                            Alert.AlertType.WARNING,
                            "Tipos indisponíveis",
                            "A API não retornou tipos de ativos."
                    );
                } else {
                    assetTypeCombo.getItems().setAll(types);
                    if (assetToEdit != null) assetTypeCombo.setValue(assetToEdit.getAssetType());
                    assetTypeCombo.setDisable(false);
                    btnSave.setDisable(false);
                }
            });
        });
    }

    private void saveAsset(Stage stage){
        String ticker = tickerField.getText().trim();
        String name = nameField.getText().trim();
        String assetType = assetTypeCombo.getValue();
        String sector = sectorField.getText().trim();

        if (sector.isEmpty()) {
            sector = null;
        }

        if (ticker.isEmpty() || name.isEmpty()
                || assetType == null) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Validação",
                    "Prencha todos os campos."
            );
            return;
        }

        btnSave.setDisable(true);
        btnCancel.setDisable(true);

        CompletableFuture<String> operation;

        if (assetToEdit == null) {
            operation = apiClient.createAsset(
                    ticker,
                    name,
                    assetType,
                    sector
            );
        } else {
            operation = apiClient.updateAsset(
                    assetToEdit.getId(),
                    name,
                    assetType,
                    sector
            );
        }


        operation.whenComplete((response, error) -> {
            Platform.runLater(() -> {
                btnSave.setDisable(false);
                btnCancel.setDisable(false);

                if (error != null) {
                    showAlert(
                            Alert.AlertType.ERROR,
                            assetToEdit == null ? "Erro no cadastro" : "Erro na atualização",
                            error.getMessage()
                    );
                } else {
                    showAlert(
                            Alert.AlertType.INFORMATION,
                            "Sucesso",
                            assetToEdit == null ? "Ativo cadastrado com sucesso." : "Ativo atualizado com sucesso."
                    );

                    stage.close();
                    onSuccess.run();
                }
            });
        });
    }

    private void showAlert(
            Alert.AlertType type,
            String title,
            String message) {

        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}
