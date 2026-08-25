package br.com.senai.vendas.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record VendaResumo(
        int id,
        LocalDateTime data,
        String cliente,
        String formaPagamento,
        BigDecimal valorTotal
) {
}
