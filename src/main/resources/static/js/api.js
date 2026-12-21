/* api.js – cliente da API REST do Spring (etapa 9).
   Na etapa 8 este arquivo simulava o servidor com localStorage. Agora cada função
   faz uma chamada HTTP com fetch e devolve os mesmos formatos de dados, por isso
   as páginas não mudaram. Valores em dinheiro trafegam em centavos (inteiros).

   Endpoints:
     GET/POST   /api/categorias        GET /api/categorias/totais     DELETE /api/categorias/{id}
     GET/POST   /api/receitas          GET/POST /api/despesas
     GET        /api/lancamentos?tipo=&de=&ate=
     GET        /api/resumo?tipo=&de=&ate=
     GET        /api/relatorios/categorias?tipo=&de=&ate=                                      */
(function (MG) {
  'use strict';

  /** Erro com mensagem pronta para mostrar à pessoa (regra de negócio ou falha de rede/servidor). */
  class ErroNegocio extends Error {}

  async function pedir(metodo, url, corpo) {
    let resposta;
    try {
      resposta = await fetch(url, {
        method: metodo,
        headers: { Accept: 'application/json', 'Content-Type': 'application/json' },
        body: corpo === undefined ? undefined : JSON.stringify(corpo),
      });
    } catch (e) {
      throw new ErroNegocio('Não foi possível falar com o servidor. Confira a conexão e tente de novo.');
    }
    if (resposta.status === 204) return null;
    let dados = null;
    try { dados = await resposta.json(); } catch (e) { /* resposta sem JSON */ }
    if (!resposta.ok) {
      throw new ErroNegocio((dados && dados.mensagem) || `Erro inesperado no servidor (código ${resposta.status}).`);
    }
    return dados;
  }

  function consulta(filtro) {
    const f = filtro || {};
    const p = new URLSearchParams();
    if (f.tipo && f.tipo !== 'todos') p.set('tipo', f.tipo);
    if (f.de) p.set('de', f.de);
    if (f.ate) p.set('ate', f.ate);
    const texto = p.toString();
    return texto ? `?${texto}` : '';
  }

  /** Para buscar ignorando acentos e maiúsculas. */
  function semAcento(texto) {
    return String(texto).normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase();
  }

  MG.api = {
    ErroNegocio,
    semAcento,

    listarCategorias: () => pedir('GET', '/api/categorias'),
    categoriasComTotais: () => pedir('GET', '/api/categorias/totais'),
    cadastrarCategoria: (nome) => pedir('POST', '/api/categorias', { nome }),
    excluirCategoria: (id) => pedir('DELETE', `/api/categorias/${encodeURIComponent(id)}`),

    listarReceitas: () => pedir('GET', '/api/receitas'),
    cadastrarReceita: (d) => pedir('POST', '/api/receitas',
      { descricao: d.descricao, valorCent: d.valorCent, dataISO: d.dataISO, origem: d.origem }),

    listarDespesas: () => pedir('GET', '/api/despesas'),
    cadastrarDespesa: (d) => pedir('POST', '/api/despesas',
      { descricao: d.descricao, valorCent: d.valorCent, dataISO: d.dataISO, categoriaId: d.categoriaId }),

    /** Lançamentos do mais recente para o mais antigo, com filtro opcional. */
    listarLancamentos: (filtro) => pedir('GET', `/api/lancamentos${consulta(filtro)}`),
    async ultimosLancamentos(limite) {
      return (await pedir('GET', '/api/lancamentos')).slice(0, limite);
    },

    resumo: (filtro) => pedir('GET', `/api/resumo${consulta(filtro)}`),
    totalPorCategoria: (filtro) => pedir('GET', `/api/relatorios/categorias${consulta(filtro)}`),
  };
})((window.MG = window.MG || {}));
