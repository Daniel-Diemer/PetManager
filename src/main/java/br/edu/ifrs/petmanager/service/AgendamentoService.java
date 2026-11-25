package br.edu.ifrs.petmanager.service;

import br.edu.ifrs.petmanager.model.Agendamento;
import br.edu.ifrs.petmanager.model.Pet;
import br.edu.ifrs.petmanager.model.Servico;
import br.edu.ifrs.petmanager.model.StatusAgendamento;
import br.edu.ifrs.petmanager.repository.AgendamentoRepository;
import br.edu.ifrs.petmanager.repository.PetRepository;
import br.edu.ifrs.petmanager.repository.ServicoRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class AgendamentoService {

    private final AgendamentoRepository repository =
            new AgendamentoRepository();

    private final PetRepository petRepository =
            new PetRepository();

    private final ServicoRepository servicoRepository =
            new ServicoRepository();

    public void salvar(Agendamento agendamento) {

        validar(agendamento);

        if (!agendamento.getDataHora().isAfter(
                LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "Informe uma data e horario futuros."
            );
        }

        agendamento.setStatus(StatusAgendamento.AGENDADO);

        validarHorario(agendamento);

        agendamento.setValor(
                agendamento.getServico().getPreco()
        );

        repository.salvar(agendamento);
    }

    public void atualizar(Agendamento agendamento) {

        if (agendamento == null
                || agendamento.getId() == null) {

            throw new IllegalArgumentException(
                    "Selecione um agendamento para editar."
            );
        }

        Agendamento anterior = repository.buscarPorId(
                agendamento.getId()
        );

        if (anterior == null) {
            throw new IllegalArgumentException(
                    "Agendamento nao encontrado."
            );
        }

        validar(agendamento);

        if (!anterior.getDataHora().equals(
                agendamento.getDataHora())
                && !agendamento.getDataHora().isAfter(
                        LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "O novo horario deve estar no futuro."
            );
        }

        if (Objects.equals(
                anterior.getServico().getId(),
                agendamento.getServico().getId())) {

            agendamento.setValor(anterior.getValor());

        } else {

            agendamento.setValor(
                    agendamento.getServico().getPreco()
            );
        }

        validarHorario(agendamento);

        repository.atualizar(agendamento);
    }

    public void excluir(Long id) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "Selecione um agendamento para excluir."
            );
        }

        repository.excluir(id);
    }

    public List<Agendamento> listarTodos() {

        return repository.listarTodos();
    }

    public Agendamento buscarPorId(Long id) {

        return repository.buscarPorId(id);
    }

    public List<Agendamento> buscarPorData(LocalDate data) {

        if (data == null) {
            return repository.listarTodos();
        }

        return repository.buscarPorData(data);
    }

    public List<Agendamento> buscarPorStatus(
            StatusAgendamento status) {

        if (status == null) {
            return repository.listarTodos();
        }

        return repository.buscarPorStatus(status);
    }

    public List<Agendamento> pesquisar(String texto) {

        String termo = texto == null
                ? "" : texto.trim().toLowerCase(Locale.ROOT);

        return repository.listarTodos()
                .stream()
                .filter(a ->
                        a.getPet().getNome()
                                .toLowerCase(Locale.ROOT)
                                .contains(termo)

                        || a.getPet().getCliente().getNome()
                                .toLowerCase(Locale.ROOT)
                                .contains(termo)

                        || a.getServico().getNome()
                                .toLowerCase(Locale.ROOT)
                                .contains(termo)

                        || a.getStatus().name()
                                .toLowerCase(Locale.ROOT)
                                .contains(termo)
                )
                .toList();
    }

    private void validar(Agendamento agendamento) {

        if (agendamento == null) {
            throw new IllegalArgumentException(
                    "Agendamento invalido."
            );
        }

        if (agendamento.getPet() == null
                || agendamento.getPet().getId() == null) {

            throw new IllegalArgumentException(
                    "Selecione o animal."
            );
        }

        Pet pet = petRepository.buscarPorId(
                agendamento.getPet().getId()
        );

        if (pet == null) {
            throw new IllegalArgumentException(
                    "Animal nao encontrado."
            );
        }

        if (agendamento.getServico() == null
                || agendamento.getServico().getId() == null) {

            throw new IllegalArgumentException(
                    "Selecione o servico."
            );
        }

        Servico servico = servicoRepository.buscarPorId(
                agendamento.getServico().getId()
        );

        if (servico == null) {
            throw new IllegalArgumentException(
                    "Servico nao encontrado."
            );
        }

        if (agendamento.getDataHora() == null) {

            throw new IllegalArgumentException(
                    "Informe a data e o horario."
            );
        }

        if (agendamento.getStatus() == null) {

            throw new IllegalArgumentException(
                    "Informe o status do atendimento."
            );
        }

        agendamento.setPet(pet);
        agendamento.setServico(servico);

        if (agendamento.getObservacoes() != null) {
            agendamento.setObservacoes(
                    agendamento.getObservacoes().trim()
            );
        }
    }

    private void validarHorario(Agendamento agendamento) {

        if (agendamento.getStatus()
                == StatusAgendamento.CANCELADO
                || agendamento.getStatus()
                == StatusAgendamento.CONCLUIDO) {

            return;
        }

        boolean conflito = repository
                .buscarPorData(
                        agendamento.getDataHora().toLocalDate()
                )
                .stream()
                .anyMatch(a ->

                        !Objects.equals(
                                a.getId(),
                                agendamento.getId()
                        )

                        && Objects.equals(
                                a.getPet().getId(),
                                agendamento.getPet().getId()
                        )

                        && a.getDataHora().equals(
                                agendamento.getDataHora()
                        )

                        && a.getStatus()
                                != StatusAgendamento.CANCELADO

                        && a.getStatus()
                                != StatusAgendamento.CONCLUIDO
                );

        if (conflito) {

            throw new IllegalArgumentException(
                    "Este animal ja possui um atendimento "
                    + "agendado para esse horario."
            );
        }
    }
}