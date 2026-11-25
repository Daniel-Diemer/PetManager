package br.edu.ifrs.petmanager.controller;

import br.edu.ifrs.petmanager.model.Cliente;
import br.edu.ifrs.petmanager.model.Pet;
import br.edu.ifrs.petmanager.service.ClienteService;
import br.edu.ifrs.petmanager.service.PetService;

import jakarta.persistence.PersistenceException;

import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.Objects;

public class PetController {

    @FXML
    private TextField txtNome;

    @FXML
    private TextField txtRaca;

    @FXML
    private TextField txtPesquisa;

    @FXML
    private ComboBox<String> comboEspecie;

    @FXML
    private ComboBox<Cliente> comboCliente;

    @FXML
    private Button btnSalvar;

    @FXML
    private Button btnAtualizar;

    @FXML
    private Button btnExcluir;

    @FXML
    private TableView<Pet> tabelaPets;

    @FXML
    private TableColumn<Pet, Long> colId;

    @FXML
    private TableColumn<Pet, String> colNome;

    @FXML
    private TableColumn<Pet, String> colEspecie;

    @FXML
    private TableColumn<Pet, String> colRaca;

    @FXML
    private TableColumn<Pet, String> colCliente;

    @FXML
    private Label lblQuantidade;

    private final PetService service =
            new PetService();

    private final ClienteService clienteService =
            new ClienteService();

    private final ObservableList<Pet> pets =
            FXCollections.observableArrayList();

    private final ObservableList<Cliente> clientes =
            FXCollections.observableArrayList();

    private Pet petSelecionado;

    @FXML
    public void initialize() {

        configurarTabela();

        configurarComboBox();

        configurarBindings();

        configurarListeners();

        carregarClientes();

        carregarPets();
    }

    private void configurarTabela() {

        colId.setCellValueFactory(
                new PropertyValueFactory<>("id"));

        colNome.setCellValueFactory(
                new PropertyValueFactory<>("nome"));

        colEspecie.setCellValueFactory(
                new PropertyValueFactory<>("especie"));

        colRaca.setCellValueFactory(
                new PropertyValueFactory<>("raca"));

        colCliente.setCellValueFactory(dados ->
                new SimpleStringProperty(
                        dados.getValue()
                                .getCliente()
                                .getNome()
                )
        );

        tabelaPets.setItems(pets);

        tabelaPets.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );
    }

    private void configurarComboBox() {

        comboEspecie.setItems(
                FXCollections.observableArrayList(
                        "Cachorro",
                        "Gato",
                        "Ave",
                        "Coelho",
                        "Hamster",
                        "Outro"
                )
        );

        comboCliente.setItems(clientes);
    }

    private void configurarBindings() {

        lblQuantidade.textProperty().bind(
                Bindings.size(pets)
                        .asString("%d animal(is) encontrado(s)")
        );

        btnAtualizar.disableProperty().bind(
                tabelaPets.getSelectionModel()
                        .selectedItemProperty().isNull()
        );

        btnExcluir.disableProperty().bind(
                tabelaPets.getSelectionModel()
                        .selectedItemProperty().isNull()
        );

        btnSalvar.disableProperty().bind(
                tabelaPets.getSelectionModel()
                        .selectedItemProperty().isNotNull()
        );
    }

    private void configurarListeners() {

        tabelaPets.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, anterior, atual) -> {

                    petSelecionado = atual;

                    if (atual != null) {
                        preencherFormulario(atual);
                    } else {
                        limparCampos();
                    }
                });

        txtPesquisa.textProperty()
                .addListener((obs, anterior, atual) -> {

                    carregarPets();
                });
    }

    private void carregarClientes() {

        try {

            clientes.setAll(
                    clienteService.listarTodos()
            );

        } catch (Exception e) {

            tratarErro(e);
        }
    }

    private void carregarPets() {

        try {

            pets.setAll(
                    service.pesquisar(
                            txtPesquisa.getText()
                    )
            );

        } catch (Exception e) {

            tratarErro(e);
        }
    }

    private void preencherFormulario(Pet pet) {

        txtNome.setText(pet.getNome());

        comboEspecie.setValue(pet.getEspecie());

        txtRaca.setText(pet.getRaca());

        Cliente proprietario = clientes.stream()
                .filter(c -> Objects.equals(
                        c.getId(),
                        pet.getCliente().getId()
                ))
                .findFirst()
                .orElse(null);

        comboCliente.setValue(proprietario);
    }

    @FXML
    private void salvar() {

        try {

            Pet pet = new Pet(
                    txtNome.getText(),
                    comboEspecie.getValue(),
                    txtRaca.getText(),
                    comboCliente.getValue()
            );

            service.salvar(pet);

            limpar();

            carregarPets();

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Sucesso",
                    "Animal cadastrado com sucesso!"
            );

        } catch (Exception e) {

            tratarErro(e);
        }
    }

    @FXML
    private void atualizar() {

        try {

            if (petSelecionado == null) {

                throw new IllegalArgumentException(
                        "Selecione um animal para editar."
                );
            }

            Pet pet = service.buscarPorId(
                    petSelecionado.getId()
            );

            if (pet == null) {

                throw new IllegalArgumentException(
                        "Animal nao encontrado."
                );
            }

            pet.setNome(txtNome.getText());

            pet.setEspecie(comboEspecie.getValue());

            pet.setRaca(txtRaca.getText());

            pet.setCliente(comboCliente.getValue());

            service.atualizar(pet);

            limpar();

            carregarPets();

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Sucesso",
                    "Animal atualizado com sucesso!"
            );

        } catch (Exception e) {

            tratarErro(e);
        }
    }

    @FXML
    private void excluir() {

        if (petSelecionado == null) {
            return;
        }

        Alert confirmacao =
                new Alert(Alert.AlertType.CONFIRMATION);

        confirmacao.setTitle("Confirmar exclusao");

        confirmacao.setHeaderText(
                "Deseja excluir este animal?"
        );

        confirmacao.setContentText(
                petSelecionado.getNome()
        );

        if (confirmacao.showAndWait()
                .orElse(ButtonType.CANCEL) != ButtonType.OK) {

            return;
        }

        try {

            service.excluir(petSelecionado.getId());

            limpar();

            carregarPets();

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Sucesso",
                    "Animal excluido com sucesso!"
            );

        } catch (Exception e) {

            tratarErro(e);
        }
    }

    @FXML
    private void limpar() {

        tabelaPets.getSelectionModel()
                .clearSelection();

        petSelecionado = null;

        limparCampos();

        txtNome.requestFocus();
    }

    private void limparCampos() {

        txtNome.clear();

        txtRaca.clear();

        comboEspecie.setValue(null);

        comboCliente.setValue(null);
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