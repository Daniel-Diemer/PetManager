package br.edu.ifrs.petmanager.persistencia;

import br.edu.ifrs.petmanager.model.Agendamento;
import br.edu.ifrs.petmanager.model.Pet;
import br.edu.ifrs.petmanager.model.Servico;
import br.edu.ifrs.petmanager.persistencia.JPAUtil;
import br.edu.ifrs.petmanager.repository.PetRepository;
import br.edu.ifrs.petmanager.repository.ServicoRepository;
import br.edu.ifrs.petmanager.service.AgendamentoService;

import java.time.LocalDateTime;
import java.util.List;

public class TesteAgendamentoService {

    public static void main(String[] args) {

        AgendamentoService service =
                new AgendamentoService();

        PetRepository petRepository =
                new PetRepository();

        ServicoRepository servicoRepository =
                new ServicoRepository();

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

            Agendamento agendamento = new Agendamento(
                    LocalDateTime.now().minusDays(1),
                    pets.get(0),
                    servicos.get(0),
                    "Teste de validacao"
            );

            service.salvar(agendamento);

            System.out.println(
                    "Agendamento realizado com sucesso!"
            );

        } catch (IllegalArgumentException e) {

            System.out.println(
                    "Validacao: " + e.getMessage()
            );

        } finally {
            JPAUtil.fechar();
        }
    }
}