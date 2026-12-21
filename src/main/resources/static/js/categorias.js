/* categorias.js – cadastro, lista e exclusão de categorias. */
(function (MG) {
  'use strict';

  let tabela;

  async function recarregar() {
    tabela.atualizar(await MG.api.categoriasComTotais());
  }

  async function excluir(categoria) {
    const sim = await MG.ui.confirmar({
      titulo: `Excluir a categoria "${categoria.nome}"?`,
      texto: 'Esta ação não pode ser desfeita.',
      confirmar: 'Excluir categoria',
      perigo: true,
    });
    if (!sim) return;
    try {
      await MG.api.excluirCategoria(categoria.id);
      MG.ui.aviso(`Categoria excluída: ${categoria.nome}.`);
    } catch (e) {
      if (!(e instanceof MG.api.ErroNegocio)) throw e;
      MG.ui.aviso(e.message, 'erro');
    }
    await recarregar();
  }

  function iniciar() {
    const form = document.getElementById('form-categoria');
    MG.val.limparAoDigitar(form);

    tabela = MG.tabela.criar({
      raiz: document.getElementById('lista'),
      legenda: 'Categorias cadastradas',
      ordem: { chave: 'nome', dir: 'asc' },
      colunas: [
        { chave: 'nome', rotulo: 'Categoria',
          celula: (c, td) => td.append(MG.ui.el('span', {}, MG.ui.el('span', { className: 'cor', style: `--cor: var(--cat-${c.cor})` }),
            MG.ui.el('span', { className: 'categoria-nome' }, c.nome))) },
        { chave: 'quantidade', rotulo: 'Despesas', classe: 'num',
          texto: (c) => String(c.quantidade) },
        { chave: 'totalCent', rotulo: 'Total gasto', classe: 'num',
          texto: (c) => MG.fmt.reais(c.totalCent),
          celula: (c, td) => td.append(MG.ui.el('span', { className: 'valor' }, MG.fmt.reais(c.totalCent))) },
        { chave: 'acao', rotulo: 'Ações', classe: 'num', ordenar: false,
          texto: () => '',
          celula: (c, td) => {
            const b = MG.ui.el('button', { type: 'button', className: 'btn btn--sec btn--sm', 'aria-label': `Excluir categoria ${c.nome}` }, 'Excluir');
            b.addEventListener('click', () => excluir(c));
            td.append(b);
          } },
      ],
      vazio: { texto: 'Nenhuma categoria cadastrada. Crie a primeira no formulário acima.' },
    });

    form.addEventListener('submit', async (ev) => {
      ev.preventDefault();
      MG.val.limparTodos(form);
      const r = MG.val.validar(form, { nome: MG.val.texto('Informe o nome da categoria.', 50) });
      if (!r.ok) return;
      try {
        await MG.api.cadastrarCategoria(r.valores.nome);
      } catch (e) {
        if (!(e instanceof MG.api.ErroNegocio)) throw e;
        MG.val.mostrarErro(form.elements.nome, e.message);
        form.elements.nome.focus();
        return;
      }
      MG.ui.aviso(`Categoria adicionada: ${r.valores.nome}.`);
      form.reset();
      form.elements.nome.focus();
      await recarregar();
    });

    recarregar();
  }

  document.addEventListener('DOMContentLoaded', iniciar);
})((window.MG = window.MG || {}));
