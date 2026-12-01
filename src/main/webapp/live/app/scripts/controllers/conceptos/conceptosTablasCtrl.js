'use strict';

angular.module('Listado.Tablas', []).controller('conceptosTablasCtrl', function($scope, $state, $stateParams, $controller, EnumKeys, TablasMapper, TablasFactory, ConceptosFactory, CommonUtility, LookUpUtility) {
  $controller('listadoAbstractCtrl', {
    $scope: $scope
  });

  $scope.mapperList = TablasMapper;
  $scope.service = TablasFactory;
  $scope.entityName = "Tablas";

  $scope.deleteTemplate = "views/pages/common/dialogs/delete.html";
  $scope.nuevoTemplate = "views/pages/common/dialogs/nuevoAlfanumerico.html";
  $scope.selected = "";

  $scope.initTablas = function() {
    $scope.withPagination = false;

    if ($stateParams.data == null) {
      $scope.init();
    } else {
      $scope.createModel($stateParams.data);
    }
  }

  $scope.initTablas();

  $scope.doNew = function(codigo) {
    CommonUtility.showWait()

    var jsonEnviar = new Object()

    jsonEnviar["cursorX"] = 22;
    jsonEnviar["cursorY"] = 5;
    jsonEnviar["value"] = codigo;

    var newArray = new Array();
    newArray.push(jsonEnviar);

    $scope.service["tablasNew"].save({
      sessionId: CommonUtility.getSessionId()
    }, newArray, function(data) {
      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      } else {
        CommonUtility.closeWait();
        $state.go("tablasNew", {
          data: data
        });
      }
      CommonUtility.closeWait()

    })

    $scope.modal.showModalNuevoAlfanumerico = false;
  }

  $scope.doDelete = function() {
    CommonUtility.showWait()

    var fila = new Object()
    fila["cursorX"] = $scope.selected["cursorX"] + 1;
    fila["cursorY"] = $scope.selected["cursorY"];

    TablasFactory["suprimir"].save({
      sessionId: CommonUtility.getSessionId()
    }, fila, function(data) {
      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      } else {
        TablasFactory["confirmEnter"].query({
            sessionId: CommonUtility.getSessionId()
          },
          function(data) {
            if ($scope.hasError(data) == true) {
              CommonUtility.showErrorMessage(data.error)
            } else {
              CommonUtility.closeWait()
              $state.go($state.current, { data: data }, { reload: true });
            }
          })
      }
      CommonUtility.closeWait()
    })
    $scope.modal.showModalDelete = false;
  }

  $scope.search = function(codigoSearch, event) {

    var fieldToSearch = new Object();
    fieldToSearch.cursorY = 5;
    fieldToSearch.cursorX = 68;
    fieldToSearch.name = "";
    fieldToSearch.value = codigoSearch;
    fieldToSearch.hasLook = false;

    var searchArray = new Array();

    if (CommonUtility.isKeyPressedEnter(event)) {
      searchArray.push(fieldToSearch);
      CommonUtility.showWait()
      $scope.service["tablasSearch"].save({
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

  $scope.doEditar = function(tabla) {
    CommonUtility.showWait()

    var fila = new Object()
    fila["cursorX"] = tabla["cursorX"] + 1;
    fila["cursorY"] = tabla["cursorY"];

    TablasFactory["editar"].save({
      sessionId: CommonUtility.getSessionId()
    }, fila, function(data) {
      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      } else {
        CommonUtility.closeWait()
        $state.go("tablasEditar", {
          data: data
        });
      }
      CommonUtility.closeWait()
    })
  }

  $scope.doVisualizar = function(tabla) {
    CommonUtility.showWait()

    var fila = new Object()
    fila["cursorX"] = tabla["cursorX"] + 1;
    fila["cursorY"] = tabla["cursorY"];

    TablasFactory["visualizar"].save({
      sessionId: CommonUtility.getSessionId()
    }, fila, function(data) {
      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      } else {
        CommonUtility.closeWait()
        $state.go("tablasVisualizar", {
          data: data
        });
      }
      CommonUtility.closeWait()
    })
  }

  $scope.doSalir = function() {
    CommonUtility.showWait()

    TablasFactory["salir"].query({
      sessionId: CommonUtility.getSessionId()
    }, function(data) {
      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      } else {
        CommonUtility.closeWait()
        data.vuelveAbmTablas = true;
        $state.go("conceptosEditar", {
          data: data
        });
      }
      CommonUtility.closeWait()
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
