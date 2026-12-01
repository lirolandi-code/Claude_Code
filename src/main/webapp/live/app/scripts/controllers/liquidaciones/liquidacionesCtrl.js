'use strict';

angular.module('Listado.Liquidaciones', []).controller('liquidacionesCtrl', function ($scope, $state, $stateParams, $controller, EnumKeys, CommonUtility, LookUpUtility, ngDialog, LiquidacionesFactory, LiquidacionesWorkflowFactory, LiquidacionesMapper) {
    $controller('listadoAbstractCtrl', {
        $scope: $scope
    });
    $scope.model = {
      getListado: function () {
        return [];
      },
      prev: function () {},
      next: function () {}
    };
    $scope.liquidaciones = [];
    $scope.liquidacionesPaginadas = [];
    $scope.paginaActual = 1;
    $scope.pageSize = 10;
    var valorizacionInterval;

    $scope.lookUp = LookUpUtility;
    $scope.mapperList = LiquidacionesMapper

    $scope.entityName = "Liquidaciones";
    $scope.service = LiquidacionesFactory;

    $scope.tipo = "normales";
    $scope.estado = "abierta";
    $scope.botonera;

    $scope.valoracionEnCurso = null;

    $scope.initLiquidaciones = function () {

        valorizacionInterval = setInterval(function () {
            chequearValorizacion();
        }, 10000)
        getBotoneraMenu();
        getLookupLiquidaciones();
        setTimeout(function () {
            if (CommonUtility.getErrorMsj() != undefined && CommonUtility.getErrorMsj() != "") {
                var error = CommonUtility.getErrorMsj()
                CommonUtility.showErrorMessage(error);
                CommonUtility.setErrorMsj("");
            }
            CommonUtility.cleanModalBasura();
        }, 1);
/*
        //$scope.afterCreateModel = onModelCreated;
       if ($stateParams.data == null) {
            CommonUtility.showWait()
            $scope.service["list" + $scope.entityName].query({
                sessionId: CommonUtility.getSessionId()
            }, function (data) {
                CommonUtility.closeWait();

                if ($scope.hasErrorListado(data) == true) {
                    CommonUtility.showErrorMessage(data.error)
                } else {
                    $scope.createModel(data);
                    $scope.empresaSeleccionada = data.response.values.empresa;

                    if (CommonUtility.getLiquidacionEmpresa()) {
                        $scope.simularLookupYSeleccionar();

                    } else {
                        chequearValorizacion();
                        chequearFiltrosPreSeleccionados();
                    }
                }
                CommonUtility.closeWait()
            })

        } else {
            $scope.createModel($stateParams.data)
            $scope.empresaSeleccionada = $stateParams.data.response.values.empresa;

            if (CommonUtility.getLiquidacionEmpresa()) {
                $scope.simularLookupYSeleccionar();

            } else {
                chequearValorizacion();
                chequearFiltrosPreSeleccionados();
            }
        }
*/
        $scope.menuContextual = CommonUtility.getMenuContextual()

        if ($scope.menuContextual.length > 0) {
            $scope.bindMenuContextual();
        }
    }

    function chequearValorizacion() {
        $scope.service['chequearValorizar'].query({
            sessionId: CommonUtility.getSessionId()
        }, function(data){
            if($state.current.name==='liquidaciones'){
                $scope.valoracionEnCurso = data.response.values.valorizacionEnCurso;
            } else {
                clearInterval(valorizacionInterval);
            }
        })
    }
        function getBotoneraMenu() {
            $scope.service['botoneraMenu'].query({
                sessionId: CommonUtility.getSessionId()
            }, function(data){
            $scope.botonera = data.response.values.valores;
               console.log("DATA", $scope.botonera)
            })
        }
      function getLookupLiquidaciones() {

          $scope.service['getLookupLiquidaciones'].query({
              user: CommonUtility.getUserLogged()
          }, function(data) {

              console.log("LOOKUP RESPUESTA:", data);
              console.log("LOOKUP LISTA:", data.response && data.response.values
                      ? data.response.values.list : undefined);

              $scope.empresas = data;

              var lista = data.response &&
                          data.response.values &&
                          data.response.values.list;

              if (!lista || lista.length === 0) {
                  console.error("LOOKUP SIN EMPRESAS:", data);
                  return;
              }

              $scope.empresaSeleccionada = lista[0][2];
              $scope.empresaSeleccionadaCodigo = lista[0][1];

              buscarLiquidaciones();

          });
      }
       function buscarLiquidaciones() {
           $scope.service['buscarLiquidaciones'].save({}, {
               tipo: $scope.tipo,
               estado: $scope.estado,
               codigoEmpresa: $scope.empresaSeleccionadaCodigo

           }, function(data) {
               $scope.liquidaciones = data.response.values.list || [];
               $scope.paginaActual = 1;
               $scope.actualizarPaginado();
           });
       }

       function obtenerUrlPorNombre(nombreBuscado) {
         const item =  $scope.botonera.find(v => v.nombre.toLowerCase() === nombreBuscado.toLowerCase());
         return item ? item.url : null;
       }

    function chequearFiltrosPreSeleccionados() {
        if (CommonUtility.getLiquidacionTipo() == "especiales") {
            CommonUtility.showWait()
            $scope.tipo = CommonUtility.getLiquidacionTipo();
            LiquidacionesFactory["cambiarTipo"].query({
                sessionId: CommonUtility.getSessionId()
            }, function (data) {
                CommonUtility.closeWait()
                for (var i = 0; i < data["response"]["values"]["list"].length; i++) { //depende el tipo, la descripcion viene en distinta posicion
                    data["response"]["values"]["list"][i][3] = ($scope.estado == 'cerrada' || $scope.tipo == 'especiales') ? data["response"]["values"]["list"][i][2] : data["response"]["values"]["list"][i][3];
                }
                $scope.createModel(data)
                if (CommonUtility.getLiquidacionEstado() == "cerrada") {
                    $scope.estado = CommonUtility.getLiquidacionEstado();
                    $scope.cambiarEstado("cerrada")
                }
            })
        } else {
            if (CommonUtility.getLiquidacionEstado() == "cerrada") {
                $scope.estado = CommonUtility.getLiquidacionEstado();
                $scope.cambiarEstado("cerrada")
            } else {
                chequearFiltros();
            }
        }
    }

    // se crea esta funcion porque pueden llegar liquidaciones de un tipo o estado particular como primera instancia,
    // no siempre llega abierta / normal
    function chequearFiltros() {
        const liquidacionModel = $scope.model.getListado()[0];

        if (liquidacionModel) {
            //chequeo que coincida el estado
            if (liquidacionModel[4]["text"] == "Abierta" || liquidacionModel[4]["text"] == "Valorizada") {
                $scope.estado = "abierta";
            } else {
                $scope.estado = "cerrada";
            }
            //chequeo que coincida el tipo
            if (liquidacionModel[3]["text"] == "*ESPE") {
                $scope.tipo = "especiales";
            } else {
                $scope.tipo = "normales";
            }
        }
    }

    $scope.createModel = function (data) {
        if (CommonUtility.isAnyError(data) == false) {
            $scope.model = $scope.mapperList.getModel(data["response"]["values"], $scope.afterPaginate)
        } else {
            CommonUtility.showErrorMessage(data.error)

        }
        $scope.afterCreateModel(data);
    }

    $scope.afterPaginate = function () {
        //Esto deberia tener el Listado Actualizado/-*
        /*
        let data = $scope.model.getListado()
        for (let i = 0; i < data.length; i++) {
            switch (data[i][6].text) { //dato tipo de proceso
                case "*MEN":
                    data[i][6].text = "Mensual";
                    break;
                case "*1QU":
                    data[i][6].text = "1ra. Quincena";
                    break;
                case "*2QU":
                    data[i][6].text = "2da. Quincena";
                    break;
            }

            switch (data[i][4].text.trim()) { //dato estado
                case "*ABIERTA":
                    data[i][4].text = "Abierta";
                    break;
                case "*CERRADA":
                    data[i][4].text = "Cerrada";
                    break;
                case "*VALORIZADA":
                    data[i][4].text = "Valorizada";
                    break;
            }
        }

        for (let i = 0; i < data.length; i++) { //depende el tipo, la descripcion viene en distinta posicion
            data[i][3] = ($scope.estado == 'cerrada' || $scope.tipo == 'especiales') ? data[i][2] : data[i][3];
        }*/
    }

    $scope.setCodigoLiquidacionSeleccionada = function (selected) {
           //$scope.codigoTransaccionSeleccionada = codigo.text;
         $scope.setCodigoLiquidacionSeleccionada=selected.habtip+selected.habemp+selected.habsec+selected.habpro

       }

    $scope.bindMenuContextual = function () {
        var contextual;
        var arrayMenu = new Array()
        var i = 0;
        for (contextual in $scope.menuContextual) {
            var menuC = new Object();
            menuC.name = $scope.menuContextual[contextual].nombre
            menuC.url = $scope.menuContextual[contextual].url

            arrayMenu.push(menuC)
            i++
        }
        $.contextMenu('destroy', '.contextual');
        $.contextMenu({
            selector: '.contextual',
            trigger: 'left',
            build: function ($trigger, e) {
                // this callback is executed every time the menu is to be shown
                // its results are destroyed every time the menu is hidden
                // e is the original contextmenu event, containing e.pageX and e.pageY (amongst other data)
                return {
                    callback: function (key, options) {
                        var fecha = new Date();
                        var caracterSeparacion = window.btoa("*0000*");
                        var horario = fecha.getHours() + ":" + fecha.getMinutes();
                        var horarioEncriptado = window.btoa(horario);
                        var http = (!arrayMenu[key].url.includes("http")) ? "http://" : "";
                        window.open(http + arrayMenu[key].url + "?key=" + CommonUtility.getUserLoggedEncrypted() + caracterSeparacion + CommonUtility.getPassLogged() + caracterSeparacion + horarioEncriptado + caracterSeparacion + $scope.codigoTransaccionSeleccionada);
                    },
                    items: arrayMenu
                };
            }
        });
    }

    $scope.simularLookupYSeleccionar = function () {
        const empresa = CommonUtility.getLiquidacionEmpresa();
        $scope.onSelectedLookupRow("", empresa.cursorX, empresa.cursorY, empresa.value, empresa.descripcion);
    }


    $scope.showLookUpEmpresaOLD = function () {
        const field = new Object()
        field["cursorX"] = 68
        field["cursorY"] = 4
        $scope.campoABuscar = field
        $scope.lookUp.showLookUp(LiquidacionesFactory["lookup"], $scope, field, 0, $scope.onBusquedaEmpresaCancel)
    }

     $scope.showLookUpEmpresa = function () {
          $scope.lookUp.openPopupWithController($scope.empresas,$scope,null)
      }

   $scope.onSelectedLookupRow = function (val1, event, val2, valor, data) {

       console.log("Selected Row",data);
       $scope.empresaSeleccionadaCodigo = data[1]

       $scope.empresaSeleccionada = valor;

       buscarLiquidaciones();
       CommonUtility.closeDialog();
   };

    $scope.onSelectedLookupRowOLD = function (data, x, y, valor, descripcion) {
        const field = new Object();
        //Posicion input de 'Seleccionar empresa'
        field["cursorX"] = 68;
        field["cursorY"] = 4;
        field["value"] = valor.trim();

        CommonUtility.showWait()
        LiquidacionesFactory["lookupPrincipalSelected"].save({
            sessionId: CommonUtility.getSessionId()
        }, field, function (data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage("No se encuentran liquidaciones para la empresa seleccionada"); //data.error
                //vuelvo a seleccionar la empresa anterior para evitar errores
                let empresa = CommonUtility.getLiquidacionEmpresa();
                if (!empresa) {
                    empresa = {
                        cursorX: 68,
                        cursorY: 4,
                        value: $scope.empresaSeleccionada
                    }
                }
                $scope.onSelectedLookupRow("", empresa.cursorX, empresa.cursorY, empresa.value, $scope.empresaSeleccionada);
            } else {
                chequearValorizacion();
                $scope.liquidacionSelected = null;
                $scope.createModel(data)

                $scope.tipo = "normales";
                $scope.estado = "abierta";

                field.descripcion = descripcion;
                CommonUtility.setLiquidacionEmpresa(field);
                $scope.empresaSeleccionada = descripcion;

                //chequearFiltrosPreSeleccionados();
            }
            CommonUtility.closeDialog()
            CommonUtility.closeWait()
        })
    }

    $scope.onBusquedaEmpresaCancel = function () {
        console.log("CANCEL")
    }

    $scope.seleccionarLiquidacion = function (liquidacion) {
        $scope.liquidacionSelected = liquidacion;
        $scope.codLiquidacionSelected = liquidacion[7].text;
        CommonUtility.setLiquidacionSelected(liquidacion);

        /* 31-12: El porcentaje llega con los datos de la liquidacion
        LiquidacionesFactory["getPorcentaje"].query({
            sessionId: CommonUtility.getSessionId(),
            codLiquidacion: liquidacion[7].text
        }, function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                $scope.liquidacionSelected.porcentaje = data.responseInteger;
            }
        }); */
    }
     $scope.doActionBotonera = function (value) {
        var fecha = new Date();
        var caracterSeparacion = window.btoa("*0000*");
        var horario = fecha.getHours() + ":" + fecha.getMinutes();
        var horarioEncriptado = window.btoa(horario);
        var url = obtenerUrlPorNombre(value);
        window.open("https://" +url + "?key=" + CommonUtility.getUserLoggedEncrypted() + caracterSeparacion + CommonUtility.getPassLogged() + caracterSeparacion + horarioEncriptado + caracterSeparacion+ $scope.codigoTransaccionSeleccionada);
      }

    $scope.doEditar = function (selected) {
      $scope.codigoTransaccionSeleccionada=selected.habtip+selected.habemp+selected.habsec+selected.habpro
      var value = obtenerUrlPorNombre("Editar")
      if(value != null){
        $scope.doActionBotonera("Editar");
      }else{
        CommonUtility.showWait();
        //26-12: Cambia ejecucion del CALL
        /* var fila = new Object()

        fila["cursorX"] = selected["cursorX"]
        fila["cursorY"] = selected["cursorY"] */

        LiquidacionesFactory["getEntity"].save({
            sessionId: CommonUtility.getSessionId()
        }, codLiquidacion, function (data) {
            CommonUtility.closeWait();

            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                $state.go("liquidacionesEdicion", {
                    data: data
                });
            }
        })
        }
    }

     $scope.doGetLegajos = function (selected) {
        $scope.codigoTransaccionSeleccionada=selected.habtip+selected.habemp+selected.habsec+selected.habpro
    var value = obtenerUrlPorNombre("Movimientos")
          if(value != null){
            $scope.doActionBotonera("Movimientos");
       }else{

        CommonUtility.showWait()
        //Guarda el elemento seleccionado de la lista
        var fila = new Object()

        fila["cursorX"] = selected["cursorX"]
        fila["cursorY"] = selected["cursorY"]


        LiquidacionesFactory["listLiquidacionesMov"].save({
            sessionId: CommonUtility.getSessionId()
        }, fila, function (data) {
            CommonUtility.closeWait();

            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)

            } else {
                $state.go("liquidacionesMov", {
                    data: data
                });
            }
        })
        }
    }

    $scope.doAlta = function (data) {
    var value = obtenerUrlPorNombre("Alta")
        if(value != null){
            $scope.doActionBotonera("Alta");
         }else{
        CommonUtility.showWait()
        LiquidacionesFactory["getEntityAlta"].save({
            sessionId: CommonUtility.getSessionId()
        }, function (data) {
            CommonUtility.closeWait();
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                $state.go("liquidacionesAlta", {
                    data: data
                });
            }
        })
    }}

    $scope.doVisualizar = function (selected) {
         $scope.codigoTransaccionSeleccionada=selected.habtip+selected.habemp+selected.habsec+selected.habpro
     var value = obtenerUrlPorNombre("Visualizar")
      if(value != null){
          $scope.doActionBotonera("Visualizar");
       }else{
        CommonUtility.showWait()
        //Guarda el elemento seleccionado de la lista
        var fila = new Object()

        fila["cursorX"] = selected["cursorX"]
        fila["cursorY"] = selected["cursorY"]

        LiquidacionesFactory["getVisualizar"].save({
            sessionId: CommonUtility.getSessionId()
        }, fila, function (data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                $state.go("liquidacionesVisualizar", {
                    data: data
                });
            }
            CommonUtility.closeWait();
        })
        }
    }

      $scope.doCierre = function (selected) {
            $scope.codigoTransaccionSeleccionada=selected.habtip+selected.habemp+selected.habsec+selected.habpro
            var value = obtenerUrlPorNombre("Cierre")
                  if(value != null){
                      $scope.doActionBotonera("Cierre");
                   }else{
                   CommonUtility.showWait()

            var fila = new Object()
            fila["cursorX"] = selected["cursorX"]
            fila["cursorY"] = selected["cursorY"]

            LiquidacionesFactory["getCierre"].save({
                sessionId: CommonUtility.getSessionId()
            }, fila, function (data) {
                if ($scope.hasError(data) == true) {
                    CommonUtility.showErrorMessage(data.error)
                } else {
                    $state.go("liquidacionesCierre", {
                        data: data
                    });
                }
                CommonUtility.closeWait();
            })
            }
        }

    $scope.showConfirmReValorizar = function (selected) {
        LiquidacionesFactory['chequearValorizar'].query({
            sessionId: CommonUtility.getSessionId()
        }, function(data){
            if(data.response.values.valorizacionEnCurso){
                $('#alertModal').modal({ show: true });
            } else {
                $scope.liquidacionSelected = selected;
                $('#confirmModal').modal({ show: true });
            }
        });
    }

    $scope.doValorizar = function (selected, estado) {
         $scope.codigoTransaccionSeleccionada=selected.habtip+selected.habemp+selected.habsec+selected.habpro
    var value = obtenerUrlPorNombre("Valorizar")
            if(value != null){
                $scope.doActionBotonera("Valorizar");
             }else{

        LiquidacionesFactory['chequearValorizar'].query({
            sessionId: CommonUtility.getSessionId()
        }, function(data){
            if(data.response.values.valorizacionEnCurso){
                $('#confirmModal').modal('hide');
                $('#alertModal').modal({ show: true });
            } else {
                CommonUtility.showWait()
                var fila = new Object()
                fila["cursorX"] = selected["cursorX"]
                fila["cursorY"] = selected["cursorY"]

                if (estado.trim() == "*VALORIZADA" || estado.trim() == "Valorizada") {
                    LiquidacionesFactory["reValorizar"].save({
                        sessionId: CommonUtility.getSessionId()
                    }, fila, function (data) {
                        if ($scope.hasError(data) == true) {
                            CommonUtility.showErrorMessage(data.error)
                        } else {
                            setTimeout(function () {
                                CommonUtility.showSuccessMessage("La liquidación se ha revalorizado correctamente");
                            }, 5);

                            $state.go("liquidaciones", {
                                data: data
                            });
                        }
                        CommonUtility.closeWait();
                    })

                } else {
                    LiquidacionesFactory["getValorizar"].save({
                        sessionId: CommonUtility.getSessionId()
                    }, fila, function (data) {
                        if ($scope.hasError(data) == true) {
                            CommonUtility.showErrorMessage(data.error)
                        } else {
                            $state.go("liquidacionesValorizar", {
                                data: data
                            });
                        }
                        CommonUtility.closeWait();

                    })
                }
            }
        });
}
    }

    $scope.doConsulta = function (selected) {
    $scope.codigoTransaccionSeleccionada=selected.habtip+selected.habemp+selected.habsec+selected.habpro

    var value = obtenerUrlPorNombre("Consulta")
    if(value != null){
         $scope.doActionBotonera("Consulta");
      }else{
        CommonUtility.showWait()

        var fila = new Object()
        fila["cursorX"] = selected["cursorX"]
        fila["cursorY"] = selected["cursorY"]

        LiquidacionesFactory["getConsulta"].save({
            sessionId: CommonUtility.getSessionId()
        }, fila, function (data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                //arreglo para cuando el listado viene vacio
                if (data.response.values.list.length == 0 || data.response.values.columnas.length > 2) {
                    data.response.values.columnas = ["Legajo", "Apel y Nom"];
                    data.response.values.list = [];
                }

                $state.go("liquidacionesConsulta", {
                    data: data
                });
            }
            CommonUtility.closeWait();
        })}
    }
   $scope.puedeEditar = function (estado) {
        var puedeEditar = true;
        if (estado && estado.trim() == "C") {
            puedeEditar = false;
        }
        return puedeEditar;
    }

    $scope.puedeCerrar = function (estado) {
        var puedeCerrar = true;
        if (estado && (estado.trim() == "C" || estado.trim() == "A")) {
            puedeCerrar = false;
        }
        return puedeCerrar;
    }

  $scope.puedeValorizar = function (estado) {
      var puedeValorizar = true;

      if (estado && (estado.trim() == "C")) {
          puedeValorizar = false;
      }

      return puedeValorizar;
  };

    $scope.puedeReValorizar = function (estado) {
        var puedeReValorizar = true;
        if (estado && (estado.trim() == "Cerrada" || estado.trim() == "Abierta")) {
            puedeReValorizar = false;
        }
        return puedeReValorizar;
    }

    $scope.puedeMovimientos = function (estado) {
        var puedeMovimientos = true;
        if (estado && estado.trim() == "C") {
            puedeMovimientos = false;
        }
        return puedeMovimientos;
    }

    $scope.puedeConsultar = function (estado) {
        var puedeConsultar = true;
        if (estado && estado.trim() == "A") {
            puedeConsultar = false;
        }
        return puedeConsultar;
    }

    $scope.puedeReliquidar = function (estado) {
        var puedeReliquidar = true;
        if (estado && (estado.trim() == "Cerrada" || estado.trim() == "Abierta")) {
            puedeReliquidar = false;
        }
        return puedeReliquidar;
    }

    $scope.hasError = function (data) {

        if (data["typeResponse"] == EnumKeys.getTypeResponseError()) {
            return true
        }
        if (data["typeResponse"] == EnumKeys.getTypeResponseSesionError()) {
            return true
        }
    }
    $scope.cambiarTipo = function (tipo) {
     $scope.tipo = tipo;
     buscarLiquidaciones();
    }

    $scope.cambiarTipoOld = function (tipo) {
        CommonUtility.showWait()
        $scope.liquidacionSelected = null;
        $scope.tipo = tipo;
        CommonUtility.setLiquidacionTipo($scope.tipo);

        //cuando se estan visualizando normales - cerradas y cambia el tipo a especiales, no mantiene el estado cerradas, devuelve abiertas
        if ($scope.estado == 'cerrada') {
            $scope.estado = 'abierta';
        }

        LiquidacionesFactory["cambiarTipo"].query({
            sessionId: CommonUtility.getSessionId()
        }, function (data) {
            if ($scope.hasError(data)) {
                //CommonUtility.showErrorMessage("No se encuentran liquidaciones del tipo " + $scope.tipo);
                const changeTipo = ($scope.tipo == 'especiales') ? 'normales' : 'especiales';
                $scope.cambiarTipo(changeTipo);
            } else {
                for (let i = 0; i < data["response"]["values"]["list"].length; i++) { //depende el tipo, la descripcion viene en distinta posicion
                    data["response"]["values"]["list"][i][3] = ($scope.estado == 'cerrada' || $scope.tipo == 'especiales') ? data["response"]["values"]["list"][i][2] : data["response"]["values"]["list"][i][3];
                }
                $scope.createModel(data);
            }
            CommonUtility.closeWait();
        })
    }
     $scope.cambiarEstado = function (estado) {
           $scope.estado = estado;
           buscarLiquidaciones();
        }
    $scope.cambiarEstadoOld = function (estado) {
        CommonUtility.showWait()
        $scope.liquidacionSelected = null;
        $scope.estado = estado;
        CommonUtility.setLiquidacionEstado($scope.estado);
        LiquidacionesFactory["cambiarEstado"].query({
            sessionId: CommonUtility.getSessionId()
        }, function (data) {
            if ($scope.hasError(data)) {
                //CommonUtility.showErrorMessage("No se encuentran liquidaciones con estado " + $scope.estado);
                const changeEstado = ($scope.estado == 'cerrada') ? 'abierta' : 'cerrada';
                $scope.cambiarEstado(changeEstado);
            } else {
                for (let i = 0; i < data["response"]["values"]["list"].length; i++) { //depende el tipo, la descripcion viene en distinta posicion
                    data["response"]["values"]["list"][i][3] = ($scope.estado == 'cerrada' || $scope.tipo == 'especiales') ? data["response"]["values"]["list"][i][2] : data["response"]["values"]["list"][i][3];
                }
                $scope.createModel(data);
            }

            CommonUtility.closeWait();
        })
    }


    $scope.verInfoAdicional = function (selected) {
        CommonUtility.showWait()
        //Guarda el elemento seleccionado de la lista
        var fila = new Object()

        fila["cursorX"] = selected["cursorX"]
        fila["cursorY"] = selected["cursorY"]

        LiquidacionesFactory["getInfoAdicional"].save({
            sessionId: CommonUtility.getSessionId()
        }, fila, function (data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                $state.go("liquidacionInfo", {
                    data: data
                });
            }
            CommonUtility.closeWait();
        })

    }

    /* WORKFLOW */
    $scope.tipoTareas = null;
    $scope.equipoTarea = [];

    $scope.showWorkflow = function (liquidacion) {
        /* $state.go("liquidacionWorkflow", {
            data: liquidacion
        }); */
        /*$scope.liquidacion = {
            tipo: $scope.tipo),
            codigo: liquidacion[7]["text"],
            estado: liquidacion["estado"]
        }*/
        $scope.liquidacion = {
            tipo: parseTipo(liquidacion['habtip']),
            codigo: liquidacion.habtip+liquidacion.habemp+liquidacion.habsec+liquidacion.habpro,
            estado: liquidacion['habest']
        }
        $scope.getTiposLiquidacion();
        $scope.getWorkflowLiquidacion();
        //CommonUtility.setLiquidacionEmpresa($scope.empresaSeleccionada);

        $('#workflowModal').modal({
            backdrop: 'static',
            keyboard: false,
            show: true
        });
    }

    function parseTipoOLD(key) {
        return (key.trim() == "*NOR") ? "NORMAL" : "ESPECIAL";
    }

    function parseTipo(key) {
            return (key.trim() == "N") ? "NORMAL" : "ESPECIAL";
      }

    function parseFechaEvento() {
        $scope.workflow.forEach(element => {
            if (element.fechaEvento) {
                element.fecha = new Date(element.fechaEvento);
            }
        });
    }

    function parseUrlTareas() {
        $scope.workflow.forEach(element => {
            if (element.liquidacionTarea.url != null && element.liquidacionTarea.url != '') {
                const caracterSeparacion = window.btoa("*0000*");
                const fecha = new Date();
                const horario = fecha.getHours() + ":" + fecha.getMinutes();
                const horarioEncriptado = window.btoa(horario);

                element.liquidacionTarea.url = element.liquidacionTarea.url + "?key=" + CommonUtility.getUserLoggedEncrypted() + caracterSeparacion + CommonUtility.getPassLogged() + caracterSeparacion + horarioEncriptado + caracterSeparacion + element.codigo;
            }
        });
    }

    function seleccionarTipo() {
        $scope.tipoTareas = $scope.workflow[0].liquidacionTarea.liquidacionTipo.id;
    }

    $scope.getTiposLiquidacion = function () {
        CommonUtility.showWait()
        LiquidacionesWorkflowFactory["getTipos"].query({
            sessionId: CommonUtility.getSessionId(),
            tipo: $scope.liquidacion["tipo"]
        }, function (data) {
            $scope.tiposLiquidacion = data.response.tipos;
            CommonUtility.closeWait();
        });
    }

    $scope.getWorkflowLiquidacion = function (tipo) {
        CommonUtility.showWait()
        LiquidacionesWorkflowFactory["getWorkflow"].query({
            sessionId: CommonUtility.getSessionId(),
            codLiquidacion: $scope.liquidacion["codigo"],
        }, function (data) {
            $scope.workflow = data.response.workflow;
            parseFechaEvento();
            parseUrlTareas();
            if ($scope.workflow.length > 0) {
                seleccionarTipo();
            }
            CommonUtility.closeWait();
        });
    }

    $scope.eliminarProgreso = function () {
        CommonUtility.showWait()
        LiquidacionesWorkflowFactory["deleteWorkflow"].save({
            sessionId: CommonUtility.getSessionId(),
            codLiquidacion: $scope.liquidacion["codigo"]
        }, function (data) {
            $scope.tipoTareas = null;
            $scope.getWorkflowLiquidacion();
            CommonUtility.closeWait();
        });
    }


 $scope.closeWorkflow = function () {
        $('#workflowModal').modal('hide');
       /* CommonUtility.showWait()
        LiquidacionesFactory["volverPrincipal"].save({
            sessionId: CommonUtility.getSessionId()
        }, function (data) {
            $state.go("liquidaciones", {
                data: data
            });
            CommonUtility.closeWait();
        });*/
        buscarLiquidaciones()
    };


    $scope.changeTipo = function (tipo) {
        if ($scope.workflow.length > 0) {
            $('#confirmChange').modal('show');
        } else {
            $scope.insertWorkflow(tipo);
        }
    }

    $scope.confirmarCambioTipo = function () {
        CommonUtility.showWait()
        LiquidacionesWorkflowFactory["deleteWorkflow"].save({
            sessionId: CommonUtility.getSessionId(),
            codLiquidacion: $scope.liquidacion["codigo"]
        }, function (data) {
            LiquidacionesWorkflowFactory["insertWorkflow"].save({
                sessionId: CommonUtility.getSessionId(),
                codLiquidacion: $scope.liquidacion["codigo"],
                tipo: $scope.tipoTareas,
                usuario: CommonUtility.getUserLogged()
            }, function (data) {
                $scope.getWorkflowLiquidacion($scope.tipoTareas)
                CommonUtility.closeWait();
            });
        });
    }

    $scope.insertWorkflow = function (tipo) {
        CommonUtility.showWait()
        LiquidacionesWorkflowFactory["insertWorkflow"].save({
            sessionId: CommonUtility.getSessionId(),
            codLiquidacion: $scope.liquidacion["codigo"],
            tipo: tipo,
            usuario: CommonUtility.getUserLogged()
        }, function (data) {
            $scope.getWorkflowLiquidacion(tipo)
            CommonUtility.closeWait();
        });
    }

    $scope.changeTarea = function (tarea) {
        $scope.tareaSelected = tarea;
        if (tarea.checked) {
            tarea.estado = "C";
            $scope.confirmarChangeTarea();
        } else {
            tarea.estado = null;
            $('#confirmChangeTarea').modal('show');
        }
    }

    $scope.confirmarChangeTarea = function () {
        const work = angular.copy($scope.tareaSelected);
        work.usuario = CommonUtility.getUserLogged();
        work.fechaActualizacion = new Date().getTime();
        delete work.checked;
        delete work.fecha;

        CommonUtility.showWait()
        LiquidacionesWorkflowFactory["updateTarea"].save({
            sessionId: CommonUtility.getSessionId()
        }, work, function (data) {
            $scope.getWorkflowLiquidacion($scope.tipoTareas)
            CommonUtility.closeWait();
        });
    }

    $scope.cancelarChangeTarea = function () {
        //El confirmar solo se muestra cuando destilda una completada, por lo tanto si cancela la mantengo = "C"
        $scope.tareaSelected.estado = "C";
    }

    $scope.addCheck = function () {
        for (let i = 0; i < $scope.workflow.length; i++) {
            $scope.workflow[i].checked = ($scope.workflow[i].estado == 'C') ? true : false;
        }
    }

    $scope.isLiquidacionCerrada = function () {
        let cerrada = true;
        if ($scope.workflow && $scope.workflow.length > 0) {
            for (let i = 0; i < $scope.workflow.length; i++) {
                if ($scope.workflow[i].liquidacionTarea.liquidacionTipo.id == $scope.tipoTareas &&
                    $scope.workflow[i].estado == null) {
                    cerrada = false;
                    break;
                }
            }
        } else {
            cerrada = false;
        }
        return cerrada;
    }
    $scope.actualizarPaginado = function () {
        var inicio = ($scope.paginaActual - 1) * $scope.pageSize;
        var fin = inicio + $scope.pageSize;

        $scope.liquidacionesPaginadas = $scope.liquidaciones.slice(inicio, fin);
    };

    $scope.totalPaginas = function () {
        if (!$scope.liquidaciones || $scope.liquidaciones.length === 0) {
            return 1;
        }
        return Math.ceil($scope.liquidaciones.length / $scope.pageSize);
    };
    $scope.prevPagina = function () {
        if ($scope.paginaActual > 1) {
            $scope.paginaActual--;
            $scope.actualizarPaginado();
        }
    };

    $scope.nextPagina = function () {
        if ($scope.paginaActual < $scope.totalPaginas()) {
            $scope.paginaActual++;
            $scope.actualizarPaginado();
        }
    };
    $scope.insertEvento = function (tarea) {
        CommonUtility.showWait();
        //Evento
        const fechaDesde = tarea.fecha.setHours(0, 0, 0, 0);
        const fechaHasta = tarea.fecha.setHours(0, 0, 0, 0);

        const evento = {
            titulo: "Liquidaciones",
            descripcion: tarea.liquidacionTarea.descripcion + " (" + tarea.codigo + ")",
            fechaHoraDesdeAlta: fechaDesde,
            fechaHoraHastaAlta: fechaHasta,
            importancia: 2,
            idUsuario: CommonUtility.getUserId(),
            diaCompleto: "S"
        }

        //Tarea
        const tareaEvento = {
            fechaFormateada: tarea.fecha.getTime(),
            titulo: "Liquidaciones",
            descripcion: tarea.liquidacionTarea.descripcion + " (" + tarea.codigo + ")",
            importancia: 2,
            estado: "A",
            usuarioId: CommonUtility.getUserId(),
            categoriaId: 3
        }

        const work = angular.copy(tarea);
        work.usuario = CommonUtility.getUserLogged();
        work.fechaActualizacion = new Date().getTime();
        delete work.checked;
        delete work.fecha;

        const data = {
            work: work,
            evento: evento,
            tarea: tareaEvento
        }

        LiquidacionesWorkflowFactory["insertEvento"].save({
            sessionId: CommonUtility.getSessionId()
        }, data, function (data) {
            $scope.getWorkflowLiquidacion($scope.tipoTareas)
            CommonUtility.closeWait();
        });
    }

    $scope.showEquipo = function (tarea) {
        const work = angular.copy(tarea);
        //work.usuario = CommonUtility.getUserLogged();
        delete work.checked;
        delete work.fecha;

        CommonUtility.showWait()
        LiquidacionesWorkflowFactory["getEquipo"].save({
            sessionId: CommonUtility.getSessionId()
        }, work, function (data) {
            $scope.equipoTarea = data.response.equipo;
            $scope.tareaSelected = tarea;
            CommonUtility.closeWait();
        });
    }

    $scope.confirmarEquipo = function () {
        CommonUtility.showWait()
        for (let i = 0; i < $scope.equipoTarea.length; i++) {
            const idEvento = ($scope.equipoTarea[i].evento) ? $scope.equipoTarea[i].evento.id : null;
            const idTarea = ($scope.equipoTarea[i].tarea) ? $scope.equipoTarea[i].tarea.id : null;
            $scope.equipoTarea[i].evento = {
                id: idEvento,
                titulo: "Liquidaciones",
                descripcion: $scope.tareaSelected.liquidacionTarea.descripcion + " (" + $scope.tareaSelected.codigo + ")",
                fechaHoraDesdeAlta: $scope.tareaSelected.fecha.setHours(0, 0, 0, 0),
                fechaHoraHastaAlta: $scope.tareaSelected.fecha.setHours(0, 0, 0, 0),
                importancia: 2,
                idUsuario: CommonUtility.getUserId(),
                diaCompleto: "S"
            }

            $scope.equipoTarea[i].tarea = {
                id: idTarea,
                fechaFormateada: $scope.tareaSelected.fecha.getTime(),
                titulo: "Liquidaciones",
                descripcion: $scope.tareaSelected.liquidacionTarea.descripcion + " (" + $scope.tareaSelected.codigo + ")",
                importancia: 2,
                estado: "A",
                usuarioId: CommonUtility.getUserId(),
                categoriaId: 3
            }
        }
        LiquidacionesWorkflowFactory["confirmarEquipo"].save({
            sessionId: CommonUtility.getSessionId()
        }, $scope.equipoTarea, function (data) {
            $scope.getWorkflowLiquidacion();
            $scope.backToWorkflow();
            CommonUtility.closeWait();
        });
    }

    $scope.backToWorkflow = function () {
        $scope.equipoTarea = [];
        $scope.tareaSelected = null;
    }
    /* END WORKFLOW */

    $scope.initLiquidaciones()

});
