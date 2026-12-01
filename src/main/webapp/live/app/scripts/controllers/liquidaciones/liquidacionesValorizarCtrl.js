'use strict';

angular.module('Listado.LiquidacionesValorizar', []).controller('liquidacionesValorizarCtrl', function($scope, $state, $stateParams, LiquidacionesValorizarMapper, LiquidacionesValorizarFactory, LiquidacionesFactory, CommonUtility, LookUpUtility, EnumKeys) {


    $scope.lookUp = LookUpUtility;
    $scope.mostrarMensajeOperacionExitosa = false;

    $scope.todosLegajos = false;
    $scope.tipoConceptos = [{ id: 0, value: "SI" }, { id: 1, value: "NO" }, { id: 2, value: "Retenciones" }];
    $scope.novedades = false;
    $scope.subsidios = false;
    $scope.ejecucion = false;
    $scope.valorizacionEnCurso = null;
    /* $scope.reconfirmar = false; */

    $scope.initLiquidacionesValorizar = function() {
        console.log("LA DAT ES ,", $stateParams.data)

        $scope.model = LiquidacionesValorizarMapper.getModel($stateParams.data.response.values.list);
        $scope.model.conceptos.text = $scope.model.conceptos.text.trim();
        switch ($scope.model.conceptos.text) {
            case "*SI":
                $scope.model.conceptos.text = "SI";
                break;
            case "*NO":
                $scope.model.conceptos.text = "NO";
                break;
            case "*RET":
                $scope.model.conceptos.text = "Retenciones";
                break;
        }
        $scope.actualizarCkecks();
    }

    $scope.onchangeCheck = function(modelValue) {
        if ($scope[modelValue]) {
            $scope.model[modelValue].text = "*SI";
            if (modelValue == 'todosLegajos') {
                $scope.model.segunSeleccion.text = "";
            }
        } else {
            $scope.model[modelValue].text = "*NO";
        }
    }
    $scope.showLookUpValorizar = function(model) {
        if ($scope.model.todosLegajos.text == '*NO') {
            $scope.campoABuscar = model
            $scope.lookUp.showLookUp(LiquidacionesValorizarFactory["lookupValorizar"], $scope, $scope.campoABuscar, 0, $scope.onBusquedaEmpresaCancel)
        }
    }

    $scope.onSelectedLookupRow = function(data, x, y, valor) {
        var valorANumrico = Number(valor)

        if (!isNaN(valorANumrico)) {
            $scope.campoABuscar.text = parseInt(valor, 10);
        } else {
            $scope.campoABuscar.text = valor
        }
        CommonUtility.closeDialog()
    }

    $scope.actualizarCkecks = function() {
        $scope.todosLegajos = ($scope.model.todosLegajos.text == '*SI') ? true : false;
        $scope.novedades = ($scope.model.novedades.text == '*SI') ? true : false;
        $scope.subsidios = ($scope.model.subsidios.text == '*SI') ? true : false;
        $scope.ejecucion = ($scope.model.ejecucion.text == '*SI') ? true : false;
    }

    $scope.doVolverListado = function() {
        $state.go("liquidaciones");
    }

    /* $scope.showConfirmAccion = function() {
        $('#confirmModal').modal({ show: true });
    }

    $scope.confirmReconfirmar = function() {
        $scope.reconfirmar = true;
    } */

    $scope.saveForm = function() {
        LiquidacionesFactory['chequearValorizar'].query({
            sessionId: CommonUtility.getSessionId()
        }, function(data){
            if(data.response.values.valorizacionEnCurso){
                $scope.valorizacionEnCurso = data.response.values.valorizacionEnCurso;
                $('#alert2Modal').modal({ show: true });
            } else {
                CommonUtility.showWait()
                switch ($scope.model.conceptos.text) {
                    case "SI":
                        $scope.model.conceptos.text = "*SI";
                        break;
                    case "NO":
                        $scope.model.conceptos.text = "*NO";
                        break;
                    case "Retenciones":
                        $scope.model.conceptos.text = "*RET";
                        break;
                }
                
                LiquidacionesValorizarFactory["save"].save({
                    sessionId: CommonUtility.getSessionId()
                }, LiquidacionesValorizarMapper.getForm($scope.model), function(data) {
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
        })

        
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

    $scope.hasError = function(data) {

        if (data["typeResponse"] == EnumKeys.getTypeResponseError()) {
            return true
        }
        if (data["typeResponse"] == EnumKeys.getTypeResponseSesionError()) {
            return true
        }
    }
    $scope.initLiquidacionesValorizar();

});