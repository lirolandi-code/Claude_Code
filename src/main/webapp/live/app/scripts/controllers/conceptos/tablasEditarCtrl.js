'use strict';

angular.module('Editar.Tablas', []).controller('tablasEditarCtrl', function($scope, $state, $stateParams, $controller, EnumKeys, ConceptosFactory, TablasMapper, TablasFactory, CommonUtility, LookUpUtility) {
  $controller('listadoAbstractCtrl', {
    $scope: $scope
  });

  $scope.editaLista = false;
  $scope.editaCampos = false;
  $scope.selected = "";
  $scope.deleteTemplate = "views/pages/common/dialogs/delete.html";

  $scope.initTablasEditar = function() {
    $scope.model = TablasMapper.getModelEditar($stateParams.data.response.values.list);

  }

  $scope.initTablasEditar();

  $scope.doPaginate = function(paginateType) {
    CommonUtility.showWait()
    TablasFactory["paginateEditar"].query({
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
    TablasFactory["back"].query({
      sessionId: CommonUtility.getSessionId()
    }, function(data) {
      if($scope.editaCampos){
        $scope.model.filas = data.response.values.filas;
        $scope.editaLista = true;
        $scope.editaCampos = false;
      } else {
        $state.go("crearTabla", {
          data: data
        });
        CommonUtility.closeWait();
      }
      CommonUtility.closeWait();
    })
  }

  $scope.doBackForm = function() {
    CommonUtility.showWait()
    TablasFactory["backFormNew"].query({
      sessionId: CommonUtility.getSessionId()
    }, function(data) {
      CommonUtility.closeWait();
      $scope.model = TablasMapper.getModelEditar(data.response.values.list);
      $scope.editaLista = false;
    })
  }

  $scope.doConfirm = function() {
    CommonUtility.showWait()

    var tabla = new Object();
    tabla.tab = "editarLista";
    tabla.fields = ($scope.editaCampos) ? TablasMapper.getFormAltaCampos($scope.model) : TablasMapper.getFormEditar($scope.model);

    TablasFactory["confirm"].save({
      sessionId: CommonUtility.getSessionId()
    }, tabla, function(data) {
      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error);
      } else {
        CommonUtility.closeWait();
        $scope.model = TablasMapper.getModelEditarLista(data.response.values);
        $scope.editaLista = true;
        $scope.editaCampos = false;
        // $scope.confirma++;
      }
    });
  }

  $scope.doDelete = function() {
    CommonUtility.showWait()

    var fila = new Object()
    fila["cursorX"] = $scope.selected["cursorX"];
    fila["cursorY"] = $scope.selected["cursorY"];

    TablasFactory["suprimir"].save({
      sessionId: CommonUtility.getSessionId()
    }, fila, function(data) {
      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      } else {
        TablasFactory["confirmDelete"].query({
            sessionId: CommonUtility.getSessionId()
          },
          function(data) {
            if ($scope.hasError(data) == true) {
              CommonUtility.showErrorMessage(data.error)
            } else {
              CommonUtility.closeWait()
              $scope.model.filas = data.response.values.filas;
              //$state.go($state.current, { data: data }, { reload: true });
            }
          })
      }
      CommonUtility.closeWait()
    })
    $scope.modal.showModalDelete = false;
  }

  $scope.doCambiar = function(selected) {
    CommonUtility.showWait()

    var fila = new Object()
    fila["cursorX"] = selected["cursorX"];
    fila["cursorY"] = selected["cursorY"];

    TablasFactory["cambiarArgumento"].save({
      sessionId: CommonUtility.getSessionId()
    }, fila, function(data) {
      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      } else {
        $scope.model = TablasMapper.getModelAltaCampos(data.response.values.list);
        $scope.editaCampos = true;
      }
      CommonUtility.closeWait()
    })
  }

  $scope.search = function(codigoSearch, event) {
    var fieldToSearch = new Object();
    fieldToSearch.cursorY = 9;
    fieldToSearch.cursorX = 63;
    fieldToSearch.name = "";
    fieldToSearch.value = codigoSearch;
    fieldToSearch.hasLook = false;

    var searchArray = new Array();

    if (CommonUtility.isKeyPressedEnter(event)) {
      searchArray.push(fieldToSearch);
      CommonUtility.showWait()
      TablasFactory["tablasEditarSearch"].save({
        sessionId: CommonUtility.getSessionId()
      }, searchArray, function(data) {
        if ($scope.hasError(data) == true) {
          CommonUtility.showErrorMessage(data.error)
        } else {
          $scope.model.filas = data.response.values.filas;
        }
        CommonUtility.closeWait()
      })
    }
  }

  $scope.doNewArgumento = function(argumentoNew, event) {
    var field = new Object();
    field.cursorY = 9;
    field.cursorX = 25;
    field.name = "";
    field.value = argumentoNew;
    field.hasLook = false;

    var newArray = new Array();

    if (CommonUtility.isKeyPressedEnter(event)) {
      newArray.push(field);
      CommonUtility.showWait()
      TablasFactory["tablasNewArgumento"].save({
        sessionId: CommonUtility.getSessionId()
      }, newArray, function(data) {
        if ($scope.hasError(data) == true) {
          CommonUtility.showErrorMessage(data.error)
        } else {
          $scope.model = TablasMapper.getModelAltaCampos(data.response.values.list);
          $scope.editaCampos = true;
        }
        CommonUtility.closeWait()
      })
    }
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
