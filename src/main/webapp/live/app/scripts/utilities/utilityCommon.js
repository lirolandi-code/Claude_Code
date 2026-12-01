'use strict';

var commonUtility = angular.module('CommonUtility', [])

//service style, the simplest one
commonUtility.service('CommonUtility', function(localStorageService, LegajoFotoFactory, growl, EnumKeys, ngDialog) {
    this.getCurrentAgente = function(data) {
        return localStorageService.get("agente")
    };
    this.getCurrentLegajo = function(data) {
        return localStorageService.get("legajo")
    };
    this.getSessionId = function(data) {
        var nombrePantalla = window.name
        if (nombrePantalla.startsWith("iframe")) {
            var resultado = nombrePantalla.split("-");
            return resultado[1];
        } else {
            return localStorageService.get("sessionId")
        }
    };
    this.setServicio = function(data) {
        localStorageService.set("servicio", data)
    };
    this.getServicio = function() {
        return localStorageService.get("servicio")
    };
    this.setSessionId = function(data) {
        localStorageService.set("sessionId", data)
    };
    this.getConexionId = function() {
      return localStorageService.get("conexionId")
    };
    this.setConexionId = function(data) {
      localStorageService.set("conexionId", data)
    };
    this.setUserLogged = function(data) {
        localStorageService.set("user", data)
    };
    this.getUserLogged = function() {
        return localStorageService.get("user")
    };
    this.setUserLoggedEncrypted = function(data) {
        localStorageService.set("userEncripted", data)
    };
    this.setPassLogged = function(data) {
        localStorageService.set("pass", data)
    };
    this.setUserName = function(data) {
        localStorageService.set("userName", data)
    };
    this.getUserName = function() {
        return localStorageService.get("userName")
    };
    this.setUserId = function(data) {
        localStorageService.set("userId", data)
    };
    this.getUserId = function() {
        return localStorageService.get("userId")
    };
    this.setUserLegajo = function(data) {
        localStorageService.set("userLegajo", data)
    };
    this.getUserLegajo = function() {
        return localStorageService.get("userLegajo")
    };
    this.setIsAdmin = function(data) {
        localStorageService.set("admin", data)
    };
    this.getIsAdmin = function() {
        return localStorageService.get("admin")
    };
    this.setEsCoordinador = function(data) {
        localStorageService.set("esCoordinador", data);
    };

    this.getEsCoordinador = function() {
        return localStorageService.get("esCoordinador");
    };
    this.setColores = function(data) {
        localStorageService.set("colores", JSON.stringify(data))
    };
    this.getColores = function() {
        return JSON.parse(localStorageService.get("colores"))
    };
    this.setCall = function(data) {
        localStorageService.set("call", data)
    }
    this.getCall = function() {
        return localStorageService.get("call")
    }
    this.setTypeConnection = function(data) {
        localStorageService.set("typeConnection", data)
    };
    this.getTypeConnection = function() {
        return localStorageService.get("typeConnection")
    };
    this.setMenuLateralVisibility = function(data) {
        localStorageService.set("menuVisibility", data)
    };
    this.getMenuLateralVisibility = function(data) {
        return localStorageService.get("menuVisibility")
    };
    this.getUserLogged = function(data) {
        return localStorageService.get("user")
    };
    this.getUserLoggedEncrypted = function(data) {
        return localStorageService.get("userEncripted")
    };
    this.getPassLogged = function(data) {
        return localStorageService.get("pass")
    };
    this.saveDatosSeleccionado = function(legajo, agente) {
        localStorageService.set("agente", agente)
        localStorageService.set("legajo", legajo)
    };
    this.setSelectedMenu = function(nombreMenu) {
        localStorageService.set("nombreMenu", nombreMenu)
    };
    this.setMenuContextual = function(menuContextual) {
        localStorageService.set("meuContextual", menuContextual)
    };
    this.getNombreMenuSelected = function() {
        return localStorageService.get("nombreMenu")
    };
    this.getMenuContextual = function() {
        return localStorageService.get("meuContextual")
    };
    this.savePermisos = function(puedeEditar, puedeVisualizar) {
        localStorageService.set("puedeEditar", puedeEditar)
        localStorageService.set("puedeVisualizar", puedeVisualizar)
    };
    this.puedeVisualizar = function() {
        return localStorageService.get("puedeVisualizar")
    };
    this.puedeEditar = function() {
        return localStorageService.get("puedeEditar")
    };
    this.saveMenu = function(menu) {
        localStorageService.set("menu", menu)
    };
    this.getMenu = function() {
        return localStorageService.get("menu")
    };
    this.savePortales = function(portales) {
        localStorageService.set("portales", portales)
    };
    this.getPortales = function() {
        return localStorageService.get("portales")
    };
    this.savePortalId = function(id) {
        localStorageService.set("portalId", id)
    };
    this.getPortalId = function() {
        return localStorageService.get("portalId")
    };
    this.setTipoTrabajoConceptos = function(data) {
        localStorageService.set("tipoTrabajoConceptos", data)
    };
    this.getTipoTrabajoConceptos = function() {
        return localStorageService.get("tipoTrabajoConceptos")
    };
    this.setLegajoSelected = function(data) {
        localStorageService.set("legajoSelected", data)
    };
    this.getLegajoSelected = function() {
        return localStorageService.get("legajoSelected")
    };
    this.setApeNomSelected = function(data) {
        localStorageService.set("apeNomSelected", data)
    };
    this.getApeNomSelected = function() {
        return localStorageService.get("apeNomSelected")
    };
    this.setErrorMsj = function(data) {
        localStorageService.set("errorMsj", data)
    }
    this.getErrorMsj = function() {
        return localStorageService.get("errorMsj")
    }
    this.setAdmFotoGap = function(data) {
        localStorageService.set("admFotoGap", data)
    }
    this.getAdmFotoGap = function() {
        return localStorageService.get("admFotoGap")
    }
    this.setEventosHoy = function(data) {
        localStorageService.set("eventosHoy", data)
    }
    this.getEventosHoy = function() {
        return localStorageService.get("eventosHoy")
    }
    this.setLocationOld = function(data) {
        localStorageService.set("locationOld", data)
    }
    this.getLocationOld = function() {
        return localStorageService.get("locationOld")
    }
    this.setLiquidacionSelected = function(data) {
        localStorageService.set("liquidacionSelected", data)
    }
    this.getLiquidacionSelected = function() {
        return localStorageService.get("liquidacionSelected")
    }
    this.setLiquidacionTipo = function(data) {
        localStorageService.set("liquidacionTipo", data)
    }
    this.getLiquidacionTipo = function() {
        return localStorageService.get("liquidacionTipo")
    }
    this.setLiquidacionEstado = function(data) {
        localStorageService.set("liquidacionEstado", data)
    }
    this.getLiquidacionEstado = function() {
        return localStorageService.get("liquidacionEstado")
    }
    this.setLiquidacionEmpresa = function(data) {
        localStorageService.set("liquidacionEmpresa", JSON.stringify(data))
    }
    this.getLiquidacionEmpresa = function() {
        return JSON.parse(localStorageService.get("liquidacionEmpresa"))
    }

    this.showMessage = function(message) {
        /*
          $mdToast.show(
                $mdToast.simple()
                .content(message)
                .hideDelay(30000)
                );*/
    }
    this.closeWait = function() {
        setTimeout(function() {
            $("body").removeClass("ngdialog-open");
            $(".prueba").remove();
        }, 1000);

        //this.closeDialog()
    }
    this.closeDialogOld = function() {
        //Este Hack se hace,porque a veces,la respuesta del server es tan rapida,que mientras se abre
        //el dialogo,ya se manda a cerrar,y todavia no esta creado.
        var cantidadDialogo = 0
        while (cantidadDialogo == 0) {
            cantidadDialogo = document.querySelectorAll('.ngdialog').length
            if (cantidadDialogo > 0) {
                ngDialog.closeAll()
                break;
            }
        }
    }
    this.closeDialog = function() {
        //Este Hack se hace,porque a veces,la respuesta del server es tan rapida,que mientras se abre
        //el dialogo,ya se manda a cerrar,y todavia no esta creado.
        ngDialog.closeAll()
    }

    this.findGetParameter = function(parameterName) {
        var result = null,
            tmp = [];
        var items = location.search.substr(1).split("&");
        for (var index = 0; index < items.length; index++) {
            tmp = items[index].split("=");
            if (tmp[0] === parameterName) result = decodeURIComponent(tmp[1]);
        }
        return result;
    }

    //A veces queda esto y hay que sacarlo
    this.cleanModalBasura = function() {
        $('.modal-backdrop').remove()
        $('body').removeClass("modal-open")
    }

    //Se muestra cartel de espera
    this.showWait = function() {
        var waitTemplate = "views/pages/common/dialogs/wait.html";

        console.log("ABRE")
        ngDialog.open({
            template: waitTemplate,
            parent: angular.element(document.body),
            className: 'prueba',
            clickOutsideToClose: false,
            fullscreen: false,
            showClose: false
        });
    }
    this.isAnyError = function(data) {
        if (data["typeResponse"] == EnumKeys.getTypeResponseError()) {
            return true
        }
        if (data["typeResponse"] == EnumKeys.getTypeResponseSesionError()) {
            return true
        }
        return false
    }
    this.showSuccessMessage = function(message) {
        growl.success(message, { ttl: 20000 });
    }
    this.isKeyPressedEnter = function(event) {
        var keyCode = event.which || event.keyCode;
        if (keyCode === 13) {
            return true
        }
        return false
    }
    this.showErrorMessage = function(message) {
        growl.error(message, { ttl: 20000 });
    }
    this.showWarningMessage = function(message) {
        growl.warning(message, { ttl: 20000 });
    }
    this.showInfoMessage = function(message) {
        growl.info(message, { ttl: 5000, disableCountDown: true, disableIcons: true });
    }

    this.reacomodarValorCompleto = function(entero, decimal, signo) {
        var numCompleto = "";

        decimal = decimal.replace(/ /g, "0");

        if (entero != "" && decimal != "") {
            numCompleto = entero + "," + decimal;
        } else if (entero == "" && decimal != "") {
            numCompleto = "0," + decimal;
        } else if (entero != "" && decimal == "") {
            numCompleto = entero + ",00";
        }

        if (signo == "-") {
            numCompleto = signo + numCompleto;
        }

        return numCompleto;
    }
});
