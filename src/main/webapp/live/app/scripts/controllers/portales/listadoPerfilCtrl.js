'use strict';


angular.module('Listado.Portales.Perfil', ['datatables']).controller('listadoPerfilCtrl', function listadoPerfil($controller, $scope, $compile, DTOptionsBuilder, DTColumnBuilder, PerfilFactory) {

    //Extiendo de un controller
    $controller('listadoAbstractPortalesCtrl', {
        $scope: $scope
    });


   
    $scope.setController = function() {
        $scope.factoryAbm = PerfilFactory
        $scope.dtColumns = [
            DTColumnBuilder.newColumn('id').withTitle('ID'),
            DTColumnBuilder.newColumn('nombre').withTitle('Nombre'),
            DTColumnBuilder.newColumn('descripcion').withTitle('Descripción'),
            DTColumnBuilder.newColumn('activo').withTitle('Estado')
        ];

        $scope.data = {
//            menuesSelected: [],
            portalesSelected: []
        };

        PerfilFactory.create(function(result) {
//            $scope.data["menues"] = result.menues
            $scope.data["portales"] = result.portales
        })

        $scope.editTemplate = "views/pages/portales/editPerfil.html";
        $scope.newTemplate = "views/pages/portales/newPerfil.html";
    
    }




    $scope.setController()
    $scope.init()

   
    $scope.beforeSave = function() {

        $scope.model["portalesSelected"] = $scope.data["portalesSelected"]
    };
     $scope.beforeUpdate = function() {

        $scope.model["portalesSelected"] = $scope.data["portalesSelected"]
    };
    /*Seteo el Formulario con los Portales y Menues que tiene seleccionado*/
      $scope.onGetModel=function(){
          var menuesSelected=new Array()
        var portalesSelected=new Array()
        $scope.data.portalesSelected=[]
 
    for (var portalSelected in $scope.model["portalesSelected"]) {
         var idPortal=$scope.model["portalesSelected"][portalSelected]
        $scope.data.portalesSelected.push(idPortal)
    }


      }

   


})