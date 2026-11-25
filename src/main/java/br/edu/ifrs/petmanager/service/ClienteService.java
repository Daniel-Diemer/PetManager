package br.edu.ifrs.petmanager.service;

import br.edu.ifrs.petmanager.model.Cliente;
import br.edu.ifrs.petmanager.repository.ClienteRepository;
import java.util.List;
import java.util.Objects;

public class ClienteService {

    private final ClienteRepository repository =
            new ClienteRepository();

    public void salvar(Cliente cliente) {

        validar(cliente);

        repository.salvar(cliente);
    }

    public void atualizar(Cliente cliente) {

        if (cliente == null || cliente.getId() == null) {
            throw new IllegalArgumentException(
                    "Selecione um cliente para editar."
            );
        }

        validar(cliente);

        repository.atualizar(cliente);
    }

    public void excluir(Long id) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "Selecione um cliente para excluir."
            );
        }

        repository.excluir(id);
    }

    public List<Cliente> listarTodos() {

        return repository.listarTodos();
    }

    public Cliente buscarPorId(Long id) {

        return repository.buscarPorId(id);
    }

    public List<Cliente> pesquisar(String texto) {

        String termo = texto == null
                ? "" : texto.trim().toLowerCase();

        return repository.listarTodos()
                .stream()
                .filter(c ->
                        c.getNome().toLowerCase().contains(termo)
                        || c.getCpf().contains(termo)
                        || c.getTelefone().contains(termo)
                )
                .toList();
    }

    private void validar(Cliente cliente) {

        if (cliente == null) {
            throw new IllegalArgumentException(
                    "Cliente invalido."
            );
        }

        if (cliente.getNome() == null
                || cliente.getNome().isBlank()) {

            throw new IllegalArgumentException(
                    "Informe o nome do cliente."
            );
        }

        if (cliente.getCpf() == null
                || cliente.getCpf().isBlank()) {

            throw new IllegalArgumentException(
                    "Informe o CPF do cliente."
            );
        }

        String cpf = cliente.getCpf()
                .replaceAll("[^0-9]", "");

        if (!validarCpf(cpf)) {
            throw new IllegalArgumentException(
                    "CPF invalido."
            );
        }

        cliente.setCpf(cpf);

        boolean cpfDuplicado = repository.listarTodos()
                .stream()
                .anyMatch(c ->
                        c.getCpf().equals(cpf)
                        && !Objects.equals(
                                c.getId(), cliente.getId()
                        )
                );

        if (cpfDuplicado) {
            throw new IllegalArgumentException(
                    "Este CPF ja esta cadastrado."
            );
        }

        if (cliente.getTelefone() == null
                || cliente.getTelefone().isBlank()) {

            throw new IllegalArgumentException(
                    "Informe o telefone do cliente."
            );
        }

        String telefone = cliente.getTelefone()
                .replaceAll("[^0-9]", "");

        if (telefone.length() != 10
                && telefone.length() != 11) {

            throw new IllegalArgumentException(
                    "Telefone invalido."
            );
        }

        cliente.setTelefone(telefone);

        if (cliente.getEmail() != null
                && !cliente.getEmail().isBlank()
                && !cliente.getEmail().matches(
                        "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"
                )) {

            throw new IllegalArgumentException(
                    "E-mail invalido."
            );
        }

        cliente.setNome(cliente.getNome().trim());
    }

    private boolean validarCpf(String cpf) {

        if (cpf.length() != 11
                || cpf.matches("(\\d)\\1{10}")) {

            return false;
        }

        int soma = 0;

        for (int i = 0; i < 9; i++) {
            soma += (cpf.charAt(i) - '0') * (10 - i);
        }

        int primeiroDigito = 11 - (soma % 11);

        if (primeiroDigito >= 10) {
            primeiroDigito = 0;
        }

        soma = 0;

        for (int i = 0; i < 10; i++) {
            soma += (cpf.charAt(i) - '0') * (11 - i);
        }

        int segundoDigito = 11 - (soma % 11);

        if (segundoDigito >= 10) {
            segundoDigito = 0;
        }

        return primeiroDigito == cpf.charAt(9) - '0'
                && segundoDigito == cpf.charAt(10) - '0';
    }
}