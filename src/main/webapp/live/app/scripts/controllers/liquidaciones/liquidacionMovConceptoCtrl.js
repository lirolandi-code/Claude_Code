'use strict';

angular.module('Listado.LiquidacionesMovConceptos', []).controller('liquidacionesMovConceptosCtrl', function($scope, $state, $stateParams, $controller, CommonFactory, EnumKeys, CommonUtility, LookUpUtility, ngDialog, LiquidacionesFactory, ListadoData, ConceptosMapper, LegajoFotoFactory) {
  $controller('listadoAbstractCtrl', {
    $scope: $scope
  });

  $scope.mapperList = ConceptosMapper
  $scope.service = LiquidacionesFactory;
  $scope.modal.showListadoDinamico = false
  $scope.seleccionAutomatica = false
  $scope.deleteTemplate = "views/pages/common/dialogs/delete.html";

  $scope.legajo = "";
  $scope.apeNom = "";

  $scope.legajoTieneFoto = false;
  $scope.backgroundImgUrl = "";

  $scope.hasError = function(data) {
    if (data["typeResponse"] == EnumKeys.getTypeResponseError()) {
      return true
    }
    if (data["typeResponse"] == EnumKeys.getTypeResponseSesionError()) {
      return true
    }
  }

  $scope.initLiquidacionesMovConcepto = function() {

    $scope.withPagination = false
    //$scope.afterCreateModel = onModelCreated;
    if ($stateParams.data == null) {
      $scope.init();
    } else {
      setTimeout(function() {
        //Si la data que me viene ,tiene Error
        CommonUtility.cleanModalBasura();
        $scope.createModel($stateParams.data)
        $scope.legajo = CommonUtility.getLegajoSelected();
        $scope.apeNom = CommonUtility.getApeNomSelected();
        $scope.obtenerImagen()

      }, 10);
    }
  }


  $scope.obtenerImagen = function() {
    var numeroLegajo = $scope.legajo;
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

  $scope.doDelete = function(selected) {
    var fila = new Object()

    fila["cursorX"] = $scope.selected["cursorX"]
    fila["cursorY"] = $scope.selected["cursorY"]

    CommonUtility.showWait()
    LiquidacionesFactory["suprimirMovConcepto"].save({
      sessionId: CommonUtility.getSessionId()
    }, fila, function(data) {
      CommonUtility.closeWait()

      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      }
      // $state.go("liquidacionesMovConceptos", {
      //   data: data
      // });
      $state.go($state.current, { data: data }, { reload: true });
    })
    $scope.modal.showModalDelete = false

    console.log("ARGUMENTS", arguments)
  }

  $scope.createModelLookup = function(data) {
    if (CommonUtility.isAnyError(data) == false) {
      $scope.modelLookup = $scope.mapperList.getModel(data["response"]["values"])
    } else {
      CommonUtility.showErrorMessage(data.error)
    }
  }

  $scope.onHidePopup = function() {
    if ($scope.seleccionAutomatica == false) {
      $scope.executeReturn()
    }
    $scope.seleccionAutomatica = false

  }
  $scope.executeReturn = function() {
    CommonUtility.showWait()
    $scope.service["backToLegajos"].query({
      sessionId: CommonUtility.getSessionId()
    }, function(data) {
      $state.go("liquidacionesMov", {
        data: data
      });
      CommonUtility.closeWait();
    })
  }

  $scope.doEditar = function(selected) {
    CommonUtility.showWait()

    var form = new Object()
    form["cursorX"] = selected["cursorX"]
    form["cursorY"] = selected["cursorY"]

    LiquidacionesFactory["editarConcepto"].save({
      sessionId: CommonUtility.getSessionId()
    }, form, function(data) {
      CommonUtility.closeWait();
      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      } else {
        $state.go("edicionConcepto", {
          form: data
        });
      }
    })
  }

  $scope.doAlta = function(data) {
    CommonUtility.showWait()
    LiquidacionesFactory["getConceptoAlta"].save({
      sessionId: CommonUtility.getSessionId()
    }, function(data) {
      CommonUtility.closeWait();
      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      } else {
        $state.go("altaConcepto", {
          data: data
        });
      }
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

  $scope.initLiquidacionesMovConcepto();

});
