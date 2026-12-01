'use strict';

angular.module('Listado.Novedad.ListadoAbstract', ['ngDialog']).controller('listadoAbstractCtrl', function($scope, $state, CommonUtility, LookUpUtility, ngDialog, DTColumnBuilder, DTOptionsBuilder, $q, EnumKeys) {

    $scope.waitTemplate = "views/pages/common/dialogs/wait.html";
    $scope.lookUp = LookUpUtility
    $scope.withPagination = true
    $scope.modal = {
        showModal: false,
        showModalDelete: false,
        showModalAnular: false,
        showModalJustificar: false,
        showModalInjustificar: false,
        showModalNuevo: false,
        showModalOpcionesCalculo: false,
        codigoNew: null,
        deshabilitarBtn: true
    }
    $scope.isMultipleDelete = false
    $scope.afterCreateModel = afterCreateModel;
    $scope.errorCod = false;

    $scope.init = function() {

        CommonUtility.showWait();
        $scope.getListado()

    }
    $scope.createModel = function(data) {
            if (CommonUtility.isAnyError(data) == false) {
                $scope.model = $scope.mapperList.getModel(data["response"]["values"])
            } else {
                CommonUtility.showErrorMessage(data.error)

            }
            $scope.afterCreateModel(data);
        }
        //Para Sobreescribir
    function afterCreateModel(data) {

    }
    $scope.showLookUp = function(campoBusqueda) {
        $scope.campoABuscar = campoBusqueda
        $scope.lookUp.showLookUp($scope.serviceLookup, $scope, campoBusqueda, 0, $scope.showLookUpCancel)
    }
    $scope.showLookUpCancel = function() {
        console.log("CANCEL")
    }

    //Se obtiene el listado de -$scope.entityName- entidad
    $scope.getListado = function() {
        $scope.service["list" + $scope.entityName].query({
            sessionId: CommonUtility.getSessionId()
        }, function(data) {
            if ($scope.hasErrorListado(data) == true) {
                CommonUtility.showErrorMessage(data.error)

            } else {
                $scope.createModel(data)

                $scope.modal.showModal = false
                $scope.modal.showModalDelete = false
                $scope.modal.showModalAnular = false
                $scope.modal.showModalJustificar = false
                $scope.modal.showModalInjustificar = false
                $scope.modal.showModalNuevo = false
                $scope.modal.showModalOpcionesCalculo = false
                    //Algunas entidades vienen de mostrar un Listado Especial
                $scope.modal.showListadoDinamico = false
                $scope.modal.codigoNew = null
            }

            CommonUtility.closeWait()
        })
    }

    $scope.hasErrorListado = function(data) {

        if (data["typeResponse"] == EnumKeys.getTypeResponseError()) {
            return true
        }
        if (data["typeResponse"] == EnumKeys.getTypeResponseSesionError()) {
            return true
        }
    }
    $scope.search = function(fieldToSearch, event) {
        if (CommonUtility.isKeyPressedEnter(event)) {
            CommonUtility.showWait();
            $scope.service["search"].save({
                sessionId: CommonUtility.getSessionId()
            }, $scope.model.getCamposBusqueda(), function(data) {
                CommonUtility.closeWait()

                if ($scope.hasErrorListado(data) == true) {
                    CommonUtility.showErrorMessage(data.error)

                } else {
                    $scope.createModel(data)

                }
                //$scope.getListado()  
            })
        }

    }

    $scope.continueAction = function() {
        $scope.doDelete()
    }
    $scope.continueNuevo = function(codigo) {
        $scope.doNew(codigo)
    }
    $scope.validarCodNew = function() { //restringe el codigo a 3 digitos
        if ($scope.modal.codigoNew != undefined || $scope.modal.codigoNew != null) {
            if ($scope.modal.codigoNew.toString().length > 3) {
                $scope.modal.codigoNew = $scope.modal.codigoNew.toString().slice(0, 3);
                $scope.modal.codigoNew = parseInt($scope.modal.codigoNew);
            } else {
                $scope.errorCod = false;
            }
        } else { //cuando el valor es: "e", "=", ",", "-", "." al ser un input number el input queda "sucio"
            document.getElementById("codNew").value = "";
        }
    }
    $scope.continueOpcionesCalculo = function(opcion) {
        $scope.doOpcionesCalculo(opcion, $scope.creaOperador);
    }

    //Muestra cartel de confirmacion de Anular
    $scope.showConfirmAnular = function(selected) {
        $scope.selected = selected;
        $scope.modal.showModalAnular = true;
    };

    //Muestra cartel de confirmacion de borrado
    $scope.showConfirmDelete = function(selected) {
        $scope.isMultipleDelete = false;
        $scope.selected = selected;
        /*ngDialog.open({
            template: $scope.deleteTemplate,
            closeByDocument :false,
            scope: $scope
        });*/
        $scope.modal.showModalDelete = true;
    };

    $scope.showConfirmJustificar = function(selected) {
        $scope.selected = selected;
        $scope.modal.showModalJustificar = true;
    };

    $scope.showConfirmInjustificar = function(selected) {
        $scope.selected = selected
        $scope.modal.showModalInjustificar = true
    };

    $scope.showConfirmNuevo = function() {
        //$scope.selected = selected
        $scope.modal.showModalNuevo = true
    }
    $scope.showConfirmNuevoAlfanumerico = function() {
        $scope.modal.showModalNuevoAlfanumerico = true
    }
    $scope.showOptionsOperador = function(objSelected, creaOp) {
        $scope.selected = objSelected;
        $scope.creaOperador = creaOp;
        for (var i = 0; i < document.getElementsByName("opt").length; i++) { //por si queda seleccionado un operador previo
            if (document.getElementsByName("opt")[i].checked) {
                document.getElementsByName("opt")[i].checked = false;
            }
        }
        $scope.modal.deshabilitarBtn = true;
        $scope.modal.showModalOpcionesCalculo = true
    }

    $scope.showConfirmDeleteMultiple = function(selected) {
        $scope.isMultipleDelete = true
            /*ngDialog.open({
                template: $scope.deleteTemplate,
                closeByDocument :false,
                scope: $scope
            });*/
        $scope.modal.showModalDelete = true
    };

    $scope.deleteMultiple = function() {
        CommonUtility.showWait();
        $scope.service["deleteMultiple"].save({
            sessionId: CommonUtility.getSessionId()
        }, $scope.model.getSelected(), function(data) {

            if ($scope.hasErrorListado(data) == true) {
                CommonUtility.showErrorMessage(data.error)

            } else {
                $scope.getListado();

            }
        })
    }
    $scope.isDisabled = function() {
            if ($scope.model == null || $scope.model == undefined) {
                return true;
            }
            //Si no hay nada seleccionado del listado
            if ($scope.model.getSelected().length == 0) {
                return true;
            }
            return false;
        }
        //Se obtiene el elemento de la entidad -$scope.entityName-

    $scope.doView = function(selected) {
        CommonUtility.showWait();
        //Guarda el elemento seleccionado de la lista
        $scope.model["cursorX"] = selected["cursorX"];
        $scope.model["cursorY"] = selected["cursorY"];

        $scope.service["get" + $scope.entityName].save({
            sessionId: CommonUtility.getSessionId()
        }, $scope.mapperEntity.getForm($scope.model), function(data) {
            if (CommonUtility.isAnyError(data) == false) {
                $scope.showEntity(data);
            } else {
                CommonUtility.showErrorMessage(data.error);
            }
            CommonUtility.closeWait();
        })
    }

    //Se ejectua el borrado de -$scope.entityName- entidad
    $scope.doDelete = function(selected) {
        CommonUtility.showWait()
        $scope.model["cursorX"] = $scope.selected["cursorX"]
        $scope.model["cursorY"] = $scope.selected["cursorY"]

        $scope.service["delete" + $scope.entityName].save({
            sessionId: CommonUtility.getSessionId()
        }, $scope.mapperEntity.getForm($scope.model), function(data) {
            if ($scope.hasErrorListado(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                $scope.getListado()
            }
        })
    }

    $scope.showEntity = function(data) {
        $scope.entity = $scope.mapperEntity.getModel(data["response"]["values"])
        $scope.modal.showModal = true;
    }

    $scope.onHidePopup = function() {
        $scope.executeReturn();
    }

    //Se muestra la entidad  
    $scope.showEntityOld = function(data) {
        $scope.entity = $scope.mapperEntity.getModel(data["response"]["values"])
        ngDialog.open({
            template: $scope.showModelTemplate,
            className: 'ngdialog-theme-default',
            closeByDocument: false,
            scope: $scope,
            preCloseCallback: function(value) {

                //Si el usuario tuvo intencion y presiono sobre la cruz,significa
                //que es un cierre del popup intensionado,y dentro de value,viene el valor
                //del boton que presiono.Si el cierre es automatico,por ejemplo,termino de
                //hacer la firma,y se manda a cerrar el popup de manera automatica,el
                //valor de Value ,es undefined,sabiendo esto,se cuando tengo que ejecutar/simular
                //un F12 ,volver hacia atras,en el caso que haya hecho la firma y el cierre del
                //popup sea automatico,no se debe ejecutar/ simular un F12,porque terminariamos
                //estando en cualquier pantalla y nos afectaria los proximos pasos(En este caso
                //terminaria en el menu general,y del lado del server,piensa que seguimos
                //estando en firma de novedades(en alguna parte dentro de ella) y va a ejecutar para
                //atras hasta llevar al menu principal,cosa que nunca va a pasar :=)
                if ($scope.isCloseAutomatically(value) == false) {
                    $scope.executeReturn()
                }

                return true
            }
        });
    }
    $scope.isCloseAutomatically = function(value) {
        if (value == undefined) {
            return true
        }
        return false

    }
    $scope.executeReturn = function() {
        CommonUtility.showWait()
        $scope.service["return"].query({
            sessionId: CommonUtility.getSessionId()
        }, function(data) {
            $scope.getListado()
        })
    }
    $scope.executeContinue = function() {

        CommonUtility.showWait()
        $scope.service["continue" + $scope.entityName].query({
            sessionId: CommonUtility.getSessionId()
        }, function(data) {
            $scope.getListado()
        })
    }

    $scope.onSelectedLookupRow = function(data) {
        console.log("LA datas ", data)
        $scope.campoABuscar.value = data
        CommonUtility.closeDialog()
    }

    $scope.focusElement = function(position) {
        setTimeout(function() {
            $('form[name=formDialog] *:input[type!=hidden]:first').focus();
        }, 500);
    }
}).directive('focusMe', function($timeout, $parse) {
    return {
        link: function(scope, element, attrs) {
            var model = $parse(attrs.focusMe);
            scope.$watch(model, function(value) {
                console.log('value=', value);
                if (value === true) {
                    setTimeout(function() { element[0].focus(); }, 500);
                    //setTimeout(function(){  element[0].focus(); }, 3000);
                    /* $timeout(function() {

                       element[0].focus(); 
                     });*/
                }
            });
            /*  element.bind('blur', function() {
                console.log('blur')
                scope.$apply(model.assign(scope, false));
              })*/
        }
    };
});