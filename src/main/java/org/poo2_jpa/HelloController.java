package org.poo2_jpa;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.poo2_jpa.dao.DespesasDAO;
import org.poo2_jpa.model.Despesas;

import java.time.LocalDate;
import java.util.List;

public class HelloController {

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

    private DespesasDAO dao = new DespesasDAO();

    @FXML
    public void initialize() {
        // 1. Configura as colunas
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDescricao.setCellValueFactory(new PropertyValueFactory<>("descricao"));
        colValor.setCellValueFactory(new PropertyValueFactory<>("valor"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        colData.setCellValueFactory(new PropertyValueFactory<>("data"));

        // 2. Preenche o ComboBox
        cmbCategoria.setItems(FXCollections.observableArrayList("Alimentação", "Transporte", "Lazer", "Saúde", "Outros"));
        dtData.setValue(LocalDate.now());

        // --- NOVIDADE: Quando clicar na tabela, preenche os campos ---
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

    // --- NOVO MÉTODO ATUALIZAR ---
    @FXML
    protected void onAtualizarClick() {
        Despesas selecionada = tabelaDespesas.getSelectionModel().getSelectedItem();

        if (selecionada != null) {
            try {
                // Pega os dados novos dos campos e joga no objeto selecionado
                selecionada.setDescricao(txtDescricao.getText());
                selecionada.setValor(Double.parseDouble(txtValor.getText().replace(",", ".")));
                selecionada.setCategoria(cmbCategoria.getValue());
                selecionada.setData(dtData.getValue());

                // Manda o DAO atualizar no banco
                dao.atualizar(selecionada);

                limparCampos();
                onCarregarDadosClick(); // Atualiza a tabela
                System.out.println("Atualizado com sucesso!");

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
        tabelaDespesas.getSelectionModel().clearSelection(); // Tira a seleção azul
    }

    private void mostrarAlerta(String titulo, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}