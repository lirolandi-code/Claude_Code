'use strict';

 angular.module('Alta.Cliente',[]).controller('altaClienteCtrl', function ($scope,$controller,ClienteFactory) {

$controller('altaAbstractCtrl', {$scope: $scope});
$scope.factoryAbm=ClienteFactory;
$scope.init();

});