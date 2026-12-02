@extends('common.app')

@push('css')
<link href="{{ asset('assets/css/multiple-select.css') }}" rel="stylesheet">
<link href="{{ asset('assets/css/bootstrap-slider.css') }}" rel="stylesheet">

@endpush


@section('content')

<div class="container">

    <ul class="nav nav-tabs">
        @foreach ($config['tableros'] as $key => $tablero)
        <li class="nav-item">
            <a class="nav-link @if($actual==$key) active @endif" aria-current="page" href="#"
                onclick="cambiarTablero('{{$key}}')" id="nav_{{$key}}">{{$tablero['nombre']}}</a>
        </li>
        @endforeach        
    </ul>

    @foreach ($config['tableros'] as $key => $tablero)
    <div class="tab-content" @if($actual!=$key) style="display:none" @endif id="tablero_{{$key}}">

        <div class="row mt-3">
            <div class="col-12 col-lg-8 pr-3 pr-lg-2">
                <div class="card primary p-3">
                    <form action="/reposv_personal/procesar" method="post" id="proceso">
                        @csrf
    
                        <input type="hidden" name="tablero" value="{{$key}}" id="id_tablero">
                        
                        <h4 class="mb-2">{{$tablero['nombre']}}</h4>
                        <hr class="mb-3">
    
                        <div class="row m-0">
                            <div @class(array(
                                'col', 'pl-0',
                                'pr-2' => $config['filtros']['situacion_personal'],
                                'pr-0' => !$config['filtros']['situacion_personal']
                                ))>
                                <label for="periodo">Período a visualizar</label>
                                <select class="form-control" name="periodo" id="periodo">
                                    @foreach ($data[$key]['periodos'] as $key2 => $periodo)
                                        <option value="{{$key2}}" @selected($data[$key]['periodo']==$key2)>{{$periodo}}</option>
                                    @endforeach
                                </select>
                            </div>
    
                            @if ($config['filtros']['situacion_personal'])
                            <div class="col pl-3 pr-0">
                                <label for="situacion_personal">Situacion del personal</label>
                                <select class="form-control" name="situacion_personal" id="situacion_personal">
                                    <option value="activo" @selected($data[$key]['sel_situacion_personal']=='activo')>Solo personal activo</option>
                                    <option value="baja" @selected($data[$key]['sel_situacion_personal']=='baja')>Solo personal de baja</option>
                                    <option value="todos" @selected($data[$key]['sel_situacion_personal']=='todos')>Personal activo y de baja</option>
                                </select>
                            </div>
                            @endif
                        </div>
            
    
                        <hr class="mb-2 mt-4">
            
                        <div class="row">
            
                            <div class="col-6 pr-2">
                                @if ($config['filtros']['tipo_planta'])
                                    <label class="mt-3" for="planta">Tipo de planta</label>
                                    <select class="form-control" name="planta[]" id="planta">
                                    </select>
                                @endif
                    
                                @if ($config['filtros']['dependencia'])
                                    <label class="mt-3" for="dependencia">Dependencia</label>
                                    <select class="form-control" name="dependencia[]" id="dependencia">
                                    </select>
                                @endif
    
                                @if ($config['filtros']['dependencia_fisica'])
                                    <label class="mt-3" for="dependencia_fisica">Dependencia física</label>
                                    <select class="form-control" name="dependencia_fisica[]" id="dependencia_fisica">
                                    </select>
                                @endif
    
                                @if ($config['filtros']['dependencia_presupuestaria'])
                                    <label class="mt-3" for="dependencia_presupuestaria">Dependencia presupuestaria</label>
                                    <select class="form-control" name="dependencia_presupuestaria[]" id="dependencia_presupuestaria">
                                    </select>
                                @endif
    
                                @if ($config['filtros']['nivel_estudio'])
                                    <label class="mt-3" for="estudios">Nivel de estudios</label>
                                    <select class="form-control" name="estudios[]" id="estudios">
                                    </select>
                                @endif
    
                                @if ($config['filtros']['nivel_estudio_mayor'])
                                    <label class="mt-3" for="estudios_mayor">Nivel de estudios mayor</label>
                                    <select class="form-control" name="estudios_mayor[]" id="estudios_mayor">
                                    </select>
                                @endif
    
                                @if ($config['filtros']['grupo_liquidacion'])
                                    <label class="mt-3" for="grupos_liquidacion">Grupo de Liquidacion</label>
                                    <select class="form-control" name="grupos_liquidacion[]" id="grupos_liquidacion">
                                    </select>
                                @endif
    
                            </div>
            
                            <div class="col-6 pl-3">
                                @if ($config['filtros']['secretaria'])
                                    <label class="mt-3" for="secretaria">Secretaria</label>
                                    <select class="form-control" name="secretaria[]" id="secretaria">
                                    </select>
                                @endif
    
                                @if ($config['filtros']['subsecretaria'])
                                    <label class="mt-3" for="subsecretaria">Sub Secretaria</label>
                                    <select class="form-control" name="subsecretaria[]" id="subsecretaria">
                                    </select>
                                @endif
    
                                @if ($config['filtros']['ubicacion2'])
                                    <label class="mt-3" for="ubicacion2">Ubicacion 2</label>
                                    <select class="form-control" name="ubicacion2[]" id="ubicacion2">
                                    </select>
                                @endif
    
                                @if ($config['filtros']['ubicacion3'])
                                    <label class="mt-3" for="ubicacion3">Ubicacion 3</label>
                                    <select class="form-control" name="ubicacion3[]" id="ubicacion3">
                                    </select>
                                @endif
    
                                @if ($config['filtros']['edad'])
                                    <label class="mt-3" for="edad" id="edad_label">Edad</label>
                                    <br>
                                    <input class="form-control" id="edad" name="edad" 
                                    type="text" value="" data-slider-min="0" data-slider-max="{{$data[$key]['sel_edades_max']}}"
                                    data-slider-step="1" data-slider-value="{{$data[$key]['sel_edades']}}"/>
                                @endif
    
                                @if ($config['filtros']['antiguedad'])
                                    <label class="mt-4" for="antiguedad" id="antiguedad_label" style="padding-top:5px">Antiguedad</label>
                                    <br>
                                    <input class="form-control" id="antiguedad" name="antiguedad" 
                                    type="text" value="" data-slider-min="0" data-slider-max="{{$data[$key]['sel_antiguedad_max']}}"
                                    data-slider-step="1" data-slider-value="{{$data[$key]['sel_antiguedad']}}"/>
                                @endif
    
                                @if ($config['filtros']['remuneracion'])
                                    <label class="mt-4" for="remuneracion" id="remuneracion_label" style="padding-top:5px">Remuneracion</label>
                                    <br>
                                    <input class="form-control" id="remuneracion" name="remuneracion" 
                                    type="text" value="" data-slider-min="0" data-slider-max="{{$data[$key]['sel_remuneraciones_max']}}"
                                    data-slider-step="1000000" data-slider-value="{{$data[$key]['sel_remuneraciones']}}"/>
                                @endif
    
    
                            </div>
            
                        </div>
            
                        <hr class="mb-2 mt-4">
    
                        <br>
                        <div class="text-right"> 
                            @if ($data[$key]['agentes'])
                            <a class="btn btn-secondary mr-2" href="/reposv_personal/reiniciartablero/{{$key}}">Restablecer</a>
                            @endif
                            <button type="submit" class="btn btn-primary">Procesar filtros</button>
                        </div>
            
                    </form>
                
                </div>
    
            </div>
    
            <div class="col-12 col-lg-4 mt-3 mt-lg-0 pl-3 pl-lg-2">
                <div class="card p-3 bg-success text-white">
                    <h5 class="text-bold">Cantidad de Agentes</h5>
                    <strong><p id="total_agentes" style="margin:.5rem 0 0 0;">Cargando datos...</p></strong>
                    <hr style="background:#9adb9a;margin:.5rem 0;">
                    <p id="porcentaje_agentes" class="mb-0">Cargando datos...</p>
                </div>
    
                @if ($data[$key]['agentes'])
                    <div class="card success p-3 mt-3">
                        <h5 class="mb-3">Se procesaron los datos correctamente.</h5>
    
                        <p>Puede proceder a descargar el listado, o presione el botón <b>Restablecer</b>
                            para eliminar todos los filtros aplicados y comenzar una nueva cosulta.</p>
    
                        <div class="row" style="margin-top:8px">
                            <div class="col">
                                <a href="/reposv_personal/descargar/{{$data[$key]['hash']}}" class="btn btn-success text-white"><i class="fas fa-file-csv mr-2"></i>
                                    Descargar informe</a>
                            </div>
                        </div>
                    </div>
    
                    <div class="card warning p-3 mt-3 mb-0">
    
                        <h5 class="mb-3">Filtros aplicados:</h5>
                        <p id="filtros_aplicados" class="m-0 mb-1">
                            <label id="filtros_cargando">Cargando datos...</label>
                        </p>
                    </div>
                @endif
    
            </div>
        </div>
    
        <!-- GRAFICOS HABILITADOS -->
        @if ($data[$key]['agentes'])
        <div class="row mt-2 pl-2 pr-2">
    
            <!-- TABLA TIPOS DE PLANTA -->
            @if ($config['graficos']['tipo_planta'])
            <div class="col-md-6 p-2">
                <div class="card">
                    <div class="card-header">
                        <h5 class="card-title">Tipo de planta</h5>
                        <div class="card-tools">
                            <button type="button" class="btn btn-tool" data-card-widget="maximize"><i class="fa fa-expand"></i></button>
                        </div>
                    </div>
                    <div class="card-body p-0 m-0" style="height:284px;overflow:auto;">
                        <table class="table table-simple-scroll">
                            <thead>
                                <tr>
                                <th>Planta</th>
                                <th class="text-center" style="text-align:right;width:7rem;">Agentes</th>
                                <th class="text-center" style="text-align:right;width:7rem;">%</th>
                                </tr>
                            </thead>
                            <tbody>
                                @foreach ($data[$key]['res_plantas'] as $key2 => $val)
                                <tr>
                                    <td class="filtrable" onclick="aplicarFiltro('planta', '{{$key}}', '{{$key2}}')">{{$key2}}</td>
                                    <td class="text-center">{{$val}}</td>
                                    <td class="text-center">
                                        <span class="badge badge-pill badge-danger">
                                            {{ number_format(($val / $data[$key]['agentes']) * 100, 2)}}%
                                        </span>
                                    </td>
                                </tr>
                                @endforeach
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
            @endif
    
            <!-- TABLA DEPENDENCIAS -->
            @if ($config['graficos']['dependencia'])
            <div class="col-md-6 p-2">
                <div class="card">
                    <div class="card-header">
                        <h5 class="card-title">Dependencia</h5>
                        <div class="card-tools">
                            <button type="button" class="btn btn-tool" data-card-widget="maximize"><i class="fa fa-expand"></i></button>
                        </div>
                    </div>
                    <div class="card-body p-0 m-0" style="height:284px;overflow:auto;">
                        <table class="table table-simple-scroll">
                            <thead>
                                <tr>
                                <th>Dependencia</th>
                                <th class="text-center" style="text-align:right;width:7rem;">Agentes</th>
                                <th class="text-center" style="text-align:right;width:7rem;">%</th>
                                </tr>
                            </thead>
                            <tbody>
                                @foreach ($data[$key]['res_dependencias'] as $key2 => $val)
                                <tr>
                                    <td class="filtrable" onclick="aplicarFiltro('dependencia', '{{$key}}', '{{$key2}}')">{{$key2}}</td>
                                    <td class="text-center">{{$val}}</td>
                                    <td class="text-center">
                                        <span class="badge badge-pill badge-danger">
                                            {{ number_format(($val / $data[$key]['agentes']) * 100, 2)}}%
                                        </span>
                                    </td>
                                </tr>
                                @endforeach
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
            @endif
    
            <!-- TABLA UBICACION -->
            @if ($config['graficos']['ubicacion'])
            <div class="col-md-6 p-2">
                <div class="card">
                    <div class="card-header">
                        <h5 class="card-title">Ubicacion</h5>
                        <div class="card-tools">
                            <button type="button" class="btn btn-tool" data-card-widget="maximize"><i class="fa fa-expand"></i></button>
                        </div>
                    </div>
                    <div class="card-body p-0 m-0" style="height:284px;overflow:auto;">
                        <table class="table table-simple-scroll">
                            <thead>
                                <tr>
                                <th>Ubicación</th>
                                <th class="text-center" style="text-align:right;width:7rem;">Agentes</th>
                                <th class="text-center" style="text-align:right;width:7rem;">%</th>
                                </tr>
                            </thead>
                            <tbody>
                                @foreach ($data[$key]['res_ubicacion'] as $key2 => $val)
                                <tr>
                                    <td class="filtrable" onclick="aplicarFiltro('ubicacion', '{{$key}}', '{{$key2}}')">{{$key2}}</td>
                                    <td class="text-center">{{$val}}</td>
                                    <td class="text-center">
                                        <span class="badge badge-pill badge-danger">
                                            {{ number_format(($val / $data[$key]['agentes']) * 100, 2)}}%
                                        </span>
                                    </td>
                                </tr>
                                @endforeach
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
            @endif
    
            <!-- TABLA DEPENDENCIAS FISICAS -->
            @if ($config['graficos']['dependencia_fisica'])
            <div class="col-md-6 p-2">
                <div class="card">
                    <div class="card-header">
                        <h5 class="card-title">Dependencia fisica</h5>
                        <div class="card-tools">
                            <button type="button" class="btn btn-tool" data-card-widget="maximize"><i class="fa fa-expand"></i></button>
                        </div>
                    </div>
                    <div class="card-body p-0 m-0" style="height:284px;overflow:auto;">
                        <table class="table table-simple-scroll">
                            <thead>
                                <tr>
                                <th>Dependencia</th>
                                <th class="text-center" style="text-align:right;width:7rem;">Agentes</th>
                                <th class="text-center" style="text-align:right;width:7rem;">%</th>
                                </tr>
                            </thead>
                            <tbody>
                                @foreach ($data[$key]['res_dependencias_fisicas'] as $key2 => $val)
                                <tr>
                                    <td class="filtrable" onclick="aplicarFiltro('dependencia_fisica', '{{$key}}', '{{$key2}}')">{{$key2}}</td>
                                    <td class="text-center">{{$val}}</td>
                                    <td class="text-center">
                                        <span class="badge badge-pill badge-danger">
                                            {{ number_format(($val / $data[$key]['agentes']) * 100, 2)}}%
                                        </span>
                                    </td>
                                </tr>
                                @endforeach
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
            @endif
            
            <!-- TABLA DEPENDENCIAS PRESUPUESTARIAS -->
            @if ($config['graficos']['dependencia_presupuestaria'])
            <div class="col-md-6 p-2">
                <div class="card">
                    <div class="card-header">
                        <h5 class="card-title">Dependencia presupuestaria</h5>
                        <div class="card-tools">
                            <button type="button" class="btn btn-tool" data-card-widget="maximize"><i class="fa fa-expand"></i></button>
                        </div>
                    </div>
                    <div class="card-body p-0 m-0" style="height:284px;overflow:auto;">
                        <table class="table table-simple-scroll">
                            <thead>
                                <tr>
                                <th>Dependencia</th>
                                <th class="text-center" style="text-align:right;width:7rem;">Agentes</th>
                                <th class="text-center" style="text-align:right;width:7rem;">%</th>
                                </tr>
                            </thead>
                            <tbody>
                                @foreach ($data[$key]['res_dependencias_presupuestarias'] as $key2 => $val)
                                <tr>
                                    <td class="filtrable" onclick="aplicarFiltro('dependencia_presupuestaria', '{{$key}}', '{{$key2}}')">{{$key2}}</td>
                                    <td class="text-center">{{$val}}</td>
                                    <td class="text-center">
                                        <span class="badge badge-pill badge-danger">
                                            {{ number_format(($val / $data[$key]['agentes']) * 100, 2)}}%
                                        </span>
                                    </td>
                                </tr>
                                @endforeach
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
            @endif
    
            <!-- GRAFICO NIVEL DE ESTUDIOS -->
            @if ($config['graficos']['nivel_estudio'])
            <div class="col-md-6 p-2">
                <div class="card">
                    <div class="card-header">
                        <h5 class="card-title">Nivel de Estudio</h5>
                        <div class="card-tools">
                            <button type="button" class="btn btn-tool" data-card-widget="maximize"><i class="fa fa-expand"></i></button>
                        </div>
                    </div>
                    <div class="card-body" style="height:284px;">
                        <canvas id="graficoNivelEstudio_{{$key}}"></canvas>
                    </div>
                </div>
            </div>
            @endif
    
            <!-- GRAFICO NIVEL DE ESTUDIOS MAYOR -->
            @if ($config['graficos']['nivel_estudio_mayor'])
            <div class="col-md-6 p-2">
                <div class="card">
                    <div class="card-header">
                        <h5 class="card-title">Nivel de Estudio Mayor</h5>
                        <div class="card-tools">
                            <button type="button" class="btn btn-tool" data-card-widget="maximize"><i class="fa fa-expand"></i></button>
                        </div>
                    </div>
                    <div class="card-body" style="height:284px;">
                        <canvas id="graficoNivelEstudioMayor_{{$key}}"></canvas>
                    </div>
                </div>
            </div>
            @endif
    
            <!-- GRAFICO EDAD -->
            @if ($config['graficos']['edad'])
            <div class="col-md-6 p-2">
                <div class="card">
                    <div class="card-header">
                        <h5 class="card-title">Edad</h5>
                        <div class="card-tools">
                            <button type="button" class="btn btn-tool" data-card-widget="maximize"><i class="fa fa-expand"></i></button>
                        </div>
                    </div>
                    <div class="card-body" style="height:284px;">
                        <canvas id="graficoEdad_{{$key}}"></canvas>
                    </div>
                </div>
            </div>
            @endif
    
            <!-- GRAFICO ANTIGUEDAD -->
            @if ($config['graficos']['antiguedad'])
            <div class="col-md-6 p-2">
                <div class="card">
                    <div class="card-header">
                        <h5 class="card-title">Antiguedad</h5>
                        <div class="card-tools">
                            <button type="button" class="btn btn-tool" data-card-widget="maximize"><i class="fa fa-expand"></i></button>
                        </div>
                    </div>
                    <div class="card-body" style="height:284px;">
                        <canvas id="graficoAntiguedad_{{$key}}"></canvas>
                    </div>
                </div>
            </div>
            @endif
    
            <!-- GRAFICO INGRESOS POR AÑO -->
            @if ($config['graficos']['ingresos_anual'])
            <div class="col-md-6 p-2">
                <div class="card">
                    <div class="card-header">
                        <h5 class="card-title">Ingresos por año</h5>
                        <div class="card-tools">
                            <button type="button" class="btn btn-tool" data-card-widget="maximize"><i class="fa fa-expand"></i></button>
                        </div>
                    </div>
                    <div class="card-body" style="height:284px;">
                        <canvas id="graficoIngresos_{{$key}}"></canvas>
                    </div>
                </div>
            </div>
            @endif
            
            <!-- GRAFICO REMUNERACIONES -->
            @if ($config['graficos']['remuneracion'])
            <div class="col-md-6 p-2">
                <div class="card">
                    <div class="card-header">
                        <h5 class="card-title">Remuneraciones</h5>
                        <div class="card-tools">
                            <button type="button" class="btn btn-tool" data-card-widget="maximize"><i class="fa fa-expand"></i></button>
                        </div>
                    </div>
                    <div class="card-body" style="height:284px;">
                        <canvas id="graficoRemuneraciones_{{$key}}"></canvas>
                    </div>
                </div>
            </div>
            @endif
    
    
        </div>
    
        <!-- PREVIEW LISTA AGENTES -->
        <div class="col-12 p-0 pt-2">
            <div class="card">
                <div class="card-header bg-success">
                    <h5 class="text-bold">Agentes</h5>
                </div>
                <div class="card-body p-0 m-0" style="overflow:auto;max-height:360px;">
                    <table class="table table-simple-scroll" style="min-height: 360px; height: 360px; max-height: 360px; max-width: 100%;">
                        <thead>
                            <tr>
                            @foreach(array_values($config['preview']) as $val)
                            <th>{{$val}}</th>
                            @endforeach
                            </tr>
                        </thead>
                        <tbody>
                            @foreach ($data[$key]['preview'] as $agente)
                            <tr>
                                @foreach(array_values($agente) as $val)
                                    <td>{{$val}}</td>
                                @endforeach
                            </tr>
                            @endforeach
                        </tbody>
                    </table>
                </div>
                <div class="card-footer bg-white">
                    <div class="row">
                        <div class="col-6 pl-3" style="padding: .25rem 0rem;">
                            <a href="/reposv_personal/descargar/{{$data[$key]['hash']}}" class="btn btn-success text-white"><i class="fas fa-file-csv mr-2"></i>
                                Descargar informe</a>
                        </div>
                        <span class="col-6 text-right text-secondary" style="display: flex;flex-direction: column-reverse;">
                            * Previsualizacion: solo se muestran los primeros 100 resultados
                        </span>
                    </div>
                </div>
            </div>
        </div>
        @endif

    </div>
    @endforeach


