/* v2: barras horizontales de un solo color (antes: torta con colores al azar). Mismo filtro al hacer clic. */
function cargarNivelEstudiosMayor(id, titulos, datos) {
  var canvas = $('#graficoNivelEstudioMayor_' + id).get(0).getContext('2d');
  new Chart(canvas, {
    type: 'horizontalBar',
    data: { labels: titulos, datasets: nrDatasetBarras(datos) },
    options: nrOpcionesBarras(true, function (event, elements) {
      if (!elements.length) { return; }
      aplicarFiltro('estudios_mayor', id, titulos[elements[0]._index]);
    })
  });
}
