'use strict';

angular.module('Alta.Gap.SeccionPrincipal', []).controller('seccionPrincipalCtrl', function($scope, $state, $stateParams, $controller, CommonFactory, EnumKeys, CommonUtility, LookUpUtility, MenuUtility, ngDialog, GapFactory, GapPrincipalMapper, GapPrincipalEntityMapper, PrincipalMapper, ListadoData) {
    $controller('listadoAbstractCtrl', {
        $scope: $scope
    });

    $scope.entityMapper = GapPrincipalEntityMapper
    $scope.mapperList = GapPrincipalMapper
    $scope.mapperEntity = PrincipalMapper
    $scope.showListadoEspecial = "views/pages/novedad/lookup/listadoPaginacion.html";
    $scope.entityName = "Principal";
    $scope.deleteTemplate = "views/pages/common/dialogs/delete.html";
    $scope.anularTemplate = "views/pages/common/dialogs/anular.html";
    $scope.service = GapFactory;
    $scope.serviceLookup = GapFactory["lookupPrincipal"];
    $scope.serviceLookupPaginate = GapFactory["lookupPrincipalPaginate"];
    $scope.modal.showListadoDinamico = false
    $scope.seleccionAutomatica = false
    $scope.puedeAlta = false;
    $scope.puedeJustificar = false;
    $scope.puedeInjustificar = false;
    $scope.puedeAnular = false;
    $scope.puedeEditar = false;
    $scope.puedeBorrar = false;
    $scope.puedeVisualizar = false;
    $scope.puedeVisualizarConsultaNovedades = false;


    $(function() { //inicializo los tooltip con jquery
        $('[data-toggle="tooltip"]').tooltip();
    });



    $scope.initSeccionPrincipal = function() {
        $scope.withPagination = false
        $scope.afterCreateModel = onModelCreated;
        $scope.nombreMenu = CommonUtility.getNombreMenuSelected()

        if ($stateParams.data == null) {
            $scope.init();
        } else {
            $scope.createModel($stateParams.data)
        }
    }

    $scope.initSeccionPrincipal()

    $scope.focusElement = function(index, campoBusqueda) {
        if (campoBusqueda.name == 'Actualizar Legajo:' && campoBusqueda.value.trim() != '') {
            const id = "#input" + index;
            setTimeout(function() {
                $(id).focus();
            }, 0);
        }
    }

    function onModelCreated(data) {
        for (var x in data.opcionesDisponibles) {
            if (data.opcionesDisponibles[x]["id"] == 2) {
                $scope.puedeEditar = true
            }
            if (data.opcionesDisponibles[x]["id"] == 4 && data.opcionesDisponibles[x]["text"] == "Suprimir") {
                $scope.puedeBorrar = true
            }
            if (data.opcionesDisponibles[x]["id"] == 4 && data.opcionesDisponibles[x]["text"] == "Anular") {
                $scope.puedeAnular = true
            }
            if (data.opcionesDisponibles[x]["id"] == 5) {
                $scope.puedeVisualizar = true
            }
            if (data.opcionesDisponibles[x]["id"] == 5 && CommonUtility.getServicio() == "ConsultaNovedades") {
                $scope.puedeVisualizarConsultaNovedades = true
            }
            if (data.opcionesDisponibles[x]["id"] == 6) {
                $scope.puedeJustificar = true
            }
            if (data.opcionesDisponibles[x]["id"] == 7) {
                $scope.puedeInjustificar = true
            }
            if (data.opcionesDisponibles[x]["id"] == 'F10') {
                $scope.puedeAlta = true
            }
        }
    }
    $scope.onSelectedLookupRow = function(data, legajo, agente) {
            var selected = {}
            selected["cursorX"] = data["cursorX"]
            selected["cursorY"] = data["cursorY"]
            CommonUtility.saveDatosSeleccionado(legajo.text, agente.text)
            GapFactory["lookupPrincipalSeleccion"].save({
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
                        $state.go("gapPrincipal", {
                            data: data
                        });

                    } else if (data.typeResponse == "list") {
                        CommonUtility.cleanModalBasura()
                        $state.go("gapListadoEdicion", {
                            form: data
                        });
                    } else {
                        $state.go("gapEdicion", {
                            form: data
                        });

                    }


                })
        }
        // $scope.doViewConsultaNovedades = function(selected, legajo, agente) {

    // }
    $scope.doView = function(selected, legajo, agente) {
        CommonUtility.showWait()
            //Guarda el elemento seleccionado de la lista
        $scope.model["cursorX"] = selected["cursorX"]
        $scope.model["cursorY"] = selected["cursorY"]
        CommonUtility.saveDatosSeleccionado(legajo.text, agente.text)
        CommonUtility.savePermisos($scope.puedeEditar, $scope.puedeVisualizar)

        GapFactory["getEntity"].save({
            sessionId: CommonUtility.getSessionId()
        }, $scope.entityMapper.getForm($scope.model), function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else if (data.typeResponse == "list") {
                $state.go("gapListadoEdicion", {
                    form: data
                });
            } else {
                $state.go("gapEdicion", {
                    form: data
                });

            }

            CommonUtility.closeWait();


        })
    }

    $scope.search = function(fieldToSearch, event) {
        let searchArray = new Array();

        $scope.searchType = fieldToSearch.name
        if (CommonUtility.isKeyPressedEnter(event) && fieldToSearch.value.trim() != '') {
            searchArray.push($scope.model.getCamposBusquedaByName(fieldToSearch.name));
            CommonUtility.showWait()
            $scope.service["searchPrincipal"].save({
                sessionId: CommonUtility.getSessionId()
            }, searchArray, function(data) {
                if ($scope.hasError(data) == true) {
                    CommonUtility.showErrorMessage(data.error)
                } else {
                    if (data.typeResponse == "list" && $scope.searchType.startsWith("Act")) {
                        $state.go("gapListadoEdicion", {
                            form: data
                        });
                    }
                    if (data.typeResponse != "list" && $scope.searchType.startsWith("Act")) {
                        $state.go("gapEdicion", {
                            form: data
                        });
                    }
                    if (data.typeResponse == "principal" && !$scope.searchType.startsWith("Act")) {
                        $state.go("gapPrincipal", {
                            data: data
                        });
                    }
                }
                CommonUtility.closeWait()
            })
        }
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
                $scope.getListado()

            }
        })
    }
    $scope.showLookUpCancel = function() {
        $scope.executeReturn()
    }
    $scope.doAnular = function() {
        CommonUtility.showWait()
        $scope.model["cursorX"] = $scope.selected["cursorX"]
        $scope.model["cursorY"] = $scope.selected["cursorY"]

        $scope.service["anular" + $scope.entityName].save({
            sessionId: CommonUtility.getSessionId()
        }, $scope.mapperEntity.getForm($scope.model), function(data) {
            CommonUtility.closeWait();
            CommonUtility.cleanModalBasura()
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                $state.go("gapPrincipal", {
                    data: data
                });
            }




        })
    }
    $scope.doJustificar = function(selected) {
        CommonUtility.showWait()
        $scope.model["cursorX"] = selected["cursorX"]
        $scope.model["cursorY"] = selected["cursorY"]

        $scope.service["justificar" + $scope.entityName].save({
            sessionId: CommonUtility.getSessionId()
        }, $scope.mapperEntity.getForm($scope.model), function(data) {
            CommonUtility.closeWait();
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                $state.go("gapPrincipal", {
                    data: data
                });
            }



        })
    }
    $scope.doInjustificar = function(selected) {
        CommonUtility.showWait()
        $scope.model["cursorX"] = selected["cursorX"]
        $scope.model["cursorY"] = selected["cursorY"]

        $scope.service["injustificar" + $scope.entityName].save({
            sessionId: CommonUtility.getSessionId()
        }, $scope.mapperEntity.getForm($scope.model), function(data) {
            CommonUtility.closeWait();

            $state.go("gapPrincipal", {
                data: data
            });


        })
    }
    $scope.doAlta = function() {
        CommonUtility.showWait()
        $scope.service["alta"].query({
            sessionId: CommonUtility.getSessionId()
        }, function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else if (data.typeResponse == "list") {
                $state.go("gapListadoEdicion", {
                    form: data
                });
            } else {
                $state.go("gapNuevo", {
                    form: data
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
});