</div>

@endsection

@push('js')

<script src="{{ asset('assets/js/adminlte.min.js') }}"></script>

<script src="{{ asset('assets/js/multiple-select.js') }}"></script>
<script src="{{ asset('assets/js/bootstrap-slider.js') }}"></script>

<script>
function getRandomColor(count) { //generates random colours and puts them in string
  var colors = [];
  for (var i = 0; i < count + 1; i++) {
    var letters = '0123456789ABCDEF'.split('');
    var color = '#';
    for (var x = 0; x < 6; x++) {
      color += letters[Math.floor(Math.random() * 16)];
    }
    colors.push(color);
  }
  //console.log(colors);
  return colors;
}
</script>

<script src="{{ asset('assets/js/chart.js/Chart.min.js') }}"></script>

@if ($config['graficos']['nivel_estudio'])
    <script src="{{ asset('assets/graficos/estudios.js') }}"></script>
@endif

@if ($config['graficos']['nivel_estudio_mayor'])
    <script src="{{ asset('assets/graficos/estudiosmayor.js') }}"></script>
@endif

@if ($config['graficos']['edad'])
    <script src="{{ asset('assets/graficos/edad.js') }}"></script>
@endif

@if ($config['graficos']['antiguedad'])
    <script src="{{ asset('assets/graficos/antiguedad.js') }}"></script>
