@extends('common.app')

@push('css')
<link href="{{ asset('assets/css/multiple-select.css') }}" rel="stylesheet">
<link href="{{ asset('assets/css/bootstrap-slider.css') }}" rel="stylesheet">
@endpush


@section('content')

<div class="nr-tablero">
    @php
        // Totales y promedios calculados en procesarTabla (clave "kpi" del resultado)
        $nrK = (isset($data['kpi']) && is_array($data['kpi'])) ? $data['kpi'] : null;
        // Sin funciones anónimas: el servidor usa PHP 5.1
        $nrMeses = array(1 => 'enero', 'febrero', 'marzo', 'abril', 'mayo', 'junio', 'julio', 'agosto', 'septiembre', 'octubre', 'noviembre', 'diciembre');
        $nrEdad = ($nrK && $nrK['n_edad'] > 0) ? $nrK['s_edad'] / $nrK['n_edad'] : null;
        $nrAnt = ($nrK && $nrK['n_ant'] > 0) ? $nrK['s_ant'] / $nrK['n_ant'] : null;
        $nrRem = ($nrK && $nrK['n_rem'] > 0) ? $nrK['s_rem'] / $nrK['n_rem'] : null;
        $nrPresAnio = ($nrK && $nrK['n_pres_anio'] > 0) ? $nrK['s_pres_anio'] / $nrK['n_pres_anio'] : null;
        $nrPresMes = ($nrK && $nrK['n_pres_mes'] > 0) ? $nrK['s_pres_mes'] / $nrK['n_pres_mes'] : null;
        // Mismos umbrales que la grilla de presencialidad: 75 % o más, 50 a 74 %, menos de 50 %
        if ($nrPresAnio === null) {
            $nrEstPres = array('na', 'Sin datos');
        } elseif ($nrPresAnio >= 75) {
            $nrEstPres = array('ok', 'Normal');
        } elseif ($nrPresAnio >= 50) {
            $nrEstPres = array('warn', 'Revisar');
        } else {
            $nrEstPres = array('danger', 'Baja');
        }
    @endphp
    <div class="page-h">
        <div>
            <span class="eyebrow">Tablero de nómina</span>
            <h1>Nómina seleccionada</h1>
            <p>Use “Filtrar” sobre una dependencia, un gráfico o una tabla para acotar la nómina.</p>
        </div>
        <div class="acciones">
            <a href="/reposv_personal/descargar/{{$data['hash']}}" class="nbtn"><svg class="i"><use xlink:href="#i-download"></use></svg>Descargar datos generales</a>
            <a href="/reposv_personal/descargar-pres/{{$data['hash']}}" class="nbtn primary"><svg class="i"><use xlink:href="#i-download"></use></svg>Descargar presencialidad</a>
        </div>
    </div>

    {{-- Resumen de la nómina seleccionada --}}
    <div class="kpis5">
        <div class="ncard kpi">
            <span class="kpi-l">Agentes seleccionados</span>
            <span class="kpi-n" id="total_agentes">Cargando…</span>
            <span class="kpi-d" id="porcentaje_agentes"></span>
        </div>
        <div class="ncard kpi">
            <span class="kpi-l">Presencialidad {{ $nrK ? $nrK['anio'] : '' }}</span>
            <span class="kpi-n">{{ $nrPresAnio !== null ? number_format($nrPresAnio, 1, ',', '.') . ' %' : '—' }}</span>
            <span class="kpi-d">
                <span class="pres {{ $nrEstPres[0] }}">{{ $nrEstPres[1] }}</span>
                @if ($nrPresMes !== null && $nrK['mes'] >= 1 && $nrK['mes'] <= 12)
                    {{ ucfirst($nrMeses[$nrK['mes']]) }}: {{ number_format($nrPresMes, 1, ',', '.') }} %
                @endif
            </span>
        </div>
        <div class="ncard kpi">
            <span class="kpi-l">Edad promedio</span>
            <span class="kpi-n">{{ $nrEdad !== null ? round($nrEdad) . ' años' : '—' }}</span>
            <span class="kpi-d">{{ $nrK ? number_format($nrK['mayores_60'], 0, ',', '.') : '—' }} agentes de 60 años o más</span>
        </div>
        <div class="ncard kpi">
            <span class="kpi-l">Antigüedad promedio</span>
            <span class="kpi-n">{{ $nrAnt !== null ? number_format($nrAnt, 1, ',', '.') . ' años' : '—' }}</span>
            <span class="kpi-d">{{ $nrK ? number_format($nrK['ingresos_anio'], 0, ',', '.') . ' ingresos en ' . $nrK['anio'] : '' }}</span>
        </div>
        <div class="ncard kpi">
            <span class="kpi-l">Remuneración bruta media</span>
            <span class="kpi-n">{{ $nrRem !== null ? '$ ' . number_format($nrRem, 0, ',', '.') : '—' }}</span>
            <span class="kpi-d">Mensual por agente{{ $nrK && $nrK['n_rem'] ? ' · ' . number_format($nrK['n_rem'], 0, ',', '.') . ' con liquidación' : '' }}</span>
        </div>
    </div>

    @if ($data['agentes'])
    <!-- TABLA PRINCIPAL - SECRETARIAS -->
    <div>
        <div class="card" id="tarjeta_principal" style="height: calc(100vh - 220px);">
            <div class="card-header">
                <h5 class="card-title">
                    MINISTERIO DE ECONOMIA
                    <span class="filtro-warning" onclick="aplicarFiltroNivel0()" id="quitar_filtros_organismo">
                        QUITAR FILTROS
                    </span>
                </h5>
                {{-- <span class="contador">
                    <i class="fa fa-user text-secondary mr-1" aria-hidden="true"></i>
                    {{$arbol['total']}}
                </span> --}}
                <span class="contador">
                    Agentes
                </span>
                <span class="contador porcentaje">
                    % Ag.
                </span>
                <span class="contador presencialidad">
                    % Pres.
                </span>
                <div class="card-tools">
                    <button type="button" class="btn btn-tool" data-card-widget="maximize"><i class="fa fa-expand"></i></button>
                </div>
            </div>
            <div class="card-body p-0 m-0" style="height:284px;overflow:auto;">
                <div id="accordion" class="collapsable">
                    @php
                        $root = config('reposv.codep_organismo');
                        $depdirecta = 'PERSONAL CON DEPENDENCIA DIRECTA';
                    @endphp

                    @foreach ($arbol as $key => $val)
                        @if ($key != 'total')

                            {{-- REGISTRO NORMAL / ARBOL DE DATOS --}}
                            @if ($key != 'BAJA')

                                @if (isset($val['subsecretarias']))
                                    <div class="item collapsed" data-tipo="{{$val['tipo']}}" data-valor="{{$key}}" data-toggle="collapse" 
                                        data-target="#collapse1_{{$key}}" aria-expanded="false" aria-controls="collapse1_{{$key}}">
                                @else
                                    <div class="item disabled" data-tipo="{{$val['tipo']}}" data-valor="{{$key}}">
                                @endif
                                    <span>
                                        @if (isset($val['subsecretarias']))
                                            <i class="flecha fa fa-caret-right mr-2 ml-1" aria-hidden="true"></i>
                                        @else
                                            <i class="mr-2">&#9679;</i>
                                        @endif
                                        {{$key != $root ? $key . ' - ' . $val['descripcion'] : $depdirecta}}
                                        <span class="filtro" onclick="aplicarFiltroNivel1('{{$val['tipo']}}', '', '{{$key}}')">
                                            FILTRAR
                                        </span>
                                    </span>
                                    <span class="contador">
                                        {{-- <i class="fa fa-user text-secondary mr-1" aria-hidden="true"></i> --}}
                                        {{$val['contador']}}
                                    </span>
                                    <span class="porcentaje">
                                        <span class="badge badge-pill badge-secondary">
                                            {{ number_format(($val['contador'] / $arbol['total']) * 100, 2)}}%
                                        </span>
                                    </span>
                                    <span class="cumplimiento">
                                        <div class="progress">
                                            @php $porcentaje = number_format(($val['cumplimiento'] / $val['contador']), 2); @endphp
                                            <div class="progress-bar bg-info" role="progressbar" style="width: {{ $porcentaje }}%" 
                                                aria-valuenow="{{ $porcentaje }}" aria-valuemin="0" aria-valuemax="100" >
                                            </div>
                                            <span class="texto-porcentaje">{{ $porcentaje }}%</span>
                                        </div>
                                    </span>

                                </div>

                                @if (isset($val['subsecretarias']))
                                <div id="collapse1_{{$key}}" class="collapse" data-parent2="#accordion">
                                    @foreach ($val['subsecretarias'] as $key2 => $val2)
                                        @if ($key2 != 'total')
                                            @if (isset($val2['direcciones']))
                                                <div class="item collapsed" data-tipo="{{$val2['tipo']}}" data-valor="{{$key2}}" data-toggle="collapse" 
                                                    data-target="#collapse2_{{$key2}}" aria-expanded="false" aria-controls="collapse2_{{$key2}}">
                                            @else
                                                <div class="item disabled" data-tipo="{{$val2['tipo']}}" data-valor="{{$key2}}">
                                            @endif
                                                <span style="padding-left: 12px;">
                                                    @if (isset($val2['direcciones']))
                                                        <i class="flecha fa fa-caret-right mr-2 ml-2" aria-hidden="true"></i>
                                                    @else
                                                        <i class="ml-1 mr-2">&#9679;</i>
                                                    @endif
                                                    {{$key2 != $key ? $key2 . ' - ' . $val2['descripcion'] : $depdirecta}}
                                                    <span class="filtro" onclick="aplicarFiltroNivel1('{{$val2['tipo']}}', '', '{{$key2}}')">
                                                        FILTRAR
                                                    </span>
                                                </span>
                                                <span class="contador">
                                                    {{-- <i class="fa fa-user text-secondary mr-1" aria-hidden="true"></i> --}}
                                                    {{$val2['contador']}}
                                                </span>
                                                <span class="porcentaje">
                                                    <span class="badge badge-pill badge-secondary">
                                                        {{ number_format(($val2['contador'] / $val['contador']) * 100, 2)}}%
                                                    </span>
                                                </span>
                                                <span class="cumplimiento">
                                                    <div class="progress">
                                                        @php $porcentaje = number_format(($val2['cumplimiento'] / $val2['contador']), 2); @endphp
                                                        <div class="progress-bar bg-info" role="progressbar" style="width: {{ $porcentaje }}%" 
                                                            aria-valuenow="{{ $porcentaje }}" aria-valuemin="0" aria-valuemax="100" >
                                                        </div>
                                                        <span class="texto-porcentaje">{{ $porcentaje }}%</span>
                                                    </div>
                                                </span>
                                            </div>

                                            @if (isset($val2['direcciones']))
                                            <div id="collapse2_{{$key2}}" class="collapse" data-parent2="#collapse1_{{$key}}">
                                                @foreach ($val2['direcciones'] as $key3 => $val3)
                                                    @if ($key3 != 'total')
                                                        @if (isset($val3['dependencias']))
                                                        <div class="item collapsed" data-tipo="{{$val3['tipo']}}"  data-valor="{{$key3}}" data-toggle="collapse" 
                                                            data-target="#collapse3_{{$key3}}" aria-expanded="false" aria-controls="collapse3_{{$key3}}">
                                                        @else
                                                        <div class="item disabled" data-tipo="{{$val3['tipo']}}"  data-valor="{{$key3}}">
                                                        @endif
                                                            <span style="padding-left: 24px;">
                                                                @if (isset($val3['dependencias']))
                                                                    <i class="flecha fa fa-caret-right mr-2 ml-2" aria-hidden="true"></i>
                                                                @else
                                                                    <i class="ml-1 mr-2">&#9679;</i>
                                                                @endif
                                                                {{$key3 != $key2 ? $key3 . ' - ' . $val3['descripcion'] : $depdirecta}}
                                                                <span class="filtro" onclick="aplicarFiltroNivel1('{{$val3['tipo']}}', '', '{{$key3}}')">
                                                                    FILTRAR
                                                                </span>
                                                            </span>
                                                            <span class="contador">
                                                                {{-- <i class="fa fa-user text-secondary mr-1" aria-hidden="true"></i> --}}
                                                                {{$val3['contador']}}
                                                            </span>
                                                            <span class="porcentaje">
                                                                <span class="badge badge-pill badge-secondary">
                                                                    {{ number_format(($val3['contador'] / $val2['contador']) * 100, 2)}}%
                                                                </span>
                                                            </span>
                                                            <span class="cumplimiento">
                                                                <div class="progress">
                                                                    @php $porcentaje = number_format(($val3['cumplimiento'] / $val3['contador']), 2); @endphp
                                                                    <div class="progress-bar bg-info" role="progressbar" style="width: {{ $porcentaje }}%" 
                                                                        aria-valuenow="{{ $porcentaje }}" aria-valuemin="0" aria-valuemax="100" >
                                                                    </div>
                                                                    <span class="texto-porcentaje">{{ $porcentaje }}%</span>
                                                                </div>
                                                            </span>
                                                        </div>

                                                        @if (isset($val3['dependencias']))
                                                        <div id="collapse3_{{$key3}}" class="collapse" data-parent2="#collapse2_{{$key2}}">
                                                            @foreach ($val3['dependencias'] as $key4 => $val4)
                                                                @if ($key4 != 'total')
                                                                    <div class="item disabled" data-tipo="dependencia" data-valor="{{$key4}}">
                                                                        <span class="ml-4">
                                                                            <i class="mr-2 ml-3">&#9679;</i>
                                                                            {{$key4 != $key3 ? $key4 . ' - ' . $val4['descripcion'] : $depdirecta}}
                                                                            <span class="filtro" onclick="aplicarFiltroNivel1('dependencia', '', '{{$key4=='A' ? $key3 : $key4}}')">
                                                                                FILTRAR
                                                                            </span>
                                                                        </span>
                                                                        <span class="contador">
                                                                            {{-- <i class="fa fa-user text-secondary mr-1" aria-hidden="true"></i> --}}
                                                                            {{$val4['contador']}}
                                                                        </span>
                                                                        <span class="porcentaje">
                                                                            <span class="badge badge-pill badge-secondary">
                                                                                {{ number_format(($val4['contador'] / $val3['contador']) * 100, 2)}}%
                                                                            </span>
                                                                        </span>
                                                                        <span class="cumplimiento">
                                                                            <div class="progress">
                                                                                @php $porcentaje = number_format(($val4['cumplimiento'] / $val4['contador']), 2); @endphp
                                                                                <div class="progress-bar bg-info" role="progressbar" style="width: {{ $porcentaje }}%" 
                                                                                aria-valuenow="{{ $porcentaje }}" aria-valuemin="0" aria-valuemax="100" >
                                                                            </div>
                                                                            <span class="texto-porcentaje">{{ $porcentaje }}%</span>
                                                                            </div>
                                                                        </span>
                                                                    </div>
                                                                @endif
                                                            @endforeach
                                                        </div>
                                                        @endif
                                                    @endif
                                                @endforeach
                                            </div>
                                            @endif
                                        @endif
                                    @endforeach
                                </div>
                                @endif

                            {{-- PERSONAL EN SITUACION DE BAJA --}}
                            @elseif ($key == 'BAJA')
                                <div class="item disabled">
                                    <span>
                                        <i class="mr-2">&#9679;</i>
                                        PERSONAL EN SITUACION DE BAJA
                                    </span>
                                    <span class="contador">
                                        <i class="fa fa-user text-secondary mr-1" aria-hidden="true"></i>
                                        {{$val['contador']}}
                                    </span>
                                    <span class="porcentaje">
                                        <span class="badge badge-pill badge-secondary">
                                            {{ number_format(($val['contador'] / $arbol['total']) * 100, 2)}}%
                                        </span>
                                    </span>
                                </div>
                            @endif
                        @endif
                    @endforeach
                   
                </div>
            </div>
        </div>
    </div>


    <script>
        const seleccionado = @json($seleccionado);

        function cambiarElemento(id, tipo) {
            var element = document.querySelector('[data-tipo="' + tipo + '"][data-valor="' + id + '"]');
            
            element.style.backgroundColor = 'var(--sel-bg)';

            element.querySelector('.filtro').innerHTML = 'QUITAR';
            element.querySelector('.filtro').classList.add('quitar');
            element.querySelector('.filtro').onclick = function() {
                agregarFiltroQuitar(id, tipo);
            };

            expandirPadre(element);
           
        }

        function expandirPadre(elemento) {
            //console.log("Expandiendindo", elemento.getAttribute('data-tipo'), elemento.getAttribute('data-valor'));
            var padre = elemento.parentNode;
            
            if (padre.classList.contains('collapse')) {
                document.querySelector('[aria-controls="' + padre.id + '"]').style.backgroundColor = 'var(--sel-parent-bg)';
                document.querySelector('[aria-controls="' + padre.id + '"]').setAttribute('aria-expanded', "true");
                padre.classList.add('show');
                expandirPadre(padre);
            }
        }

        function agregarFiltroQuitar(id, tipo) {
            let llave = tipo=='secretaria' ? 'secretarias' 
                : (tipo=='subsecretaria' ? 'subsecretarias' 
                    : (tipo=='dir_general' ? 'dir_generales' : 'dependencias')
                )

            let valores = seleccionado[llave];
            valores = valores.filter(item => item !== id);
            
            if (valores.length > 0) {
                $('#'+tipo).multipleSelect('setSelects', valores);    
            } else {
                $('#'+tipo).multipleSelect('checkAll');
            }

            document.getElementById('proceso').submit();
        }
        
        $(document).ready(function () {
            var tipos = ['secretaria', 'subsecretaria', 'dir_general', 'dependencia'];

            tipos.forEach(tipo => {

                let llave = tipo=='secretaria' ? 'secretarias' 
                : (tipo=='subsecretaria' ? 'subsecretarias' 
                    : (tipo=='dir_general' ? 'dir_generales' : 'dependencias')
                )

                if (seleccionado[llave].length > 0) {
                    datos = document.querySelectorAll('[data-tipo="' + tipo + '"]');

                    datos.forEach(element => {
                        if (seleccionado[llave].includes(element.getAttribute('data-valor'))) {
                            cambiarElemento(element.getAttribute('data-valor'), element.getAttribute('data-tipo'));
                        };
                    })
                }
                
            })


            $('#accordion').on('show.bs.collapse', function (e) {
                let icon = $(e.target)
                    .prev('.item')
                    .find('.flecha');

                icon.removeClass('fa-caret-right').addClass('fa-caret-down');
            });

            $('#accordion').on('hide.bs.collapse', function (e) {
                let icon = $(e.target)
                    .prev('.item')
                    .find('.flecha');

                icon.removeClass('fa-caret-down').addClass('fa-caret-right');
            });
        });
    </script>
    
    
    <div class="charts-grid" id="nr-graficos">
        @php $left = true; @endphp

        <!-- TABLA TIPOS DE PLANTA -->
        @if ($config['graficos']['tipo_planta'])
        <div class="chart-col">
            <div class="card">
                <div class="card-header">
                    <h5 class="card-title">
                        Tipo de planta
                        <span class="filtro-warning" onclick="quitarFiltros('planta')" id="filtro_planta">
                            QUITAR FILTROS
                        </span>
                    </h5>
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
                            @foreach ($data['res_plantas'] as $key => $val)
                            <tr>
                                <td class="filtrable" onclick="aplicarFiltroConKey('planta', '', '{{$key}}')">{{$key}}</td>
                                <td class="text-center">{{$val}}</td>
                                <td class="text-center">
                                    <span class="badge badge-pill badge-secondary">
                                        {{ number_format(($val / $data['agentes']) * 100, 2)}}%
                                    </span>
                                </td>
                            </tr>
                            @endforeach
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
        @php $left = !$left; @endphp
        @endif

        <!-- TABLA DEPENDENCIAS -->
        @if ($config['graficos']['dependencia'])
        <div class="chart-col">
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
                            @foreach ($data['res_dependencias'] as $key => $val)
                            <tr>
                                <td class="filtrable" onclick="aplicarFiltro('dependencia', '', '{{$key}}')">{{$key}}</td>
                                <td class="text-center">{{$val}}</td>
                                <td class="text-center">
                                    <span class="badge badge-pill badge-secondary">
                                        {{ number_format(($val / $data['agentes']) * 100, 2)}}%
                                    </span>
                                </td>
                            </tr>
                            @endforeach
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
        @php $left = !$left; @endphp
        @endif

        <!-- TABLA UBICACION -->
        @if ($config['graficos']['ubicacion'])
        <div class="chart-col">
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
                            @foreach ($data['res_ubicacion'] as $key => $val)
                            <tr>
                                <td class="filtrable" onclick="aplicarFiltro('ubicacion', '', '{{$key}}')">{{$key}}</td>
                                <td class="text-center">{{$val}}</td>
                                <td class="text-center">
                                    <span class="badge badge-pill badge-secondary">
                                        {{ number_format(($val / $data['agentes']) * 100, 2)}}%
                                    </span>
                                </td>
                            </tr>
                            @endforeach
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
        @php $left = !$left; @endphp
        @endif


        <!-- GRAFICO NIVEL DE ESTUDIOS -->
        @if ($config['graficos']['nivel_estudio'])
        <div class="chart-col">
            <div class="card">
                <div class="card-header">
                    <h5 class="card-title">
                        Nivel de Estudio
                        <span class="filtro-warning" onclick="quitarFiltros('estudios')" id="filtro_estudios">
                            QUITAR FILTROS
                        </span>
                    </h5>
                    <div class="card-tools">
                        <button type="button" class="btn btn-tool" data-card-widget="maximize"><i class="fa fa-expand"></i></button>
                    </div>
                </div>
                <div class="card-body" style="height:284px;">
                    <canvas id="graficoNivelEstudio_1"></canvas>
                </div>
            </div>
        </div>
        @php $left = !$left; @endphp
        @endif

        <!-- GRAFICO NIVEL DE ESTUDIOS MAYOR -->
        @if ($config['graficos']['nivel_estudio_mayor'])
        <div class="chart-col">
            <div class="card">
                <div class="card-header">
                    <h5 class="card-title">
                        Nivel de Estudio Mayor
                        <span class="filtro-warning" onclick="quitarFiltros('estudios_mayor')" id="filtro_estudios_mayor">
                            QUITAR FILTROS
                        </span>
                    </h5>
                    <div class="card-tools">
                        <button type="button" class="btn btn-tool" data-card-widget="maximize"><i class="fa fa-expand"></i></button>
                    </div>
                </div>
                <div class="card-body" style="height:284px;">
                    <canvas id="graficoNivelEstudioMayor_1"></canvas>
                </div>
            </div>
        </div>
        @php $left = !$left; @endphp
        @endif

        <!-- GRAFICO EDAD -->
        @if ($config['graficos']['edad'])
        <div class="chart-col">
            <div class="card">
                <div class="card-header">
                    <h5 class="card-title">
                        Edad
                        <span class="filtro-warning" onclick="quitarFiltrosSlider('edad')" id="filtro_edad">
                            QUITAR FILTROS
                        </span>
                    </h5>
                    <div class="card-tools">
                        <button type="button" class="btn btn-tool" data-card-widget="maximize"><i class="fa fa-expand"></i></button>
                    </div>
                </div>
                <div class="card-body" style="height:284px;">
                    <canvas id="graficoEdad_1"></canvas>
                </div>
            </div>
        </div>
        @php $left = !$left; @endphp
        @endif

        <!-- GRAFICO ANTIGUEDAD -->
        @if ($config['graficos']['antiguedad'])
        <div class="chart-col">
            <div class="card">
                <div class="card-header">
                    <h5 class="card-title">
                        Antiguedad
                        <span class="filtro-warning" onclick="quitarFiltrosSlider('antiguedad')" id="filtro_antiguedad">
                            QUITAR FILTROS
                        </span>
                    </h5>
                    <div class="card-tools">
                        <button type="button" class="btn btn-tool" data-card-widget="maximize"><i class="fa fa-expand"></i></button>
                    </div>
                </div>
                <div class="card-body" style="height:284px;">
                    <canvas id="graficoAntiguedad_1"></canvas>
                </div>
            </div>
        </div>
        @php $left = !$left; @endphp
        @endif

        <!-- GRAFICO INGRESOS POR AÑO -->
        @if ($config['graficos']['ingresos_anual'])
        <div class="chart-col">
            <div class="card">
                <div class="card-header">
                    <h5 class="card-title">
                        Ingresos por año
                    </h5>
                    <div class="card-tools">
                        <button type="button" class="btn btn-tool" data-card-widget="maximize"><i class="fa fa-expand"></i></button>
                    </div>
                </div>
                <div class="card-body" style="height:284px;">
                    <canvas id="graficoIngresos_1"></canvas>
                </div>
            </div>
        </div>
        @php $left = !$left; @endphp
        @endif
        
        <!-- GRAFICO REMUNERACIONES -->
        @if ($config['graficos']['remuneracion'])
        <div class="chart-col">
            <div class="card">
                <div class="card-header">
                    <h5 class="card-title">
                        Remuneraciones
                        <span class="filtro-warning" onclick="quitarFiltrosSlider('remuneracion')" id="filtro_remuneracion">
                            QUITAR FILTROS
                        </span>
                    </h5>
                    <div class="card-tools">
                        <button type="button" class="btn btn-tool" data-card-widget="maximize"><i class="fa fa-expand"></i></button>
                    </div>
                </div>
                <div class="card-body" style="height:284px;">
                    <canvas id="graficoRemuneraciones_1"></canvas>
                </div>
            </div>
        </div>
        @php $left = !$left; @endphp
        @endif


    </div>


    <!-- PREVIEW LISTA AGENTES -->
    <div id="nr-agentes">
        <div class="card agentes-card">
            <div class="card-header">
                <div class="d-flex">
                    <span id="tab_agentes" class="card-tab active mr-2" onclick="toggleTabAgentes()">Datos Generales</span>
                    <span id="tab_presencialidad" class="card-tab" onclick="toggleTabAgentes()">Presencialidad</span>
                </div>
                {{-- <h5 class="text-bold">Agentes</h5> --}}
                <div class="d-flex">
                    {{-- <span class="btn btn-success btn-sm" style="padding: 1px 10px; margin: 0 10px 5px;"
                        id="btn_cumplimiento">
                        Ver Presencialidad
                    </span> --}}
                    <form action="" method="GET" id="form_buscar" class="mi-buscador">
                        <mi-buscador valor="{{$buscar}}" form="form_buscar"
                            placeholder="Buscar por nombre, DNI o legajo">
                            <!-- El cuadro de texto de busqueda se genera con javascript-->
                        </mi-buscador>
                    </form>
                </div>
            </div>
            <div class="card-body p-0 m-0" style="overflow:auto;max-height:360px;">
                
                <table class="table table-simple-scroll" {{-- style="min-height: 360px; height: 360px; max-height: 360px; max-width: 100%;" --}}>
                    <thead style="position: sticky;top: -1px;z-index: 1;">
                        <tr>
                            {{-- COLUMNAS PREVIEW PERSONALIZABLE --}}
                            @foreach(array_values($config['preview']) as $val)
                                <th class="col_normal @if($loop->index > 3) text-center @endif">{{$val}}</th>
                            @endforeach

                            {{-- COLUMNAS PREVIEW CUMPLIMIENTO HORARIO --}}
                            <th class="col_cumplimiento" style="display:none;">Agente</th>
                            {{-- <th class="col_cumplimiento" style="display:none;">APELLIDO Y NOMBRE</th> --}}
                            {{-- <th class="col_cumplimiento text-center" style="display:none;">DEPENDENCIA</th> --}}
                            <th class="col_cumplimiento text-center" style="display:none;">Vínc.</th>
                            <th class="col_cumplimiento mes text-center" style="display:none;">ENE</th>
                            <th class="col_cumplimiento mes text-center" style="display:none;">FEB</th>
                            <th class="col_cumplimiento mes text-center" style="display:none;">MAR</th>
                            <th class="col_cumplimiento mes text-center" style="display:none;">ABR</th>
                            <th class="col_cumplimiento mes text-center" style="display:none;">MAY</th>
                            <th class="col_cumplimiento mes text-center" style="display:none;">JUN</th>
                            <th class="col_cumplimiento mes text-center" style="display:none;">JUL</th>
                            <th class="col_cumplimiento mes text-center" style="display:none;">AGO</th>
                            <th class="col_cumplimiento mes text-center" style="display:none;">SEP</th>
                            <th class="col_cumplimiento mes text-center" style="display:none;">OCT</th>
                            <th class="col_cumplimiento mes text-center" style="display:none;">NOV</th>
                            <th class="col_cumplimiento mes text-center" style="display:none;">DIC</th>

                            <th {{-- class="col_normal" --}} style="width: 54px;">&nbsp;</th>
                        </tr>
                    </thead>
                    <tbody id="lista_agentes">
                        {{-- @foreach ($data['preview'] as $agente)
                        <tr>
                            @foreach(array_values($agente) as $val)
                                <td>{{$val}}</td>
                            @endforeach
                        </tr>
                        @endforeach --}}
                    </tbody>
                </table>
            </div>
            <div class="card-footer">
                <div class="d-flex justify-content-between">
                    <div>
                        <span class="text-secondary flex_normal" style="display: flex; flex-direction: column-reverse;">
                            Se muestran los primeros 50 agentes. Use el buscador para encontrar a uno en particular.
                        </span>
                        <span class="flex_cumplimiento plegend" style="display: none;">
                            <span><span class="pc ok">75%</span> 75 % o más</span>
                            <span><span class="pc warn">60%</span> 50 a 74 %</span>
                            <span><span class="pc danger">40%</span> Menos de 50 %</span>
                            <span><span class="pc na">—</span> Sin datos</span>
                            <span><b class="mono">JUST</b> Novedades justificadas</span>
                            <span><b class="mono">SPART</b> Situación particular</span>
                            <span><b class="mono">REDUC</b> Reducción horaria</span>
                        </span>
                    </div>
                    {{-- Las descargas están arriba, junto al resumen, y en el menú lateral --}}
                </div>
            </div>
        </div>
    </div>
    @endif

    <div id="nr-drawer" hidden></div>

