
package com.fincore.fincore.controller;

import com.fincore.fincore.model.Recorrencia;
import com.fincore.fincore.model.Transacao;
import com.fincore.fincore.service.RecorrenciaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/recorrencias")
public class RecorrenciaController {

    private final RecorrenciaService recorrenciaService;

    public RecorrenciaController(RecorrenciaService recorrenciaService) {
        this.recorrenciaService = recorrenciaService;
    }

    @PostMapping
    public ResponseEntity<Recorrencia> cadastrar(
            @Valid @RequestBody Recorrencia recorrencia) {

        Recorrencia salva = recorrenciaService.cadastrar(recorrencia);

        return ResponseEntity.status(HttpStatus.CREATED).body(salva);
    }

    @GetMapping("/{id}")
    public Recorrencia buscarPorId(@PathVariable Long id) {
        return recorrenciaService.buscarPorId(id);
    }

    @PostMapping("/{id}/gerar")
    public List<Transacao> gerarTransacoes(
            @PathVariable Long id,
            @RequestParam LocalDate inicioPeriodo,
            @RequestParam LocalDate fimPeriodo) {

        return recorrenciaService.gerarTransacoes(
                id,
                inicioPeriodo,
                fimPeriodo
        );
    }
}
