package com.fincore.fincore.dto;

import java.math.BigDecimal;

public class FluxoCaixa {

    private BigDecimal totalReceitasRealizadas;
    private BigDecimal totalDespesasRealizadas;
    private BigDecimal saldoRealizado;

    private BigDecimal totalReceitasPendentes;
    private BigDecimal totalDespesasPendentes;
    private BigDecimal saldoProjetado;

    public FluxoCaixa(
            BigDecimal totalReceitasRealizadas,
            BigDecimal totalDespesasRealizadas,
            BigDecimal saldoRealizado,
            BigDecimal totalReceitasPendentes,
            BigDecimal totalDespesasPendentes,
            BigDecimal saldoProjetado) {

        this.totalReceitasRealizadas = totalReceitasRealizadas;
        this.totalDespesasRealizadas = totalDespesasRealizadas;
        this.saldoRealizado = saldoRealizado;
        this.totalReceitasPendentes = totalReceitasPendentes;
        this.totalDespesasPendentes = totalDespesasPendentes;
        this.saldoProjetado = saldoProjetado;
    }

    public BigDecimal getTotalReceitasRealizadas() {
        return totalReceitasRealizadas;
    }

    public BigDecimal getTotalDespesasRealizadas() {
        return totalDespesasRealizadas;
    }

    public BigDecimal getSaldoRealizado() {
        return saldoRealizado;
    }

    public BigDecimal getTotalReceitasPendentes() {
        return totalReceitasPendentes;
    }

    public BigDecimal getTotalDespesasPendentes() {
        return totalDespesasPendentes;
    }

    public BigDecimal getSaldoProjetado() {
        return saldoProjetado;
    }
}