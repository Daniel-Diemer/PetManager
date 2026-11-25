package br.edu.ifrs.petmanager.controller;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class PrincipalController {

    @FXML
    private Label lblTitulo;

    @FXML
    private StackPane areaConteudo;

    @FXML
    public void initialize() {

        abrirDashboard();
    }

    @FXML
    private void abrirDashboard() {

        carregarTela(
                "Visão geral",
                "/view/dashboard.fxml"
        );
    }

    @FXML
    private void abrirClientes() {

        carregarTela(
                "Clientes",
                "/view/clientes.fxml"
        );
    }

    @FXML
    private void abrirPets() {

        carregarTela(
                "Animais",
                "/view/pets.fxml"
        );
    }

    @FXML
    private void abrirServicos() {

        carregarTela(
                "Serviços",
                "/view/servicos.fxml"
        );
    }

    @FXML
    private void abrirAgendamentos() {

        carregarTela(
                "Agendamentos",
                "/view/agendamentos.fxml"
        );
    }

    private void carregarTela(
            String titulo,
            String caminho) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(caminho)
            );

            Parent tela = loader.load();

            areaConteudo.getChildren().setAll(tela);

            lblTitulo.setText(titulo);

        } catch (IOException | RuntimeException e) {

            e.printStackTrace();

            Alert alerta =
                    new Alert(Alert.AlertType.ERROR);

            alerta.setTitle("Erro");

            alerta.setHeaderText(null);

            alerta.setContentText(
                    "Não foi possível abrir a tela."
            );

            alerta.showAndWait();
        }
    }
}