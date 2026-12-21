/* relatorios.js – relatório com filtros de tipo e período, resumo e total por categoria. */
(function (MG) {
  'use strict';

  let tabela;

  function desenharBarras(categorias, resumo) {
    const raiz = document.getElementById('barras');
    raiz.replaceChildren();
    if (categorias.length === 0) {
      raiz.append(MG.ui.vazio('Nenhuma despesa neste filtro.'));
      return;
    }
    const maior = categorias[0].totalCent;
    raiz.append(MG.ui.el('ul', { className: 'barras' }, categorias.map((c) =>
      MG.ui.el('li', {},
        MG.ui.el('div', { className: 'barras__linha' },
          MG.ui.el('span', {}, MG.ui.el('span', { className: 'cor', style: `--cor: var(--cat-${c.cor})` }), c.nome),
          MG.ui.el('span', { className: 'valor' },
            `${MG.fmt.reais(c.totalCent)} (${MG.fmt.percentual(resumo.despesasCent ? (c.totalCent / resumo.despesasCent) * 100 : 0)})`)),
        MG.ui.el('div', { className: 'barras__trilho', 'aria-hidden': 'true' },
          MG.ui.el('div', { className: 'barras__preenchimento', style: `--cor: var(--cat-${c.cor}); width: ${(c.totalCent / maior) * 100}%` }))))));
  }

  async function gerar(filtro) {
    const [resumo, lancamentos, categorias] = await Promise.all([
      MG.api.resumo(filtro), MG.api.listarLancamentos(filtro), MG.api.totalPorCategoria(filtro),
    ]);
    const saldo = document.getElementById('r-saldo');
    saldo.textContent = MG.fmt.reais(resumo.saldoCent);
    saldo.classList.toggle('negativo', resumo.saldoCent < 0);
    document.getElementById('r-receitas').textContent = MG.fmt.reais(resumo.receitasCent);
    document.getElementById('r-despesas').textContent = MG.fmt.reais(resumo.despesasCent);
    document.getElementById('r-gasto').textContent = MG.fmt.percentual(resumo.percentualGasto);
    tabela.atualizar(lancamentos);
    desenharBarras(categorias, resumo);
  }

  function iniciar() {
    const form = document.getElementById('form-filtro');
    MG.val.mascaraData(form.elements.de);
    MG.val.mascaraData(form.elements.ate);
    MG.val.limparAoDigitar(form);

    tabela = MG.tabela.criar({
      raiz: document.getElementById('lista'),
      legenda: 'Lançamentos do relatório',
      ordem: { chave: 'dataISO', dir: 'desc' },
      colunas: [
        { chave: 'dataISO', rotulo: 'Data', texto: (l) => MG.fmt.dataBR(l.dataISO) },
        { chave: 'descricao', rotulo: 'Descrição' },
        { chave: 'detalhe', rotulo: 'Categoria/Origem' },
        { chave: 'tipo', rotulo: 'Tipo',
          celula: (l, td) => td.append(MG.ui.el('span', { className: 'tipo tipo--' + l.tipo }, l.tipo === 'receita' ? 'Receita' : 'Despesa')) },
        { chave: 'valorCent', rotulo: 'Valor', classe: 'num',
          texto: (l) => MG.fmt.reais(l.valorCent),
          celula: (l, td) => td.append(MG.ui.el('span', { className: 'valor valor--' + l.tipo }, MG.fmt.reais(l.valorCent))) },
      ],
      vazio: { texto: 'Nenhum lançamento neste filtro. Mude o tipo ou o período, ou cadastre novos lançamentos.', link: { href: 'receitas.html', texto: 'Cadastrar receita' } },
    });

    form.addEventListener('submit', (ev) => {
      ev.preventDefault();
      MG.val.limparTodos(form);
      const r = MG.val.validar(form, {
        tipo: (v) => ({ valor: v }),
        de: MG.val.dataOpcional,
        ate: MG.val.dataOpcional,
      });
      if (!r.ok) return;
      if (r.valores.de && r.valores.ate && r.valores.de > r.valores.ate) {
        MG.val.mostrarErro(form.elements.ate, 'A data final não pode ser anterior à data inicial.');
        form.elements.ate.focus();
        return;
      }
      gerar({ tipo: r.valores.tipo, de: r.valores.de, ate: r.valores.ate });
    });

    form.addEventListener('reset', () => {
      MG.val.limparTodos(form);
      setTimeout(() => gerar({}), 0);
    });

    gerar({});
  }

  document.addEventListener('DOMContentLoaded', iniciar);
})((window.MG = window.MG || {}));
