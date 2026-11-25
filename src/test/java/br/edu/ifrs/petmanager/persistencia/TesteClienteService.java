package br.edu.ifrs.petmanager.persistencia;

import br.edu.ifrs.petmanager.model.Cliente;
import br.edu.ifrs.petmanager.persistencia.JPAUtil;
import br.edu.ifrs.petmanager.service.ClienteService;

public class TesteClienteService {

    public static void main(String[] args) {

        ClienteService service = new ClienteService();

        try {

            Cliente cliente = new Cliente(
                    "Cliente Teste",
                    "11111111111",
                    "54999999999",
                    "teste@example.com"
            );

            service.salvar(cliente);

            System.out.println(
                    "Cliente cadastrado com sucesso!"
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