@endif

@if ($config['graficos']['remuneracion'])
    <script src="{{ asset('assets/graficos/remuneraciones.js') }}"></script>
@endif

@if ($config['graficos']['ingresos_anual'])
    <script src="{{ asset('assets/graficos/ingresos.js') }}"></script>
@endif

<script>
var tableros = @json(array_keys($config['tableros']));

function cambiarTablero(tablero) {
    tableros.forEach(element => {
        document.getElementById('tablero_'+element).style.display = element==tablero? 'block' : 'none';

        if (element==tablero) {
            document.getElementById('nav_'+element).classList.add('active')
        } else {
            document.getElementById('nav_'+element).classList.remove('active')
        }
    });
}

let resultadoTableros = @json($data);

@foreach ($config['tableros'] as $key => $tablero)

    @if ($config['graficos']['nivel_estudio'])
        var estudios_titulos_{{$key}} = {{ json_encode(array_keys($data[$key]['res_estudios'] ? $data[$key]['res_estudios'] : array())) }};
        var estudios_datos_{{$key}} = {{ json_encode(array_values($data[$key]['res_estudios'] ? $data[$key]['res_estudios'] : array())) }};
        if (estudios_datos_{{$key}}.length > 0) {
            cargarNivelEstudios({{$key}}, estudios_titulos_{{$key}}, estudios_datos_{{$key}})
        }
    @endif

    @if ($config['graficos']['nivel_estudio_mayor'])
        var estudios_mayor_titulos_{{$key}} = {{ json_encode(array_keys($data[$key]['res_estudios_mayor'] ? $data[$key]['res_estudios_mayor'] : array())) }};
        var estudios_mayor_datos_{{$key}} = {{ json_encode(array_values($data[$key]['res_estudios_mayor'] ? $data[$key]['res_estudios_mayor'] : array())) }};
        if (estudios_mayor_datos_{{$key}}.length > 0) {
            cargarNivelEstudiosMayor({{$key}}, estudios_mayor_titulos_{{$key}}, estudios_mayor_datos_{{$key}})
        }
    @endif

    @if ($config['graficos']['edad'])
        var edad_titulos_{{$key}} = {{ json_encode(array_keys($data[$key]['res_edades'] ? $data[$key]['res_edades'] : array())) }};
        var edad_datos_{{$key}} = {{ json_encode(array_values($data[$key]['res_edades'] ? $data[$key]['res_edades'] : array())) }};
        if (estudios_mayor_datos_{{$key}}.length > 0) {
            cargarEdad({{$key}}, edad_titulos_{{$key}}, edad_datos_{{$key}})
        }
    @endif

    @if ($config['graficos']['antiguedad'])
        var antiguedad_titulos_{{$key}} = {{ json_encode(array_keys($data[$key]['res_antiguedad'] ? $data[$key]['res_antiguedad'] : array())) }};
        var antiguedad_datos_{{$key}} = {{ json_encode(array_values($data[$key]['res_antiguedad'] ? $data[$key]['res_antiguedad'] : array())) }};
        if (antiguedad_datos_{{$key}}.length > 0) {
            cargarAntiguedad({{$key}}, antiguedad_titulos_{{$key}}, antiguedad_datos_{{$key}})
        }
    @endif

    @if ($config['graficos']['remuneracion'])
        var remuneraciones_titulos_{{$key}} = {{ json_encode(array_keys($data[$key]['res_remuneraciones'] ? $data[$key]['res_remuneraciones'] : array())) }};
        var remuneraciones_datos_{{$key}} = {{ json_encode(array_values($data[$key]['res_remuneraciones'] ? $data[$key]['res_remuneraciones'] : array())) }};
        if (remuneraciones_datos_{{$key}}.length > 0) {
            cargarRemuneracion({{$key}}, remuneraciones_titulos_{{$key}}, remuneraciones_datos_{{$key}})
        }
    @endif

    @if ($config['graficos']['ingresos_anual'])
        var ingresos_anual_titulos_{{$key}} = {{ json_encode(array_keys($data[$key]['res_ingresos_anual'] ? $data[$key]['res_ingresos_anual'] : array())) }};
        var ingresos_anual_datos_{{$key}} = {{ json_encode(array_values($data[$key]['res_ingresos_anual'] ? $data[$key]['res_ingresos_anual'] : array())) }};
        if (ingresos_anual_datos_{{$key}}.length > 0) {
            cargarIngresosAnual({{$key}}, ingresos_anual_titulos_{{$key}}, ingresos_anual_datos_{{$key}})
        }
    @endif


