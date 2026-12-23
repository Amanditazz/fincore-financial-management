package com.fincore.fincore.repository;

import com.fincore.fincore.model.StatusTransacao;
import com.fincore.fincore.model.TipoTransacao;
import com.fincore.fincore.model.Transacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TransacaoRepository extends JpaRepository<Transacao, Long> {

    List<Transacao> findByStatus(StatusTransacao status);

    List<Transacao> findByTipo(TipoTransacao tipo);

    List<Transacao> findByTipoAndStatus(
            TipoTransacao tipo,
            StatusTransacao status
    );

    List<Transacao> findByStatusAndDataVencimentoBefore(
            StatusTransacao status,
            LocalDate dataReferencia
    );

    boolean existsByRecorrencia_IdAndDataVencimento(
            Long recorrenciaId,
            LocalDate dataVencimento
    );

    @Query("""
            SELECT t FROM Transacao t
            WHERE (:categoria IS NULL OR t.categoria = :categoria)
            AND t.tipo = :tipo
            AND t.status = :status
            AND t.dataLiquidacao BETWEEN :inicio AND :fim
            """)
    List<Transacao> buscarPorLiquidacaoNoPeriodo(
            @Param("categoria") String categoria,
            @Param("tipo") TipoTransacao tipo,
            @Param("status") StatusTransacao status,
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim
    );

    @Query("""
            SELECT t FROM Transacao t
            WHERE (:categoria IS NULL OR t.categoria = :categoria)
            AND t.tipo = :tipo
            AND t.status = :status
            AND t.dataVencimento BETWEEN :inicio AND :fim
            """)
    List<Transacao> buscarPorVencimentoNoPeriodo(
            @Param("categoria") String categoria,
            @Param("tipo") TipoTransacao tipo,
            @Param("status") StatusTransacao status,
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim
    );
}