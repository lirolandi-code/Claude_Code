'use strict';

angular.module('Listado.LiquidacionesCierre', []).controller('liquidacionesCierreCtrl', function($scope, $state, $stateParams, $controller, CommonFactory, EnumKeys, CommonUtility, LookUpUtility, MenuUtility, ngDialog, LiquidacionesFactory, LiquidacionesCierreFactory, LiquidacionesCierreMapper, PrincipalMapper, ListadoData) {
  $controller('listadoAbstractCtrl', {
    $scope: $scope
  });

  $scope.lookUp = LookUpUtility;
  $scope.deleteTemplate = "views/pages/common/dialogs/delete.html";
  $scope.mapperList = LiquidacionesCierreMapper;

  //$scope.entityName = "LiquidacionesCierre";
  $scope.service = LiquidacionesCierreFactory;
  $scope.mostrarMensajeOperacionExitosa = false;

  $scope.initLiquidacionesCierre = function() {
    //$scope.afterCreateModel = onModelCreated;
    $scope.createModel($stateParams.data);

  }

  $scope.doDelete = function(selected) {
      var fila = new Object()

      fila["cursorX"] = $scope.selected["cursorX"]
      fila["cursorY"] = $scope.selected["cursorY"]

      CommonUtility.showWait()
      LiquidacionesCierreFactory["suprimir"].save({
        sessionId: CommonUtility.getSessionId()
      }, fila, function(data) {
        if ($scope.hasError(data) == true) {
          CommonUtility.showErrorMessage(data.error)
        } else {
          LiquidacionesCierreFactory["confirm"].save({
              sessionId: CommonUtility.getSessionId()
            },
            function(data) {
              if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
              } else {
                   CommonUtility.closeWait()
                $state.go("liquidaciones")
              }
            })

        }
        CommonUtility.closeWait()
      })
      $scope.modal.showModalDelete = false

      console.log("ARGUMENTS", arguments)
   

  }

  function onModelCreated(data) {
    for (var x in data.opcionesDisponibles) {
      if (data.opcionesDisponibles[x]["id"] == 2) {
        $scope.puedeEditar = true
      }
      if (data.opcionesDisponibles[x]["id"] == 4 && data.opcionesDisponibles[x]["text"] == "Suprimir") {
        $scope.puedeBorrar = true
      }
      if (data.opcionesDisponibles[x]["id"] == 4 && data.opcionesDisponibles[x]["text"] == "Anular") {
        $scope.puedeAnular = true
      }
      if (data.opcionesDisponibles[x]["id"] == 5) {
        $scope.puedeVisualizar = true
      }
      if (data.opcionesDisponibles[x]["id"] == 6) {
        $scope.puedeJustificar = true
      }
      if (data.opcionesDisponibles[x]["id"] == 7) {
        $scope.puedeInjustificar = true
      }
      if (data.opcionesDisponibles[x]["id"] == 'F10') {
        $scope.puedeAlta = true
      }
    }
  }
  $scope.doVolverListado = function() {
    $state.go("liquidaciones");

  }
  $scope.definirCierre = function(selected, tipo) {
    CommonUtility.showWait()
    //Guarda el elemento seleccionado de la lista
    var fila = new Object()

    fila["cursorX"] = selected["cursorX"]
    fila["cursorY"] = selected["cursorY"]

    LiquidacionesCierreFactory["listLiquidacionesCierreDefinir"].query({
      sessionId: CommonUtility.getSessionId()
    }, fila, function(data) {
      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      }
      CommonUtility.closeWait();
      data.permiteEditar = (tipo.search('ESP') >= 0) ? true : false;
      $state.go("liquidacionesCierreDefinir", {
        data: data
      });
    })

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

  $scope.initLiquidacionesCierre()

});
