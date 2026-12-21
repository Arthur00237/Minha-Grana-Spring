/* receitas.js – cadastro e lista de receitas. */
(function (MG) {
  'use strict';

  let tabela;

  async function recarregar() {
    tabela.atualizar(await MG.api.listarReceitas());
  }

  function iniciar() {
    const form = document.getElementById('form-receita');
    const campoData = form.elements.data;

    campoData.value = MG.fmt.hojeBR();
    MG.val.mascaraData(campoData);
    MG.val.ajustarValorAoSair(form.elements.valor);
    MG.val.limparAoDigitar(form);

    tabela = MG.tabela.criar({
      raiz: document.getElementById('lista'),
      legenda: 'Receitas cadastradas',
      busca: document.getElementById('busca'),
      ordem: { chave: 'dataISO', dir: 'desc' },
      colunas: [
        { chave: 'dataISO', rotulo: 'Data', texto: (l) => MG.fmt.dataBR(l.dataISO) },
        { chave: 'descricao', rotulo: 'Descrição' },
        { chave: 'detalhe', rotulo: 'Origem' },
        { chave: 'valorCent', rotulo: 'Valor', classe: 'num',
          texto: (l) => MG.fmt.reais(l.valorCent),
          celula: (l, td) => td.append(MG.ui.el('span', { className: 'valor valor--receita' }, MG.fmt.reais(l.valorCent))) },
      ],
      vazio: { texto: 'Nenhuma receita cadastrada ainda. Use o formulário acima para registrar a primeira.' },
    });

    form.addEventListener('reset', () => {
      MG.val.limparTodos(form);
      setTimeout(() => { campoData.value = MG.fmt.hojeBR(); }, 0);
    });

    form.addEventListener('submit', async (ev) => {
      ev.preventDefault();
      MG.val.limparTodos(form);
      const r = MG.val.validar(form, {
        descricao: MG.val.texto('Informe a descrição.', 100),
        valor: MG.val.paraCentavos,
        data: MG.val.paraDataISO,
        origem: MG.val.texto('Informe a origem da receita.', 50),
      });
      if (!r.ok) return;

      try {
        await MG.api.cadastrarReceita({
          descricao: r.valores.descricao, valorCent: r.valores.valor,
          dataISO: r.valores.data, origem: r.valores.origem,
        });
      } catch (e) {
        if (!(e instanceof MG.api.ErroNegocio)) throw e;
        MG.val.erroGeral(form, e.message);
        return;
      }
      MG.ui.aviso(`Receita salva: ${r.valores.descricao}, ${MG.fmt.reais(r.valores.valor)}.`);
      form.reset();
      form.elements.descricao.focus();
      await recarregar();
    });

    recarregar();
  }

  document.addEventListener('DOMContentLoaded', iniciar);
})((window.MG = window.MG || {}));
