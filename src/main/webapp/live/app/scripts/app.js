history.pushState(null, null, location.href);
window.onpopstate = function () {
    console.log("@Afuera")
    //history.go(1);
    // var baz = {baz: true}
    //debugger
    //history.pushState(baz, "unused argument", "#baseState");

};

window.onbeforeunload = function () {
    console.log("Saliendo!!")
    return '';
};

window.onunload = function () {
    const el = document.getElementById("btnSalir");
    el.click();
}

'use strict';

window.app_version = 2.2;

angular
    .module('MaterialApp', [
        'ui.router',
        'ngAnimate',
        'ngSanitize',
        'angular-growl',
        'angular-loading-bar',
        'angular-search-and-select',
        'ngMask',
        angularDragula(angular),
        'dummyService',
        'UsuarioService',
        'UsuarioAccesosService',
        'PerfilService',
        'PortalService',
        'MenuService',
        'MenuPortalService',
        'Alta.Novedad.SeccionPrincipal',
        'Alta.Novedad.SeccionGeneral',
        'Alta.Gap.SeccionPrincipal',
        'Alta.Gap.EdicionListado',
        'Alta.Gap.Edicion',
        'Alta.Gap.Nuevo',
        'Alta.Gap.Dinamico',
        'AltaNovedadUtility',
        'NovedadService',
        'GapService',
        'CommonService',
        'LiquidacionesService',
        'LiquidacionesServiceCierre',
        'LiquidacionesServiceValorizar',
        'LiquidacionesServiceConsultar',
        'LiquidacionesServiceWorkflow',
        'ConceptosService',
        'TablasService',
        'AdmNovedadesService',
        'PatologiasService',
        'VariablesService',
        'ColoresService',
        'IndicadoresService',
        'EventosService',
        'OrgChartService',
        'NotificacionesService',
        'LocalStorageModule',
        'CommonUtility',
        'serviceChat',
        'Common.ChatCtrl',
        'MenuUtility',
        'LookUpUtility',
        //ListadoUtility',
        'SeccionPrincipalMapper',
        'NovedadesSinFirmarMapper',
        'SeccionPeriodoFullMapper',
        'MapperAltaNovedadFactory',
        'Common.LoginCtrl',
        'Model.Seccion',
        'Model.Novedad',
        'Model.EnumKeys',
        'Model.NovedadCommon',
        'SeccionPeriodoMapper',
        'SeccionPeriodoJustificadoMapper',
        'SeccionSeleccionFamiliarMapper',
        'GapPrincipalMapper',
        'PrincipalMapper',
        'GapPrincipalEntityMapper',
        'GapEdicionListMapper',
        'SeccionLicenciaMapper',
        'SeccionDomicilioMapper',
        'NovedadSinFirmarMapper',
        'AgentesMapper',
        'AgenteMapper',
        'GapEdicionMapper',
        'LiquidacionesConsultaLookupMapper',
        'LiquidacionInfoAdicionalMapper',
        'LiquidacionesMapper',
        'ConceptosMapper',
        'LiquidacionesMovMapper',
        'LiquidacionMapper',
        'LiquidacionesCierreMapper',
        'LiquidacionCierreMapper',
        'LiquidacionesValorizarMapper',
        'LiquidacionesMovLookupMapper',
        'LiquidacionesConsultaMapper',
        'LiquidacionesConsultaSeleccionarMapper',
        'ConceptosConceptosMapper',
        'TablasMapper',
        'AdmNovedadesMapper',
        'PatologiasMapper',
        'VariablesMapper',
        'IndicadoresMapper',
        'AdmNovedadesPrincipalMapper',
        'Listado.LiquidacionesConsulta',
        'Edicion.Liquidaciones',
        'Alta.Liquidaciones',
        'Workflow.Liquidaciones',
        'Alta.Concepto.Edicion',
        'Alta.Concepto.Alta',
        'Copiar.Conceptos',
        'Alta.Conceptos',
        'Alta.Tablas',
        'Visualizar.Tablas',
        'Editar.Tablas',
        'Edit.Conceptos',
        'Consulta.LiquidacionInfoAdicional',
        'Listado.Novedad.NovedadesSinFirmar',
        'Listado.Novedad.FirmaNovedades',
        'Listado.Novedad.Agentes',
        'Listado.Novedad.ListadoAbstract',
        'Lista.Portales.listadoAbstractPortales',
        'Listado.Portales.Perfil',
        'Listado.Portales.Portal',
        'Listado.Portales.Menu',
        'Listado.Portales.Usuario',
        'Listado.Liquidaciones',
        'Listado.LiquidacionesMov',
        'Listado.LiquidacionesMovConceptos',
        'Listado.LiquidacionesCierre',
        'Listado.LiquidacionesCierreDefinir',
        'Listado.LiquidacionesValorizar',
        'Listado.LiquidacionesConsultaSeleccionar',
        'Listado.Historia',
        'Listado.Tablas',
        'Listado.Conceptos',
        'Listado.Adm.Novedades',
        'Listado.Patologias',
        'Listado.Variables',
        'Listado.Indicadores',
        'Listado.Tareas',
        'Calendar',
        'OrgChart',
        'Model.ListadoData',
        'Model.MenuData',
        'Model.Gap',
        'Model.Concepto',
        'Model.ConceptoAlta',
        'ServicioService',
        'Common.Cors.Iframe',
        'Consulta.Novedades',
        'ServicioDocumentoNovedad',
        'ServicioLegajoFotos',
        'ServicioDocumentoPatologia'
    ])


    .config(function ($stateProvider, $urlRouterProvider, $provide, $httpProvider) {
        // $mdThemingProvider.theme('success-toast');
        // $mdThemingProvider.theme('error-toast');

        $provide.factory('myHttpInterceptor', function ($q, $injector) {
            return {
                request: function (config) {
                    if (!config.url.includes('common/logSession')
                    && !config.url.includes('common/out')
                    && !config.url.includes('common/confirmarYSalir')
                    && !config.url.includes('portales/notificaciones')
                    && !config.url.includes('cleanSessionInactiva')
                    && !config.url.includes('chequearValorizar')
                    && (config.method == 'GET' || config.method == 'POST)')) {
                        const common = $injector.get('CommonFactory');
                        const util = $injector.get('CommonUtility');

                        if(util.getConexionId()) {
                            common.logSession.save({ sessionId: util.getSessionId(), conexionId: util.getConexionId() }, function (data) {
                                console.log("log session success!")
                            })
                        }
                    }
                    return config;
                },
                response: function (response) {
                    // Esto para evitar que lo haga cuando es un .html o una imagen
                    if (response.headers()['content-type'] === "application/json;charset=UTF-8") {
                        // Validate response, if not ok reject
                        var data = response.data;
                        var $state = $injector.get('$state');
                        if (data != null && data != "") {
                            if (data.error != null && data.error != "" && data.error == "Sesion Invalida") {

                                //Esto esta en un utiitario,pero no se puede acceder desde aca
                                setTimeout(function () {
                                    $("body").removeClass("ngdialog-open");
                                    $(".prueba").remove();
                                }, 1000);

                                $state.go("login", { data: "Sesion Invalida" });
                                return $q.reject(response);
                            } else if (data.error != null && data.error != "" && data.error == "Registro en uso,intente mas tarde") {
                                var common = $injector.get('CommonFactory');
                                var util = $injector.get('CommonUtility');
                                //Nos llega el mensaje de Bloqueo,hay que mandar un Enter para desbloquear
                                common.enter.query({
                                    sessionId: util.getSessionId()
                                }, function (data) {
                                    util.closeWait()

                                })

                            }
                        }

                    }
                    return response;
                },
                responseError: function (response) {
                    // do something on error
                    return $q.reject(response);
                }
            };
        });

        $httpProvider.interceptors.push('myHttpInterceptor');

        $urlRouterProvider.when('/dashboard', '/dashboard/home');
        //$urlRouterProvider.otherwise('/dashboard/home');
        var parent = "dashboard"
        console.log("LOCATION ", location)
        if (location.hash.startsWith("#/iframe")) {
            parent = null
        }

        $stateProvider
            .state('base', {
                abstract: true,
                url: '',
                templateUrl: 'views/base.html?v=' + window.app_version
                //controller: 'DashboardCtrl'
            })

            .state('login', {
                url: '/login',
                parent: 'base',
                params: { data: null },
                templateUrl: 'views/pages/login.html?v=' + window.app_version,
                controller: 'loginCtrl'
            })

            .state('signup', {
                url: '/signup',
                parent: 'base',
                templateUrl: 'views/pages/signup.html?v=' + window.app_version,
                controller: 'LoginCtrl'
            })

            .state('404', {
                url: '/404-page',
                parent: 'base',
                templateUrl: 'views/pages/404-page.html?v=' + window.app_version
            })

            .state('dashboard', {
                url: '/dashboard',
                params: { mostrarPortales: null, mostrarPaneles: null },
                parent: 'base',
                templateUrl: 'views/layouts/dashboard.html?v=' + window.app_version,
                controller: 'DashboardCtrl'
            })

            .state('home', {
                url: '/home',
                parent: 'dashboard',
                params: { mostrarPortales: null, mostrarPaneles: null },
                templateUrl: 'views/pages/home.html?v=' + window.app_version
            })

            .state('altaNovedadSeccionPrincipal', {
                url: '/altaNovedadSeccionPrincipal',
                parent: 'dashboard',
                params: { data: null },
                templateUrl: 'views/pages/novedad/alta/seccionPrincipal.html?v=' + window.app_version,
                controller: 'altaSeccionPrincipalCtrl'
            })

            .state('altaNovedadSeccionGeneral', {
                url: '/altaNovedadSeccionGeneral',
                parent: 'dashboard',
                params: { novedad: null },
                templateUrl: 'views/pages/novedad/alta/seccionGeneral.html?v=' + window.app_version,
                controller: 'altaSeccionGeneralCtrl'
            })

            .state('novedadesSinFirmar', {
                url: '/novedadesSinFirmar',
                parent: 'dashboard',
                templateUrl: 'views/pages/novedad/listados/novedadesSinFirmar.html?v=' + window.app_version,
                controller: 'novedadesSinFirmarCtrl'
            })

            .state('firmaNovedades', {
                url: '/firmaNovedades',
                parent: 'dashboard',
                templateUrl: 'views/pages/novedad/listados/firmaNovedades.html?v=' + window.app_version,
                controller: 'firmaNovedadesCtrl'
            })

            .state('agentes', {
                url: '/agentes',
                params: { data: null },
                parent: 'dashboard',
                templateUrl: 'views/pages/novedad/listados/agentes.html?v=' + window.app_version,
                controller: 'agentesCtrl'
            })

            .state('gapPrincipal', {
                url: parent,
                parent: 'dashboard',
                params: { data: null },
                templateUrl: 'views/pages/gap/principal.html?v=' + window.app_version,
                controller: 'seccionPrincipalCtrl'
            })

            .state('gapHistoria', {
                url: '/gapHistoria',
                parent: 'dashboard',
                params: { data: null },
                templateUrl: 'views/pages/gap/historiaList.html?v=' + window.app_version,
                controller: 'historiaCtrl'
            })
            .state('gapHistoriaVisualizar', {
                url: '/gapHistoriaVisualizar',
                parent: 'dashboard',
                params: { data: null },
                templateUrl: 'views/pages/gap/historiaVisualizar.html?v=' + window.app_version,
                controller: 'historiaCtrl'
            })

            .state('admNovedades', {
                url: '/admNovedades',
                parent: 'dashboard',
                params: { data: null },
                templateUrl: 'views/pages/admNovedades/admNovedades.html?v=' + window.app_version,
                controller: 'admNovedadesCtrl'
            })

            .state('consultaNovedades', {
                url: '/consultaNovedades',
                parent: 'dashboard',
                params: { data: null },
                templateUrl: 'views/pages/admNovedades/consultaNovedades.html?v=' + window.app_version,
                controller: 'consultaNovedadesCtrl'
            })

            .state('admNovedadesMedicas', {
                url: '/admNovedadesMedicas',
                parent: 'dashboard',
                params: { data: null },
                templateUrl: 'views/pages/admNovedades/admNovedadesMedicas.html?v=' + window.app_version,
                controller: 'admNovedadesCtrl'
            })

            .state('consultaNovedadesMedicas', {
                url: '/consultaNovedadesMedicas',
                parent: 'dashboard',
                params: { data: null },
                templateUrl: 'views/pages/admNovedades/consultaNovedadesMedicas.html?v=' + window.app_version,
                controller: 'consultaNovedadesCtrl'
            })

            .state('patologias', {
                url: '/patologias',
                parent: parent,
                params: { data: null },
                templateUrl: 'views/pages/patologias/patologias.html?v=' + window.app_version,
                controller: 'patologiasCtrl'
            })

            .state('variables', {
                url: '/variables',
                parent: parent,
                params: { data: null },
                templateUrl: 'views/pages/general/variables.html?v=' + window.app_version,
                controller: 'variablesCtrl'
            })

            .state('liquidacionesMov', {
                url: '/liquidacionesMov',
                parent: 'dashboard',
                params: { data: null },
                templateUrl: 'views/pages/liquidacionesMov/liquidacionesMov.html?v=' + window.app_version,
                controller: 'liquidacionesMovCtrl'
            })

            .state('liquidacionesConsulta', {
                url: '/liquidacionesConsulta',
                parent: 'dashboard',
                params: { data: null },
                templateUrl: 'views/pages/liquidaciones/liquidacionesConsulta.html?v=' + window.app_version,
                controller: 'liquidacionesConsultaCtrl'
            })

            .state('liquidacionesMovConceptos', {
                url: '/liquidacionesMovConceptos',
                parent: 'dashboard',
                params: { data: null },
                templateUrl: 'views/pages/liquidacionesMov/liquidacionesMovConceptos.html?v=' + window.app_version,
                controller: 'liquidacionesMovConceptosCtrl'
            })

            .state('liquidaciones', {
                url: '/liquidaciones',
                parent: parent,
                params: { data: null },
                templateUrl: 'views/pages/liquidaciones/liquidaciones.html?v=' + window.app_version,
                controller: 'liquidacionesCtrl'
            })
            .state('tableroDirector', {
                url: '/tableroDirector',
                parent: parent,
                  params: {
                        data: null,
                        mes: null,
                        anio: null
                    },
                templateUrl: 'views/pages/tableroDirector/tableroDirector.html?v=' + window.app_version,
                controller: 'tableroDirectorCtrl'

            })
            .state('liquidacionesEdicion', {
                url: '/liquidacionesEdicion',
                parent: parent,
                params: { data: null },
                templateUrl: 'views/pages/liquidaciones/liquidacionesEdicion.html?v=' + window.app_version,
                controller: 'liquidacionEdicionCtrl'
            })

            .state('liquidacionesAlta', {
                url: '/liquidacionesAlta',
                parent: 'dashboard',
                params: { data: null },
                templateUrl: 'views/pages/liquidaciones/liquidacionesAlta.html?v=' + window.app_version,
                controller: 'liquidacionAltaCtrl'
            })

            .state('liquidacionesVisualizar', {
                url: '/liquidacionesVisualizar',
                parent: 'dashboard',
                params: { data: null },
                templateUrl: 'views/pages/liquidaciones/liquidacionesVisualizar.html?v=' + window.app_version,
                controller: 'liquidacionEdicionCtrl'
            })

            .state('liquidacionInfo', {
                url: '/liquidacionInfo',
                parent: 'dashboard',
                params: { data: null },
                templateUrl: 'views/pages/liquidaciones/liquidacionInfo.html?v=' + window.app_version,
                controller: 'liquidacionInfoAdicionalCtrl'
            })

            .state('edicionConcepto', {
                url: '/edicionConcepto',
                parent: 'dashboard',
                params: { form: null },
                templateUrl: 'views/pages/liquidaciones/edicionConcepto.html?v=' + window.app_version,
                controller: 'edicionConceptoCtrl'
            })

            .state('altaConcepto', {
                url: '/altaConcepto',
                parent: 'dashboard',
                params: { data: null },
                templateUrl: 'views/pages/liquidaciones/altaConcepto.html?v=' + window.app_version,
                controller: 'altaConceptoCtrl'
            })

            .state('liquidacionesCierre', {
                url: '/liquidacionesCierre',
                parent: 'dashboard',
                params: { data: null },
                templateUrl: 'views/pages/liquidaciones/liquidacionesCierre.html?v=' + window.app_version,
                controller: 'liquidacionesCierreCtrl'
            })

            .state('liquidacionesCierreDefinir', {
                url: '/liquidacionesCierreDefinir',
                parent: 'dashboard',
                params: { data: null },
                templateUrl: 'views/pages/liquidaciones/liquidacionesCierreDefinir.html?v=' + window.app_version,
                controller: 'liquidacionesCierreDefinirCtrl'
            })

            .state('liquidacionesValorizar', {
                url: '/liquidacionesValorizar',
                parent: 'dashboard',
                params: { data: null },
                templateUrl: 'views/pages/liquidaciones/liquidacionesValorizar.html?v=' + window.app_version,
                controller: 'liquidacionesValorizarCtrl'
            })

            .state('LiquidacionesConsultaSeleccionar', {
                url: '/liquidacionesConsultaSeleccionar',
                parent: 'dashboard',
                params: { data: null },
                templateUrl: 'views/pages/liquidaciones/liquidacionesConsultaSeleccionar.html?v=' + window.app_version,
                controller: 'liquidacionesConsultaSeleccionarCtrl'
            })

            .state('liquidacionWorkflow', {
                url: '/liquidacionWorkflow',
                parent: 'dashboard',
                params: { data: null },
                templateUrl: 'views/pages/liquidaciones/liquidacionWorkflow.html?v=' + window.app_version,
                controller: 'liquidacionWorkflowCtrl'
            })

            .state('gapEdicion', {
                url: '/gapEdicion',
                parent: parent,
                params: { form: null },
                templateUrl: 'views/pages/gap/edicion.html?v=' + window.app_version,
                controller: 'edicionCtrl'
            })

            .state('gapNuevo', {
                url: '/gapNuevo',
                parent: parent,
                params: { form: null },
                templateUrl: 'views/pages/gap/new.html?v=' + window.app_version,
                controller: 'nuevoCtrl'
            })

            .state('gapDinamico', {
                url: '/gapDinamico',
                parent: 'dashboard',
                controller: 'gapDinamicoCtrl',
                templateUrl: 'views/pages/gap/gapDinamico.html?v=' + window.app_version
            })

            .state('gapListadoEdicion', {
                url: '/gapListadoEdicion',
                parent: parent,
                params: { form: null },
                templateUrl: 'views/pages/gap/edicionList.html?v=' + window.app_version,
                controller: 'edicionListadoCtrl'
            })

            .state('conceptos', {
                url: '/conceptos',
                parent: 'dashboard',
                params: { data: null },
                templateUrl: 'views/pages/conceptos/conceptos.html?v=' + window.app_version,
                controller: 'conceptosCtrl'
            })

            .state('conceptosNew', {
                url: '/nuevoConcepto',
                parent: 'dashboard',
                params: { data: null },
                templateUrl: 'views/pages/conceptos/conceptosNew.html?v=' + window.app_version,
                controller: 'conceptosNewCtrl'
            })

            .state('conceptosCopiar', {
                url: '/copiarConcepto',
                parent: 'dashboard',
                params: { data: null },
                templateUrl: 'views/pages/conceptos/conceptosCopy.html?v=' + window.app_version,
                controller: 'conceptosCopyCtrl'
            })

            .state('conceptosEditar', {
                url: '/editarConcepto',
                parent: 'dashboard',
                params: { data: null },
                templateUrl: 'views/pages/conceptos/conceptosEdit.html?v=' + window.app_version,
                controller: 'conceptosEditCtrl'
            })

            .state('crearTabla', {
                url: '/crearTabla',
                parent: 'dashboard',
                params: { data: null },
                templateUrl: 'views/pages/conceptos/conceptosCrearTabla.html?v=' + window.app_version,
                controller: 'conceptosTablasCtrl'
            })

            .state('tablasNew', {
                url: '/nuevaTabla',
                parent: 'dashboard',
                params: { data: null },
                templateUrl: 'views/pages/conceptos/tablasNew.html?v=' + window.app_version,
                controller: 'tablasNewCtrl'
            })

            .state('tablasVisualizar', {
                url: '/visualizarTabla',
                parent: 'dashboard',
                params: { data: null },
                templateUrl: 'views/pages/conceptos/tablasVisualizar.html?v=' + window.app_version,
                controller: 'tablasVisualizarCtrl'
            })

            .state('tablasEditar', {
                url: '/editarTabla',
                parent: 'dashboard',
                params: { data: null },
                templateUrl: 'views/pages/conceptos/tablasEditar.html?v=' + window.app_version,
                controller: 'tablasEditarCtrl'
            })

            .state('listadoDummy', {
                url: '/listadoDummy',
                parent: 'dashboard',
                templateUrl: 'views/pages/dashboard/listadoDummy.html?v=' + window.app_version
            })

            .state('listadoUsuario', {
                url: '/listadoUsuario',
                parent: 'dashboard',
                templateUrl: 'views/pages/portales/listadoUsuario.html?v=' + window.app_version
            })

            .state('listadoPerfil', {
                url: '/listadoPerfil',
                parent: 'dashboard',
                templateUrl: 'views/pages/portales/listadoPerfil.html?v=' + window.app_version
            })

            .state('listadoPortal', {
                url: '/listadoPortal',
                parent: 'dashboard',
                templateUrl: 'views/pages/portales/listadoPortal.html?v=' + window.app_version
            })

            .state('listadoMenu', {
                url: '/listadoMenu',
                parent: 'dashboard',
                templateUrl: 'views/pages/portales/listadoMenu.html?v=' + window.app_version
            })

            .state('orgChart', {
                url: '/orgChart',
                parent: 'dashboard',
                templateUrl: 'views/pages/general/orgChart.html?v=' + window.app_version,
                controller: 'orgchartCtrl'
            })

            .state('indicadores', {
                url: '/indicadores',
                parent: 'dashboard',
                templateUrl: 'views/pages/general/indicadores.html?v=' + window.app_version,
                controller: 'indicadoresCtrl'
            })

            .state('calendar', {
                url: '/calendar',
                parent: 'dashboard',
                templateUrl: 'views/pages/general/calendar.html?v=' + window.app_version,
                controller: 'calendarCtrl'
            })

            .state('tareas', {
                url: '/tareas',
                parent: 'dashboard',

                params: {
                        modoConsultaDirector: false,
                        equipoId: null,
                        mes: null,
                        anio: null
                    },
                templateUrl: 'views/pages/general/tareas.html?v=' + window.app_version,
                controller: 'tareasCtrl'
            })

            .state('iframe', {
                url: '/iframe/:call/:user/:pass/:session',
                controller: 'iframeCtrl',
            })

    }).run(function ($rootScope, $location, $state, $injector) {
        //Bind the `$locationChangeSuccess` event on the rootScope, so that we dont need to
        //bind in induvidual controllers.

        $rootScope.$on('$locationChangeSuccess', function () {
            $rootScope.actualLocation = $location.absUrl();
            //console.log(arguments)
            //console.log($state)
        });
        $rootScope.$on('$stateChangeSuccess', function (ev, to, toParams, from, fromParams) {
            console.log("ENTRA", to)
            var util = $injector.get('CommonUtility');
            util.setLocationOld(to.name);
            $rootScope.to = to
            $rootScope.from = from
        });
        $rootScope.$on('$locationChangeStart', function (event, newUrl, oldUrl) {
            //console.log($state)
            if ($state.current.name != "") {
                if ($rootScope.from.name != "login") {
                    if ($rootScope.to != null && $rootScope.to.name != "login") {
                        event.preventDefault()
                    }
                }
            }

            //if(!allowed /* inject your logic here */) {
            // event.preventDefault();
            //}

        });
        /* $rootScope.$watch(function () {return $location.absUrl()}, function (newLocation, oldLocation) {
            if($rootScope.actualLocation === newLocation) {
              //$location.replace();
              //$state.go('login');


            }
        });*/
    });
