'use strict';

angular.module('Alta.Novedad.SeccionGeneral', []).controller('altaSeccionGeneralCtrl', function($stateParams, $scope, $state, $controller, CommonFactory, NovedadFactory, CommonUtility, AltaNovedadUtility, EnumKeys, MapperAltaNovedadFactory, NovedadCommon, MenuData, MenuUtility, ListadoData, LegajoFotoFactory) {


  $scope.init = function() {
    CommonUtility.showWait()
    $scope.legajoTieneFoto = false;
    $scope.ultimaSeccion = false;
    $scope.textoProximo = "Siguiente";
    $scope.selectedIndex = 0
    $scope.novedad = $stateParams.novedad
    //$scope.altaNovedadUtility=AltaNovedadUtility
    $scope.commonUtility = CommonUtility
    $scope.generateTabs()
    $scope.availableTab(0)
    $scope.model = MapperAltaNovedadFactory.getModel($scope.novedad.getSeccionData())
    $scope.apeNom = $scope.commonUtility.getApeNomSelected();
    $scope.obtenerImagen()

    //Mejorar
    setTimeout(function() {
      $scope.createDateBoostrap();
      $scope.activateTab(null, 0)
      CommonUtility.closeWait()

    }, 3000);

  }


  $scope.obtenerImagen = function() {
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

  $scope.activateTab = function(e, index) {
    //$('.nav-tabs a[href="#tab1primary"]').tab('show');
    $('.nav-tabs a[href="#tab' + index + '"]').tab('show');
    if (e != null)
      e.preventDefault();
  }

  //Setea el Tab activo
  $scope.availableTab = function(index) {
    $scope.secciones[index].disabled = false
    if ($scope.selectedIndex + 1 == $scope.secciones.length) {
      $scope.ultimaSeccion = true;
      $scope.textoProximo = "Guardar"
    } else {
      $scope.textoProximo = "Siguiente"
    }
  }

  $scope.doSelectLicencia = function(index, selected) {
    //Recupera el elemento seleccionado de la lista
    $scope.model["cursorX"] = selected["cursorX"]
    $scope.model["cursorY"] = selected["cursorY"]
    $scope.sendSeccionData("seleccionLicencia", index)
  }
  $scope.doSelectFamiliar = function(index, selected) {
    //Recupera el elemento seleccionado de la lista
    $scope.model["cursorX"] = selected["cursorX"]
    $scope.model["cursorY"] = selected["cursorY"]
    $scope.sendSeccionData("seleccionFamiliar", index)
  }
  $scope.toogleTabs = function(index, isBack) {
    $scope.secciones[index]["disabled"] = true
    if (isBack != undefined && isBack == true) {

      $scope.secciones[index - 1]["disabled"] = false
      $scope.selectedIndex = index - 1
    } else {
      $scope.secciones[index + 1]["disabled"] = false
      $scope.selectedIndex = index + 1
    }
    if ($scope.selectedIndex + 1 == $scope.secciones.length) {
      $scope.ultimaSeccion = true;
      $scope.textoProximo = "Guardar"
    } else {
      $scope.textoProximo = "Siguiente"
    }
    $scope.activateTab(null, $scope.selectedIndex)
  }
  $scope.createDateBoostrap = function() {

    if ($scope.secciones[$scope.selectedIndex].id == 2 || $scope.secciones[$scope.selectedIndex].id == 4 || $scope.secciones[$scope.selectedIndex].id == 8) {
      $('.fechaDesde').datetimepicker({
        weekStart: 1,
        todayBtn: 1,
        autoclose: 1,
        todayHighlight: 1,
        startView: 2,
        minView: 2,
        forceParse: 0
      });


      $('.fechaHasta').datetimepicker({
        weekStart: 1,
        todayBtn: 1,
        autoclose: 1,
        todayHighlight: 1,
        startView: 2,
        minView: 2,
        forceParse: 0
      });

      $('.fechaDesde').datetimepicker('setDate', $scope.model.fechaDesde);
      $('.fechaHasta').datetimepicker('setDate', $scope.model.fechaHasta);
    }

  }
  $scope.getActualSeccionIndex = function() {
    return $scope.selectedIndex;
  }
  $scope.doSavePeriodoFull = function(index) {

    $scope.sendSeccionData("periodoFull", index)
  }
  $scope.doSavePeriodo = function(index) {

    //Mejorar
    $scope.model["fechaHasta"] = $('.fechaHasta').data('date')
    $scope.model["fechaDesde"] = $('.fechaDesde').data('date')

    $scope.sendSeccionData("periodo", index)
  }
  $scope.doSavePeriodoJustificado = function(index) {

    $scope.model["fechaHasta"] = $('.fechaHasta').data('date')
    $scope.model["fechaDesde"] = $('.fechaDesde').data('date')
    $scope.sendSeccionData("periodoJustificado", index)
  }
  $scope.doSavePeriodoJustificadoConLeyenda = function(index) {
    $scope.model["fechaHasta"] = $('.fechaHasta').data('date')
    $scope.model["fechaDesde"] = $('.fechaDesde').data('date')

    $scope.sendSeccionData("periodoJustificadoConLeyenda", index)
  }

  $scope.doSaveDomicilio = function(index) {
    $scope.sendSeccionData("domicilio", index)
  }

  $scope.doVolver = function() {
    var seccionAProcesar;
    CommonUtility.showWait()
    if ($scope.getActualSeccionIndex() == 0) {
      seccionAProcesar = 0
    } else {
      seccionAProcesar = $scope.secciones[$scope.getActualSeccionIndex() - 1].id;
    }
    NovedadFactory["returnSeccion"].query({
      sessionId: CommonUtility.getSessionId(),
      seccionId: seccionAProcesar
    }, MapperAltaNovedadFactory.getForm($scope.model), function(data) {
      CommonUtility.closeWait()
      $scope.processNewSeccion(data, $scope.getActualSeccionIndex(), true)

    })
  }

  $scope.doBack = function() {

    CommonUtility.showWait()
    NovedadFactory["return"].query({
      sessionId: CommonUtility.getSessionId()
    }, function(data) {
      CommonUtility.closeWait()
      if ($scope.isAnyError(data)) {
        $scope.commonUtility.showErrorMessage(data.error)

      } else {
        $state.go("altaNovedadSeccionPrincipal", {
          data: data["response"]["values"]
        });
      }

    })
  }


  //Envia la informacion de la seccion
  $scope.sendSeccionData = function(seccionType, index) {
    //Se setea la proxima seccion,para que el Server sepa como devolver la informacion.(Tal vez se podria resolver esta logica del 
    //lado del server)
    CommonUtility.showWait();
    $scope.setNextSeccion(index);
    var form = MapperAltaNovedadFactory.getForm($scope.model);

    NovedadFactory[seccionType].save({
      sessionId: CommonUtility.getSessionId()
    }, form, function(data) {
      $scope.processNewSeccion(data, index)
      CommonUtility.closeWait()
    })
  }
  
  //Procesa la seccion Nueva
  $scope.processNewSeccion = function(data, index, isBack) {
    if ($scope.isAnyError(data)) {
      $scope.commonUtility.showErrorMessage(data.error)

    } else if ($scope.isSeleccionNuevaNovedad(data)) {

      $state.go("altaNovedadSeccionPrincipal", {
        data: data["response"]["values"]
      });
    } else if (!$scope.isNovedadSavedSuccefully(data)) {
      $scope.toogleTabs(index, isBack)
      //$scope.altaNovedadUtility.setSeccionData(data["response"]["values"]);
      $scope.novedad.setSeccion(data["response"]["values"])
      var seccionData = $scope.novedad.getSeccionData();
      $scope.model = MapperAltaNovedadFactory.getModel(seccionData);
      $scope.createDateBoostrap()

    } else {
      //$scope.commonUtility.showSuccessMessage(EnumKeys.getSuccesMessage())
      $state.go("novedadesSinFirmar");

    }


  }
  $scope.isNovedadSavedSuccefully = function(data) {
    if (data["typeResponse"] == EnumKeys.getTypeResponseSuccessForNovedadSaved()) {
      return true
    }
    return false
  }
  $scope.isSeleccionNuevaNovedad = function(data) {
    if (data["typeResponse"] == EnumKeys.getTypeResponseSeleccionNovedad()) {
      return true
    }
    return false
  }
  $scope.isAnyError = function(data) {
    if (data["typeResponse"] == EnumKeys.getTypeResponseError()) {
      return true
    }
    if (data["typeResponse"] == EnumKeys.getTypeResponseSesionError()) {
      return true
    }
    return false
  }

  $scope.setNextSeccion = function(index) {
    if ($scope.secciones[index + 1] == null || $scope.secciones[index + 1] == undefined) {
      $scope.model.seccionProxima = -1
    } else {
      $scope.model.seccionProxima = $scope.secciones[index + 1]["id"]
    }

  }
  //Genera los Tabs correspondientes
  $scope.generateTabs = function() {
    $scope.secciones = new Array()
    $scope.templates = {
      6: {
        name: 'Domicilio',
        url: 'views/pages/novedad/alta/seccionDomicilio.html'
      },
      2: {
        name: 'Período',
        url: 'views/pages/novedad/alta/seccionPeriodo.html'
      },
      3: {
        name: 'Licencia',
        url: 'views/pages/novedad/alta/seccionLicencia.html'
      },
      5: {
        name: 'Rango Horario',
        url: 'views/pages/novedad/alta/seccionPeriodoFull.html'
      },
      4: {
        name: 'Período Justificado',
        url: 'views/pages/novedad/alta/seccionPeriodoJustificado.html'
      },
      7: {
        name: 'Familiares',
        url: 'views/pages/novedad/alta/seccionSeleccionFamiliar.html'
      },
      8: {
        name: 'Período',
        url: 'views/pages/novedad/alta/seccionPeriodoJustificadoConLeyenda.html'
      }
    }


    for (var x in MenuData["menu"]) {
      var seccion = new Object()
      seccion.name = $scope.templates[MenuData["menu"][x].idSeccion].name
      seccion.url = $scope.templates[MenuData["menu"][x].idSeccion].url
      seccion.id = MenuData["menu"][x].idSeccion
      seccion.disabled = true
      $scope.secciones.push(seccion)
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


  $scope.init();

});
