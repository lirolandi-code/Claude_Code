'use strict';

angular.module('Alta.Conceptos', []).controller('conceptosNewCtrl', function($scope, $state, $stateParams, $controller, EnumKeys, ConceptosConceptosMapper, ConceptosFactory, CommonUtility, LookUpUtility) {
  $controller('conceptosEditCtrl', {
    $scope: $scope
  });


  // $scope.initConceptosAlta = function() {
  //   console.log("LA DAT ES ,", $stateParams.data)
  //   $scope.newConcepto = true;
  //   if($scope.tipo == 'auxiliar') {
  //     $scope.model = ConceptosConceptosMapper.getModelAltaAux($stateParams.data.response.values.list);
  //     $scope.quitarEspacios();
  //   } else{
  //     var modelCopy = ConceptosConceptosMapper.getModelAlta($stateParams.data.response.values.list);
  //     modelCopy = $scope.reacomodarDatos("DEF", modelCopy);
  //     $scope.model = angular.copy(modelCopy);
  //   }
  // }


  // $scope.initConceptosAlta()


  $scope.hasError = function(data) {

    if (data["typeResponse"] == EnumKeys.getTypeResponseError()) {
      return true
    }
    if (data["typeResponse"] == EnumKeys.getTypeResponseSesionError()) {
      return true
    }
  }
});
