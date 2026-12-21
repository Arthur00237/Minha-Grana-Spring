/* validacao.js – validação dos formulários (mesmas regras do núcleo Java) e máscaras.
   O servidor continuará validando de novo na etapa 9: a validação aqui serve para
   dar resposta rápida ao usuário, não para garantir a segurança dos dados. */
(function (MG) {
  'use strict';

  /** Converte o texto digitado em centavos. Aceita 35, 35,5, 1.234,56 e R$ 10,00. */
  function paraCentavos(texto) {
    if (texto == null || String(texto).trim() === '') return { erro: 'Informe o valor.' };
    let t = String(texto).trim().replace(/^R\$\s*/i, '').trim();
    if (t.includes(',')) t = t.replace(/\./g, '').replace(',', '.');
    const m = /^(-?)(\d+)(?:\.(\d+))?$/.exec(t);
    if (!m) return { erro: 'Valor inválido. Use números, como 35,50 ou 1.234,56.' };

    const fracao = (m[3] || '') + '000';
    let centavos = parseInt(m[2], 10) * 100 + parseInt(fracao.slice(0, 2), 10);
    if (parseInt(fracao[2], 10) >= 5) centavos += 1; // arredonda para cima (HALF_UP)
    if (m[1] === '-') centavos = -centavos;

    if (!Number.isSafeInteger(centavos) || Math.abs(centavos) > 99999999999) return { erro: 'Valor muito alto.' };
    if (centavos <= 0) return { erro: 'O valor deve ser maior que zero.' };
    return { valor: centavos };
  }

  /** Converte dd/mm/aaaa em "aaaa-mm-dd", recusando datas que não existem (31/02, 29/02/2027...). */
  function paraDataISO(texto) {
    const t = String(texto || '').trim();
    if (t === '') return { erro: 'Informe a data.' };
    const m = /^(\d{2})\/(\d{2})\/(\d{4})$/.exec(t);
    const dica = 'Data inválida. Use o formato dd/mm/aaaa, como 16/11/2026.';
    if (!m) return { erro: dica };
    const d = parseInt(m[1], 10), mes = parseInt(m[2], 10), a = parseInt(m[3], 10);
    const dt = new Date(a, mes - 1, d);
    const existe = dt.getFullYear() === a && dt.getMonth() === mes - 1 && dt.getDate() === d;
    if (!existe || a < 1900) return { erro: dica };
    return { valor: `${m[3]}-${m[2]}-${m[1]}` };
  }

  /** Cria uma regra de texto obrigatório com limite de tamanho. */
  function texto(mensagemVazio, maximo) {
    return function (valor) {
      const t = String(valor || '').trim();
      if (t === '') return { erro: mensagemVazio };
      if (maximo && t.length > maximo) return { erro: `Use no máximo ${maximo} caracteres.` };
      return { valor: t };
    };
  }

  function escolha(mensagemVazio) {
    return function (valor) {
      return valor === '' ? { erro: mensagemVazio } : { valor: valor };
    };
  }

  /** Data opcional (filtros): vazio é aceito e devolve null. */
  function dataOpcional(valor) {
    return String(valor || '').trim() === '' ? { valor: null } : paraDataISO(valor);
  }

  // ---------- mostrar e limpar erros ----------
  function mostrarErro(campo, mensagem) {
    const alvo = document.getElementById(campo.id + '-erro');
    if (alvo) alvo.textContent = mensagem;
    campo.setAttribute('aria-invalid', 'true');
  }

  function limparErro(campo) {
    const alvo = document.getElementById(campo.id + '-erro');
    if (alvo) alvo.textContent = '';
    campo.removeAttribute('aria-invalid');
  }

  function limparTodos(form) {
    Array.from(form.elements).forEach((c) => c.id && limparErro(c));
    const geral = form.querySelector('.formulario__erro');
    if (geral) { geral.hidden = true; geral.textContent = ''; }
  }

  /**
   * Valida o formulário campo a campo. "regras" liga o nome do campo à função de validação.
   * Mostra o erro abaixo de cada campo inválido e leva o foco ao primeiro deles.
   */
  function validar(form, regras) {
    const valores = {};
    let primeiro = null;
    Object.keys(regras).forEach((nome) => {
      const campo = form.elements[nome];
      const r = regras[nome](campo.value);
      if (r.erro) {
        mostrarErro(campo, r.erro);
        if (!primeiro) primeiro = campo;
      } else {
        limparErro(campo);
        valores[nome] = r.valor;
      }
    });
    if (primeiro) primeiro.focus();
    return { ok: primeiro === null, valores };
  }

  /** Mostra uma mensagem geral (erro vindo do servidor) no topo do formulário. */
  function erroGeral(form, mensagem) {
    const geral = form.querySelector('.formulario__erro');
    if (!geral) return;
    geral.textContent = mensagem;
    geral.hidden = false;
  }

  /** Apaga o erro de um campo assim que a pessoa volta a digitar nele. */
  function limparAoDigitar(form) {
    form.addEventListener('input', (ev) => {
      if (ev.target.id) limparErro(ev.target);
    });
    form.addEventListener('change', (ev) => {
      if (ev.target.id) limparErro(ev.target);
    });
  }

  // ---------- máscaras ----------
  /** Vai colocando as barras enquanto digita: 16112026 -> 16/11/2026 */
  function mascaraData(input) {
    input.addEventListener('input', () => {
      const d = input.value.replace(/\D/g, '').slice(0, 8);
      let saida = d;
      if (d.length > 4) saida = `${d.slice(0, 2)}/${d.slice(2, 4)}/${d.slice(4)}`;
      else if (d.length > 2) saida = `${d.slice(0, 2)}/${d.slice(2)}`;
      input.value = saida;
    });
  }

  /** Ao sair do campo, um valor correto é reescrito no padrão 1.234,56. */
  function ajustarValorAoSair(input) {
    input.addEventListener('blur', () => {
      const r = paraCentavos(input.value);
      if (r.valor) input.value = MG.fmt.numero(r.valor);
    });
  }

  MG.val = {
    paraCentavos, paraDataISO, texto, escolha, dataOpcional,
    validar, erroGeral, limparTodos, limparAoDigitar, mostrarErro, limparErro,
    mascaraData, ajustarValorAoSair,
  };
})((window.MG = window.MG || {}));
