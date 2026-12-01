'use strict';

angular.module('Alta.Liquidaciones', []).controller('liquidacionAltaCtrl', function($scope, $state, $stateParams, LiquidacionMapper, LiquidacionesFactory, CommonUtility, LookUpUtility,EnumKeys) {

  $scope.lookUp = LookUpUtility
  //$scope.service = LiquidacionesFactory;
  $scope.tipoLiquidacion = [{ id: 0, value: "Especial" }, { id: 1, value: "Normal" }];
  $scope.procesos = [{ id: 0, value: "Mensual" }, { id: 1, value: "1ra. Quincena" }, { id: 2, value: "2da. Quincena" }];

  $scope.initLiquidacionAlta = function() {
    console.log("LA DAT ES ,", $stateParams.data)
    $scope.model = LiquidacionMapper.getModel($stateParams.data.response.values.list);
    $scope.model.periodo.text = $scope.model.periodo.text.trim();
    $scope.model.descrip.text = $scope.model.descrip.text.trim();
    $scope.model.banco.text = $scope.model.banco.text.trim();

  }
  $scope.onLookupCancel = function(data) {
/*
    CommonUtility.showWait()
    LiquidacionesFactory["cancelLookup"].query({
      sessionId: CommonUtility.getSessionId()
    }, function(data) {

      CommonUtility.closeWait();


    })*/
  }
  $scope.doBackToList = function(data) {

    CommonUtility.showWait()
    LiquidacionesFactory["backToList"].query({
      sessionId: CommonUtility.getSessionId()
    }, function(data) {
      $state.go("liquidaciones", {
        data: data
      });
      CommonUtility.closeWait();


    })
  }


   $scope.onSelectedLookupRow = function(data, x, y, valor) {
    var field = new Object()
    field["cursorX"] = x
    field["cursorY"] = y
    $scope.campoABuscar.text = valor
     CommonUtility.closeDialog()
    /*CommonUtility.showWait()
    LiquidacionesFactory["empresaSelected"].save({
      sessionId: CommonUtility.getSessionId()
    }, field, function(data) {
      $scope.campoABuscar.text = valor

      CommonUtility.closeWait()
      CommonUtility.closeDialog()


    })*/
    console.log("ARGUMENTS", arguments)
  }
  $scope.showLookUp = function(field) {

    $scope.campoABuscar = field
    $scope.lookUp.showLookUp(LiquidacionesFactory["lookupAlta"], $scope, field, 0, $scope.onLookupCancel)
  }

  
  $scope.saveForm = function() {

    switch($scope.model.tipo.text){
      case "Especial" : $scope.model.tipo.text = "*ESP"; break;
      case "Normal" : $scope.model.tipo.text = "*NOR"; break;
    }

    switch($scope.model.proceso.text){
      case "Mensual" : $scope.model.proceso.text = "*MEN"; break;
      case "1ra. Quincena" : $scope.model.proceso.text = "*1QU"; break;
      case "2da. Quincena" : $scope.model.proceso.text = "*2QU"; break;
    }

    CommonUtility.showWait()
    LiquidacionesFactory["save"].save({
      sessionId: CommonUtility.getSessionId()
    }, LiquidacionMapper.getForm($scope.model), function(data) {
        if ($scope.hasError(data) == true) {
                    CommonUtility.showErrorMessage(data.error)
                }else{
                   $state.go("liquidaciones", {data: data});
            }
     
      CommonUtility.closeWait()

    })
  }


  $scope.initLiquidacionAlta();

  $scope.volverPrincipal = function() {
    CommonUtility.showWait()
    LiquidacionesFactory["volverPrincipal"].save({
      sessionId: CommonUtility.getSessionId()
    }, function(data) {
      $state.go("liquidaciones", {
        data: data
      });
      CommonUtility.closeWait();
    });
  };


  $scope.hasError = function(data) {

    if (data["typeResponse"] == EnumKeys.getTypeResponseError()) {
      return true
    }
    if (data["typeResponse"] == EnumKeys.getTypeResponseSesionError()) {
      return true
    }
  }
});
