/* dashboard.js – página inicial: resumo, faixa "para onde foi a receita" e últimos lançamentos. */
(function (MG) {
  'use strict';

  const celulaValor = (l, td) => {
    td.append(MG.ui.el('span', { className: 'valor valor--' + l.tipo }, MG.fmt.reais(l.valorCent)));
  };

  const celulaTipo = (l, td) => {
    td.append(MG.ui.el('span', { className: 'tipo tipo--' + l.tipo }, l.tipo === 'receita' ? 'Receita' : 'Despesa'));
  };

  function preencherResumo(r) {
    document.getElementById('r-saldo').textContent = MG.fmt.reais(r.saldoCent);
    document.getElementById('r-saldo').classList.toggle('negativo', r.saldoCent < 0);
    document.getElementById('r-saldo-nota').textContent = r.saldoCent < 0 ? 'Saldo negativo: você gastou mais do que recebeu.' : '';
    document.getElementById('r-receitas').textContent = MG.fmt.reais(r.receitasCent);
    document.getElementById('r-despesas').textContent = MG.fmt.reais(r.despesasCent);
    document.getElementById('r-gasto').textContent = MG.fmt.percentual(r.percentualGasto);
  }

  /** Cada trecho da faixa é uma categoria; o que sobra da receita fica listrado. */
  function desenharRegua(resumo, categorias) {
    const raiz = document.getElementById('regua');
    raiz.replaceChildren();

    if (resumo.receitasCent === 0 && resumo.despesasCent === 0) {
      raiz.append(MG.ui.vazio('Cadastre uma receita e uma despesa para ver para onde vai o seu dinheiro.', { href: 'receitas.html', texto: 'Cadastrar receita' }));
      return;
    }

    // Com déficit, a faixa representa o total gasto (100%); senão, a receita.
    const base = Math.max(resumo.receitasCent, resumo.despesasCent);
    const pct = (c) => (c / base) * 100;

    const regua = MG.ui.el('div', { className: 'regua', role: 'img' });
    const itens = [];
    const trechos = categorias.map((c) => {
      const t = MG.ui.el('div', { className: 'regua__trecho', style: `--cor: var(--cat-${c.cor})`, dataset: { largura: pct(c.totalCent).toFixed(3) } });
      regua.append(t);
      itens.push({ cor: c.cor, nome: c.nome, texto: MG.fmt.percentual(pct(c.totalCent)), valor: MG.fmt.reais(c.totalCent) });
      return t;
    });
    const sobra = resumo.saldoCent > 0 ? resumo.saldoCent : 0;
    if (sobra > 0) {
      regua.append(MG.ui.el('div', { className: 'regua__sobra' }));
      itens.push({ cor: 0, nome: 'Sobrou', texto: MG.fmt.percentual(pct(sobra)), valor: MG.fmt.reais(sobra) });
    }
    regua.setAttribute('aria-label', 'Divisão da receita: ' + itens.map((i) => `${i.nome} ${i.texto}`).join(', ') + '.');

    const legenda = MG.ui.el('ul', { className: 'regua__legenda' }, itens.map((i) =>
      MG.ui.el('li', {},
        MG.ui.el('span', { className: 'cor' + (i.cor === 0 ? ' cor--sobra' : ''), style: i.cor ? `--cor: var(--cat-${i.cor})` : '' }),
        MG.ui.el('span', {}, i.nome),
        MG.ui.el('span', { className: 'pct valor' }, `${i.texto} (${i.valor})`))));

    raiz.append(regua, legenda);
    if (resumo.saldoCent < 0) {
      raiz.append(MG.ui.el('p', { className: 'regua__aviso' }, `As despesas passaram da receita em ${MG.fmt.reais(-resumo.saldoCent)}.`));
    }

    // Único movimento da página: os trechos crescem até a largura certa, uma vez.
    requestAnimationFrame(() => requestAnimationFrame(() => {
      trechos.forEach((t) => { t.style.width = t.dataset.largura + '%'; });
    }));
  }

  async function iniciar() {
    const [resumo, categorias, ultimos] = await Promise.all([
      MG.api.resumo(), MG.api.totalPorCategoria(), MG.api.ultimosLancamentos(5),
    ]);
    preencherResumo(resumo);
    desenharRegua(resumo, categorias);

    MG.tabela.criar({
      raiz: document.getElementById('ultimos'),
      legenda: 'Últimos lançamentos',
      ordem: null,
      colunas: [
        { chave: 'dataISO', rotulo: 'Data', ordenar: false, texto: (l) => MG.fmt.dataBR(l.dataISO) },
        { chave: 'descricao', rotulo: 'Descrição', ordenar: false },
        { chave: 'tipo', rotulo: 'Tipo', ordenar: false, celula: celulaTipo },
        { chave: 'valorCent', rotulo: 'Valor', classe: 'num', ordenar: false, celula: celulaValor },
      ],
      vazio: { texto: 'Nenhum lançamento ainda. Cadastre a primeira receita ou despesa.', link: { href: 'receitas.html', texto: 'Cadastrar receita' } },
    }).atualizar(ultimos);
  }

  document.addEventListener('DOMContentLoaded', iniciar);
})((window.MG = window.MG || {}));
