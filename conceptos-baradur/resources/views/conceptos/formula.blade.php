@extends('conceptos.layouts.app')

@section('contenido')
@include('conceptos.partials.cabecera')

@if(count($generales))
<div class="flash danger" role="alert"><svg class="i"><use xlink:href="#i-alert"></use></svg><span>{{ Cc::e(implode(' ', $generales)) }}</span></div>
@endif
@if(count($errores))
<div class="flash danger" role="alert"><svg class="i"><use xlink:href="#i-alert"></use></svg><span>No se guardó: revise {{ count($errores) == 1 ? 'la línea marcada' : 'las ' . count($errores) . ' líneas marcadas' }}.</span></div>
@endif
@if(count($avisos) && (count($errores) || count($generales)))
<div class="callout warn" style="margin-bottom:18px"><svg class="i"><use xlink:href="#i-info"></use></svg><div>@foreach($avisos as $a)<div>{{ Cc::e($a) }}</div>@endforeach</div></div>
@endif

<form method="post" action="{{ Cc::e(Cc::url(Cc::segmento($cof) . '/' . (int) $cabecera['codigo'] . '/formula' . Cc::query(array('desde' => $desde)))) }}" id="formula" data-max="{{ (int) $maxLineas }}" data-volver="{{ Cc::e(Cc::segmento($cof) . '/' . (int) $cabecera['codigo'] . '/formula') }}" data-desde="{{ Cc::e($desdeAqui) }}" novalidate>
    @csrf
    <div class="card">
        <div class="card-h">
            <div>
                <h3 style="margin:0">Forma de cálculo</h3>
                <small class="muted">Hasta {{ (int) $maxLineas }} líneas. Las operaciones + − x / trabajan sobre el acumulado; las comparaciones abren un bloque que termina en FIN.</small>
            </div>
            <a class="btn sm" href="{{ Cc::url('operadores') }}" target="_blank" rel="noopener"><svg class="i"><use xlink:href="#i-sliders"></use></svg>Operadores</a>
        </div>
        <div class="table-wrap">
            <table class="t cc-formula">
                <thead>
                    <tr>
                        <th style="width:44px">#</th>
                        <th>Operador 1</th>
                        <th style="width:150px">Operación</th>
                        <th>Operador 2</th>
                        <th style="width:110px;text-align:right">Línea</th>
                    </tr>
                </thead>
                <tbody>
                    @foreach($lineas as $i => $l)
                    <tr class="cc-linea @if(isset($errores[$i])) cc-mal @endif">
                        <td class="mono muted cc-num">{{ $i + 1 }}</td>
                        <td>
                            <div class="cc-op">
                                <input class="input mono" type="text" name="op1[]" value="{{ Cc::e($l['op1']) }}" maxlength="17" list="ccOperadores" aria-label="Operador 1, línea {{ $i + 1 }}" autocomplete="off">
                                <a class="icon-btn" href="{{ Cc::url('operadores') }}" target="_blank" rel="noopener" data-elegir title="Elegir operador" aria-label="Elegir operador"><svg class="i"><use xlink:href="#i-search"></use></svg></a>
                                <button type="button" class="icon-btn" data-detalle title="Ver el operador" aria-label="Ver el operador"><svg class="i"><use xlink:href="#i-hand"></use></svg></button>
                                @if(!empty($l['aux1']))<a class="icon-btn cc-ir-aux" data-ir-aux href="{{ Cc::e(Cc::urlFormula('X', $l['aux1'], Cc::recorrido($desdeAqui))) }}" title="Ver la fórmula del auxiliar {{ (int) $l['aux1'] }}" aria-label="Ver la fórmula del auxiliar {{ (int) $l['aux1'] }}"><svg class="i"><use xlink:href="#i-file"></use></svg></a>@endif
                            </div>
                        </td>
                        <td>
                            <select class="select mono" name="ope[]" aria-label="Operación, línea {{ $i + 1 }}">
                                <option value="" data-clase=""></option>
                                @foreach($operaciones as $cod => $o)
                                <option value="{{ Cc::e($cod) }}" data-clase="{{ $o['clase'] }}" title="{{ Cc::e($o['nombre']) }}" @if((string) $l['ope'] === (string) $cod) selected @endif>{{ Cc::e($o['simbolo']) }}</option>
                                @endforeach
                            </select>
                        </td>
                        <td>
                            <div class="cc-op">
                                <input class="input mono" type="text" name="op2[]" value="{{ Cc::e($l['op2']) }}" maxlength="17" list="ccOperadores" aria-label="Operador 2, línea {{ $i + 1 }}" autocomplete="off">
                                <input type="hidden" name="item2[]" value="{{ $l['item2'] == '1' ? '1' : '' }}">
                                @if($l['item2'] == '1')<span class="chip cc-item" title="Constante sin comillas tomada de una tabla del sistema (se guarda con 15 posiciones)">tabla</span>@endif
                                <a class="icon-btn" href="{{ Cc::url('operadores') }}" target="_blank" rel="noopener" data-elegir title="Elegir operador" aria-label="Elegir operador"><svg class="i"><use xlink:href="#i-search"></use></svg></a>
                                <button type="button" class="icon-btn" data-detalle title="Ver el operador" aria-label="Ver el operador"><svg class="i"><use xlink:href="#i-hand"></use></svg></button>
                                @if(!empty($l['aux2']))<a class="icon-btn cc-ir-aux" data-ir-aux href="{{ Cc::e(Cc::urlFormula('X', $l['aux2'], Cc::recorrido($desdeAqui))) }}" title="Ver la fórmula del auxiliar {{ (int) $l['aux2'] }}" aria-label="Ver la fórmula del auxiliar {{ (int) $l['aux2'] }}"><svg class="i"><use xlink:href="#i-file"></use></svg></a>@endif
                            </div>
                        </td>
                        <td>
                            <div class="acts">
                                <button type="button" class="icon-btn" data-insertar title="Agregar una línea debajo" aria-label="Agregar línea debajo"><svg class="i"><use xlink:href="#i-plus"></use></svg></button>
                                <button type="button" class="icon-btn danger" data-quitar title="Eliminar la línea" aria-label="Eliminar línea"><svg class="i"><use xlink:href="#i-trash"></use></svg></button>
                                <button type="button" class="icon-btn" data-limpiar title="Borrar el contenido" aria-label="Borrar contenido"><svg class="i"><use xlink:href="#i-eraser"></use></svg></button>
                            </div>
                        </td>
                    </tr>
                    @if(isset($errores[$i]))
                    <tr class="cc-error"><td></td><td colspan="4"><span class="err">{{ Cc::e($errores[$i]) }}</span></td></tr>
                    @endif
                    @endforeach
                </tbody>
            </table>
        </div>
    </div>

    <datalist id="ccOperadores">
        @foreach($sugerencias as $s)
        <option value="{{ Cc::e($s) }}"></option>
        @endforeach
    </datalist>

    <details class="card card-b cc-ayuda">
        <summary><b>Cómo se escribe cada operador</b></summary>
        <ul>
            <li><b>Constante:</b> entre comillas simples, con coma decimal: <span class="tag">'200'</span> <span class="tag">'0,14'</span>.</li>
            <li><b>Valor del sistema:</b> empieza con asterisco: <span class="tag">*UNIDADES</span> <span class="tag">*SUMA HCA</span>.</li>
            <li><b>Operador con nombre:</b> dato del legajo, valor de tabla, período retroactivo, concepto o auxiliar: <span class="tag">ESCALAFON</span>. Use la lupa para buscarlo o crearlo, y la mano para ver qué toma.</li>
            <li><b>Valor de tabla en una comparación:</b> sin comillas, como lo carga el sistema actual: <span class="tag">ESCALAFON</span> = <span class="tag">N</span>.</li>
            <li><b>Ejemplo:</b> <span class="tag">ESCALAFON</span> = <span class="tag">'1'</span> · + <span class="tag">SUELDO CATEGORIA</span> · FIN.</li>
        </ul>
    </details>

    @if($puedeEditar)
    <div class="savebar" style="bottom:0">
        <span class="grow">Las líneas vacías se descartan al guardar.</span>
        <a class="btn" href="{{ Cc::url(Cc::segmento($cof) . '/' . (int) $cabecera['codigo'] . '/formula') }}">Descartar cambios</a>
        <button class="btn primary" type="submit"><svg class="i"><use xlink:href="#i-check"></use></svg>Guardar forma de cálculo</button>
    </div>
    @endif
</form>

{{-- Ventana para elegir o ver operadores (se llena con JavaScript). --}}
<div class="cc-modal" id="ccModal" hidden>
    <div class="cc-modal-caja card" role="dialog" aria-modal="true" aria-labelledby="ccModalTitulo">
        <div class="card-h">
            <h3 id="ccModalTitulo" style="margin:0">Operadores</h3>
            <button type="button" class="icon-btn" data-cerrar aria-label="Cerrar"><svg class="i"><use xlink:href="#i-x"></use></svg></button>
        </div>
        <div class="cc-modal-cuerpo" id="ccModalCuerpo"></div>
    </div>
</div>
<template id="ccTipos">
    <div class="card-b">
        <p class="muted" style="margin-top:0">Tipo de operadores disponibles</p>
        <div class="cc-tipos">
            @foreach($tiposOperador as $cod => $nombre)
            <button type="button" class="btn" data-tipo="{{ Cc::e($cod) }}">{{ Cc::e($nombre) }}</button>
            @endforeach
        </div>
    </div>
</template>
@endsection
