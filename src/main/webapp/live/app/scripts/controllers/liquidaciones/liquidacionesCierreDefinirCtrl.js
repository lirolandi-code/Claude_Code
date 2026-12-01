'use strict';

angular.module('Listado.LiquidacionesCierreDefinir', []).controller('liquidacionesCierreDefinirCtrl', function($scope, $state, $stateParams, LiquidacionCierreMapper, LiquidacionesFactory, LiquidacionesCierreFactory, CommonUtility, LookUpUtility, EnumKeys) {


    $scope.lookUp = LookUpUtility;
    $scope.permiteEditar = false;
    $scope.mostrarMensajeOperacionExitosa = false;
    /* $scope.reconfirmar = false; */

    $scope.empresa = false;
    $scope.descrip = false;
    $scope.transferirBase = false;
    $scope.actualizarHistoria = false;
    $scope.actualizarGanancias = false;
    $scope.ejecutarU44 = false;
    $scope.actualizarMejorRem = false;
    $scope.depurarVariables = false;
    $scope.salvarLiquidacion = false;

    $scope.initLiquidacionesCierre = function() {
        console.log("LA DAT ES ,", $stateParams.data)
        $scope.permiteEditar = $stateParams.data.permiteEditar;
        $scope.model = LiquidacionCierreMapper.getModel($stateParams.data.response.values.list);
        $scope.actualizarCkecks();
    }

    $scope.doBackToList = function(data) {

        CommonUtility.showWait()
        LiquidacionesCierreFactory["backToList"].query({
            sessionId: CommonUtility.getSessionId()
        }, function(data) {
            $state.go("liquidacionesCierre", {
                data: data
            });
            CommonUtility.closeWait();


        })
    }

    $scope.onchangeCheck = function(modelValue) {
        if ($scope[modelValue]) {
            $scope.model[modelValue].text = "*SI";
        } else {
            $scope.model[modelValue].text = "*NO";
        }
    }

    /* $scope.showConfirmAccion = function() {
        $('#confirmModal').modal({ show: true });
    }

    $scope.confirmReconfirmar = function() {
        $scope.reconfirmar = true;
    } */

    $scope.saveForm = function() {
        CommonUtility.showWait()
        LiquidacionesCierreFactory["save"].save({
            sessionId: CommonUtility.getSessionId()
        }, LiquidacionCierreMapper.getForm($scope.model), function(data) {
            CommonUtility.closeWait()
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                CommonUtility.closeWait();
                $('#confirmModal').modal('hide')
                $state.go("liquidaciones")

            }
        })
    }

    $scope.actualizarCkecks = function() {
        $scope.empresa = ($scope.model.empresa.text == '*SI') ? true : false;
        $scope.descrip = ($scope.model.descrip.text == '*SI') ? true : false;
        $scope.transferirBase = ($scope.model.transferirBase.text == '*SI') ? true : false;
        $scope.actualizarHistoria = ($scope.model.actualizarHistoria.text == '*SI') ? true : false;
        $scope.actualizarGanancias = ($scope.model.actualizarGanancias.text == '*SI') ? true : false;
        $scope.ejecutarU44 = ($scope.model.ejecutarU44.text == '*SI') ? true : false;
        $scope.actualizarMejorRem = ($scope.model.actualizarMejorRem.text == '*SI') ? true : false;
        $scope.depurarVariables = ($scope.model.depurarVariables.text == '*SI') ? true : false;
        $scope.salvarLiquidacion = ($scope.model.salvarLiquidacion.text == '*SI') ? true : false;
    }

    $scope.volverPrincipal = function() {
        CommonUtility.showWait()
        LiquidacionesFactory["volverPrincipal"].save({
            sessionId: CommonUtility.getSessionId()
        }, function(data) {
            $state.go("liquidaciones", {
                data: data
            });
            CommonUtility.closeWait();
        });
    };

    $scope.initLiquidacionesCierre();

    $scope.hasError = function(data) {

        if (data["typeResponse"] == EnumKeys.getTypeResponseError()) {
            return true
        }
        if (data["typeResponse"] == EnumKeys.getTypeResponseSesionError()) {
            return true
        }
    }
});