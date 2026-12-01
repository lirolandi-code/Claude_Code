'use strict';

angular.module('Alta.Gap.Nuevo', []).controller('nuevoCtrl', function($scope, $state, $stateParams, $controller, CommonFactory, EnumKeys, CommonUtility, LookUpUtility, MenuUtility, ngDialog, LegajoFotoFactory, GapFactory, GapEdicionMapper, GapPrincipalEntityMapper, Gap) {

    $scope.lookUp = LookUpUtility
    $scope.serviceFieldLookup = GapFactory["fieldLookup"];
    $scope.serviceLookupPaginate = GapFactory["fieldLookupPaginate"];
    $scope.model = new Gap($stateParams.form.responseArray);

    $scope.agente = $stateParams.form["datosUser"]["apellido"]
    $scope.legajo = $stateParams.form["datosUser"]["legajo"]
    $scope.firstLoad = true;

    $scope.legajoTieneFoto = false;
    $scope.backgroundImgUrl = "";

    CommonUtility.cleanModalBasura()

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

    $scope.obtenerImagen();

    $scope.getDate = function(index, currentField) {
        var fieldWithData = $scope.model.getData()[index + 3]
        if (fieldWithData.value != "")
            var fechaParseada = new Date(fieldWithData.value)
        currentField.value = fechaParseada
    }

    $scope.prepareData = function() {
        GapEdicionMapper.getForm($scope.model.getData())
    }

    $scope.updateModel = function(data) {
        $scope.model = new Gap(data.responseArray);
    }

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

    $scope.doGetNextForm = function(data) {
        $scope.firstLoad = false;

        CommonUtility.showWait()
        GapFactory["siguienteFormulario"].query({
            sessionId: CommonUtility.getSessionId()
        }, function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
              angular.element("input[type='file']").val(null);

                $scope.updateModel(data)
            }
            CommonUtility.closeWait();
        })
    }

    $scope.getDescripcion = function(campo){
        if(campo.esF4Especial==true){
            var modelo=new Object();
            modelo.codigoLookup=campo.codigoLookup
            modelo.codigo=campo.value
            GapFactory["getF4Descripcion"].query(
                modelo, function(data) {
                campo.descripcion=data.descripcion
            //CommonUtility.closeWait();
            });
        }
    }

    $scope.doGetNextSaveForm = function(data) {
        $scope.firstLoad = false;
        $scope.prepareData()

        CommonUtility.showWait()
        GapFactory["siguienteSaveFormulario"].query({
            sessionId: CommonUtility.getSessionId()
        }, $scope.model.getData(), function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                //Limpiamos Inputs de tipo File que quedan sucios
                angular.element("input[type='file']").val(null);
                $scope.updateModel(data)
            }
            CommonUtility.closeWait();
        })
    }

    $scope.doFormBack = function(data) {
        $scope.firstLoad = false;

        CommonUtility.showWait()
        GapFactory["formBack"].query({
            sessionId: CommonUtility.getSessionId()
        }, function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else if (data.typeResponse == "fields") {
                $scope.updateModel(data)
            } else if (data.typeResponse == "list") {
                $state.go("gapListadoEdicion", {
                    form: data
                });
            } else {
                $state.go("gapPrincipal", {
                    data: data
                });
            }
            CommonUtility.closeWait();
        })
    }

    $scope.saveForm = function() {
        $scope.prepareData()
        CommonUtility.showWait();
        GapFactory["saveForm"].save({
            sessionId: CommonUtility.getSessionId()
        }, $scope.model.getData(), function(data) {
            console.log("DATa$", data)
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else if (data.typeResponse == "fields") {
                $scope.updateModel(data)
                //Limpiamos Inputs de tipo File que quedan sucios

                angular.element("input[type='file']").val(null);
            } else if (data.typeResponse == "list") {
                $state.go("gapListadoEdicion", {
                    form: data
                });
            } else if (data.typeResponse == "principal") {
                $state.go("gapPrincipal", {
                    data: data
                });
            }
            CommonUtility.closeWait();
        })
    }

    $scope.showLookUp = function(field) {
        $scope.withPagination = true
        $scope.campoABuscar = field
        $scope.lookUp.showLookUp($scope.serviceFieldLookup, $scope, field, 1)
    }

    $scope.doCallDinamico = function() {
        console.log("S", call);
    }

    /* $scope.onSelectedLookupRow = function(data, x, y, valor,dataScnColumn) {
        var valorANumrico = Number(data)

        if (!isNaN(valorANumrico)) {
            $scope.campoABuscar.value = parseInt(data, 10);
        } else {
            $scope.campoABuscar.value = data
        }
        console.log(" $scope.campoABuscar", data, $scope.campoABuscar)
        CommonUtility.closeDialog()
    }*/

    $scope.onSelectedLookupRow = function(data, x, y, valor,dataScnColumn) {
        var valorANumrico = Number(data)

        //if (!isNaN(valorANumrico)) {
            if ($scope.campoABuscar.tipoDato!="Alfanumerico"){ 
            $scope.campoABuscar.value = parseInt(data, 10);
        } else {
            //Esto le saca los espacios de la derecha
            $scope.campoABuscar.value = data.replace(/\s+$/g, '');
        }
        if (dataScnColumn!=null && dataScnColumn!=undefined){
             $scope.campoABuscar.descripcion=dataScnColumn;
        }
        console.log(" $scope.campoABuscar", data, $scope.campoABuscar)
        CommonUtility.closeDialog()
    }

    $scope.showPreviousButton = function(campo) {
        if (campo.type == 'hasNext') {
            if ($scope.firstLoad == true) {
                return false
            } else {
                if (campo.value == true) {
                    return true
                } else {
                    return false
                }
            }
        }
    }

    $scope.hasError = function(data) {
        if (data["typeResponse"] == EnumKeys.getTypeResponseError()) {
            return true
        }
        if (data["typeResponse"] == EnumKeys.getTypeResponseSesionError()) {
            return true
        }
    }

    $scope.uploadedFile = function(element,valor) {
        $scope.$apply(function($scope) {
           $scope.archivo = element.files;
         });
        uploadFile();
    };

    function uploadFile() {
        var fd = new FormData();
        var id=0;
        fd.append('file', $scope.archivo[0]);
        if ($scope.campoActualDocumento.id!=null && $scope.campoActualDocumento.id!=undefined  && 
            $scope.campoActualDocumento.id!=""){
                  id=$scope.campoActualDocumento.id
         }
         GapFactory["saveFile"].save({
             sessionId: CommonUtility.getSessionId(),documentoId:id
         }, fd, function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else{
                $scope.campoActualDocumento.id = data.responseString;
            }
         });
    };

    $scope.deleteFile = function(campo) {
        GapFactory["deleteFile"].save({
             sessionId: CommonUtility.getSessionId(),documentoId:campo.id
         }, function(data) {
             //Lo pongo en vacio,para que no se muestre mas la opcion de borrar
             campo.value=""
         });
    }

    $scope.openFile = function(name, id) {
        var sessionId = CommonUtility.getSessionId();
        var url = $location.protocol() + '://' + $location.host() + ':'+ $location.port() + '/Sv_Web/gap/principal/file/{'+ sessionId +'}';
        
        $http({method: 'GET', url: url, params: {fileName: id+name}, responseType:'arraybuffer'}).
        success(function (data, status, headers) {
            headers = headers();
            var filename = headers['x-filename'];
            var contentType = headers['content-type'];
     
            var a = document.createElement("a");
            document.body.appendChild(a);
            a.style = "display: none";
            
            try {
                var blob = new Blob([data], { type: contentType });
                var fileURL = URL.createObjectURL(blob);
                //window.open(fileURL);
                a.href = fileURL;
                a.download = name;
                a.target = "_blank";
                a.click();
                window.URL.revokeObjectURL(url);
                
                console.log($scope.campoActualDocumento);
            } catch (ex) {
                growl.error('Ocurrio un error al abrir el archivo');
            }
        }).
        error(function(data, status, headers, config) {
           growl.error('Ocurrio un error al abrir el archivo');
        });
    }

    $scope.getTamanioInputAlfanumerico=function(campo){
        return  (parseInt(campo.length)*12+25)+'px'
    }
       $scope.getTamanioInputNumerico=function(campo){
        return  (parseInt(campo.length)*9+25)+'px'
    }
})

.directive('fileInput', ['$parse', function ($parse) {
    return {
        restrict: 'A',
        link: function (scope, element, attributes) {
            scope.$parent.$parent.campoActualDocumento = scope.$parent.campo;
            element.bind('change', function () {
                $parse(attributes.fileInput)
                .assign(scope,element[0].files[0].name)
                scope.$apply()
            });
        }
    };
}]);

