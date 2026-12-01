'use strict';

angular.module('Abstract.alta', []).controller('altaAbstractCtrl', function($scope, growl) {

    $scope.model = {}
    $scope.setForm = setForm;
    $scope.init = init;

    $scope.onSuccess = function(data) {
        mostrarMensaje()
    };
    //Debe sobrescribirse si se necesita hacer un seteo especial antes de Submitear
    $scope.beforeSubmit = function() {};

  
	//Debe sobrescribirse si se necesita hacer un seteo especial antes de cargar el Formulario
    function setForm() {};


    $scope.submitForm = function(ev) {
        $scope.beforeSubmit();
        $scope.factoryAbm.save($scope.model, $scope.onSuccess);
    };

    function init() {
        $scope.setForm()
    };

    function mostrarMensaje() {
        growl.success("Operacion Exitosa");
    };

});