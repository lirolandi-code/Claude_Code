'use strict';


angular.module('Listado.Tareas', []).controller('tareasCtrl', function listadoTareas($controller, $scope, $state, $compile, CommonUtility, TareasFactory,$http,$stateParams) {

    //Extiendo de un controller
    $controller('listadoAbstractPortalesCtrl', { $scope: $scope });
    $scope.modoConsultaDirector =
        $stateParams.modoConsultaDirector;

    $scope.equipoIdConsulta =
        $stateParams.equipoId;

    $scope.mesConsulta =
        $stateParams.mes;

    $scope.anioConsulta =
        $stateParams.anio;

   var volverDesdeTareasOriginal =
    $scope.volverDesdeTareas;

    $scope.volverDesdeTareas = function() {

        /*
         * Si entramos desde el tablero Director,
         * volvemos al tablero Director.
         */
        if ($scope.modoConsultaDirector) {

        $state.go(
            "tableroDirector",
            {
                mes: $scope.mesConsulta,
                anio: $scope.anioConsulta
              }
          );
            return;
        }


        /*
         * Si entramos normalmente,
         * usamos exactamente el comportamiento
         * que ya existe en DashboardCtrl.
         */
        volverDesdeTareasOriginal();
    };

    console.log(
        "Modo director:",
        $scope.modoConsultaDirector
    );

    console.log(
        "Equipo:",
        $scope.equipoIdConsulta
    );

    console.log(
        "Mes:",
        $scope.mesConsulta
    );

    console.log(
        "Año:",
        $scope.anioConsulta
    );

    $scope.archivosTarea = [];
    $scope.archivosTareaExistentes = [];
    $scope.categoriasAll = [];
    $scope.categoriasSearch = [];
    $scope.totalTareas = 0;
    $scope.meses = [
        { id: "", nombre: "Todos los meses" },
        { id: "01", nombre: "Enero" },
        { id: "02", nombre: "Febrero" },
        { id: "03", nombre: "Marzo" },
        { id: "04", nombre: "Abril" },
        { id: "05", nombre: "Mayo" },
        { id: "06", nombre: "Junio" },
        { id: "07", nombre: "Julio" },
        { id: "08", nombre: "Agosto" },
        { id: "09", nombre: "Septiembre" },
        { id: "10", nombre: "Octubre" },
        { id: "11", nombre: "Noviembre" },
        { id: "12", nombre: "Diciembre" }
    ];
    $scope.mesSeleccionado = "";
    $scope.anioSeleccionado = "";
    $scope.anios = [];
    $scope.tarea = {
        id: null,
        categoriaId: null,
        descripcion: "",
        estado: "A",
        fecha: null,
        importancia: 1,
        titulo: "",
        usuarioId: CommonUtility.getUserId()
    }
    $scope.importanciaSelected = "<span><i class='fa fa-circle text-success'></i> Baja</span><span class='caret'></span>";
    $scope.tipoModal = "";

    $scope.categorias = [{
            id: 1,
            nombre: "General"
        },
        {
            id: 2,
            nombre: "Importantes"
        },
        {
            id: 3,
            nombre: "Liquidaciones"
        }
    ]
    $scope.usuarioIdLogueado =
        CommonUtility.getUserId();


    $scope.esTareaDeOtroUsuario = function(tarea) {

        if (!tarea) {
            return false;
        }

        return tarea.usuarioId !=
               $scope.usuarioIdLogueado;
    };

    $scope.esCoordinador =
        CommonUtility.getEsCoordinador();

    $scope.usuariosEquipo = [];
    $scope.setController = function() {
        $('.datePicker').datetimepicker({
            weekStart: 1,
            todayBtn: 1,
            autoclose: 1,
            todayHighlight: 1,
            startView: 2,
            minView: 2,
            forceParse: 0
        });

        $scope.factoryAbm = TareasFactory
    }

   $scope.getList = function() {

       CommonUtility.showWait();


       /*
        * =========================================
        * CONSULTA DESDE TABLERO DIRECTOR
        * =========================================
        */
       if ($scope.modoConsultaDirector) {

           $http.get(
               baseUrl + "/tareas/director/equipo",
               {
                   params: {
                       equipoId: $scope.equipoIdConsulta,
                       mes: $scope.mesConsulta,
                       anio: $scope.anioConsulta
                   }
               }
           ).then(
               function(response) {

                   var tareas =
                       response.data;


                   /*
                    * tareas.html trabaja agrupando
                    * las tareas por categoría.
                    */
                   var categoriasDirector =
                       angular.copy(
                           $scope.categorias
                       );


                   /*
                    * Inicializamos la lista de tareas
                    * de cada categoría.
                    */
                   for (var i = 0;
                        i < categoriasDirector.length;
                        i++) {

                       categoriasDirector[i].tareas = [];
                   }


                   /*
                    * Colocamos cada tarea
                    * dentro de su categoría.
                    */
                   for (var j = 0;
                        j < tareas.length;
                        j++) {

                       for (var k = 0;
                            k < categoriasDirector.length;
                            k++) {

                           if (
                               categoriasDirector[k].id ==
                               tareas[j].categoriaId
                           ) {

                               categoriasDirector[k]
                                   .tareas
                                   .push(
                                       tareas[j]
                                   );

                               break;
                           }
                       }
                   }


                   $scope.categoriasAll =
                       $scope.formatearFechas(
                           categoriasDirector
                       );

                   $scope.categoriasSearch =
                       angular.copy(
                           $scope.categoriasAll
                       );

                   $scope.totalTareas =
                       $scope.calcularTotalTareas(
                           $scope.categoriasAll
                       );


                   CommonUtility.closeWait();
               },
               function(error) {

                   CommonUtility.closeWait();

                   console.error(
                       "Error al consultar tareas del equipo:",
                       error
                   );
               }
           );


           return;
       }


       /*
        * =========================================
        * FUNCIONAMIENTO NORMAL
        * =========================================
        */

       $scope.factoryAbm["queryCategorias"](
           {
               idModel:
                   CommonUtility.getUserId()
           },
           function(result) {

               $scope.categoriasAll =
                   $scope.formatearFechas(
                       result
                   );

               $scope.cargarAnios();

               $scope.categoriasSearch =
                   angular.copy(
                       $scope.categoriasAll
                   );

               $scope.totalTareas =
                   $scope.calcularTotalTareas(
                       result
                   );

               CommonUtility.closeWait();

               CommonUtility.cleanModalBasura();
           }
       );
   };

    $scope.setController()
    $scope.init(false)

$scope.formatearFechas = function(data) {

    for (var i = 0; i < data.length; i++) {

        for (var j = 0; j < data[i].tareas.length; j++) {

            var tarea = data[i].tareas[j];

            if (tarea.fecha) {

                var partes = tarea.fecha.split("-");

                tarea.fechaFormateada =
                    parseInt(partes[2], 10)
                    + "/"
                    + parseInt(partes[1], 10)
                    + "/"
                    + partes[0];
            }
        }
    }

    return data;
};

    $scope.calcularTotalTareas = function(data) {
        var total = 0;
        for (var i = 0; i < data.length; i++) {
            total += data[i].tareas.length;
        }
        return total;
    }

    $scope.getImportancia = function(id) {
        var text = "";
        switch (id) {
            case 3:
                text = "Alta";
                break;
            case 2:
                text = "Media";
                break;
            case 1:
                text = "Baja";
                break;
        }
        return text;
    }

    $scope.seleccionarImportancia = function(importancia) {
        switch (importancia) {
            case "alta":
                $scope.tarea.importancia = 3;
                $scope.importanciaSelected = "<span><i class='fa fa-circle text-danger'></i> Alta</span><span class='caret'></span>";
                break;
            case "media":
                $scope.tarea.importancia = 2;
                $scope.importanciaSelected = "<span><i class='fa fa-circle text-warning'></i> Media</span><span class='caret'></span>";
                break;
            case "baja":
                $scope.tarea.importancia = 1;
                $scope.importanciaSelected = "<span><i class='fa fa-circle text-success'></i> Baja</span><span class='caret'></span>";
                break;
        }
    }

    $scope.reset = function() {
        $scope.tarea = {
            id: null,
            categoriaId: null,
            descripcion: "",
            estado: "A",
            fecha: null,
            importancia: 1,
            titulo: "",
            usuarioId: CommonUtility.getUserId()
        }
        $scope.importanciaSelected = "<span><i class='fa fa-circle text-success'></i> Baja</span><span class='caret'></span>"
    }

   $scope.new = function() {

    $scope.tipoModal = "Nueva";
    $scope.archivosTarea = [];
    if ($scope.esCoordinador == "S") {

        $scope.tarea.repiteMensual = "N";
        $scope.tarea.usuariosAsignados = [];

        $scope.cargarUsuariosEquipo();
    }

    $('#modal').modal({
        show: true
    });
};

    $scope.edit = function() {

        $scope.tipoModal = "Editar";

        $scope.archivosTarea = [];
        $scope.archivosTareaExistentes = [];

        if ($scope.tarea.id) {
            $scope.cargarArchivosTarea(
                $scope.tarea.id
            );
        }

        if ($scope.esCoordinador == "S") {
            $scope.cargarUsuariosEquipo();
        }

        $('#modal').modal({
            show: true
        });
    };

    $scope.close = function() {

        $('#modal').modal('hide');

        $scope.reset();
    };


    $scope.completar = function(tarea, idCategoria) {

        if (idCategoria != 3) {

            CommonUtility.showWait();

            var tareaCompletar = {
                id: tarea.id,
                estado: (tarea.estado == "A") ? "C" : "A"
            };

            $scope.factoryAbm['updateEstado'](
                tareaCompletar,
                function(data) {

                    CommonUtility.closeWait();

                    console.log(
                        "La tarea se completó"
                    );
                }
            );
        }
    };

    $scope.save = function() {

        CommonUtility.showWait();

        var tipo =
            ($scope.tipoModal == "Nueva")
                ? "save"
                : "update";

        var tipoMsj =
            ($scope.tipoModal == "Nueva")
                ? "creó"
                : "editó";

        var fecha =
            $scope.tarea.fecha.split("/");

        var tarea =
            angular.copy($scope.tarea);

        tarea.fecha =
            new Date(
                fecha[2]
                + "-"
                + fecha[1]
                + "-"
                + fecha[0]
                + "T00:00:00"
            ).getTime();

        tarea.fechaFormateada =
            tarea.fecha;


        $scope.factoryAbm[tipo](
            tarea,
            function(data) {

                /*
                 * Si es nueva, el ID viene
                 * devuelto por el POST.
                 *
                 * Si estamos editando,
                 * ya conocemos el ID.
                 */
                var tareaIdGuardada;

                if (tipo == "save") {

                    tareaIdGuardada =
                        data.id;

                } else {

                    tareaIdGuardada =
                        tarea.id;
                }


                /*
                 * Si es una tarea creada por el cron,
                 * actualizamos la repetición de
                 * la tarea original.
                 */
                if (tarea.tareaOrigenId != null) {

                    $scope.factoryAbm['actualizarRepeticion'](
                        {
                            tareaId: tarea.id,
                            repiteMensual:
                                tarea.repeticionActiva
                        },
                        {},
                        function(data) {

                            guardarArchivosYFinalizar(
                                tareaIdGuardada
                            );

                        },
                        function(error) {

                            CommonUtility.closeWait();

                            console.error(
                                "Error al actualizar la repetición:",
                                error
                            );
                        }
                    );

                } else {

                    /*
                     * Tarea nueva/original.
                     */
                    guardarArchivosYFinalizar(
                        tareaIdGuardada
                    );
                }
            }
        );


        /*
         * Guardamos los archivos seleccionados
         * y recién después terminamos.
         */
        function guardarArchivosYFinalizar(
            tareaId
        ) {

            $scope.guardarArchivosTarea(
                tareaId,
                function() {

                    finalizarGuardado();
                }
            );
        }


        function finalizarGuardado() {

            $scope.close();

            CommonUtility.showSuccessMessage(
                "La tarea se "
                + tipoMsj
                + " correctamente."
            );

            $scope.categoriasAll = [];
            $scope.categoriasSearch = [];

            $scope.getList();
        }
    };

    $scope.onGetModel = function() {

        $scope.model.fecha = moment($scope.model.fecha).format("DD/MM/YYYY");

        $scope.tarea = angular.copy($scope.model);

        // Actualizar visualmente la importancia
        switch (Number($scope.tarea.importancia)) {

            case 3:
                $scope.importanciaSelected = "<span><i class='fa fa-circle text-danger'></i> Alta</span><span class='caret'></span>";
                break;

            case 2:
                $scope.importanciaSelected = "<span><i class='fa fa-circle text-warning'></i> Media</span><span class='caret'></span>";
                break;

            case 1:
                $scope.importanciaSelected = "<span><i class='fa fa-circle text-success'></i> Baja</span><span class='caret'></span>";
                break;
        }

        $scope.edit();
    };

 $scope.aplicarFiltros = function() {

     var resultado =
         angular.copy($scope.categoriasAll);

     var texto =
         ($scope.textSearch || "").toLowerCase();

     for (var i = 0;
          i < $scope.categoriasAll.length;
          i++) {

         resultado[i].tareas = [];

         for (var j = 0;
              j < $scope.categoriasAll[i].tareas.length;
              j++) {

             var tarea =
                 $scope.categoriasAll[i].tareas[j];

             var cumpleTexto = true;
             var cumpleMes = true;
             var cumpleAnio = true;


             // BUSCADOR
             if (texto != "") {

                 var titulo =
                     tarea.titulo
                         .substr(0, texto.length)
                         .toLowerCase();

                 cumpleTexto =
                     texto.localeCompare(
                         titulo,
                         'es',
                         { sensitivity: 'base' }
                     ) == 0;
             }


             // MES Y AÑO
             if (tarea.fecha) {

                 var partes =
                     tarea.fecha.split("-");

                 var anio = partes[0];
                 var mes = partes[1];


                 if ($scope.mesSeleccionado != "") {

                     cumpleMes =
                         mes == $scope.mesSeleccionado;
                 }


                 if ($scope.anioSeleccionado != "") {

                     cumpleAnio =
                         anio == $scope.anioSeleccionado;
                 }

             } else {

                 if ($scope.mesSeleccionado != "" ||
                     $scope.anioSeleccionado != "") {

                     cumpleMes = false;
                     cumpleAnio = false;
                 }
             }


             if (cumpleTexto &&
                 cumpleMes &&
                 cumpleAnio) {

                 resultado[i].tareas.push(
                     tarea
                 );
             }
         }
     }

     $scope.categoriasSearch =
         angular.copy(resultado);
 };

 $scope.search = function(text) {

     $scope.aplicarFiltros();
 };
    $scope.cargarUsuariosEquipo = function() {

        if ($scope.esCoordinador != "S") {
            return;
        }

        $http.get(
            baseUrl
            + "/tareas/usuariosEquipo/"
            + CommonUtility.getUserId()
        ).then(
            function(response) {
                $scope.usuariosEquipo = response.data;

                console.log(
                    "Usuarios del equipo:",
                    $scope.usuariosEquipo
                );
            },
            function(error) {
                console.error(
                    "Error al obtener usuarios del equipo:",
                    error
                );
            }
        );
    };
    $scope.usuarioEstaAsignado = function(usuarioId) {

        if (!$scope.tarea ||
            !$scope.tarea.usuariosAsignados) {
            return false;
        }

        return $scope.tarea.usuariosAsignados
            .indexOf(usuarioId) != -1;
    };


    $scope.cambiarUsuarioAsignado = function(usuarioId) {

        if (!$scope.tarea.usuariosAsignados) {
            $scope.tarea.usuariosAsignados = [];
        }

        var posicion =
            $scope.tarea.usuariosAsignados
                .indexOf(usuarioId);

        if (posicion == -1) {

            $scope.tarea.usuariosAsignados.push(
                usuarioId
            );

        } else {

            $scope.tarea.usuariosAsignados.splice(
                posicion,
                1
            );
        }
    };
    $scope.cargarAnios = function() {

        var aniosEncontrados = [];

        for (var i = 0; i < $scope.categoriasAll.length; i++) {

            for (var j = 0;
                 j < $scope.categoriasAll[i].tareas.length;
                 j++) {

                var tarea =
                    $scope.categoriasAll[i].tareas[j];

                if (tarea.fecha) {

                    var anio =
                        tarea.fecha.split("-")[0];

                    if (aniosEncontrados.indexOf(anio) == -1) {
                        aniosEncontrados.push(anio);
                    }
                }
            }
        }

        aniosEncontrados.sort().reverse();

        $scope.anios = aniosEncontrados;
    };
    $scope.actualizarRepeticion = function(tarea) {

        CommonUtility.showWait();

        $scope.factoryAbm['actualizarRepeticion'](
            {
                tareaId: tarea.id,
                repiteMensual: tarea.repeticionActiva
            },
            {},
            function(data) {

                CommonUtility.closeWait();

                console.log(
                    "Repetición actualizada correctamente"
                );
            },
            function(error) {

                CommonUtility.closeWait();

                console.error(
                    "Error al actualizar la repetición:",
                    error
                );
            }
        );
    };
    $scope.seleccionarArchivoTarea = function() {

        document
            .getElementById("archivoTarea")
            .click();
    };
    $scope.guardarArchivosTarea = function(
        tareaId,
        callback
    ) {

        if (!$scope.archivosTarea ||
            $scope.archivosTarea.length == 0) {

            if (callback) {
                callback();
            }

            return;
        }


        var formData =
            new FormData();

        formData.append(
            "tareaId",
            tareaId
        );


        for (var i = 0;
             i < $scope.archivosTarea.length;
             i++) {

            formData.append(
                "archivo" + i,
                $scope.archivosTarea[i]
            );
        }


        $http.post(
            baseUrl + "/tareas/archivos",
            formData,
            {
                transformRequest:
                    angular.identity,

                headers: {
                    "Content-Type": undefined
                }
            }
        ).then(
            function(response) {

                if (callback) {
                    callback();
                }
            },
            function(error) {

                CommonUtility.closeWait();

                console.error(
                    "Error al guardar archivos de la tarea:",
                    error
                );

                CommonUtility.showErrorMessage(
                    "No se pudieron guardar los archivos de la tarea."
                );
            }
        );
    };
   $scope.agregarArchivosTarea = function(files) {

    if (!files || files.length == 0) {
        return;
    }

    $scope.$apply(function() {

        for (var i = 0; i < files.length; i++) {

            $scope.archivosTarea.push(
                files[i]
            );
        }
    });
   };
    $scope.seleccionarArchivosTarea = function() {

        document
            .getElementById("archivosTarea")
            .click();
    };
    $scope.cargarArchivosTarea = function(tareaId) {

        $http.get(
            baseUrl
            + "/tareas/"
            + tareaId
            + "/archivos"
        ).then(
            function(response) {

                $scope.archivosTareaExistentes =
                    response.data;
            },
            function(error) {

                console.error(
                    "Error al obtener archivos de la tarea:",
                    error
                );
            }
        );
    };
    $scope.quitarArchivoTarea = function(index) {

        $scope.archivosTarea.splice(
            index,
            1
        );
    };
    $scope.eliminarArchivoTareaExistente = function(
        archivo,
        index
    ) {

        $http.delete(
            baseUrl
            + "/tareas/archivos/"
            + archivo.id
        ).then(
            function(response) {

                $scope.archivosTareaExistentes.splice(
                    index,
                    1
                );
            },
            function(error) {

                console.error(
                    "Error al eliminar archivo de la tarea:",
                    error
                );

                CommonUtility.showErrorMessage(
                    "No se pudo eliminar el archivo."
                );
            }
        );
    };
   $scope.esSoloLectura = function() {

       return $scope.modoConsultaDirector ||

              ($scope.tarea &&
               $scope.tarea.categoriaId == 3) ||

              ($scope.tarea &&
               $scope.tarea.usuarioId !=
               $scope.usuarioIdLogueado);
   };
    // function checkearTarea(id) {
    //   for(var i=0; i<$scope.categoriasAll.length; i++) {
    //     for(var j=0; j<$scope.categoriasAll[i].tareas.length; j++) {
    //       if($scope.categoriasAll[i].tareas[j].id == id) {
    //         $scope.categoriasAll[i].tareas[j].checked = true;
    //       }
    //     }
    //   }
    // }

})

.filter('firstChar', function() {
    return function(input) {
        return (!!input) ? input.substr(0, 1).toUpperCase() : '';
    }
})

;
