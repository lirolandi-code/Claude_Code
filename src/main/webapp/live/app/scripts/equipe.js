/* =========================================================================
   EQUIPE · NEWROL RRHH — íconos, saludo, nombre del usuario y modo claro u oscuro
   Solo agrega funciones de presentación. No llama al servidor ni cambia datos.

   Íconos de portales y menús: se eligen por palabras del nombre (ver REGLAS).
   Para un portal o menú nuevo con un nombre distinto, agregue una regla.
   ========================================================================= */
(function () {
    'use strict';

    /* Íconos de línea (24x24), los mismos del diseño de los prototipos */
    var ICONOS = {
        folder: '<path d="M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2z"/>',
        users: '<path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M22 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/>',
        user: '<path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/>',
        clock: '<circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/>',
        cal: '<rect x="3" y="4" width="18" height="18" rx="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/>',
        dollar: '<line x1="12" y1="1" x2="12" y2="23"/><path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"/>',
        pulse: '<polyline points="22 12 18 12 15 21 9 3 6 12 2 12"/>',
        trend: '<polyline points="23 6 13.5 15.5 8.5 10.5 1 18"/><polyline points="17 6 23 6 23 12"/>',
        file: '<path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="16" y1="13" x2="8" y2="13"/><line x1="16" y1="17" x2="8" y2="17"/>',
        share: '<circle cx="18" cy="5" r="3"/><circle cx="6" cy="12" r="3"/><circle cx="18" cy="19" r="3"/><line x1="8.59" y1="13.51" x2="15.42" y2="17.49"/><line x1="15.41" y1="6.51" x2="8.59" y2="10.49"/>',
        search: '<circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/>',
        bars: '<line x1="12" y1="20" x2="12" y2="10"/><line x1="18" y1="20" x2="18" y2="4"/><line x1="6" y1="20" x2="6" y2="16"/>',
        sliders: '<line x1="4" y1="21" x2="4" y2="14"/><line x1="4" y1="10" x2="4" y2="3"/><line x1="12" y1="21" x2="12" y2="12"/><line x1="12" y1="8" x2="12" y2="3"/><line x1="20" y1="21" x2="20" y2="16"/><line x1="20" y1="12" x2="20" y2="3"/><line x1="1" y1="14" x2="7" y2="14"/><line x1="9" y1="8" x2="15" y2="8"/><line x1="17" y1="16" x2="23" y2="16"/>',
        book: '<path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"/><path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"/>',
        layers: '<polygon points="12 2 2 7 12 12 22 7 12 2"/><polyline points="2 17 12 22 22 17"/><polyline points="2 12 12 17 22 12"/>',
        edit: '<path d="M17 3a2.83 2.83 0 1 1 4 4L7.5 20.5 2 22l1.5-5.5Z"/>',
        check: '<polyline points="20 6 9 17 4 12"/>',
        sign: '<path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/>',
        history: '<path d="M3 3v5h5"/><path d="M3.05 13A9 9 0 1 0 6 5.3L3 8"/><polyline points="12 7 12 12 15 14"/>',
        heart: '<path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78L12 21.23l8.84-8.84a5.5 5.5 0 0 0 0-7.78z"/>',
        download: '<path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="7 10 12 15 17 10"/><line x1="12" y1="15" x2="12" y2="3"/>',
        lock: '<rect x="3" y="11" width="18" height="11" rx="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/>',
        home: '<path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/><polyline points="9 22 9 12 15 12 15 22"/>',
        grid: '<rect x="3" y="3" width="7" height="7" rx="1"/><rect x="14" y="3" width="7" height="7" rx="1"/><rect x="14" y="14" width="7" height="7" rx="1"/><rect x="3" y="14" width="7" height="7" rx="1"/>',
        out: '<path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/><polyline points="16 17 21 12 16 7"/><line x1="21" y1="12" x2="9" y2="12"/>',
        back: '<polyline points="15 18 9 12 15 6"/>',
        chev: '<polyline points="9 18 15 12 9 6"/>',
        star: '<polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/>',
        building: '<rect x="4" y="2" width="16" height="20" rx="2"/><line x1="9" y1="22" x2="9" y2="18"/><line x1="15" y1="22" x2="15" y2="18"/><line x1="8" y1="6" x2="8" y2="6.01"/><line x1="12" y1="6" x2="12" y2="6.01"/><line x1="16" y1="6" x2="16" y2="6.01"/><line x1="8" y1="10" x2="8" y2="10.01"/><line x1="12" y1="10" x2="12" y2="10.01"/><line x1="16" y1="10" x2="16" y2="10.01"/><line x1="8" y1="14" x2="8" y2="14.01"/><line x1="12" y1="14" x2="12" y2="14.01"/><line x1="16" y1="14" x2="16" y2="14.01"/>',
        mail: '<path d="M4 4h16a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z"/><polyline points="22 6 12 13 2 6"/>'
    };

    /* Carpeta de las imágenes de los portales (campo fileImagen de la tabla portales).
       Es la misma carpeta /Images del servidor que se usaba antes. */
    var RUTA_IMAGENES = '../../../Images/';

    /* Versión de los archivos de Equipe: se agrega a las plantillas que se cargan sin versión
       para que el navegador no use una copia vieja después de una actualización. */
    window.eqVersion = 'eq20261203';
    /* app.js arma las direcciones de las plantillas con app_version (?v=2.2) al iniciar la aplicación.
       Se le agrega la versión de Equipe para que todas las pantallas se vuelvan a pedir tras una
       actualización. Al publicar una versión nueva, cambie eqVersion aquí y en index.html. */
    if (window.app_version && String(window.app_version).indexOf(window.eqVersion) === -1) {
        window.app_version = window.app_version + '-' + window.eqVersion;
    }

    /* Íconos entregados con Equipe. Van dentro del sistema (imgs/portales, en SVG y PNG), así que no
       hace falta subirlos al servidor. Se ofrecen al crear o editar un portal. */
    var RUTA_ICONOS_EQUIPE = 'imgs/portales/';
    var CATALOGO_ICONOS = [
        { archivo: 'portal-legajos.svg', nombre: 'Legajos' },
        { archivo: 'portal-asistencia.svg', nombre: 'Asistencia' },
        { archivo: 'portal-haberes.svg', nombre: 'Haberes' },
        { archivo: 'portal-medicina-laboral.svg', nombre: 'Medicina Laboral' },
        { archivo: 'portal-carrera-del-personal.svg', nombre: 'Carrera del Personal' },
        { archivo: 'portal-contratos.svg', nombre: 'Contratos' },
        { archivo: 'portal-rca.svg', nombre: 'RCA' },
        { archivo: 'portal-consultas.svg', nombre: 'Consultas' },
        { archivo: 'portal-estadisticas.svg', nombre: 'Estadísticas' },
        { archivo: 'portal-ajustes.svg', nombre: 'Ajustes' },
        { archivo: 'portal-liquidaciones.svg', nombre: 'Liquidaciones' },
        { archivo: 'portal-novedades.svg', nombre: 'Novedades' },
        { archivo: 'portal-tableros.svg', nombre: 'Tableros' },
        { archivo: 'portal-gaps.svg', nombre: 'Actualización de datos (GAP)' },
        { archivo: 'portal-usuarios.svg', nombre: 'Usuarios' },
        { archivo: 'portal-estructura.svg', nombre: 'Estructura organizativa' },
        { archivo: 'portal-capacitacion.svg', nombre: 'Capacitación' },
        { archivo: 'portal-licencias.svg', nombre: 'Licencias' },
        { archivo: 'portal-notificaciones.svg', nombre: 'Notificaciones' },
        { archivo: 'portal-tareas.svg', nombre: 'Tareas' },
        { archivo: 'portal-seguridad.svg', nombre: 'Seguridad' },
        { archivo: 'portal-general.svg', nombre: 'General' }
    ];

    /* Íconos que se pueden elegir para un menú (Ajustes > Menues). Se guardan en la tabla menues_iconos. */
    var CATALOGO_ICONOS_MENU = [
        ['folder', 'Carpeta'], ['users', 'Personas'], ['user', 'Persona'], ['clock', 'Reloj'],
        ['cal', 'Calendario'], ['dollar', 'Haberes'], ['pulse', 'Salud'], ['heart', 'Licencias'],
        ['trend', 'Carrera'], ['star', 'Evaluación'], ['book', 'Estudios'], ['file', 'Documento'],
        ['sign', 'Firma'], ['check', 'Tareas'], ['history', 'Historial'], ['edit', 'Edición'],
        ['search', 'Consulta'], ['download', 'Descarga'], ['bars', 'Estadísticas'], ['grid', 'Tableros'],
        ['building', 'Estructura'], ['share', 'Conexiones'], ['mail', 'Correo'], ['lock', 'Seguridad'],
        ['sliders', 'Ajustes'], ['layers', 'General'], ['home', 'Inicio']
    ];

    /* Palabra que aparece en el nombre (sin tildes, en minúsculas) -> ícono y color.
       Se usa la primera regla que coincide. Colores c1 a c8, como en los prototipos. */
    var REGLAS = [
        ['famil', 'users', 'c4'], ['conyug', 'users', 'c4'], ['hijo', 'users', 'c4'],
        ['legaj', 'folder', 'c1'],
        ['firma', 'sign', 'c2'], ['novedad', 'cal', 'c2'], ['asisten', 'clock', 'c2'], ['presenc', 'clock', 'c2'],
        ['horario', 'clock', 'c2'], ['fichad', 'clock', 'c2'], ['cierre', 'check', 'c2'],
        ['liquid', 'dollar', 'c3'], ['haber', 'dollar', 'c3'], ['sueldo', 'dollar', 'c3'], ['concepto', 'dollar', 'c3'],
        ['recibo', 'file', 'c3'], ['retenc', 'dollar', 'c3'], ['embargo', 'dollar', 'c3'],
        ['medic', 'pulse', 'c4'], ['patolog', 'pulse', 'c4'], ['salud', 'heart', 'c4'], ['licenc', 'cal', 'c4'],
        ['carrera', 'trend', 'c5'], ['capacit', 'book', 'c5'], ['evalu', 'star', 'c5'], ['grado', 'trend', 'c5'],
        ['estudio', 'book', 'c5'], ['concurso', 'star', 'c5'],
        ['contrat', 'file', 'c6'], ['designac', 'file', 'c6'], ['revista', 'layers', 'c6'], ['situac', 'layers', 'c6'],
        ['movimiento', 'history', 'c6'], ['historia', 'history', 'c6'],
        ['rca', 'share', 'c7'], ['reloj', 'clock', 'c7'], ['acceso', 'lock', 'c7'],
        ['consult', 'search', 'c8'], ['busqueda', 'search', 'c8'], ['informe', 'download', 'c8'], ['reporte', 'download', 'c8'],
        ['listado', 'file', 'c8'], ['exporta', 'download', 'c8'],
        ['estadist', 'bars', 'c1'], ['tablero', 'bars', 'c1'], ['indicador', 'bars', 'c1'], ['grafic', 'bars', 'c1'],
        ['tarea', 'check', 'c2'], ['workflow', 'share', 'c6'], ['gap', 'edit', 'c6'], ['actualiz', 'edit', 'c6'],
        ['estructura', 'building', 'c6'], ['organi', 'building', 'c6'], ['dependenc', 'building', 'c6'],
        ['notific', 'mail', 'c8'], ['mensaje', 'mail', 'c8'],
        ['ajuste', 'sliders', 'c7'], ['config', 'sliders', 'c7'], ['admin', 'sliders', 'c7'], ['parametr', 'sliders', 'c7'],
        ['tabla', 'sliders', 'c7'], ['usuario', 'user', 'c7'], ['perfil', 'user', 'c7'], ['segur', 'lock', 'c7'],
        /* generales, al final para que no tapen a las anteriores */
        ['agente', 'user', 'c1'], ['personal', 'user', 'c1'], ['empleado', 'user', 'c1'], ['dato', 'user', 'c1']
    ];

    function normalizar(texto) {
        return String(texto || '').toLowerCase()
            .replace(/[áàä]/g, 'a').replace(/[éèë]/g, 'e').replace(/[íìï]/g, 'i')
            .replace(/[óòö]/g, 'o').replace(/[úùü]/g, 'u').replace(/ñ/g, 'n');
    }

    function regla(nombre) {
        var n = normalizar(nombre);
        for (var i = 0; i < REGLAS.length; i++) {
            var clave = REGLAS[i][0];
            /* las claves cortas (rca, gap) solo cuentan como palabra entera */
            var hay = clave.length <= 3
                ? new RegExp('(^|[^a-z])' + clave + '([^a-z]|$)').test(n)
                : n.indexOf(clave) !== -1;
            if (hay) return REGLAS[i];
        }
        return null;
    }

    function colorPorNombre(nombre) {
        var n = normalizar(nombre), h = 0;
        for (var i = 0; i < n.length; i++) h = (h * 31 + n.charCodeAt(i)) % 997;
        return 'c' + (1 + h % 8);
    }

    var MESES = ['enero', 'febrero', 'marzo', 'abril', 'mayo', 'junio', 'julio', 'agosto',
        'septiembre', 'octubre', 'noviembre', 'diciembre'];
    var DIAS = ['Domingo', 'Lunes', 'Martes', 'Miércoles', 'Jueves', 'Viernes', 'Sábado'];
    var MINUSCULAS = { de: 1, del: 1, la: 1, las: 1, los: 1, y: 1 };

    /* "BUSTOS, MARIANA INÉS" -> "Bustos, Mariana Inés" */
    function nombrePropio(texto) {
        var t = String(texto || '').trim().replace(/\s+/g, ' ');
        if (!t) return '';
        return t.toLowerCase().split(' ').map(function (p, i) {
            if (i > 0 && MINUSCULAS[p.replace(',', '')]) return p;
            return p.replace(/(^|[-'])([a-zà-ÿñ])/g, function (m, a, b) { return a + b.toUpperCase(); });
        }).join(' ');
    }

    /* Nombre de pila para el saludo: lo que sigue a la coma ("Apellido, Nombre").
       Si el nombre no tiene coma, se usa completo. */
    function nombreSaludo(texto) {
        var t = nombrePropio(texto);
        if (t.indexOf(',') !== -1) {
            var pila = t.split(',')[1].trim();
            if (pila) return pila.split(' ')[0];
        }
        return t;
    }

    function iniciales(texto) {
        var t = nombrePropio(texto).replace(',', '');
        var p = t.split(' ').filter(function (x) { return x && !MINUSCULAS[x.toLowerCase()]; });
        return ((p[0] || '').charAt(0) + (p[1] || '').charAt(0)).toUpperCase();
    }

    /* ---------------------------------------------------------------- tema
       Modo claro u oscuro. Se guarda en localStorage con la clave nr_tema, la misma
       de la Autoconsulta v4, el Tablero v2 y los GAPs. Valores: light | dark.
       index.html lo aplica antes de dibujar la página para que no haya parpadeo. */
    function leerTema() {
        try { var t = localStorage.getItem('nr_tema'); return t === 'dark' ? 'dark' : 'light'; }
        catch (e) { return 'light'; }
    }
    function aplicarTema(tema) {
        document.documentElement.setAttribute('data-theme', tema);
        try { localStorage.setItem('nr_tema', tema); } catch (e) {}
        /* Avisa al GAP abierto dentro de Equipe para que cambie sin recargar */
        var marco = document.getElementById('myFrame');
        if (marco && marco.contentWindow) {
            try { marco.contentWindow.postMessage({ nrTema: tema }, '*'); } catch (e) {}
        }
    }
    /* Dirección de la imagen de un portal (campo fileImagen):
       - los íconos incluidos en Equipe (CATALOGO_ICONOS, en .svg o .png) se toman de imgs/portales;
       - cualquier otra imagen se busca en la carpeta /Images del servidor, como antes.
       La usan dashboard.html, el alta y edición de portales y la lista de portales. */
    window.eqUrlImagenPortal = function (archivo) {
        var f = archivo ? String(archivo).trim() : '';
        if (!f || /[\/\\]|\.\./.test(f)) return '';
        var base = f.toLowerCase().replace(/\.png$/, '.svg');
        for (var i = 0; i < CATALOGO_ICONOS.length; i++) {
            if (CATALOGO_ICONOS[i].archivo === base) return RUTA_ICONOS_EQUIPE + encodeURIComponent(f.toLowerCase());
        }
        return RUTA_IMAGENES + encodeURIComponent(f);
    };

    /* Lo usa dashboard.js para agregar &tema=... a los puntos de menú de tipo URL */
    window.eqTemaActual = function () {
        return document.documentElement.getAttribute('data-theme') === 'dark' ? 'dark' : 'light';
    };

    angular.module('MaterialApp')

        /* <span eq-icono="'home'"></span> o <span eq-icono="eqIconoMenu(menu.menuForm.nombre)"></span> */
        .directive('eqIcono', function () {
            return {
                restrict: 'A',
                link: function (scope, el, attrs) {
                    scope.$watch(attrs.eqIcono, function (nombre) {
                        var trazo = ICONOS[nombre] || ICONOS.layers;
                        el.addClass('eqi');
                        el.html('<svg viewBox="0 0 24 24" aria-hidden="true" focusable="false">' + trazo + '</svg>');
                    });
                }
            };
        })

        .run(function ($rootScope, $state, $http, CommonUtility) {

            $rootScope.eqIconoPortal = function (nombre) {
                var r = regla(nombre);
                return r ? r[1] : 'grid';
            };
            $rootScope.eqColorPortal = function (nombre) {
                var r = regla(nombre);
                return r ? r[2] : colorPorNombre(nombre);
            };
            /* Imagen del portal: el archivo cargado en fileImagen. Si está vacío, se usa el ícono automático. */
            $rootScope.eqImagenPortal = function (portal) {
                return window.eqUrlImagenPortal(portal && portal.fileImagen);
            };
            $rootScope.eqRutaImagen = function (archivo) { return window.eqUrlImagenPortal(archivo); };
            $rootScope.eqCatalogoIconos = CATALOGO_ICONOS;

            $rootScope.eqIconoMenu = function (nombre) {
                var r = regla(nombre);
                return r ? r[1] : 'layers';
            };

            /* Íconos elegidos para cada menú (tabla menues_iconos). Si un menú no tiene,
               se usa el ícono según su nombre. */
            var urlIconosMenu = (typeof baseUrl !== 'undefined' ? baseUrl : '/Sv_Web') + '/portales/menu-iconos';
            $rootScope.eqIconosMenu = {};
            $rootScope.eqCatalogoIconosMenu = CATALOGO_ICONOS_MENU.map(function (c) { return { clave: c[0], nombre: c[1] }; });
            $rootScope.eqCargarIconosMenu = function () {
                return $http.get(urlIconosMenu).then(function (r) {
                    var mapa = {};
                    (r.data || []).forEach(function (x) { if (x && x.idMenu && ICONOS[x.icono]) mapa[x.idMenu] = x.icono; });
                    $rootScope.eqIconosMenu = mapa;
                    return mapa;
                }, function () { return $rootScope.eqIconosMenu; });
            };
            $rootScope.eqIconoMenuForm = function (menuForm) {
                if (menuForm && $rootScope.eqIconosMenu[menuForm.id]) return $rootScope.eqIconosMenu[menuForm.id];
                return $rootScope.eqIconoMenu(menuForm && menuForm.nombre);
            };
            /* Guarda el ícono de un menú; con icono vacío vuelve al automático */
            $rootScope.eqGuardarIconoMenu = function (idMenu, icono) {
                return $http.post(urlIconosMenu, { idMenu: idMenu, icono: icono || '' }).then(function (r) {
                    if (r.data && r.data.error) throw r.data.error;
                    if (icono) $rootScope.eqIconosMenu[idMenu] = icono; else delete $rootScope.eqIconosMenu[idMenu];
                    return r.data;
                });
            };
            $rootScope.eqCargarIconosMenu();

            /* Portal en el que está el usuario */
            $rootScope.eqPortalActual = function (portales) {
                var id = CommonUtility.getPortalId();
                if (!portales || id == null) return null;
                for (var i = 0; i < portales.length; i++) {
                    if (portales[i] && portales[i].portal && portales[i].portal.id == id) return portales[i].portal;
                }
                return null;
            };

            /* Menú al que pertenece un punto (para el ícono de los accesos frecuentes) */
            $rootScope.eqMenuDeItem = function (idMenuItem, menues) {
                if (!menues) return null;
                for (var i = 0; i < menues.length; i++) {
                    var m = menues[i] && menues[i].menuForm;
                    var items = (m && m.menuesItems) || [];
                    for (var j = 0; j < items.length; j++) {
                        if (items[j].id == idMenuItem) return m;
                    }
                }
                return null;
            };
            $rootScope.eqIconoAcceso = function (acceso, menues) {
                var m = $rootScope.eqMenuDeItem(acceso && acceso.idMenuItem, menues);
                return m ? $rootScope.eqIconoMenuForm(m) : $rootScope.eqIconoMenu(acceso && acceso.menuItemNombre);
            };

            $rootScope.eqEnInicio = function () {
                return !!$state.current && ($state.current.name === 'dashboard' || $state.current.name === 'home');
            };

            /* Tema. En modo oscuro el color de encabezado elegido por el administrador
               (por defecto blanco) se guarda aparte y se restaura al volver a claro. */
            $rootScope.eqTema = leerTema();
            $rootScope.eqColorHeaderClaro = null;
            function ajustarColorHeader() {
                if ($rootScope.eqTema === 'dark') {
                    if ($rootScope.colorHeaderSelected) {
                        $rootScope.eqColorHeaderClaro = $rootScope.colorHeaderSelected;
                        $rootScope.colorHeaderSelected = '';
                    }
                } else if ($rootScope.eqColorHeaderClaro && !$rootScope.colorHeaderSelected) {
                    $rootScope.colorHeaderSelected = $rootScope.eqColorHeaderClaro;
                    $rootScope.eqColorHeaderClaro = null;
                }
            }
            $rootScope.$watch('colorHeaderSelected', ajustarColorHeader);
            $rootScope.eqOscuro = function () { return $rootScope.eqTema === 'dark'; };
            $rootScope.eqCambiarTema = function () {
                $rootScope.eqTema = $rootScope.eqTema === 'dark' ? 'light' : 'dark';
                aplicarTema($rootScope.eqTema);
                ajustarColorHeader();
            };
            aplicarTema($rootScope.eqTema);

            $rootScope.eqNombre = nombrePropio;
            $rootScope.eqNombreSaludo = nombreSaludo;
            $rootScope.eqIniciales = iniciales;
            $rootScope.eqSaludo = function () {
                var h = new Date().getHours();
                return h < 12 ? 'Buenos días' : (h < 20 ? 'Buenas tardes' : 'Buenas noches');
            };
            $rootScope.eqFecha = function () {
                var d = new Date();
                return DIAS[d.getDay()] + ' ' + d.getDate() + ' de ' + MESES[d.getMonth()] + ' de ' + d.getFullYear();
            };
        });
})();
