'use strict';


angular.module('Listado.Portales.Portal', ['datatables']).controller('listadoPortalCtrl', function listadoPortal($controller, $scope, $compile, DTOptionsBuilder, DTColumnBuilder, PortalFactory) {

  //Extiendo de un controller
  $controller('listadoAbstractPortalesCtrl', { $scope: $scope });

  $scope.panelesSelected = [];
  
  PortalFactory.create(function(result) {
    $scope.paneles = result.paneles;
  })

  $scope.setController = function() {

    $scope.dtColumns = [
      DTColumnBuilder.newColumn('id').withTitle('ID'),
      // Equipe: ícono del portal (campo fileImagen, carpeta /Images)
      DTColumnBuilder.newColumn('fileImagen').withTitle('Ícono').notSortable().renderWith(function(data) {
        var url = window.eqUrlImagenPortal ? window.eqUrlImagenPortal(data) : '';
        if (!url) { return ''; }
        return '<img class="eq-icono-tabla" src="' + url + '" alt="" onerror="this.style.display=\'none\'">';
      }),
      DTColumnBuilder.newColumn('nombre').withTitle('Nombre'),
      DTColumnBuilder.newColumn('descripcion').withTitle('Descripción'),
      DTColumnBuilder.newColumn('activo').withTitle('Estado')

    ];

    $scope.editTemplate = "views/pages/portales/editPortal.html?" + (window.eqVersion || "");
    $scope.newTemplate = "views/pages/portales/newPortal.html?" + (window.eqVersion || "");

    $scope.factoryAbm = PortalFactory

  }

  $scope.setController()
  $scope.init()
  //Asi se sobreescribe un comportamiento
  //$scope.getModel = function(){alert("ad")};


  $scope.beforeSave = function() {
    $scope.model["paneles"] = new Array();
    
    for(var j=0; j<$scope.paneles.length; j++) {
      if($scope.paneles[j].checked) {
        var panel = new Object();
        panel.id = $scope.paneles[j].id;
        panel.nombre = $scope.paneles[j].nombre;
        panel.descripcion = $scope.paneles[j].descripcion;
        panel.activo = $scope.paneles[j].activo;
        $scope.model["paneles"].push(panel);
      }
    }
  };

  $scope.afterNewModel = function(){
    for(var i = 0; i<$scope.paneles.length; i++) {
      $scope.paneles[i].checked = false;
    }
  }

  $scope.beforeUpdate = function() {
    $scope.model["paneles"] = new Array();
    
    for(var j=0; j<$scope.paneles.length; j++) {
      if($scope.paneles[j].checked) {
        var panel = new Object();
        panel.id = $scope.paneles[j].id;
        panel.nombre = $scope.paneles[j].nombre;
        panel.descripcion = $scope.paneles[j].descripcion;
        panel.activo = $scope.paneles[j].activo;
        $scope.model["paneles"].push(panel);
      }
    }

  };

  $scope.onGetModel = function() {

    for (var i=0; i<$scope.paneles.length; i++) {
      $scope.paneles[i].checked = false;
      for(var j=0; j<$scope.model["panelesSelected"].length; j++){
        if($scope.paneles[i].id == $scope.model["panelesSelected"][j]) {
          $scope.paneles[i].checked = true;
        }
      }
    }
    
  };

  // $scope.panelSelected = function(id) {
  //   return $scope.panelesSelected.includes(id);
  // }


})
