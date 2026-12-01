'use strict';

angular.module('Alta.Gap.Edicion', []).controller('edicionCtrl', function($scope, $state, $stateParams, $controller, CommonFactory, EnumKeys, CommonUtility, LookUpUtility, MenuUtility, ngDialog, GapFactory, GapEdicionMapper, GapPrincipalEntityMapper, Gap, $q, $http, growl, $sce, $window, $location,LegajoFotoFactory) {

    $scope.lookUp = LookUpUtility
    $scope.serviceFieldLookup = GapFactory["fieldLookup"];
    $scope.serviceLookupPaginate = GapFactory["fieldLookupPaginate"];
    $scope.model = new Gap($stateParams.form.responseArray);

    $scope.agente = $stateParams.form["datosUser"]["apellido"]
    $scope.legajo = $stateParams.form["datosUser"]["legajo"]
    $scope.firstLoad = true;

    $scope.archivo = [];
    $scope.campoActualDocumento = {};
    $scope.indexForm=0;
    $scope.legajoTieneFoto=false;
    $scope.cargoFoto=false;

    $scope.reacomodarModelCamposPorcentaje = function(){
        for(var i = 0; i < $scope.model.getData().length; i++){
            if($scope.model.getData()[i].type == 'porcentaje'){
                var entero = $scope.model.getData()[i].value;
                var decimal = $scope.model.getData()[i+1].value;
                var signo = $scope.model.getData()[i+2].value;
                $scope.model.getData()[i].campoCompleto = CommonUtility.reacomodarValorCompleto(entero, decimal, signo);
                $scope.model.getData()[i].error = false;
                i = i + 2;
            }
        }
    }

    $scope.reacomodarModelCamposPorcentaje();

    $scope.puedeEditar = CommonUtility.puedeEditar();

    if ($stateParams.form.opcionesDisponibles!= null){
        $scope.puedeOmitir=$stateParams.form.opcionesDisponibles[0].puedeOmitir;
        $scope.tieneHistoria=$stateParams.form.opcionesDisponibles[0].tieneHistoria;
    }

    $(function () {
        $('[data-toggle="tooltip"]').tooltip();
    });

    CommonUtility.cleanModalBasura()

    $scope.obtenerImagen=function(){
        $scope.backgroundImgUrl = "imgs/loadingImg.gif";
        var numeroLegajo=$scope.legajo;
        LegajoFotoFactory["operaciones"].query({
            legajo: numeroLegajo
        }, function(data) {
             if (data.idFoto!=0){
                $scope.legajoTieneFoto = true;
                var baseUrl = location.protocol+'//' + location.hostname + ':' + location.port + '/Sv_Web';

                $scope.backgroundImgUrl = baseUrl+"/documentoLegajo/file/download/"+numeroLegajo + '?decache=' + Math.random();
             }else{
                $scope.legajoTieneFoto = false;
             }
             $scope.cargoFoto=true;
        })
    }

    $scope.obtenerImagen()

    $scope.getDate = function(index, currentField) {
        var fieldWithData = $scope.model.getData()[index + 3]
        if (fieldWithData.value != "")
            var fechaParseada = new Date(fieldWithData.value)
        currentField.value = fechaParseada

    }

    $scope.puedeOmitirPantalla =function(){
        return $scope.puedeOmitir;
    }

    $scope.tieneHistoriaPantalla =function(){
        return $scope.tieneHistoria;
    }

    $scope.testSave = function() {
        GapEdicionMapper.getForm($scope.model.getData())
    }

    $scope.updateModel = function(data) {
        $scope.model = new Gap(data.responseArray);
        $scope.reacomodarModelCamposPorcentaje();
    }

    $scope.admFotoGap = function(){
        return (CommonUtility.getAdmFotoGap()=='s');
    }

    $scope.doGetNextForm = function(data) {
        $scope.firstLoad = false;

        CommonUtility.showWait()
        GapFactory["siguienteFormulario"].query({
            sessionId: CommonUtility.getSessionId()
        }, function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                $scope.updateModel(data)
            }
            CommonUtility.closeWait();
        })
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
        	 if ((data.id)==undefined){
                 CommonUtility.showErrorMessage("Hubo un problema subiendo la foto!")
        	 }else{
                 $scope.obtenerImagen()
        	 }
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
                 $scope.campoActualDocumento.id = parseInt(data.responseString);
             }
         });
    };

    $scope.reacomodarModel = function(){
        for(var i=0; i<$scope.model.getData().length; i++){
            if($scope.model.getData()[i].type == 'porcentaje'){
                $scope.separarDecimales($scope.model.getData()[i].campoCompleto, i);
                delete $scope.model.getData()[i].campoCompleto;
                delete $scope.model.getData()[i].error;
            }
        }
    }

    $scope.separarDecimales = function(numCompleto, position){
        var num = numCompleto.split(",");

        if(num[0][0] == "-"){
          $scope.model.getData()[position+2].value = "-"; //campo signo
          num[0] = num[0].slice(1);
        } else {
          $scope.model.getData()[position+2].value = "+";
        }

        if(num.length==1){
          $scope.model.getData()[position].value = num[0]; //campo entero
          $scope.model.getData()[position+1].value = ""; //campo decimal
        }else{ // ==2
          $scope.model.getData()[position].value = num[0];
          if(num[1].length == 2) {
            $scope.model.getData()[position+1].value = num[1];
          } else {
            $scope.model.getData()[position+1].value = num[1]+"0";
          }
        }
    }

    $scope.doGetNextSaveForm = function(data) {
		$scope.firstLoad = false;
        $scope.testSave()
        CommonUtility.showWait()
        $scope.reacomodarModel()
        GapFactory["siguienteSaveFormulario"].query({
            sessionId: CommonUtility.getSessionId()
        }, $scope.model.getData(), function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                $scope.indexForm++
                $scope.updateModel(data)
            }
            CommonUtility.closeWait();
        });
    }

    $scope.doFormBackAndClose = function(data) {
        GapFactory["formBack"].query({
            sessionId: CommonUtility.getSessionId()
        }, function(data) {
            window.close()
        })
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

    $scope.doFormBack = function(data) {
        $scope.firstLoad = false;

        CommonUtility.showWait()
        GapFactory["formBack"].query({
            sessionId: CommonUtility.getSessionId()
        }, function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else if (data.typeResponse == "fields") {
                $scope.indexForm--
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

    $scope.omitir = function() {
        $scope.testSave()
        CommonUtility.showWait();
        $scope.reacomodarModel();
        GapFactory["omitir"].query({
            sessionId: CommonUtility.getSessionId()
        }, $scope.model.getData(), function(data) {
            console.log("DATa$", data)
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
                //Si esta conectandose por afuera,se ejecuta un F12 y se cierra el Tab
            } else if ($scope.isConnectionCors()){
                $scope.model=null

                //Este mensaje solamente se muestra,cuando se entra por afuera al sistema
               $scope.mostrarMensajeOperacionExitosa=true;
               //$scope.doFormBackAndClose()
               //Workaround,para evitar modificar el codigo por este detalle
               $('#saveButton').remove()
            }  else if (data.typeResponse == "fields") {
                $scope.updateModel(data)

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
        });
    };

    $scope.getDescripcion = function(campo){
        if(campo.esF4Especial==true){
            var modelo=new Object();
            modelo.codigoLookup=campo.codigoLookup
            if (campo.tipoDato=="NumericoSigno"){
                //En caso que se asi,hay que agregarle 0 completar 15 lugares
                modelo.codigo = ('000000000000000'+campo.value).slice(-15);

            }else{
                modelo.codigo=campo.value

            }
            GapFactory["getF4Descripcion"].query(
                modelo, function(data) {
                campo.descripcion=data.descripcion
            //CommonUtility.closeWait();
            });
        }
    }

    $scope.verHistoria = function(){
        CommonUtility.showWait();
        $scope.reacomodarModel();
        GapFactory["getHistoria"].query({
            sessionId: CommonUtility.getSessionId()
        }, $scope.model.getData(), function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                data.datosUser.agente = $scope.agente;
                data.datosUser.legajo = $scope.legajo;
                $state.go("gapHistoria", {
                    data: data
                });
            }
            CommonUtility.closeWait();
        });
    }

    $scope.saveForm = function() {
    	$scope.testSave()
		CommonUtility.showWait();
        $scope.reacomodarModel()
        GapFactory["saveForm"].save({
            sessionId: CommonUtility.getSessionId()
        }, $scope.model.getData(), function(data) {
            console.log("DATa$", data)
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
                //Si esta conectandose por afuera,se ejecuta un F12 y se cierra el Tab
            } else if ($scope.isConnectionCors()){
                $scope.model=null

                //Este mensaje solamente se muestra,cuando se entra por afuera al sistema
               $scope.mostrarMensajeOperacionExitosa=true;
               //$scope.doFormBackAndClose()
               //Workaround,para evitar modificar el codigo por este detalle
               $('#saveButton').remove()
            }  else if (data.typeResponse == "fields") {
                $scope.updateModel(data)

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
        });
    };

    $scope.showLookUp = function(field) {
        $scope.withPagination = true
        $scope.campoABuscar = field
        $scope.lookUp.showLookUp($scope.serviceFieldLookup, $scope, field, 1)
    }

    $scope.doCallDinamico = function() {
        console.log("S", call);
    }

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

    $scope.deleteFile = function(campo) {
        GapFactory["deleteFile"].save({
             sessionId: CommonUtility.getSessionId(),documentoId:campo.id
         }, function(data) {
             if ($scope.hasError(data) == true) {
                 CommonUtility.showErrorMessage(data.error)
             }else{
                 //Lo pongo en vacio,para que no se muestre mas la opcion de borrar
                 campo.value=""
             }
        });
    }

    $scope.isConnectionCorsFirtsScreen=function(){
        var nombrePantalla=window.name

        if (nombrePantalla.startsWith("iframe") && $scope.indexForm==0){
            return true;
        }
        return false
    }

    $scope.isConnectionCors=function(){
        //Cuando entra por un Iframe lo detectamos por la ventana
        var nombrePantalla=window.name
        if (nombrePantalla.startsWith("iframe")){
                return true;
        }
        return false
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
//                window.open(fileURL);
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

    //hace foco si es el primer elemento
    $scope.focusElement = function(position){
        if(position == 0){
            var id = "#input"+position;
            setTimeout(function(){
                $(id).focus();
            }, 0);
        }
    }

    $scope.bloquearBotones = function(){
        var bloquear = false;
        for(var i = 0; i < $scope.model.getData().length; i++){
            if($scope.model.getData()[i].error != undefined){
                if($scope.model.getData()[i].error){
                    bloquear = true;
                }
            }
        }
        return bloquear;
    }

    $scope.isTabCompleteNumber = function(event, position) {
        if(event.keyCode == 9 && !$scope.model.getData()[position].error){
            $scope.separarDecimales($scope.model.getData()[position].campoCompleto, position);
            var entero = $scope.model.getData()[position].value;
            var decimal = $scope.model.getData()[position+1].value;
            var signo = $scope.model.getData()[position+2].value;
            $scope.model.getData()[position].campoCompleto = CommonUtility.reacomodarValorCompleto(entero, decimal, signo);
        }
    }

    $scope.validarCampoNumSigno = function(number, length, position){
        var regexp = "^-?([0-9]{0,"+length+"})(,[0-9]{1,2})?$";
        regexp = new RegExp(regexp);
        var regexp2 = "^-?([0-9]{0,"+length+"})(,)?$"; //agrego esto ya que al momento de teclear el numero, teclea la coma y todavia no se ingresaron los decimales y el test daba false
        regexp2 = new RegExp(regexp2);

        if(!regexp.test(number) && !regexp2.test(number)){
            $scope.model.getData()[position].error = true;
        } else {
            $scope.model.getData()[position].error = false;
        }
    }

    $scope.isOnlyNumeric = function(position,length,tipoDato){
        if(tipoDato=="PorcentajeFirst"){
            var value = $scope.model.getData()[position].value;
            if(value.length <= length){
                //solo num
                var ultimoKey = value.charAt(value.length-1);
                var regex = /[0-9]/;
                if( !regex.test(ultimoKey) ) {
                    $scope.model.getData()[position].value = value.toString().slice(0,value.length-1);
                }
            }else{
                //borro caracter mayor al permitido
                $scope.model.getData()[position].value = value.toString().slice(0,length);
            }
        }
    }

    $scope.isNumeric = function(position,length,tipoDato){
        if(tipoDato=="NumericoSigno" || tipoDato=="PorcentajeFirst"){
            var value = $scope.model.getData()[position].value;
            if(value.length == length){
                //ultimo caracter + - " "
                // var ultimoKey = value.charAt(value.length-1);
                // if(ultimoKey != " " && ultimoKey != "+" && ultimoKey != "-"){
                //     $scope.model.getData()[position].value = value.toString().slice(0,length-1);
                // }

                //borro caracter del signo
                $scope.model.getData()[position].value = value.toString().slice(0,length-1);

            }else if(value.length < length){
                //solo num
                var ultimoKey = value.charAt(value.length-1);
                var regex = /^[0-9]+$/;
                if( !regex.test(ultimoKey) || ultimoKey == " ") {
                    $scope.model.getData()[position].value = value.toString().slice(0,value.length-1);
                }
            }else{
                //borro caracter mayor al permitido
                $scope.model.getData()[position].value = value.toString().slice(0,length-1);
            }
        }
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
}])

;




