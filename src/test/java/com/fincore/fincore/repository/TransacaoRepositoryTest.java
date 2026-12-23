package com.fincore.fincore.repository;

import com.fincore.fincore.repository.TransacaoRepository;
import com.fincore.fincore.model.StatusTransacao;
import com.fincore.fincore.model.TipoTransacao;
import com.fincore.fincore.model.Transacao;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:sqlite:./fincore-test.db",
        "spring.datasource.driver-class-name=org.sqlite.JDBC",
        "spring.jpa.database-platform=org.hibernate.community.dialect.SQLiteDialect",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class TransacaoRepositoryTest {

    @Autowired
    private TransacaoRepository transacaoRepository;

    @Test
    void deveBuscarReceitasLiquidadasNoPeriodo() {

        LocalDate inicio = LocalDate.of(2026, 12, 1);
        LocalDate fim = LocalDate.of(2026, 12, 31);

        Transacao receita = new Transacao(
                "Salário",
                "Trabalho",
                TipoTransacao.RECEITA,
                new BigDecimal("3000.00"),
                LocalDate.of(2026, 12, 5),
                StatusTransacao.LIQUIDADO,
                LocalDate.of(2026, 12, 5),
                null
        );

        transacaoRepository.save(receita);

        List<Transacao> resultado =
                transacaoRepository.buscarPorLiquidacaoNoPeriodo(
                        null,
                        TipoTransacao.RECEITA,
                        StatusTransacao.LIQUIDADO,
                        inicio,
                        fim
                );

        assertEquals(1, resultado.size());
        assertEquals("Salário", resultado.get(0).getDescricao());
    }

    @Test
    void deveBuscarReceitasLiquidadasPorCategoria() {

        LocalDate inicio = LocalDate.of(2026, 12, 1);
        LocalDate fim = LocalDate.of(2026, 12, 31);

        Transacao receita = new Transacao(
                "Salário",
                "Trabalho",
                TipoTransacao.RECEITA,
                new BigDecimal("3000.00"),
                LocalDate.of(2026, 12, 5),
                StatusTransacao.LIQUIDADO,
                LocalDate.of(2026, 12, 5),
                null
        );

        transacaoRepository.save(receita);

        List<Transacao> resultado =
                transacaoRepository.buscarPorLiquidacaoNoPeriodo(
                        "Trabalho",
                        TipoTransacao.RECEITA,
                        StatusTransacao.LIQUIDADO,
                        inicio,
                        fim
                );

        assertEquals(1, resultado.size());
        assertEquals("Trabalho", resultado.get(0).getCategoria());
    }
    @Test
    void naoDeveBuscarReceitasLiquidadasForaDoPeriodo() {

        LocalDate inicio = LocalDate.of(2026, 12, 1);
        LocalDate fim = LocalDate.of(2026, 12, 31);

        Transacao receita = new Transacao(
                "Salário",
                "Trabalho",
                TipoTransacao.RECEITA,
                new BigDecimal("3000.00"),
                LocalDate.of(2027, 1, 5),
                StatusTransacao.LIQUIDADO,
                LocalDate.of(2027, 1, 5),
                null
        );

        transacaoRepository.save(receita);

        List<Transacao> resultado =
                transacaoRepository.buscarPorLiquidacaoNoPeriodo(
                        null,
                        TipoTransacao.RECEITA,
                        StatusTransacao.LIQUIDADO,
                        inicio,
                        fim
                );

        assertTrue(resultado.isEmpty());
    }

    @Test
    void naoDeveBuscarDespesasQuandoFiltrarReceitas() {

        LocalDate inicio = LocalDate.of(2026, 12, 1);
        LocalDate fim = LocalDate.of(2026, 12, 31);

        Transacao despesa = new Transacao(
                "Aluguel",
                "Moradia",
                TipoTransacao.DESPESA,
                new BigDecimal("1200.00"),
                LocalDate.of(2026, 12, 5),
                StatusTransacao.LIQUIDADO,
                LocalDate.of(2026, 12, 5),
                null
        );

        transacaoRepository.save(despesa);

        List<Transacao> resultado =
                transacaoRepository.buscarPorLiquidacaoNoPeriodo(
                        null,
                        TipoTransacao.RECEITA,
                        StatusTransacao.LIQUIDADO,
                        inicio,
                        fim
                );

        assertTrue(resultado.isEmpty());
    }
    @Test
    void naoDeveBuscarTransacoesPendentesQuandoFiltrarLiquidadas() {

        LocalDate inicio = LocalDate.of(2026, 12, 1);
        LocalDate fim = LocalDate.of(2026, 12, 31);

        Transacao receita = new Transacao(
                "Salário",
                "Trabalho",
                TipoTransacao.RECEITA,
                new BigDecimal("3000.00"),
                LocalDate.of(2026, 12, 5),
                StatusTransacao.PENDENTE,
                null,
                null
        );

        transacaoRepository.save(receita);

        List<Transacao> resultado =
                transacaoRepository.buscarPorLiquidacaoNoPeriodo(
                        null,
                        TipoTransacao.RECEITA,
                        StatusTransacao.LIQUIDADO,
                        inicio,
                        fim
                );

        assertTrue(resultado.isEmpty());
    }
    @Test
    void deveBuscarDespesasPendentesNoPeriodo() {

        LocalDate inicio = LocalDate.of(2026, 12, 1);
        LocalDate fim = LocalDate.of(2026, 12, 31);

        Transacao despesa = new Transacao(
                "Aluguel",
                "Moradia",
                TipoTransacao.DESPESA,
                new BigDecimal("1200.00"),
                LocalDate.of(2026, 12, 10),
                StatusTransacao.PENDENTE,
                null,
                null
        );

        transacaoRepository.save(despesa);

        List<Transacao> resultado =
                transacaoRepository.buscarPorVencimentoNoPeriodo(
                        null,
                        TipoTransacao.DESPESA,
                        StatusTransacao.PENDENTE,
                        inicio,
                        fim
                );

        assertEquals(1, resultado.size());
        assertEquals("Aluguel", resultado.get(0).getDescricao());
    }
    @Test
    void naoDeveBuscarTransacoesComVencimentoForaDoPeriodo() {

        LocalDate inicio = LocalDate.of(2026, 12, 1);
        LocalDate fim = LocalDate.of(2026, 12, 31);

        Transacao despesa = new Transacao(
                "Aluguel",
                "Moradia",
                TipoTransacao.DESPESA,
                new BigDecimal("1200.00"),
                LocalDate.of(2027, 1, 10),
                StatusTransacao.PENDENTE,
                null,
                null
        );

        transacaoRepository.save(despesa);

        List<Transacao> resultado =
                transacaoRepository.buscarPorVencimentoNoPeriodo(
                        null,
                        TipoTransacao.DESPESA,
                        StatusTransacao.PENDENTE,
                        inicio,
                        fim
                );

        assertTrue(resultado.isEmpty());
    }
}