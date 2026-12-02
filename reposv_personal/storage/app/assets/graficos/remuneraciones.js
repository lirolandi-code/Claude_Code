/* v2: mismo gráfico de barras con el estilo nuevo. Mismo filtro al hacer clic. */
function cargarRemuneracion(id, titulos, datos) {
  var canvas = $('#graficoRemuneraciones_' + id).get(0).getContext('2d');
  new Chart(canvas, {
    type: 'bar',
    data: { labels: titulos, datasets: nrDatasetBarras(datos) },
    options: nrEtiquetasCortas(nrOpcionesBarras(false, function (event, elements) {
      if (!elements.length) { return; }
      var sel = titulos[elements[0]._index].split(' ');
      var min = sel[3] ? sel[1] : sel[2];
      var max = sel[3];
      aplicarFiltro('remuneracion', id, min + "," + max);
    }))
  });
}