@endforeach




@if ($config['filtros']['tipo_planta'])
@foreach (array_keys($config['tableros']) as $tablero)
    w = $('#tablero_{{$tablero}} #planta').width()
    $('#tablero_{{$tablero}} #planta').attr('multiple', 'multiple');
    $('#tablero_{{$tablero}} #planta').multipleSelect({dropWidth: w});
@endforeach
@endif

@if ($config['filtros']['dependencia'])
@foreach (array_keys($config['tableros']) as $tablero)
    w = $("#tablero_{{$tablero}} #dependencia").width();
    $('#tablero_{{$tablero}} #dependencia').attr('multiple', 'multiple');
    $("#tablero_{{$tablero}} #dependencia").multipleSelect({dropWidth: w});
@endforeach
@endif

@if ($config['filtros']['grupo_liquidacion'])
@foreach (array_keys($config['tableros']) as $tablero)
    w = $("#tablero_{{$tablero}} #grupos_liquidacion").width();
    $('#tablero_{{$tablero}} #grupos_liquidacion').attr('multiple', 'multiple');
    $("#tablero_{{$tablero}} #grupos_liquidacion").multipleSelect({dropWidth: w});
@endforeach
@endif


@if ($config['filtros']['ubicacion2'])
@foreach (array_keys($config['tableros']) as $tablero)
    w = $("#tablero_{{$tablero}} #ubicacion2").width();
    $('#tablero_{{$tablero}} #ubicacion2').attr('multiple', 'multiple');
    $("#tablero_{{$tablero}} #ubicacion2").multipleSelect({dropWidth: w});
