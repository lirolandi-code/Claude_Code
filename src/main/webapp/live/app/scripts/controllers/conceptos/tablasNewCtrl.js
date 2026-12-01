'use strict';

angular.module('Alta.Tablas', []).controller('tablasNewCtrl', function($scope, $state, $stateParams, $controller, EnumKeys, ConceptosFactory, TablasMapper, TablasFactory, CommonUtility, LookUpUtility) {
  $controller('listadoAbstractCtrl', {
    $scope: $scope
  });

  $scope.agregaCampos = false;
  $scope.confirma = 0; //contador de Campos agregados

  $scope.initTablasNew = function() {
    $scope.model = TablasMapper.getModelAlta($stateParams.data.response.values.list);
    
  }

  $scope.initTablasNew();

  $scope.doConfirmarNew = function(){
    CommonUtility.showWait()

    var tabla = new Object();
    tabla.tab = "newCampos";
    tabla.fields = ($scope.agregaCampos) ? TablasMapper.getFormAltaCampos($scope.model) : TablasMapper.getFormAlta($scope.model);

    TablasFactory["confirm"].save({
      sessionId: CommonUtility.getSessionId()
    }, tabla, function(data) {
      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error);
      } else {
        CommonUtility.closeWait();
        $scope.model = TablasMapper.getModelAltaCampos(data.response.values.list);
        $scope.agregaCampos = true;
        $scope.confirma++;
      }
    });
  }

  $scope.doBack = function() {
    CommonUtility.showWait()
    TablasFactory["back"].query({
      sessionId: CommonUtility.getSessionId()
    }, function(data) {
      $state.go("crearTabla", {
        data: data
      });
      CommonUtility.closeWait();
    })
  }
  
  $scope.doBackForm = function() {
    CommonUtility.showWait()
    TablasFactory["backFormNew"].query({
      sessionId: CommonUtility.getSessionId()
    }, function(data) {
      CommonUtility.closeWait();
      $scope.model = TablasMapper.getModelAlta(data.response.values.list);
      $scope.agregaCampos = false;
      $scope.confirma = 0;
    })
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

  $scope.hasError = function(data) {
    if (data["typeResponse"] == EnumKeys.getTypeResponseError()) {
      return true
    }
    if (data["typeResponse"] == EnumKeys.getTypeResponseSesionError()) {
      return true
    }
  }
});