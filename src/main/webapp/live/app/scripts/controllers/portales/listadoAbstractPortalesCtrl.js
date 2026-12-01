'use strict';


angular.module('Lista.Portales.listadoAbstractPortales', ['datatables', 'ngDialog']).controller('listadoAbstractPortalesCtrl', function listadoAbstract($scope, $compile, $state, CommonUtility, DTOptionsBuilder, DTColumnBuilder, ngDialog, growl) {

    $scope.init = init;

    function init(datatables = true) {

        $scope.getModel = getModel;
        $scope.onSuccessGetModel = onSuccessGetModel;
        $scope.beforeSave = beforeSave;
        $scope.beforeUpdate = beforeUpdate;
        $scope.onNewModel = onNewModel;
        $scope.afterNewModel = afterNewModel;
        $scope.updateModel = updateModel;
        $scope.saveModel = saveModel;
        $scope.setFormSave = setFormSave;
        $scope.onSuccessSave = onSuccessSave
        $scope.mostrarMensaje = mostrarMensaje
        $scope.onGetModel = onGetModel;
        $scope.showConfirmEliminar = showConfirmEliminar;
        $scope.doEliminar = doEliminar;
        $scope.onSuccessDelete = onSuccessDelete;
        $scope.limpiarErrores = limpiarErrores;
        $scope.datatables = datatables;

        $scope.modal = {
            showModalAlta: false,
            showModalEdit: false,
            showConfirmEliminar: false,
            titulo: "Atención",
            tipo: "",
            id: null,
            campos: []
        }

        $scope.error = {
            nombre: false,
            descripcion: false,
            fileImagen: false,
            cuil: false,
            cuilInvalido: false,
            legajo: false,
            sector: false,
            interno: false,
            usuario: false,
            email: false,
            data: {
                menu: {
                    nombre: false,
                    descripcion: false,
                    call: false,
                    url: false
                }
            }
        }

        $scope.onSuccessEditedModel = onSuccessEditedModel;

        $scope.deleteTemplate = "views/pages/common/dialogs/dialogEliminarGral.html";

        /* Datatable*/
        if (datatables) {
            $scope.dtInstance = {};
            $scope.dtOptions = DTOptionsBuilder.fromFnPromise(function() {
                return $scope.factoryAbm.query().$promise;
            }).withPaginationType('full_numbers').withOption('createdRow', createdRow);
            $scope.dtColumns.push(DTColumnBuilder.newColumn(null).withTitle('Acciones').notSortable().renderWith(actionsHtml))
        } else {
            $scope.getList();
        }
        /* Fin Datatable*/
    }

    function actionsHtml(data, type, full, meta) {
        var ver = '<span class="glyphicon glyphicon-search" aria-hidden="true" title="Ver" ng-click="getModel(' + data.id + ')"></span>';
        var eliminar = '<span class="glyphicon glyphicon-trash" aria-hidden="true" title="Eliminar" ng-click="showConfirmEliminar(' + data.id + ')"></span>';
        return ver + "&nbsp;" + eliminar;
    }

    function limpiarErrores() {
        $scope.error = {
            nombre: false,
            descripcion: false,
            fileImagen: false,
            cuil: false,
            cuilInvalido: false,
            legajo: false,
            sector: false,
            interno: false,
            usuario: false,
            email: false,
            data: {
                menu: {
                    nombre: false,
                    descripcion: false,
                    call: false,
                    url: false
                }
            }
        }
    }

    function getModel(idModel) {
        CommonUtility.showWait()
        limpiarErrores();
        $scope.factoryAbm.queryById({
            idModel: idModel
        }, onSuccessGetModel)

    }

    function showConfirmEliminar(id) {
        $scope.modal.showConfirmEliminar = true;
        $scope.modal.id = id;
    }

    function doEliminar(idModel) {
        $scope.factoryAbm.delete({
            idModel: idModel
        }, onSuccessDelete)

    }

    function onNewModel() {
        limpiarErrores();
        $scope.model = {};
        $scope.afterNewModel();
        /*ngDialog.open({
            template: $scope.newTemplate,
            className: 'ngdialog-theme-default',
            scope: $scope
        });*/
    }

    function onSuccessGetModel(data) {
        $scope.model = data
        $scope.onGetModel();
        CommonUtility.closeWait()
        $scope.modal.showModalEdit = true

        //Para hacerlo con este dialogo ,mirar paperCtrl.js
        /*$mdDialog.show({
                controller: DialogController,
                templateUrl: 'views/pages/dashboard/editDummy.html',
                parent: angular.element(document.body),
                targetEvent: "",
                clickOutsideToClose:true
            });*/
    };

    function onSuccessDelete(data) {
        if (data.error != null) {
            mostrarMensajeError(data.error, data.typeResponse);
            $scope.modal.showConfirmEliminar = false;
        } else {
            mostrarMensaje()
            $scope.modal.showConfirmEliminar = false;
            if ($scope.datatables) {
                $scope.dtInstance.reloadData();
            } else {
                $state.go($state.current, {}, { reload: true });
            }
        }

    }

    function onSuccessSave(data) {
        if (data.error != null) {
            mostrarMensajeError(data.error, data.typeResponse);
        } else {
            $scope.modal.showModalAlta = false;
            $scope.mostrarMensaje();
            if ($scope.datatables) {
                $scope.dtInstance.reloadData();
            } else {
                $state.go($state.current, {}, { reload: true });
            }
        }

    }

    function onSuccessEditedModel(data) {
        if (data.error != null) {
            mostrarMensajeError(data.error, data.typeResponse);
        } else {
            $scope.modal.showModalEdit = false;
            $scope.dtInstance.reloadData();
            // ngDialog.closeAll();
            mostrarMensaje();
        }


    }

    function DialogController($scope, $mdDialog) {
        $scope.hide = function() {
            $mdDialog.hide();
        };
        $scope.cancel = function() {
            $mdDialog.cancel();
        };
    }

    function updateModel() {
        $scope.beforeUpdate();
        $scope.factoryAbm.update($scope.model, onSuccessEditedModel);
    };

    function saveModel() {
        $scope.beforeSave();
        $scope.factoryAbm.save($scope.model, $scope.onSuccessSave);
    };


    //Necesario,internamente hace algun procedimiento para poder usar y controlar por ejemplo botones dentro de la tablas
    function createdRow(row, data, dataIndex) {
        // Recompiling so we can bind Angular directive to the DT
        $compile(angular.element(row).contents())($scope);
    }

    function mostrarMensaje() {
        growl.success("Operacion Exitosa", { ttl: 20000 });

    };

    function mostrarMensajeError(msj, tipo) {
        if (msj.includes("Duplicate")) {
            switch (tipo) {
                case "errorPerfil":
                    msj = "El Nombre ingresado ya se está utilizando.";
                    break;
            }
        } else if (msj.includes("cannot be null")) {
            switch (tipo) {
                case "errorPerfil":
                    msj = "El campo Nombre no puede ser nulo.";
                    break;
            }
        }


        growl.error(msj, { ttl: 20000 });

    };

    function getList() {

    }


    function beforeSave() {

    }

    function beforeUpdate() {

    }

    function setFormSave() {

    }

    function onGetModel() {

    }

    function afterNewModel() {

    }


    function mostrarMensajeSave() {
        growl.success("Operacion Exitosa", { ttl: 20000 });
    }

    //isData determina si el item es del model o data[menu]
    $scope.validarLength = function(item, length, isData) {
        if (isData == undefined || isData == null) {
            if ($scope.model[item].length > length) {
                $scope.model[item] = $scope.model[item].slice(0, length);
                $scope.error[item] = true;
            } else {
                $scope.error[item] = false;

                /* SE QUITA VALIDACION DE CUIL - 28/11/2019!!!!
                if(item == "cuil"){
                  if($scope.model[item].length == length){
                    $scope.error["cuilInvalido"] = !$scope.validarCuil($scope.model[item]);
                  }else{
                    $scope.error["cuilInvalido"] = true;
                  }
                } */
            }
        } else {
            if ($scope.data.menu[item].length > length) {
                $scope.data.menu[item] = $scope.data.menu[item].slice(0, length);
                $scope.error.data.menu[item] = true;
            } else {
                $scope.error.data.menu[item] = false;
            }

            if (item == 'url') {
                if ($scope.data.menu[item].length == 0) {
                    $scope.data.menu['urlDestino'] = null;
                }
            }
        }
    }

    $scope.validarCuil = function(cuil) {
        var arrayMultiplicar = [5, 4, 3, 2, 7, 6, 5, 4, 3, 2];
        var valor1 = 0;
        var valor2 = 0;
        var valor3 = 0;
        for (var i = 0; i < 10; i++) {
            valor1 += parseInt(cuil[i]) * parseInt(arrayMultiplicar[i]);
        }
        valor2 = valor1 % 11;
        valor3 = 11 - valor2;

        return (valor3 == cuil[10]);
    }

    $scope.validarEmail = function(email) {
        const re = /^(([^<>()\[\]\\.,;:\s@"]+(\.[^<>()\[\]\\.,;:\s@"]+)*)|(".+"))@((\[[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\])|(([a-zA-Z\-0-9]+\.)+[a-zA-Z]{2,}))$/;
        $scope.error["email"] = !re.test(String(email).toLowerCase());
    }

    $scope.validarValorNum = function(maxlength, item) {
        if ($scope.model[item] != undefined || $scope.model[item].value != null) {
            if ($scope.model[item].toString().length > maxlength) {
                $scope.model[item] = $scope.model[item].toString().slice(0, maxlength);
                $scope.model[item] = parseInt($scope.model[item]);
                $scope.error[item] = true;
            } else {
                $scope.error[item] = false;
            }
        }
    }

})