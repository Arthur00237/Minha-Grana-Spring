package minhagrana.servico;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Totais financeiros calculados uma única vez em {@link RelatorioServico}
 * (antes o cálculo estava duplicado em quatro lugares).
 */
public record ResumoFinanceiro(BigDecimal totalReceitas, BigDecimal totalDespesas) {

    public ResumoFinanceiro {
        Objects.requireNonNull(totalReceitas, "totalReceitas");
        Objects.requireNonNull(totalDespesas, "totalDespesas");
    }

    public BigDecimal saldo() {
        return totalReceitas.subtract(totalDespesas);
    }

    /**
     * Percentual da receita já consumido pelas despesas, com uma casa decimal
     * (ex.: receitas 2500 e despesas 625 resultam em 25.0). Sem receitas o
     * resultado é 0.0, evitando divisão por zero. Pode passar de 100 quando
     * o saldo é negativo. Regra nova, usada no dashboard e no relatório web.
     */
    public BigDecimal percentualGasto() {
        if (totalReceitas.signum() == 0) {
            return BigDecimal.ZERO.setScale(1);
        }
        return totalDespesas.multiply(BigDecimal.valueOf(100))
                .divide(totalReceitas, 1, RoundingMode.HALF_UP);
    }
}
