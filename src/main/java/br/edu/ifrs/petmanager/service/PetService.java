package br.edu.ifrs.petmanager.service;

import br.edu.ifrs.petmanager.model.Pet;
import br.edu.ifrs.petmanager.repository.PetRepository;
import br.edu.ifrs.petmanager.repository.ClienteRepository;
import java.util.List;
import java.util.Locale;

public class PetService {

    private final PetRepository repository =
            new PetRepository();

    private final ClienteRepository clienteRepository =
            new ClienteRepository();

    public void salvar(Pet pet) {

        validar(pet);

        repository.salvar(pet);
    }

    public void atualizar(Pet pet) {

        if (pet == null || pet.getId() == null) {
            throw new IllegalArgumentException(
                    "Selecione um pet para editar."
            );
        }

        validar(pet);

        repository.atualizar(pet);
    }

    public void excluir(Long id) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "Selecione um pet para excluir."
            );
        }

        repository.excluir(id);
    }

    public List<Pet> listarTodos() {

        return repository.listarTodos();
    }

    public Pet buscarPorId(Long id) {

        return repository.buscarPorId(id);
    }

    public List<Pet> buscarPorCliente(Long clienteId) {

        if (clienteId == null) {
            return List.of();
        }

        return repository.buscarPorCliente(clienteId);
    }

    public List<Pet> pesquisar(String texto) {

        String termo = texto == null
                ? "" : texto.trim().toLowerCase(Locale.ROOT);

        return repository.listarTodos()
                .stream()
                .filter(p ->
                        p.getNome().toLowerCase(Locale.ROOT)
                                .contains(termo)

                        || p.getEspecie().toLowerCase(Locale.ROOT)
                                .contains(termo)

                        || (p.getRaca() != null
                        && p.getRaca().toLowerCase(Locale.ROOT)
                                .contains(termo))

                        || p.getCliente().getNome()
                                .toLowerCase(Locale.ROOT)
                                .contains(termo)
                )
                .toList();
    }

    private void validar(Pet pet) {

        if (pet == null) {
            throw new IllegalArgumentException(
                    "Pet invalido."
            );
        }

        if (pet.getNome() == null
                || pet.getNome().isBlank()) {

            throw new IllegalArgumentException(
                    "Informe o nome do animal."
            );
        }

        if (pet.getEspecie() == null
                || pet.getEspecie().isBlank()) {

            throw new IllegalArgumentException(
                    "Informe a especie do animal."
            );
        }

        if (pet.getCliente() == null
                || pet.getCliente().getId() == null) {

            throw new IllegalArgumentException(
                    "Selecione o proprietario do animal."
            );
        }

        if (clienteRepository.buscarPorId(
                pet.getCliente().getId()) == null) {

            throw new IllegalArgumentException(
                    "O proprietario informado nao existe."
            );
        }

        pet.setNome(pet.getNome().trim());

        pet.setEspecie(pet.getEspecie().trim());

        if (pet.getRaca() != null) {
            pet.setRaca(pet.getRaca().trim());
        }
    }
}