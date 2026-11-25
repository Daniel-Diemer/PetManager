package br.edu.ifrs.petmanager.service;

import br.edu.ifrs.petmanager.model.Servico;
import br.edu.ifrs.petmanager.repository.ServicoRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

public class ServicoService {

    private final ServicoRepository repository =
            new ServicoRepository();

    public void salvar(Servico servico) {

        validar(servico);

        repository.salvar(servico);
    }

    public void atualizar(Servico servico) {

        if (servico == null || servico.getId() == null) {
            throw new IllegalArgumentException(
                    "Selecione um servico para editar."
            );
        }

        validar(servico);

        repository.atualizar(servico);
    }

    public void excluir(Long id) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "Selecione um servico para excluir."
            );
        }

        repository.excluir(id);
    }

    public List<Servico> listarTodos() {

        return repository.listarTodos();
    }

    public Servico buscarPorId(Long id) {

        return repository.buscarPorId(id);
    }

    public List<Servico> pesquisar(String texto) {

        String termo = texto == null
                ? "" : texto.trim().toLowerCase(Locale.ROOT);

        return repository.listarTodos()
                .stream()
                .filter(s ->
                        s.getNome().toLowerCase(Locale.ROOT)
                                .contains(termo)

                        || (s.getDescricao() != null
                        && s.getDescricao().toLowerCase(Locale.ROOT)
                                .contains(termo))
                )
                .toList();
    }

    private void validar(Servico servico) {

        if (servico == null) {
            throw new IllegalArgumentException(
                    "Servico invalido."
            );
        }

        if (servico.getNome() == null
                || servico.getNome().isBlank()) {

            throw new IllegalArgumentException(
                    "Informe o nome do servico."
            );
        }

        if (servico.getPreco() == null) {

            throw new IllegalArgumentException(
                    "Informe o preco do servico."
            );
        }

        if (servico.getPreco().compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "O preco deve ser maior que zero."
            );
        }

        if (servico.getPreco().stripTrailingZeros().scale() > 2) {

            throw new IllegalArgumentException(
                    "O preco deve possuir no maximo duas casas decimais."
            );
        }

        if (servico.getPreco().compareTo(
                new BigDecimal("99999999.99")) > 0) {

            throw new IllegalArgumentException(
                    "O preco excede o valor permitido."
            );
        }

        servico.setNome(servico.getNome().trim());

        if (servico.getDescricao() != null) {
            servico.setDescricao(
                    servico.getDescricao().trim()
            );
        }

        servico.setPreco(servico.getPreco().setScale(2));
    }
}