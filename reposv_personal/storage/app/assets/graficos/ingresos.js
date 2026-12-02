/* v2: mismo gráfico de barras con el estilo nuevo (sin filtro al hacer clic, igual que antes). */
function cargarIngresosAnual(id, titulos, datos) {
  var canvas = $('#graficoIngresos_' + id).get(0).getContext('2d');
  new Chart(canvas, {
    type: 'bar',
    data: { labels: titulos, datasets: nrDatasetBarras(datos) },
    options: nrOpcionesBarras(false, null)
  });
}
