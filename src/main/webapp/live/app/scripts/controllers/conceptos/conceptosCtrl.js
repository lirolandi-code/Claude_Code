'use strict';

angular.module('Listado.Conceptos', []).controller('conceptosCtrl', function($scope, $state, $stateParams, $controller, CommonFactory, EnumKeys, CommonUtility, LookUpUtility, ngDialog, ConceptosFactory, ListadoData, ConceptosConceptosMapper) {
  $controller('listadoAbstractCtrl', {
    $scope: $scope
  });

  $scope.mapperList = ConceptosConceptosMapper;
  //$scope.mapperLookup = LiquidacionesConsultaLookupMapper
  $scope.service = ConceptosFactory;
  $scope.entityName = "Conceptos";

  $scope.deleteTemplate = "views/pages/common/dialogs/delete.html";
  $scope.nuevoTemplate = "views/pages/common/dialogs/nuevo.html";

  $scope.tipo = 'concepto';

  $scope.initConceptos = function() {
    $scope.withPagination = false
    //$scope.afterCreateModel = onModelCreated;
    if ($stateParams.data == null) {
      $scope.init();
    } else {
      $scope.createModel($stateParams.data);
    }
    $scope.tipo = (CommonUtility.getTipoTrabajoConceptos()!=null)?CommonUtility.getTipoTrabajoConceptos():'concepto';
  }

  $scope.initConceptos();


  $scope.search = function(fieldToSearch, event) {

    var searchArray = new Array();

    if (CommonUtility.isKeyPressedEnter(event)) {
      searchArray.push(fieldToSearch);
      CommonUtility.showWait()
      $scope.service["conceptosSearch"].save({
        sessionId: CommonUtility.getSessionId()
      }, searchArray, function(data) {
        if ($scope.hasError(data) == true) {
          CommonUtility.showErrorMessage(data.error)
        } else {
          $scope.createModel(data)
        }

        CommonUtility.closeWait()
      })
    }
  }

  $scope.cambiarTipo = function(data) {
    CommonUtility.showWait()
    CommonUtility.setTipoTrabajoConceptos($scope.tipo);

    ConceptosFactory["cambiarTipo"].query({
      sessionId: CommonUtility.getSessionId()
    }, function(data) {
      $scope.createModel(data)
      CommonUtility.closeWait();
    })
  }

  $scope.doNew = function(codigo) { //,event

    var jsonEnviar = new Object()

    jsonEnviar["cursorX"] = 18;
    jsonEnviar["cursorY"] = 5;
    jsonEnviar["value"] = codigo;

    var newArray = new Array();

    //if (CommonUtility.isKeyPressedEnter(event)) {
    newArray.push(jsonEnviar);
    CommonUtility.showWait()
    $scope.service["conceptosNew"].save({
      sessionId: CommonUtility.getSessionId()
    }, newArray, function(data) {
      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      } else {
        CommonUtility.closeWait();
        $state.go("conceptosNew", {
          data: data
        });
      }

      CommonUtility.closeWait()

    })

    $scope.modal.showModalNuevo = false;
    //}
  }

  $scope.doDelete = function(selected) {
    var fila = new Object()

    fila["cursorX"] = $scope.selected["cursorX"]
    fila["cursorY"] = $scope.selected["cursorY"]

    CommonUtility.showWait()
    ConceptosFactory["suprimir"].save({
      sessionId: CommonUtility.getSessionId()
    }, fila, function(data) {
      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      } else {
        ConceptosFactory["confirm"].save({
            sessionId: CommonUtility.getSessionId()
          },
          function(data) {
            if ($scope.hasError(data) == true) {
              CommonUtility.showErrorMessage(data.error)
            } else {
              CommonUtility.closeWait()
              $state.go($state.current, {data: data}, {reload: true});
            }
          })

      }
      CommonUtility.closeWait()
    })
    $scope.modal.showModalDelete = false
  }

  $scope.doCopy = function(selected) {
    CommonUtility.showWait()
    // $scope.model["cursorX"] =selected["cursorX"]
    //$scope.model["cursorY"] =selected["cursorY"]

    var form = new Object()
    form["cursorX"] = selected["cursorX"]
    form["cursorY"] = selected["cursorY"]

    ConceptosFactory["conceptosCopiar"].save({
      sessionId: CommonUtility.getSessionId()
    }, form, function(data) {
      CommonUtility.closeWait();

      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      } else {
        $state.go("conceptosCopiar", {
          data: data
        });
      }
    })
  }

  $scope.doEditar = function(selected, soloVisualiza) {
    CommonUtility.showWait()

    var form = new Object()
    form["cursorX"] = selected["cursorX"]
    form["cursorY"] = selected["cursorY"]

    ConceptosFactory["conceptosEditar"].save({
      sessionId: CommonUtility.getSessionId()
    }, form, function(data) {
      CommonUtility.closeWait();

      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      } else {
        data.soloVisualiza = soloVisualiza;
        $state.go("conceptosEditar", {
          data: data
        });
      }
    })
  }

  $scope.doVisualizar = function(selected) {

  }

  $scope.doImprimir = function(selected) {
    
  }

  $scope.hasError = function(data) {

    if (data["typeResponse"] == EnumKeys.getTypeResponseError()) {
      return true
    }
    if (data["typeResponse"] == EnumKeys.getTypeResponseSesionError()) {
      return true
    }
  }
});
