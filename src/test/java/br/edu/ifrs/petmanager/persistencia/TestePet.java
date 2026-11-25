package br.edu.ifrs.petmanager.persistencia;

import br.edu.ifrs.petmanager.model.Cliente;
import br.edu.ifrs.petmanager.model.Pet;
import br.edu.ifrs.petmanager.persistencia.JPAUtil;
import br.edu.ifrs.petmanager.repository.ClienteRepository;
import br.edu.ifrs.petmanager.repository.PetRepository;
import java.util.List;

public class TestePet {

    public static void main(String[] args) {

        ClienteRepository clienteRepository =
                new ClienteRepository();

        PetRepository petRepository =
                new PetRepository();

        try {

            List<Cliente> clientes =
                    clienteRepository.listarTodos();

            if (clientes.isEmpty()) {
                System.out.println(
                        "Nenhum cliente cadastrado."
                );
                return;
            }

            Cliente cliente = clientes.get(0);

            Pet pet = new Pet(
                    "Thor",
                    "Cachorro",
                    "Golden Retriever",
                    cliente
            );

            petRepository.salvar(pet);

            System.out.println(
                    "Pet cadastrado com sucesso!"
            );

            System.out.println("\nPETS CADASTRADOS:");

            for (Pet p : petRepository.listarTodos()) {

                System.out.println("ID: " + p.getId());
                System.out.println("Nome: " + p.getNome());
                System.out.println("Especie: " + p.getEspecie());
                System.out.println("Raca: " + p.getRaca());
                System.out.println(
                        "Proprietario: "
                        + p.getCliente().getNome()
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