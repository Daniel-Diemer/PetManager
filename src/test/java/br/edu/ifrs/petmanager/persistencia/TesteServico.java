package br.edu.ifrs.petmanager.persistencia;

import br.edu.ifrs.petmanager.model.Servico;
import br.edu.ifrs.petmanager.persistencia.JPAUtil;
import br.edu.ifrs.petmanager.repository.ServicoRepository;
import java.math.BigDecimal;

public class TesteServico {

    public static void main(String[] args) {

        ServicoRepository repository =
                new ServicoRepository();

        try {

            Servico servico = new Servico(
                    "Banho",
                    "Banho completo do animal",
                    new BigDecimal("50.00")
            );

            repository.salvar(servico);

            System.out.println(
                    "Servico cadastrado com sucesso!"
            );

            System.out.println("\nSERVICOS CADASTRADOS:");

            for (Servico s : repository.listarTodos()) {

                System.out.println("ID: " + s.getId());
                System.out.println("Nome: " + s.getNome());
                System.out.println(
                        "Descricao: " + s.getDescricao()
                );
                System.out.println(
                        "Preco: R$ " + s.getPreco()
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