@endforeach
@endif

@if ($config['filtros']['ubicacion3'])
@foreach (array_keys($config['tableros']) as $tablero)
    w = $("#tablero_{{$tablero}} #ubicacion3").width();
    $('#tablero_{{$tablero}} #ubicacion3').attr('multiple', 'multiple');
    $("#tablero_{{$tablero}} #ubicacion3").multipleSelect({dropWidth: w});
@endforeach
@endif

@if ($config['filtros']['dependencia_fisica'])
@foreach (array_keys($config['tableros']) as $tablero)
    w = $("#tablero_{{$tablero}} #dependencia_fisica").width();
    $('#tablero_{{$tablero}} #dependencia_fisica').attr('multiple', 'multiple');
    $("#tablero_{{$tablero}} #dependencia_fisica").multipleSelect({dropWidth: w});
@endforeach
@endif

@if ($config['filtros']['dependencia_presupuestaria'])
@foreach (array_keys($config['tableros']) as $tablero)
    w = $("#tablero_{{$tablero}} #dependencia_presupuestaria").width();
    $('#tablero_{{$tablero}} #dependencia_presupuestaria').attr('multiple', 'multiple');
    $("#tablero_{{$tablero}} #dependencia_presupuestaria").multipleSelect({dropWidth: w});
@endforeach
@endif

@if ($config['filtros']['nivel_estudio'])
@foreach (array_keys($config['tableros']) as $tablero)
    w = $("#tablero_{{$tablero}} #estudios").width();
    $('#tablero_{{$tablero}} #estudios').attr('multiple', 'multiple');
    $("#tablero_{{$tablero}} #estudios").multipleSelect({dropWidth: w});
@endforeach
    
@endif

