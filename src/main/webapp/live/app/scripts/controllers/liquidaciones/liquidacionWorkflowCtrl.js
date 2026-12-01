'use strict';

angular.module('Workflow.Liquidaciones', []).controller('liquidacionWorkflowCtrl', function($scope, $state, $stateParams, CommonUtility, LiquidacionesFactory, LiquidacionesWorkflowFactory) {
    $scope.init = function() {
        $scope.liquidacion = {
            tipo: parseTipo($stateParams.data[2]["text"]),
            codigo: $stateParams.data[7]["text"],
            estado: $stateParams.data["estado"]
        }

        $scope.getTiposLiquidacion();
        $scope.getWorkflowLiquidacion();
    }

    $scope.getTiposLiquidacion = function() {
        CommonUtility.showWait()
        LiquidacionesWorkflowFactory["getTipos"].query({
            sessionId: CommonUtility.getSessionId(),
            tipo: $scope.liquidacion["tipo"]
        }, function(data) {
            $scope.tiposLiquidacion = data.response.tipos;
            //$scope.tipo = data.response.tipos[0].id; //selecciono la primera por default
            CommonUtility.closeWait();
        });
    }

    $scope.getWorkflowLiquidacion = function(tipo) {
        CommonUtility.showWait()
        LiquidacionesWorkflowFactory["getWorkflow"].query({
            sessionId: CommonUtility.getSessionId(),
            codLiquidacion: $scope.liquidacion["codigo"],
        }, function(data) {
            $scope.workflow = data.response.workflow;
            /* if (tipo) {
                $scope.changeTipo(tipo);
            } */
            if ($scope.workflow.length > 0) {
                seleccionarTipo();
            }
            CommonUtility.closeWait();
        });
    }

    $scope.eliminarProgreso = function() {
        CommonUtility.showWait()
        LiquidacionesWorkflowFactory["deleteWorkflow"].save({
            sessionId: CommonUtility.getSessionId(),
            codLiquidacion: $scope.liquidacion["codigo"],
            tipo: $scope.tipo
        }, function(data) {
            $scope.tipo = null;
            $scope.getWorkflowLiquidacion();
            CommonUtility.closeWait();
        });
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

    $scope.changeTipo = function(tipo) {
        /*$scope.sinTareas = true;

        for (let i = 0; i < $scope.workflow.length; i++) {
            if ($scope.workflow[i].liquidacionTarea.liquidacionTipo.id == tipo) {
                $scope.sinTareas = false;
                break;
            }
        } */

        //if ($scope.sinTareas) {
        CommonUtility.showWait()
        LiquidacionesWorkflowFactory["insertWorkflow"].save({
            sessionId: CommonUtility.getSessionId(),
            codLiquidacion: $scope.liquidacion["codigo"],
            tipo: tipo,
            usuario: CommonUtility.getUserLogged()
        }, function(data) {
            $scope.getWorkflowLiquidacion(tipo)
            CommonUtility.closeWait();
        });
        //}
    }

    $scope.changeTarea = function(tarea) {
        if (tarea.checked) {
            tarea.estado = "C";
        } else {
            tarea.estado = null;
        }

        const work = angular.copy(tarea);
        work.usuario = CommonUtility.getUserLogged();
        work.fechaActualizacion = new Date().getTime();
        delete work.checked;

        CommonUtility.showWait()
        LiquidacionesWorkflowFactory["updateTarea"].save({
            sessionId: CommonUtility.getSessionId()
        }, work, function(data) {
            $scope.getWorkflowLiquidacion($scope.tipo)
            CommonUtility.closeWait();
        });
    }

    $scope.addCheck = function() {
        for (let i = 0; i < $scope.workflow.length; i++) {
            $scope.workflow[i].checked = ($scope.workflow[i].estado == 'C') ? true : false;
        }
    }

    $scope.isLiquidacionCerrada = function() {
        let cerrada = true;
        if ($scope.workflow && $scope.workflow.length > 0) {
            for (let i = 0; i < $scope.workflow.length; i++) {
                if ($scope.workflow[i].liquidacionTarea.liquidacionTipo.id == $scope.tipo &&
                    $scope.workflow[i].estado == null) {
                    cerrada = false;
                    break;
                }
            }
        } else {
            cerrada = false;
        }
        return cerrada;
    }

    function parseTipo(key) {
        return (key.trim() == "*NOR") ? "NORMAL" : "ESPECIAL";
    }

    function seleccionarTipo() {
        $scope.tipo = $scope.workflow[0].liquidacionTarea.liquidacionTipo.id;
    }

    $scope.init();
});