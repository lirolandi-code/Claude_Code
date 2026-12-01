'use strict';

angular.module('Listado.LiquidacionesMov', []).controller('liquidacionesMovCtrl', function($scope, $state, $stateParams, $controller, CommonFactory, EnumKeys, CommonUtility, LookUpUtility, ngDialog, LiquidacionesFactory, ListadoData, LiquidacionesMovMapper, LiquidacionesMovLookupMapper) {
    $controller('listadoAbstractCtrl', {
        $scope: $scope
    });

    $scope.mapperList = LiquidacionesMovMapper
    $scope.mapperLookup = LiquidacionesMovLookupMapper
    $scope.showListadoEspecial = "views/pages/novedad/lookup/listadoPaginacion.html";
    $scope.entityName = "LiquidacionesMov";
    $scope.service = LiquidacionesFactory;
    $scope.serviceLookup = LiquidacionesFactory["lookupPrincipalMov"];
    $scope.serviceLookupPaginate = LiquidacionesFactory["lookupPrincipalMovPaginate"];
    $scope.modal.showListadoDinamico = false
    $scope.seleccionAutomatica = false

    $(function() { //inicializo los tooltip con jquery
        $('[data-toggle="tooltip"]').tooltip();
    });

    $scope.initLiquidacionesMov = function() {
        $scope.withPagination = false;
        //$scope.afterCreateModel = onModelCreated;
        if ($stateParams.data == null) {
            $scope.init();
        } else {
            if ($stateParams.data.response.values.columnas == undefined) {
                // CommonUtility.setErrorMsj("La liquidación seleccionada no tiene Movimientos");
                //$state.go("liquidaciones");
            } else {
                $scope.createModel($stateParams.data)
            }
        }

    }

    $scope.initLiquidacionesMov();

    $scope.muestroPaginado = function() {
        if ($scope.model == undefined || $scope.model == null) {
            return false;
        }
        return true;
    }
    $scope.onSelectedLookupRow = function(data, agente, legajo) {
        var selected = {};
        selected["cursorX"] = data["cursorX"];
        selected["cursorY"] = data["cursorY"];

        LiquidacionesFactory["lookupPrincipalLiqMovSeleccion"].save({
            sessionId: CommonUtility.getSessionId()
        }, selected, function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)

                $scope.seleccionAutomatica = true
                $scope.modal.showListadoDinamico = false
            } else {
                $scope.seleccionAutomatica = true
                $scope.modal.showListadoDinamico = false

                CommonUtility.setLegajoSelected(legajo.text);
                CommonUtility.setApeNomSelected(agente.text);

                $state.go("liquidacionesMovConceptos", {
                    data: data
                });
            }
        })
    }


    $scope.searchFromModal = function(fieldToSearch, event) {
        var searchArray = new Array();

        $scope.searchType = fieldToSearch.name
        if (CommonUtility.isKeyPressedEnter(event)) {
            searchArray.push(fieldToSearch);
            CommonUtility.showWait()
            $scope.service["lookupBusquedaLegajoMovSearch"].save({
                sessionId: CommonUtility.getSessionId()
            }, searchArray, function(data) {
                CommonUtility.closeWait()

                if ($scope.hasError(data) == true) {
                    CommonUtility.showErrorMessage(data.error)
                } else {
                    $scope.createModelLookup(data)
                }
            })
        }
    }

    $scope.search = function(fieldToSearch, event) {
        var searchArray = new Array();

        $scope.searchType = fieldToSearch.name
        if (CommonUtility.isKeyPressedEnter(event)) {
            searchArray.push($scope.model.getCamposBusquedaByName(fieldToSearch.name));
            CommonUtility.showWait()
            $scope.service["liquidacionesMovSearchPrincipal"].save({
                sessionId: CommonUtility.getSessionId()
            }, searchArray, function(data) {
                CommonUtility.closeWait()
                if ($scope.hasError(data) == true) {
                    CommonUtility.showErrorMessage(data.error)
                } else {
                    if (data.response.values.searchFields[0].name == "Actualiza Legajo:") {
                        CommonUtility.showErrorMessage("No hay movimientos para el legajo seleccionado.")
                        $scope.createModel(data)
                    } else {
                        CommonUtility.setLegajoSelected(data.datosUser.legajo);
                        CommonUtility.setApeNomSelected(data.datosUser.apellido);
                        $state.go("liquidacionesMovConceptos", {
                            data: data
                        });
                    }
                }
            })
        }
    }

    $scope.muestraLookup = function(data) {
        if (data == 'Situar en Legajo:') {
            return false
        }
        return true;
    }

    $scope.createModelLookup = function(data) {
        if (CommonUtility.isAnyError(data) == false) {
            $scope.modelLookup = $scope.mapperLookup.getModel(data["response"]["values"])
        } else {
            CommonUtility.showErrorMessage(data.error)
        }
    }

    $scope.onHidePopup = function() {
        if ($scope.seleccionAutomatica == false) {
            $scope.executeReturn()
        } else {

        }
        $scope.seleccionAutomatica = false
    }

    $scope.doVolverListado = function() {
        $state.go("liquidaciones");
    }

    $scope.showLookUpCancel = function() {
        $scope.executeReturn()
    }

    $scope.executeReturn = function() {
        CommonUtility.showWait()
        $scope.service["return"].query({
            sessionId: CommonUtility.getSessionId()
        }, function(data) {
            CommonUtility.closeWait()

            //$scope.getListado()
        })
    }

    $scope.doGetConceptos = function(selected, legajo, apeNom) {
        CommonUtility.showWait()

        var form = new Object()
        form["cursorX"] = selected["cursorX"]
        form["cursorY"] = selected["cursorY"]

        $scope.service["listLiquidacionesMovConceptos"].save({
            sessionId: CommonUtility.getSessionId()
        }, form, function(data) {
            CommonUtility.closeWait();
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                CommonUtility.setLegajoSelected(legajo);
                CommonUtility.setApeNomSelected(apeNom);
                $state.go("liquidacionesMovConceptos", {
                    data: data
                });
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
});