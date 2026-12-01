'use strict';

angular.module('Copiar.Conceptos', []).controller('conceptosCopyCtrl', function($scope, $state, $stateParams, ConceptosConceptosMapper, ConceptosFactory, CommonUtility, LookUpUtility, EnumKeys) {

  $scope.lookUp = LookUpUtility;
  $scope.errorCod = false;

  $scope.initConceptosCopiar = function() {
    console.log("LA DAT ES ,", $stateParams.data)
    $scope.tipo = (CommonUtility.getTipoTrabajoConceptos()!=null)?CommonUtility.getTipoTrabajoConceptos():'concepto';
    $scope.model = ConceptosConceptosMapper.getModelCopiar($stateParams.data.response.values.list);
    $scope.model.codigoNuevo.text = $scope.model.codigoNuevo.text.trim();
    
  }
   
  $scope.doBackToList = function() {
    CommonUtility.showWait()
    ConceptosFactory["backToList"].query({
      sessionId: CommonUtility.getSessionId()
    }, 'LIST', function(data) {
      $state.go("conceptos", {
        data: data
      });
      CommonUtility.closeWait();
    })
  }

  $scope.validarCod = function() { //restringe el codigo a 3 digitos
    if($scope.model.codigoNuevo.text!=undefined || $scope.model.codigoNuevo.text!=null){
      var cantCaracteres = $scope.model.codigoNuevo.text.toString().length;

      if(cantCaracteres>3){
        if($scope.model.codigoNuevo.text > 999){
          $scope.model.codigoNuevo.text = 999;
        }else{
          $scope.model.codigoNuevo.text = $scope.model.codigoNuevo.text.toString().slice(0,3);
          $scope.model.codigoNuevo.text = parseInt($scope.model.codigoNuevo.text);
        }
        $scope.errorCod = true;
        
      }else{
        $scope.errorCod = false;

      }
    }else{ //cuando el valor es: "e", "=", ",", "-", "." al ser un input number el input queda "sucio"
        document.getElementById("codCopyNew").value = "";
    }
  }
  
  $scope.saveCopiar = function() {

    CommonUtility.showWait()
    var fields = ConceptosConceptosMapper.getFormCopiar($scope.model);

    ConceptosFactory["saveCopiar"].save({
      sessionId: CommonUtility.getSessionId()
    }, fields, function(data) {
      console.log("LA DAT ES ,", data)
      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error);
        //$scope.doBackToList();
      } else {
        $state.go("conceptos", {
          data: data
        });
      }
      CommonUtility.closeWait();
    });
  }

  $scope.volverPrincipal = function() {
    CommonUtility.showWait()
    ConceptosFactory["volverPrincipal"].query({
      sessionId: CommonUtility.getSessionId()
    }, function(data) {
      $state.go("conceptos", {
        data: data
      });
      CommonUtility.closeWait();
    });
  };


  $scope.initConceptosCopiar()


  $scope.hasError = function(data) {

    if (data["typeResponse"] == EnumKeys.getTypeResponseError()) {
      return true
    }
    if (data["typeResponse"] == EnumKeys.getTypeResponseSesionError()) {
      return true
    }
  }
});