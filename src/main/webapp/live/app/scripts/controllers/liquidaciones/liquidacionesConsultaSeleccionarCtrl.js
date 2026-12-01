'use strict';

angular.module('Listado.LiquidacionesConsultaSeleccionar', []).controller('liquidacionesConsultaSeleccionarCtrl', function($scope, $state, $stateParams, $controller, LiquidacionesConsultaSeleccionarMapper, LiquidacionesConsultaFactory, CommonUtility, LookUpUtility, LegajoFotoFactory, ListadoData) {
  $controller('listadoAbstractCtrl', {
    $scope: $scope
  });

  $scope.lookUp = LookUpUtility;

  $scope.datos = new Object();
  $scope.neto = new Array();

  $scope.otrosConceptos = false;

  $scope.legajoTieneFoto = false;
  $scope.backgroundImgUrl = "";

  $scope.initLiquidacionesValorizar = function() {
    setTimeout(function(){ 
      //Si la data que me viene ,tiene Error
      CommonUtility.cleanModalBasura();
      $scope.datos.legajo = $stateParams.data.response.values.datos[0];
      $scope.datos.apenom = $stateParams.data.response.values.datos[1];
      $scope.neto.push($stateParams.data.response.values.neto[0]);
      $scope.neto.push($stateParams.data.response.values.neto[1]);
      $scope.neto.push($stateParams.data.response.values.neto[2]);

      $scope.model = LiquidacionesConsultaSeleccionarMapper.getModel($stateParams.data.response.values.list);
      $scope.obtenerImagen();

    }, 10);
  }

  $scope.obtenerImagen = function() {
    var numeroLegajo = $scope.datos.legajo.text;
    LegajoFotoFactory["operaciones"].query({
      legajo: numeroLegajo
    }, function(data) {
      if (data.idFoto != 0) {
        $scope.legajoTieneFoto = true
        var baseUrl = location.protocol + '//' + location.hostname + ':' + location.port + '/Sv_Web';

        $scope.backgroundImgUrl = baseUrl + "/documentoLegajo/file/download/" + numeroLegajo + '?decache=' + Math.random();
      } else {

      }
    })
  }

  $scope.doBackToList = function(data) {

    CommonUtility.showWait()
    LiquidacionesConsultaFactory["backToList"].query({
      sessionId: CommonUtility.getSessionId()
    }, function(data) {
      $state.go("liquidacionesConsulta", {
        data: data
      });
      CommonUtility.closeWait();


    })
  }

  $scope.doOtrosConceptos = function() {
    //$scope.tipo = ($scope.tipo == "normales") ? "especiales" : "normales";
    CommonUtility.showWait()
    $scope.otrosConceptos = !$scope.otrosConceptos;
    LiquidacionesConsultaFactory["otrosConceptos"].query({
      sessionId: CommonUtility.getSessionId()
    }, function(data) {
      $scope.model = LiquidacionesConsultaSeleccionarMapper.getModel(data.response.values.list);
      CommonUtility.closeWait();


    })
  }

  $scope.initLiquidacionesValorizar();

});
