package br.edu.ifrs.petmanager.persistencia;

import br.edu.ifrs.petmanager.model.Servico;
import br.edu.ifrs.petmanager.persistencia.JPAUtil;
import br.edu.ifrs.petmanager.service.ServicoService;
import java.math.BigDecimal;

public class TesteServicoService {

    public static void main(String[] args) {

        ServicoService service = new ServicoService();

        try {

            Servico servico = new Servico(
                    "Banho",
                    "Banho completo do animal",
                    new BigDecimal("-50.00")
            );

            service.salvar(servico);

            System.out.println(
                    "Servico cadastrado com sucesso!"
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