@if ($config['filtros']['nivel_estudio_mayor'])
@foreach (array_keys($config['tableros']) as $tablero)
    w = $("#tablero_{{$tablero}} #estudios_mayor").width();
    $('#tablero_{{$tablero}} #estudios_mayor').attr('multiple', 'multiple');
    $("#tablero_{{$tablero}} #estudios_mayor").multipleSelect({dropWidth: w});
@endforeach
@endif

@if ($config['filtros']['secretaria'])
@foreach (array_keys($config['tableros']) as $tablero)
    w = $("#tablero_{{$tablero}} #secretaria").width();
    $('#tablero_{{$tablero}} #secretaria').attr('multiple', 'multiple');
    $("#tablero_{{$tablero}} #secretaria").multipleSelect({dropWidth: w});
@endforeach
@endif

@if ($config['filtros']['subsecretaria'])
@foreach (array_keys($config['tableros']) as $tablero)
    w = $("#tablero_{{$tablero}} #subsecretaria").width();
    $('#tablero_{{$tablero}} #subsecretaria').attr('multiple', 'multiple');
    $("#tablero_{{$tablero}} #subsecretaria").multipleSelect({dropWidth: w});
@endforeach
@endif

@if ($config['filtros']['edad'])
@foreach (array_keys($config['tableros']) as $tablero)
    $("#tablero_{{$tablero}} #edad").slider({tooltip: 'always'});
@endforeach
@endif

@if ($config['filtros']['antiguedad'])
@foreach (array_keys($config['tableros']) as $tablero)
    $("#tablero_{{$tablero}} #antiguedad").slider({tooltip: 'always'});
@endforeach
@endif

@if ($config['filtros']['remuneracion'])
@foreach (array_keys($config['tableros']) as $tablero)
    $("#tablero_{{$tablero}} #remuneracion").slider({tooltip: 'always'});
@endforeach
@endif


