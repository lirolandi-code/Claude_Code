'use strict';


angular.module('Listado.Portales.Menu', ['datatables']).controller('listadoMenuCtrl', function listadoMenu($controller, $scope, $compile, DTOptionsBuilder, DTColumnBuilder, MenuFactory, growl) {

  //Extiendo de un controller
  $controller('listadoAbstractPortalesCtrl', {
    $scope: $scope
  });

  /*$scope.editarContextual = false;
  $scope.tieneMenuContextual = false;
  $scope.menuesContextual = new Array();
  $scope.menuesContextual[0] = new Object();
  $scope.menuesContextual[0].nombre = "Contextual 1";
  $scope.menuesContextual[0].url = "";
  $scope.menuesContextual[1] = new Object();
  $scope.menuesContextual[1].nombre = "Contextual 2";
  $scope.menuesContextual[1].url = "";*/
  //$scope.data.contextual = new Object();

  var listaPortales;
  var listaServicios;
  var listaMenues;
  $scope.data = {
    portalesSelected: [],
    menuesCreated: new Array(),
    menuPortales: new Array(),
    menu: {},
    contextual: {},
    idServicio: null,
    editarContextual: false
  };

  $scope.menues = [{ key: 'hola', value: 'hola' }];

  $scope.administrafotoengap = false;

  MenuFactory.create(function(result) {
    $scope.data.portales = result.portales;
    listaPortales = result.portales;
    $scope.data["portales"] = result.portales
    $scope.data["menues"] = result.menues
    listaMenues = result.menues
    $scope.data.servicios = result.servicios;

    listaServicios = result.servicios;
  })

  $scope.setController = function() {

    $scope.isNewItem = true;

    $scope.dtColumns = [
      DTColumnBuilder.newColumn('id').withTitle('ID'),
      DTColumnBuilder.newColumn('nombre').withTitle('Nombre'),
      DTColumnBuilder.newColumn('descripcion').withTitle('Descripción'),
      DTColumnBuilder.newColumn('activo').withTitle('Estado')
    ];

    $scope.editTemplate = "views/pages/portales/editMenu.html";
    $scope.newTemplate = "views/pages/portales/newMenu.html";
    $scope.factoryAbm = MenuFactory;

    $scope.modalFullScreen = true;

    $scope.onClickRow = function(menuItem, index) {
      $scope.isNewItem = false;
      $scope.index = index;
      $scope.data.menu.nombre = menuItem.nombre;
      $scope.data.menu.descripcion = menuItem.descripcion;
      $scope.data.menu.idMenu = menuItem.idMenu;
      $scope.data.menu.url = menuItem.url;
      $scope.data.menu.urlDestino = menuItem.urlDestino;
      $scope.data.menu.call = menuItem.call;
      $scope.data.menu.id = menuItem.id;
      $scope.data.menu.idServicio = menuItem.idServicio;
      $scope.data.menu.posicion = menuItem.posicion;
      $scope.data.menu.menuesContextual=menuItem.menuesItemListado;
      $scope.data.menu.administrafotoengap = menuItem.administrafotoengap;
      $scope.data.menu.activo = menuItem.activo;
      $scope.administrafotoengap = (menuItem.administrafotoengap == "s") ? true : false;

      if (menuItem.idSubMenu != null && menuItem.idSubMenu != undefined && menuItem.idSubMenu != 0) {
        $scope.data.menu.idSubMenu = menuItem.idSubMenu;
      }
      $scope.updateFields($scope.data.menu.idServicio)
    };
  }

  $scope.addMenu = function() {
    var newMenuItem = $scope.data.menu;
    newMenuItem.menuesItemListado=new Array();
    $scope.data.menuesCreated.push(newMenuItem);
    $scope.data.menu = {};
    $scope.isNewItem = true;
  }

  $scope.editMenu = function() {
    $scope.data.menuesCreated[$scope.index] = $scope.data.menu;
    $scope.data.menu = {};
    $scope.isNewItem = true;
  }

  /*$scope.limpiar = function() {
    $scope.data.menu = {};
    $scope.isNewItem = true;
  }*/

  $scope.borrarItem = function(index) {
    $scope.data.menuesCreated.splice(index, 1);
  }

  $scope.updateFields = function(descripcion) {
    var servicio = $scope.data.servicios.filter(function(p) {
      return p.id === parseInt(descripcion);
    })[0];
    if (servicio.descripcion === 'GAP' || descripcion ==14 || descripcion==18) { //14 = NOV97CL //18 = NOV97MCL
      $scope.data.menu.url = null;
      $scope.data.administrafotoengap = null;
      $scope.urlReadOnly = true;
      $scope.callReadOnly = false;
    } else if (servicio.descripcion === 'URL') {
      $scope.data.menu.call = null;
      $scope.data.administrafotoengap = null;
      $scope.callReadOnly = true;
      $scope.urlReadOnly = false;
    } else {
      $scope.data.menu.url = null;
      $scope.data.administrafotoengap = null;
      $scope.urlReadOnly = true;
      $scope.data.menu.call = null;
      $scope.callReadOnly = true;
    }
  };

  $scope.setController();

  $scope.init();

  $scope.beforeSave = function() {
    $scope.model.portales = new Array();
    $scope.model["menuesItems"] = new Array();
    $scope.model["portalesSelected"] = $scope.data["portalesSelected"];
    $scope.data["portalesSelected"].forEach(function(elem, i) {
      var portal = $scope.data["portales"].filter(function(p) {
        return p.id === elem;
      })[0];
      $scope.model.portales.push(portal);
    });

    if($scope.data.menuesCreated.length>0){
      $scope.model["menuesItems"] = $scope.data.menuesCreated;
    }
  };

  $scope.disabledGuardar = function() {
    var disabled = true;
    if($scope.data["portalesSelected"] != null && $scope.model != undefined) {
      if($scope.model.nombre != undefined && $scope.model.descripcion != undefined){
        if($scope.data["portalesSelected"].length > 0 && $scope.model.nombre != "" && $scope.model.descripcion != ""){
          disabled = false;
        }
      }
    } 
    return disabled;
  }

  $scope.beforeUpdate = function() {
    $scope.model["portalesSelected"] = $scope.data["portalesSelected"];
    $scope.model["menuesItems"] = $scope.data.menuesCreated;

  };

  $scope.onGetModel = function() {
    $scope.limpiar();
    $scope.data.menuesCreated = $scope.model.menuesItems;
    $scope.data.idServicio = $scope.model.idServicio;
    /*if ($scope.model.menu!=null && $scope.model.menu!=undefined && $scope.model.menu!=0){
       $scope.data.menuSelected=$scope.model.menu.id
    }*/

    var portalesSelected = new Array();
    $scope.data.portalesSelected = [];

    for (var portalSelected in $scope.model["portalesSelected"]) {
      var idPortal = $scope.model["portalesSelected"][portalSelected];
      $scope.data.portalesSelected.push(idPortal);
    }
    $scope.data.menu.idServicio = 2
    $scope.updateFields(2)
  };

  $scope.onNewModel = function() {
    $scope.model = {};
    $scope.data = {
      portalesSelected: null,
      menuesCreated: new Array(),
      menu: {},
      portales: listaPortales,
      servicios: listaServicios,
      menues: listaMenues
    };
    $scope.isNewItem = true;
    //$scope.tieneMenuContextual = false;
    $scope.data.menu.idServicio = 2
    $scope.updateFields(2)
  };

  $scope.limpiar = function() {
    $scope.data.menu = {};
    $scope.isNewItem = true;
    //$scope.data.tieneMenuContextual = false;
    $scope.data.editarContextual = false;
    $scope.isNewItemContextual = true;
    $scope.administrafotoengap = false;

  }

  $scope.onchangeCheck = function(modelValue) {
    $scope[modelValue] = !$scope[modelValue];
    if ($scope[modelValue]) {
      $scope.data.menu[modelValue] = "s";
    } else {
      if($scope.data.menu.idServicio==2){
        $scope.data.menu[modelValue] = "n";
      }else{
        $scope.data.menu[modelValue] = null;
      }
    }
  }

  $scope.checkadministrafoto = function() {
    return $scope.administrafotoengap;
  }

  $scope.onSelectedMenu = function(menu) {
    $scope.data.selectedMenu = menu.id
  }

  $scope.onClickRowContextual = function(menuItem, index) {
    $scope.isNewItemContextual = false;

    $scope.index = index;
    $scope.data.contextual.id = menuItem.id;
    $scope.data.contextual.nombre = menuItem.nombre;
    $scope.data.contextual.url = menuItem.url;
    $scope.data.contextual.posicion = menuItem.posicion;

  }

  $scope.borrarItemContextual = function(index) {
     $scope.data.menu.menuesContextual.splice(index, 1);
  }

  $scope.onchangeTieneContextual = function() {
    $scope.isNewItemContextual = true;

    //$scope.data.tieneMenuContextual = !$scope.data.tieneMenuContextual;
  }

  $scope.doEditarContextual = function() {
    if($scope.data.menu.nombre != undefined || $scope.data.menu.descripcion != undefined){
      $scope.data.editarContextual = true;
      $scope.isNewItemContextual = true;

      window.scrollTo(0, 0);
    }
  }

  $scope.onClickEditarContextual = function(edita) {
    if (edita == 'true') {
      if($scope.data.menu.menuesContextual != undefined){
        if($scope.data.menu.menuesContextual.length>0){
          $scope.data.editarContextual = true;
        }  
      }     
    } else if (edita == 'false') {
      $scope.data.editarContextual = false;
    }
  }

  $scope.addContextual = function() {
    var newContextualItem = $scope.data.contextual;

    $scope.data.menu.menuesContextual.push(newContextualItem);
    $scope.data.contextual = {};
    $scope.isNewItemContextual = true;
  }

  $scope.editContextual = function() {
    $scope.data.menu.menuesContextual[$scope.index] = $scope.data.contextual;
    $scope.data.contextual = {};
    $scope.isNewItemContextual = true;
  }

  $scope.limpiarContextual = function() {
    $scope.data.contextual = {};
    $scope.isNewItemContextual = true;
  }

  
  /*$scope.getStatusTieneContextual = function(){
    return $scope.data.tieneMenuContextual;
  }*/


  //Asi se sobreescribe un comportamiento
  //$scope.getModel = function(){alert("ad")};



  /* ------------------------------------------------------------------
     Equipe: ícono del menú. Se guarda aparte, en la tabla menues_iconos
     (portales/menu-iconos), después de guardar el menú. No se agrega al
     modelo del menú para no cambiar lo que se envía a portales/menu.
     ------------------------------------------------------------------ */
  $scope.eqIcono = { sel: '' };

  /* Las plantillas se piden con la versión de Equipe para no usar copias viejas */
  $scope.editTemplate = 'views/pages/portales/editMenu.html?' + (window.eqVersion || '');
  $scope.newTemplate = 'views/pages/portales/newMenu.html?' + (window.eqVersion || '');

  var eqOnGetModel = $scope.onGetModel;
  $scope.onGetModel = function() {
    eqOnGetModel.apply(this, arguments);
    $scope.eqIcono.sel = ($scope.model && $scope.eqIconosMenu[$scope.model.id]) || '';
  };

  var eqOnNewModel = $scope.onNewModel;
  $scope.onNewModel = function() {
    eqOnNewModel.apply(this, arguments);
    $scope.eqIcono.sel = '';
  };

  function eqAvisoError(err) {
    growl.error(typeof err === 'string' ? err : 'No se pudo guardar el ícono del menú.', { ttl: 20000 });
  }

  /* Edición: el id ya se conoce; se guarda solo si cambió */
  var eqUpdateModel = $scope.updateModel;
  $scope.updateModel = function() {
    var id = $scope.model && $scope.model.id;
    var icono = $scope.eqIcono.sel || '';
    var anterior = (id && $scope.eqIconosMenu[id]) || '';
    eqUpdateModel.apply(this, arguments);
    if (id && icono !== anterior) {
      $scope.eqGuardarIconoMenu(id, icono).catch(eqAvisoError);
    }
  };

  /* Alta: el servicio no devuelve el id; se busca el menú por su nombre, que es único */
  var eqPendiente = null;
  var eqSaveModel = $scope.saveModel;
  $scope.saveModel = function() {
    eqPendiente = $scope.eqIcono.sel ? { nombre: $scope.model.nombre, icono: $scope.eqIcono.sel } : null;
    eqSaveModel.apply(this, arguments);
  };
  var eqOnSuccessSave = $scope.onSuccessSave;
  $scope.onSuccessSave = function(data) {
    eqOnSuccessSave.apply(this, arguments);
    var p = eqPendiente;
    eqPendiente = null;
    if (!p || (data && data.error != null)) return;
    MenuFactory.query(function(menues) {
      var m = (menues || []).filter(function(x) { return x && x.nombre === p.nombre; })[0];
      if (m) {
        $scope.eqGuardarIconoMenu(m.id, p.icono).catch(eqAvisoError);
      }
    });
  };
})