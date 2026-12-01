'use strict';

angular.module('Listado.Adm.Novedades', []).controller('admNovedadesCtrl', function($scope, $state, $stateParams, $controller, CommonFactory, EnumKeys, CommonUtility, LookUpUtility, MenuUtility, ngDialog, AdmNovedadesFactory, AdmNovedadesPrincipalMapper, PrincipalMapper, ListadoData) {
    $controller('listadoAbstractCtrl', {
        $scope: $scope
    });

    var pantalla = "";

    $scope.mapperList = AdmNovedadesPrincipalMapper
    $scope.mapperEntity = PrincipalMapper
    $scope.entityName = "";
    $scope.showListadoEspecial = "views/pages/novedad/lookup/listadoPaginacion.html";
    $scope.deleteTemplate = "views/pages/common/dialogs/delete.html";
    $scope.anularTemplate = "views/pages/common/dialogs/anular.html";
    $scope.justificarTemplate = "views/pages/common/dialogs/justificar.html";
    $scope.injustificarTemplate = "views/pages/common/dialogs/injustificar.html";
    $scope.service = AdmNovedadesFactory;
    $scope.serviceLookup = AdmNovedadesFactory["lookupAdmNovedades"];

    $scope.modal.showListadoDinamico = false
    $scope.seleccionAutomatica = false

    $scope.nombreMenu = CommonUtility.getNombreMenuSelected()
    $scope.errorCodNovedad = false;

    $(function() { //inicializo los tooltip con jquery
        $('[data-toggle="tooltip"]').tooltip();
    });


    $scope.initSeccionPrincipal = function() {
        $scope.withPagination = false
        pantalla = CommonUtility.getServicio(); //AdmNovedades o AdmNovedadesMedicas

        if ($stateParams.data == null) {
            $scope.init();
        } else {
            $scope.createModel($stateParams.data)
                ///CommonUtility.closeWait();
        }
    }


    $scope.onSelectedLookupRow = function(data, legajo, agente) {
        CommonUtility.showWait()
        var selected = {}
        selected["cursorX"] = data["cursorX"]
        selected["cursorY"] = data["cursorY"]
        CommonUtility.saveDatosSeleccionado(legajo.text, agente.text)
        AdmNovedadesFactory["lookupPrincipalSeleccion"].save({
                sessionId: CommonUtility.getSessionId()
            }, selected,
            function(data) {
                // ngDialog.closeAll();
                $scope.seleccionAutomatica = true
                $scope.modal.showListadoDinamico = false
                if ($scope.hasError(data) == true) {
                    CommonUtility.showErrorMessage(data.error)
                } else if (data.typeResponse == "principal") {
                    //$scope.createModel(data)
                    CommonUtility.cleanModalBasura()
                    $state.go(pantalla, {
                        data: data
                    });
                }
                CommonUtility.closeWait()
            })
    }

    $scope.search = function(fieldToSearch, event) {
        $scope.searchType = fieldToSearch.name

        if (CommonUtility.isKeyPressedEnter(event) && fieldToSearch.value.trim() != '') {
            let ejecutarSearch = true;

            if ($scope.searchType == "Cód. Novedad:" && ($scope.model.getCamposBusqueda()[0].value == "" || $scope.model.getCamposBusqueda()[0].value == undefined)) {
                ejecutarSearch = false;
                $scope.errorCodNovedad = true;
            }

            if (ejecutarSearch) {
                CommonUtility.showWait()

                let searchArray = {}
                searchArray["cursorX"] = fieldToSearch["cursorX"]
                searchArray["cursorY"] = fieldToSearch["cursorY"]
                searchArray["fields"] = $scope.getArrayCamposBusqueda();

                $scope.service["searchPrincipal"].save({
                    sessionId: CommonUtility.getSessionId()
                }, searchArray, function(data) {
                    if ($scope.hasError(data) == true) {
                        CommonUtility.showErrorMessage(data.error)
                    } else {
                        if (!$scope.sinResultados(data)) {
                            $state.go(pantalla, {
                                data: data
                            });
                        } else {
                            CommonUtility.showErrorMessage("No hay resultados para los filtros seleccionados.")
                        }
                    }
                    CommonUtility.closeWait()
                })
            }
        }
    }

    $scope.searchChange = function(fieldToSearch, isDate) {
        CommonUtility.showWait()

        var searchArray = {}
        searchArray["cursorX"] = fieldToSearch["cursorX"]
        searchArray["cursorY"] = fieldToSearch["cursorY"]
        searchArray["fields"] = $scope.getArrayCamposBusqueda();

        $scope.service["searchAdmNovedades"].save({
            sessionId: CommonUtility.getSessionId()
        }, searchArray, function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                if (!$scope.sinResultados(data)) {
                    $state.go(pantalla, {
                        data: data
                    });
                } else {
                    CommonUtility.showErrorMessage("No hay resultados para los filtros seleccionados.")
                }
            }
            CommonUtility.closeWait()
        })
    }

    $scope.searchFromModal = function(fieldToSearch, event) {
        if (CommonUtility.isKeyPressedEnter(event)) {
            CommonUtility.showWait()
            $scope.service["lookupPrincipalSearch"].save({
                sessionId: CommonUtility.getSessionId()
            }, $scope.modelLookup.getCamposBusqueda(), function(data) {
                if ($scope.hasError(data) == true) {
                    CommonUtility.showErrorMessage(data.error)
                } else {
                    $scope.createModelLookup(data)
                }
                CommonUtility.closeWait()
                    //$scope.getListado()  
            })
        }
    }

    $scope.sinResultados = function(data) {
        return (data.response.values.searchFields.length == 0);
    }

    $scope.createModelLookup = function(data) {
        if (CommonUtility.isAnyError(data) == false) {
            $scope.modelLookup = $scope.mapperList.getModelLookup(data["response"]["values"])
        } else {
            CommonUtility.showErrorMessage(data.error)
        }
    }

    $scope.onHidePopup = function() {
        if ($scope.seleccionAutomatica == false) {
            $scope.executeReturn()
        }
        $scope.seleccionAutomatica = false
    }

    $scope.executeReturn = function() {
        CommonUtility.showWait()
        $scope.service["return"].query({
            sessionId: CommonUtility.getSessionId()
        }, function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                $state.go(pantalla, {
                    data: data
                });
            }
            CommonUtility.closeWait();
        })
    }

    $scope.showLookUp = function(field) {
        // var muestraLookup = true;

        // if(field.name == "Cód. Novedad:" && ($scope.model.getCamposBusqueda()[0].value == "" || $scope.model.getCamposBusqueda()[0].value == undefined)){
        //     muestraLookup = false;
        //     $scope.errorCodNovedad = true;
        // }

        //if(muestraLookup) {
        $scope.campoABuscar = field;
        var arrayFields = $scope.getArrayCamposBusqueda();
        //$scope.errorCodNovedad = false;
        $scope.lookUp.showLookUpWithFields($scope.serviceLookup, $scope, field, 0, $scope.showLookUpCancel, arrayFields)
            //}
    }

    $scope.showLookUpCancel = function() {
        $scope.executeReturn()
    }

    $scope.getArrayCamposBusqueda = function() {
        var arrayFields = new Array()

        for (var i = 0; i < $scope.model.getCamposBusqueda().length; i++) {
            var campo = new Object() //preparo el objeto tal como lo espera el backend
            campo.cursorX = $scope.model.getCamposBusqueda()[i].cursorX;
            campo.cursorY = $scope.model.getCamposBusqueda()[i].cursorY;
            campo.length = "";
            campo.text = "";
            campo.tipoDato = "";
            campo.type = "";
            if ($scope.model.getCamposBusqueda()[i].value != undefined) {
                if ($scope.model.getCamposBusqueda()[i].name == "Fecha Desde:") {
                    var fecha = new Date($scope.model.getCamposBusqueda()[i].value.toString());
                    var dia = (fecha.getDate() < 10) ? "0" + fecha.getDate() : fecha.getDate();
                    var mes = ((fecha.getMonth() + 1) < 10) ? "0" + (fecha.getMonth() + 1) : fecha.getMonth() + 1;
                    var anio = fecha.getFullYear();
                    campo.value = dia + mes + anio;
                } else {
                    campo.value = $scope.model.getCamposBusqueda()[i].value;
                }
            } else {
                campo.value = "";
            }

            arrayFields.push(campo);
        }
        return arrayFields;
    }

    $scope.doActualizar = function() {
        CommonUtility.showWait()
        $scope.service["actualizarAdmNovedades"].query({
            sessionId: CommonUtility.getSessionId()
        }, function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                $state.go(pantalla, {
                    data: data
                });
            }
            CommonUtility.closeWait();
        })
    }

    $scope.doAnular = function() {
        CommonUtility.showWait()
        $scope.model["cursorX"] = $scope.selected["cursorX"]
        $scope.model["cursorY"] = $scope.selected["cursorY"]

        $scope.service["anular"].save({
            sessionId: CommonUtility.getSessionId()
        }, $scope.mapperEntity.getForm($scope.model), function(data) {
            CommonUtility.cleanModalBasura()
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                $state.go(pantalla, {
                    data: data
                });
            }
            CommonUtility.closeWait();
        })
    }

    $scope.doJustificar = function() {
        CommonUtility.showWait()
        $scope.model["cursorX"] = $scope.selected["cursorX"]
        $scope.model["cursorY"] = $scope.selected["cursorY"]

        $scope.service["justificar"].save({
            sessionId: CommonUtility.getSessionId()
        }, $scope.mapperEntity.getForm($scope.model), function(data) {
            CommonUtility.cleanModalBasura()
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                $state.go(pantalla, {
                    data: data
                });
            }
            CommonUtility.closeWait();
        })
    }

    $scope.doInjustificar = function() {
        CommonUtility.showWait()
        $scope.model["cursorX"] = $scope.selected["cursorX"]
        $scope.model["cursorY"] = $scope.selected["cursorY"]

        $scope.service["injustificar"].save({
            sessionId: CommonUtility.getSessionId()
        }, $scope.mapperEntity.getForm($scope.model), function(data) {
            CommonUtility.cleanModalBasura()
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                $state.go(pantalla, {
                    data: data
                });
            }
            CommonUtility.closeWait();
        })
    }


    $scope.hasError = function(data) {
        if (data["typeResponse"] == EnumKeys.getTypeResponseError()) {
            return true
        }
        if (data["typeResponse"] == EnumKeys.getTypeResponseSesionError()) {
            return true
        }
    }

    $scope.doViewConsultaNovedades = function(selected) {
        CommonUtility.showWait()
        var fila = new Object()
        fila["cursorX"] = selected["cursorX"]
        fila["cursorY"] = selected["cursorY"]

        $scope.service["consultaNovedades"].save({
            sessionId: CommonUtility.getSessionId()
        }, fila, function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                $state.go("consultaNovedades", {
                    data: data
                });
                CommonUtility.closeWait();
            }
            CommonUtility.closeWait();
        })
    }

    $scope.doViewConsultaNovedadesMedicas = function(selected) {
        CommonUtility.showWait()
        var fila = new Object()
        fila["cursorX"] = selected["cursorX"]
        fila["cursorY"] = selected["cursorY"]

        $scope.service["consultaNovedades"].save({
            sessionId: CommonUtility.getSessionId()
        }, fila, function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                $state.go("consultaNovedadesMedicas", {
                    data: data
                });
                CommonUtility.closeWait();
            }
            CommonUtility.closeWait();
        })
    }

    $scope.initSeccionPrincipal();
});