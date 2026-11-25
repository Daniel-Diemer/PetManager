package br.edu.ifrs.petmanager.service;

import br.edu.ifrs.petmanager.model.Agendamento;
import br.edu.ifrs.petmanager.model.StatusAgendamento;

import br.edu.ifrs.petmanager.repository.ClienteRepository;
import br.edu.ifrs.petmanager.repository.PetRepository;
import br.edu.ifrs.petmanager.repository.ServicoRepository;
import br.edu.ifrs.petmanager.repository.AgendamentoRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

public class DashboardService {

    private final ClienteRepository clienteRepository =
            new ClienteRepository();

    private final PetRepository petRepository =
            new PetRepository();

    private final ServicoRepository servicoRepository =
            new ServicoRepository();

    private final AgendamentoRepository agendamentoRepository =
            new AgendamentoRepository();

    public int totalClientes() {

        return clienteRepository.listarTodos().size();
    }

    public int totalPets() {

        return petRepository.listarTodos().size();
    }

    public int totalServicos() {

        return servicoRepository.listarTodos().size();
    }

    public long atendimentosHoje() {

        return agendamentoRepository
                .buscarPorData(LocalDate.now())
                .stream()
                .filter(a -> a.getStatus()
                        != StatusAgendamento.CANCELADO)
                .count();
    }

    public long totalConcluidos() {

        return contarPorStatus(
                StatusAgendamento.CONCLUIDO
        );
    }

    public long contarPorStatus(
            StatusAgendamento status) {

        return agendamentoRepository.listarTodos()
                .stream()
                .filter(a -> a.getStatus() == status)
                .count();
    }

    public BigDecimal valorConcluidoMes() {

        YearMonth mesAtual = YearMonth.now();

        return agendamentoRepository.listarTodos()
                .stream()
                .filter(a -> a.getStatus()
                        == StatusAgendamento.CONCLUIDO)

                .filter(a -> YearMonth.from(
                        a.getDataHora()
                ).equals(mesAtual))

                .map(Agendamento::getValor)

                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );
    }

    public List<Agendamento> agendaDoDia(
            LocalDate data) {

        if (data == null) {
            return List.of();
        }

        return agendamentoRepository
                .buscarPorData(data);
    }
}