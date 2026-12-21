/* tabela.js – tabela com busca por texto e ordenação ao clicar no título da coluna.
   No celular, o CSS transforma cada linha em um cartão (usa o atributo data-label). */
(function (MG) {
  'use strict';

  /**
   * opcoes.raiz     elemento onde a tabela será desenhada
   * opcoes.legenda  texto lido por leitores de tela (<caption>)
   * opcoes.colunas  lista de { chave, rotulo, classe, ordenar, valor(linha), texto(linha), celula(linha, td) }
   * opcoes.busca    <input type="search"> opcional
   * opcoes.vazio    { texto, link } mostrado quando não há dados
   * opcoes.ordem    { chave, dir } inicial
   */
  function criar(opcoes) {
    let dados = [];
    let ordem = opcoes.ordem || null;
    let termo = '';

    const status = MG.ui.el('p', { className: 'tabela-status', role: 'status', 'aria-live': 'polite' });

    function valorDe(col, linha) {
      return col.valor ? col.valor(linha) : linha[col.chave];
    }

    function textoDe(col, linha) {
      return col.texto ? col.texto(linha) : String(valorDe(col, linha));
    }

    function filtrar() {
      if (!termo) return dados.slice();
      const t = MG.api.semAcento(termo.trim());
      return dados.filter((l) =>
        opcoes.colunas.some((c) => MG.api.semAcento(textoDe(c, l)).includes(t)));
    }

    function ordenar(lista) {
      if (!ordem) return lista;
      const col = opcoes.colunas.find((c) => c.chave === ordem.chave);
      const sinal = ordem.dir === 'asc' ? 1 : -1;
      return lista.sort((a, b) => {
        const x = valorDe(col, a), y = valorDe(col, b);
        const r = typeof x === 'number' && typeof y === 'number'
          ? x - y
          : String(x).localeCompare(String(y), 'pt-BR', { sensitivity: 'base' });
        return r * sinal;
      });
    }

    function desenhar() {
      opcoes.raiz.replaceChildren();
      if (dados.length === 0) {
        opcoes.raiz.append(MG.ui.vazio(opcoes.vazio.texto, opcoes.vazio.link));
        status.textContent = '';
        return;
      }
      const linhas = ordenar(filtrar());

      const cabecalho = MG.ui.el('tr', {}, opcoes.colunas.map((c) => {
        const th = MG.ui.el('th', { scope: 'col', className: c.classe || '' });
        if (c.ordenar === false) {
          th.textContent = c.rotulo;
        } else {
          const ativa = ordem && ordem.chave === c.chave;
          th.setAttribute('aria-sort', ativa ? (ordem.dir === 'asc' ? 'ascending' : 'descending') : 'none');
          const botao = MG.ui.el('button', { type: 'button' }, c.rotulo);
          botao.addEventListener('click', () => {
            ordem = ativa && ordem.dir === 'asc' ? { chave: c.chave, dir: 'desc' } : { chave: c.chave, dir: 'asc' };
            desenhar();
            const novo = opcoes.raiz.querySelector(`th:nth-child(${opcoes.colunas.indexOf(c) + 1}) button`);
            if (novo) novo.focus(); // mantém o foco no botão depois de redesenhar
          });
          th.append(botao);
        }
        return th;
      }));

      const corpo = MG.ui.el('tbody', {}, linhas.map((l) =>
        MG.ui.el('tr', {}, opcoes.colunas.map((c) => {
          const td = MG.ui.el('td', { className: c.classe || '', dataset: { label: c.rotulo } });
          if (c.celula) c.celula(l, td); else td.textContent = textoDe(c, l);
          return td;
        }))));

      const tabela = MG.ui.el('table', { className: 'tabela' },
        MG.ui.el('caption', {}, opcoes.legenda),
        MG.ui.el('thead', {}, cabecalho),
        corpo);

      opcoes.raiz.append(MG.ui.el('div', { className: 'tabela-envoltorio' }, tabela));
      if (linhas.length === 0) {
        opcoes.raiz.append(MG.ui.el('p', { className: 'tabela-status' }, `Nenhum resultado para "${termo}".`));
      }
      opcoes.raiz.append(status);
      status.textContent = termo
        ? `Mostrando ${linhas.length} de ${dados.length}.`
        : `${dados.length} ${dados.length === 1 ? 'item' : 'itens'}.`;
    }

    if (opcoes.busca) {
      opcoes.busca.addEventListener('input', () => {
        termo = opcoes.busca.value;
        desenhar();
      });
    }

    return {
      atualizar(novosDados) {
        dados = novosDados;
        desenhar();
      },
    };
  }

  MG.tabela = { criar };
})((window.MG = window.MG || {}));
