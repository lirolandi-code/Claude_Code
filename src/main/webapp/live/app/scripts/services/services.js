'use strict';
var baseUrl = location.protocol + '//' + location.hostname + ':' + location.port + '/Sv_Web';
var urlCambioClave = " http://190.210.101.237:8058/cambiarpass.php"

var services = angular.module('dummyService', ['ngResource'])
var serviceUsuario = angular.module('UsuarioService', ['ngResource'])
var serviceNovedad = angular.module('NovedadService', ['ngResource'])
var serviceGap = angular.module('GapService', ['ngResource'])
var serviceLiquidaciones = angular.module('LiquidacionesService', ['ngResource'])
var serviceLiquidacionesCierre = angular.module('LiquidacionesServiceCierre', ['ngResource'])
var serviceLiquidacionesValorizar = angular.module('LiquidacionesServiceValorizar', ['ngResource'])
var serviceLiquidacionesConsulta = angular.module('LiquidacionesServiceConsultar', ['ngResource'])
var serviceLiquidacionesWorkflow = angular.module('LiquidacionesServiceWorkflow', ['ngResource'])
var serviceConceptos = angular.module('ConceptosService', ['ngResource'])
var serviceTablas = angular.module('TablasService', ['ngResource'])
var serviceAdmNovedades = angular.module('AdmNovedadesService', ['ngResource'])
var servicePatologias = angular.module('PatologiasService', ['ngResource'])
var serviceVariables = angular.module('VariablesService', ['ngResource'])
var serviceColores = angular.module('ColoresService', ['ngResource'])
var serviceIndicadores = angular.module('IndicadoresService', ['ngResource'])
var serviceEventos = angular.module('EventosService', ['ngResource'])
var serviceOrgChart = angular.module('OrgChartService', ['ngResource'])
var serviceNotificaciones = angular.module('NotificacionesService', ['ngResource'])

//Portales
var servicePerfil = angular.module('PerfilService', ['ngResource'])
var servicePortal = angular.module('PortalService', ['ngResource'])
var serviceMenu = angular.module('MenuService', ['ngResource'])
var serviceUsuario = angular.module('UsuarioService', ['ngResource'])
var serviceUsuarioAccesos = angular.module('UsuarioAccesosService', ['ngResource'])
var serviceMenuPortal = angular.module('MenuPortalService', ['ngResource'])


var serviceCommon = angular.module('CommonService', ['ngResource'])

var ServicioService = angular.module('ServicioService', ['ngResource'])

var serviceDocumentoNovedades = angular.module('ServicioDocumentoNovedad', ['ngResource'])
var serviceLegajoFoto = angular.module('ServicioLegajoFotos', ['ngResource'])
var serviceDocumentoPatologia = angular.module('ServicioDocumentoPatologia', ['ngResource'])


services.urlComplete = baseUrl + '/dummyController.php';
serviceCommon.urlComplete = baseUrl + '/connectToNovedades';

//Portales

services.factory('DummyFactory', function ($resource) {
    return $resource(services.urlComplete, { id: '@id' }, {
        query: { method: 'GET', isArray: true },
        save: { method: 'POST' },
        update: { method: 'PUT' }
    })
});


serviceMenuPortal.factory('MenuPortalFactory', function ($resource) {
    return $resource(baseUrl + "/portales/menuByPortal/:idPortal", { idPortal: '@idPortal' }, {
        query: { method: 'GET', isArray: false }

    })
});
servicePerfil.factory('PerfilFactory', function ($resource) {
    return $resource(baseUrl + "/portales/perfil/:idModel", { idModel: '@idModel' }, {
        query: { method: 'GET', isArray: true },
        queryById: { method: 'GET', isArray: false },
        delete: { url: baseUrl + "/portales/delete/perfil/:idModel", method: 'GET', isArray: false },
        save: { method: 'POST' },
        update: { method: 'PUT' },
        create: { url: baseUrl + "/portales/create/perfil", method: 'GET' }

    })
});

servicePortal.factory('PortalFactory', function ($resource) {
    return $resource(baseUrl + "/portales/portal/:idModel", { idModel: '@idModel' }, {
        query: { method: 'GET', isArray: true },
        queryById: { method: 'GET', isArray: false },
        delete: { url: baseUrl + "/portales/delete/portal/:idModel", method: 'GET', isArray: false },
        save: { method: 'POST' },
        update: { method: 'PUT' },
        create: { url: baseUrl + "/portales/create/portal", method: 'GET' }

    })
});


serviceMenu.factory('MenuFactory', function ($resource) {
    return $resource(baseUrl + "/portales/menu/:idModel", { idModel: '@idModel' }, {
        query: { method: 'GET', isArray: true },
        queryById: { method: 'GET', isArray: false },
        delete: { url: baseUrl + "/portales/delete/menu/:idModel", method: 'GET', isArray: false },
        save: { method: 'POST' },
        update: { method: 'PUT' },
        create: { url: baseUrl + "/portales/create/menu", method: 'GET' }

    })
});

