package br.edu.ifrs.petmanager.controller;

import br.edu.ifrs.petmanager.model.Servico;
import br.edu.ifrs.petmanager.service.ServicoService;

import jakarta.persistence.PersistenceException;

import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public class ServicoController {

    @FXML
    private TextField txtNome;

    @FXML
    private TextField txtPreco;

    @FXML
    private TextArea txtDescricao;

    @FXML
    private TextField txtPesquisa;

    @FXML
    private Button btnSalvar;

    @FXML
    private Button btnAtualizar;

    @FXML
    private Button btnExcluir;

    @FXML
    private TableView<Servico> tabelaServicos;

    @FXML
    private TableColumn<Servico, Long> colId;

    @FXML
    private TableColumn<Servico, String> colNome;

    @FXML
    private TableColumn<Servico, String> colDescricao;

    @FXML
    private TableColumn<Servico, BigDecimal> colPreco;

    @FXML
    private Label lblQuantidade;

    private final ServicoService service =
            new ServicoService();

    private final ObservableList<Servico> servicos =
            FXCollections.observableArrayList();

    private final NumberFormat moeda =
            NumberFormat.getCurrencyInstance(
                    Locale.of("pt", "BR")
            );

    private Servico servicoSelecionado;

    @FXML
    public void initialize() {

        configurarTabela();

        configurarBindings();

        configurarListeners();

        carregarServicos();
    }

    private void configurarTabela() {

        colId.setCellValueFactory(
                new PropertyValueFactory<>("id"));

        colNome.setCellValueFactory(
                new PropertyValueFactory<>("nome"));

        colDescricao.setCellValueFactory(
                new PropertyValueFactory<>("descricao"));

        colPreco.setCellValueFactory(
                new PropertyValueFactory<>("preco"));

        colPreco.setCellFactory(coluna ->
                new TableCell<Servico, BigDecimal>() {

                    @Override
                    protected void updateItem(
                            BigDecimal valor,
                            boolean vazio) {

                        super.updateItem(valor, vazio);

                        if (vazio || valor == null) {
                            setText(null);
                        } else {
                            setText(moeda.format(valor));
                        }
                    }
                }
        );

        tabelaServicos.setItems(servicos);

        tabelaServicos.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );
    }

    private void configurarBindings() {

        lblQuantidade.textProperty().bind(
                Bindings.size(servicos)
                        .asString("%d serviço(s) encontrado(s)")
        );

        btnAtualizar.disableProperty().bind(
                tabelaServicos.getSelectionModel()
                        .selectedItemProperty().isNull()
        );

        btnExcluir.disableProperty().bind(
                tabelaServicos.getSelectionModel()
                        .selectedItemProperty().isNull()
        );

        btnSalvar.disableProperty().bind(
                tabelaServicos.getSelectionModel()
                        .selectedItemProperty().isNotNull()
        );
    }

    private void configurarListeners() {

        tabelaServicos.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, anterior, atual) -> {

                    servicoSelecionado = atual;

                    if (atual != null) {
                        preencherFormulario(atual);
                    } else {
                        limparCampos();
                    }
                });

        txtPesquisa.textProperty()
                .addListener((obs, anterior, atual) -> {

                    carregarServicos();
                });
    }

    private void carregarServicos() {

        try {

            servicos.setAll(
                    service.pesquisar(
                            txtPesquisa.getText()
                    )
            );

        } catch (Exception e) {

            tratarErro(e);
        }
    }

    private void preencherFormulario(Servico servico) {

        txtNome.setText(servico.getNome());

        txtDescricao.setText(servico.getDescricao());

        txtPreco.setText(
                servico.getPreco()
                        .toPlainString()
                        .replace(".", ",")
        );
    }

    private BigDecimal obterPreco() {

        String texto = txtPreco.getText().trim();

        if (texto.isEmpty()) {

            throw new IllegalArgumentException(
                    "Informe o preço do serviço."
            );
        }

        if (!texto.matches("-?\\d+([.,]\\d+)?")) {

            throw new IllegalArgumentException(
                    "Informe um preço válido. Exemplo: 50,00."
            );
        }

        return new BigDecimal(
                texto.replace(",", ".")
        );
    }

    @FXML
    private void salvar() {

        try {

            Servico servico = new Servico(
                    txtNome.getText(),
                    txtDescricao.getText(),
                    obterPreco()
            );

            service.salvar(servico);

            limpar();

            carregarServicos();

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Sucesso",
                    "Serviço cadastrado com sucesso!"
            );

        } catch (Exception e) {

            tratarErro(e);
        }
    }

    @FXML
    private void atualizar() {

        try {

            if (servicoSelecionado == null) {

                throw new IllegalArgumentException(
                        "Selecione um serviço para editar."
                );
            }

            Servico servico = service.buscarPorId(
                    servicoSelecionado.getId()
            );

            if (servico == null) {

                throw new IllegalArgumentException(
                        "Serviço não encontrado."
                );
            }

            servico.setNome(txtNome.getText());

            servico.setDescricao(
                    txtDescricao.getText()
            );

            servico.setPreco(obterPreco());

            service.atualizar(servico);

            limpar();

            carregarServicos();

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Sucesso",
                    "Serviço atualizado com sucesso!"
            );

        } catch (Exception e) {

            tratarErro(e);
        }
    }

    @FXML
    private void excluir() {

        if (servicoSelecionado == null) {
            return;
        }

        Alert confirmacao =
                new Alert(Alert.AlertType.CONFIRMATION);

        confirmacao.setTitle("Confirmar exclusão");

        confirmacao.setHeaderText(
                "Deseja excluir este serviço?"
        );

        confirmacao.setContentText(
                servicoSelecionado.getNome()
        );

        if (confirmacao.showAndWait()
                .orElse(ButtonType.CANCEL) != ButtonType.OK) {

            return;
        }

        try {

            service.excluir(
                    servicoSelecionado.getId()
            );

            limpar();

            carregarServicos();

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Sucesso",
                    "Serviço excluído com sucesso!"
            );

        } catch (Exception e) {

            tratarErro(e);
        }
    }

    @FXML
    private void limpar() {

        tabelaServicos.getSelectionModel()
                .clearSelection();

        servicoSelecionado = null;

        limparCampos();

        txtNome.requestFocus();
    }

    private void limparCampos() {

        txtNome.clear();

        txtPreco.clear();

        txtDescricao.clear();
    }

    private void tratarErro(Exception e) {

        if (e instanceof IllegalArgumentException
                || e instanceof IllegalStateException) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Atenção",
                    e.getMessage()
            );

        } else if (e instanceof PersistenceException) {

            e.printStackTrace();

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Erro no banco de dados",
                    "Não foi possível realizar a operação."
            );

        } else {

            e.printStackTrace();

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Erro",
                    "Ocorreu um erro inesperado."
            );
        }
    }

    private void mostrarAlerta(
            Alert.AlertType tipo,
            String titulo,
            String mensagem) {

        Alert alerta = new Alert(tipo);

        alerta.setTitle(titulo);

        alerta.setHeaderText(null);

        alerta.setContentText(mensagem);

        alerta.showAndWait();
    }
}