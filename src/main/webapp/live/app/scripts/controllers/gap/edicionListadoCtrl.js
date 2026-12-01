'use strict';

angular.module('Alta.Gap.EdicionListado', []).controller('edicionListadoCtrl', function($scope, $state, $stateParams, $controller, CommonFactory, EnumKeys, CommonUtility, LookUpUtility, MenuUtility, ngDialog, GapEdicionListMapper, GapFactory, LegajoFotoFactory, PrincipalMapper) {
    $controller('listadoAbstractCtrl', {
        $scope: $scope
    });
    $scope.mapperList = GapEdicionListMapper
    $scope.puedeEditar = false;
    $scope.puedeBorrar = false;
    $scope.puedAlta = false;
    $scope.puedeVisualizar = false;
    $scope.deleteTemplate = "views/pages/common/dialogs/delete.html";
    $scope.nombreMenu = CommonUtility.getNombreMenuSelected()
    $scope.service = GapFactory;
    $scope.entityName = "General";
    $scope.mapperEntity = PrincipalMapper;

    $scope.legajoTieneFoto = false;
    $scope.backgroundImgUrl = "";

    $(function () { //inicializo los tooltip con jquery
        $('[data-toggle="tooltip"]').tooltip();
    });

    $scope.obtenerImagen = function() {
        var numeroLegajo = $scope.legajo;
        LegajoFotoFactory["operaciones"].query({
            legajo: numeroLegajo
        }, function(data) {
            if (data.idFoto != 0) {
                $scope.legajoTieneFoto = true
                var baseUrl = location.protocol + '//' + location.hostname + ':' + location.port + '/Sv_Web';

                $scope.backgroundImgUrl = baseUrl + "/documentoLegajo/file/download/" + numeroLegajo + '?decache=' + Math.random();
            } else {

            }
        })
    }
    $scope.admFotoGap = function(){
        return (CommonUtility.getAdmFotoGap()=='s');
    }
   $scope.uploadedFileFotoPerfil = function(element,valor) {
        if(validarFoto(element)){
            $scope.backgroundImgUrl = "imgs/loadingImg.gif";
            $scope.$apply(function($scope) {
               $scope.archivo = element.files;
             });
            uploadFileFotoPerfil();
        }
    };
    function uploadFileFotoPerfil() {
         var fd = new FormData();
         var legajoId=$scope.legajo;
         fd.append('file', $scope.archivo[0]);

         LegajoFotoFactory["operaciones"].save({
             legajo:legajoId
         }, fd, function(data) {
             $scope.obtenerImagen()
            
         });
    };
    function validarFoto(element) {
        var valido = true;
        var archivo = element.files[0];

        //tamanio permitido menor a 4MB
        if(archivo.size/1024/1024>3) {
            valido = false;
            CommonUtility.showErrorMessage("El tamaño de la foto no puede superar los 3MB.")
        }

        return valido;
    };
    $scope.volverPrincipal = function() {
        CommonUtility.showWait()
        GapFactory["volverPrincipal"].save({
             sessionId: CommonUtility.getSessionId()
         }, function(data) {
            $state.go("gapPrincipal", {
                data: data
            });
            CommonUtility.closeWait();
         });
    };  
    $scope.initEdicionListado = function() {
        $scope.afterCreateModel = onModelCreated;

        if ($stateParams.form == null) {
            $scope.init();
        } else {
            $scope.createModel($stateParams.form)
        }

        //$scope.agente =CommonUtility.getCurrentAgente()
        //$scope.legajo =CommonUtility.getCurrentLegajo()
        $scope.agente = $stateParams.form["datosUser"]["apellido"]
        $scope.legajo = $stateParams.form["datosUser"]["legajo"]
        $scope.obtenerImagen()
        CommonUtility.getSessionId()
    }

    function onModelCreated(data) {
        for (var x in data.opcionesDisponibles) {
            if (data.opcionesDisponibles[x]["id"] == 2) {
                $scope.puedeEditar = true
            }
            if (data.opcionesDisponibles[x]["id"] == 4) {
                $scope.puedeBorrar = true
            }
            if (data.opcionesDisponibles[x]["id"] == 5) {
                $scope.puedeVisualizar = true
            }
            if (data.opcionesDisponibles[x]["id"] == 'F10') {
                $scope.puedeAlta = true
            }
        }
    }
    $scope.doSelect = function(selected) {
        CommonUtility.showWait()
        //Guarda el elemento seleccionado de la lista
        $scope.model["cursorX"] = selected["cursorX"]
        $scope.model["cursorY"] = selected["cursorY"]
        CommonUtility.savePermisos($scope.puedeEditar, $scope.puedeVisualizar)

        GapFactory["formListSelected"].save({
            sessionId: CommonUtility.getSessionId()
        }, $scope.mapperList.getForm($scope.model), function(data) {
            if (CommonUtility.isAnyError(data) == false) {
                $state.go("gapEdicion", {
                    form: data
                });
            } else {
                CommonUtility.showErrorMessage(data.error)

            }
            CommonUtility.closeWait();


        })
    }
    $scope.doAlta = function() {
        CommonUtility.showWait()
        GapFactory["alta"].query({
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
    $scope.doList = function(data) {
        console.log("LISTA", data)
    }

    $scope.doFormBack = function(data) {
        $scope.firstLoad = false;

        CommonUtility.showWait()
        GapFactory["formBack"].query({
            sessionId: CommonUtility.getSessionId()
        }, function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            }else if (data.typeResponse == "fields") {
                $scope.updateModel(data)

            } else if (data.typeResponse == "list") {
                $state.go("gapListadoEdicion", {
                    data: data
                });
            } else {
                $state.go("gapPrincipal", {
                    data: data
                });
            }
            CommonUtility.closeWait();


        })
    }
    //Sobrescrito el DoDelete,porque el del Abstracto,en la respuesta,manda a llamar al GetListado otra vez.
    $scope.doDelete = function(selected) {
        CommonUtility.showWait()
        $scope.model["cursorX"] = $scope.selected["cursorX"]
        $scope.model["cursorY"] = $scope.selected["cursorY"]

        $scope.service["delete" + $scope.entityName].save({
            sessionId: CommonUtility.getSessionId()
        }, $scope.mapperEntity.getForm($scope.model), function(data) {

            //$scope.agente =data["datosUser"]["apellido"]
            //$scope.legajo =data["datosUser"]["legajo"]//
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            }else{
                $scope.createModel(data)
                $scope.modal.showModalDelete = false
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
    $scope.initEdicionListado()


})


.filter('capitalize', function() {
    return function(input) {
      return (!!input) ? input.charAt(0).toUpperCase() + input.substr(1).toLowerCase() : '';
    }
})

;