function cargarDatos(tablero, tabla) {
    //console.log(tablero + "::"+ tabla);return;
    let resultado = resultadoTableros[tablero];
    console.log("CARGANDO " + tablero, resultado);

    $.ajaxSetup({async: false});  
    $.ajax({     
        type: "GET",
        url: '/reposv_personal/datatablero/' + tablero + '/' + tabla,
        success: function (data) {
            
            console.log("DATA", data);
            t_agentes = resultado.agentes ? resultado.agentes : 0;

            $('#tablero_'+tablero+' #total_agentes').text(t_agentes + ' de ' + data.total_agentes)

            porcentaje = (parseInt(t_agentes) / parseInt(data.total_agentes)) * 100; 

            $('#tablero_'+tablero+' #porcentaje_agentes').text(porcentaje.toFixed(2) + '% de la nómina')

            @if ($config['filtros']['tipo_planta'])
                $('#tablero_'+tablero+' #planta').children().remove()
                data.tipos_planta.forEach(element => {
                    $('#tablero_'+tablero+' #planta').append($('<option>', {
                        value: element,
                        text: element
                    }));
                });
                $('#tablero_'+tablero+' #planta').multipleSelect('refresh')
            @endif

            @if ($config['filtros']['dependencia'])
                $('#tablero_'+tablero+' #dependencia').children().remove()
                data.dependencias.forEach(element => {
                    $('#tablero_'+tablero+' #dependencia').append($('<option>', {
                        value: element,
                        text: element
                    }));
                });
                $('#tablero_'+tablero+' #dependencia').multipleSelect('refresh')
            @endif

            @if ($config['filtros']['ubicacion2'])
                $('#tablero_'+tablero+' #ubicacion2').children().remove()
                data.ubicacion2.forEach(element => {
                    $('#tablero_'+tablero+' #ubicacion2').append($('<option>', {
                        value: element,
                        text: element
                    }));
                });
                $('#tablero_'+tablero+' #ubicacion2').multipleSelect('refresh')
            @endif

            @if ($config['filtros']['ubicacion3'])
                $('#tablero_'+tablero+' #ubicacion3').children().remove()
                data.ubicacion3.forEach(element => {
                    $('#tablero_'+tablero+' #ubicacion3').append($('<option>', {
                        value: element,
                        text: element
                    }));
                });
                $('#tablero_'+tablero+' #ubicacion3').multipleSelect('refresh')
            @endif

            @if ($config['filtros']['dependencia_fisica'])
                $('#tablero_'+tablero+' #dependencia_fisica').children().remove()
                data.dependencias_fisicas.forEach(element => {
                    $('#tablero_'+tablero+' #dependencia_fisica').append($('<option>', {
                        value: element,
                        text: element
                    }));
                });
                $('#tablero_'+tablero+' #dependencia_fisica').multipleSelect('refresh')
            @endif

            @if ($config['filtros']['dependencia_presupuestaria'])
                $('#tablero_'+tablero+' #dependencia_presupuestaria').children().remove()
                data.dependencias_presupuestarias.forEach(element => {
                    $('#tablero_'+tablero+' #dependencia_presupuestaria').append($('<option>', {
                        value: element,
                        text: element
                    }));
                });
                $('#tablero_'+tablero+' #dependencia_presupuestaria').multipleSelect('refresh')
            @endif

            @if ($config['filtros']['nivel_estudio'])
                $('#tablero_'+tablero+' #estudios').children().remove()
                data.niveles_estudio.forEach(element => {
                    $('#tablero_'+tablero+' #estudios').append($('<option>', {
                        value: element,
                        text: element
                    }));
                });
                $('#tablero_'+tablero+' #estudios').multipleSelect('refresh')
            @endif

            @if ($config['filtros']['grupo_liquidacion'])
                $('#tablero_'+tablero+' #grupos_liquidacion').children().remove()
                data.grupos_liquidacion.forEach(element => {
                    $('#tablero_'+tablero+' #grupos_liquidacion').append($('<option>', {
                        value: element,
                        text: element
                    }));
                });
                $('#tablero_'+tablero+' #grupos_liquidacion').multipleSelect('refresh')
            @endif

            @if ($config['filtros']['nivel_estudio_mayor'])
                $('#tablero_'+tablero+' #estudios_mayor').children().remove()
                data.niveles_estudio_mayor.forEach(element => {
                    $('#tablero_'+tablero+' #estudios_mayor').append($('<option>', {
                        value: element,
                        text: element
                    }));
                });
                $('#tablero_'+tablero+' #estudios_mayor').multipleSelect('refresh')
            @endif

            @if ($config['filtros']['secretaria'])
                $('#tablero_'+tablero+' #secretaria').children().remove()
                data.secretarias.forEach(element => {
                    $('#tablero_'+tablero+' #secretaria').append($('<option>', {
                        value: element.value,
                        text: element.text
                    }));
                });
                $('#tablero_'+tablero+' #secretaria').multipleSelect('refresh')
            @endif

            @if ($config['filtros']['subsecretaria'])
                $('#tablero_'+tablero+' #subsecretaria').children().remove()
                data.subsecretarias.forEach(element => {
                    $('#tablero_'+tablero+' #subsecretaria').append($('<option>', {
                        value: element.value,
                        text: element.text
                    }));
                });
                $('#tablero_'+tablero+' #subsecretaria').multipleSelect('refresh')
            @endif

            if (resultado.agentes) {

                $('#tablero_'+tablero+' #filtros_cargando').hide()

                if (resultado.sel_situacion_personal) {
                    $('#tablero_'+tablero+' #filtros_aplicados').append('<label><strong>Situacion del personal:</strong> ' + $('#situacion_personal option:selected').text() + '</label><br>');
                }
                if (resultado.sel_plantas.length>0) {
                    if (resultado.sel_plantas.length>1) {
                        $('#tablero_'+tablero+' #filtros_aplicados').append('<label><strong>Tipo de planta:</strong> ' + resultado.sel_plantas.length + ' seleccionadas</label><br>');
                    } else {
                        $('#tablero_'+tablero+' #filtros_aplicados').append('<label><strong>Tipo de planta:</strong> 1 seleccionada</label><br>');
                    }
                }
                if (resultado.sel_dependencias.length>0) {
                    if (resultado.sel_dependencias.length>1) {
                        $('#tablero_'+tablero+' #filtros_aplicados').append('<label><strong>Dependencia:</strong> ' + resultado.sel_dependencias.length + ' seleccionadas</label><br>');
                    } else {
                        $('#tablero_'+tablero+' #filtros_aplicados').append('<label><strong>Dependencia:</strong> 1 seleccionada</label><br>');
                    }
                }
                if (resultado.sel_dependencias_fisicas.length>0) {
                    if (resultado.sel_dependencias_fisicas.length>1) {
                        $('#tablero_'+tablero+' #filtros_aplicados').append('<label><strong>Dependencia fisica:</strong> ' + resultado.sel_dependencias_fisicas.length + ' seleccionadas</label><br>');
                    } else {
                        $('#tablero_'+tablero+' #filtros_aplicados').append('<label><strong>Dependencia fisica:</strong> 1 seleccionada</label><br>');
                    }
                }
                if (resultado.sel_dependencias_presupuestarias.length>0) {
                    if (resultado.sel_dependencias_presupuestarias.length>1) {
                        $('#tablero_'+tablero+' #filtros_aplicados').append('<label><strong>Dependencia presupuestaria:</strong> ' + resultado.sel_dependencias_presupuestarias.length + ' seleccionadas</label><br>');
                    } else {
                        $('#tablero_'+tablero+' #filtros_aplicados').append('<label><strong>Dependencia presupuestaria:</strong> 1 seleccionada</label><br>');
                    }
                }
                if (resultado.sel_estudios.length>0) {
                    if (resultado.sel_estudios.length>1) {
                        $('#tablero_'+tablero+' #filtros_aplicados').append('<label><strong>Nivel de estudio:</strong> ' + resultado.sel_estudios.length + ' seleccionados</label><br>');
                    } else {
                        $('#tablero_'+tablero+' #filtros_aplicados').append('<label><strong>Nivel de estudio:</strong> 1 seleccionado</label><br>');
                    }
                }
                if (resultado.sel_estudios_mayor.length>0) {
                    if (resultado.sel_estudios_mayor.length>1) {
                        $('#tablero_'+tablero+' #filtros_aplicados').append('<label><strong>Nivel de estudio mayor:</strong> ' + resultado.sel_estudios_mayor.length + ' seleccionados</label><br>');
                    } else {
                        $('#tablero_'+tablero+' #filtros_aplicados').append('<label><strong>Nivel de estudio mayor:</strong> 1 seleccionado</label><br>');
                    }
                }
                if (resultado.sel_secretarias.length>0) {
                    if (resultado.sel_secretarias.length>1) {
                        $('#tablero_'+tablero+' #filtros_aplicados').append('<label><strong>Secretaria:</strong> ' + resultado.sel_secretarias.length + ' seleccionadas</label><br>');
                    } else {
                        $('#tablero_'+tablero+' #filtros_aplicados').append('<label><strong>Secretaria:</strong> 1 seleccionada</label><br>');
                    }
                }
                if (resultado.sel_subsecretarias.length>0) {
                    if (resultado.sel_subsecretarias.length>1) {
                        $('#tablero_'+tablero+' #filtros_aplicados').append('<label><strong>Subecretaria:</strong> ' + resultado.sel_subsecretarias.length + ' seleccionadas</label><br>');
                    } else {
                        $('#tablero_'+tablero+' #filtros_aplicados').append('<label><strong>Subecretaria:</strong> 1 seleccionada</label><br>');
                    }
                }
                if (resultado.sel_grupos_liquidacion.length>0) {
                    if (resultado.sel_grupos_liquidacion.length>1) {
                        $('#tablero_'+tablero+' #filtros_aplicados').append('<label><strong>Grupo de Liquidacion:</strong> ' + resultado.sel_grupos_liquidacion.length + ' seleccionados</label><br>');
                    } else {
                        $('#tablero_'+tablero+' #filtros_aplicados').append('<label><strong>Grupo de Liquidacion:</strong> 1 seleccionado</label><br>');
                    }
                }
                if (resultado.sel_edades!=="{{$data[$tablero]['sel_edades_default']}}") {
                    valores = resultado.sel_edades.replace('[', '').replace(']', '').split(',')
                    $('#tablero_'+tablero+' #filtros_aplicados').append('<label><strong>Edad:</strong> entre ' + valores[0] + ' y ' + valores[1] + '</label><br>');
                }
                if (resultado.sel_antiguedad!=="{{$data[$tablero]['sel_antiguedad_default']}}") {
                    valores = resultado.sel_antiguedad.replace('[', '').replace(']', '').split(',')
                    $('#tablero_'+tablero+' #filtros_aplicados').append('<label><strong>Antiguedad:</strong> entre ' + valores[0] + ' y ' + valores[1] + '</label><br>');
                }
                if (resultado.sel_remuneraciones!=="{{$data[$tablero]['sel_remuneraciones_default']}}") {
                    valores = resultado.sel_remuneraciones.replace('[', '').replace(']', '').split(',')
                    $('#tablero_'+tablero+' #filtros_aplicados').append('<label><strong>Remuneracion:</strong> entre ' + valores[0] + ' y ' + valores[1] + '</label><br>');
                }
            }



        },
    });

}

