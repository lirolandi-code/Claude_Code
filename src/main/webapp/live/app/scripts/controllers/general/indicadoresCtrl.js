'use strict';

angular.module('Listado.Indicadores', []).controller('indicadoresCtrl', function($scope, $state, $stateParams, $controller, CommonFactory, EnumKeys, CommonUtility, LookUpUtility, ngDialog, IndicadoresFactory, ListadoData, IndicadoresMapper) {
  $controller('listadoAbstractCtrl', {
    $scope: $scope
  });

  $scope.entityName = "Indicadores";

  $scope.deleteTemplate = "views/pages/common/dialogs/dialogEliminarGral.html";

  $scope.mostrarForm = false;

  $scope.modal = {
    showDialogAltaOEdicion: false,
    showConfirmEliminar: false,
    titulo: "Indicador",
    tipo: "",
    id: null,
    campos: []
  }

  $scope.indicadores = new Array();

  $scope.indicadorForm = {
    activo: true,
    aplicacion: "D",
    codigo: "",
    descripcion: "",
    id: null,
    indicadores: [],
    porDefectoEnDependencias: "",
    tipoDeGraficoEnLegajos: null,
  };

  $scope.indicadorDependencia = {
    id: null,
    inicioBanda: 0,
    finalBanda: "",
    color: "#3e6c9b",
    idIndicador: null
  };

  $scope.init = function() {

    CommonUtility.showWait()

    IndicadoresFactory["list"].query({
      
    }, function(data) {
      $scope.indicadores = data;
      CommonUtility.closeWait();
    })
  }

  $scope.init();

  function getInicioBandaDisponible(){
    var inicioDisponible = 0;
    if($scope.indicadorForm.indicadores.length>0) {
      for(var i=0; i<$scope.indicadorForm.indicadores.length; i++) {
        inicioDisponible = ($scope.indicadorForm.indicadores[i].finalBanda>inicioDisponible) ? $scope.indicadorForm.indicadores[i].finalBanda : inicioDisponible;
      }
      inicioDisponible++;
    }
    return inicioDisponible;
  }

  function indicadorDependenciaValido(){
    var indicadorValido = true;
    if($scope.indicadorForm.indicadores.length>0) {
      for(var i=0; i<$scope.indicadorForm.indicadores.length; i++) {
        if(($scope.indicadorDependencia.inicioBanda<$scope.indicadorForm.indicadores[i].inicioBanda && 
          $scope.indicadorDependencia.finalBanda>$scope.indicadorForm.indicadores[i].inicioBanda) ||
          ($scope.indicadorDependencia.inicioBanda<$scope.indicadorForm.indicadores[i].finalBanda && 
          $scope.indicadorDependencia.finalBanda>$scope.indicadorForm.indicadores[i].finalBanda) ||
          $scope.indicadorDependencia.inicioBanda==$scope.indicadorForm.indicadores[i].inicioBanda ||
          $scope.indicadorDependencia.finalBanda==$scope.indicadorForm.indicadores[i].finalBanda ||
          $scope.indicadorDependencia.color==$scope.indicadorForm.indicadores[i].color
          ) {
          indicadorValido = false;
          break;
        }
      }
    }
    return indicadorValido;
  }

  $scope.showEliminar = function(id) {
    $scope.modal.showConfirmEliminar = true;
    $scope.modal.id = id;
  }

  $scope.showForm = function(tipo, indicadorEdit) {
    $scope.tipoForm = tipo;
    if(indicadorEdit) {
      $scope.indicadorForm = angular.copy(indicadorEdit);
      $scope.indicadorForm.activo = (indicadorEdit.activo=="A") ? true : false;
    } else {
      $scope.reset();
    }
    $scope.mostrarForm = true;
  }

  $scope.showAgregar = function(indicador) {
    if(indicador) {
      $scope.indicadorDependencia = angular.copy(indicador);
    } else {
      var inicioBanda = getInicioBandaDisponible();
      $scope.indicadorDependencia = {
        id: null,
        inicioBanda: inicioBanda,
        finalBanda: "",
        color: "#3e6c9b",
        idIndicador: null
      };
    }
    $('#modalAgregar').modal({ show: true });
  }

  $scope.close = function() {
    $('#modalAgregar').modal('toggle');
  }

  $scope.volver = function() {
    $scope.mostrarForm = false;
    $scope.reset();
  }

  $scope.reset = function() {
    $scope.indicadorForm = {
      activo: true,
      aplicacion: "D",
      codigo: "",
      descripcion: "",
      id: null,
      indicadores: [],
      porDefectoEnDependencias: "",
      tipoDeGraficoEnLegajos: null,
    };
  }

  $scope.agregar = function() {
    if(indicadorDependenciaValido()){
      if($scope.indicadorDependencia.idIndicador!=null) {
        for(var i=0; i<$scope.indicadorForm.indicadores.length; i++){
          if($scope.indicadorForm.indicadores[i].id==$scope.indicadorDependencia.id) {
            $scope.indicadorForm.indicadores[i] = angular.copy($scope.indicadorDependencia);
            break;
          }
        }
      } else {
        $scope.indicadorDependencia.idIndicador = angular.copy($scope.indicadorForm.id);
        $scope.indicadorForm.indicadores.push($scope.indicadorDependencia);
      }
      
      $scope.close();
      $scope.indicadorDependencia = {
        id: null,
        inicioBanda: 0,
        finalBanda: 0,
        color: "#3e6c9b",
        idIndicador: null
      };
    } else {
      CommonUtility.showErrorMessage("Los valores ingresados se superponen con algún indicador existente.")
    }
  }

  $scope.borrar = function(indicador) {
    for(var i=0; i<$scope.indicadorForm.indicadores.length; i++){
      if($scope.indicadorForm.indicadores[i].id==indicador.id) {
        $scope.indicadorForm.indicadores.splice(i, 1);
        break;
      }
    }
  }

  $scope.seleccionarColor = function(color) {
    $scope.indicadorDependencia.color = color;
    
  }

  $scope.deshabilitarCheckPorDefecto = function() {
    var deshabilitar = false;
    for(var i=0; i<$scope.indicadores.length; i++){
      if($scope.indicadores[i].porDefectoEnDependencias=="D" && $scope.indicadores[i].id != $scope.indicadorForm.id) {
        deshabilitar = true;
        break;
      }
    }
    return deshabilitar;
  }

  $scope.save = function() {
    CommonUtility.showWait()
    var method = ($scope.tipoForm == 'Nuevo Indicador') ? "alta" : "editar";
    $scope.indicadorForm.activo = ($scope.indicadorForm.activo) ? "A" : "I";
    $scope.indicadorForm.porDefectoEnDependencias = ($scope.indicadorForm.porDefectoEnDependencias) ? "D" : "";
    IndicadoresFactory[method].save(
      $scope.indicadorForm
    , function(data) {
      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      } else {
        $scope.mostrarForm = false;
        setTimeout(function() {
          var text = (method == 'alta') ? "El indicador se creo correctamente" : "El indicador se editó correctamente";
          CommonUtility.showSuccessMessage(text)
        }, 300);
        $scope.init()
      }
    });
  }

  $scope.doEliminar = function(id) {
    CommonUtility.showWait()
    IndicadoresFactory["eliminar"].save({
      id: id
    }, function(data) {
      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      } else {
        $scope.modal.showConfirmEliminar = false;
        setTimeout(function() {
          CommonUtility.showSuccessMessage("El indicador se eliminó correctamente")
        }, 300);
        $scope.init()
      }
      CommonUtility.closeWait();
    })
  }

  $scope.volverPortales = function() {
    CommonUtility.saveMenu(null);
    $scope.mostrarPortales = true;
    $scope.menuesUsuario = []
    $state.go("home", { data: null });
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
