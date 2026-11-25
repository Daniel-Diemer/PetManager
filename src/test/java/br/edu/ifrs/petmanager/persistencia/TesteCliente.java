package br.edu.ifrs.petmanager.persistencia;

import br.edu.ifrs.petmanager.model.Cliente;
import br.edu.ifrs.petmanager.persistencia.JPAUtil;
import br.edu.ifrs.petmanager.repository.ClienteRepository;

public class TesteCliente {

    public static void main(String[] args) {

        ClienteRepository repository =
                new ClienteRepository();

        try {

            Cliente cliente = new Cliente(
                    "Maria Silva",
                    "12345678909",
                    "54999999999",
                    "maria@example.com"
            );

            repository.salvar(cliente);

            System.out.println("Cliente cadastrado com sucesso!");

            System.out.println("\nCLIENTES CADASTRADOS:");

            for (Cliente c : repository.listarTodos()) {

                System.out.println("ID: " + c.getId());
                System.out.println("Nome: " + c.getNome());
                System.out.println("CPF: " + c.getCpf());
                System.out.println("Telefone: " + c.getTelefone());
                System.out.println("Email: " + c.getEmail());

                System.out.println("----------------------");
            }

        } catch (Exception e) {

            System.out.println("Erro: " + e.getMessage());
            e.printStackTrace();

        } finally {
            JPAUtil.fechar();
        }
    }
}