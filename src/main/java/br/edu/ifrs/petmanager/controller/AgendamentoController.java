package br.edu.ifrs.petmanager.controller;

import br.edu.ifrs.petmanager.model.*;
import br.edu.ifrs.petmanager.service.*;

import jakarta.persistence.PersistenceException;

import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;

public class AgendamentoController {

    @FXML
    private ComboBox<Cliente> comboCliente;

    @FXML
    private ComboBox<Pet> comboPet;

    @FXML
    private ComboBox<Servico> comboServico;

    @FXML
    private ComboBox<LocalTime> comboHorario;

    @FXML
    private ComboBox<StatusAgendamento> comboStatus;

    @FXML
    private DatePicker dateData;

    @FXML
    private TextArea txtObservacoes;

    @FXML
    private TextField txtPesquisa;

    @FXML
    private Label lblValor;

    @FXML
    private Label lblQuantidade;

    @FXML
    private Button btnSalvar;

    @FXML
    private Button btnAtualizar;

    @FXML
    private Button btnExcluir;

    @FXML
    private TableView<Agendamento> tabelaAgendamentos;

    @FXML
    private TableColumn<Agendamento, Long> colId;

    @FXML
    private TableColumn<Agendamento, String> colData;

    @FXML
    private TableColumn<Agendamento, String> colCliente;

    @FXML
    private TableColumn<Agendamento, String> colPet;

    @FXML
    private TableColumn<Agendamento, String> colServico;

    @FXML
    private TableColumn<Agendamento, String> colValor;

    @FXML
    private TableColumn<Agendamento, String> colStatus;

    private final AgendamentoService service =
            new AgendamentoService();

    private final ClienteService clienteService =
            new ClienteService();

    private final PetService petService =
            new PetService();

    private final ServicoService servicoService =
            new ServicoService();

    private final ObservableList<Agendamento> agendamentos =
            FXCollections.observableArrayList();

    private final ObservableList<Cliente> clientes =
            FXCollections.observableArrayList();

    private final ObservableList<Pet> pets =
            FXCollections.observableArrayList();

    private final ObservableList<Servico> servicos =
            FXCollections.observableArrayList();

    private final NumberFormat moeda =
            NumberFormat.getCurrencyInstance(
                    Locale.of("pt", "BR")
            );

    private final DateTimeFormatter formatoData =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Agendamento agendamentoSelecionado;

    @FXML
    public void initialize() {

        configurarTabela();

        configurarComboBox();

        configurarBindings();

        configurarListeners();

        carregarDados();

        limpar();
    }

