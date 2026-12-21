/* ui.js – partes comuns da interface: menu, avisos, janela de confirmação e utilitários de DOM. */
(function (MG) {
  'use strict';

  /** Cria um elemento: el('a', { href: '#', className: 'x' }, 'texto', outroElemento).
      Usa textContent, então texto digitado pelo usuário nunca vira HTML (evita XSS). */
  function el(tag, props, ...filhos) {
    const e = document.createElement(tag);
    Object.keys(props || {}).forEach((k) => {
      if (k === 'dataset') Object.assign(e.dataset, props[k]);
      else if (k === 'style') e.setAttribute('style', props[k]);
      else if (k in e) e[k] = props[k];
      else e.setAttribute(k, props[k]);
    });
    filhos.flat().forEach((f) => {
      if (f != null && f !== false) e.append(f.nodeType ? f : document.createTextNode(String(f)));
    });
    return e;
  }

  // ---------- avisos (toast) ----------
  function aviso(mensagem, tipo) {
    let area = document.getElementById('avisos');
    if (!area) {
      area = el('div', { id: 'avisos', className: 'avisos', role: 'status', 'aria-live': 'polite' });
      document.body.append(area);
    }
    const item = el('p', { className: 'aviso' + (tipo === 'erro' ? ' aviso--erro' : '') }, mensagem);
    area.append(item);
    setTimeout(() => item.remove(), tipo === 'erro' ? 7000 : 4000);
  }

  // ---------- janela de confirmação ----------
  /** Pergunta antes de uma ação sem volta. Devolve Promise<boolean>. */
  function confirmar(opcoes) {
    return new Promise((resolve) => {
      if (typeof HTMLDialogElement === 'undefined') {
        resolve(window.confirm(opcoes.titulo + '\n' + opcoes.texto));
        return;
      }
      const botaoOk = el('button', { type: 'submit', value: 'sim', className: 'btn' + (opcoes.perigo ? ' btn--perigo' : '') }, opcoes.confirmar || 'Confirmar');
      const botaoCancelar = el('button', { type: 'submit', value: 'nao', className: 'btn btn--sec', formNoValidate: true }, 'Cancelar');
      const dialogo = el('dialog', { className: 'confirmacao', 'aria-labelledby': 'confirmacao-titulo' },
        el('form', { method: 'dialog' },
          el('h2', { id: 'confirmacao-titulo' }, opcoes.titulo),
          el('p', {}, opcoes.texto),
          el('div', { className: 'acoes' }, botaoCancelar, botaoOk)));
      document.body.append(dialogo);
      dialogo.addEventListener('close', () => {
        const sim = dialogo.returnValue === 'sim';
        dialogo.remove();
        resolve(sim);
      });
      dialogo.showModal();
      botaoCancelar.focus(); // o foco começa no botão mais seguro
    });
  }

  // ---------- menu lateral ----------
  function iniciarMenu() {
    const lateral = document.querySelector('.lateral');
    const botao = document.querySelector('.menu-botao');
    const pagina = location.pathname.split('/').pop() || 'index.html';

    document.querySelectorAll('.menu a').forEach((a) => {
      if (a.getAttribute('href') === pagina) a.setAttribute('aria-current', 'page');
    });

    if (lateral && botao) {
      const alternar = (abrir) => {
        lateral.classList.toggle('menu-aberto', abrir);
        botao.setAttribute('aria-expanded', String(abrir));
        botao.textContent = abrir ? 'Fechar' : 'Menu';
      };
      botao.addEventListener('click', () => alternar(botao.getAttribute('aria-expanded') !== 'true'));
      document.addEventListener('keydown', (ev) => {
        if (ev.key === 'Escape' && botao.getAttribute('aria-expanded') === 'true') {
          alternar(false);
          botao.focus();
        }
      });
    }
  }

  /** Mostra uma mensagem de "nada por aqui" com um caminho para agir. */
  function vazio(texto, link) {
    const caixa = el('div', { className: 'vazio' }, el('p', {}, texto));
    if (link) caixa.append(el('a', { href: link.href }, link.texto));
    return caixa;
  }

  document.addEventListener('DOMContentLoaded', iniciarMenu);

  // Falha ao carregar dados do servidor (rede, banco fora do ar): avisa em vez de ficar em branco.
  window.addEventListener('unhandledrejection', (ev) => {
    const msg = ev.reason && ev.reason.message ? ev.reason.message : 'Algo deu errado. Tente de novo.';
    aviso(msg, 'erro');
  });

  MG.ui = { el, aviso, confirmar, vazio };
})((window.MG = window.MG || {}));
