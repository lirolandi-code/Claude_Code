'use strict';

angular.module('Edicion.Liquidaciones', []).controller('liquidacionEdicionCtrl', function($scope, $state, $stateParams, LiquidacionMapper, LiquidacionesFactory, CommonUtility, LookUpUtility, EnumKeys) {

    $scope.lookUp = LookUpUtility
        //$scope.service = LiquidacionesFactory;
    $scope.tipoLiquidacion = [{ id: 0, value: "Especial" }, { id: 1, value: "Normal" }];
    $scope.procesos = [{ id: 0, value: "Mensual" }, { id: 1, value: "1ra. Quincena" }, { id: 2, value: "2da. Quincena" }];

    $scope.initLiquidacionesEdicion = function() {
        console.log("LA DAT ES ,", $stateParams.data)
        $scope.model = LiquidacionMapper.getModel($stateParams.data.response.values.list);

        switch ($scope.model.tipo.text) {
            case "*ESP":
                $scope.model.tipo.text = "Especial";
                break;
            case "*NOR":
                $scope.model.tipo.text = "Normal";
                break;
        }

        switch ($scope.model.proceso.text) {
            case "*MEN":
                $scope.model.proceso.text = "Mensual";
                break;
            case "*1QU":
                $scope.model.proceso.text = "1ra. Quincena";
                break;
            case "*2QU":
                $scope.model.proceso.text = "2da. Quincena";
                break;
        }
    }
    $scope.onLookupCancel = function(data) {

        CommonUtility.showWait()
        LiquidacionesFactory["cancelLookup"].query({
            sessionId: CommonUtility.getSessionId()
        }, function(data) {

            CommonUtility.closeWait();


        })
    }
    $scope.doBackToList = function(data) {
        CommonUtility.showWait()
        LiquidacionesFactory["backToList"].query({
            sessionId: CommonUtility.getSessionId()
        }, function(data) {
            $state.go("liquidaciones", {
                data: data
            });
            CommonUtility.closeWait();


        })
    }
    $scope.showLookUp = function(field) {

        $scope.campoABuscar = field
        $scope.lookUp.showLookUp(LiquidacionesFactory["lookup"], $scope, field, 0, $scope.onLookupCancel)
    }
    $scope.onSelectedLookupRow = function(data, x, y, valor) {
        var field = new Object()
        field["cursorX"] = x
        field["cursorY"] = y

        CommonUtility.showWait()
        LiquidacionesFactory["lookupPrincipalSelected"].save({
            sessionId: CommonUtility.getSessionId()
        }, field, function(data) {
            $scope.campoABuscar.text = valor
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            }
            CommonUtility.closeWait()


        })
        console.log("ARGUMENTS", arguments)
    }
    $scope.saveForm = function() {

        switch ($scope.model.tipo.text) {
            case "Especial":
                $scope.model.tipo.text = "*ESP";
                break;
            case "Normal":
                $scope.model.tipo.text = "*NOR";
                break;
        }

        switch ($scope.model.proceso.text) {
            case "Mensual":
                $scope.model.proceso.text = "*MEN";
                break;
            case "1ra. Quincena":
                $scope.model.proceso.text = "*1QU";
                break;
            case "2da. Quincena":
                $scope.model.proceso.text = "*2QU";
                break;
        }

        CommonUtility.showWait()
        LiquidacionesFactory["save"].save({
            sessionId: CommonUtility.getSessionId()
        }, LiquidacionMapper.getForm($scope.model), function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                $state.go("liquidaciones", {
                    data: data
                });
            }

            CommonUtility.closeWait()


        })
    }

    $scope.initLiquidacionesEdicion();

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

    $scope.getTamanioInputAlfanumerico = function(length) {
        return (parseInt(length) * 12 + 25) + 'px'
    }
    $scope.getTamanioInputNumerico = function(campo) {
        return (parseInt(length) * 9 + 25) + 'px'
    }


    $scope.hasError = function(data) {

        if (data["typeResponse"] == EnumKeys.getTypeResponseError()) {
            return true
        }
        if (data["typeResponse"] == EnumKeys.getTypeResponseSesionError()) {
            return true
        }
    }
});