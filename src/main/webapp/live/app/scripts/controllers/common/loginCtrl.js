'use strict';

angular.module('Common.LoginCtrl', []).controller('loginCtrl', function($scope, $state, $location, $rootScope, CommonFactory, CommonUtility, EnumKeys, $stateParams, DocumentoPatologiaFactory, localStorageService, EventosFactory, ColoresFactory,ChatSocket) {

    $scope.salir = salir;

    //Cuando carga el Controller ,verifica si tiene que ejecutar un salir forzoso.Esto es porque
    //puede haber salido automaticamente del sistema desde el refresh
    if (localStorageService.get("salir") != null && localStorageService.get("salir") != undefined) {
        localStorageService.remove("salir")
        $scope.salir();
    }

    $scope.init = function() {
        $scope.showLogin = false;
        $scope.showCredencialesInvalidas = false;
        $scope.backgroundImgUrl = "http://localhost:8080/Sv_Web/documentoLegajo/file/download";
        CommonUtility.setEventosHoy(""); //limpio notificacion eventos del dia
        CommonUtility.saveMenu(null);
        $scope.ready = true;
        $("body").addClass("fondo");

        if ($stateParams.data != null) {
            //Tengo que hacer este Hack,si no ,no muestra el mensaje
            setTimeout(function() { CommonUtility.showErrorMessage("Sesion Invalida") }, 1000);
        }

        //verifico si ingresa al login con key encriptada
        if (Object.keys($location.search()).length > 0) {
            loguearConKeyEncriptada();
        } else {
            $scope.showLogin = true;
        }
    }

    function loguearConKeyEncriptada() {
        const key = window.location.hash.split("?")[1];
        const keyDecrypted = window.atob(key);
        const params = keyDecrypted.split("=");
        const timestamp = getTimestampForDateKey(params[3]);
        const timestampNow = new Date().getTime();
        if (timestampNow - timestamp <= 5000) {
            $scope.username = params[1].substring(0, params[1].length - 1);
            $scope.password = params[2].substring(0, params[2].length - 1);
            $scope.doLogin();
        } else {
            //CommonUtility.showErrorMessage("Credenciales erroneas");
            $scope.showCredencialesInvalidas = true;
        }
    }

    function getTimestampForDateKey(stringDate) {
        const dateValue = stringDate.split(" ");
        const day = dateValue[0].split("/")[0];
        const month = dateValue[0].split("/")[1];
        const year = dateValue[0].split("/")[2];
        const time = dateValue[1];

        return new Date(year + "/" + month + "/" + day + " " + time).getTime();
    }

    function uploadFile() {
        var fd = new FormData();
        var patologiaId = 1;
        fd.append('file', $scope.archivo[0]);

        DocumentoPatologiaFactory["operaciones"].save({
            patologia: patologiaId
        }, fd, function(data) {

        });
    };

    function tieneEventos(userId) {
        EventosFactory["count"].query({
            userId: userId
        }, function(data) {
            CommonUtility.setEventosHoy(data.response.values.eventos);
        })
    }

    $scope.uploadDocumentoPatologia = function(element, valor) {
        $scope.$apply(function($scope) {
            $scope.archivo = element.files;
        });
        uploadFile();
    };

    /* Funcion para hacer pruebas desde el Login sin loguarse */
    $scope.prueba = function() {
        //CommonUtility.showWait()
        // CommonFactory.prueba.query({
        //   id: 2 }, function(data){
        //     debugger
        // })
        $state.go("indicadores", {
            data: []
        });
    }

    $scope.doLogin = function() {
        CommonUtility.showWait();

        ColoresFactory.list.query({}, function(data) {
            //Colores de configuracion (header, sidebar)
            CommonUtility.setColores(data);

            $rootScope.colorSidebarSelected = "#0d1a2b"; //default (Equipe)
            $rootScope.colorHeaderSelected = "#FFFFFF"; //default
            for (let i = 0; i < data.length; i++) {
                switch (data[i].objeto) {
                    case "header":
                        $rootScope.colorHeaderSelected = data[i].valor;
                        break;
                    case "sidebar":
                        $rootScope.colorSidebarSelected = data[i].valor;
                        break;
                }
            }

            $scope.ready = false;
            CommonFactory.connect.save({
                user: $scope.getUserName(),
                pass: $scope.getPass(),
                infinite: 'N'
            }, function(data) {
                CommonUtility.setTypeConnection("normal");
                CommonUtility.setSessionId(data.responseString);
                CommonUtility.setConexionId(data.response.conexionId)

                $scope.ready = true;
                if (!$scope.isAnyError(data)) {
                    CommonUtility.savePortales(data["listaDatos"]);
                    $("body").removeClass("fondo")
                    $("body").addClass("fondoPrincipal")

                    CommonUtility.setUserName(data.datosUser.nombreCompleto)
                    CommonUtility.setUserId(data.datosUser.id)
                    CommonUtility.setUserLegajo(data.datosUser.legajo)
                    CommonUtility.setIsAdmin(data.datosUser.admin)
                    CommonUtility.setEsCoordinador(data.datosUser.esCoordinador);
                    tieneEventos(data.datosUser.id);

                    CommonUtility.setUserLogged($scope.getUserName())
                    CommonUtility.setUserLoggedEncrypted(window.btoa($scope.getUserName()))
                    CommonUtility.setPassLogged(window.btoa($scope.getPass()))
                    CommonUtility.setTipoTrabajoConceptos(null); //pantalla Conceptos
                    $state.go("home", {
                        mostrarPortales: true
                    });
                } else {
                    CommonUtility.showErrorMessage(data.error)
                    $scope.ready = true;
                }
                CommonUtility.closeWait()
            })
        });

    }

    $scope.isAnyError = function(data) {
        if (data["typeResponse"] == EnumKeys.getTypeResponseError()) {
            return true
        }
        if (data["typeResponse"] == EnumKeys.getTypeResponseSesionError()) {
            return true
        }
        return false
    }

    function salir() {
        CommonUtility.showWait()

        CommonFactory.salir.query({
            sessionId: CommonUtility.getSessionId()
        }, function(data) {

            ChatSocket.disconnect();

            CommonUtility.closeWait();
            CommonUtility.saveMenu(null);

            $("body").removeClass("fondoPrincipal");
            $("body").addClass("fondo");

            if (CommonUtility.isAnyError(data) == true) {
                CommonUtility.showErrorMessage(data.error);
            }

            $scope.showLogin = true;
        })
    }

    $scope.getUserName = function() {
        return $scope.username;
    }

    $scope.getPass = function() {
        return $scope.password;
    }

    $scope.cerrarVentana = function() {
        window.close();
        return false;
    }

    $scope.init();

}).directive('fileInput', ['$parse', function($parse) {
    return {
        restrict: 'A',
        link: function(scope, element, attributes) {
            scope.$parent.$parent.campoActualDocumento = scope.$parent.campo;
            element.bind('change', function() {
                $parse(attributes.fileInput)
                    .assign(scope, element[0].files[0].name)
                scope.$apply()
            });
        }
    };
}]);
