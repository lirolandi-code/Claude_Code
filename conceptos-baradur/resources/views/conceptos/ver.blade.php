@extends('conceptos.layouts.app')

@section('contenido')
<div class="page-h">
    <div>
        <a href="{{ Cc::url($cof == 'X' ? '?tipo=X' : '') }}" class="btn ghost sm" style="margin-left:-12px"><svg class="i"><use xlink:href="#i-back"></use></svg>{{ $cof == 'X' ? 'Auxiliares' : 'Conceptos' }}</a>
        <h1 style="margin-top:6px"><span class="cc-cod">{{ (int) $cabecera['codigo'] }}</span> {{ Cc::e($cabecera['descripcion']) }}</h1>
        <p>{{ $cof == 'X' ? 'Auxiliar de cálculo' : 'Concepto de liquidación' }} · vista completa</p>
    </div>
    <div class="actions">
        <a class="btn" href="{{ Cc::url(Cc::segmento($cof) . '/' . (int) $cabecera['codigo'] . ($cof == 'X' ? '/formula' : '')) }}"><svg class="i"><use xlink:href="#i-edit"></use></svg>Modificar</a>
        @if($puedeEditar)
        <a class="btn" href="{{ Cc::url(Cc::segmento($cof) . '/' . (int) $cabecera['codigo'] . '/copiar') }}"><svg class="i"><use xlink:href="#i-copy"></use></svg>Copiar</a>
        <form method="post" action="{{ Cc::url(Cc::segmento($cof) . '/' . (int) $cabecera['codigo'] . '/borrar') }}" class="cc-form-inline" data-confirmar="¿Borrar {{ $cof == 'X' ? 'el auxiliar' : 'el concepto' }} {{ (int) $cabecera['codigo'] }} y su forma de cálculo?">
            @csrf
            <button class="btn danger" type="submit"><svg class="i"><use xlink:href="#i-trash"></use></svg>Borrar</button>
        </form>
        @endif
    </div>
</div>

