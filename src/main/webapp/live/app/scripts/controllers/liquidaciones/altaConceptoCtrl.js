'use strict';

angular.module('Alta.Concepto.Alta', []).controller('altaConceptoCtrl', function($scope, $state, $stateParams, $controller, CommonFactory, EnumKeys, CommonUtility, LookUpUtility, MenuUtility, ngDialog, ConceptoAlta, $q, $http, growl, $sce, $window, $location, LegajoFotoFactory, LiquidacionesFactory) {

  $scope.lookUp = LookUpUtility
  $scope.concepto = new ConceptoAlta($stateParams.data.response.list);
  $scope.model = $scope.concepto.getModel()
  CommonUtility.cleanModalBasura()
  $scope.lookupSubConcepto = false;

  $scope.unidadesError = false;
  $scope.importeError = false;

  $scope.legajoTieneFoto = false;
  $scope.backgroundImgUrl = "";

  $scope.obtenerImagen = function() {
    var numeroLegajo = $scope.model.legajo.value;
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

  $scope.obtenerImagen();

  $scope.saveForm = function() {
    CommonUtility.showWait()

    $scope.separarDecimales();

    LiquidacionesFactory["saveAltaConcepto"].save({
      sessionId: CommonUtility.getSessionId(),
    }, $scope.concepto.getForm(), function(data) {
      CommonUtility.closeWait()

      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      } else {
        // $state.go("altaConcepto", {
        //   data: data
        // });
        $scope.concepto = new ConceptoAlta(data.response.list);
        $scope.model = $scope.concepto.getModel()
      }
    })
  }

  $scope.separarDecimales = function(){
    var arrayUnidades = $scope.model.unidadCompleto.split(",");
    if(arrayUnidades[0][0] == "-"){
      $scope.model.unidadTres.value = "-";
      arrayUnidades[0] = arrayUnidades[0].slice(1);
    } else {
      $scope.model.unidadTres.value = "+";
    }

    if(arrayUnidades.length==1){
      $scope.model.unidadUno.value = arrayUnidades[0];
      $scope.model.unidadDos.value = "";
    }else{ // ==2
      $scope.model.unidadUno.value = arrayUnidades[0];
      if(arrayUnidades[1].length == 2) {
        $scope.model.unidadDos.value = arrayUnidades[1];
      } else {
        $scope.model.unidadDos.value = arrayUnidades[1]+"0";
      }
    }

    var arrayImporte = $scope.model.importeCompleto.split(",");
    if(arrayImporte[0][0] == "-"){
      $scope.model.importeTres.value = "-";
      arrayImporte[0] = arrayImporte[0].slice(1);
    } else {
      $scope.model.importeTres.value = "+";
    }
    if(arrayImporte.length==1){
      $scope.model.importeUno.value = arrayImporte[0];
      $scope.model.importeDos.value = "";
    }else{ // ==2
      $scope.model.importeUno.value = arrayImporte[0];
      if(arrayImporte[1].length == 2){
        $scope.model.importeDos.value = arrayImporte[1];
      } else {
        $scope.model.importeDos.value = arrayImporte[1]+"0";
      }
    }
  }

  $scope.doFormBack = function() {
    CommonUtility.showWait()
    LiquidacionesFactory["backToLegajos"].query({
      sessionId: CommonUtility.getSessionId()
    }, function(data) {
      $state.go("liquidacionesMovConceptos", {
        data: data
      });
      CommonUtility.closeWait()

    })
  }

  //se agrega el parametro isSubconcepto para identificar que lookup es
  $scope.showLookUp = function(field, isSubConcepto) {
    $scope.lookupSubConcepto = isSubConcepto;
    $scope.campoABuscar = field;

    $scope.lookUp.showLookUpWithFields(LiquidacionesFactory["lookupMovimientoConceptoAlta"], $scope, field, 0, $scope.onLookupCancel, $scope.concepto.getForm())
  }
  
  $scope.onSelectedLookupRow = function(data, x, y, valor, id) {

    if($scope.lookupSubConcepto){
      $scope.campoABuscar.value = id
    } else {
      $scope.campoABuscar.value = valor
    }
    
    CommonUtility.closeDialog()
  }

  // $scope.validarValorNum = function(maxlength, maxNumber, ngModel) { 
  //   if($scope.model[ngModel].value!=undefined || $scope.model[ngModel].value!=null){
  //     if($scope.model[ngModel].value.toString().length>maxlength){
  //       $scope.model[ngModel].value = $scope.model[ngModel].value.toString().slice(0,maxlength);
  //       $scope.model[ngModel].value = parseInt($scope.model[ngModel].value);
  //       $scope.errorCod = true;
  //     }else{
  //       $scope.errorCod = false;
  //     }
  //   }
  // }

  $scope.validarUnidad = function(number, campo){
    var regexp = /^-?([0-9]{0,7})(\,[0-9]{1,2})?$/;
    var regexp2 = /^-?([0-9]{0,7})(\,)?$/; //agrego esto ya que al momento de teclear el numero, teclea la coma y todavia no se ingresaron los decimales y el test daba false

    if(!regexp.test(number) && !regexp2.test(number)){
      //$scope.model.unidadCompleto = number.toString().slice(0, -1);
      $scope.unidadesError = true;
    } else {
      $scope.unidadesError = false;
    }
  }

  $scope.validarImporte = function(number, campo){
    var regexp = /^-?([0-9]{0,11})(\,[0-9]{1,2})?$/;
    var regexp2 = /^-?([0-9]{0,11})(\,)?$/; //agrego esto ya que al momento de teclear el numero, teclea la coma y todavia no se ingresaron los decimales y el test daba false

    if(!regexp.test(number) && !regexp2.test(number)){
      //$scope.model.unidadCompleto = number.toString().slice(0, -1);
      $scope.importeError = true;
    } else {
      $scope.importeError = false;
    }
  }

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
