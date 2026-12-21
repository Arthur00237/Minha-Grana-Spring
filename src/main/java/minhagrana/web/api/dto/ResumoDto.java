package minhagrana.web.api.dto;

import minhagrana.servico.ResumoFinanceiro;

/** Totais do período. percentualGasto tem uma casa decimal (ex.: 53.9). */
public record ResumoDto(long receitasCent, long despesasCent, long saldoCent,
                        double percentualGasto, int quantidade) {

    public static ResumoDto de(ResumoFinanceiro r, int quantidade) {
        return new ResumoDto(Dinheiro.paraCentavos(r.totalReceitas()),
                Dinheiro.paraCentavos(r.totalDespesas()),
                Dinheiro.paraCentavos(r.saldo()),
                r.percentualGasto().doubleValue(), quantidade);
    }
}