<div class="cc-ver">
    @if($cof == 'C')
    <div class="card card-b">
        <div class="section-title"><h3>Definición</h3></div>
        <dl class="cc-dl">
            <dt>Tipo de concepto</dt><dd>{{ Cc::e(ConceptosCatalogo::etiqueta($catalogo['tipos'], $definicion['tipo'])) }}</dd>
            <dt>Tipo de asignación</dt><dd>{{ Cc::e(ConceptosCatalogo::etiqueta($catalogo['asignaciones'], $definicion['asignacion'])) }}</dd>
            <dt>Permanencia</dt><dd>{{ Cc::e(ConceptosCatalogo::etiqueta($catalogo['permanencias'], $definicion['permanencia'])) }}</dd>
            <dt>Modo de impresión</dt><dd>{{ Cc::e(ConceptosCatalogo::etiqueta($catalogo['impresiones'], $definicion['impresion'])) }}</dd>
            <dt>Períodos retroactivos</dt><dd class="mono">{{ Cc::ceros($definicion['historia'], 2) }}</dd>
            <dt>Participa en tope de aportes</dt><dd>{{ $definicion['aguinaldo'] == 'S' ? 'Sí' : 'No' }}</dd>
            <dt>Participa en Imp. Ganancias</dt><dd>{{ $definicion['ganancias'] == 'S' ? 'Sí' : 'No' }}</dd>
        </dl>
    </div>
    <div class="card card-b">
        <div class="section-title"><h3>Atributos</h3></div>
        <dl class="cc-dl">
            <dt>Se usa en informes especiales</dt><dd>{{ $atributos['sindicato'] == 'N' ? 'No' : 'Sí' }}</dd>
            <dt>Obra social</dt><dd>{{ $atributos['obraSocial'] == 'S' ? 'Sí' : 'No' }}</dd>
            <dt>Transferencia de importe</dt><dd class="mono">@if($atributos['impEstructura'] !== ''){{ Cc::e($atributos['impEstructura'] . $atributos['impCampo']) }} ({{ Cc::e($atributos['impOperacion']) }})@else — @endif</dd>
            <dt>Transferencia de unidades</dt><dd class="mono">@if($atributos['uniEstructura'] !== ''){{ Cc::e($atributos['uniEstructura'] . $atributos['uniCampo']) }} ({{ Cc::e($atributos['uniOperacion']) }})@else — @endif</dd>
            @if($atributos['conceptoAsociado'] !== '')
            <dt>Obtener unidades según auxiliar</dt><dd><a class="mono" href="{{ Cc::e(Cc::urlFormula('X', $atributos['conceptoAsociado'])) }}">{{ Cc::e($atributos['conceptoAsociado']) }}</a></dd>
            @endif
            <dt>Evaluación automática</dt>
            <dd>@if($evaluacion['estructura'] !== '')<span class="mono">{{ Cc::e($evaluacion['estructura'] . $evaluacion['campo']) }}</span> {{ Cc::e(ConceptosCatalogo::etiqueta($catalogo['condiciones'], $evaluacion['condicion'])) }} <span class="mono">{{ Cc::e($evaluacion['valor']) }}</span>@else — @endif</dd>
        </dl>
    </div>
    @endif

    <div class="card cc-ver-formula">
        <div class="card-h"><h3 style="margin:0">Forma de cálculo</h3><span class="muted">{{ count($lineas) }} {{ count($lineas) == 1 ? 'línea' : 'líneas' }}</span></div>
        @if(count($lineas))
        <div class="table-wrap">
            <table class="t">
                <thead><tr><th style="width:44px">#</th><th>Operador 1</th><th style="width:90px">Operación</th><th>Operador 2</th></tr></thead>
                <tbody>
                    @foreach($lineas as $i => $l)
                    <tr>
                        <td class="mono muted">{{ $i + 1 }}</td>
                        <td><span class="cc-sangria" style="padding-left:{{ (int) $l['nivel'] * 22 }}px"></span>@if($l['op1'] !== '')<span class="tag" title="{{ Cc::e($l['ayuda1']) }}">{{ Cc::e($l['op1']) }}</span>@endif @if(!empty($l['dest1']))<a class="cc-ir-aux cc-ir-txt" href="{{ Cc::e(Cc::urlFormula($l['dest1']['cof'], $l['dest1']['cod'], array(array('cof' => $cof, 'cod' => (int) $cabecera['codigo'])))) }}" title="{{ Cc::e($l['dest1']['texto']) }}"><svg class="i"><use xlink:href="#i-file"></use></svg></a>@endif</td>
                        <td><span class="cc-ope cc-{{ $l['clase'] }}">{{ Cc::e($l['simbolo']) }}</span></td>
                        <td>@if($l['op2'] !== '' || $l['item2'])<span class="tag" title="{{ Cc::e($l['ayuda2']) }}">{{ $l['op2'] === '' ? '(en blanco)' : Cc::e($l['op2']) }}</span> @if(!empty($l['dest2']))<a class="cc-ir-aux cc-ir-txt" href="{{ Cc::e(Cc::urlFormula($l['dest2']['cof'], $l['dest2']['cod'], array(array('cof' => $cof, 'cod' => (int) $cabecera['codigo'])))) }}" title="{{ Cc::e($l['dest2']['texto']) }}"><svg class="i"><use xlink:href="#i-file"></use></svg></a> @endif<small class="muted">{{ Cc::e($l['ayuda2']) }}</small>@endif</td>
                    </tr>
                    @endforeach
                </tbody>
            </table>
        </div>
        @else
        <div class="empty">Todavía no tiene forma de cálculo.</div>
        @endif
    </div>

    <div class="card card-b">
        <div class="section-title"><h3>Operadores que lo usan</h3></div>
        @if(count($usadoPor))
        <ul class="cc-lista">
            @foreach($usadoPor as $u)
            <li><a class="mono" href="{{ Cc::e(Cc::url('operadores/ver' . Cc::query(array('n' => $u['nombre'])))) }}">{{ Cc::e($u['nombre']) }}</a> <small class="muted">{{ Cc::e($u['descripcion']) }}</small></li>
            @endforeach
        </ul>
        @else
        <p class="muted" style="margin:0">Ningún operador apunta a {{ $cof == 'X' ? 'este auxiliar' : 'este concepto' }}.</p>
        @endif
    </div>
</div>
@endsection
