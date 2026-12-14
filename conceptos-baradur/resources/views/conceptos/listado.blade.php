@extends('conceptos.layouts.app')

@section('contenido')
<div class="page-h">
    <div>
        <span class="eyebrow">Liquidación</span>
        <h1>{{ $cof == 'X' ? 'Auxiliares de cálculo' : 'Conceptos de liquidación' }}</h1>
        <p>{{ $cof == 'X' ? 'Cálculos intermedios que se resuelven a pedido de un concepto o de otro auxiliar.' : 'Cada concepto se resuelve en orden de código con su forma de cálculo.' }}</p>
    </div>
    <div class="actions">
        @if($puedeEditar)
        <a class="btn primary" href="{{ Cc::url(Cc::segmento($cof) . '/nuevo') }}"><svg class="i"><use xlink:href="#i-plus"></use></svg>{{ $cof == 'X' ? 'Nuevo auxiliar' : 'Nuevo concepto' }}</a>
        @endif
    </div>
</div>

<div class="card">
    <form class="toolbar" method="get" action="{{ Cc::url() }}">
        <div class="seg">
            <a href="{{ Cc::url() }}" class="@if($cof == 'C') on @endif">Conceptos</a>
            <a href="{{ Cc::url('?tipo=X') }}" class="@if($cof == 'X') on @endif">Auxiliares</a>
        </div>
        <input type="hidden" name="tipo" value="{{ $cof }}">
        <label class="cc-inline" for="desde"><span class="muted">Posicionar en</span>
            <input class="input mono" type="text" inputmode="numeric" id="desde" name="desde" value="{{ Cc::e($desde) }}" maxlength="3" style="width:90px">
        </label>
        <div class="input-icon grow">
            <svg class="i"><use xlink:href="#i-search"></use></svg>
            <input class="input" type="search" name="q" value="{{ Cc::e($buscar) }}" placeholder="Buscar por descripción o código" aria-label="Buscar">
        </div>
        <button class="btn" type="submit">Buscar</button>
        @if($desde !== '' || $buscar !== '')
        <a class="btn ghost sm" href="{{ Cc::url($cof == 'X' ? '?tipo=X' : '') }}">Limpiar</a>
        @endif
    </form>

    @if(count($filas))
    <div class="table-wrap">
        <table class="t cc-list">
            <thead>
                <tr>
                    <th style="width:90px">Código</th>
                    <th>Descripción</th>
                    @if($cof == 'C')
                    <th>Tipo</th>
                    <th>Asignación</th>
                    @endif
                    <th>Fórmula</th>
                    <th style="text-align:right">Acciones</th>
                </tr>
            </thead>
            <tbody>
                @foreach($filas as $f)
                <tr>
                    <td><a class="cc-cod" href="{{ Cc::url(Cc::segmento($cof) . '/' . (int) $f['codigo'] . ($cof == 'X' ? '/formula' : '')) }}">{{ Cc::e(Cc::ceros($f['codigo'], 3)) }}</a></td>
                    <td><b>{{ Cc::e($f['descripcion']) }}</b></td>
                    @if($cof == 'C')
                    <td>@if($f['tipo'] !== '')<span class="tag" title="{{ Cc::e($f['tipoNombre']) }}">{{ Cc::e($f['tipo']) }}</span>@endif</td>
                    <td>@if($f['automatico'])<span class="chip info">{{ Cc::e($f['asignacion']) }}</span>@else{{ Cc::e($f['asignacion']) }}@endif</td>
                    @endif
                    <td>@if($f['lineas'] > 0)<span class="muted">{{ (int) $f['lineas'] }} {{ $f['lineas'] == 1 ? 'línea' : 'líneas' }}</span>@else<span class="chip warn">Sin fórmula</span>@endif</td>
                    <td>
                        <div class="acts">
                            <a class="icon-btn" href="{{ Cc::url(Cc::segmento($cof) . '/' . (int) $f['codigo'] . ($cof == 'X' ? '/formula' : '')) }}" title="Modificar" aria-label="Modificar {{ (int) $f['codigo'] }}"><svg class="i"><use xlink:href="#i-edit"></use></svg></a>
                            @if($puedeEditar)
                            <a class="icon-btn" href="{{ Cc::url(Cc::segmento($cof) . '/' . (int) $f['codigo'] . '/copiar') }}" title="Copiar" aria-label="Copiar {{ (int) $f['codigo'] }}"><svg class="i"><use xlink:href="#i-copy"></use></svg></a>
                            <form method="post" action="{{ Cc::url(Cc::segmento($cof) . '/' . (int) $f['codigo'] . '/borrar') }}" class="cc-form-inline" data-confirmar="¿Borrar {{ $cof == 'X' ? 'el auxiliar' : 'el concepto' }} {{ (int) $f['codigo'] }} {{ Cc::e($f['descripcion']) }} y su forma de cálculo?">
                                @csrf
                                <button class="icon-btn danger" type="submit" title="Borrar" aria-label="Borrar {{ (int) $f['codigo'] }}"><svg class="i"><use xlink:href="#i-trash"></use></svg></button>
                            </form>
                            @endif
                            <a class="icon-btn cc-ir-aux" href="{{ Cc::e(Cc::urlFormula($cof, $f['codigo'])) }}" title="Forma de cálculo" aria-label="Forma de cálculo de {{ (int) $f['codigo'] }}"><svg class="i"><use xlink:href="#i-file"></use></svg></a>
                            <a class="icon-btn" href="{{ Cc::url(Cc::segmento($cof) . '/' . (int) $f['codigo'] . '/ver') }}" title="Ver completo" aria-label="Ver {{ (int) $f['codigo'] }}"><svg class="i"><use xlink:href="#i-eye"></use></svg></a>
                        </div>
                    </td>
                </tr>
                @endforeach
            </tbody>
        </table>
    </div>
    @include('conceptos.partials.paginador', array('base' => Cc::url(), 'parametros' => array('tipo' => $cof == 'X' ? 'X' : '', 'desde' => $desde, 'q' => $buscar)))
    @else
    <div class="empty">No hay {{ $cof == 'X' ? 'auxiliares' : 'conceptos' }} que coincidan.</div>
    @endif
</div>
@endsection
