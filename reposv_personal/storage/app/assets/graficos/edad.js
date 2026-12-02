/* v2: barras verticales de un solo color (antes: torta). Mismo filtro al hacer clic. */
function cargarEdad(id, titulos, datos) {
  var canvas = $('#graficoEdad_' + id).get(0).getContext('2d');
  new Chart(canvas, {
    type: 'bar',
    data: { labels: titulos, datasets: nrDatasetBarras(datos) },
    options: nrOpcionesBarras(false, function (event, elements) {
      if (!elements.length) { return; }
      var sel = titulos[elements[0]._index].split(' ');
      aplicarFiltro('edad', id, sel[1] + "," + sel[3]);
    })
  });
}
