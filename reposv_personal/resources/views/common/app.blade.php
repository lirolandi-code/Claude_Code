<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="utf-8">
  <meta http-equiv="X-UA-Compatible" content="IE=edge">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <link rel="shortcut icon" href="{{ asset('assets/favicon.ico') }}" type="image/x-icon">
  <title>Tablero de nómina</title>
  <script>
    {{-- v2: aplica el tema guardado antes de dibujar --}}
    try { var nrM = /[?&]tema=(light|dark)(&|$)/.exec(location.search); var nrT = nrM ? nrM[1] : localStorage.getItem('nr_tema'); if (nrM) { localStorage.setItem('nr_tema', nrT); } if (nrT) { document.documentElement.setAttribute('data-theme', nrT); } } catch (e) {}
  </script>
  <link rel="stylesheet" href="{{ asset('assets/css/bootstrap.min.css') }}">
  <link rel="stylesheet" href="https://use.fontawesome.com/releases/v5.4.1/css/all.css" integrity="sha384-5sAR7xN1Nv6T6+dT2mhtzEpVJvfS3NScPQTrOxhwjIuvcA67KV2R5Jz6kr4abQsz" crossorigin="anonymous">
  <link href="{{ asset('assets/css/pagination.css') }}" rel="stylesheet">
  <link href="{{ asset('assets/css/custom.css') }}?version={{date('dmYhis')}}" rel="stylesheet">
  {{-- v2: style3.css (estructura anterior) se reemplaza por tablero-nr.css --}}
  @stack('css')
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Manrope:wght@600;700;800&family=Public+Sans:wght@400;500;600;700&family=IBM+Plex+Mono:wght@400;500&display=swap">
  <link href="{{ asset('assets/css/tablero-nr.css') }}?version={{date('dmYhis')}}" rel="stylesheet">
  <script src="{{ asset('assets/js/jquery-3.5.1.min.js') }}"></script>
  <script src="{{ asset('assets/js/popper.min.js') }}"></script>
  <script src="{{ asset('assets/js/bootstrap.min.js') }}"></script>
  <script src="{{ asset('assets/graficos/nr-tema.js') }}?version={{date('dmYhis')}}"></script>
</head>
<body>
@include('common.nr-iconos')

