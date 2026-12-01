'use strict';

angular.module('Listado.Patologias', []).controller('patologiasCtrl', function($scope, $state, $stateParams, $controller, CommonFactory, EnumKeys, CommonUtility, LookUpUtility, ngDialog, PatologiasFactory, ListadoData, PatologiasMapper) {
  $controller('listadoAbstractCtrl', {
    $scope: $scope
  });

  $scope.mapperList = PatologiasMapper;
  $scope.service = PatologiasFactory;
  $scope.entityName = "Patologias";

  $scope.deleteTemplate = "views/pages/common/dialogs/dialogEliminar.html";
  $scope.dialogTemplate = "views/pages/common/dialogs/dialogAltaOEdicion.html";

  $scope.modal = {
    showDialogAltaOEdicion: false,
    showConfirmEliminar: false,
    titulo: "Patología",
    tipo: "",
    id: null,
    campos: []
  }

  $scope.patologias = new Array();

  $scope.initPatologias = function() {

    CommonUtility.showWait()

    $scope.service["listPatologias"].query({
      sessionId: CommonUtility.getSessionId()
    }, function(data) {
      $scope.patologias = data;
      CommonUtility.closeWait();
    })
  }

  $scope.initPatologias();


  $scope.doEditar = function(id) {
    $scope.service["editar"].save({
      sessionId: CommonUtility.getSessionId()
    }, id, function(data) {
      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      } else {
        $state.go("editarPatologias", {
          data: data
        });
      }
      CommonUtility.closeWait();
    })
  }

  $scope.showNuevaPatologia = function() {
    $scope.modal.showDialogAltaOEdicion = true;
    $scope.modal.tipoDialog = "Crear";
    $scope.modal.id = null;
    $scope.modal.campos = [];
    $scope.modal.campos.push({ label: "Nombre", maxlength: 50, required: true, value: "" });

  }

  $scope.showEdicionPatologia = function(selected) {
    $scope.modal.showDialogAltaOEdicion = true;
    $scope.modal.tipoDialog = "Editar";
    $scope.modal.id = selected.id;
    $scope.modal.campos = [];
    $scope.modal.campos.push({ label: "Nombre", maxlength: 50, required: true, value: selected.nombre });
  }

  $scope.showEliminarPatologia = function(id, nombre) {
    $scope.modal.showConfirmEliminar = true;
    $scope.modal.id = id;
    $scope.modal.nombre = nombre;
  }

  $scope.doAccion = function(id, campos, tipoAccion) {
    var accion = (tipoAccion == "Crear") ? "alta" : "editar";
    var jsonEnviar = new Object()
    jsonEnviar["id"] = id;
    jsonEnviar["nombre"] = campos[0].value;

    $scope.service[accion].save({
      sessionId: CommonUtility.getSessionId()
    }, jsonEnviar, function(data) {
      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      } else {
        $scope.modal.showDialogAltaOEdicion = false;
        setTimeout(function() {
          var success = (tipoAccion == "Crear") ? "creó" : "editó";
          CommonUtility.showSuccessMessage("La patología se " + success + " correctamente")
        }, 300);
        $scope.initPatologias()
      }
      CommonUtility.closeWait();
    })
  }

  $scope.doEliminar = function(id, nombre) {
    var jsonEnviar = new Object()
    jsonEnviar["id"] = id;
    jsonEnviar["nombre"] = nombre;

    $scope.service["eliminar"].save({
      sessionId: CommonUtility.getSessionId()
    }, jsonEnviar, function(data) {
      if (data.error != null) {
        CommonUtility.showErrorMessage(data.error)
        $scope.modal.showConfirmEliminar = false;
      } else {
        $scope.modal.showConfirmEliminar = false;
        setTimeout(function() {
          CommonUtility.showSuccessMessage("La Patología se eliminó correctamente")
        }, 300);
        $scope.initPatologias()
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
})

.filter('capitalize', function() {
    return function(input) {
      return (!!input) ? input.charAt(0).toUpperCase() + input.substr(1).toLowerCase() : '';
    }
})

;