serviceUsuario.factory('UsuarioFactory', function ($resource) {
    return $resource(baseUrl + "/portales/usuario/:idModel", { idModel: '@idModel' }, {
        query: { method: 'GET', isArray: true },
        queryById: { method: 'GET', isArray: false },
        delete: { url: baseUrl + "/portales/delete/usuario/:idModel", method: 'GET', isArray: false },
        save: { method: 'POST' },
        update: { method: 'PUT' },
        create: { url: baseUrl + "/portales/create/usuario", method: 'GET' }
    })
});

serviceUsuarioAccesos.factory('UsuarioAccesosFactory', function ($resource) {
    return {
        alta: $resource(baseUrl + "/usuarioAccesos/alta/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        listado: $resource(baseUrl + "/usuarioAccesosVista/listado/:portalId/:userId", { portalId: '@portalId' }, { userId: '@userId' }, {
            query: { method: 'GET', isArray: true }
        })
    }
});

serviceNovedad.factory('NovedadFactory', function ($resource) {
    return {
        altaNovedad: $resource(baseUrl + "/novedad/save/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        periodoFull: $resource(baseUrl + "/novedad/rangoHoras/save/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        periodo: $resource(baseUrl + "/novedad/periodo/save/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        periodoJustificado: $resource(baseUrl + "/novedad/periodoJustificado/save/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        periodoJustificadoConLeyenda: $resource(baseUrl + "/novedad/periodoJustificadoConLeyenda/save/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        domicilio: $resource(baseUrl + "/novedad/domicilio/save/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        search: $resource(baseUrl + "/novedad/search/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        pantallaPrincipal: $resource(baseUrl + "/novedad/nueva/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        continue: $resource(baseUrl + "/novedad/continue/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        continueFirmaNovedad: $resource(baseUrl + "/novedad/firmaNovedades/continue/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        return: $resource(baseUrl + "/novedad/return/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        returnSeccion: $resource(baseUrl + "/novedad/returnSeccion/:sessionId/:seccionId", { sessionId: '@sessionId', seccionId: '@seccionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        lookup: $resource(baseUrl + "/novedad/lookup/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        listNovedadSinFirmar: $resource(baseUrl + "/novedad/novedadesSinFirmar/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        listFirmaNovedad: $resource(baseUrl + "/novedad/firmaNovedades/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        getNovedadSinFirmar: $resource(baseUrl + "/novedad/novedadesSinFirmar/view/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'POST', isArray: false }
        }),
        getFirmaNovedad: $resource(baseUrl + "/novedad/firmaNovedades/view/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'POST', isArray: false }
        }),
        deleteNovedadSinFirmar: $resource(baseUrl + "/novedad/novedadesSinFirmar/delete/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'POST', isArray: false }
        }),
        deleteFirmaNovedad: $resource(baseUrl + "/novedad/firmaNovedades/delete/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'POST', isArray: false }
        }),
        paginateNovedadesSinFirma: $resource(baseUrl + "/novedad/novedadesSinFirmar/paginate/:paginateType/:sessionId", { sessionId: '@sessionId', paginateType: '@paginateType' }, {
            query: { method: 'GET', isArray: false }
        }),
        paginateAgentes: $resource(baseUrl + "/novedad/agentes/paginate/:paginateType/:sessionId", { sessionId: '@sessionId', paginateType: '@paginateType' }, {
            query: { method: 'GET', isArray: false }
        }),
        seleccionAgente: $resource(baseUrl + "/novedad/seleccionAgente/save/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        seleccionLicencia: $resource(baseUrl + "/novedad/licencia/save/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        seleccionFamiliar: $resource(baseUrl + "/novedad/familiar/save/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        deleteMultiple: $resource(baseUrl + "/novedad/deleteMultiple/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        })
    }
})

serviceGap.factory('GapFactory', function ($resource) {
    return {
        listPrincipal: $resource(baseUrl + "/gap/principal/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        principalNext: $resource(baseUrl + "/gap/principal/paginate/:paginateType/:sessionId", { sessionId: '@sessionId', paginateType: '@paginateType' }, {
            query: { method: 'GET', isArray: false }
        }),
        lookupPrincipal: $resource(baseUrl + "/gap/principal/lookup/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        lookupPrincipalPaginate: $resource(baseUrl + "/gap/principal/lookup/paginate/:paginateType/:sessionId", { sessionId: '@sessionId', paginateType: '@paginateType' }, {
            query: { method: 'GET', isArray: false }
        }),
        lookupPrincipalSearch: $resource(baseUrl + "/gap/principal/lookup/search/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        lookupPrincipalSeleccion: $resource(baseUrl + "/gap/principal/lookup/seleccion/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        getEntity: $resource(baseUrl + "/gap/principal/seleccion/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        siguienteFormulario: $resource(baseUrl + "/gap/formulario/siguiente/:sessionId", { sessionId: '@sessionId', paginateType: '@paginateType' }, {
            query: { method: 'GET', isArray: false }
        }),
        siguienteSaveFormulario: $resource(baseUrl + "/gap/formulario/siguiente/save/:sessionId", { sessionId: '@sessionId', paginateType: '@paginateType' }, {
            query: { method: 'POST', isArray: false }
        }),
        gapDinamico: $resource(baseUrl + "/gap/dinamico/:sessionId", { sessionId: '@sessionId', paginateType: '@paginateType' }, {
            query: { method: 'POST', isArray: false }
        }),
        gapDinamicoBusqueda: $resource(baseUrl + "/gap/dinamicoBusqueda/:sessionId", { sessionId: '@sessionId', paginateType: '@paginateType' }, {
            query: { method: 'POST', isArray: false }
        }),
        saveFile: $resource(baseUrl + "/gap/principal/file/:sessionId/:documentoId", { sessionId: '@sessionId', documentoId: '@documentoId' }, {
            save: {
                method: 'POST',
                transformRequest: angular.identity,
                headers: { 'Content-Type': undefined },
                isArray: false
            }
        }),
        deleteFile: $resource(baseUrl + "/gap/principal/file/borrar/:sessionId/:documentoId", { sessionId: '@sessionId', documentoId: '@documentoId' }, {
            query: { method: 'POST', isArray: false }
        }),
        saveForm: $resource(baseUrl + "/gap/formulario/save/:sessionId", { sessionId: '@sessionId', paginateType: '@paginateType' }, {
            query: { method: 'GET', isArray: false }
        }),
        fieldLookupPaginate: $resource(baseUrl + "/gap/form/lookup/paginate/:paginateType/:sessionId", { sessionId: '@sessionId', paginateType: '@paginateType' }, {
            query: { method: 'GET', isArray: false }
        }),
        fieldLookup: $resource(baseUrl + "/gap/form/lookup/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        formBack: $resource(baseUrl + "/gap/form/back/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        omitir: $resource(baseUrl + "/gap/form/omitir/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'POST', isArray: false }
        }),
        alta: $resource(baseUrl + "/gap/alta/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        searchPrincipal: $resource(baseUrl + "/gap/principal/search/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        formListSelected: $resource(baseUrl + "/gap/form/list/seleccion/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        deletePrincipal: $resource(baseUrl + "/gap/principal/delete/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'POST', isArray: false }
        }),
        anularPrincipal: $resource(baseUrl + "/gap/principal/anular/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'POST', isArray: false }
        }),
        justificarPrincipal: $resource(baseUrl + "/gap/principal/justificar/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'POST', isArray: false }
        }),
        injustificarPrincipal: $resource(baseUrl + "/gap/principal/injustificar/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'POST', isArray: false }
        }),
        deleteGeneral: $resource(baseUrl + "/gap/principal/delete/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'POST', isArray: false }
        }),
        deleteMultiple: $resource(baseUrl + "/gap/principal/deleteMultiple/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        return: $resource(baseUrl + "/gap/return/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        iframeExecute: $resource(baseUrl + "/gap/iframeConnect/:call/:session", { call: '@call', session: '@session' }, {
            query: { method: 'GET', isArray: false }
        }),
        getHistoria: $resource(baseUrl + "/gap/historia/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'POST', isArray: false }
        }),
        getF4Descripcion: $resource(baseUrl + "/lookup/descripcion/", {}, {
            query: { method: 'POST', isArray: false }
        }),
        historiaVisualizar: $resource(baseUrl + "/gap/historiaVisualizar/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'POST', isArray: false }
        }),
        visualizarNext: $resource(baseUrl + "/gap/visualizarNext/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        visualizarBack: $resource(baseUrl + "/gap/visualizarBack/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        volverPrincipal: $resource(baseUrl + "/gap/volverPrincipal/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        })
    }
});