<div id="nr-app" class="app">

  {{-- ===================== Barra lateral ===================== --}}
  <aside class="sidenav" id="nr-nav">
    <a class="nav-brand" href="{{HOME}}"><span class="logo">N</span><span><b>NEWROL</b><small>TABLERO DE NÓMINA</small></span></a>

    <div class="nav-group">
      <div class="nav-label">Tablero</div>
      <a class="item" href="#tarjeta_principal"><svg class="i"><use xlink:href="#i-layers"></use></svg><span>Estructura</span></a>
      <a class="item" href="#nr-graficos"><svg class="i"><use xlink:href="#i-bars"></use></svg><span>Gráficos</span></a>
      <a class="item" href="#nr-agentes"><svg class="i"><use xlink:href="#i-users"></use></svg><span>Agentes y presencialidad</span></a>
      @if (isset($data) && is_array($data) && isset($data['hash']))
      <a class="item" href="/reposv_personal/descargar/{{$data['hash']}}"><svg class="i"><use xlink:href="#i-download"></use></svg><span>Descargar datos generales</span></a>
      <a class="item" href="/reposv_personal/descargar-pres/{{$data['hash']}}"><svg class="i"><use xlink:href="#i-download"></use></svg><span>Descargar presencialidad</span></a>
      @endif
    </div>

    @if ( isset($_SESSION['reposv_personal_auth']) )
    <div class="nav-group">
      <div class="nav-label">Sistema</div>
      @if (Route::currentRouteName()=='tablero')
        <a class="item" href="{{ route('habilitaciones') }}"><svg class="i"><use xlink:href="#i-sliders"></use></svg><span>Habilitaciones</span></a>
      @elseif (Route::currentRouteName()!='login')
        <a class="item" href="{{ route('tablero') }}"><svg class="i"><use xlink:href="#i-back"></use></svg><span>Volver</span></a>
      @endif
      <a class="item" href="{{ route('logout') }}"><svg class="i"><use xlink:href="#i-out"></use></svg><span>Salir ({{ ucfirst($_SESSION['reposv_personal_auth']) }})</span></a>
    </div>
    @endif

    <div class="nav-foot">Tablero de Control SV · NEWROL RRHH</div>
  </aside>

  <div class="main">
    {{-- ===================== Barra superior ===================== --}}
    <header class="topbar">
      <button type="button" class="icon-btn menu-toggle" id="nr-menu" aria-label="Abrir menú"><svg class="i"><use xlink:href="#i-menu"></use></svg></button>
      <nav class="crumbs" aria-label="Ubicación">
        <span>Tablero de nómina</span>
        @if (isset($data) && is_array($data) && isset($data['periodos']) && isset($data['periodo']) && isset($data['periodos'][$data['periodo']]))
          <svg class="i"><use xlink:href="#i-chev"></use></svg>
          <b>{{ $data['periodos'][$data['periodo']] }}</b>
        @endif
      </nav>
      <div class="top-actions" style="margin-left:auto">
        <button type="button" class="icon-btn" aria-label="Cambiar entre modo claro y oscuro" data-nr-tema><svg class="i"><use xlink:href="#i-moon"></use></svg></button>
        @if ( isset($_SESSION['reposv_personal_auth']) )
        <div class="me"><span class="avatar" style="background:#5b44c4">{{ strtoupper(substr($_SESSION['reposv_personal_auth'], 0, 2)) }}</span><span class="me-txt">{{ ucfirst($_SESSION['reposv_personal_auth']) }}<small>Usuario del tablero</small></span></div>
        @endif
      </div>
    </header>

    <!-- Se conserva por compatibilidad con los scripts existentes -->
    <div id="background" class="background loading"></div>
    <script>
      if (localStorage.getItem('sidebar') != 'collapsed') {
        $('#background').addClass('loaded');
      }
    </script>

    <main class="content page-container loading" id="maincontent">

      {{-- ===================== Filtros (antes barra lateral) =====================
           Se muestran en la pantalla principal (index). Las vistas "tablero", "habilitaciones"
           y el login no los usan. --}}
      @if (isset($data) && is_array($data) && isset($data['periodos']))
      @php
        // Cantidad de filtros activos dentro de "Más filtros" (se muestra en el botón)
        $nrExtra = 0;
        if (isset($seleccionado) && is_array($seleccionado)) {
          foreach (array('secretarias', 'subsecretarias', 'dir_generales', 'dependencias') as $nrK) {
            if (!empty($seleccionado[$nrK]) && count(array_filter($seleccionado[$nrK])) > 0) $nrExtra++;
          }
        }
        foreach (array(array('sel_edades', 'sel_edades_default'), array('sel_antiguedad', 'sel_antiguedad_default'), array('sel_remuneraciones', 'sel_remuneraciones_default')) as $nrP) {
          if (isset($data[$nrP[0]], $data[$nrP[1]]) && $data[$nrP[0]] != $data[$nrP[1]]) $nrExtra++;
        }
        foreach (array(array('sel_estudios', 'niveles_estudio'), array('sel_estudios_mayor', 'niveles_estudio_mayor')) as $nrP) {
          if (!empty($data[$nrP[0]]) && isset($_SESSION['data'][$nrP[1]]) && count($data[$nrP[0]]) < count($_SESSION['data'][$nrP[1]])) $nrExtra++;
        }
      @endphp
      <section class="ncard filtros-card">
        <div class="card-h">
          <h2>Filtros</h2>
          <span class="expand-text loading" id="expand-text"><i class="fa fa-caret-down" id="expand-icon"></i> <span>Mostrar u ocultar</span></span>
        </div>
        <nav class="sidebar" id="sidebar">
          <form action="/reposv_personal/procesar" method="post" id="proceso">
            @csrf
            <input type="hidden" name="tablero" value="resultado">

            <div class="f">
              <label for="periodo">Período a visualizar</label>
              <select class="form-control" name="periodo" id="periodo">
                @foreach ($data['periodos'] as $key => $periodo)
                  <option value="{{$key}}" @selected($data['periodo']==$key)>{{$periodo}}</option>
                @endforeach
              </select>
            </div>

            @if ($config['filtros']['situacion_personal'])
            <div class="f">
              <label for="situacion_personal">Situación del personal</label>
              <select class="form-control" name="situacion_personal" id="situacion_personal">
                <option value="activo" @selected($data['sel_situacion_personal']=='activo')>Solo personal activo</option>
                <option value="baja" @selected($data['sel_situacion_personal']=='baja')>Solo personal de baja</option>
                <option value="todos" @selected($data['sel_situacion_personal']=='todos')>Personal activo y de baja</option>
              </select>
            </div>
            @endif

            @if ($config['filtros']['tipo_planta'])
            <div class="f">
              <label for="planta">Tipo de planta</label>
              <select class="form-control" name="planta[]" id="planta"></select>
            </div>
            @endif

            <div class="f f-mas">
              <button type="button" class="nbtn mas-btn" id="mas-btn" onclick="nrMasFiltros()" aria-expanded="false" aria-controls="mas-filtros">
                <svg class="i"><use xlink:href="#i-filter"></use></svg>
                <span class="t">Más filtros</span>
                @if ($nrExtra > 0)
                <span class="badge-n" title="Filtros activos">{{ $nrExtra }}</span>
                @endif
              </button>
            </div>

            {{-- Filtros adicionales: se despliegan con "Más filtros" --}}
            <div class="mas-filtros" id="mas-filtros">
              <div class="mas-grid">

            @if ($config['filtros']['secretaria'])
            <div class="f">
              <label for="secretaria">Secretaría</label>
              <input type="hidden" name="secretaria" id="seleccion_secretaria">
              <div class="btn btn-selector" onclick="abrirModal('secretaria')">
                <span id="text-secretaria">Seleccionar</span>
                <i class="fa fa-chevron-circle-right"></i>
              </div>
            </div>
            @endif

            @if ($config['filtros']['subsecretaria'])
            <div class="f">
              <label for="subsecretaria">Subsecretaría</label>
              <input type="hidden" name="subsecretaria" id="seleccion_subsecretaria">
              <div class="btn btn-selector" onclick="abrirModal('subsecretaria')">
                <span id="text-subsecretaria">Seleccionar</span>
                <i class="fa fa-chevron-circle-right"></i>
              </div>
            </div>
            @endif

            @if ($config['filtros']['dir_general'])
            <div class="f">
              <label for="dir_general">Dirección general</label>
              <input type="hidden" name="dir_general" id="seleccion_dir_general">
              <div class="btn btn-selector" onclick="abrirModal('dir_general')">
                <span id="text-dir_general">Seleccionar</span>
                <i class="fa fa-chevron-circle-right"></i>
              </div>
            </div>
            @endif

            @if ($config['filtros']['dependencia'])
            <div class="f">
              <label for="dependencia">Dependencia</label>
              <input type="hidden" name="dependencia" id="seleccion_dependencia">
              <div class="btn btn-selector" onclick="abrirModal('dependencia')">
                <span id="text-dependencia">Seleccionar</span>
                <i class="fa fa-chevron-circle-right"></i>
              </div>
            </div>
            @endif

            @if ($config['filtros']['nivel_estudio'])
            <div class="f">
              <label for="estudios">Nivel de estudios</label>
              <select class="form-control" name="estudios[]" id="estudios"></select>
            </div>
            @endif

            @if ($config['filtros']['nivel_estudio_mayor'])
            <div class="f">
              <label for="estudios_mayor">Nivel de estudios mayor</label>
              <select class="form-control" name="estudios_mayor[]" id="estudios_mayor"></select>
            </div>
            @endif

            @if ($config['filtros']['grupo_liquidacion'])
            <div class="f">
              <label for="grupos_liquidacion">Grupo de liquidación</label>
              <select class="form-control" name="grupos_liquidacion[]" id="grupos_liquidacion"></select>
            </div>
            @endif

            @if ($config['filtros']['ubicacion2'])
            <div class="f">
              <label for="ubicacion2">Ubicación 2</label>
              <select class="form-control" name="ubicacion2[]" id="ubicacion2"></select>
            </div>
            @endif

            @if ($config['filtros']['ubicacion3'])
            <div class="f">
              <label for="ubicacion3">Ubicación 3</label>
              <select class="form-control" name="ubicacion3[]" id="ubicacion3"></select>
            </div>
            @endif

            @if ($config['filtros']['edad'])
            <div class="f">
              <label for="edad" id="edad_label">Edad</label>
              <input class="form-control" id="edad" name="edad"
                type="text" value="" data-slider-min="0" data-slider-max="{{$data['sel_edades_max']}}"
                data-slider-step="1" data-slider-value="{{$data['sel_edades']}}"/>
            </div>
            @endif

            @if ($config['filtros']['antiguedad'])
            <div class="f">
              <label for="antiguedad" id="antiguedad_label">Antigüedad</label>
              <input class="form-control" id="antiguedad" name="antiguedad"
                type="text" value="" data-slider-min="0" data-slider-max="{{$data['sel_antiguedad_max']}}"
                data-slider-step="1" data-slider-value="{{$data['sel_antiguedad']}}"/>
            </div>
            @endif

            @if ($config['filtros']['remuneracion'])
            <div class="f ancho">
              <label for="remuneracion" id="remuneracion_label">Remuneración</label>
              <input class="form-control" id="remuneracion" name="remuneracion"
                type="text" value="" data-slider-min="0" data-slider-max="{{$data['sel_remuneraciones_max']}}"
                data-slider-step="1000000" data-slider-value="{{$data['sel_remuneraciones']}}"/>
            </div>
            @endif

              </div>
            </div>

            <div class="acciones">
              @if ($data)
                <a class="btn btn-danger" href="/reposv_personal/reiniciar">Restablecer</a>
              @endif
              <span id="procesar" class="btn btn-primary" onclick="procesarDatos()">Procesar</span>
            </div>
          </form>
        </nav>
      </section>
      @endif

      <script>
        const hayMensaje = @if ( $message || $error ) true @else false @endif;

        function nrMasFiltros(abrir) {
          var card = document.querySelector('.filtros-card');
          if (!card) return;
          var abierto = typeof abrir === 'boolean' ? abrir : !card.classList.contains('mas-abierto');
          card.classList.toggle('mas-abierto', abierto);
          var b = document.getElementById('mas-btn');
          if (b) {
            b.setAttribute('aria-expanded', abierto ? 'true' : 'false');
            b.querySelector('.t').textContent = abierto ? 'Menos filtros' : 'Más filtros';
          }
          try { localStorage.setItem('nr_mas_filtros', abierto ? '1' : '0'); } catch (e) {}
        }
        document.addEventListener('DOMContentLoaded', function () {
          var guardado = null;
          try { guardado = localStorage.getItem('nr_mas_filtros'); } catch (e) {}
          if (guardado === '1') nrMasFiltros(true);
        });

        function procesarDatos() {
          localStorage.setItem('sidebar', 'collapsed');
          document.getElementById('proceso').submit();
        }

        function abrirModal(modal) {
          document.querySelector('#div-secretaria').classList = modal == 'secretaria' ? 'mt-2' : 'd-none';
          document.querySelector('#div-subsecretaria').classList = modal == 'subsecretaria' ? 'mt-2' : 'd-none';
          document.querySelector('#div-dir_general').classList = modal == 'dir_general' ? 'mt-2' : 'd-none';
          document.querySelector('#div-dependencia').classList = modal == 'dependencia' ? 'mt-2' : 'd-none';
          document.querySelector('.mi-modal').classList.add('show');
        }

        function cerrarModal() {
          document.querySelector('.mi-modal').classList.remove('show');
        }
      </script>

      {{-- ===================== Contenido ===================== --}}
      <div class="main-content" id="main-content">
        @yield('content')
      </div>
    </main>
  </div>
