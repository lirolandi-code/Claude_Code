/* Tablero de nómina v2 · estilo común de los gráficos (Chart.js 2.9).
   Lee los colores del diseño (variables CSS), así los gráficos siguen el modo claro u oscuro. */
function nrColor(variable, porDefecto) {
  var v = getComputedStyle(document.documentElement).getPropertyValue(variable);
  return (v && v.trim()) ? v.trim() : porDefecto;
}

function nrOpcionesBarras(horizontal, onClick) {
  var texto = nrColor('--ink-3', '#7a879a');
  var grilla = nrColor('--grid', '#e8edf3');
  var ejeValores = {
    ticks: { beginAtZero: true, fontColor: texto, fontSize: 11, precision: 0, maxTicksLimit: 5 },
    gridLines: { color: grilla, zeroLineColor: nrColor('--line-strong', '#cbd5e1'), drawBorder: false }
  };
  var ejeCategorias = {
    ticks: { fontColor: texto, fontSize: 11, autoSkip: true, maxRotation: 0 },
    gridLines: { display: false, drawBorder: false },
    barPercentage: 0.9, categoryPercentage: 0.9
  };
  return {
    responsive: true,
    maintainAspectRatio: false,
    legend: { display: false },
    animation: { duration: 300 },
    scales: horizontal ? { xAxes: [ejeValores], yAxes: [ejeCategorias] } : { xAxes: [ejeCategorias], yAxes: [ejeValores] },
    tooltips: {
      backgroundColor: nrColor('--ink', '#0f1b2d'), titleFontColor: nrColor('--bg', '#fff'), bodyFontColor: nrColor('--bg', '#fff'),
      displayColors: false, cornerRadius: 6, xPadding: 10, yPadding: 8,
      callbacks: { label: function (item) { return Number(item.value).toLocaleString('es-AR') + ' agentes'; } }
    },
    onClick: onClick,
    onHover: function (event, elements) {
      if (onClick) { event.target.style.cursor = elements.length == 1 ? 'pointer' : 'default'; }
    }
  };
}

function nrDatasetBarras(datos) {
  return [{
    label: 'Agentes',
    data: datos,
    backgroundColor: nrColor('--bar', '#1d5ca8'),
    hoverBackgroundColor: nrColor('--bar-hover', '#0f3f78'),
    borderWidth: 0
  }];
}

/* Acorta en el eje las etiquetas de montos ("Entre 1000000 y 2000000" -> "1 M a 2 M").
   La etiqueta completa se sigue usando para el filtro y en el detalle al pasar el mouse. */
function nrMillones(n) { var v = Number(n) / 1000000; return (v % 1 === 0 ? v : v.toFixed(1).replace('.', ',')) + ' M'; }
function nrEtiquetasCortas(opciones) {
  opciones.scales.xAxes[0].ticks.callback = function (valor) {
    var n = String(valor).match(/\d+/g);
    if (!n) { return valor; }
    if (n.length >= 2) { return nrMillones(n[0]) + ' a ' + nrMillones(n[1]); }
    return (/mayor/i.test(valor) ? 'Más de ' : '') + nrMillones(n[0]);
  };
  opciones.tooltips.callbacks.title = function (items, datos) { return datos.labels[items[0].index]; };
  return opciones;
}
