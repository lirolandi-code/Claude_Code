'use strict';

angular.module('MaterialApp')
    .controller(
        'tableroDirectorCtrl',
        function(
            $scope,
            $http,
            $state,
            $stateParams
        ) {

            /*
             * =========================================
             * DATOS DEL TABLERO
             * =========================================
             */

            $scope.equipos = [];


            /*
             * =========================================
             * MESES
             * =========================================
             */

            $scope.meses = [
                { id: 1, nombre: "Enero" },
                { id: 2, nombre: "Febrero" },
                { id: 3, nombre: "Marzo" },
                { id: 4, nombre: "Abril" },
                { id: 5, nombre: "Mayo" },
                { id: 6, nombre: "Junio" },
                { id: 7, nombre: "Julio" },
                { id: 8, nombre: "Agosto" },
                { id: 9, nombre: "Septiembre" },
                { id: 10, nombre: "Octubre" },
                { id: 11, nombre: "Noviembre" },
                { id: 12, nombre: "Diciembre" }
            ];


            /*
             * =========================================
             * PERIODO INICIAL
             * =========================================
             */

            var fechaActual =
                new Date();

            var anioActual =
                fechaActual.getFullYear();


            /*
             * Si volvemos desde tareas,
             * mantenemos el mes seleccionado.
             *
             * Si entramos normalmente,
             * usamos el mes actual.
             */
            $scope.mesSeleccionado =
                $stateParams.mes != null
                    ? parseInt($stateParams.mes, 10)
                    : fechaActual.getMonth() + 1;


            /*
             * =========================================
             * AÑOS
             * =========================================
             */

            $scope.anios = [];

            for (
                var i = anioActual - 5;
                i <= anioActual + 1;
                i++
            ) {

                $scope.anios.push(i);
            }


            /*
             * Si volvemos desde tareas,
             * mantenemos el año seleccionado.
             *
             * Si entramos normalmente,
             * usamos el año actual.
             */
            $scope.anioSeleccionado =
                $stateParams.anio != null
                    ? parseInt($stateParams.anio, 10)
                    : anioActual;


            /*
             * =========================================
             * CARGAR TABLERO
             * =========================================
             */

            $scope.cargarTablero = function() {

                $http.get(
                    '/Sv_Web/tareas/tableroDirector',
                    {
                        params: {
                            mes:
                                $scope.mesSeleccionado,

                            anio:
                                $scope.anioSeleccionado
                        }
                    }
                )
                .success(function(data) {

                    $scope.equipos =
                        data;

                })
                .error(function(error) {

                    console.log(
                        "Error al cargar tablero del director",
                        error
                    );

                });
            };


            /*
             * =========================================
             * CAMBIO DE PERIODO
             * =========================================
             */

            $scope.cambiarPeriodo = function() {

                $scope.cargarTablero();

            };


            /*
             * =========================================
             * VER TAREAS DEL EQUIPO
             * =========================================
             */

            $scope.verTareasEquipo = function(equipo) {

                $state.go(
                    "tareas",
                    {
                        modoConsultaDirector:
                            true,

                        equipoId:
                            equipo.equipoId,

                        mes:
                            $scope.mesSeleccionado,

                        anio:
                            $scope.anioSeleccionado
                    }
                );
            };


            /*
             * =========================================
             * CARGA INICIAL
             * =========================================
             */

            $scope.cargarTablero();

        }
    );