    private void configurarTabela() {

        colId.setCellValueFactory(
                new PropertyValueFactory<>("id")
        );

        colData.setCellValueFactory(dados ->
                new SimpleStringProperty(
                        dados.getValue()
                                .getDataHora()
                                .format(formatoData)
                )
        );

        colCliente.setCellValueFactory(dados ->
                new SimpleStringProperty(
                        dados.getValue()
                                .getPet()
                                .getCliente()
                                .getNome()
                )
        );

        colPet.setCellValueFactory(dados ->
                new SimpleStringProperty(
                        dados.getValue()
                                .getPet()
                                .getNome()
                )
        );

        colServico.setCellValueFactory(dados ->
                new SimpleStringProperty(
                        dados.getValue()
                                .getServico()
                                .getNome()
                )
        );

        colValor.setCellValueFactory(dados ->
                new SimpleStringProperty(
                        moeda.format(
                                dados.getValue().getValor()
                        )
                )
        );

        colStatus.setCellValueFactory(dados ->
                new SimpleStringProperty(
                        dados.getValue()
                                .getStatus()
                                .name()
                                .replace("_", " ")
                )
        );

        tabelaAgendamentos.setItems(agendamentos);

        tabelaAgendamentos.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );
    }

    private void configurarComboBox() {

        comboCliente.setItems(clientes);

        comboPet.setItems(pets);

        comboServico.setItems(servicos);

        comboStatus.setItems(
                FXCollections.observableArrayList(
                        StatusAgendamento.values()
                )
        );

        ObservableList<LocalTime> horarios =
                FXCollections.observableArrayList();

        LocalTime horario = LocalTime.of(8, 0);

        while (horario.isBefore(LocalTime.of(18, 0))) {

            horarios.add(horario);

            horario = horario.plusMinutes(30);
        }

        comboHorario.setItems(horarios);
    }

    private void configurarBindings() {

        lblQuantidade.textProperty().bind(
                Bindings.size(agendamentos)
                        .asString(
                                "%d agendamento(s) encontrado(s)"
                        )
        );

        btnAtualizar.disableProperty().bind(
                tabelaAgendamentos.getSelectionModel()
                        .selectedItemProperty().isNull()
        );

        btnExcluir.disableProperty().bind(
                tabelaAgendamentos.getSelectionModel()
                        .selectedItemProperty().isNull()
        );

        btnSalvar.disableProperty().bind(
                tabelaAgendamentos.getSelectionModel()
                        .selectedItemProperty().isNotNull()
        );

        comboPet.disableProperty().bind(
                comboCliente.valueProperty().isNull()
        );

        comboStatus.disableProperty().bind(
                tabelaAgendamentos.getSelectionModel()
                        .selectedItemProperty().isNull()
        );

        lblValor.textProperty().bind(
                Bindings.createStringBinding(() -> {

                    Servico servico =
                            comboServico.getValue();

                    Agendamento selecionado =
                            tabelaAgendamentos
                                    .getSelectionModel()
                                    .getSelectedItem();

                    if (servico == null) {

                        return moeda.format(
                                BigDecimal.ZERO
                        );
                    }

                    if (selecionado != null
                            && Objects.equals(
                                    selecionado.getServico().getId(),
                                    servico.getId()
                            )) {

                        return moeda.format(
                                selecionado.getValor()
                        );
                    }

                    return moeda.format(
                            servico.getPreco()
                    );

                }, comboServico.valueProperty(),
                   tabelaAgendamentos.getSelectionModel()
                           .selectedItemProperty())
        );
    }

    private void configurarListeners() {

        comboCliente.valueProperty()
                .addListener((obs, anterior, atual) -> {

                    carregarPets(atual);
                });

        tabelaAgendamentos.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, anterior, atual) -> {

                    agendamentoSelecionado = atual;

                    if (atual != null) {

                        preencherFormulario(atual);

                    } else {

                        limparCampos();
                    }
                });

        txtPesquisa.textProperty()
                .addListener((obs, anterior, atual) -> {

                    carregarAgendamentos();
                });
    }

    private void carregarDados() {

        try {

            clientes.setAll(
                    clienteService.listarTodos()
            );

            servicos.setAll(
                    servicoService.listarTodos()
            );

            carregarAgendamentos();

        } catch (Exception e) {

            tratarErro(e);
        }
    }

    private void carregarPets(Cliente cliente) {

        comboPet.setValue(null);

        pets.clear();

        if (cliente == null) {
            return;
        }

        try {

            pets.setAll(
                    petService.buscarPorCliente(
                            cliente.getId()
                    )
            );

        } catch (Exception e) {

            tratarErro(e);
        }
    }

    private void carregarAgendamentos() {

        try {

            agendamentos.setAll(
                    service.pesquisar(
                            txtPesquisa.getText()
                    )
            );

        } catch (Exception e) {

            tratarErro(e);
        }
    }

    private void preencherFormulario(
            Agendamento agendamento) {

        Cliente cliente = clientes.stream()
                .filter(c -> Objects.equals(
                        c.getId(),
                        agendamento.getPet()
                                .getCliente().getId()
                ))
                .findFirst()
                .orElse(null);

        comboCliente.setValue(cliente);

        Pet pet = pets.stream()
                .filter(p -> Objects.equals(
                        p.getId(),
                        agendamento.getPet().getId()
                ))
                .findFirst()
                .orElse(null);

        comboPet.setValue(pet);

        Servico servico = servicos.stream()
                .filter(s -> Objects.equals(
                        s.getId(),
                        agendamento.getServico().getId()
                ))
                .findFirst()
                .orElse(null);

        comboServico.setValue(servico);

        dateData.setValue(
                agendamento.getDataHora().toLocalDate()
        );

        comboHorario.setValue(
                agendamento.getDataHora().toLocalTime()
        );

        comboStatus.setValue(
                agendamento.getStatus()
        );

        txtObservacoes.setText(
                agendamento.getObservacoes()
        );
    }

    private LocalDateTime obterDataHora() {

        if (dateData.getValue() == null) {

            throw new IllegalArgumentException(
                    "Selecione a data do atendimento."
            );
        }

        if (comboHorario.getValue() == null) {

            throw new IllegalArgumentException(
                    "Selecione o horário do atendimento."
            );
        }

        return LocalDateTime.of(
                dateData.getValue(),
                comboHorario.getValue()
        );
    }

    @FXML
    private void salvar() {

        try {

            Agendamento agendamento =
                    new Agendamento();

            agendamento.setPet(
                    comboPet.getValue()
            );

            agendamento.setServico(
                    comboServico.getValue()
            );

            agendamento.setDataHora(
                    obterDataHora()
            );

            agendamento.setObservacoes(
                    txtObservacoes.getText()
            );

            agendamento.setStatus(
                    StatusAgendamento.AGENDADO
            );

            service.salvar(agendamento);

            limpar();

            carregarAgendamentos();

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Sucesso",
                    "Agendamento realizado com sucesso!"
            );

        } catch (Exception e) {

            tratarErro(e);
        }
    }

    @FXML
    private void atualizar() {

        try {

            if (agendamentoSelecionado == null) {

                throw new IllegalArgumentException(
                        "Selecione um agendamento."
                );
            }

            Agendamento agendamento =
                    service.buscarPorId(
                            agendamentoSelecionado.getId()
                    );

            if (agendamento == null) {

                throw new IllegalArgumentException(
                        "Agendamento não encontrado."
                );
            }

            agendamento.setPet(
                    comboPet.getValue()
            );

            agendamento.setServico(
                    comboServico.getValue()
            );

            agendamento.setDataHora(
                    obterDataHora()
            );

            agendamento.setStatus(
                    comboStatus.getValue()
            );

            agendamento.setObservacoes(
                    txtObservacoes.getText()
            );

            service.atualizar(agendamento);

            limpar();

            carregarAgendamentos();

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Sucesso",
                    "Agendamento atualizado com sucesso!"
            );

        } catch (Exception e) {

            tratarErro(e);
        }
    }

    @FXML
    private void excluir() {

        if (agendamentoSelecionado == null) {
            return;
        }

        Alert confirmacao =
                new Alert(Alert.AlertType.CONFIRMATION);

        confirmacao.setTitle(
                "Confirmar exclusão"
        );

        confirmacao.setHeaderText(
                "Deseja excluir este agendamento?"
        );

        confirmacao.setContentText(
                agendamentoSelecionado
                        .getPet().getNome()
                + " - "
                + agendamentoSelecionado
                        .getServico().getNome()
        );

        if (confirmacao.showAndWait()
                .orElse(ButtonType.CANCEL)
                != ButtonType.OK) {

            return;
        }

        try {

            service.excluir(
                    agendamentoSelecionado.getId()
            );

            limpar();

            carregarAgendamentos();

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Sucesso",
                    "Agendamento excluído com sucesso!"
            );

        } catch (Exception e) {

            tratarErro(e);
        }
    }

    @FXML
    private void limpar() {

        tabelaAgendamentos.getSelectionModel()
                .clearSelection();

        agendamentoSelecionado = null;

        limparCampos();
    }

    private void limparCampos() {

        comboCliente.setValue(null);

        comboPet.setValue(null);

        comboServico.setValue(null);

        comboHorario.setValue(null);

        comboStatus.setValue(
                StatusAgendamento.AGENDADO
        );

        dateData.setValue(LocalDate.now());

        txtObservacoes.clear();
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