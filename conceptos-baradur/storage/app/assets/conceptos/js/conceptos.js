/* NEWROL · Conceptos de cálculo
   JavaScript sin dependencias (ES5). Agrega comodidades; sin JavaScript todo se puede hacer igual
   (la lupa abre la lista de operadores en otra pestaña y los cambios se ven al confirmar). */
(function () {
  var base = (document.body.getAttribute('data-base') || '').replace(/\/+$/, '');

  function cerca(el, selector) {
    while (el && el.nodeType === 1) {
      if (el.matches ? el.matches(selector) : (el.msMatchesSelector && el.msMatchesSelector(selector))) { return el; }
      el = el.parentNode;
    }
    return null;
  }
  function cada(lista, fn) { for (var i = 0; i < lista.length; i++) { fn(lista[i], i); } }
  function pedir(url, listo) {
    var x = new XMLHttpRequest();
    x.open('GET', url, true);
    x.setRequestHeader('X-Requested-With', 'XMLHttpRequest');
    x.onreadystatechange = function () { if (x.readyState === 4) { listo(x.status === 200 ? x.responseText : null); } };
    x.send();
  }
  function q(parametros) {
    var p = [];
    for (var k in parametros) { if (parametros.hasOwnProperty(k) && parametros[k] !== '' && parametros[k] != null) { p.push(encodeURIComponent(k) + '=' + encodeURIComponent(parametros[k])); } }
    return p.length ? '?' + p.join('&') : '';
  }

  /* ---------- Sin vocales acentuadas ni Ñ: se reemplazan al escribir ---------- */
  var ACENTOS = { '\u00c1': 'A', '\u00c0': 'A', '\u00c2': 'A', '\u00c4': 'A', '\u00e1': 'a', '\u00e2': 'a', '\u00e4': 'a',
    '\u00c9': 'E', '\u00c8': 'E', '\u00ca': 'E', '\u00cb': 'E', '\u00e9': 'e', '\u00e8': 'e', '\u00ea': 'e', '\u00eb': 'e',
    '\u00cd': 'I', '\u00cc': 'I', '\u00ce': 'I', '\u00cf': 'I', '\u00ed': 'i', '\u00ec': 'i', '\u00ee': 'i', '\u00ef': 'i',
    '\u00d3': 'O', '\u00d2': 'O', '\u00d4': 'O', '\u00f3': 'o', '\u00f2': 'o', '\u00f4': 'o', '\u00f6': 'o',
    '\u00da': 'U', '\u00d9': 'U', '\u00db': 'U', '\u00dc': 'U', '\u00fa': 'u', '\u00f9': 'u', '\u00fb': 'u', '\u00fc': 'u',
    '\u00d1': 'N', '\u00f1': 'n' };
  var RE_ACENTOS = /[\u00c1\u00c0\u00c2\u00c4\u00e1\u00e2\u00e4\u00c9\u00c8\u00ca\u00cb\u00e9\u00e8\u00ea\u00eb\u00cd\u00cc\u00ce\u00cf\u00ed\u00ec\u00ee\u00ef\u00d3\u00d2\u00d4\u00f3\u00f2\u00f4\u00f6\u00da\u00d9\u00db\u00dc\u00fa\u00f9\u00fb\u00fc\u00d1\u00f1]/g;
  document.addEventListener('input', function (ev) {
    var el = ev.target;
    if (!el || el.tagName !== 'INPUT' || (el.type !== 'text' && el.type !== '') || !cerca(el, 'form[method=post]')) { return; }
    if (!RE_ACENTOS.test(el.value)) { return; }
    RE_ACENTOS.lastIndex = 0;
    var pos = el.selectionStart;
    el.value = el.value.replace(RE_ACENTOS, function (c) { return ACENTOS[c]; });
    try { el.setSelectionRange(pos, pos); } catch (e) {}
  }, true);

  /* ---------- Confirmación de borrados ---------- */
  document.addEventListener('submit', function (ev) {
    var f = cerca(ev.target, '[data-confirmar]');
    if (f && !window.confirm(f.getAttribute('data-confirmar'))) { ev.preventDefault(); }
  });

  /* ---------- Selectores dependientes: estructura -> campos ---------- */
  document.addEventListener('change', function (ev) {
    var est = cerca(ev.target, 'select[data-campos]');
    if (!est) { return; }
    var destino = document.getElementById(est.getAttribute('data-campos'));
    if (!destino) { return; }
    destino.innerHTML = '<option value="">Cargando…</option>';
    pedir(base + '/diccionario/campos' + q({ estructura: est.value }), function (html) {
      destino.innerHTML = html !== null ? html : '<option value="">No se pudieron cargar los campos</option>';
      var cambio = document.createEvent('Event'); cambio.initEvent('change', true, true); destino.dispatchEvent(cambio);
    });
  });

  /* ---------- Formulario de operador: mostrar solo la sección del tipo ---------- */
  var formOp = document.getElementById('formOperador');
  function pintarGrupos() {
    if (!formOp) { return; }
    var tipo = formOp.querySelector('[data-grupos]').value;
    var opcion = formOp.querySelector('[data-subgrupos]') ? formOp.querySelector('[data-subgrupos]').value : '';
    cada(formOp.querySelectorAll('[data-grupo]'), function (el) {
      var visible = (' ' + el.getAttribute('data-grupo') + ' ').indexOf(' ' + tipo + ' ') >= 0;
      var sub = el.getAttribute('data-subgrupo-de');
      if (visible && sub && sub.split(':')[0] === tipo) { visible = opcion === sub.split(':')[1]; }
      el.style.display = visible ? '' : 'none';
    });
    cada(formOp.querySelectorAll('[data-subgrupo]'), function (el) {
      el.style.display = el.getAttribute('data-subgrupo') === opcion ? '' : 'none';
    });
    // El formato de la fecha solo se ofrece si el campo elegido es una fecha.
    var campo = formOp.querySelector('#campo');
    var fecha = formOp.querySelector('[data-solo-fecha]');
    if (campo && fecha && tipo === '1') {
      var opc = campo.options[campo.selectedIndex];
      var formato = opc ? opc.getAttribute('data-formato') : null;
      var parte = formOp.querySelector('#parteFecha');
      var esFecha = formato === 'fecha' || (formato === null && parte && parte.value !== '');
      fecha.style.display = esFecha ? '' : 'none';
      if (!esFecha && parte) { parte.value = ''; }
    }
  }
  if (formOp) {
    formOp.addEventListener('change', function (ev) {
      if (cerca(ev.target, '[data-grupos]') || cerca(ev.target, '[data-subgrupos]') || cerca(ev.target, '#campo')) { pintarGrupos(); }
    });
    pintarGrupos();
  }

  /* ---------- Editor de la forma de cálculo ---------- */
  var form = document.getElementById('formula');
  if (!form) { return; }
  var cuerpo = form.querySelector('tbody');
  var modal = document.getElementById('ccModal');
  var modalCuerpo = document.getElementById('ccModalCuerpo');
  var modalTitulo = document.getElementById('ccModalTitulo');
  var destino = null; // input que recibe el operador elegido
  var tipoActual = '';

  function filas() { return cuerpo.querySelectorAll('tr.cc-linea'); }

  function claseDe(fila) {
    var sel = fila.querySelector('select');
    var op = sel.options[sel.selectedIndex];
    return op ? op.getAttribute('data-clase') || '' : '';
  }

  // Numera las líneas y aplica la sangría de los bloques (comparación ... NO ... FIN).
  function repintar() {
    var nivel = 0;
    cada(filas(), function (fila, i) {
      fila.querySelector('.cc-num').innerHTML = String(i + 1);
      var clase = claseDe(fila);
      if (clase === 'fin' || clase === 'no') { nivel = Math.max(0, nivel - 1); }
      fila.querySelector('td:nth-child(2)').style.paddingLeft = (10 + nivel * 22) + 'px';
      fila.className = fila.className.replace(/\s*cc-(comp|bloque)/g, '') + (clase === 'comp' ? ' cc-comp' : '') + (nivel > 0 ? ' cc-bloque' : '');
      if (clase === 'comp' || clase === 'no') { nivel++; }
    });
  }

  function limpiar(fila) {
    cada(fila.querySelectorAll('input'), function (inp) { inp.value = ''; });
    fila.querySelector('select').selectedIndex = 0;
    var chip = fila.querySelector('.cc-item');
    if (chip) { chip.parentNode.removeChild(chip); }
    cada(fila.querySelectorAll('[data-ir-aux]'), function (a) { a.parentNode.removeChild(a); });
    fila.className = fila.className.replace(/\s*cc-mal/g, '');
    var sig = fila.nextElementSibling;
    if (sig && sig.className.indexOf('cc-error') >= 0) { sig.parentNode.removeChild(sig); }
  }

  function vacia(fila) {
    var hay = false;
    cada(fila.querySelectorAll('input[type=text]'), function (inp) { if (inp.value.replace(/\s/g, '') !== '') { hay = true; } });
    return !hay && fila.querySelector('select').value === '';
  }

  function quitarError(fila) {
    var sig = fila.nextElementSibling;
    if (sig && sig.className.indexOf('cc-error') >= 0) { sig.parentNode.removeChild(sig); }
  }

  function abrir(titulo, html) {
    modalTitulo.innerHTML = titulo;
    modalCuerpo.innerHTML = html;
    modal.hidden = false;
    var foco = modalCuerpo.querySelector('[data-buscar], button, a');
    if (foco) { foco.focus(); }
  }
  function cerrar() { modal.hidden = true; modalCuerpo.innerHTML = ''; if (destino) { destino.focus(); } }

  function mostrarTipos() {
    tipoActual = '';
    abrir('Elegir operador', document.getElementById('ccTipos').innerHTML);
  }
  function cargarLista(tipo, buscar) {
    tipoActual = tipo;
    pedir(base + '/operadores/elegir' + q({ tipo: tipo, q: buscar, volver: form.getAttribute('data-volver') }), function (html) {
      if (html === null) { modalCuerpo.innerHTML = '<div class="empty">No se pudo cargar la lista.</div>'; return; }
      modalCuerpo.innerHTML = html;
      var b = modalCuerpo.querySelector('[data-buscar]');
      if (b) { b.focus(); b.setSelectionRange(b.value.length, b.value.length); }
    });
  }

  form.addEventListener('click', function (ev) {
    var fila = cerca(ev.target, 'tr.cc-linea');
    if (!fila) { return; }

    if (cerca(ev.target, '[data-insertar]')) {
      var nueva = fila.cloneNode(true);
      limpiar(nueva);
      quitarError(nueva);
      var ref = fila.nextElementSibling && fila.nextElementSibling.className.indexOf('cc-error') >= 0 ? fila.nextElementSibling : fila;
      cuerpo.insertBefore(nueva, ref.nextSibling);
      // Mantiene las 12 líneas: si la última quedó vacía, se quita.
      var todas = filas();
      var max = parseInt(form.getAttribute('data-max'), 10) || 12;
      if (todas.length > max && vacia(todas[todas.length - 1])) { quitarError(todas[todas.length - 1]); cuerpo.removeChild(todas[todas.length - 1]); }
      repintar();
      nueva.querySelector('input[type=text]').focus();
      return;
    }
    if (cerca(ev.target, '[data-quitar]')) {
      var copia = fila.cloneNode(true);
      limpiar(copia);
      quitarError(fila);
      cuerpo.removeChild(fila);
      cuerpo.appendChild(copia);
      repintar();
      return;
    }
    if (cerca(ev.target, '[data-limpiar]')) {
      limpiar(fila);
      repintar();
      return;
    }
    if (cerca(ev.target, '.cc-item')) {
      // Quita la marca de "valor de tabla": el operador 2 se tomará como operador o constante.
      var chip = cerca(ev.target, '.cc-item');
      fila.querySelector('input[name="item2[]"]').value = '';
      chip.parentNode.removeChild(chip);
      return;
    }
    var lupa = cerca(ev.target, '[data-elegir]');
    if (lupa) {
      ev.preventDefault();
      destino = lupa.parentNode.querySelector('input[type=text]');
      mostrarTipos();
      return;
    }
    var mano = cerca(ev.target, '[data-detalle]');
    if (mano) {
      destino = mano.parentNode.querySelector('input[type=text]');
      abrir('Trabajar con operadores', '<div class="card-b muted">Cargando…</div>');
      pedir(base + '/operadores/detalle' + q({ n: destino.value, desde: form.getAttribute('data-desde') || '' }), function (html) {
        modalCuerpo.innerHTML = html !== null ? html : '<div class="empty">No se pudo cargar el operador.</div>';
      });
    }
  });

  form.addEventListener('change', function (ev) {
    if (cerca(ev.target, 'select')) { repintar(); }
  });
  // Cambios sin guardar: se avisa antes de ir a la fórmula de un auxiliar.
  var modificada = false;
  form.addEventListener('input', function () { modificada = true; });
  form.addEventListener('change', function () { modificada = true; });
  form.addEventListener('submit', function () { modificada = false; });
  document.addEventListener('click', function (ev) {
    var ir = cerca(ev.target, '[data-ir-aux], .cc-acciones-detalle a.primary');
    if (ir && modificada && !window.confirm('Hay cambios sin guardar en esta forma de cálculo. ¿Ir igual a la fórmula del auxiliar? Los cambios se pierden.')) {
      ev.preventDefault();
    }
  });

  form.addEventListener('input', function (ev) {
    // Si se cambia el operando, el enlace a la fórmula del auxiliar ya no corresponde.
    var op = cerca(ev.target, 'input[name="op1[]"], input[name="op2[]"]');
    if (op) {
      var ir = op.parentNode.querySelector('[data-ir-aux]');
      if (ir) { ir.parentNode.removeChild(ir); }
    }
    var inp = cerca(ev.target, 'input[name="op2[]"]');
    if (inp && inp.value !== '') {
      var fila = cerca(inp, 'tr');
      var h = fila.querySelector('input[name="item2[]"]');
      if (h.value === '1') { h.value = ''; var chip = fila.querySelector('.cc-item'); if (chip) { chip.parentNode.removeChild(chip); } }
    }
  });

  /* Ventana */
  var espera = null;
  modal.addEventListener('click', function (ev) {
    if (ev.target === modal || cerca(ev.target, '[data-cerrar]')) { cerrar(); return; }
    var t = cerca(ev.target, '[data-tipo]');
    if (t && t.tagName === 'BUTTON') { modalTitulo.innerHTML = 'Elegir operador'; cargarLista(t.getAttribute('data-tipo'), ''); return; }
    if (cerca(ev.target, '[data-volver-tipos]')) { mostrarTipos(); return; }
    var op = cerca(ev.target, '[data-valor]');
    if (op && destino) {
      destino.value = op.getAttribute('data-valor');
      var ev2 = document.createEvent('Event'); ev2.initEvent('input', true, true); destino.dispatchEvent(ev2);
      cerrar();
    }
  });
  modal.addEventListener('input', function (ev) {
    var b = cerca(ev.target, '[data-buscar]');
    if (!b) { return; }
    clearTimeout(espera);
    espera = setTimeout(function () { cargarLista(tipoActual, b.value); }, 250);
  });
  document.addEventListener('keydown', function (ev) {
    if ((ev.key === 'Escape' || ev.keyCode === 27) && !modal.hidden) { cerrar(); }
  });

  repintar();
})();
