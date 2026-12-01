var seccionData = angular.module('Model.Novedad', [])

seccionData.factory('Novedad', function(Seccion) {
  var Novedad = function(data) {
    var data = data
    var seccion = ""
    var codigoNovedad = ""

    var getAgente = function() {
      return data["Agente"];
    };

    var getDependencia = function() {
      return data["Dependencia"];
    }
    var setSeccion = function(seccionData) {
      seccion = new Seccion(seccionData)
    }
    var setCodigoNovedad = function(codigo) {
      codigoNovedad = codigo
    }
    var getCodigoNovedad = function() {
      return codigoNovedad;
    }
    var getSeccionData = function() {
      return seccion.getData();
    }

    return {
      getAgente: getAgente,
      getDependencia: getDependencia,
      getCodigoNovedad: getCodigoNovedad,
      setSeccion: setSeccion,
      setCodigoNovedad: setCodigoNovedad,
      getSeccionData: getSeccionData,
    }

  };
  return Novedad;
});
