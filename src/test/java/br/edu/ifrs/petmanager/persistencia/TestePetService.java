package br.edu.ifrs.petmanager.persistencia;

import br.edu.ifrs.petmanager.model.Pet;
import br.edu.ifrs.petmanager.persistencia.JPAUtil;
import br.edu.ifrs.petmanager.service.PetService;

public class TestePetService {

    public static void main(String[] args) {

        PetService service = new PetService();

        try {

            Pet pet = new Pet(
                    "Rex",
                    "Cachorro",
                    "Labrador",
                    null
            );

            service.salvar(pet);

            System.out.println(
                    "Pet cadastrado com sucesso!"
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