</div>
@endsection

@push('js')
<script src="{{ asset('assets/js/adminlte.min.js') }}"></script>
<script src="{{ asset('assets/js/multiple-select.js') }}"></script>
<script src="{{ asset('assets/js/bootstrap-slider.js') }}"></script>
<script src="{{ asset('assets/js/buscador-bootstrap.js') }}"></script>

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

@if ($data)
    <script src="{{ asset('assets/js/chart.js/Chart.min.js') }}"></script>

    @if ($config['graficos']['nivel_estudio'])
        <script src="{{ asset('assets/graficos/estudios.js') }}?version={{date('dmYhis')}}"></script>
    @endif

    @if ($config['graficos']['nivel_estudio_mayor'])
        <script src="{{ asset('assets/graficos/estudiosmayor.js') }}?version={{date('dmYhis')}}"></script>
    @endif

    @if ($config['graficos']['edad'])
        <script src="{{ asset('assets/graficos/edad.js') }}?version={{date('dmYhis')}}"></script>
    @endif

    @if ($config['graficos']['antiguedad'])
        <script src="{{ asset('assets/graficos/antiguedad.js') }}?version={{date('dmYhis')}}"></script>
    @endif

    @if ($config['graficos']['remuneracion'])
        <script src="{{ asset('assets/graficos/remuneraciones.js') }}?version={{date('dmYhis')}}"></script>
    @endif

    @if ($config['graficos']['ingresos_anual'])
        <script src="{{ asset('assets/graficos/ingresos.js') }}?version={{date('dmYhis')}}"></script>
    @endif

