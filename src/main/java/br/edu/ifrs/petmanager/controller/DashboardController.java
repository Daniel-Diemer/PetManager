package br.edu.ifrs.petmanager.controller;

import br.edu.ifrs.petmanager.model.Agendamento;
import br.edu.ifrs.petmanager.model.StatusAgendamento;
import br.edu.ifrs.petmanager.service.DashboardService;

import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;

import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class DashboardController {

    @FXML
    private Label lblClientes;

    @FXML
    private Label lblPets;

    @FXML
    private Label lblServicos;

    @FXML
    private Label lblHoje;

    @FXML
    private Label lblReceita;

    @FXML
    private Label lblConcluidos;

    @FXML
    private Label lblQuantidadeAgenda;

    @FXML
    private BarChart<String, Number> graficoStatus;

    @FXML
    private DatePicker dateAgenda;

    @FXML
    private ListView<Agendamento> listaAgenda;

    private final DashboardService service =
            new DashboardService();

    private final ObservableList<Agendamento> agenda =
            FXCollections.observableArrayList();

    private final NumberFormat moeda =
            NumberFormat.getCurrencyInstance(
                    Locale.of("pt", "BR")
            );

    private final DateTimeFormatter formatoHora =
            DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    public void initialize() {

        configurarLista();

        configurarBindings();

        dateAgenda.setValue(LocalDate.now());

        configurarListeners();

        atualizarDashboard();
    }

    private void configurarLista() {

        listaAgenda.setItems(agenda);

        listaAgenda.setCellFactory(lista ->
                new ListCell<Agendamento>() {

                    @Override
                    protected void updateItem(
                            Agendamento agendamento,
                            boolean vazio) {

                        super.updateItem(
                                agendamento,
                                vazio
                        );

                        if (vazio || agendamento == null) {

                            setText(null);
                            setGraphic(null);

                        } else {

                            Label titulo = new Label(
                                    agendamento.getDataHora()
                                            .format(formatoHora)
                                    + " | "
                                    + agendamento.getPet()
                                            .getNome()
                            );

                            titulo.getStyleClass()
                                    .add("agenda-titulo");

                            Label descricao = new Label(
                                    agendamento.getServico()
                                            .getNome()
                                    + " - "
                                    + agendamento.getPet()
                                            .getCliente()
                                            .getNome()
                            );

                            descricao.getStyleClass()
                                    .add("descricao");

                            descricao.setWrapText(true);

                            Label status = new Label(
                                    formatarStatus(
                                            agendamento.getStatus()
                                    )
                            );

                            status.getStyleClass()
                                    .add("agenda-status");

                            VBox conteudo = new VBox(
                                    4,
                                    titulo,
                                    descricao,
                                    status
                            );

                            conteudo.getStyleClass()
                                    .add("agenda-item");

                            setText(null);
                            setGraphic(conteudo);
                        }
                    }
                }
        );
    }

    private void configurarBindings() {

        lblQuantidadeAgenda.textProperty().bind(
                Bindings.size(agenda)
                        .asString(
                                "%d atendimento(s) na data"
                        )
        );
    }

    private void configurarListeners() {

        dateAgenda.valueProperty()
                .addListener((obs, anterior, atual) -> {

                    carregarAgenda();
                });
    }

    @FXML
    private void atualizarDashboard() {

        try {

            lblClientes.setText(
                    String.valueOf(
                            service.totalClientes()
                    )
            );

            lblPets.setText(
                    String.valueOf(
                            service.totalPets()
                    )
            );

            lblServicos.setText(
                    String.valueOf(
                            service.totalServicos()
                    )
            );

            lblHoje.setText(
                    String.valueOf(
                            service.atendimentosHoje()
                    )
            );

            lblConcluidos.setText(
                    String.valueOf(
                            service.totalConcluidos()
                    )
            );

            lblReceita.setText(
                    moeda.format(
                            service.valorConcluidoMes()
                    )
            );

            carregarGrafico();

            carregarAgenda();

        } catch (Exception e) {

            tratarErro(e);
        }
    }

    private void carregarGrafico() {

        XYChart.Series<String, Number> serie =
                new XYChart.Series<>();

        for (StatusAgendamento status :
                StatusAgendamento.values()) {

            String nome = switch (status) {

                case AGENDADO -> "Agend.";

                case EM_ATENDIMENTO -> "Em atend.";

                case CONCLUIDO -> "Concl.";

                case CANCELADO -> "Cancel.";
            };

            XYChart.Data<String, Number> dado =
                    new XYChart.Data<>(
                            nome,
                            service.contarPorStatus(status)
                    );

            String cor = switch (status) {

                case AGENDADO -> "#3b82f6";

                case EM_ATENDIMENTO -> "#f59e0b";

                case CONCLUIDO -> "#0d9488";

                case CANCELADO -> "#ef4444";
            };

            dado.nodeProperty().addListener(
                    (obs, anterior, atual) -> {

                        if (atual != null) {

                            atual.setStyle(
                                    "-fx-bar-fill: " + cor + ";"
                            );
                        }
                    }
            );

            serie.getData().add(dado);
        }

        graficoStatus.getData().clear();

        graficoStatus.getData().add(serie);
    }

    private void carregarAgenda() {

        try {

            agenda.setAll(
                    service.agendaDoDia(
                            dateAgenda.getValue()
                    )
            );

        } catch (Exception e) {

            tratarErro(e);
        }
    }

    private String formatarStatus(
            StatusAgendamento status) {

        return switch (status) {

            case AGENDADO -> "Agendado";

            case EM_ATENDIMENTO -> "Em atendimento";

            case CONCLUIDO -> "Concluído";

            case CANCELADO -> "Cancelado";
        };
    }

    private void tratarErro(Exception e) {

        e.printStackTrace();

        Alert alerta = new Alert(
                Alert.AlertType.ERROR
        );

        alerta.setTitle("Erro");

        alerta.setHeaderText(null);

        alerta.setContentText(
                "Não foi possível carregar os dados do dashboard."
        );

        alerta.showAndWait();
    }
}