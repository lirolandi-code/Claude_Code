'use strict';

angular.module('Edit.Conceptos', []).controller('conceptosEditCtrl', function($scope, $state, $stateParams, $timeout, $controller, ConceptosConceptosMapper, ConceptosFactory, TablasFactory, CommonUtility, LookUpUtility, EnumKeys) {
    $controller('listadoAbstractCtrl', {
        $scope: $scope
    });

    $scope.lookUp = LookUpUtility;
    $scope.opcionesCalculoTemplate = "views/pages/common/dialogs/opcionesCalculo.html";
    $scope.infoOperadoresTemplate = "views/pages/common/dialogs/infoOpCalculo.html";

    $scope.tabActiva = "DEF"; //tab default
    $scope.newConcepto = false;
    $scope.tipo = (CommonUtility.getTipoTrabajoConceptos() != null) ? CommonUtility.getTipoTrabajoConceptos() : 'concepto';
    $scope.soloVisualiza = false; //variable para determinar si solo visualiza


    /* TAB DEFINICION */
    $scope.aguinaldo = false;
    $scope.ganancias = false;
    $scope.arrayRetroactivos = new Array();
    for (var i = 0; i <= 24; i++) {
        var num = i;
        if (num < 10) {
            num = "0" + num;
        }
        $scope.arrayRetroactivos.push(num);
    }
    $scope.tiposConcepto = [
        { id: 0, text: "Haberes con Aporte", value: "*HCA" },
        { id: 1, text: "Haberes sin Aporte", value: "*HSA" },
        { id: 2, text: "Asignaciones Familiares", value: "*ASG" },
        { id: 3, text: "Retenciones", value: "*RET" },
        { id: 4, text: "Deducciones", value: "*DED" },
        { id: 5, text: "Aportes Patronales", value: "*APP" },
        { id: 6, text: "Otros", value: "*OTS" }
    ];

    $scope.asignaciones = [
        { id: 0, text: "Asignación Variable", value: "*VAR" },
        { id: 1, text: "Asignación Fija", value: "*FIJ" },
        { id: 2, text: "Asignación Automática", value: "*AUT" }
    ];

    $scope.permanencias = [
        { id: 0, text: "Mensual", value: "*MES" },
        { id: 1, text: "Anual", value: "*AÑO" },
        { id: 2, text: "Fijo", value: "*FIJ" },
        { id: 3, text: "Semestral", value: "*SEM" },
        { id: 4, text: "Quincenal", value: "*QUI" }
    ];

    $scope.modosImpresion = [
        { id: 0, text: "Solo importe", value: "*IMP" },
        { id: 1, text: "Unidades e importe", value: "*AMB" },
        { id: 2, text: "Sin unidades e importes", value: "*NO" }
    ];
    /* FIN TAB DEFINICION */

    /* TAB CALCULO */
    $scope.selected = ""; //objeto seleccionado para modal operadores
    $scope.trabajaConOperadoresCalculo = false; //variable para determinar si visualiza el listado de operadores de calculo (luego del modal)
    $scope.opcionOperadoresCalculo = ""; //opcion seleccionada del modal
    $scope.opcionGrupoValores = false; //opcion que marca si esta en la siguiente pantalla luego que eligio grupo valores
    $scope.modal.showModalInfoOperador = false;
    $scope.dataInfoOperador = new Object();
    $scope.creaOperador = false; //booleano para indicar si se esta creando un operador de calculo
    $scope.mostrarFormCreaOperador = false; //variable para determinar si visualiza el form de creacion de operadores de calculo (luego del modal)
    $scope.lookupFormCreaOperador = false; //variable para indicar que se esta mostrando un lookup de la pantalla form crea operador (se usa en los doBack)
    $scope.trabajaConListCodTabla = false;
    $scope.trabajaConConstantes = false;

    $scope.operadores = [
        { id: 1, value: "+", text: "+" },
        { id: 2, value: "-", text: "-" },
        { id: 3, value: "X", text: "X" },
        { id: 4, value: "/", text: "/" },
        { id: 5, value: "*=", text: "=" },
        { id: 6, value: "*N=", text: "<>" },
        { id: 7, value: "*>=", text: ">=" },
        { id: 8, value: "*<=", text: "<=" },
        { id: 9, value: "*<", text: "<" },
        { id: 10, value: "*>", text: ">" },
        { id: 11, value: "*NO", text: "NO" },
        { id: 12, value: "*FIN", text: "FIN" }
    ];
    /* FIN TAB CALCULO */

    /* TAB AUTOMATICA */
    $scope.condiciones = [
        { id: 0, value: "*=", text: "=" },
        { id: 1, value: "*>", text: ">" },
        { id: 2, value: "*<", text: "<" },
        { id: 3, value: "*N=", text: "<>" },
        { id: 4, value: "*>=", text: ">=" },
        { id: 5, value: "*<=", text: "<=" }
        // { id: 6, value: "<>", text: "<>" }
    ];
    /* FIN TAB AUTOMATICA */

    /* TAB ATRIBUTOS */
    // Se crea esta variable porque cuando se quiere acceder a atributos desde un concepto con evaluacion automatica, 
    // primero dirige al tab de evaluacion automatica y luego al de atributos.
    $scope.atributosAutomatica = false;
    $scope.trabajaConOpcionesTransferir = false; //variable para determinar si visualiza el listado de opciones para el campo transferir
    $scope.opcionEstructuras = false; //variable para determinar que elijio la opcion estructuras de las opciones para transferir.

    $scope.operaciones = [
        { id: 0, value: "+", text: "+" },
        { id: 1, value: "-", text: "-" },
        { id: 2, value: "=", text: "=" }
    ];

    $scope.opInfEspeciales = [
        { id: 0, value: "*NO", text: "No" },
        { id: 1, value: "*A", text: "Concepto" }
    ];

    $scope.opObraSocial = [
        { id: 0, value: "*SI", text: "Si" },
        { id: 1, value: "*NO", text: "No" }
    ];
    /* FIN TAB ATRIBUTOS */

    //$scope.mostrarMensajeOperacionExitosa = false;


    $scope.initConceptosEdit = function() {
        $scope.soloVisualiza = $stateParams.data.soloVisualiza;
        if ($scope.tipo == 'auxiliar') {
            if ($stateParams.data.vuelveAbmTablas) {
                $scope.vuelveAbmTablas($stateParams.data);
            } else {
                modelCopy = ConceptosConceptosMapper.getModelAltaAux($stateParams.data.response.values.list);
                $scope.model = angular.copy(modelCopy);
            }
        } else {
            if ($stateParams.data.vuelveAbmTablas) {
                $scope.vuelveAbmTablas($stateParams.data);
            } else {
                var modelCopy = ConceptosConceptosMapper.getModelAlta($stateParams.data.response.values.list);
                $scope.model = angular.copy(modelCopy);
            }
        }
    }

    $scope.vuelveAbmTablas = function(data) {
        $scope.model = ConceptosConceptosMapper.getModelListCodTabla(data.response.values);
        $scope.tabActiva = 'CAL';
        $scope.mostrarFormCreaOperador = false;
        $scope.trabajaConListCodTabla = true;
        $scope.lookupFormCreaOperador = true;
    }

    function crearModelTab(tab, data) {
        var modelCopy = "";

        switch (tab) {
            case "DEF":
                if ($scope.tipo == 'auxiliar') {
                    modelCopy = ConceptosConceptosMapper.getModelAltaAux(data.response.values.list);
                } else {
                    modelCopy = ConceptosConceptosMapper.getModelAlta(data.response.values.list);
                }
                $scope.model = angular.copy(modelCopy);
                break;
            case "AUT":
                modelCopy = ConceptosConceptosMapper.getModelAutomatica(data.response.values.list);
                $scope.model = angular.copy(modelCopy);
                break;
            case "CAL":
                modelCopy = ConceptosConceptosMapper.getModelCalculo(data.response.values);
                $scope.model = angular.copy(modelCopy);
                break;
            case "ATR":
                modelCopy = ConceptosConceptosMapper.getModelAtributos(data.response.values.list);
                $scope.model = angular.copy(modelCopy);
                break;
        }

        $scope.tabActiva = tab;
    }

    $scope.doBackToList = function() {
        CommonUtility.showWait()
        ConceptosFactory["backToList"].query({
            sessionId: CommonUtility.getSessionId()
        }, 'LIST', function(data) {
            $state.go("conceptos", {
                data: data
            });
            CommonUtility.closeWait();
        })
    }

    $scope.doBackPantallaError = function(lookup) {
        CommonUtility.showWait()
        ConceptosFactory["backToList"].query({
            sessionId: CommonUtility.getSessionId()
        }, lookup, function(data) {

            CommonUtility.closeWait();
        })
    }

    // tab: a donde se quiere volver
    $scope.doBack = function(tab) {

        if ($scope.opcionEstructuras) {
            tab = "MODAL_ESTRUCTURAS"; //indica al backend como volver a 'MODAL_OPC_TRANSFERIR'
        }

        if ($scope.lookupFormCreaOperador) {
            tab += "_CREA_OPERADOR"; //indica si esta creando un operador como volver a 'FORM_CREA_OPERADOR'
        }

        var goTab = tab;

        if (tab == 'MODAL_OPC_TRANSFERIR' && $scope.tabActiva == 'AUT') {
            goTab = 'AUT';
        }

        CommonUtility.showWait()
        ConceptosFactory["backToList"].query({
            sessionId: CommonUtility.getSessionId()
        }, goTab, function(data) {
            CommonUtility.closeWait();
            if (tab == 'MODAL_OPC_CALCULO') {
                tab = 'CAL';
                $scope.trabajaConOperadoresCalculo = false;
                $scope.mostrarFormCreaOperador = false;
                $scope.opcionGrupoValores = false;
                crearModelTab(tab, data);

            } else if (tab == 'MODAL_OPC_TRANSFERIR' || tab == 'MODAL_ESTRUCTURAS' || tab == 'MODAL_OPC_TRANSFERIR_CREA_OPERADOR' || tab == 'MODAL_ESTRUCTURAS_CREA_OPERADOR') {
                if ($scope.lookupFormCreaOperador) {
                    $scope.model = ConceptosConceptosMapper.getModelCreaOperadorCalculo(data.response.values.list);
                    $scope.model.operador = data.response.values.datos[0];
                    $scope.model.tipo = data.response.values.datos[1];
                    $scope.lookupFormCreaOperador = false;
                    $scope.opcionGrupoValores = false;
                    $scope.trabajaConOpcionesTransferir = false;
                    $scope.trabajaConListCodTabla = false;
                    $scope.trabajaConConstantes = false;
                    $scope.mostrarFormCreaOperador = true;
                } else {
                    $scope.trabajaConOpcionesTransferir = false;
                    //tab = 'ATR'
                    crearModelTab($scope.tabActiva, data);
                }
                $scope.opcionEstructuras = false;

            } else { //DEF
                $scope.atributosAutomatica = false;
                crearModelTab(tab, data);
            }
        })
    }

    $scope.doAtributos = function() {
        if ($scope.tabActiva == 'DEF') {
            CommonUtility.showWait()

            var modelCopy = angular.copy($scope.model);
            var fields = ConceptosConceptosMapper.getFormAlta(modelCopy, $scope.tipo);

            if (modelCopy.asignacion != undefined) {
                if (modelCopy.asignacion.text == "*AUT") {
                    $scope.atributosAutomatica = true; //al ser automatica debo redirigir primero a tab AUT
                }
            }

            if ($scope.atributosAutomatica) {
                ConceptosFactory["atributosAutomatica"].query({
                    sessionId: CommonUtility.getSessionId()
                }, fields, function(data) {
                    if ($scope.hasError(data) == true) {
                        CommonUtility.showErrorMessage(data.error);
                        $scope.model = angular.copy(modelCopy);
                    } else {
                        $scope.tabActiva = "AUT";
                        crearModelTab("AUT", data);
                    }
                    CommonUtility.closeWait();
                });
            } else {
                ConceptosFactory["atributos"].query({
                    sessionId: CommonUtility.getSessionId()
                }, fields, function(data) {
                    if ($scope.hasError(data) == true) {
                        CommonUtility.showErrorMessage(data.error);
                        $scope.model = angular.copy(modelCopy);
                    } else {
                        $scope.tabActiva = "ATR";
                        crearModelTab("ATR", data);
                    }
                    CommonUtility.closeWait();
                });
            }
        }
    }

    $scope.doSiguiente = function() {
        CommonUtility.showWait()

        var modelCopy = angular.copy($scope.model);

        $scope.tabAnterior = angular.copy($scope.tabActiva);

        if ($scope.atributosAutomatica) {
            $scope.tabActiva = "ATR";
        } else {
            if (modelCopy.asignacion != undefined) {
                if (modelCopy.asignacion.text == "*AUT") {
                    $scope.tabActiva = "AUT";
                } else {
                    $scope.tabActiva = "CAL";
                }
            } else {
                $scope.tabActiva = "CAL";
            }
        }

        var concepto = new Object();
        concepto.tab = $scope.tabActiva;
        concepto.fields = "";

        switch ($scope.tabAnterior) {
            case "AUT":
                concepto.fields = ConceptosConceptosMapper.getFormAutomatica($scope.model);
                break;
            case "DEF":
                concepto.fields = ConceptosConceptosMapper.getFormAlta($scope.model, $scope.tipo);
                break;
            case "ATR":
                concepto.fields = ConceptosConceptosMapper.getFormAtributos($scope.model);
                break;
        }

        ConceptosFactory["siguiente"].query({
            sessionId: CommonUtility.getSessionId()
        }, concepto, function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error);
                $scope.model = angular.copy(modelCopy);
                $scope.tabActiva = $scope.tabAnterior;
                //$scope.doBackToList();
            } else {
                if ($scope.atributosAutomatica == true) {
                    $scope.atributosAutomatica = false;
                    crearModelTab('ATR', data);
                } else {
                    crearModelTab($scope.tabActiva, data);
                }
            }
            CommonUtility.closeWait();
        });
    }

    $scope.onchangeCheck = function(modelValue) {
        if ($scope[modelValue]) {
            $scope.model[modelValue].text = "*SI";
        } else {
            $scope.model[modelValue].text = "*NO";
        }
    }
    $scope.insertarFila = function(index) {
        var element = $scope.model.filas[11]; //Agarro el ultimo elemento para tener una fila de modelo y le blanqueo los textos
        if (element[1]["text"].trim().length > 0 || element[2]["text"].trim().length > 0 || element[3]["text"].trim().length > 0) {
            CommonUtility.showWarningMessage("No se puede agregar filas ya que la última tiene valores");
        } else {
            var fromY = $scope.model.filas[0][1]["cursorY"]; //Recupero el elemento Y para ir seteando desde ese y en adelante
            $scope.model.filas.splice(11, 1); //Borro el ultimo elemento del array
            $scope.model.filas.splice(index, 0, element); //Meto el nuevo elemento en el lugar deseado (arriba del seleccionado)
            for (var fila of $scope.model.filas) { //Por ultimo acomodo el cursorY de cada fila teniendo en cuenta fromY (primera fila)
                fila[1]["cursorY"] = fromY;
                fila[2]["cursorY"] = fromY;
                fila[3]["cursorY"] = fromY;
                fromY++
            }
        }
    }
    $scope.showIconoEliminarEInsertar = function(index) {
        var elementFromIndex = $scope.model.filas[index];
        if (elementFromIndex[1]["text"] == "" && elementFromIndex[2]["text"] == "" && elementFromIndex[3]["text"] == "") {
            return false;
        }
        return true;
    }
    $scope.eliminarFila = function(index) {
        //Agarro el primer elemento de la fila para tener el primer cursor Y
        var fromY = $scope.model.filas[0][1]["cursorY"]
            //Agarro el elemento a borrar
        var elementFromIndex = $scope.model.filas[index];

        $scope.model.filas.splice(index, 1); //Lo borro del array
        //El elemento que borre,lo meto en la ultima fila y le borro los datos
        elementFromIndex[1]["text"] = "";
        elementFromIndex[2]["text"] = "";
        elementFromIndex[3]["text"] = "";
        $scope.model.filas.splice(11, 0, elementFromIndex);
        //Reacomodo los CursorY de cada fila
        for (var fila of $scope.model.filas) {
            fila[1]["cursorY"] = fromY
            fila[2]["cursorY"] = fromY
            fila[3]["cursorY"] = fromY
            fromY++
        }
    }
    $scope.borrarContenido = function(index) {
        $scope.model.filas[index][1]["text"] = ""
        $scope.model.filas[index][3]["text"] = ""
    }
    $scope.saveForm = function(selectedCreaOp) {

        CommonUtility.showWait()
        var fields = ConceptosConceptosMapper.getFormCalculo($scope.model);

        ConceptosFactory["actualizar"].save({
            sessionId: CommonUtility.getSessionId()
        }, fields, function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error);
                //$scope.doBackToList();
            } else {
                if (data.response.values.datos == undefined) { // datos[2] == 'CALCULO' sigue en pantalla CALCULO
                    $state.go("conceptos", {
                        data: data
                    });
                } else {
                    if (selectedCreaOp) {
                        CommonUtility.closeWait();
                        $scope.showInfoOperador(selectedCreaOp);
                    } else {
                        crearModelTab('CAL', data);
                    }
                }
            }
            CommonUtility.closeWait();
        });
    }
    $scope.validar = function(selectedCreaOp) {

        CommonUtility.showWait()
        var fields = ConceptosConceptosMapper.getFormCalculo($scope.model);

        ConceptosFactory["validar"].save({
            sessionId: CommonUtility.getSessionId()
        }, fields, function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error);
            }
            if (selectedCreaOp) {
                CommonUtility.closeWait();
                $scope.showInfoOperador(selectedCreaOp);
            } else {
                crearModelTab('CAL', data);
            }
            CommonUtility.closeWait();
        });
    }

    $scope.doOpcionesCalculo = function(opcion, creaOperador) {
        CommonUtility.showWait()

        $scope.opcionOperadoresCalculo = opcion;

        var opciones = new Object();
        opciones.opcion = opcion;


        if (creaOperador) {
            ConceptosFactory["getFormCreaOperador"].save({
                sessionId: CommonUtility.getSessionId()
            }, opciones, function(data) {
                if ($scope.hasError(data) == true) {
                    CommonUtility.showErrorMessage(data.error)
                } else {
                    if (opcion == "4") {
                        $scope.model = ConceptosConceptosMapper.getModelOperadoresCalculo(data.response.values.list, opcion);
                        $scope.model.tipoOperador = data.response.values.datos[0].text.trim();
                        $scope.trabajaConOperadoresCalculo = true;
                    } else {
                        $scope.model = ConceptosConceptosMapper.getModelCreaOperadorCalculo(data.response.values.list);
                        $scope.model.operador = data.response.values.datos[0];
                        $scope.model.tipo = data.response.values.datos[1];
                        $scope.mostrarFormCreaOperador = true;
                    }

                }

                CommonUtility.closeWait()

            })

        } else {
            opciones.selected = new Array();
            opciones.selected.push($scope.selected);
            opciones.fields = ConceptosConceptosMapper.getFormCalculo($scope.model);

            ConceptosFactory["opcionesCalculo"].save({
                sessionId: CommonUtility.getSessionId()
            }, opciones, function(data) {
                if ($scope.hasError(data) == true) {
                    CommonUtility.showErrorMessage(data.error)
                } else {
                    $scope.model = ConceptosConceptosMapper.getModelOperadoresCalculo(data.response.values.list, opcion);
                    $scope.model.tipoOperador = data.response.values.datos[0].text.trim();
                    $scope.trabajaConOperadoresCalculo = true;
                }

                CommonUtility.closeWait()

            })
        }

        $scope.modal.showModalOpcionesCalculo = false;
    }

    $scope.seleccionarOperadorCalculo = function(selected) {
        CommonUtility.showWait()

        selected.text = "1"; //valor para seleccionar un elemento de la lista

        if (selected.cursorX != 1) {
            selected.cursorX = 1;
        }

        var newArray = new Array();
        newArray.push(selected);

        ConceptosFactory["seleccionarOperadorCalculo"].save({
            sessionId: CommonUtility.getSessionId()
        }, newArray, function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                crearModelTab('CAL', data);
                $scope.tabActiva = 'CAL';
                $scope.trabajaConOperadoresCalculo = false;
            }

            CommonUtility.closeWait()
        })
    }

    $scope.seleccionarGrupoValores = function(grupoSelected) {
        CommonUtility.showWait()

        var selected = grupoSelected + 1; //valor seleccionado de la lista de grupos
        var opciones = new Object();
        opciones.opcion = selected.toString();
        opciones.fields = new Array();

        $scope.opcionGrupoValoresNro = opciones.opcion;

        if ($scope.opcionOperadoresCalculo == 4 && $scope.opcionGrupoValoresNro != 7) { //valores del sistema
            ConceptosFactory["seleccionarGrupoValoresOpValoresDelSistema"].save({
                sessionId: CommonUtility.getSessionId()
            }, opciones, function(data) {
                if ($scope.hasError(data) == true) {
                    CommonUtility.showErrorMessage(data.error)
                } else {
                    $scope.model = ConceptosConceptosMapper.getModelOperadoresCalculo(data.response.values.list, "grupoValoresOpValoresDelSistema");
                    $scope.model.tipoOperador = data.response.values.datos[0].text.trim();
                    $scope.opcionGrupoValores = true;
                }

                CommonUtility.closeWait()
            })
        } else {
            ConceptosFactory["seleccionarGrupoValores"].save({
                sessionId: CommonUtility.getSessionId()
            }, opciones, function(data) {
                if ($scope.hasError(data) == true) {
                    CommonUtility.showErrorMessage(data.error)
                } else {
                    $scope.model = ConceptosConceptosMapper.getModelOperadoresCalculo(data.response.values.list, "grupoValores");
                    $scope.model.tipoOperador = data.response.values.datos[0].text.trim();
                    $scope.opcionGrupoValores = true;
                }

                CommonUtility.closeWait()
            })
        }

    }

    $scope.prevOp7 = function() {
        CommonUtility.showWait()
        ConceptosFactory["conceptosPaginateGrupoValoresOp7"].query({
            sessionId: CommonUtility.getSessionId(),
            paginateType: "prev"
        }, function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                $scope.model = ConceptosConceptosMapper.getModelOperadoresCalculo(data.response.values.list, "grupoValores");
                $scope.model.tipoOperador = data.response.values.datos[0].text.trim();
                $scope.opcionGrupoValores = true;
            }

            CommonUtility.closeWait()
        })
    }

    $scope.nextOp7 = function() {
        CommonUtility.showWait()
        ConceptosFactory["conceptosPaginateGrupoValoresOp7"].query({
            sessionId: CommonUtility.getSessionId(),
            paginateType: "next"
        }, function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                $scope.model = ConceptosConceptosMapper.getModelOperadoresCalculo(data.response.values.list, "grupoValores");
                $scope.model.tipoOperador = data.response.values.datos[0].text.trim();
                $scope.opcionGrupoValores = true;
            }

            CommonUtility.closeWait()
        })
    }

    $scope.seleccionarOperadorGrupoValores = function(selected, opDisabled = false) {
        if (!opDisabled) {
            CommonUtility.showWait()

            var selected = selected + 1; //valor seleccionado de la lista de grupos
            var opciones = new Object();
            opciones.opcion = selected.toString();
            opciones.fields = new Array();

            ConceptosFactory["seleccionarOperadorGrupoValores"].save({
                sessionId: CommonUtility.getSessionId()
            }, opciones, function(data) {
                if ($scope.hasError(data) == true) {
                    CommonUtility.showErrorMessage(data.error)
                } else {
                    crearModelTab('CAL', data);
                    $scope.tabActiva = 'CAL';
                    $scope.trabajaConOperadoresCalculo = false;
                    $scope.opcionGrupoValores = false;
                }

                CommonUtility.closeWait()
            })
        }
    }

    $scope.showOpcionesTransferir = function(selected) {
        CommonUtility.showWait()

        var opciones = new Object();
        opciones.opcion = "";
        opciones.selected = new Array();
        opciones.selected.push(selected);

        var modelCopy = angular.copy($scope.model);

        if ($scope.tabActiva == 'CAL') {
            opciones.fields = ConceptosConceptosMapper.getListModelCreaOperadorCalculo($scope.model);
        } else if ($scope.tabActiva == 'ATR') {
            opciones.fields = ConceptosConceptosMapper.getFormAtributos($scope.model);
        } else if ($scope.tabActiva == 'AUT') {
            opciones.fields = ConceptosConceptosMapper.getFormAutomatica($scope.model);
        }

        ConceptosFactory["opcionesTransferir"].save({
            sessionId: CommonUtility.getSessionId()
        }, opciones, function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error);
                $scope.model = angular.copy(modelCopy);
            } else {
                $scope.model = ConceptosConceptosMapper.getModelOpcionesTransferir(data.response.values);
                $scope.trabajaConOpcionesTransferir = true;
                $scope.opcionEstructuras = false;
                $scope.mostrarFormCreaOperador = false;
            }

            CommonUtility.closeWait()
        })
    }

    $scope.search = function(fieldToSearch, event) {

        var searchArray = new Array();

        if (CommonUtility.isKeyPressedEnter(event)) {
            searchArray.push(fieldToSearch);
            CommonUtility.showWait()
            ConceptosFactory["conceptosSearch"].save({
                sessionId: CommonUtility.getSessionId()
            }, searchArray, function(data) {
                if ($scope.hasError(data) == true) {
                    CommonUtility.showErrorMessage(data.error)
                } else {
                    $scope.model = ConceptosConceptosMapper.getModelOpcionesTransferir(data.response.values);

                    //$scope.createModel(data)
                }

                CommonUtility.closeWait()
            })
        }
    }

    $scope.seleccionarOpcionTransferir = function(selected) {
        CommonUtility.showWait()

        var newArray = new Array();
        newArray.push(selected);

        var concepto = new Object();
        concepto.tab = $scope.tabActiva;
        concepto.fields = newArray;


        ConceptosFactory["seleccionarOpcionTransferir"].save({
            sessionId: CommonUtility.getSessionId()
        }, concepto, function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error);
                if ($scope.tabActiva == 'CAL') { //pantalla negra MOCHA (creando operador)
                    $scope.doBack('MODAL_ESTRUCTURAS');
                } else if ($scope.tabActiva == 'AUT') {
                    $scope.doBackPantallaError('MODAL_OPC_TRANSFERIR_ERROR');
                }
            } else {
                if (data.typeResponse == "fields") { //trabaja con Estructuras
                    $scope.opcionEstructuras = true;
                    $scope.model = ConceptosConceptosMapper.getModelOpcionesTransferir(data.response.values);
                } else {
                    if ($scope.tabActiva == 'ATR') {
                        crearModelTab('ATR', data);
                    } else if ($scope.tabActiva == 'AUT') {
                        crearModelTab('AUT', data);
                    } else if ($scope.tabActiva == 'CAL') {
                        $scope.model = ConceptosConceptosMapper.getModelCreaOperadorCalculo(data.response.values.list);
                        $scope.model.operador = data.response.values.datos[0];
                        $scope.model.tipo = data.response.values.datos[1];
                        $scope.mostrarFormCreaOperador = true;
                    }
                    $scope.opcionEstructuras = false;
                    $scope.lookupFormCreaOperador = false;
                    $scope.trabajaConOpcionesTransferir = false;
                }
            }

            CommonUtility.closeWait()
        })
    }

    $scope.showInfoOperador = function(selected) {
        CommonUtility.showWait()

        var opciones = new Object();
        opciones.opcion = "";
        opciones.selected = new Array();
        opciones.selected.push(selected);

        opciones.fields = ConceptosConceptosMapper.getFormCalculo($scope.model);

        ConceptosFactory["infoOpCalculo"].save({
            sessionId: CommonUtility.getSessionId()
        }, opciones, function(data) {
            if ($scope.hasError(data) == true) {
                if (data.error == "Function key not allowed.") {
                    CommonUtility.closeWait();
                    $scope.saveForm(selected)
                } else {
                    CommonUtility.showErrorMessage(data.error)
                }

            } else {
                if (data.typeResponse == "creaOperador") {
                    $scope.showOptionsOperador(selected, true);
                } else {
                    $scope.dataInfoOperador = data.response.values;
                    $scope.modal.showModalInfoOperador = true;
                }

            }

            CommonUtility.closeWait()

        })
    }

    $scope.doGuardarOperador = function() {
        CommonUtility.showWait()

        var fields = ConceptosConceptosMapper.getListModelCreaOperadorCalculo($scope.model);

        ConceptosFactory["guardarOperador"].save({
            sessionId: CommonUtility.getSessionId()
        }, fields, function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                $scope.mostrarFormCreaOperador = false;
                crearModelTab('CAL', data);
            }

            CommonUtility.closeWait()

        })
    }

    $scope.closeModalInfoOperador = function() {
        $scope.modal.showModalInfoOperador = false;
        $scope.doBack('CAL');
    }

    //lookup de Código de tabla (form crea operador calculo)
    $scope.mostrarLookupCodTabla = function(field) {
        CommonUtility.showWait();

        var selected = new Object();
        //reacomodo el cursor
        selected.cursorY = 10;
        selected.cursorX = 33;
        selected.text = "";

        var opciones = new Object();
        opciones.opcion = "";
        opciones.selected = new Array();
        opciones.selected.push(selected);
        opciones.fields = ConceptosConceptosMapper.getListModelCreaOperadorCalculo($scope.model);

        ConceptosFactory["showLookUpCodTabla"].save({
            sessionId: CommonUtility.getSessionId()
        }, opciones, function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                $scope.model = ConceptosConceptosMapper.getModelListCodTabla(data.response.values);
                $scope.mostrarFormCreaOperador = false;
                $scope.trabajaConListCodTabla = true;
                $scope.lookupFormCreaOperador = true;

            }

            CommonUtility.closeWait()

        })
    }

    $scope.mostrarLookUpConstantes = function(field) {
        CommonUtility.showWait();

        var selected = new Object();
        //reacomodo el cursor
        selected.cursorY = 16;
        selected.cursorX = 33;
        selected.text = "";

        var opciones = new Object();
        opciones.opcion = "";
        opciones.selected = new Array();
        opciones.selected.push(selected);
        opciones.fields = ConceptosConceptosMapper.getListModelCreaOperadorCalculo($scope.model);

        ConceptosFactory["showLookUpConstantes"].save({
            sessionId: CommonUtility.getSessionId()
        }, opciones, function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                $scope.model = ConceptosConceptosMapper.getModelConstantes(data.response.values);
                $scope.mostrarFormCreaOperador = false;
                $scope.trabajaConConstantes = true;
                $scope.lookupFormCreaOperador = true;

            }

            CommonUtility.closeWait()

        })
    }

    $scope.seleccionarTabla = function(selected) {
        CommonUtility.showWait()

        selected.text = "1"; //valor para seleccionar un elemento de la lista
        var newArray = new Array();
        newArray.push(selected);

        ConceptosFactory["seleccionarTabla"].save({
            sessionId: CommonUtility.getSessionId()
        }, newArray, function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                $scope.model = ConceptosConceptosMapper.getModelCreaOperadorCalculo(data.response.values.list);
                $scope.model.operador = data.response.values.datos[0];
                $scope.model.tipo = data.response.values.datos[1];
                $scope.trabajaConListCodTabla = false;
                $scope.trabajaConConstantes = false;
                $scope.lookupFormCreaOperador = false;
                $scope.mostrarFormCreaOperador = true;

            }

            CommonUtility.closeWait()
        })
    }

    $scope.doCrearTabla = function() {
        CommonUtility.showWait();

        TablasFactory["crearTabla"].query({
            sessionId: CommonUtility.getSessionId()
        }, function(data) {
            CommonUtility.closeWait();
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else {
                $state.go("crearTabla", {
                    data: data
                });
            }
        })
    }

    $scope.disableInputConstante = function() {
        return ($("#inputCodTabla").val().trim() == "");
    }

    $scope.showLookUp = function(field) {
        field.cursorX++;
        $scope.campoABuscar = field;

        if (field.controlType != undefined) { //lookups de Crear Operador Calculo 
            if (field.controlType == "InputWithLookupEstructura") {
                $scope.lookupFormCreaOperador = true;
                var selected = new Object();
                selected.cursorY = field.cursorY;
                selected.cursorX = (field.cursorX == 34) ? 33 : field.cursorX;
                selected.text = field.text;
                $scope.showOpcionesTransferir(selected);

            } else if (field.controlType == "InputWithLookupConstante") {
                if ($scope.disableInputConstante()) {
                    CommonUtility.showErrorMessage("Para trabajar con Constante debe seleccionar un Código de Tabla")
                } else {
                    $scope.mostrarLookUpConstantes(field);
                }
            } else if (field.controlType == "InputWithLookupCodTabla") {
                $scope.mostrarLookupCodTabla(field);
            } else {
                field.cursorX = 34; //Lo fijo, ya que son lookups de Crear Operador Calculo y todos tienen el mismo cursorX
                $scope.lookUp.showLookUp(ConceptosFactory["lookup"], $scope, field, 0, $scope.onLookupCancel)
            }
        } else {
            if ($scope.tabActiva == 'ATR') {
                field.cursorX = 36;
            }
            $scope.lookUp.showLookUp(ConceptosFactory["lookup"], $scope, field, 0, $scope.onLookupCancel)
        }
    }

    $scope.createModelLookup = function(data) {
        if (CommonUtility.isAnyError(data) == false) {
            $scope.modelLookup = ConceptosConceptosMapper.getModel(data["response"]["values"]);

        } else {
            CommonUtility.showErrorMessage(data.error)

        }
    }

    $scope.onLookupCancel = function(data) {
        //REFERENCIA
    }

    $scope.onSelectedLookupRow = function(data, x, y, valor) {

        $scope.campoABuscar.text = valor

        CommonUtility.closeDialog()

    }

    $scope.volverPrincipal = function() {
        CommonUtility.showWait()
        if ($scope.tabActiva == 'CAL') {
            ConceptosFactory["volverPrincipalSalir"].query({
                sessionId: CommonUtility.getSessionId()
            }, function(data) {
                $state.go("conceptos", {
                    data: data
                });
                CommonUtility.closeWait();
            });
        } else {
            ConceptosFactory["volverPrincipal"].query({
                sessionId: CommonUtility.getSessionId()
            }, function(data) {
                $state.go("conceptos", {
                    data: data
                });
                CommonUtility.closeWait();
            });
        }

    };

    $scope.hasError = function(data) {

        if (data["typeResponse"] == EnumKeys.getTypeResponseError()) {
            return true
        }
        if (data["typeResponse"] == EnumKeys.getTypeResponseSesionError()) {
            return true
        }
    }

    $scope.initConceptosEdit()
});