</div>

{{-- Ventana para elegir secretaría, subsecretaría, dirección general o dependencia --}}
@if (isset($data) && is_array($data) && isset($data['periodos']))
<div class="mi-modal">
  <div class="sombra" onclick="cerrarModal()"></div>
  <div class="card">
    <div class="card-header">
      <span id="mi-modal-title" class="card-title">Seleccione</span>
      <span class="cerrar-modal" onclick="cerrarModal()" aria-label="Cerrar"><i class="fa fa-times-circle"></i></span>
    </div>
    <div class="card-body pt-0">
      @if ($config['filtros']['secretaria'])
        <div class="mt-0" id="div-secretaria">
          <label class="mt-3" for="secretaria">Secretaría</label>
          <select class="form-control" id="secretaria"></select>
        </div>
      @endif
      @if ($config['filtros']['subsecretaria'])
        <div class="mt-0" id="div-subsecretaria">
          <label class="mt-3" for="subsecretaria">Subsecretaría</label>
          <select class="form-control" id="subsecretaria"></select>
        </div>
      @endif
      @if ($config['filtros']['dir_general'])
        <div class="mt-0" id="div-dir_general">
          <label class="mt-3" for="dir_general">Dirección general</label>
          <select class="form-control" id="dir_general"></select>
        </div>
      @endif
      @if ($config['filtros']['dependencia'])
        <div class="mt-0" id="div-dependencia">
          <label class="mt-3" for="dependencia">Dependencia</label>
          <select class="form-control" id="dependencia"></select>
        </div>
      @endif
    </div>
    <div class="card-footer text-right">
      <button type="button" class="btn btn-secondary" onclick="cerrarModal()">Listo</button>
    </div>
  </div>
