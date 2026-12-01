'use strict';

angular.module('Listado.Variables', []).controller('variablesCtrl', function($scope, $state, $stateParams, $controller, CommonFactory, EnumKeys, CommonUtility, LookUpUtility, ngDialog, VariablesFactory, ListadoData, VariablesMapper) {
  $controller('listadoAbstractCtrl', {
    $scope: $scope
  });

  $scope.mapperList = VariablesMapper;
  $scope.service = VariablesFactory;
  $scope.entityName = "Variables";

  $scope.deleteTemplate = "views/pages/common/dialogs/dialogEliminar.html";
  $scope.dialogTemplate = "views/pages/common/dialogs/dialogAltaOEdicion.html";

  $scope.modal = {
    showDialogAltaOEdicion: false,
    showConfirmEliminar: false,
    titulo: "Variable",
    tipo: "",
    id: null,
    campos: []
  }

  $scope.variables = new Array();

  $scope.init = function() {

    CommonUtility.showWait()

    $scope.service["listVariables"].query({
      sessionId: CommonUtility.getSessionId()
    }, function(data) {
      $scope.variables = data;
      CommonUtility.closeWait();
    })
  }

  $scope.init();


  $scope.showNuevaVariable = function() {
    $scope.modal.showDialogAltaOEdicion = true;
    $scope.modal.tipoDialog = "Crear";
    $scope.modal.id = null;
    $scope.modal.campos = [];
    $scope.modal.campos.push({ label: "Nombre", maxlength: 50, required: true, value: "" }, 
                              { label: "Descripción", maxlength: 100, value: "" }, 
                              { label: "Valor", maxlength: 50, required: true, value: "" });
  }

  $scope.showEdicionVariable = function(selected) {
    $scope.modal.showDialogAltaOEdicion = true;
    $scope.modal.tipoDialog = "Editar";
    $scope.modal.id = selected.id;
    $scope.modal.campos = [];
    $scope.modal.campos.push({ label: "Nombre", maxlength: 50, required: true, value: selected.nombre }, 
                              { label: "Descripción", maxlength: 100, value: selected.descripcion }, 
                              { label: "Valor", maxlength: 50, required: true, value: selected.valor });
  }

  $scope.showEliminarVariable = function(id, nombre) {
    $scope.modal.showConfirmEliminar = true;
    $scope.modal.id = id;
    $scope.modal.nombre = nombre;
  }

  $scope.doAccion = function(id, campos, tipoAccion) {
    var accion = (tipoAccion == "Crear") ? "alta" : "editar";
    var jsonEnviar = new Object()
    jsonEnviar["id"] = id;
    jsonEnviar["nombre"] = campos[0].value;
    jsonEnviar["descripcion"] = campos[1].value;
    jsonEnviar["valor"] = campos[2].value;

    $scope.service[accion].save({
      sessionId: CommonUtility.getSessionId()
    }, jsonEnviar, function(data) {
      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      } else {
        $scope.modal.showDialogAltaOEdicion = false;
        setTimeout(function() {
          var success = (tipoAccion == "Crear") ? "creó" : "editó";
          CommonUtility.showSuccessMessage("La variable se " + success + " correctamente")
        }, 300);
        $scope.init()
      }
      CommonUtility.closeWait();
    })
  }

  $scope.doEliminar = function(id, nombre) {
    var jsonEnviar = new Object()
    jsonEnviar["id"] = id;
    jsonEnviar["nombre"] = nombre;
    jsonEnviar["descripcion"] = ""; //no es necesario cargarlo
    jsonEnviar["valor"] = ""; //no es necesario cargarlo

    $scope.service["eliminar"].save({
      sessionId: CommonUtility.getSessionId()
    }, jsonEnviar, function(data) {
      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      } else {
        $scope.modal.showConfirmEliminar = false;
        setTimeout(function() {
          CommonUtility.showSuccessMessage("La variable se eliminó correctamente")
        }, 300);
        $scope.init()
      }
      CommonUtility.closeWait();
    })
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
