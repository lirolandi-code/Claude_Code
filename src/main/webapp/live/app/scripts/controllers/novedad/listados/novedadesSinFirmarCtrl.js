angular.module('Listado.Novedad.NovedadesSinFirmar', ['ngDialog']).controller('novedadesSinFirmarCtrl', function($scope, $state,$controller,NovedadesSinFirmarMapper,NovedadFactory,NovedadSinFirmarMapper) {
  $controller('listadoAbstractCtrl', {$scope: $scope});
        $scope.showModelTemplate = "views/pages/novedad/listados/novedadSinFirmar.html";
        $scope.deleteTemplate = "views/pages/common/dialogs/delete.html";
        $scope.entityName="NovedadSinFirmar";
        $scope.service=NovedadFactory;
        $scope.mapperList=NovedadesSinFirmarMapper
        $scope.mapperEntity=NovedadSinFirmarMapper
    
    $scope.init();

});