$(document).ready(function(e) {

    console.log("RESULTADO", {{$actual}});

    @foreach ($config['tableros'] as $key => $tablero)

        @if ($config['filtros']['edad'])
            $('#tablero_{{$key}} #edad').on('change', function () {
                values = $('#tablero_{{$key}} #edad').attr('data-value');
                values = values.split(',');
                $('#tablero_{{$key}} #edad_label').text("Edad: entre " + values[0] + " y " + values[1]);
            });
            $('#tablero_{{$key}} #edad').change();
        @endif        

        @if ($config['filtros']['antiguedad'])
            $('#tablero_{{$key}} #antiguedad').on('change', function () {
                values = $('#tablero_{{$key}} #antiguedad').attr('data-value');
                values = values.split(',');
                $('#tablero_{{$key}} #antiguedad_label').text("Antiguedad: entre " + values[0] + " y " + values[1] + " años");
            });
            $('#tablero_{{$key}} #antiguedad').change();
        @endif

        @if ($config['filtros']['remuneracion'])
            $('#tablero_{{$key}} #remuneracion').on('change', function () {
                values = $('#tablero_{{$key}} #remuneracion').attr('data-value');
                values = values.split(',');
                $('#tablero_{{$key}} #remuneracion_label').text("Remuneración: entre " + values[0] + " y " + values[1]);
            });
            $('#tablero_{{$key}} #remuneracion').change();
        @endif
    

        $('#tablero_{{$key}} #periodo').on('change', function () {
            //console.log("PER", {{$tablero}}, this.value)
            cargarDatos('{{$key}}', this.value)
        });

        $('#tablero_{{$key}} #periodo').change();

        @if ($config['filtros']['tipo_planta'] && $data[$key]['agentes']!==null)
            $('#tablero_{{$key}} #planta').multipleSelect('setSelects', resultadoTableros[{{$key}}].sel_plantas)
        @endif
        
        @if ($config['filtros']['dependencia'] && $data[$key]['agentes']!==null)
            $('#tablero_{{$key}} #dependencia').multipleSelect('setSelects', resultadoTableros[{{$key}}].sel_dependencias)
        @endif

        @if ($config['filtros']['ubicacion2'] && $data[$key]['agentes']!==null)
            $('#tablero_{{$key}} #ubicacion2').multipleSelect('setSelects', resultadoTableros[{{$key}}].sel_ubicacion2)
        @endif

        @if ($config['filtros']['ubicacion3'] && $data[$key]['agentes']!==null)
            $('#tablero_{{$key}} #ubicacion3').multipleSelect('setSelects', resultadoTableros[{{$key}}].sel_ubicacion3)
        @endif
        
        @if ($config['filtros']['dependencia_fisica'] && $data[$key]['agentes']!==null)
            $('#tablero_{{$key}} #dependencia_fisica').multipleSelect('setSelects', resultadoTableros[{{$key}}].sel_dependencias_fisicas)
        @endif

        @if ($config['filtros']['dependencia_presupuestaria'] && $data[$key]['agentes']!==null)
            $('#tablero_{{$key}} #dependencia_presupuestaria').multipleSelect('setSelects', resultadoTableros[{{$key}}].sel_dependencias_presupuestarias)
        @endif

        @if ($config['filtros']['nivel_estudio'] && $data[$key]['agentes']!==null)
            $('#tablero_{{$key}} #estudios').multipleSelect('setSelects', resultadoTableros[{{$key}}].sel_estudios)
        @endif

        @if ($config['filtros']['nivel_estudio_mayor'] && $data[$key]['agentes']!==null)
            $('#tablero_{{$key}} #estudios_mayor').multipleSelect('setSelects', resultadoTableros[{{$key}}].sel_estudios_mayor)
        @endif

        @if ($config['filtros']['secretaria'] && $data[$key]['agentes']!==null)
            $('#tablero_{{$key}} #secretaria').multipleSelect('setSelects', resultadoTableros[{{$key}}].sel_secretarias)
        @endif

        @if ($config['filtros']['subsecretaria'] && $data[$key]['agentes']!==null)
            $('#tablero_{{$key}} #subsecretaria').multipleSelect('setSelects', resultadoTableros[{{$key}}].sel_subsecretarias)
        @endif

        @if ($config['filtros']['grupo_liquidacion'] && $data[$key]['agentes']!==null)
            $('#tablero_{{$key}} #grupos_liquidacion').multipleSelect('setSelects', resultadoTableros[{{$key}}].sel_grupos_liquidacion)
        @endif

    @endforeach
    

});


function aplicarFiltro(elemento, servidor, valor) {
    //console.log(elemento, servidor, valor)

    if (valor.includes(',')) {
        //console.log("SLIDER", $('#tablero_' + servidor + ' #' + elemento));
        $('#' + elemento).remove();
        var div = document.createElement('input');
        div.setAttribute('name', elemento);
        div.setAttribute('value', valor);
        //console.log(document.querySelector("#tablero_" + servidor + " #proceso"), div); //return;
        document.querySelector("#tablero_" + servidor + " #proceso").appendChild(div);
    } else {
        //console.log("SELECT", $('#tablero_' + servidor + "#" + elemento)); //return;
        $('#tablero_' + servidor + " #" + elemento).multipleSelect('setSelects', [valor]);
    }

    //$('#id_tablero').val(servidor);

    $('#tablero_' + servidor + ' #proceso').submit();
}

</script>

@endpush