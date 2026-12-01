'use strict';

angular.module('Listado.Novedad.FirmaNovedades', ['ngDialog']).controller('firmaNovedadesCtrl', function($scope, $state,$controller,NovedadesSinFirmarMapper,NovedadFactory,NovedadSinFirmarMapper) {
  $controller('listadoAbstractCtrl', {$scope: $scope});
        $scope.showModelTemplate = "views/pages/novedad/listados/firmaNovedad.html";
        $scope.deleteTemplate = "views/pages/common/dialogs/delete.html";
        $scope.entityName="FirmaNovedad";
        $scope.service=NovedadFactory;
        $scope.mapperList=NovedadesSinFirmarMapper
        $scope.mapperEntity=NovedadSinFirmarMapper
         $scope.serviceLookup=NovedadFactory["lookup"]
         $scope.firmoNovedad=false
    
    $scope.doOk=function(){
        $scope.firmoNovedad=true
        $scope.executeContinue()
    }
    $scope.init();
     $scope.showLookUp=function(campoBusqueda){
        $scope.campoABuscar=campoBusqueda
        $scope.lookUp.showLookUp($scope.serviceLookup,$scope,campoBusqueda,1)
    }
    $scope.onHidePopup=function(){
        if ($scope.firmoNovedad==false){
              $scope.executeReturn()
        }
        $scope.firmoNovedad=false
      
    }
});