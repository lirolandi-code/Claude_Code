@extends('conceptos.layouts.app')

@section('contenido')
<div class="page-h">
    <div>
        <span class="eyebrow">Liquidación</span>
        <h1>Operadores</h1>
        <p>Nombres que se usan en las formas de cálculo para tomar datos del legajo, tablas, retroactivos, conceptos y auxiliares.</p>
    </div>
    <div class="actions">
        @if($puedeEditar)
        <a class="btn primary" href="{{ Cc::e(Cc::url('operadores/nuevo' . Cc::query(array('tipo' => $tipo)))) }}"><svg class="i"><use xlink:href="#i-plus"></use></svg>Nuevo operador</a>
        @endif
    </div>
</div>

<div class="card">
    <form class="toolbar" method="get" action="{{ Cc::url('operadores') }}">
        <select class="select" name="tipo" aria-label="Tipo de operador" onchange="this.form.submit()">
            <option value="">Todos los tipos</option>
            @foreach($tipos as $cod => $nombre)
            <option value="{{ Cc::e($cod) }}" @if($tipo == $cod) selected @endif>{{ Cc::e($cod) }} · {{ Cc::e($nombre) }}</option>
            @endforeach
        </select>
        <div class="input-icon grow">
            <svg class="i"><use xlink:href="#i-search"></use></svg>
            <input class="input" type="search" name="q" value="{{ Cc::e($buscar) }}" placeholder="Buscar por nombre o definición (por ejemplo O10O06)" aria-label="Buscar">
        </div>
        <button class="btn" type="submit">Buscar</button>
    </form>

    @if(count($filas))
    <div class="table-wrap">
        <table class="t">
            <thead><tr><th>Nombre</th><th>Tipo</th><th>Definición</th><th>Qué toma</th><th style="text-align:right">Acciones</th></tr></thead>
            <tbody>
                @foreach($filas as $f)
                <tr>
                    <td><a class="mono" href="{{ Cc::e(Cc::url('operadores/ver' . Cc::query(array('n' => $f['nombre'])))) }}"><b>{{ Cc::e($f['nombre']) }}</b></a></td>
                    <td>{{ Cc::e($f['tipoNombre']) }}</td>
                    <td><span class="tag">{{ Cc::e($f['definicion']) }}</span></td>
                    <td class="cc-desc">{{ Cc::e($f['descripcion']) }}</td>
                    <td>
                        <div class="acts">
                            @if(!empty($f['destino']))
                            <a class="icon-btn cc-ir-aux" href="{{ Cc::e(Cc::urlFormula($f['destino']['cof'], $f['destino']['cod'])) }}" title="{{ Cc::e($f['destino']['texto']) }}" aria-label="{{ Cc::e($f['destino']['texto']) }}"><svg class="i"><use xlink:href="#i-file"></use></svg></a>
                            @endif
                            <a class="icon-btn" href="{{ Cc::e(Cc::url('operadores/ver' . Cc::query(array('n' => $f['nombre'])))) }}" title="Ver" aria-label="Ver {{ Cc::e($f['nombre']) }}"><svg class="i"><use xlink:href="#i-eye"></use></svg></a>
                            @if($puedeEditar)
                            <a class="icon-btn" href="{{ Cc::e(Cc::url('operadores/editar' . Cc::query(array('n' => $f['nombre'])))) }}" title="Modificar" aria-label="Modificar {{ Cc::e($f['nombre']) }}"><svg class="i"><use xlink:href="#i-edit"></use></svg></a>
                            @endif
                        </div>
                    </td>
                </tr>
                @endforeach
            </tbody>
        </table>
    </div>
    @include('conceptos.partials.paginador', array('base' => Cc::url('operadores'), 'parametros' => array('tipo' => $tipo, 'q' => $buscar)))
    @else
    <div class="empty">No hay operadores que coincidan.</div>
    @endif
</div>

<details class="card card-b cc-ayuda" style="margin-top:20px">
    <summary><b>Valores del sistema (tipo 4)</b> <span class="muted">· no se crean: son palabras reservadas del liquidador</span></summary>
    <p class="muted">Agrupados por los dos primeros dígitos del código. Los marcados <span class="chip">en desuso</span> están definidos pero no se usan o no devuelven un valor correcto: no se ofrecen al armar una fórmula. En el liquidador la Ñ se escribe # (<span class="mono">*A#O LIQ</span>).</p>
    <div class="table-wrap">
    <table class="t">
        <thead><tr><th style="width:70px">Código</th><th>Valor</th><th>Significado</th></tr></thead>
        <tbody>
        @foreach($gruposSistema as $grupo => $nombreGrupo)
        <tr class="cc-grupo"><td class="mono"><b>{{ Cc::e($grupo) }}</b></td><td colspan="2"><b>{{ Cc::e($nombreGrupo) }}</b></td></tr>
        @foreach($valoresSistema as $valor => $d)
        @if($d['grupo'] == $grupo)
        <tr @if(!$d['uso']) class="cc-desuso" @endif><td class="mono muted">{{ Cc::e($d['codigo']) }}</td><td class="mono">{{ Cc::e($valor) }}</td><td>{{ Cc::e($d['nombre']) }}@if(!$d['uso']) <span class="chip">en desuso</span>@endif</td></tr>
        @endif
        @endforeach
        @endforeach
        </tbody>
    </table>
    </div>
</details>
@endsection
