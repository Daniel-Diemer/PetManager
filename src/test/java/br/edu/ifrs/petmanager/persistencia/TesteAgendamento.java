package br.edu.ifrs.petmanager.persistencia;

import br.edu.ifrs.petmanager.model.Agendamento;
import br.edu.ifrs.petmanager.model.Pet;
import br.edu.ifrs.petmanager.model.Servico;
import br.edu.ifrs.petmanager.persistencia.JPAUtil;
import br.edu.ifrs.petmanager.repository.AgendamentoRepository;
import br.edu.ifrs.petmanager.repository.PetRepository;
import br.edu.ifrs.petmanager.repository.ServicoRepository;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TesteAgendamento {

    public static void main(String[] args) {

        PetRepository petRepository =
                new PetRepository();

        ServicoRepository servicoRepository =
                new ServicoRepository();

        AgendamentoRepository agendamentoRepository =
                new AgendamentoRepository();

        try {

            List<Pet> pets = petRepository.listarTodos();

            List<Servico> servicos =
                    servicoRepository.listarTodos();

            if (pets.isEmpty() || servicos.isEmpty()) {

                System.out.println(
                        "Cadastre um pet e um servico primeiro."
                );

                return;
            }

            Pet pet = pets.get(0);
            Servico servico = servicos.get(0);

            Agendamento agendamento = new Agendamento(
                    LocalDateTime.now().plusDays(1)
                            .withHour(9)
                            .withMinute(0)
                            .withSecond(0)
                            .withNano(0),
                    pet,
                    servico,
                    "Primeiro atendimento"
            );

            agendamentoRepository.salvar(agendamento);

            System.out.println(
                    "Agendamento realizado com sucesso!"
            );

            DateTimeFormatter formato =
                    DateTimeFormatter.ofPattern(
                            "dd/MM/yyyy HH:mm"
                    );

            System.out.println("\nAGENDAMENTOS:");

            for (Agendamento a :
                    agendamentoRepository.listarTodos()) {

                System.out.println("ID: " + a.getId());

                System.out.println(
                        "Cliente: "
                        + a.getPet().getCliente().getNome()
                );

                System.out.println(
                        "Pet: " + a.getPet().getNome()
                );

                System.out.println(
                        "Servico: " + a.getServico().getNome()
                );

                System.out.println(
                        "Data: " + a.getDataHora().format(formato)
                );

                System.out.println(
                        "Valor: R$ " + a.getValor()
                );

                System.out.println(
                        "Status: " + a.getStatus()
                );

                System.out.println("--------------------");
            }

        } catch (Exception e) {

            System.out.println("Erro: " + e.getMessage());
            e.printStackTrace();

        } finally {
            JPAUtil.fechar();
        }
    }
}