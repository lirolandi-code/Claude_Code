'use strict';

angular.module('Listado.Novedad.Agentes', ['ngDialog']).controller('agentesCtrl', function($scope, $controller, $state, $stateParams, AgentesMapper, ListadoData, CommonUtility, NovedadFactory, ngDialog, AgenteMapper, EnumKeys) {
  $controller('listadoAbstractCtrl', {
    $scope: $scope
  });

  $scope.mapperList = AgentesMapper
  $scope.service = NovedadFactory;

  $scope.getAgentesFromParams = function() {
    return $stateParams.data
  }
  $scope.getListado = function() {
    $scope.model = AgentesMapper.getModel($scope.getAgentesFromParams())
  }

  $scope.doView = function(selected, apeNom) {
    CommonUtility.showWait()
    $scope.model["cursorX"] = selected["cursorX"]
    $scope.model["cursorY"] = selected["cursorY"]

    NovedadFactory["seleccionAgente"].save({
      sessionId: CommonUtility.getSessionId()
    }, AgenteMapper.getForm($scope.model), function(data) {
      //AltaNovedadUtility.setNovedadMainData(data["response"]["values"]);
      // $state.go("altaNovedadSeccionPrincipal");
      CommonUtility.closeWait()
      if ($scope.isAnyError(data)) {
        CommonUtility.showErrorMessage(data.error)
      } else {
        apeNom = $scope.reacomodarApeNom(apeNom);
        CommonUtility.setApeNomSelected(apeNom);
        $state.go("altaNovedadSeccionPrincipal", {
          data: data["response"]["values"]
        });
      }
    })
  }
  
  $scope.reacomodarApeNom = function(apeNomDep) {
    apeNomDep = apeNomDep.split(" "); //quito la dependencia
    var apeNom = "";
    for (var i = 0; i < apeNomDep.length; i++) {
      if (apeNomDep[i] == "") {
        apeNomDep.splice(i, 1);
        i--;
      }
    }
    for (var i = 0; i < apeNomDep.length - 1; i++) {
      apeNom += apeNomDep[i] + " ";
    }
    return apeNom;
  }
  $scope.init = function() {
    $scope.getListado()
  }
  $scope.init();
  $scope.isAnyError = function(data) {
    if (data["typeResponse"] == EnumKeys.getTypeResponseError()) {
      return true
    }
    if (data["typeResponse"] == EnumKeys.getTypeResponseSesionError()) {
      return true
    }
    return false
  }

});
