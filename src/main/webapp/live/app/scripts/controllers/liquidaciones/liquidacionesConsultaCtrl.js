'use strict';

angular.module('Listado.LiquidacionesConsulta', []).controller('liquidacionesConsultaCtrl', function($scope, $state, $stateParams, $controller, CommonFactory, EnumKeys, CommonUtility, LookUpUtility, ngDialog, LiquidacionesFactory, ListadoData, LiquidacionesConsultaMapper, LiquidacionesConsultaFactory, LiquidacionesConsultaLookupMapper) {
  $controller('listadoAbstractCtrl', {
    $scope: $scope
  });

  $scope.mapperList = LiquidacionesConsultaMapper
  $scope.mapperLookup = LiquidacionesConsultaLookupMapper
  $scope.service = LiquidacionesFactory;
  $scope.showListadoEspecial = "views/pages/novedad/lookup/listadoPaginacion.html";
  $scope.serviceLookup = LiquidacionesFactory["lookupPrincipalConsulta"];
  $scope.serviceLookupPaginate = LiquidacionesFactory["lookupPrincipalConsultaPaginate"];
  $scope.modal.showListadoDinamico = false
  $scope.seleccionAutomatica = false

  $(function() { //inicializo los tooltip con jquery
    $('[data-toggle="tooltip"]').tooltip();
  });

  $scope.initLiquidacionesConsulta = function() {
    $scope.withPagination = false
    //$scope.afterCreateModel = onModelCreated;
    if ($stateParams.data == null) {
      $scope.init();
    } else {
      $scope.createModel($stateParams.data)
    }
  }

  $scope.initLiquidacionesConsulta();

  $scope.onSelectedLookupRow = function(data, legajo, agente) {
    var selected = {}
    selected["cursorX"] = data["cursorX"]
    selected["cursorY"] = data["cursorY"]
    LiquidacionesFactory["lookupPrincipalConsultaSeleccion"].save({
        sessionId: CommonUtility.getSessionId()
      }, selected,
      function(data) {
        $scope.seleccionAutomatica = true
        $scope.modal.showListadoDinamico = false
        
        if ($scope.hasError(data) == true) {
          CommonUtility.showErrorMessage(data.error)
        } else {
          
          
          $state.go("LiquidacionesConsultaSeleccionar", {
                data: data
            });
        }
      })
  }

  $scope.muestraLookup = function(data) {
    if (data == 'Situar en Legajo:') {
      return false
    }
    return true;
  }

  $scope.search = function(fieldToSearch, event) {
    var searchArray = new Array();

    $scope.searchType = fieldToSearch.name
    if (CommonUtility.isKeyPressedEnter(event)) {
      searchArray.push($scope.model.getCamposBusquedaByName(fieldToSearch.name));
      CommonUtility.showWait()
      $scope.service["liquidacionesConsultaSearchPrincipal"].save({
        sessionId: CommonUtility.getSessionId()
      }, searchArray, function(data) {
        if ($scope.hasError(data) == true) {
          CommonUtility.showErrorMessage(data.error)
          
        } else if (fieldToSearch.name == "Situar en Legajo:") {
          $scope.createModel(data)

        } else if (fieldToSearch.name == "Consultar Legajo:") {
          $state.go("LiquidacionesConsultaSeleccionar", {
            data: data
          });
        }

        CommonUtility.closeWait()
      })
    }
  }

  $scope.createModelLookup = function(data) {
    if (CommonUtility.isAnyError(data) == false) {
      $scope.modelLookup = $scope.mapperLookup.getModel(data["response"]["values"])
    } else {
      CommonUtility.showErrorMessage(data.error)
    }
  }

  $scope.executeReturn = function() {
    CommonUtility.showWait()
    $scope.service["return"].query({
      sessionId: CommonUtility.getSessionId()
    }, function(data) {
      CommonUtility.closeWait()
      //$scope.getListado()
    })
  }

  $scope.onHidePopup = function() {
    if ($scope.seleccionAutomatica == false) {
      $scope.executeReturn()
    }
    $scope.seleccionAutomatica = false
  }

  $scope.doVolverListado = function() {
    $state.go("liquidaciones");
  }

  $scope.showLookUpCancel = function() {
    $scope.executeReturn()
  }

  $scope.doGet = function(selected) {
    CommonUtility.showWait()
    // $scope.model["cursorX"] =selected["cursorX"]
    //$scope.model["cursorY"] =selected["cursorY"]

    var form = new Object()
    form["cursorX"] = selected["cursorX"]
    form["cursorY"] = selected["cursorY"]

    LiquidacionesConsultaFactory["listConsultaSeleccionar"].save({
      sessionId: CommonUtility.getSessionId()
    }, form, function(data) {
      CommonUtility.closeWait();

      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      } else {
        $state.go("LiquidacionesConsultaSeleccionar", {
          data: data
        });
      }
    })
  }

  $scope.searchFromModal = function(fieldToSearch, event) {
    var searchArray = new Array();

    $scope.searchType = fieldToSearch.name
    if (CommonUtility.isKeyPressedEnter(event)) {
      searchArray.push(fieldToSearch);
      CommonUtility.showWait()
      $scope.service["liquidacionesConsultaSearchPrincipal"].save({
        sessionId: CommonUtility.getSessionId()
      }, searchArray, function(data) {
        CommonUtility.closeWait()

        if ($scope.hasError(data) == true) {
          CommonUtility.showErrorMessage(data.error)
        } else {
          $scope.createModelLookup(data)

        }
      })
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
