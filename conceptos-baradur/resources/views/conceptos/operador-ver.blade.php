@extends('conceptos.layouts.app')

@section('contenido')
<div class="page-h">
    <div>
        <a href="{{ Cc::url('operadores') }}" class="btn ghost sm" style="margin-left:-12px"><svg class="i"><use xlink:href="#i-back"></use></svg>Operadores</a>
        <h1 style="margin-top:6px" class="mono">{{ Cc::e($op['nombre']) }}</h1>
        <p>{{ Cc::e($op['tipoNombre']) }} · {{ Cc::e($op['descripcion']) }}</p>
    </div>
    <div class="actions">
        @if(!empty($op['destino']))
        <a class="btn" href="{{ Cc::e(Cc::urlFormula($op['destino']['cof'], $op['destino']['cod'])) }}"><svg class="i"><use xlink:href="#i-file"></use></svg>{{ Cc::e($op['destino']['texto']) }}</a>
        @endif
        @if($puedeEditar)
        <a class="btn" href="{{ Cc::e(Cc::url('operadores/editar' . Cc::query(array('n' => $op['nombre'])))) }}"><svg class="i"><use xlink:href="#i-edit"></use></svg>Modificar</a>
        <form method="post" action="{{ Cc::e(Cc::url('operadores/borrar' . Cc::query(array('n' => $op['nombre'])))) }}" class="cc-form-inline" data-confirmar="¿Borrar el operador {{ Cc::e($op['nombre']) }}?">
            @csrf
            <input type="hidden" name="n" value="{{ Cc::e($op['nombre']) }}">
            <button class="btn danger" type="submit" @if(count($op['usos'])) disabled title="Se usa en fórmulas" @endif><svg class="i"><use xlink:href="#i-trash"></use></svg>Borrar</button>
        </form>
        @endif
    </div>
</div>

<div class="cc-ver">
    <div class="card card-b">
        <div class="section-title"><h3>Definición</h3></div>
        <dl class="cc-dl">
            <dt>Tipo</dt><dd>{{ Cc::e($op['tipo']) }} · {{ Cc::e($op['tipoNombre']) }}</dd>
            @foreach($op['detalle'] as $etiqueta => $valor)
            <dt>{{ Cc::e($etiqueta) }}</dt><dd class="mono">{{ Cc::e($valor) }}</dd>
            @endforeach
            <dt>Valor guardado</dt><dd><span class="tag">{{ Cc::e($op['definicion']) }}</span></dd>
        </dl>
    </div>
    <div class="card">
        <div class="card-h"><h3 style="margin:0">Dónde se usa</h3><span class="muted">{{ count($op['usos']) }} {{ count($op['usos']) == 1 ? 'línea' : 'líneas' }}</span></div>
        @if(count($op['usos']))
        <div class="table-wrap">
            <table class="t">
                <thead><tr><th>Concepto / auxiliar</th><th>Descripción</th><th>Línea</th></tr></thead>
                <tbody>
                    @foreach($op['usos'] as $u)
                    <tr>
                        <td><a href="{{ Cc::e(Cc::urlFormula($u['FORCOF'], $u['FORCOD'])) }}" title="Ver la fórmula">{{ $u['FORCOF'] == 'X' ? 'Auxiliar' : 'Concepto' }} <span class="cc-cod">{{ Cc::ceros($u['FORCOD'], 3) }}</span></a></td>
                        <td>{{ Cc::e(Cc::rt($u['CONDES'])) }}</td>
                        <td class="mono">{{ (int) $u['FORLIN'] }}</td>
                    </tr>
                    @endforeach
                </tbody>
            </table>
        </div>
        @else
        <div class="empty">No se usa en ninguna fórmula. Se puede borrar.</div>
        @endif
    </div>
</div>
@endsection
