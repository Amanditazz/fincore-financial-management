package com.fincore.fincore.repository;

import com.fincore.fincore.model.StatusTransacao;
import java.util.List;
import com.fincore.fincore.model.Transacao;
import org.springframework.data.jpa.repository.JpaRepository;
import com.fincore.fincore.model.TipoTransacao;
import java.time.LocalDate;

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
}