@endif

<script>

    let resultado = @json($data);
    let data = undefined;
    let cumplimiento = undefined;
    let extra = {};
    let dependencias = undefined;

    console.log(resultado);

    @if ($config['graficos']['nivel_estudio'])
        var estudios_titulos = {{ json_encode(array_keys($data['res_estudios'] ? $data['res_estudios'] : array())) }};
        var estudios_datos = {{ json_encode(array_values($data['res_estudios'] ? $data['res_estudios'] : array())) }};
        if (estudios_datos.length > 0) {
            cargarNivelEstudios('1', estudios_titulos, estudios_datos)
        }
    @endif

    @if ($config['graficos']['nivel_estudio_mayor'])
        var estudios_mayor_titulos = {{ json_encode(array_keys($data['res_estudios_mayor'] ? $data['res_estudios_mayor'] : array())) }};
        var estudios_mayor_datos = {{ json_encode(array_values($data['res_estudios_mayor'] ? $data['res_estudios_mayor'] : array())) }};
        if (estudios_mayor_datos.length > 0) {
            cargarNivelEstudiosMayor('1', estudios_mayor_titulos, estudios_mayor_datos)
        }
    @endif

    @if ($config['graficos']['edad'])
        var edad_titulos = {{ json_encode(array_keys($data['res_edades'] ? $data['res_edades'] : array())) }};
        var edad_datos = {{ json_encode(array_values($data['res_edades'] ? $data['res_edades'] : array())) }};
        if (edad_datos.length > 0) {
            cargarEdad('1', edad_titulos, edad_datos)
        }
    @endif

    @if ($config['graficos']['antiguedad'])
        var antiguedad_titulos = {{ json_encode(array_keys($data['res_antiguedad'] ? $data['res_antiguedad'] : array())) }};
        var antiguedad_datos = {{ json_encode(array_values($data['res_antiguedad'] ? $data['res_antiguedad'] : array())) }};
        if (antiguedad_datos.length > 0) {
            cargarAntiguedad('1', antiguedad_titulos, antiguedad_datos)
        }
    @endif

    @if ($config['graficos']['remuneracion'])
        var remuneraciones_titulos = {{ json_encode(array_keys($data['res_remuneraciones'] ? $data['res_remuneraciones'] : array())) }};
        var remuneraciones_datos = {{ json_encode(array_values($data['res_remuneraciones'] ? $data['res_remuneraciones'] : array())) }};
        if (remuneraciones_datos.length > 0) {
            cargarRemuneracion('1', remuneraciones_titulos, remuneraciones_datos)
        }
    @endif

    @if ($config['graficos']['ingresos_anual'])
        var ingresos_anual_titulos = {{ json_encode(array_keys($data['res_ingresos_anual'] ? $data['res_ingresos_anual'] : array())) }};
        var ingresos_anual_datos = {{ json_encode(array_values($data['res_ingresos_anual'] ? $data['res_ingresos_anual'] : array())) }};
        if (ingresos_anual_datos.length > 0) {
            cargarIngresosAnual('1', ingresos_anual_titulos, ingresos_anual_datos)
        }
    @endif


    @if ($config['filtros']['tipo_planta'])
        w = $("#planta").width();
        $('#planta').attr('multiple', 'multiple');
        $("#planta").multipleSelect({dropWidth: w});
    @endif

    @if ($config['filtros']['grupo_liquidacion'])
        w = $("#grupos_liquidacion").width();
        $('#grupos_liquidacion').attr('multiple', 'multiple');
        $("#grupos_liquidacion").multipleSelect({dropWidth: w});
    @endif


    @if ($config['filtros']['ubicacion2'])
        w = $("#ubicacion2").width();
        $('#ubicacion2').attr('multiple', 'multiple');
        $("#ubicacion2").multipleSelect({dropWidth: w});
    @endif

    @if ($config['filtros']['ubicacion3'])
        w = $("#ubicacion3").width();
        $('#ubicacion3').attr('multiple', 'multiple');
        $("#ubicacion3").multipleSelect({dropWidth: w});
    @endif

    @if ($config['filtros']['nivel_estudio'])
        w = $("#estudios").width();
        $('#estudios').attr('multiple', 'multiple');
        $("#estudios").multipleSelect({dropWidth: w});
        
    @endif

    @if ($config['filtros']['nivel_estudio_mayor'])
        w = $("#estudios_mayor").width();
        $('#estudios_mayor').attr('multiple', 'multiple');
        $("#estudios_mayor").multipleSelect({dropWidth: w});
    @endif

    @if ($config['filtros']['secretaria'])
        w = $("#secretaria").width();
        $('#secretaria').attr('multiple', 'multiple');
        $("#secretaria").multipleSelect({dropWidth: w});

        $("#secretaria").on('change', function () {
            var text = document.querySelector('#div-secretaria button span').innerHTML;
            document.querySelector('#text-secretaria').innerHTML = text == '' ? 'Todo' : text;
            document.getElementById('seleccion_secretaria').value = $(this).val();
        });
    @endif

    @if ($config['filtros']['subsecretaria'])
        w = $("#subsecretaria").width();
        $('#subsecretaria').attr('multiple', 'multiple');
        $("#subsecretaria").multipleSelect({dropWidth: w});

        $("#subsecretaria").on('change', function () {
            var text = document.querySelector('#div-subsecretaria button span').innerHTML;
            document.querySelector('#text-subsecretaria').innerHTML = text == '' ? 'Todo' : text;
            document.querySelector('#seleccion_subsecretaria').value = $(this).val();
        });
    @endif

    @if ($config['filtros']['dir_general'])
        w = $("#dir_general").width();
        $('#dir_general').attr('multiple', 'multiple');
        $("#dir_general").multipleSelect({dropWidth: w});

        $("#dir_general").on('change', function () {
            var text = document.querySelector('#div-dir_general button span').innerHTML;
            document.querySelector('#text-dir_general').innerHTML = text == '' ? 'Todo' : text;
            document.querySelector('#seleccion_dir_general').value = $(this).val();
        });
    @endif

    @if ($config['filtros']['dependencia'])
        w = $("#dependencia").width();
        $('#dependencia').attr('multiple', 'multiple');
        $("#dependencia").multipleSelect({dropWidth: w});

        $("#dependencia").on('change', function () {
            var text = document.querySelector('#div-dependencia button span').innerHTML;
            document.querySelector('#text-dependencia').innerHTML = text == '' ? 'Todo' : text;
            document.querySelector('#seleccion_dependencia').value = $(this).val();
        });
    @endif

    @if ($config['filtros']['edad'])
        $("#edad").slider({tooltip: 'always'});
    @endif

    @if ($config['filtros']['antiguedad'])
        $("#antiguedad").slider({tooltip: 'always'});
    @endif

    @if ($config['filtros']['remuneracion'])
        $("#remuneracion").slider({tooltip: 'always'});
    @endif


    $(document).ready(function(e) {
        //console.log("RESULTADO", resultado);
        //return;

        $('#periodo').on('change', function ()
        {
            //window.location.href = "{{config('app.url')}}?periodo=" + this.value;
            $('#proceso').submit();
        });

        function cargarDatosPeriodo() {

            $.ajaxSetup({async: false});  
            $.ajax({     
                type: "GET",
                url: '/reposv_personal/data/' + $('#periodo').val(), //  this.value,
                success: function (datares) {
                    data = datares;
                    console.log(data);

                    t_agentes = resultado.agentes ? resultado.agentes : 0;

                    $('#total_agentes').text(nrNum(t_agentes))

                    porcentaje = (parseInt(t_agentes) / parseInt(data.total_agentes)) * 100; 

                    $('#porcentaje_agentes').text((isFinite(porcentaje) ? porcentaje.toFixed(2).replace('.', ',') : '0') + ' % de ' + nrNum(data.total_agentes))

                    @if ($config['filtros']['tipo_planta'])
                        $('#planta').children().remove()
                        data.tipos_planta.forEach(element => {
                            $('#planta').append($('<option>', {
                                value: element.value,
                                text: element.text
                            }));
                        });
                        $('#planta').multipleSelect('refresh')
                    @endif

                    @if ($config['filtros']['ubicacion2'])
                        $('#ubicacion2').children().remove()
                        data.ubicacion2.forEach(element => {
                            $('#ubicacion2').append($('<option>', {
                                value: element,
                                text: element
                            }));
                        });
                        $('#ubicacion2').multipleSelect('refresh')
                    @endif

                    @if ($config['filtros']['ubicacion3'])
                        $('#ubicacion3').children().remove()
                        data.ubicacion3.forEach(element => {
                            $('#ubicacion3').append($('<option>', {
                                value: element,
                                text: element
                            }));
                        });
                        $('#ubicacion3').multipleSelect('refresh')
                    @endif

                    @if ($config['filtros']['nivel_estudio'])
                        $('#estudios').children().remove()
                        data.niveles_estudio.forEach(element => {
                            $('#estudios').append($('<option>', {
                                value: element,
                                text: element
                            }));
                        });
                        $('#estudios').multipleSelect('refresh')
                    @endif

                    @if ($config['filtros']['grupo_liquidacion'])
                        $('#grupos_liquidacion').children().remove()
                        data.grupos_liquidacion.forEach(element => {
                            $('#grupos_liquidacion').append($('<option>', {
                                value: element,
                                text: element
                            }));
                        });
                        $('#grupos_liquidacion').multipleSelect('refresh')
                    @endif

                    @if ($config['filtros']['nivel_estudio_mayor'])
                        $('#estudios_mayor').children().remove()
                        data.niveles_estudio_mayor.forEach(element => {
                            $('#estudios_mayor').append($('<option>', {
                                value: element,
                                text: element
                            }));
                        });
                        $('#estudios_mayor').multipleSelect('refresh')
                    @endif

                    @if ($config['filtros']['dependencia'])
                        $('#dependencia').children().remove()
                        data.dependencias.forEach(element => {
                            $('#dependencia').append($('<option>', {
                                value: element.value,
                                text: element.text
                            }));
                        });
                        $('#dependencia').multipleSelect('refresh')
                    @endif

                    @if ($config['filtros']['dir_general'])
                        $('#dir_general').children().remove()
                        data.dir_generales.forEach(element => {
                            $('#dir_general').append($('<option>', {
                                value: element.value,
                                text: element.text
                            }));
                        });
                        $('#dir_general').multipleSelect('refresh')
                    @endif

                    @if ($config['filtros']['secretaria'])
                        $('#secretaria').children().remove()
                        data.secretarias.forEach(element => {
                            $('#secretaria').append($('<option>', {
                                value: element.value,
                                text: element.text
                            }));
                        });
                        $('#secretaria').multipleSelect('refresh')
                    @endif

                    @if ($config['filtros']['subsecretaria'])
                        $('#subsecretaria').children().remove()
                        data.subsecretarias.forEach(element => {
                            $('#subsecretaria').append($('<option>', {
                                value: element.value,
                                text: element.text
                            }));
                        });
                        $('#subsecretaria').multipleSelect('refresh')
                    @endif

                    @if ($config['filtros']['dir_general'])
                        $('#dir_general').children().remove()
                        data.dir_generales.forEach(element => {
                            $('#dir_general').append($('<option>', {
                                value: element.value,
                                text: element.text
                            }));
                        });
                        $('#dir_general').multipleSelect('refresh')
                    @endif

                    /* if (resultado.agentes) {

                        $('#filtros_cargando').hide()

                        if (resultado.sel_situacion_personal) {
                            $("#filtros_aplicados").append('<label><strong>Situacion del personal:</strong> ' + $('#situacion_personal option:selected').text() + '</label><br>');
                        }
                        if (resultado.sel_plantas.length>0) {
                            if (resultado.sel_plantas.length>1) {
                                $("#filtros_aplicados").append('<label><strong>Tipo de planta:</strong> ' + resultado.sel_plantas.length + ' seleccionadas</label><br>');
                            } else {
                                $("#filtros_aplicados").append('<label><strong>Tipo de planta:</strong> 1 seleccionada</label><br>');
                            }
                        }
                        if (resultado.sel_dependencias.length>0) {
                            if (resultado.sel_dependencias.length>1) {
                                $("#filtros_aplicados").append('<label><strong>Dependencia:</strong> ' + resultado.sel_dependencias.length + ' seleccionadas</label><br>');
                            } else {
                                $("#filtros_aplicados").append('<label><strong>Dependencia:</strong> 1 seleccionada</label><br>');
                            }
                        }
                        if (resultado.sel_estudios.length>0) {
                            if (resultado.sel_estudios.length>1) {
                                $("#filtros_aplicados").append('<label><strong>Nivel de estudio:</strong> ' + resultado.sel_estudios.length + ' seleccionados</label><br>');
                            } else {
                                $("#filtros_aplicados").append('<label><strong>Nivel de estudio:</strong> 1 seleccionado</label><br>');
                            }
                        }
                        if (resultado.sel_estudios_mayor.length>0) {
                            if (resultado.sel_estudios_mayor.length>1) {
                                $("#filtros_aplicados").append('<label><strong>Nivel de estudio mayor:</strong> ' + resultado.sel_estudios_mayor.length + ' seleccionados</label><br>');
                            } else {
                                $("#filtros_aplicados").append('<label><strong>Nivel de estudio mayor:</strong> 1 seleccionado</label><br>');
                            }
                        }
                        if (resultado.sel_secretarias.length>0) {
                            if (resultado.sel_secretarias.length>1) {
                                $("#filtros_aplicados").append('<label><strong>Secretaria:</strong> ' + resultado.sel_secretarias.length + ' seleccionadas</label><br>');
                            } else {
                                $("#filtros_aplicados").append('<label><strong>Secretaria:</strong> 1 seleccionada</label><br>');
                            }
                        }
                        if (resultado.sel_subsecretarias.length>0) {
                            if (resultado.sel_subsecretarias.length>1) {
                                $("#filtros_aplicados").append('<label><strong>Subecretaria:</strong> ' + resultado.sel_subsecretarias.length + ' seleccionadas</label><br>');
                            } else {
                                $("#filtros_aplicados").append('<label><strong>Subecretaria:</strong> 1 seleccionada</label><br>');
                            }
                        }
                        if (resultado.sel_grupos_liquidacion.length>0) {
                            if (resultado.sel_grupos_liquidacion.length>1) {
                                $("#filtros_aplicados").append('<label><strong>Grupo de Liquidacion:</strong> ' + resultado.sel_grupos_liquidacion.length + ' seleccionados</label><br>');
                            } else {
                                $("#filtros_aplicados").append('<label><strong>Grupo de Liquidacion:</strong> 1 seleccionado</label><br>');
                            }
                        }
                        if (resultado.sel_edades!=="{{$data['sel_edades_default']}}") {
                            valores = resultado.sel_edades.replace('[', '').replace(']', '').split(',')
                            $("#filtros_aplicados").append('<label><strong>Edad:</strong> entre ' + valores[0] + ' y ' + valores[1] + '</label><br>');
                        }
                        if (resultado.sel_antiguedad!=="{{$data['sel_antiguedad_default']}}") {
                            valores = resultado.sel_antiguedad.replace('[', '').replace(']', '').split(',')
                            $("#filtros_aplicados").append('<label><strong>Antiguedad:</strong> entre ' + valores[0] + ' y ' + valores[1] + '</label><br>');
                        }
                        if (resultado.sel_remuneraciones!=="{{$data['sel_remuneraciones_default']}}") {
                            valores = resultado.sel_remuneraciones.replace('[', '').replace(']', '').split(',')
                            $("#filtros_aplicados").append('<label><strong>Remuneracion:</strong> entre ' + valores[0] + ' y ' + valores[1] + '</label><br>');
                        }
                    } */

                },
            });

            @if ($config['filtros']['tipo_planta'])
                if (resultado.sel_plantas?.length>0) {
                    $('#planta').multipleSelect('setSelects', resultado.sel_plantas)
                } else {
                    $('#planta').multipleSelect('checkAll')
                }
                
                if ($('#planta').val().length == data.tipos_planta.length) {
                    $('#filtro_planta').hide();
                }
            @endif
            
            @if ($config['filtros']['dependencia'])
                if (resultado.sel_dependencias?.length>0) {
                    $('#dependencia').multipleSelect('setSelects', resultado.sel_dependencias)
                } else {
                    $('#dependencia').multipleSelect('checkAll')
                }
            @endif

            @if ($config['filtros']['ubicacion2'])
                if (resultado.sel_ubicacion2?.length>0) {
                    $('#ubicacion2').multipleSelect('setSelects', resultado.sel_ubicacion2)
                } else {
                    $('#ubicacion2').multipleSelect('checkAll')
                }
            @endif

            @if ($config['filtros']['ubicacion3'])
                if (resultado.sel_ubicacion3?.length>0) {
                    $('#ubicacion3').multipleSelect('setSelects', resultado.sel_ubicacion3)
                } else {
                    $('#ubicacion3').multipleSelect('checkAll')
                }
            @endif
            
            @if ($config['filtros']['nivel_estudio'])
                if (resultado.sel_estudios?.length>0) {
                    $('#estudios').multipleSelect('setSelects', resultado.sel_estudios)
                } else {
                    $('#estudios').multipleSelect('checkAll')
                }

                if ($('#estudios').val().length == data.niveles_estudio.length) {
                    $('#filtro_estudios').hide();
                }
            @endif

            @if ($config['filtros']['nivel_estudio_mayor'])
                if (resultado.sel_estudios_mayor?.length>0) {
                    $('#estudios_mayor').multipleSelect('setSelects', resultado.sel_estudios_mayor)
                } else {
                    $('#estudios_mayor').multipleSelect('checkAll')
                }

                if ($('#estudios_mayor').val().length == data.niveles_estudio_mayor.length) {
                    $('#filtro_estudios_mayor').hide();
                }
            @endif

            @if ($config['filtros']['secretaria'])
                if (resultado.sel_secretarias?.length>0) {
                    $('#secretaria').multipleSelect('setSelects', resultado.sel_secretarias)
                } else {
                    $('#secretaria').multipleSelect('checkAll')
                }
            @endif

            @if ($config['filtros']['subsecretaria'])
                if (resultado.sel_subsecretarias?.length>0) {
                    $('#subsecretaria').multipleSelect('setSelects', resultado.sel_subsecretarias)
                } else {
                    $('#subsecretaria').multipleSelect('checkAll')
                }
            @endif

            @if ($config['filtros']['dir_general'])
                if (resultado.sel_dir_general?.length>0) {
                    $('#dir_general').multipleSelect('setSelects', resultado.sel_dir_general)
                } else {
                    $('#dir_general').multipleSelect('checkAll')
                }
            @endif

            @if ($config['filtros']['grupo_liquidacion'])
                if (resultado.sel_grupos_liquidacion?.length>0) {
                    $('#grupos_liquidacion').multipleSelect('setSelects', resultado.sel_grupos_liquidacion)
                } else {
                    $('#grupos_liquidacion').multipleSelect('checkAll')
                }
            @endif

            var verif_filtro = true;

            if (resultado.sel_secretarias && resultado.sel_secretarias.length > 0 && data.secretarias) {
                console.log("secretarias: " + resultado.sel_secretarias.length + "/" + data.secretarias.length);
                if (resultado.sel_secretarias.length != data.secretarias.length) {
                    verif_filtro = false;
                }
            }

            if (resultado.sel_subsecretarias && resultado.sel_subsecretarias.length > 0 && data.subsecretarias) {
                console.log("subsecretarias: " + resultado.sel_subsecretarias.length + "/" + data.subsecretarias.length);
                if (resultado.sel_subsecretarias.length != data.subsecretarias.length) {
                    verif_filtro = false;
                }
            }

            if (resultado.sel_dir_general && resultado.sel_dir_general.length > 0 && data.dir_generales) {
                console.log("dir_generales: " + resultado.sel_dir_general.length + "/" + data.dir_generales.length);
                if (resultado.sel_dir_general.length != data.dir_generales.length) {
                    verif_filtro = false;
                }
            }

            if (resultado.sel_dependencias && resultado.sel_dependencias.length > 0 && data.dependencias) {
                console.log("dependencias: " + resultado.sel_dependencias.length + "/" + data.dependencias.length);
                if (resultado.sel_dependencias.length != data.dependencias.length) {
                    verif_filtro = false;
                }
            }

            if (verif_filtro) {
                $('#quitar_filtros_organismo').hide();
            } 

            // Cargamos los agentes
            $.ajax({     
                type: "GET",
                url: '/reposv_personal/agentes/' +  $('#periodo').val(),
                success: function (respuesta) {
                    //console.log(agentes);      
                    cumplimiento = respuesta.cumplimiento;
                    dependencias = respuesta.dependencias;
                    extra = respuesta.extra || {};

                    respuesta.preview.forEach(element => {
                        agregarAgente(element);
                    })                    
                }
            });

        } 
        //);

        @if ($config['filtros']['edad'])
            $('#edad').on('change', function () {
                values = $('#edad').attr('data-value');
                values = values.split(',');
                $('#edad_label').text("Edad: entre " + values[0] + " y " + values[1]);
            });
            $('#edad').change();

            if (resultado.sel_edades == resultado.sel_edades_default) {
                $('#filtro_edad').hide();
            }
        @endif        

        @if ($config['filtros']['antiguedad'])
            $('#antiguedad').on('change', function () {
                values = $('#antiguedad').attr('data-value');
                values = values.split(',');
                $('#antiguedad_label').text("Antiguedad: entre " + values[0] + " y " + values[1] + " años");
            });
            $('#antiguedad').change();

            if (resultado.sel_antiguedad == resultado.sel_antiguedad_default) {
                $('#filtro_antiguedad').hide();
            }
        @endif

        @if ($config['filtros']['remuneracion'])
            $('#remuneracion').on('change', function () {
                values = $('#remuneracion').attr('data-value');
                values = values.split(',');
                $('#remuneracion_label').text("Remuneración: entre " + values[0] + " y " + values[1]);
            });
            $('#remuneracion').change();

            if (resultado.sel_remuneraciones == resultado.sel_remuneraciones_default) {
                $('#filtro_remuneracion').hide();
            }
        @endif

        //$('#periodo').change();
        cargarDatosPeriodo();

    });

    /* ---------------------------------------------------------------
       Nueva imagen: lista de agentes, grilla de presencialidad y panel
       "Ver datos". Los textos que vienen de la base se escapan.
       --------------------------------------------------------------- */
    let nrAgentes = {};
    const NR_MESES = ['Enero', 'Febrero', 'Marzo', 'Abril', 'Mayo', 'Junio', 'Julio', 'Agosto', 'Septiembre', 'Octubre', 'Noviembre', 'Diciembre'];

    function nrEsc(v) {
        return String(v == null ? '' : v).replace(/[&<>"']/g, function (c) {
            return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c];
        });
    }
    function nrNum(n) { n = parseInt(n, 10); return isNaN(n) ? '0' : n.toLocaleString('es-AR'); }
    function nrTitulo(t) { t = String(t || '').toLowerCase(); return t.charAt(0).toUpperCase() + t.slice(1); }

    /* Mismo criterio que el servidor: 75 % o más normal, 50 a 74 % revisar, menos de 50 % baja */
    function nrEstadoPres(p) {
        if (p === null || isNaN(p)) return 'na';
        if (p >= 75) return 'ok';
        if (p >= 50) return 'warn';
        return 'danger';
    }
    function nrMes(c) {
        if (!c || c.color === 'transparent') return null;
        var p = parseInt(c.porcentaje, 10);
        return isNaN(p) ? null : p;
    }
    function nrCeldaPres(c, mes) {
        var p = nrMes(c);
        if (p === null) return '<span class="pc na" title="' + NR_MESES[mes - 1] + ': sin datos">—</span>';
        var j = c.justificado ? '<small>' + nrEsc(c.justificado) + '</small>' : '';
        return '<span class="pc ' + nrEstadoPres(p) + '" title="' + NR_MESES[mes - 1] + ': ' + p + ' %' + (c.justificado ? ' · ' + nrEsc(c.justificado) : '') + '">' + p + '%' + j + '</span>';
    }
    function nrCumplimiento(leg) {
        if (!cumplimiento) return null;
        return cumplimiento[leg] || cumplimiento[parseInt(leg, 10)] || null;
    }
    function nrLinkFicha(agente) {
        const legajo = String(agente["LEGAJO"]).padStart(6, '0');
        return '/autoconsulta_v3/gerencial?legajo=' + btoa(`${legajo}*${agente["DEPENDENCIA"]}`);
    }

    function agregarAgente(agente) {
        const nleg = agente["LEGAJO"];
        nrAgentes[nleg] = agente;
        const cump = nrCumplimiento(nleg) || {};
        const depNombre = dependencias && dependencias[nleg] != null ? dependencias[nleg] : '';

        let html = `<tr>`;

        let contador = 0;
        Object.values(agente).forEach(valor => {
            html += `<td class="col_normal${contador < 3 ? '' : ' text-center'}">${nrEsc(valor)}</td>`;
            contador++;
        });

        html += `<td class="col_cumplimiento" style="display:none;">
            <span class="text-agente">${nrEsc(agente['APELLIDO Y NOMBRE'])}</span>
            <span class="text-dependencia">${nrEsc(agente['DOCUMENTO'])}${depNombre ? ' · ' + nrEsc(depNombre) : ''}</span>
            </td>`;
        html += `<td class="col_cumplimiento text-center" style="display:none;"><span class="chip">${nrEsc(agente['VINCULO'])}</span></td>`;

        for (let m = 1; m <= 12; m++) {
            html += `<td class="col_cumplimiento data" style="display:none;">${nrCeldaPres(cump[m], m)}</td>`;
        }

        html += `<td class="col-ver"><button type="button" class="nbtn sm" data-leg="${nrEsc(nleg)}" title="Ver datos del agente" aria-label="Ver datos del agente" onclick="abrirAgente(this.getAttribute('data-leg'))">
            <svg class="i"><use xlink:href="#i-eye"></use></svg><span class="t">Ver datos</span></button></td>`;

        html += `</tr>`;

        document.getElementById('lista_agentes').insertAdjacentHTML('beforeend', html);
    }

    /* Panel lateral con el resumen del agente */
    function abrirAgente(leg) {
        const a = nrAgentes[leg];
        if (!a) return;
        const x = (extra && (extra[leg] || extra[parseInt(leg, 10)])) || {};
        const cump = nrCumplimiento(leg) || {};
        const depNombre = dependencias && dependencias[leg] != null ? dependencias[leg] : '';

        let suma = 0, n = 0, mini = '';
        for (let m = 1; m <= 12; m++) {
            const p = nrMes(cump[m]);
            if (p !== null) { suma += p; n++; }
            mini += `<div class="${nrEstadoPres(p)}" title="${NR_MESES[m - 1]}: ${p === null ? 'sin datos' : p + ' %'}">${NR_MESES[m - 1].charAt(0)}</div>`;
        }
        const prom = n ? suma / n : null;
        const est = nrEstadoPres(prom);
        const nombre = a['APELLIDO Y NOMBRE'] || '';
        const partes = nombre.split(',');
        const letra = t => { const m = String(t || '').match(/[A-Za-zÁÉÍÓÚÑáéíóúñ]/); return m ? m[0] : ''; };
        const iniciales = (letra(partes[1]) + letra(partes[0])).toUpperCase();

        let filas = '';
        const fila = (t, v) => { if (v !== undefined && v !== null && String(v).trim() !== '') filas += `<dt>${nrEsc(t)}</dt><dd>${v}</dd>`; };
        fila('Dependencia', depNombre ? nrEsc(depNombre) + `<br><span class="mono muted">${nrEsc(a['DEPENDENCIA'])}</span>` : nrEsc(a['DEPENDENCIA']));
        fila('Vínculo', nrEsc(x.vinculo || a['VINCULO']));
        fila('Nivel de estudios', nrEsc(x.nivel_estudios || ''));
        fila('Título', nrEsc(x.estudios || ''));
        fila('Edad', a['EDAD'] && parseInt(a['EDAD'], 10) > 0 ? nrEsc(a['EDAD']) + ' años' : '');
        fila('Ingreso', nrEsc(a['INGRESO']) + (a['ANTIGUEDAD'] !== undefined ? ` · ${nrEsc(a['ANTIGUEDAD'])} años de antigüedad` : ''));
        fila('Remuneración bruta', x.remuneracion > 0 ? '<span class="mono">$ ' + Math.round(x.remuneracion).toLocaleString('es-AR') + '</span>' : '');
        /* Otras columnas de la lista que no se mostraron arriba */
        Object.keys(a).forEach(k => {
            if (['LEGAJO', 'DOCUMENTO', 'APELLIDO Y NOMBRE', 'EDAD', 'INGRESO', 'VINCULO', 'DEPENDENCIA', 'ANTIGUEDAD'].indexOf(k) === -1) fila(nrTitulo(k), nrEsc(a[k]));
        });

        const anio = resultado && resultado.kpi ? resultado.kpi.anio : '';
        const d = document.getElementById('nr-drawer');
        d.innerHTML = `<div class="nr-drawer-bg" data-cerrar></div>
          <aside class="nr-drawer" role="dialog" aria-modal="true" aria-label="Datos del agente">
            <div class="dh">
              <span class="avatar">${nrEsc(iniciales)}</span>
              <div class="dh-t"><h2>${nrEsc(nombre)}</h2><span class="mono muted">Legajo ${nrEsc(a['LEGAJO'])} · DNI ${nrEsc(a['DOCUMENTO'])}</span></div>
              <button type="button" class="icon-btn" data-cerrar aria-label="Cerrar"><svg class="i"><use xlink:href="#i-x"></use></svg></button>
            </div>
            <div class="db">
              <dl class="dl">${filas}</dl>
              <div>
                <div class="pres-h"><h3>Presencialidad ${nrEsc(anio)}</h3><span class="pres ${est}">${prom === null ? 'Sin datos' : prom.toFixed(1).replace('.', ',') + ' %'}</span></div>
                <div class="minirow">${mini}</div>
                ${Object.values(cump).some(c => c && c.justificado) ? '<p class="muted nota">Algunos meses tienen novedades justificadas (JUST), situación particular (SPART) o reducción horaria (REDUC).</p>' : ''}
              </div>
              <div class="callout"><svg class="i"><use xlink:href="#i-info"></use></svg><span>La ficha completa se abre en la autogestión del agente, en modo de solo lectura: haberes, asistencia, licencias y carrera.</span></div>
            </div>
            <div class="df">
              <a class="nbtn primary" href="${nrLinkFicha(a)}" target="_blank" rel="noopener"><svg class="i"><use xlink:href="#i-ext"></use></svg>Abrir ficha completa</a>
              <button type="button" class="nbtn" data-cerrar>Cerrar</button>
            </div>
          </aside>`;
        d.hidden = false;
        document.body.classList.add('nr-drawer-abierto');
        const btn = d.querySelector('.icon-btn'); if (btn) btn.focus();
    }
    function cerrarAgente() {
        const d = document.getElementById('nr-drawer');
        if (!d || d.hidden) return;
        d.hidden = true; d.innerHTML = '';
        document.body.classList.remove('nr-drawer-abierto');
    }
    document.addEventListener('click', function (e) { if (e.target.closest && e.target.closest('[data-cerrar]')) cerrarAgente(); });
    document.addEventListener('keydown', function (e) { if (e.key === 'Escape') cerrarAgente(); });

    function aplicarFiltroNivel0() {
        $('#secretaria').multipleSelect('checkAll');
        $('#subsecretaria').multipleSelect('checkAll');
        $('#dir_general').multipleSelect('checkAll');
        $('#dependencia').multipleSelect('checkAll');
        $('#proceso').submit();
    }

    function aplicarFiltroNivel1(elemento, servidor, valor) {
        if (elemento!='secretaria') $('#secretaria').multipleSelect('checkAll');
        if (elemento!='subsecretaria') $('#subsecretaria').multipleSelect('checkAll');
        if (elemento!='dir_general') $('#dir_general').multipleSelect('checkAll');
        if (elemento!='dependencia') $('#dependencia').multipleSelect('checkAll');
        aplicarFiltro(elemento, servidor, valor);
    }

    function aplicarFiltroConKey(elemento, servidor, valor, enviar = true) {
        //console.log(elemento, servidor, valor)
        var tabla = undefined;
        var key = undefined;

        if (elemento=='planta') tabla = 'tipos_planta';
        
        if (!tabla) return;

        Object.values(data[tabla]).forEach(val => {
            if (val.text==valor) key = val.value;
        });

        if (!key) return;

        $('#' + elemento).multipleSelect('setSelects', [key]);

        //return;

        if (!enviar) return;

        $('#proceso').submit();
    }

    function aplicarFiltro(elemento, servidor, valor, enviar = true) {
        //console.log(elemento, servidor, valor); return;

        if (valor.includes(',')) {
            console.log("SLIDER", $('#' + elemento));
            $('#' + elemento).remove();
            var div = document.createElement('input');
            div.setAttribute('name', elemento);
            div.setAttribute('id', elemento);
            div.setAttribute('value', valor);
            div.classList.add('d-none');
            document.getElementById("proceso").appendChild(div);
        } else {
            console.log("SELECT", $('#' + elemento));
            $('#' + elemento).multipleSelect('setSelects', [valor]);
        }

        //return;

        if (!enviar) return;

        $('#proceso').submit();
    }

    function quitarFiltros(elemento) {
        $('#' + elemento).multipleSelect('checkAll');
        $('#proceso').submit();
    }

    function quitarFiltrosSlider(elemento) {
        var datos = undefined;
        if (elemento=='edad') datos = resultado['sel_edades_default'];
        else if (elemento=='antiguedad') datos = resultado['sel_antiguedad_default'];
        else if (elemento=='remuneracion') datos = resultado['sel_remuneraciones_default'];

        if (!datos) return;
        datos = datos.replace('[', '').replace(']', '');
        aplicarFiltro(elemento, 1, datos);
    }

    let buscador = document.querySelector('.mi-buscador input');
    let valor_busqueda_actual = '';

    $('#limpiar').on('click', function (e) {
        e.preventDefault();
        buscador.value = '';

        if (valor_busqueda_actual != '') {
            $('.mi-buscador').submit();
        }        
    })

    $('.mi-buscador').on('submit', function (e) {
        e.preventDefault();

        valor_busqueda_actual = buscador.value;
        
        $.ajax({     
            type: "GET",
            url: '/reposv_personal/agentes/' + $('#periodo').val() + '?buscar="' + buscador.value + '"',
            success: function (respuesta) {
                document.getElementById('lista_agentes').innerHTML = '';
                nrAgentes = {};

                cumplimiento = respuesta.cumplimiento;
                dependencias = respuesta.dependencias;
                extra = respuesta.extra || {};

                respuesta.preview.forEach(element => {
                    agregarAgente(element);
                })

                /* if (viendo_cumplimiento) {
                    $('.col_cumplimiento').show();
                    $('.col_normal').hide();
                    $('#btn_cumplimiento').text('Ocultar cumplimiento horario');
                } else {
                    $('.col_cumplimiento').hide();
                    $('.col_normal').show();
                    $('#btn_cumplimiento').text('Ver cumplimiento horario');
                } */
               
                if (viendo_cumplimiento) {
                    $('.col_cumplimiento').show();
                    $('.col_normal').hide();
                    $('#tab_agentes').removeClass('active');
                    $('#tab_presencialidad').addClass('active');
                } else {
                    $('.col_cumplimiento').hide();
                    $('.col_normal').show();
                    $('#tab_agentes').addClass('active');
                    $('#tab_presencialidad').removeClass('active');
                }
            }
        });
        
    });

    var viendo_cumplimiento = false;

    /* $('#btn_cumplimiento').on('click', function (e) {
        e.preventDefault();
        
        viendo_cumplimiento = !viendo_cumplimiento;

        if (viendo_cumplimiento) {
            $('.col_cumplimiento').show();
            $('.col_normal').hide();
            $('#btn_cumplimiento').text('Ocultar Presencialidad');
        } else {
            $('.col_cumplimiento').hide();
            $('.col_normal').show();
            $('#btn_cumplimiento').text('Ver Presencialidad');
        }
    }); */

    function toggleTabAgentes() {
        viendo_cumplimiento = !viendo_cumplimiento;
        $('.agentes-card').toggleClass('ver-pres', viendo_cumplimiento);

        if (viendo_cumplimiento) {
            $('.col_cumplimiento').show();
            $('.col_normal').hide();
            $('.flex_cumplimiento').css('display','flex');
            $('.flex_normal').css('display','none');
            $('#tab_agentes').removeClass('active');
            $('#tab_presencialidad').addClass('active');
        } else {
            $('.col_cumplimiento').hide();
            $('.col_normal').show();
            $('.flex_cumplimiento').css('display','none');
            $('.flex_normal').css('display','flex');
            $('#tab_agentes').addClass('active');
            $('#tab_presencialidad').removeClass('active');
        }
    };

</script>
@endpush