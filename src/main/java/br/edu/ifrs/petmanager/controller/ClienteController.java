package br.edu.ifrs.petmanager.controller;

import br.edu.ifrs.petmanager.model.Cliente;
import br.edu.ifrs.petmanager.service.ClienteService;
import jakarta.persistence.PersistenceException;

import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class ClienteController {

    @FXML
    private TextField txtNome;

    @FXML
    private TextField txtCpf;

    @FXML
    private TextField txtTelefone;

    @FXML
    private TextField txtEmail;

    @FXML
    private TextField txtPesquisa;

    @FXML
    private Button btnSalvar;

    @FXML
    private Button btnAtualizar;

    @FXML
    private Button btnExcluir;

    @FXML
    private TableView<Cliente> tabelaClientes;

    @FXML
    private TableColumn<Cliente, Long> colId;

    @FXML
    private TableColumn<Cliente, String> colNome;

    @FXML
    private TableColumn<Cliente, String> colCpf;

    @FXML
    private TableColumn<Cliente, String> colTelefone;

    @FXML
    private TableColumn<Cliente, String> colEmail;

    @FXML
    private Label lblQuantidade;

    private final ClienteService service =
            new ClienteService();

    private final ObservableList<Cliente> clientes =
            FXCollections.observableArrayList();

    private Cliente clienteSelecionado;

    @FXML
    public void initialize() {

        configurarTabela();

        configurarBindings();

        configurarListeners();

        carregarClientes();
    }

    private void configurarTabela() {

        colId.setCellValueFactory(
                new PropertyValueFactory<>("id"));

        colNome.setCellValueFactory(
                new PropertyValueFactory<>("nome"));

        colCpf.setCellValueFactory(
                new PropertyValueFactory<>("cpf"));

        colTelefone.setCellValueFactory(
                new PropertyValueFactory<>("telefone"));

        colEmail.setCellValueFactory(
                new PropertyValueFactory<>("email"));

        tabelaClientes.setItems(clientes);

        tabelaClientes.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );
    }

    private void configurarBindings() {

        lblQuantidade.textProperty().bind(
                Bindings.size(clientes)
                        .asString("%d cliente(s) encontrado(s)")
        );

        btnAtualizar.disableProperty().bind(
                tabelaClientes.getSelectionModel()
                        .selectedItemProperty().isNull()
        );

        btnExcluir.disableProperty().bind(
                tabelaClientes.getSelectionModel()
                        .selectedItemProperty().isNull()
        );

        btnSalvar.disableProperty().bind(
                tabelaClientes.getSelectionModel()
                        .selectedItemProperty().isNotNull()
        );
    }

    private void configurarListeners() {

        tabelaClientes.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, anterior, atual) -> {

                    clienteSelecionado = atual;

                    if (atual != null) {
                        preencherFormulario(atual);
                    } else {
                        limparCampos();
                    }
                });

        txtPesquisa.textProperty()
                .addListener((obs, anterior, atual) -> {

                    carregarClientes();
                });
    }

    private void carregarClientes() {

        try {

            clientes.setAll(
                    service.pesquisar(txtPesquisa.getText())
            );

        } catch (Exception e) {

            tratarErro(e);
        }
    }

    private void preencherFormulario(Cliente cliente) {

        txtNome.setText(cliente.getNome());

        txtCpf.setText(cliente.getCpf());

        txtTelefone.setText(cliente.getTelefone());

        txtEmail.setText(cliente.getEmail());
    }

    @FXML
    private void salvar() {

        try {

            Cliente cliente = new Cliente(
                    txtNome.getText(),
                    txtCpf.getText(),
                    txtTelefone.getText(),
                    txtEmail.getText()
            );

            service.salvar(cliente);

            limpar();

            carregarClientes();

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Sucesso",
                    "Cliente cadastrado com sucesso!"
            );

        } catch (Exception e) {

            tratarErro(e);
        }
    }

    @FXML
    private void atualizar() {

        try {

            if (clienteSelecionado == null) {

                throw new IllegalArgumentException(
                        "Selecione um cliente para editar."
                );
            }

            Cliente cliente = service.buscarPorId(
                    clienteSelecionado.getId()
            );

            if (cliente == null) {

                throw new IllegalArgumentException(
                        "Cliente nao encontrado."
                );
            }

            cliente.setNome(txtNome.getText());

            cliente.setCpf(txtCpf.getText());

            cliente.setTelefone(txtTelefone.getText());

            cliente.setEmail(txtEmail.getText());

            service.atualizar(cliente);

            limpar();

            carregarClientes();

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Sucesso",
                    "Cliente atualizado com sucesso!"
            );

        } catch (Exception e) {

            tratarErro(e);
        }
    }

    @FXML
    private void excluir() {

        if (clienteSelecionado == null) {
            return;
        }

        Alert confirmacao =
                new Alert(Alert.AlertType.CONFIRMATION);

        confirmacao.setTitle("Confirmar exclusao");

        confirmacao.setHeaderText(
                "Deseja excluir este cliente?"
        );

        confirmacao.setContentText(
                clienteSelecionado.getNome()
        );

        if (confirmacao.showAndWait()
                .orElse(ButtonType.CANCEL) != ButtonType.OK) {

            return;
        }

        try {

            service.excluir(clienteSelecionado.getId());

            limpar();

            carregarClientes();

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Sucesso",
                    "Cliente excluido com sucesso!"
            );

        } catch (Exception e) {

            tratarErro(e);
        }
    }

    @FXML
    private void limpar() {

        tabelaClientes.getSelectionModel()
                .clearSelection();

        clienteSelecionado = null;

        limparCampos();

        txtNome.requestFocus();
    }

    private void limparCampos() {

        txtNome.clear();

        txtCpf.clear();

        txtTelefone.clear();

        txtEmail.clear();
    }

    private void tratarErro(Exception e) {

        if (e instanceof IllegalArgumentException
                || e instanceof IllegalStateException) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Atencao",
                    e.getMessage()
            );

        } else if (e instanceof PersistenceException) {

            e.printStackTrace();

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Erro no banco de dados",
                    "Nao foi possivel realizar a operacao."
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