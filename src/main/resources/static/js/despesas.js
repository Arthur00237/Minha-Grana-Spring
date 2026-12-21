/* despesas.js – cadastro e lista de despesas. */
(function (MG) {
  'use strict';

  let tabela;

  async function recarregar() {
    tabela.atualizar(await MG.api.listarDespesas());
  }

  async function carregarCategorias(select) {
    const categorias = await MG.api.listarCategorias();
    select.replaceChildren(MG.ui.el('option', { value: '' }, 'Selecione uma categoria'));
    categorias.forEach((c) => select.append(MG.ui.el('option', { value: String(c.id) }, c.nome)));
    if (categorias.length === 0) {
      document.getElementById('sem-categoria').hidden = false;
    }
  }

  async function iniciar() {
    const form = document.getElementById('form-despesa');
    const campoData = form.elements.data;

    campoData.value = MG.fmt.hojeBR();
    MG.val.mascaraData(campoData);
    MG.val.ajustarValorAoSair(form.elements.valor);
    MG.val.limparAoDigitar(form);

    tabela = MG.tabela.criar({
      raiz: document.getElementById('lista'),
      legenda: 'Despesas cadastradas',
      busca: document.getElementById('busca'),
      ordem: { chave: 'dataISO', dir: 'desc' },
      colunas: [
        { chave: 'dataISO', rotulo: 'Data', texto: (l) => MG.fmt.dataBR(l.dataISO) },
        { chave: 'descricao', rotulo: 'Descrição' },
        { chave: 'detalhe', rotulo: 'Categoria',
          celula: (l, td) => td.append(MG.ui.el('span', {}, MG.ui.el('span', { className: 'cor', style: `--cor: var(--cat-${l.cor})` }), l.detalhe)) },
        { chave: 'valorCent', rotulo: 'Valor', classe: 'num',
          texto: (l) => MG.fmt.reais(l.valorCent),
          celula: (l, td) => td.append(MG.ui.el('span', { className: 'valor valor--despesa' }, MG.fmt.reais(l.valorCent))) },
      ],
      vazio: { texto: 'Nenhuma despesa cadastrada ainda. Use o formulário acima para registrar a primeira.' },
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
        categoria: MG.val.escolha('Escolha uma categoria.'),
      });
      if (!r.ok) return;

      try {
        await MG.api.cadastrarDespesa({
          descricao: r.valores.descricao, valorCent: r.valores.valor,
          dataISO: r.valores.data, categoriaId: parseInt(r.valores.categoria, 10),
        });
      } catch (e) {
        if (!(e instanceof MG.api.ErroNegocio)) throw e;
        MG.val.erroGeral(form, e.message);
        return;
      }
      MG.ui.aviso(`Despesa salva: ${r.valores.descricao}, ${MG.fmt.reais(r.valores.valor)}.`);
      form.reset();
      form.elements.descricao.focus();
      await recarregar();
    });

    await carregarCategorias(form.elements.categoria);
    await recarregar();
  }

  document.addEventListener('DOMContentLoaded', iniciar);
})((window.MG = window.MG || {}));
