'use strict';

angular.module('Alta.Novedad.SeccionPrincipal', []).controller('altaSeccionPrincipalCtrl', function($scope, $state, $stateParams, $controller, CommonFactory, EnumKeys, NovedadFactory, CommonUtility, AltaNovedadUtility, LookUpUtility, MapperAltaNovedadFactory, MenuUtility, SeccionPrincipalMapper, Novedad, ngDialog, LegajoFotoFactory) {

  $scope.init = function() {
    $scope.legajoTieneFoto=false;
    $scope.ready = true;
    $scope.model = SeccionPrincipalMapper.getModel($stateParams.data)
    $scope.lookUp = LookUpUtility
    $scope.menuUtility = MenuUtility
    $scope.commonUtility = CommonUtility;
    $scope.novedad = new Novedad($stateParams.data)
    $scope.descripcionSeleccionado = "";
    $scope.apeNom = $scope.commonUtility.getApeNomSelected();
    $scope.obtenerImagen()
    //AltaNovedadUtility.setNovedadMainData($stateParams.data);
  }

  $scope.obtenerImagen=function(){
    var numeroLegajo = $scope.novedad.getAgente();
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

  $scope.showLookUp = function() {
    //Remover este HACK
    var coordenadas = {}
    coordenadas["cursorX"] = '11';
    coordenadas["cursorY"] = '14';
    $scope.serviceLookup = NovedadFactory["lookup"]
    $scope.lookUp.showLookUp($scope.serviceLookup, $scope, coordenadas, 2, null, 50)
  }

  $scope.onSelectedLookupRow = function(data, x, y, valor) {
    $scope.model.codigoNovedad = data
    $scope.descripcionSeleccionado = valor
    $scope.closeDialog()
  }

  $scope.closeDialog = function() {
    ngDialog.closeAll()
  }

  //Envia la informacion de la nueva novedad a Guardar
  $scope.doNext = function() {
    CommonUtility.showWait()
    NovedadFactory.altaNovedad.save({
      sessionId: $scope.commonUtility.getSessionId()
    }, SeccionPrincipalMapper.getForm($scope.model), function(data) {
      $scope.doProcessNovedad(data)
    })
  }
  
  //Procesa los resultados
  $scope.doProcessNovedad = function(data) {
    if ($scope.isAnyError(data)) {
      $scope.commonUtility.showErrorMessage(data.error)
      CommonUtility.closeWait();
    } else {
      //Se setean los valores de la respuesta,que en verdad lo que tenemos,si la respuesta dio exitosa
      //es la informacion de la primera seccion a cargar y del menu
      $scope.novedad.setSeccion(data["response"]["values"])
      $scope.novedad.setCodigoNovedad(data["response"]["header"]["Novedad"])
      $scope.menuUtility.setData(data["response"]["menu"])
      $state.go("altaNovedadSeccionGeneral", {
        novedad: $scope.novedad
      });
      //$state.go("altaNovedadSeccionGeneral",$scope.novedad);
    }
  }

  $scope.volverPrincipal = function() {
    CommonUtility.showWait()
    NovedadFactory["pantallaPrincipal"].query({
      sessionId: CommonUtility.getSessionId()
    }, function(data) {
      $state.go("agentes", {
        data: data.response.values
      });
      CommonUtility.closeWait();
    });
  };

  $scope.isAnyError = function(data) {
    if (data["typeResponse"] == EnumKeys.getTypeResponseError()) {
      return true
    }
    if (data["typeResponse"] == EnumKeys.getTypeResponseSesionError()) {
      return true
    }
    return false
  }

  $scope.init();

});
