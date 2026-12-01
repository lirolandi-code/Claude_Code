'use strict';

angular.module('Visualizar.Tablas', []).controller('tablasVisualizarCtrl', function($scope, $state, $stateParams, $controller, EnumKeys, ConceptosFactory, TablasMapper, TablasFactory, CommonUtility, LookUpUtility) {
  $controller('listadoAbstractCtrl', {
    $scope: $scope
  });


  $scope.initTablasVisualizar = function() {
    $scope.model = TablasMapper.getModelVisualizar($stateParams.data.response.values);

  }

  $scope.initTablasVisualizar();

  $scope.doPaginate = function(paginateType) {
    CommonUtility.showWait()
    TablasFactory["paginateVisualizar"].query({
      sessionId: CommonUtility.getSessionId(),
      paginateType: paginateType
    }, function(data) {
      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      } else {
        $scope.model.filas = data.response.values.filas;
      }
      CommonUtility.closeWait();
    })
  }

  $scope.doBack = function() {
    CommonUtility.showWait()
    TablasFactory["confirmEnter"].query({
      sessionId: CommonUtility.getSessionId()
    }, function(data) {
      $state.go("crearTabla", {
        data: data
      });
      CommonUtility.closeWait();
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
