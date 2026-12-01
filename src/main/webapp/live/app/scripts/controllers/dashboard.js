'use strict';

/**
 * @ngdoc function
 * @name MaterialApp.controller:MainCtrl
 * @description
 * # MainCtrl
 * Controller of MaterialApp
 */
angular.module('MaterialApp')
    .controller('DashboardCtrl', function($scope, $state, $rootScope, $timeout, $window, $http, $controller, NovedadFactory, EnumKeys, CommonUtility, AltaNovedadUtility, CommonFactory, ColoresFactory, $stateParams, MenuPortalFactory, GapFactory, AdmNovedadesFactory, UsuarioAccesosFactory, TareasFactory, NotificacionesFactory, ChatSocket) {
        $controller('chatCtrl', {
            $scope: $scope
        });
        $scope.archivosAvance = [];
       $scope.avance = {
         tareaId: null,
         avance: ""
            }
            $scope.avancesTarea = [];

        var notificacionesInterval;
        var sessionInterval;
        $scope.usuarioIdLogueado =CommonUtility.getUserId();

        $scope.init = function() {
            $scope.utility = CommonUtility
            $scope.portales = $scope.utility.getPortales()
            $scope.menuesUsuario = $scope.utility.getMenu()
            if ($stateParams.mostrarPortales != null && $stateParams.mostrarPortales == true)
                $scope.mostrarPortales = true
            if ($stateParams.mostrarPaneles != null && $stateParams.mostrarPaneles == true)
                $scope.mostrarPaneles = true
            $scope.panelesSelected = [];
            $scope.accesos = "";
            $scope.tareas = [];
            $scope.notificaciones = [];
            $scope.usuarioLogueado = CommonUtility.getUserName();
            $scope.esCoordinador =CommonUtility.getEsCoordinador();
            console.log(
                "Es coordinador:",
                $scope.esCoordinador
            );
            $scope.isAdmin = CommonUtility.getIsAdmin();
            //$scope.bindMenu()
            $scope.setCodigosServicios();
            initTouchEvents();
            $scope.initRightSidebar();
            $scope.doLoginChat();
            $scope.getNotificaciones();
            notificacionesInterval = setInterval(function() { $scope.getNotificaciones(); }, 600000);
            sessionInterval = setInterval(function () { $scope.cleanSessionInactiva();}, 60000)
            $scope.chatActivo = false;
            $scope.optSelected = 'chat';
            $scope.cantidadTareasHoy = 0;
            $scope.sidebarVisible = true;
            $scope.colores = CommonUtility.getColores();
            $scope.mostrarContentURLInterna = false;
            $scope.cargarCantidadTareasHoy()
            $scope.menuItemUrlInternaSelected = "";
            ;
        }

        $scope.setCodigosServicios = function() {
            $scope.codigosServicios = new Object();
            $scope.codigosServicios["SRV_URL"] = "SRV_URL"
            $scope.codigosServicios["SRV_GAP"] = "SRV_GAP"
            $scope.codigosServicios["SRV_NOVEDAD_NUEVA"] = "SRV_NOVEDAD_NUEVA"
            $scope.codigosServicios["SRV_NOVEDAD_FIRMA"] = "SRV_NOVEDAD_FIRMA"
            $scope.codigosServicios["SRV_NOVEDAD_SIN_FIRMA"] = "SRV_NOVEDAD_SIN_FIRMA"
            $scope.codigosServicios["SRV_PERFILES"] = "SRV_PERFILES"
            $scope.codigosServicios["SRV_USUARIOS"] = "SRV_USUARIOS"
            $scope.codigosServicios["SRV_PORTALES"] = "SRV_PORTALES"
            $scope.codigosServicios["SRV_MENUES"] = "SRV_MENUES"
            $scope.codigosServicios["SRV_LIQUIDACIONES"] = "SRV_LIQUIDACIONES"
            $scope.codigosServicios["SRV_CONCEPTOS_CALCULO"] = "SRV_CONCEPTOS_CALCULO"
            $scope.codigosServicios["SRV_NOVEDADES_ADMINISTRA"] = "SRV_NOVEDADES_ADMINISTRA"
            $scope.codigosServicios["SRV_PATOLOGIAS"] = "SRV_PATOLOGIAS"
            $scope.codigosServicios["SRV_VARIABLES"] = "SRV_VARIABLES"
            $scope.codigosServicios["SRV_ORG_CHART"] = "SRV_ORG_CHART"
            $scope.codigosServicios["SRV_INDICADORES"] = "SRV_INDICADORES"
            $scope.codigosServicios["SRV_NOVEDADES_MEDICAS_ADMINISTRA"] = "SRV_NOVEDADES_MEDICAS_ADMINISTRA"
            $scope.codigosServicios["SR_TABLERO_TAREAS_DIRECTOR"] ="SR_TABLERO_TAREAS_DIRECTOR";
        }

        function initTouchEvents() {
            //Touch Device Only//////////////////
            if (!!('ontouchstart' in window)) { //check for touch device
                //Disabled css transition on touch device for better performance.
                $('.main-container').addClass('no-transition');
                $('.header-top').addClass('no-transition');
                $('.top-navigation').addClass('no-transition');
                $('.side-navigation-wrap').addClass('no-transition');
                $('.right-sidebar-wrap').addClass('no-transition');
            }
        }

        function chatLogout() {
         ChatSocket.disconnect();
            $http({
                method: "GET",
                url: "http://localhost:8080/chata/logout"

            }).then(function(response) {

            });
        }

        $scope.bindMenu = function() {
            $('.navbar-toggle').click(function() {
                $('.navbar-nav').toggleClass('slide-in');
                $('.side-body').toggleClass('body-slide-in');
                $('#search').removeClass('in').addClass('collapse').slideUp(200);
            });
        }

        $scope.initRightSidebar = function() {
            $('.toggle-right-sidebar').click(function() {
                //$scope.optSelected = 'chat';
                toggleRightSidebar();
                if ($scope.optSelected == 'alertas') {
                    $scope.marcarNotificacionesComoLeidas();
                }
                //$scope.unreadMessages = 0;
                $scope.chatActivo = !$scope.chatActivo;
                return false;
            });

            //Hide Right Sidebar when clicking outside
            $('body').on('click', '.side-body.right-sidebar-opened', function(e) {
                var wrapper = $('.side-body');
                var rightSidebar = $('.right-sidebar-wrap');
                var secondLevelRightSidebar = $('.right-sidebar-second-level');
                var toggleRightSidebarBtn = $('.toggle-right-sidebar');

                if (!rightSidebar.is(e.target) // if the target of the click isn't the container...
                    &&
                    rightSidebar.has(e.target).length === 0 // ... nor a descendant of the container
                    &&
                    !secondLevelRightSidebar.is(e.target) &&
                    secondLevelRightSidebar.has(e.target).length === 0 &&
                    !toggleRightSidebarBtn.is(e.target) //... nor a descendant of toggle button
                    &&
                    toggleRightSidebarBtn.has(e.target).length === 0
                ) {
                    wrapper.removeClass('right-sidebar-opened');
                    secondLevelRightSidebar.removeClass('active');
                }
            });

            //Show/Hide second leverl right sidebar
            $('.right-sidebar-wrap .chat-friend-list > li').click(function() {
                $('.right-sidebar-second-level').addClass('active');
            });

            $('.right-sidebar-second-level .close').click(function() {
                $('.right-sidebar-second-level').removeClass('active');
            });
        }

        // Toggle Right Sidebar
        function toggleRightSidebar() {
            $('.side-body').toggleClass('right-sidebar-opened');
            $('.right-sidebar-wrap').toggleClass('right-0');
            //$('.right-sidebar-second-level').removeClass('active');
        }

        function generarAccionGoTo(menuItem) {
            var fecha = new Date();
            var caracterSeparacion = window.btoa("*0000*");
            var horario = fecha.getHours() + ":" + fecha.getMinutes();
            var horarioEncriptado = window.btoa(horario);
            $scope.mostrarContentURLInterna = false;
            $('.container-url-interna').empty();
            if (menuItem.codigoServicio == $scope.codigosServicios["SRV_URL"]) {
                // Equipe: el GAP o sitio se abre con el mismo modo claro u oscuro (tema=light|dark)
                var eqParamTema = "&tema=" + (window.eqTemaActual ? window.eqTemaActual() : "light");
                var urlFormateada = menuItem.url + "?key=" + CommonUtility.getUserLoggedEncrypted() + caracterSeparacion + CommonUtility.getPassLogged() + caracterSeparacion + horarioEncriptado + eqParamTema
                    //Si la propiedad de como debe abrirse,por algun motivo no esta seteada,que el default sea en otra pestania
                if (menuItem.urlDestino == null || menuItem.urlDestino == undefined || menuItem.urlDestino == "") {
                    window.open(menuItem.url + "?key=" + CommonUtility.getUserLoggedEncrypted() + caracterSeparacion + CommonUtility.getPassLogged() + caracterSeparacion + horarioEncriptado + eqParamTema);
                } else if (menuItem.urlDestino == "I") {
                    $scope.mostrarContentURLInterna = true;
                    $scope.menuItemUrlInternaSelected = menuItem.nombre;
                    CommonUtility.setLocationOld("url-interna");
                    $('<iframe>', { src: urlFormateada, id: 'myFrame', frameborder: 0, scrolling: 'no', style: 'border: 0; width: 100%; height: 1000px' }).appendTo('.container-url-interna');
                } else if (menuItem.urlDestino == "P") {
                    window.open(menuItem.url + "?key=" + CommonUtility.getUserLoggedEncrypted() + caracterSeparacion + CommonUtility.getPassLogged() + caracterSeparacion + horarioEncriptado + eqParamTema);
                } else {
                    window.open(menuItem.url + "?key=" + CommonUtility.getUserLoggedEncrypted() + caracterSeparacion + CommonUtility.getPassLogged() + caracterSeparacion + horarioEncriptado + eqParamTema, '_blank', 'location=yes,height=2000,width=2000,scrollbars=yes,status=yes');
                }

            } else if (menuItem.codigoServicio == $scope.codigosServicios["SRV_GAP"]) {
                CommonUtility.setTypeConnection("normal");
                CommonUtility.setAdmFotoGap(menuItem.administrafotoengap);
                $scope.doCallDinamico(menuItem.call)
            } else if (menuItem.codigoServicio == $scope.codigosServicios["SRV_NOVEDAD_NUEVA"]) {
                $scope.nuevaNovedad()

            } else if (menuItem.codigoServicio == $scope.codigosServicios["SRV_NOVEDAD_FIRMA"]) {
                $scope.firmaNovedades()

            } else if (menuItem.codigoServicio == $scope.codigosServicios["SRV_NOVEDAD_SIN_FIRMA"]) {
                $scope.novedadesSinFirma()

            } else if (menuItem.codigoServicio == $scope.codigosServicios["SRV_PERFILES"]) {
                $state.go("listadoPerfil");

            } else if (menuItem.codigoServicio == $scope.codigosServicios["SRV_USUARIOS"]) {
                $state.go("listadoUsuario");

            } else if (menuItem.codigoServicio == $scope.codigosServicios["SRV_PORTALES"]) {
                $state.go("listadoPortal");

            } else if (menuItem.codigoServicio == $scope.codigosServicios["SRV_MENUES"]) {
                $state.go("listadoMenu");

            } else if (menuItem.idServicio == 10) { //Esto que es?
                CommonUtility.setTypeConnection("normal");
                $scope.doCallDinamicoBusqueda(menuItem.call)

            } else if (menuItem.codigoServicio == $scope.codigosServicios["SRV_LIQUIDACIONES"]) {
                CommonUtility.setTypeConnection("normal");
                CommonUtility.setLiquidacionEstado(null);
                CommonUtility.setLiquidacionTipo(null);
                CommonUtility.setLiquidacionEmpresa(null);
                CommonUtility.setLiquidacionSelected(null);
                $state.go("liquidaciones");
                }
             else if ( menuItem.codigoServicio == $scope.codigosServicios["SR_TABLERO_TAREAS_DIRECTOR"]) {

                CommonUtility.setTypeConnection("normal");
                $state.go("tableroDirector");

            } else if (menuItem.idServicio == 12) { //Esto que es?
                CommonUtility.setTypeConnection("normal");
                $state.go("liquidacionesMov");

            } else if (menuItem.codigoServicio == $scope.codigosServicios["SRV_CONCEPTOS_CALCULO"]) {
                CommonUtility.setTypeConnection("normal");
                CommonUtility.setTipoTrabajoConceptos(null); //pantalla Conceptos
                $state.go("conceptos");

            } else if (menuItem.codigoServicio == $scope.codigosServicios["SRV_NOVEDADES_ADMINISTRA"]) {
                CommonUtility.setTypeConnection("normal");
                CommonUtility.setServicio("admNovedades");
                $scope.doCallAdmNovedades(menuItem.call)

            } else if (menuItem.codigoServicio == $scope.codigosServicios["SRV_PATOLOGIAS"]) {
                CommonUtility.setTypeConnection("normal");
                $state.go("patologias");

            } else if (menuItem.codigoServicio == $scope.codigosServicios["SRV_VARIABLES"]) {
                CommonUtility.setTypeConnection("normal");
                $state.go("variables");

            } else if (menuItem.codigoServicio == $scope.codigosServicios["SRV_ORG_CHART"]) {
                CommonUtility.setTypeConnection("normal");
                $state.go("orgChart");

            } else if (menuItem.codigoServicio == $scope.codigosServicios["SRV_INDICADORES"]) {
                CommonUtility.setTypeConnection("normal");
                $state.go("indicadores");

            } else if (menuItem.codigoServicio == $scope.codigosServicios["SRV_NOVEDADES_MEDICAS_ADMINISTRA"]) {
                CommonUtility.setTypeConnection("normal");
                CommonUtility.setServicio("admNovedadesMedicas");
                $scope.doCallAdmNovedadesMedicas(menuItem.call)

            }
            //$('.navbar-toggle').click(); //oculto el dashboard en resoluciones chicas.
        }

        function validarVigencia(data) {
            const hoy = new Date().setHours(0, 0, 0, 0);
            let list = new Array();
            for (let i = 0; i < data.length; i++) {
                if (data[i].vigenteDesde <= hoy && hoy <= data[i].vigenteHasta) {
                    list.push(data[i]);
                }
            }
            return list;
        }

        $scope.getNotificaciones = function() {
            NotificacionesFactory.getByUser.query({
                user: CommonUtility.getUserLogged()
            }, function(data) {
                $scope.notificaciones = validarVigencia(data);
            })
        }

        $scope.cleanSessionInactiva = function () {

            var sessionId = CommonUtility.getSessionId();

            if (sessionId == null ||
                sessionId === "" ||
                sessionId === "null" ||
                sessionId === "undefined") {
                return;
            }

            CommonFactory.cleanSessionInactiva.save('', function(data) {

                if (data.response && data.response.cerroSession === 1) {
                    $scope.salir();
                }

            });
        };

        $scope.nuevaNovedad = function() {
            $scope.utility.showWait()
            NovedadFactory.pantallaPrincipal.query({
                sessionId: $scope.utility.getSessionId()
            }, function(data) {
                $scope.utility.closeWait()
                if ($scope.utility.isAnyError(data) == false) {
                    $state.go("agentes", {
                        data: data["response"]["values"]
                    });
                } else {
                    $scope.utility.showErrorMessage(data.error)
                }
            })
        }

        $scope.existenNotificacionesSinLeer = function() {
            let existe = false;
            for (let i = 0; i < $scope.notificaciones.length; i++) {
                if (!$scope.notificaciones[i].leido) {
                    existe = true;
                    break;
                }
            }
            return existe;
        }

        $scope.countNotificacionesSinLeer = function() {
            let notificacionesSinLeer = 0;
            for (let i = 0; i < $scope.notificaciones.length; i++) {
                if (!$scope.notificaciones[i].leido) {
                    notificacionesSinLeer++;
                }
            }
            return notificacionesSinLeer;
        }

        $scope.marcarNotificacionesComoLeidas = function() {
            if ($scope.existenNotificacionesSinLeer()) {
                for (let i = 0; i < $scope.notificaciones.length; i++) {
                    $scope.notificaciones[i].leido = true;
                }

                NotificacionesFactory.editar.save(
                    $scope.notificaciones,
                    function(data) {
                        /* notificaciones leidas */
                    })
            }
        }

        $scope.cargarPortal = function(id) {
            $scope.utility.showWait()
            $scope.utility.savePortalId(id);
            MenuPortalFactory.query({
                idPortal: id
            }, function(data) {
                $scope.menuesUsuario = data.response.menues;
                $scope.utility.saveMenu(data.response.menues);
                $scope.mostrarPortales = false;
                $scope.paneles = data.response.paneles;
                $scope.panelesSelected = (data.response.paneles.length > 0) ? data.response.paneles[0].portalForm.panelesSelected : [];

                UsuarioAccesosFactory["listado"].query({
                    portalId: CommonUtility.getPortalId(),
                    userId: CommonUtility.getUserId()
                }, function(data) {
                    $scope.accesos = data;
                    $scope.mostrarPaneles = true;
                })

                TareasFactory.queryPanel({
                    idModel: CommonUtility.getUserId()
                }, function(data) {
                    $scope.tareas = $scope.formatearFechas(data);
                    $scope.separarTareas();
                    $scope.utility.closeWait()
                })

                //$('.testd').addClass('toggle'); // Opens the dropdown
            })
        }
        $scope.showMenu = function(e, index) {
            $("#dropdown-lvl1" + index).dropdown("toggle");
            //Para que no me cambie la URL
            e.preventDefault()
        }

        $scope.showSidebar = function() {
            $scope.sidebarVisible = !$scope.sidebarVisible;
        }

        $scope.beforeGenerarAccion = function(menuItem) {
          console.log("-- menuItem: ", menuItem);
          if(menuItem.loginInfinite=="S" && CommonUtility.getSessionId()=="null") {
            CommonUtility.showWait()
            CommonFactory.connect.save({
                user: CommonUtility.getUserLogged(),
                pass: window.atob(CommonUtility.getPassLogged()),
                infinite: 'S'
            }, function(data) {
                if (data && data.responseString && !$scope.utility.isAnyError(data)) {
                    CommonUtility.setTypeConnection("normal");
                    CommonUtility.setSessionId(data.responseString);
                    CommonUtility.setConexionId(data.response.conexionId)
                    CommonUtility.savePortales(data["listaDatos"]);

                    $scope.generarAccion(menuItem);
                } else {
                    if(data.error) {
                      CommonUtility.showErrorMessage(data.error)
                    } else {
                      CommonUtility.showErrorMessage("El microservicio de haberes no está disponible, contacte a soporte.");
                    }
                }
                CommonUtility.closeWait()
            })
          } else {
            $scope.generarAccion(menuItem);
          }
        }

        $scope.generarAccion = function(menuItem) {
            $scope.styleSelectedMenu(menuItem);
            //Para guardar el Servicio a usar.
            CommonUtility.setServicio(null);
            CommonUtility.setSelectedMenu(menuItem.nombre)
            CommonUtility.setMenuContextual(menuItem.menuesItemListado)

            var jsonAlta = new Object();
            jsonAlta.id = null;
            jsonAlta.idMenuItem = menuItem.id;
            jsonAlta.idPortal = CommonUtility.getPortalId();
            jsonAlta.idUsuario = CommonUtility.getUserId();

            UsuarioAccesosFactory["alta"].save({
                sessionId: CommonUtility.getSessionId()
            }, jsonAlta, function(data) {
                console.log("acceso usuario insertado!")
            })

            var oldLocation = CommonUtility.getLocationOld();
            if (!menuItem.codigoServicio.includes("CONCEPTOS") && oldLocation == "conceptos") {
                CommonUtility.showWait()
                CommonFactory.confirmarYSalir.query({
                    sessionId: CommonUtility.getSessionId()
                }, function(data) {
                    generarAccionGoTo(menuItem);
                    CommonUtility.closeWait();
                })
            } else {
                generarAccionGoTo(menuItem);
            }
        }

        $scope.styleSelectedMenu = function(menuItem) {
            if ($scope.selectedMenuOption != null && $scope.selectedMenuOption != undefined) {
                $scope.selectedMenuOption.selected = false;
            }
            menuItem.selected = true;
            $scope.selectedMenuOption = menuItem
        }

        $scope.volverPortales = function() {
            $scope.utility.saveMenu(null);
            // $scope.utility.savePortales(null);
            $scope.mostrarPortales = true;
            $scope.mostrarPaneles = false;
            $scope.mostrarContentURLInterna = false;
            $('.container-url-interna').empty();
            $scope.menuesUsuario = []
            $state.go("dashboard", { data: null });
        }

        $scope.volverPaneles = function() {
            $scope.mostrarPaneles = true;
            $('.container-url-interna').empty();
            $scope.mostrarContentURLInterna = false;
            $state.go("dashboard", { data: null });
        }

        $scope.panelSelected = function(id) {
            return $scope.panelesSelected.includes(id);
        }

        $scope.panelActivo = function(id) {
            for (var i = 0; i < $scope.paneles.length; i++) {
                if ($scope.paneles[i].panelForm.id == id) {
                    return $scope.paneles[i].panelForm.activo == "A";
                }
            }
        }

        function cleanLocalStorage() {
            CommonUtility.savePortales(null);
            CommonUtility.setUserName(null);
            CommonUtility.setUserId(null);
            CommonUtility.setUserLegajo(null);
            CommonUtility.setIsAdmin(null);
            CommonUtility.setUserLogged(null);
            CommonUtility.setUserLoggedEncrypted(null);
            CommonUtility.setPassLogged(null);
            CommonUtility.setConexionId(null);
            CommonUtility.setSessionId(null)
        }

  $scope.salir = function() {

      var sessionId = CommonUtility.getSessionId();

      $scope.utility.showWait();

      // Si no hay sesión de Infinite, salimos directamente.
      if (sessionId == null ||
          sessionId === "" ||
          sessionId === "null" ||
          sessionId === "undefined") {

          finalizarSalida();
          return;
      }

      // Si existe sesión, intentamos cerrarla en el backend.
      CommonFactory.salir.query({
          sessionId: sessionId
      }, function(data) {

          if ($scope.utility.isAnyError(data)) {
              $scope.utility.closeWait();
              $scope.utility.showErrorMessage(data.error);
              return;
          }

          finalizarSalida();

      }, function(error) {

          $scope.utility.closeWait();

          console.error("Error al cerrar sesión:", error);

          $scope.utility.showErrorMessage(
              "No se pudo cerrar la sesión en el servidor."
          );

      });
  };
        function finalizarSalida() {

            $scope.utility.closeWait();

            $scope.utility.saveMenu(null);

            clearInterval(notificacionesInterval);
            clearInterval(sessionInterval);

            ChatSocket.disconnect();

            cleanLocalStorage();

            $state.go("login");

            $("body").removeClass("fondoPrincipal");
            $("body").addClass("fondo");
        }

        $scope.changePassword = function() {
            var fecha = new Date();
            var caracterSeparacion = window.btoa("*0000*")
            var horario = fecha.getHours() + ":" + fecha.getMinutes()
            var horarioEncriptado = window.btoa(horario)
            window.open(urlCambioClave + "?key=" + CommonUtility.getUserLoggedEncrypted() + caracterSeparacion + CommonUtility.getPassLogged() + caracterSeparacion + horarioEncriptado);
            $scope.salir()
        }

        $scope.verCalendario = function() {
            $state.go("calendar");
        }

        $scope.verTareas = function() {
            CommonUtility.showWait();
            $state.go("tareas");
        }
       $scope.volverDesdeTareas = function() {

           CommonUtility.showWait();

           TareasFactory.queryPanel({
               idModel: CommonUtility.getUserId()
           }, function(data) {

               $scope.tareas =
                   $scope.formatearFechas(data);

               $scope.separarTareas();

               $scope.cargarCantidadTareasHoy();

               CommonUtility.closeWait();

               $state.go("dashboard");
           });
       };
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

        var getIdColor = function(objeto) {
            var id = null;
            for (let i = 0; i < $scope.colores.length; i++) {
                if (objeto == $scope.colores[i].objeto) {
                    id = $scope.colores[i].id;
                    break;
                }
            }
            return id;
        }

        $scope.saveColor = function(objeto, valor) {
            var colorForm = {
                id: getIdColor(objeto),
                objeto: objeto,
                valor: valor
            }
            ColoresFactory['guardar'].save(
                colorForm,
                function(data) {
                    if ($scope.hasError(data) == true) {
                        CommonUtility.showErrorMessage(data.error)
                    } else {
                        CommonUtility.showSuccessMessage("El color se guardo correctamente");
                    }
                });
        }

    $scope.formatearFechas = function(data) {

        for (var i = 0; i < data.length; i++) {

            var tarea = data[i];

            // Estado visual del checkbox
            tarea.checked =
                (tarea.estado == "C");

            if (tarea.fecha) {

                var partes =
                    tarea.fecha.split("-");

                tarea.fechaFormateada =
                    parseInt(partes[2], 10)
                    + "/"
                    + parseInt(partes[1], 10)
                    + "/"
                    + partes[0];
            }
        }

        return data;
    };

     $scope.completarTarea = function(tarea) {

         CommonUtility.showWait();

         var objTarea = angular.copy(tarea);

         objTarea.fechaFormateada =
             new Date(
                 tarea.fecha + "T00:00:00"
             ).getTime();

         delete objTarea.checked;

         objTarea.estado =
             (tarea.estado == "A")
                 ? "C"
                 : "A";

     TareasFactory['updateEstado'](
         objTarea,
         function(data) {

             TareasFactory.queryPanel({
                 idModel: CommonUtility.getUserId()
             }, function(data) {

                 $scope.tareas =
                     $scope.formatearFechas(data);
                 $scope.separarTareas();

                 CommonUtility.closeWait();
             });
         }
     );
     };

       $scope.getEventsToday = function() {

           var cantidad = 0;

           if (!$scope.tareas) {
               return cantidad;
           }

           var hoy = new Date();

           for (var i = 0; i < $scope.tareas.length; i++) {

               var fechaTarea = new Date(
                   $scope.tareas[i].fecha
               );

               if (
                   fechaTarea.getDate() == hoy.getDate() &&
                   fechaTarea.getMonth() == hoy.getMonth() &&
                   fechaTarea.getFullYear() == hoy.getFullYear()
               ) {
                   cantidad++;
               }
           }

           return cantidad;
       };

        $scope.doClickMenuItem = function(itemId) {
            setTimeout(function() {
                document.getElementById("menuItem_" + itemId).click();
            }, 300)
        }

        $scope.novedadesSinFirma = function() {
            $state.go("novedadesSinFirmar");
        }

        $scope.firmaNovedades = function() {
            $state.go("firmaNovedades");
        }

        $scope.doCallDinamico = function(call) {
            $scope.utility.showWait()
            GapFactory["gapDinamico"].query({
                sessionId: $scope.utility.getSessionId()
            }, {
                call: call
            }, function(data) {
                $scope.utility.closeWait()
                if ($scope.hasError(data)) {
                    $scope.utility.showErrorMessage(data.error);
                } else {
                    data.call = call; //hack para que se actualice la data por mas que sea la misma.
                    $state.go("gapPrincipal", {
                        data: data
                    });
                }
            })
        }

        $scope.doCallDinamicoBusqueda = function(call) {
            $scope.utility.showWait()
            GapFactory["gapDinamicoBusqueda"].query({
                sessionId: $scope.utility.getSessionId()
            }, {
                call: call
            }, function(data) {
                $scope.utility.closeWait()
                $state.go("gapEdicion", {
                    data: data
                });
            })
        }

        $scope.doCallAdmNovedades = function(call) {
            $scope.utility.showWait()
            AdmNovedadesFactory["list"].query({
                sessionId: $scope.utility.getSessionId()
            }, {
                call: call
            }, function(data) {
                $scope.utility.closeWait()
                $state.go("admNovedades", {
                    data: data
                });
            })
        }

        $scope.doCallAdmNovedadesMedicas = function(call) {
            $scope.utility.showWait()
            AdmNovedadesFactory["list"].query({
                sessionId: $scope.utility.getSessionId()
            }, {
                call: call
            }, function(data) {
                $scope.utility.closeWait()
                $state.go("admNovedadesMedicas", {
                    data: data
                });
            })
        }

        $scope.isHome = function() {
            if ($scope.mostrarPortales == true) {
                return false
            } else {
                return true
            }
        }

        $scope.isMostrarMenu = function() {
            if ($scope.utility.getMenuLateralVisibility() == true) {
                return true
            } else {
                return false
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
       $scope.$on("actualizarTareasDashboard", function() {

           TareasFactory.queryPanel({
               idModel: CommonUtility.getUserId()
           }, function(data) {

               $scope.tareas =
                   $scope.formatearFechas(data);

               // IMPORTANTE:
               // vuelve a generar TAREAS DEL DIA y OTRAS TAREAS
               $scope.separarTareas();

               // Actualiza también el contador del dashboard
               $scope.cargarCantidadTareasHoy();
           });
       });


        $scope.cargarCantidadTareasHoy = function() {

            $http.get(
                baseUrl
                + "/tareas/cantidadHoy/"
                + CommonUtility.getUserId()
            ).then(
                function(response) {
                    $scope.cantidadTareasHoy = response.data;
                }
            );
        };
$scope.separarTareas = function() {

    $scope.tareasHoy = [];
    $scope.tareasUltimaSemana = [];
    $scope.tareasMes = [];
    $scope.tareasMesSiguiente = [];

    $scope.totalTareasMes = 0;
    $scope.tareasCompletadasMes = 0;
    $scope.porcentajeTareasMes = 0;

    var hoy = new Date();
    hoy.setHours(0, 0, 0, 0);

    /*
     * Hace 7 días.
     */
    var haceUnaSemana = new Date(hoy);
    haceUnaSemana.setDate(
        haceUnaSemana.getDate() - 7
    );

    /*
     * Primer día del mes actual.
     */
    var inicioMesActual = new Date(
        hoy.getFullYear(),
        hoy.getMonth(),
        1
    );

    /*
     * Primer día del mes siguiente.
     */
    var inicioMesSiguiente = new Date(
        hoy.getFullYear(),
        hoy.getMonth() + 1,
        1
    );

    /*
     * Primer día del mes posterior al siguiente.
     */
    var finMesSiguiente = new Date(
        hoy.getFullYear(),
        hoy.getMonth() + 2,
        1
    );


    for (var i = 0; i < $scope.tareas.length; i++) {

        var tarea = $scope.tareas[i];

        if (!tarea.fecha) {
            continue;
        }

        /*
         * tarea.fecha viene YYYY-MM-DD.
         */
        var partes =
            tarea.fecha.split("-");

        var fechaTarea = new Date(
            parseInt(partes[0], 10),
            parseInt(partes[1], 10) - 1,
            parseInt(partes[2], 10)
        );

        fechaTarea.setHours(0, 0, 0, 0);


        /*
         * AVANCE DEL MES ACTUAL
         */
        if (
            fechaTarea >= inicioMesActual &&
            fechaTarea < inicioMesSiguiente
        ) {

            if (
                tarea.estado == "A" ||
                tarea.estado == "C"
            ) {
                $scope.totalTareasMes++;
            }

            if (
                tarea.estado == "C"
            ) {
                $scope.tareasCompletadasMes++;
            }
        }


        /*
         * 1 - HOY
         */
        if (
            fechaTarea.getTime() ==
            hoy.getTime()
        ) {

            $scope.tareasHoy.push(
                tarea
            );

        }

        /*
         * 2 - ÚLTIMA SEMANA
         */
        else if (
            fechaTarea >= haceUnaSemana &&
            fechaTarea < hoy
        ) {

            $scope.tareasUltimaSemana.push(
                tarea
            );

        }

        /*
         * 3 - RESTO DEL MES ACTUAL
         */
        else if (
            fechaTarea >= inicioMesActual &&
            fechaTarea < inicioMesSiguiente
        ) {

            $scope.tareasMes.push(
                tarea
            );

        }

        /*
         * 4 - MES SIGUIENTE
         */
        else if (
            fechaTarea >= inicioMesSiguiente &&
            fechaTarea < finMesSiguiente
        ) {

            $scope.tareasMesSiguiente.push(
                tarea
            );

        }
    }


    /*
     * PORCENTAJE DE AVANCE DEL MES
     */
    if (
        $scope.totalTareasMes > 0
    ) {

        $scope.porcentajeTareasMes =
            Math.round(
                (
                    $scope.tareasCompletadasMes
                    * 100
                )
                /
                $scope.totalTareasMes
            );

    } else {

        $scope.porcentajeTareasMes = 0;

    }

};
      $scope.abrirAvance = function(tarea) {

          $scope.avance = {
              tareaId: tarea.id,
              avance: ""
          };

          $scope.archivosAvance = [];
          $scope.avancesTarea = [];

          var inputArchivo =
              document.getElementById("archivoAvance");

          if (inputArchivo) {
              inputArchivo.value = "";
          }

          // Abrimos el modal
          $('#modalAvance').modal({
              show: true
          });

          // Buscamos los avances existentes de la tarea
          $http.get(
              baseUrl
              + "/tareas/"
              + tarea.id
              + "/avances"
          ).then(
              function(response) {

                  $scope.avancesTarea =
                      response.data;

                  console.log(
                      "Avances de la tarea:",
                      $scope.avancesTarea
                  );

              },
              function(error) {

                  console.error(
                      "Error al obtener los avances:",
                      error
                  );

                  CommonUtility.showErrorMessage(
                      "No se pudieron obtener los avances de la tarea."
                  );
              }
          );
      };
    $scope.guardarAvance = function() {

        var formData = new FormData();

        formData.append(
            "tareaId",
            $scope.avance.tareaId
        );

        formData.append(
            "usuarioId",
            CommonUtility.getUserId()
        );

        formData.append(
            "avance",
            $scope.avance.avance
        );


        /*
         * Agregamos TODOS los archivos
         * acumulados en el modal.
         */
        for (var i = 0; i < $scope.archivosAvance.length; i++) {

            formData.append(
                "archivo" + i,
                $scope.archivosAvance[i]
            );
        }


        CommonUtility.showWait();

        $http.post(
            baseUrl + "/tareas/avance",
            formData,
            {
                transformRequest: angular.identity,
                headers: {
                    "Content-Type": undefined
                }
            }
        ).then(
            function(response) {

                CommonUtility.closeWait();

                CommonUtility.showSuccessMessage(
                    "El avance se guardó correctamente."
                );

                $scope.closeAvance();
            },
            function(error) {

                CommonUtility.closeWait();

                console.error(
                    "Error al guardar avance:",
                    error
                );

                CommonUtility.showErrorMessage(
                    "No se pudo guardar el avance."
                );
            }
        );
    };

 $scope.closeAvance = function() {

     $('#modalAvance').modal('hide');

     $scope.avance = {
         tareaId: null,
         avance: ""
     };

     $scope.archivosAvance = [];

     $('#archivoAvance').val('');
 };

$scope.agregarArchivosAvance = function(files) {

    for (var i = 0; i < files.length; i++) {

        var archivo = files[i];

        var existe = false;

        for (var j = 0; j < $scope.archivosAvance.length; j++) {

            var existente = $scope.archivosAvance[j];

            if (existente.name === archivo.name &&
                existente.size === archivo.size &&
                existente.lastModified === archivo.lastModified) {

                existe = true;
                break;
            }
        }

        if (!existe) {
            $scope.archivosAvance.push(archivo);
        }
    }

    $scope.$apply();

    document.getElementById("archivoAvance").value = "";
};

 $scope.seleccionarArchivosAvance = function() {
     document.getElementById("archivoAvance").click();
 };
$scope.agregarArchivosAvance = function(files) {

    for (var i = 0; i < files.length; i++) {

        var archivo = files[i];

        var existe = false;

        for (var j = 0; j < $scope.archivosAvance.length; j++) {

            var existente = $scope.archivosAvance[j];

            if (existente.name === archivo.name &&
                existente.size === archivo.size &&
                existente.lastModified === archivo.lastModified) {

                existe = true;
                break;
            }
        }

        if (!existe) {
            $scope.archivosAvance.push(archivo);
        }
    }

    $scope.$apply();

    /*
     * Limpiamos el input para permitir
     * volver a seleccionar más archivos.
     */
    document.getElementById("archivoAvance").value = "";
};

         $scope.getUrlDescargaArchivoAvance = function(idArchivo) {

             return baseUrl
                 + "/tareas/avance/archivo/"
                 + idArchivo;
         };
         $scope.getUrlDescargaArchivoTarea = function(idArchivo) {

             return baseUrl
                 + "/tareas/archivo/"
                 + idArchivo;
         };
      $scope.verDetalleTarea = function(tarea) {

          $scope.tareaDetalle = tarea;
          $scope.archivosDetalleTarea = [];

          $http.get(
              baseUrl
              + "/tareas/"
              + tarea.id
              + "/archivos"
          ).then(
              function(response) {

                  $scope.archivosDetalleTarea =
                      response.data;

                  $('#modalDetalleTarea').modal({
                      show: true
                  });
              },
              function(error) {

                  console.error(
                      "Error al obtener archivos de la tarea:",
                      error
                  );

                  CommonUtility.showErrorMessage(
                      "No se pudieron obtener los archivos de la tarea."
                  );
              }
          );
      };
      $scope.cerrarDetalleTarea = function() {

          $('#modalDetalleTarea').modal('hide');

          $scope.tareaDetalle = {};
          $scope.archivosDetalleTarea = [];
      };
        $scope.init();
    });
