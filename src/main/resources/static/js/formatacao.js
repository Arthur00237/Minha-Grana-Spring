/* formatacao.js – converte valores para o texto exibido na tela (R$, datas, %).
   Todo valor em dinheiro circula como número inteiro de CENTAVOS: assim 0,10 + 0,20
   dá exatamente 0,30 (com números decimais do JavaScript daria 0,30000000000000004). */
(function (MG) {
  'use strict';

  const formatoMoeda = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });
  const formatoNumero = new Intl.NumberFormat('pt-BR', { minimumFractionDigits: 2, maximumFractionDigits: 2 });

  MG.fmt = {
    /** 123456 -> "R$ 1.234,56" */
    reais(centavos) {
      return formatoMoeda.format(centavos / 100);
    },

    /** 123456 -> "1.234,56" (sem o R$, usado ao ajustar o campo de valor) */
    numero(centavos) {
      return formatoNumero.format(centavos / 100);
    },

    /** "2026-11-16" -> "16/11/2026" */
    dataBR(iso) {
      const [a, m, d] = iso.split('-');
      return `${d}/${m}/${a}`;
    },

    /** Data de hoje no formato ISO (usa o fuso do computador, não o UTC). */
    hojeISO() {
      const h = new Date();
      return `${h.getFullYear()}-${String(h.getMonth() + 1).padStart(2, '0')}-${String(h.getDate()).padStart(2, '0')}`;
    },

    hojeBR() {
      return MG.fmt.dataBR(MG.fmt.hojeISO());
    },

    /** Percentual da receita consumido pelas despesas, com 1 casa (mesma regra do Java). */
    percentualGasto(receitasCent, despesasCent) {
      if (receitasCent <= 0) return 0;
      return Math.floor((despesasCent * 1000) / receitasCent + 0.5) / 10;
    },

    /** 25 -> "25,0%" */
    percentual(valor) {
      return valor.toFixed(1).replace('.', ',') + '%';
    },
  };
})((window.MG = window.MG || {}));