serviceLiquidaciones.factory('LiquidacionesFactory', function ($resource) {
    return {
        listLiquidaciones: $resource(baseUrl + "/liquidaciones/listado/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        getEntity: $resource(baseUrl + "/liquidaciones/seleccion/editar/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        getVisualizar: $resource(baseUrl + "/liquidaciones/seleccion/visualizar/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        getEntityAlta: $resource(baseUrl + "/liquidaciones/seleccion/alta/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        getPorcentaje: $resource(baseUrl + "/liquidaciones/porcentaje/:sessionId/:codLiquidacion", { sessionId: '@sessionId', codLiquidacion: '@codLiquidacion' }, {
            query: { method: 'GET', isArray: false }
        }),
        getConceptoAlta: $resource(baseUrl + "/liquidacionesmov/concepto/alta/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        save: $resource(baseUrl + "/liquidaciones/save/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        saveEditarConcepto: $resource(baseUrl + "/liquidacionesmov/saveEditarConcepto/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        saveAltaConcepto: $resource(baseUrl + "/liquidacionesmov/saveAltaConcepto/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        lookup: $resource(baseUrl + "/liquidaciones/principal/lookup/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        lookupAlta: $resource(baseUrl + "/liquidaciones/alta/lookup/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        lookupSearch: $resource(baseUrl + "/liquidaciones/principal/lookup/search/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        lookupPrincipalSelected: $resource(baseUrl + "/liquidaciones/principal/lookup/seleccion/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        empresaSelected: $resource(baseUrl + "/liquidaciones/alta/lookup/seleccion/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        backToList: $resource(baseUrl + "/liquidaciones/backToList/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        cancelLookup: $resource(baseUrl + "/liquidaciones/form/cancelLookup/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        cambiarTipo: $resource(baseUrl + "/liquidaciones/listado/cambiarTipo/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        cambiarEstado: $resource(baseUrl + "/liquidaciones/listado/cambiarEstado/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        getInfoAdicional: $resource(baseUrl + "/liquidaciones/seleccion/info/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        listLiquidacionesMov: $resource(baseUrl + "/liquidacionesmov/listado/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        listLiquidacionesMovConceptos: $resource(baseUrl + "/liquidacionesmov/conceptos/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        lookupBusquedaLegajoMov: $resource(baseUrl + "/liquidacionesmov/principal/lookup/seleccion/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        lookupPrincipalMov: $resource(baseUrl + "/liquidacionesmov/principal/lookup/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        lookupPrincipalConsulta: $resource(baseUrl + "/liquidacionesConsulta/principal/lookup/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        lookupPrincipalConsultaPaginate: $resource(baseUrl + "/liquidacionesConsulta/principal/lookup/paginate/:paginateType/:sessionId", { sessionId: '@sessionId', paginateType: '@paginateType' }, {
            query: { method: 'GET', isArray: false }
        }),
        lookupPrincipalMovPaginate: $resource(baseUrl + "/liquidacionesmov/principal/lookup/paginate/:paginateType/:sessionId", { sessionId: '@sessionId', paginateType: '@paginateType' }, {
            query: { method: 'GET', isArray: false }
        }),
        lookupPrincipalLiqMovSeleccion: $resource(baseUrl + "/liquidacionesmov/principal/lookup/seleccion/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        lookupPrincipalConsultaSeleccion: $resource(baseUrl + "/liquidacionesConsulta/principal/lookup/seleccion/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        editarConcepto: $resource(baseUrl + "/liquidacionesmov/editarConcepto/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        backToLegajos: $resource(baseUrl + "/liquidaciones/backLegajos/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        liquidacionesPaginate: $resource(baseUrl + "/liquidaciones/principal/paginate/:paginateType/:sessionId", { sessionId: '@sessionId', paginateType: '@paginateType' }, {
            query: { method: 'GET', isArray: false }
        }),
        liquidacionesMovPaginate: $resource(baseUrl + "/liquidacionesmov/principal/paginate/:paginateType/:sessionId", { sessionId: '@sessionId', paginateType: '@paginateType' }, {
            query: { method: 'GET', isArray: false }
        }),
        liquidacionesConsultaPaginate: $resource(baseUrl + "/liquidacionesConsulta/principal/paginate/:paginateType/:sessionId", { sessionId: '@sessionId', paginateType: '@paginateType' }, {
            query: { method: 'GET', isArray: false }
        }),
        getCierre: $resource(baseUrl + "/liquidaciones/listadoCierre/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        chequearValorizar: $resource(baseUrl + "/liquidaciones/chequearValorizar/:sessionId", { sessionId: '@sessionId'}, {
            query: { method: 'GET', isArray: false }
        }),
        botoneraMenu: $resource(baseUrl + "/liquidaciones/getBotoneraLiquidaciones/:sessionId", { sessionId: '@sessionId'}, {
                   query: { method: 'GET', isArray: false }
              }),
        getLookupLiquidaciones: $resource(baseUrl + "/liquidacionesLookup/:user", { user: '@user'}, {
                     query: { method: 'GET', isArray: false }
                }),
        buscarLiquidaciones: $resource(baseUrl + "/buscarLiquidaciones", {}, {
            save: { method: 'POST', isArray: false }
        }),
        getValorizar: $resource(baseUrl + "/liquidaciones/listadoValorizar/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        reValorizar: $resource(baseUrl + "/liquidaciones/reValorizar/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        return: $resource(baseUrl + "/liquidaciones/return/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        getConsulta: $resource(baseUrl + "/liquidacionesConsulta/listado/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        liquidacionesConsultaSeleccionarPaginate: $resource(baseUrl + "/liquidacionesConsultaSeleccionar/principal/paginate/:paginateType/:sessionId", { sessionId: '@sessionId', paginateType: '@paginateType' }, {
            query: { method: 'GET', isArray: false }
        }),
        liquidacionesMovSearchPrincipal: $resource(baseUrl + "/liquidacionesmov/principal/search/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        liquidacionesConsultaSearchPrincipal: $resource(baseUrl + "/liquidacionesConsulta/principal/search/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        lookupBusquedaLegajoMovSearch: $resource(baseUrl + "/liquidacionesmov/principal/lookup/search/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        lookupMovimientoConceptoAlta: $resource(baseUrl + "/liquidacionesmov/concepto/alta/lookup/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        suprimirMovConcepto: $resource(baseUrl + "/liquidacionesmov/concepto/suprimir/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        volverPrincipal: $resource(baseUrl + "/liquidaciones/volverPrincipal/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        })
    }
});


serviceLiquidacionesCierre.factory('LiquidacionesCierreFactory', function ($resource) {
    return {
        /*listLiquidacionesCierre: $resource(baseUrl + "/liquidacionesCierre/listado/:sessionId", { sessionId: '@sessionId' }, {
          query: { method: 'GET', isArray: false }
        }),*/
        listLiquidacionesCierreDefinir: $resource(baseUrl + "/liquidacionesCierreDefinir/listado/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'POST', isArray: false }
        }),
        backToList: $resource(baseUrl + "/liquidacionesCierre/backToList/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        suprimir: $resource(baseUrl + "/liquidacionesCierre/suprimir/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        confirm: $resource(baseUrl + "/liquidacionesCierre/confirm/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        save: $resource(baseUrl + "/liquidacionesCierreDefinir/save/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        })
    }
});

serviceLiquidacionesValorizar.factory('LiquidacionesValorizarFactory', function ($resource) {
    return {
        save: $resource(baseUrl + "/liquidacionesValorizar/save/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        lookupValorizar: $resource(baseUrl + "/liquidacionesValorizar/lookup/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
    }
});

serviceLiquidacionesConsulta.factory('LiquidacionesConsultaFactory', function ($resource) {
    return {
        listConsultaSeleccionar: $resource(baseUrl + "/liquidacionesConsultaSeleccionar/listado/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        backToList: $resource(baseUrl + "/liquidacionesConsulta/backToList/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        otrosConceptos: $resource(baseUrl + "/liquidacionesConsultaOtrosConceptos/listado/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'POST', isArray: false }
        }),
        liquidacionesConsultaSeleccionarPaginate: $resource(baseUrl + "/liquidacionesConsultaSeleccionar/principal/paginate/:paginateType/:sessionId", { sessionId: '@sessionId', paginateType: '@paginateType' }, {
            query: { method: 'GET', isArray: false }
        })
    }
});

serviceLiquidacionesWorkflow.factory('LiquidacionesWorkflowFactory', function ($resource) {
    return {
        getWorkflow: $resource(baseUrl + "/liquidacionesWorkflow/listado/:sessionId/:codLiquidacion", { sessionId: '@sessionId', codLiquidacion: '@codLiquidacion' }, {
            query: { method: 'GET', isArray: false }
        }),
        getTipos: $resource(baseUrl + "/liquidacionesWorkflow/tipos/:sessionId/:tipo", { sessionId: '@sessionId', tipo: '@tipo' }, {
            query: { method: 'GET', isArray: false }
        }),
        insertWorkflow: $resource(baseUrl + "/liquidacionesWorkflow/insert/:sessionId/:codLiquidacion/:tipo/:usuario", { sessionId: '@sessionId', codLiquidacion: '@codLiquidacion', tipo: '@tipo', usuario: '@usuario' }, {
            save: { method: 'POST', isArray: false }
        }),
        updateTarea: $resource(baseUrl + "/liquidacionesWorkflow/update/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        deleteWorkflow: $resource(baseUrl + "/liquidacionesWorkflow/delete/:sessionId/:codLiquidacion/:tipo", { sessionId: '@sessionId', codLiquidacion: '@codLiquidacion', tipo: '@tipo' }, {
            save: { method: 'POST', isArray: false }
        }),
        insertEvento: $resource(baseUrl + "/liquidacionesWorkflow/insertEvento/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        getEquipo: $resource(baseUrl + "/liquidacionesWorkflow/getEquipo/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        confirmarEquipo: $resource(baseUrl + "/liquidacionesWorkflow/confirmarEquipo/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
    }
});

serviceConceptos.factory('ConceptosFactory', function ($resource, CommonUtility) {
    return {
        listConceptos: $resource(baseUrl + "/conceptos/listado/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        cambiarTipo: $resource(baseUrl + "/conceptos/cambiarTipo/listado/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        conceptosSearch: $resource(baseUrl + "/conceptosSearch/principal/search/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        conceptosNew: $resource(baseUrl + "/conceptosNew/principal/search/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        conceptosEditar: $resource(baseUrl + "/conceptosEditar/principal/search/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        conceptosCopiar: $resource(baseUrl + "/conceptosCopy/principal/search/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        saveCopiar: $resource(baseUrl + "/saveCopiar/principal/search/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        backToList: $resource(baseUrl + "/conceptos/backToList/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'POST', isArray: false }
        }),
        conceptosPaginate: $resource(baseUrl + "/conceptosPaginate/principal/paginate/:paginateType/:sessionId", { sessionId: '@sessionId', paginateType: '@paginateType' }, {
            query: { method: 'GET', isArray: false }
        }),
        suprimir: $resource(baseUrl + "/conceptos/suprimir/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        confirm: $resource(baseUrl + "/conceptos/confirm/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        siguiente: $resource(baseUrl + "/conceptos/siguiente/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'POST', isArray: false }
        }),
        atributos: $resource(baseUrl + "/conceptos/atributos/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'POST', isArray: false }
        }),
        atributosAutomatica: $resource(baseUrl + "/conceptos/atributosAutomatica/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'POST', isArray: false }
        }),
        actualizar: $resource(baseUrl + "/conceptos/actualizar/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        validar: $resource(baseUrl + "/conceptos/validar/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        opcionesCalculo: $resource(baseUrl + "/conceptos/opcionesCalculo/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        getFormCreaOperador: $resource(baseUrl + "/conceptos/getFormCreaOperador/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        seleccionarOperadorCalculo: $resource(baseUrl + "/conceptos/seleccionarOperadorCalculo/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        conceptosPaginateOpCalculo: $resource(baseUrl + "/conceptosPaginateOpCalculo/principal/paginate/:paginateType/:sessionId", { sessionId: '@sessionId', paginateType: '@paginateType' }, {
            query: { method: 'GET', isArray: false }
        }),
        conceptosPaginateOpCalculo4: $resource(baseUrl + "/conceptosPaginateOpCalculo4/principal/paginate/:paginateType/:sessionId", { sessionId: '@sessionId', paginateType: '@paginateType' }, {
            query: { method: 'GET', isArray: false }
        }),
        conceptosPaginateGrupoValores: $resource(baseUrl + "/conceptosPaginateGrupoValores/principal/paginate/:paginateType/:sessionId", { sessionId: '@sessionId', paginateType: '@paginateType' }, {
            query: { method: 'GET', isArray: false }
        }),
        conceptosPaginateGrupoValoresOp7: $resource(baseUrl + "/conceptosPaginateGrupoValoresOp7/principal/paginate/:paginateType/:sessionId", { sessionId: '@sessionId', paginateType: '@paginateType' }, {
            query: { method: 'GET', isArray: false }
        }),
        seleccionarGrupoValores: $resource(baseUrl + "/conceptos/seleccionarGrupoValores/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        seleccionarGrupoValoresOpValoresDelSistema: $resource(baseUrl + "/conceptos/seleccionarGrupoValoresOpValoresDelSistema/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        conceptosPaginateGrupoValoresOpValoresDelSistema: $resource(baseUrl + "/conceptosPaginateGrupoValoresOpValoresDelSistema/principal/paginate/:paginateType/:sessionId", { sessionId: '@sessionId', paginateType: '@paginateType' }, {
            query: { method: 'GET', isArray: false }
        }),
        seleccionarOperadorGrupoValores: $resource(baseUrl + "/conceptos/seleccionarOperadorGrupoValores/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        opcionesTransferir: $resource(baseUrl + "/conceptos/opcionesTransferir/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        seleccionarOpcionTransferir: $resource(baseUrl + "/conceptos/seleccionarOpcionTransferir/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        lookup: $resource(baseUrl + "/conceptos/principal/lookup/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        cancelLookup: $resource(baseUrl + "/conceptos/form/cancelLookup/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        lookupPrincipalSelected: $resource(baseUrl + "/conceptos/principal/lookup/seleccion/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        infoOpCalculo: $resource(baseUrl + "/conceptos/infoOpCalculo/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        guardarOperador: $resource(baseUrl + "/conceptos/guardarOperador/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        showLookUpCodTabla: $resource(baseUrl + "/conceptos/showLookUpCodTabla/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        conceptosPaginateListCodTabla: $resource(baseUrl + "/conceptosPaginateListCodTabla/principal/paginate/:paginateType/:sessionId", { sessionId: '@sessionId', paginateType: '@paginateType' }, {
            query: { method: 'GET', isArray: false }
        }),
        seleccionarTabla: $resource(baseUrl + "/conceptos/seleccionarTabla/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        showLookUpConstantes: $resource(baseUrl + "/conceptos/showLookUpConstantes/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        volverPrincipal: $resource(baseUrl + "/conceptos/listado/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        volverPrincipalSalir: $resource(baseUrl + "/conceptos/salir/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        })
    }
});

serviceTablas.factory('TablasFactory', function ($resource) {
    return {
        // listTablas: $resource(baseUrl + "/tablas/listado/:sessionId", { sessionId: '@sessionId' }, {
        //   query: { method: 'GET', isArray: false }
        // }),
        crearTabla: $resource(baseUrl + "/tablas/crearTabla/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        tablasPaginate: $resource(baseUrl + "/tablasPaginate/principal/paginate/:paginateType/:sessionId", { sessionId: '@sessionId', paginateType: '@paginateType' }, {
            query: { method: 'GET', isArray: false }
        }),
        tablasNew: $resource(baseUrl + "/tablasNew/principal/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        suprimir: $resource(baseUrl + "/tablas/suprimir/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        confirmEnter: $resource(baseUrl + "/tablas/confirmEnter/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        confirm: $resource(baseUrl + "/tablas/confirm/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        tablasSearch: $resource(baseUrl + "/tablas/search/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        back: $resource(baseUrl + "/tablas/back/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        backFormNew: $resource(baseUrl + "/tablas/backFormNew/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        editar: $resource(baseUrl + "/tablas/editar/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        visualizar: $resource(baseUrl + "/tablas/visualizar/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        paginateVisualizar: $resource(baseUrl + "/paginateVisualizar/principal/paginate/:paginateType/:sessionId", { sessionId: '@sessionId', paginateType: '@paginateType' }, {
            query: { method: 'GET', isArray: false }
        }),
        paginateEditar: $resource(baseUrl + "/paginateEditar/principal/paginate/:paginateType/:sessionId", { sessionId: '@sessionId', paginateType: '@paginateType' }, {
            query: { method: 'GET', isArray: false }
        }),
        tablasEditarSearch: $resource(baseUrl + "/tablasEditar/search/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        confirmDelete: $resource(baseUrl + "/tablas/confirmDelete/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        cambiarArgumento: $resource(baseUrl + "/tablas/cambiarArgumento/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        tablasNewArgumento: $resource(baseUrl + "/tablasEditar/newArgumento/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        salir: $resource(baseUrl + "/tablas/salir/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        })
    }
});

serviceAdmNovedades.factory('AdmNovedadesFactory', function ($resource) {
    return {
        list: $resource(baseUrl + "/admNovedades/listado/:sessionId", { sessionId: '@sessionId', paginateType: '@paginateType' }, {
            query: { method: 'POST', isArray: false }
        }),
        principalNext: $resource(baseUrl + "/admNovedades/principal/paginate/:paginateType/:sessionId", { sessionId: '@sessionId', paginateType: '@paginateType' }, {
            query: { method: 'GET', isArray: false }
        }),
        consultaNovedades: $resource(baseUrl + "/admNovedades/consultaNovedades/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        lookupAdmNovedades: $resource(baseUrl + "/admNovedades/lookup/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        return: $resource(baseUrl + "/admNovedades/return/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        searchAdmNovedades: $resource(baseUrl + "/admNovedades/search/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        actualizarAdmNovedades: $resource(baseUrl + "/admNovedades/actualizar/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        searchPrincipal: $resource(baseUrl + "/admNovedades/principal/search/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        getNovedadPatologia: $resource(baseUrl + "/novedadpatologia/principal/:id", { id: '@id' }, {
            query: { method: 'GET', isArray: false }
        }),
        guardarNovPatologia: $resource(baseUrl + "/novedadpatologia/guardar/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        back: $resource(baseUrl + "/consultaNovedades/back/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        lookupPrincipalSeleccion: $resource(baseUrl + "/admNovedades/principal/lookup/seleccion/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        lookupPrincipalSearch: $resource(baseUrl + "/admNovedades/principal/lookup/search/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        anular: $resource(baseUrl + "/admNovedades/principal/anular/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'POST', isArray: false }
        }),
        justificar: $resource(baseUrl + "/admNovedades/principal/justificar/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'POST', isArray: false }
        }),
        injustificar: $resource(baseUrl + "/admNovedades/principal/injustificar/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'POST', isArray: false }
        })
    }
});

servicePatologias.factory('PatologiasFactory', function ($resource) {
    return {
        listPatologias: $resource(baseUrl + "/patologias/listado/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: true }
        }),
        alta: $resource(baseUrl + "/patologias/alta/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        eliminar: $resource(baseUrl + "/patologias/eliminar/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        editar: $resource(baseUrl + "/patologias/editar/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        })
    }
});

serviceEventos.factory('EventosFactory', function ($resource) {
    return {
        list: $resource(baseUrl + "/eventos/listado/:viewType/:datetime/:userId", { viewType: '@viewType' }, { datetime: '@datetime' }, { userId: '@userId' }, {
            query: { method: 'GET', isArray: true }
        }),
        alta: $resource(baseUrl + "/eventos/alta/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        eliminar: $resource(baseUrl + "/eventos/eliminar/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        count: $resource(baseUrl + "/eventos/eventoshoy/:userId", { userId: '@userId' }, {
            query: { method: 'GET', isArray: false }
        })
    }
});

serviceOrgChart.factory('OrgChartFactory', function ($resource) {
    return {
        list: $resource(baseUrl + "/org/dependencias/:userId", { userId: '@userId' }, {
            query: { method: 'GET', isArray: true }
        }),
        listHijos: $resource(baseUrl + '/org/dependencia/legajos/:codigo', { codigo: '@codigo' }, {
            query: { method: 'GET', isArray: true }
        }),
        getHijos: $resource(baseUrl + '/org/dependencias/hijos/:codigo/:nivel', { codigo: '@codigo' }, {
            query: { method: 'GET', isArray: true }
        })
    }
})

serviceVariables.factory('VariablesFactory', function ($resource) {
    return {
        listVariables: $resource(baseUrl + "/variables/listado/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: true }
        }),
        alta: $resource(baseUrl + "/variables/alta/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        eliminar: $resource(baseUrl + "/variables/eliminar/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        }),
        editar: $resource(baseUrl + "/variables/editar/:sessionId", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        })
    }
});

serviceColores.factory('ColoresFactory', function ($resource) {
    return {
        list: $resource(baseUrl + "/colores/listado", {}, {
            query: { method: 'GET', isArray: true }
        }),
        alta: $resource(baseUrl + "/colores/alta", {}, {
            save: { method: 'POST', isArray: false }
        }),
        eliminar: $resource(baseUrl + "/colores/eliminar", {}, {
            save: { method: 'POST', isArray: false }
        }),
        guardar: $resource(baseUrl + "/colores/guardar", {}, {
            save: { method: 'POST', isArray: false }
        })
    }
});

serviceIndicadores.factory('IndicadoresFactory', function ($resource) {
    return {
        list: $resource(baseUrl + "/portales/indicador", {}, {
            query: { method: 'GET', isArray: true }
        }),
        editar: $resource(baseUrl + "/portales/indicador", {}, {
            save: { method: 'PUT', isArray: false }
        }),
        eliminar: $resource(baseUrl + "/portales/delete/indicador/:id", { id: '@id' }, {
            save: { method: 'GET', isArray: false }
        }),
        alta: $resource(baseUrl + "/portales/indicador", {}, {
            save: { method: 'POST', isArray: false }
        })
    }
});

serviceNotificaciones.factory('NotificacionesFactory', function ($resource) {
    return {
        list: $resource(baseUrl + "/portales/notificaciones", {}, {
            query: { method: 'GET', isArray: true }
        }),
        getByUser: $resource(baseUrl + "/portales/notificaciones/:user", { user: '@user' }, {
            query: { method: 'GET', isArray: true }
        }),
        editar: $resource(baseUrl + "/portales/notificaciones", {}, {
            save: { method: 'POST', isArray: true }
        }),
    }
});

serviceCommon.factory('CommonFactory', function ($resource) {
    return {
        connect: $resource(serviceCommon.urlComplete, {}, {
            save: { method: 'POST', isArray: false }
        }),
        salir: $resource(baseUrl + "/common/out/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        enter: $resource(baseUrl + "/common/enter/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        confirmarYSalir: $resource(baseUrl + "/common/confirmarYSalir/:sessionId", { sessionId: '@sessionId' }, {
            query: { method: 'GET', isArray: false }
        }),
        logSession: $resource(baseUrl + "/common/logSession/:sessionId/:conexionId", { sessionId: '@sessionId', conexionId: '@conexionId' }, {
          save: { method: 'POST', isArray: false }
        }),
        cleanSessionInactiva: $resource(baseUrl + "/cleanSessionInactiva", '', {
            save: { method: 'POST', isArray: false }
        })
        // prueba: $resource(baseUrl + "/novedadpatologia/principal/:id", { id: '@id' }, {
        //   query: { method: 'GET', isArray: false }
        // })
    }
});

ServicioService.factory('ServicioFactory', function ($resource) {
    return $resource(baseUrl + "/portales/servicio/:idModel", { idModel: '@idModel' }, {
        query: { method: 'GET', isArray: true },
        queryById: { method: 'GET', isArray: false },
        save: { method: 'POST' },
        update: { method: 'PUT' },
        create: { url: baseUrl + "/portales/create/servicio", method: 'GET' }
    })
});

servicePortal.factory('TareasFactory', function ($resource) {
    return $resource(baseUrl + "/tareas/:idModel", { idModel: '@idModel' }, {
        query: { method: 'GET', isArray: true },
        queryById: { method: 'GET', isArray: false },
        queryCategorias: { url: baseUrl + "/tareas/categorias/:idModel", method: 'GET', isArray: true },
        queryPanel: { url: baseUrl + "/tareas/paneles/:idModel", method: 'GET', isArray: true },
        delete: { url: baseUrl + "/tareas/delete/:idModel", method: 'GET', isArray: false },
        save: { method: 'POST' },
        update: { method: 'PUT' },
        updateEstado: { url: baseUrl + "/tareas/estado", method: 'PUT' },
        actualizarRepeticion: {
            url: baseUrl + "/tareas/actualizarRepeticion/:tareaId/:repiteMensual",
            method: "PUT"
        }
    })
});

serviceDocumentoNovedades.factory('DocumentoNovedadesFactory', function ($resource) {
    return {
        saveFile: $resource(baseUrl + "/documentoNovedad/:sessionId/:nroNovedad", { sessionId: '@sessionId', nroNovedad: '@nroNovedad' }, {
            save: {
                method: 'POST',
                transformRequest: angular.identity,
                headers: { 'Content-Type': undefined },
                isArray: false
            }
        }),
        eliminar: $resource(baseUrl + "/documentoNovedadEliminar/:sessionId/", { sessionId: '@sessionId' }, {
            save: { method: 'POST', isArray: false }
        })
    }
});

serviceLegajoFoto.factory('LegajoFotoFactory', function ($resource) {
    return {
        operaciones: $resource(baseUrl + "/documentoLegajo/:legajo", { legajo: '@legajo' }, {
            save: {
                method: 'POST',
                transformRequest: angular.identity,
                headers: { 'Content-Type': undefined },
                isArray: false
            },
            query: { method: 'GET', isArray: false }

        })
    }
});
serviceDocumentoPatologia.factory('DocumentoPatologiaFactory', function ($resource) {
    return {
        operaciones: $resource(baseUrl + "/documentoPatologia/:patologia", { patologia: '@patologia' }, {
            save: {
                method: 'POST',
                transformRequest: angular.identity,
                headers: { 'Content-Type': undefined },
                isArray: false
            },
            query: { method: 'GET', isArray: false }

        }),
        deleteFile: $resource(baseUrl + "/documentoPatologiaEliminar/:sessionId/:documentoId/:idNovedadPatologia", { sessionId: '@sessionId', documentoId: '@documentoId', idNovedadPatologia: '@idNovedadPatologia' }, {
            save: { method: 'POST', isArray: false }
        })
    }
});

angular.module('serviceChat', [])
    .factory('ChatSocket', ['$rootScope', function ($rootScope) {
        var stompClient;

        var wrappedSocket = {

            init: function (url) {
                stompClient = Stomp.over(new SockJS(url));
            },
            connect: function (successCallback, errorCallback) {

                stompClient.connect({}, function (frame) {
                    $rootScope.$apply(function () {
                        successCallback(frame);
                    });
                }, function (error) {
                    $rootScope.$apply(function () {
                        errorCallback(error);
                    });
                });
            },
            subscribe: function (destination, callback) {
                stompClient.subscribe(destination, function (message) {
                    $rootScope.$apply(function () {
                        callback(message);
                    });
                });
            },
            send: function (destination, headers, object) {
                stompClient.send(destination, headers, object);
            },
            disconnect: function () {
                if (stompClient != null) {
                    stompClient.disconnect();
                }
            }
        }

        return wrappedSocket;

    }]);