</div>
@endif

<!-- Notificación de mensajes ok y error -->
@if ( $message || $error )
  <div class="toast" role="alert" aria-live="assertive" aria-atomic="true" data-autohide="false" style="position:fixed;top:1rem;right:1rem;opacity:1;z-index:2000">
    <div class="toast-body d-flex align-items-start">
      <div class="pt-1 mr-3 {{ $message ? '' : 'text-danger' }}">
        @if ( $message ) {{ $message }} @else {{ $error }} @endif
      </div>
      <button type="button" class="ml-auto mb-1 close" data-dismiss="toast" aria-label="Cerrar"><span aria-hidden="true">&times;</span></button>
    </div>
  </div>
@endif

@stack('js')

<script src="{{ asset('assets/js/nr-tablero.js') }}?version={{date('dmYhis')}}"></script>
<script type="text/javascript">
  function setLoaded() {
    $('#maincontent').addClass('loaded');
    setTimeout(function () {
      $('#background').addClass('loaded');
      $('#expand-text').addClass('loaded');
    }, 500);
  }

  $(document).ready(function () {

    if (hayMensaje) {
      $('.toast').toast('show');
    }

    $('.expand-text').on('click', function () {
      if ($('.sidebar').hasClass("collapsed"))
      {
        $('.background').removeClass('collapsed');
        $('.sidebar').removeClass('collapsed');
        $('#expand-icon').removeClass('fa-caret-up');
        $('#expand-icon').addClass('fa-caret-down');
        localStorage.setItem('sidebar', 'expanded');
      }
      else
      {
        $('.background').addClass('collapsed');
        $('.sidebar').addClass('collapsed');
        $('#expand-icon').removeClass('fa-caret-down');
        $('#expand-icon').addClass('fa-caret-up');
        localStorage.setItem('sidebar', 'collapsed');
      }
    });

    if (localStorage.getItem('sidebar') === 'collapsed') {
      $('.background').addClass('collapsed');
      $('.sidebar').addClass('collapsed');
      $('#expand-icon').removeClass('fa-caret-down');
      $('#expand-icon').addClass('fa-caret-up');
    }

    setTimeout(setLoaded, 600);
  });
</script>
</body>
</html>
