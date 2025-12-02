package org.poo2_jpa;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.poo2_jpa.dao.DespesasDAO;
import org.poo2_jpa.model.Despesas;

import java.time.LocalDate;

public class DespesasController {

    @FXML private TableView<Despesas> tabelaDespesas;
    @FXML private TableColumn<Despesas, Integer> colId;
    @FXML private TableColumn<Despesas, String> colDescricao;
    @FXML private TableColumn<Despesas, Double> colValor;
    @FXML private TableColumn<Despesas, String> colCategoria;
    @FXML private TableColumn<Despesas, LocalDate> colData;
    @FXML private Label lblTotal;

    @FXML private TextField txtDescricao;
    @FXML private TextField txtValor;
    @FXML private ComboBox<String> cmbCategoria;
    @FXML private DatePicker dtData;

    @FXML private ToggleButton btnTema;

    private DespesasDAO dao = new DespesasDAO();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDescricao.setCellValueFactory(new PropertyValueFactory<>("descricao"));
        colValor.setCellValueFactory(new PropertyValueFactory<>("valor"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        colData.setCellValueFactory(new PropertyValueFactory<>("data"));

        cmbCategoria.setItems(FXCollections.observableArrayList("Alimentação", "Transporte", "Lazer", "Saúde", "Outros"));
        dtData.setValue(LocalDate.now());

        tabelaDespesas.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                txtDescricao.setText(newSelection.getDescricao());
                txtValor.setText(String.valueOf(newSelection.getValor()));
                cmbCategoria.setValue(newSelection.getCategoria());
                dtData.setValue(newSelection.getData());
            }
        });

        onCarregarDadosClick();
    }

    @FXML
    protected void onAlternarTemaClick() {

        Scene scene = tabelaDespesas.getScene();
        String cssDark = getClass().getResource("/org/poo2_jpa/dark-theme.css").toExternalForm();

        if (btnTema.isSelected()) {
            if (!scene.getStylesheets().contains(cssDark)) {
                scene.getStylesheets().add(cssDark);
            }
            btnTema.setText("Modo Claro");
        } else {
            scene.getStylesheets().remove(cssDark);
            btnTema.setText("Modo Escuro");
        }
    }

    @FXML
    protected void onAdicionarClick() {
        try {
            Despesas d = new Despesas(0L,
                    txtDescricao.getText(),
                    Double.parseDouble(txtValor.getText().replace(",", ".")),
                    dtData.getValue(),
                    cmbCategoria.getValue());

            dao.salvar(d);
            limparCampos();
            onCarregarDadosClick();
        } catch (Exception e) {
            mostrarAlerta("Erro", "Verifique os valores digitados.");
        }
    }

    @FXML
    protected void onAtualizarClick() {
        Despesas selecionada = tabelaDespesas.getSelectionModel().getSelectedItem();
        if (selecionada != null) {
            try {
                selecionada.setDescricao(txtDescricao.getText());
                selecionada.setValor(Double.parseDouble(txtValor.getText().replace(",", ".")));
                selecionada.setCategoria(cmbCategoria.getValue());
                selecionada.setData(dtData.getValue());

                dao.atualizar(selecionada);
                limparCampos();
                onCarregarDadosClick();
            } catch (Exception e) {
                mostrarAlerta("Erro", "Valor inválido.");
            }
        } else {
            mostrarAlerta("Atenção", "Selecione uma despesa na tabela para editar.");
        }
    }

    @FXML
    protected void onExcluirClick() {
        Despesas selecionada = tabelaDespesas.getSelectionModel().getSelectedItem();
        if (selecionada != null) {
            dao.excluir((int) selecionada.getId());
            limparCampos();
            onCarregarDadosClick();
        } else {
            mostrarAlerta("Atenção", "Selecione para excluir.");
        }
    }

    @FXML
    protected void onCarregarDadosClick() {
        tabelaDespesas.setItems(FXCollections.observableArrayList(dao.listarTodas()));
        lblTotal.setText("Total: R$ " + String.format("%.2f", dao.calcularTotalDespesas()));
    }

    private void limparCampos() {
        txtDescricao.clear();
        txtValor.clear();
        dtData.setValue(LocalDate.now());
        tabelaDespesas.getSelectionModel().clearSelection();
    }

    private void mostrarAlerta(String titulo, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}