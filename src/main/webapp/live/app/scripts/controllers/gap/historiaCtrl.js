'use strict';

angular.module('Listado.Historia', []).controller('historiaCtrl', function($scope, $state, $stateParams, $controller, CommonFactory, EnumKeys, CommonUtility, LookUpUtility, MenuUtility, ngDialog, GapFactory, GapPrincipalMapper, GapPrincipalEntityMapper, PrincipalMapper, ListadoData, LegajoFotoFactory) {
  $controller('listadoAbstractCtrl', {
    $scope: $scope
  });

  $scope.entityMapper = GapPrincipalEntityMapper
  $scope.mapperList = GapPrincipalMapper
  $scope.mapperEntity = PrincipalMapper
  $scope.showListadoEspecial = "views/pages/novedad/lookup/listadoPaginacion.html";
  $scope.entityName = "Principal";

  $scope.service = GapFactory;

  $scope.puedeVisualizar = false;

  //Pantalla Visualizar
  $scope.datosAgente = new Object();
  $scope.btnNext = "";

  var numeroLegajo = "";
  $scope.legajoTieneFoto = false;
  $scope.backgroundImgUrl = "";

  $scope.initSeccionPrincipal = function() {
    $scope.withPagination = false
    $scope.afterCreateModel = onModelCreated;

    if ($stateParams.data == null) {
      $scope.init();
    } else {
      if ($stateParams.data.datosUser != undefined){
        $scope.datosAgente = $stateParams.data.datosUser;
        numeroLegajo = $scope.datosAgente.legajo;
      }
      if ($stateParams.data.response.values.datos != undefined) {
        $scope.datosAgente = $stateParams.data.response.values.datos;
        numeroLegajo = $scope.datosAgente[1].text;
      }
      if ($stateParams.data.response.values.btnNext != undefined) {
        $scope.btnNext = $stateParams.data.response.values.btnNext[0].text;
      }

      $scope.createModel($stateParams.data);
      $scope.obtenerImagen()
    }
  }

  function onModelCreated(data) {
    for (var x in data.opcionesDisponibles) {
      if (data.opcionesDisponibles[x]["id"] == 5) {
        $scope.puedeVisualizar = true
      }
    }
  }

  $scope.volverPrincipal = function() {
        CommonUtility.showWait()
        GapFactory["volverPrincipal"].save({
             sessionId: CommonUtility.getSessionId()
         }, function(data) {
            $state.go("gapPrincipal", {
                data: data
            });
            CommonUtility.closeWait();
         });
    }; 

  $scope.obtenerImagen = function() {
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

  $scope.doVisualizar = function(selected) {
    CommonUtility.showWait()
    $scope.model["cursorX"] = selected["cursorX"]
    $scope.model["cursorY"] = selected["cursorY"]

    GapFactory["historiaVisualizar"].query({
      sessionId: CommonUtility.getSessionId()
    }, $scope.mapperEntity.getForm($scope.model), function(data) {
      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      } else {
        $state.go("gapHistoriaVisualizar", {
          data: data
        });
      }
      CommonUtility.closeWait();
    })
  }

  $scope.visualizarNext = function() {
    CommonUtility.showWait()
    GapFactory["visualizarNext"].query({
      sessionId: CommonUtility.getSessionId()
    }, function(data) {
      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      } else {
        $state.go("gapHistoriaVisualizar", {
          data: data
        });
      }

      CommonUtility.closeWait();
    })
  }

  $scope.visualizarBack = function() {
    CommonUtility.showWait()
    GapFactory["visualizarBack"].query({
      sessionId: CommonUtility.getSessionId()
    }, function(data) {
      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      } else {
        
        if(data.typeResponse == "list"){
            data.datosUser.agente = $scope.datosAgente[0].text;
            data.datosUser.legajo = $scope.datosAgente[1].text;
            $state.go("gapHistoria", {
              data: data
            });
        }else if(data.typeResponse == "fields"){
            $state.go("gapHistoriaVisualizar", {
              data: data
            });
        }
        
      }

      CommonUtility.closeWait();
    })
  }

  $scope.doFormBack = function(data) {
    CommonUtility.showWait()
    GapFactory["formBack"].query({
      sessionId: CommonUtility.getSessionId()
    }, function(data) {
      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      } else {
        $state.go("gapEdicion", {
          form: data
        });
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

  $scope.initSeccionPrincipal()
});
