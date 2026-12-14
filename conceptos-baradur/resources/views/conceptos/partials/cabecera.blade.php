{{-- Encabezado de un concepto o auxiliar con las pestañas. Requiere $cof, $cabecera (o $nuevo) y $pestana. --}}
<div class="page-h">
    <div>
        @if(isset($volver))
        <a href="{{ Cc::e($volver['url']) }}" class="btn ghost sm" style="margin-left:-12px"><svg class="i"><use xlink:href="#i-back"></use></svg>{{ Cc::e($volver['texto']) }}</a>
        @else
        <a href="{{ Cc::url($cof == 'X' ? '?tipo=X' : '') }}" class="btn ghost sm" style="margin-left:-12px"><svg class="i"><use xlink:href="#i-back"></use></svg>{{ $cof == 'X' ? 'Auxiliares' : 'Conceptos' }}</a>
        @endif
        @if(isset($nuevo) && $nuevo)
        <h1 style="margin-top:6px">{{ $cof == 'X' ? 'Nuevo auxiliar' : 'Nuevo concepto' }}</h1>
        <p>{{ $cof == 'X' ? 'Un auxiliar es un cálculo intermedio que pueden usar los conceptos y otros auxiliares.' : 'Complete la definición y confirme para seguir con la forma de cálculo.' }}</p>
        @else
        <h1 style="margin-top:6px"><span class="cc-cod">{{ (int) $cabecera['codigo'] }}</span> {{ Cc::e($cabecera['descripcion']) }}</h1>
        <p>{{ $cof == 'X' ? 'Auxiliar de cálculo' : 'Concepto de liquidación' }}@if($cof == 'C' && $cabecera['automatico']) · <span class="chip info">Asignación automática</span>@endif</p>
        @endif
    </div>
    @if(!(isset($nuevo) && $nuevo))
    <div class="actions">
        <a class="btn" href="{{ Cc::url(Cc::segmento($cof) . '/' . (int) $cabecera['codigo'] . '/ver') }}"><svg class="i"><use xlink:href="#i-eye"></use></svg>Ver completo</a>
    </div>
    @endif
</div>

@if(!(isset($nuevo) && $nuevo))
<div class="seg cc-tabs" role="tablist">
    @if($cof == 'C')
    <a href="{{ Cc::url('concepto/' . (int) $cabecera['codigo']) }}" class="@if($pestana == 'definicion') on @endif">Definición</a>
    <a href="{{ Cc::url('concepto/' . (int) $cabecera['codigo'] . '/atributos') }}" class="@if($pestana == 'atributos') on @endif">Atributos</a>
    <a href="{{ Cc::url('concepto/' . (int) $cabecera['codigo'] . '/evaluacion') }}" class="@if($pestana == 'evaluacion') on @endif">Evaluación automática</a>
    @else
    <a href="{{ Cc::url('auxiliar/' . (int) $cabecera['codigo']) }}" class="@if($pestana == 'definicion') on @endif">Definición</a>
    @endif
    <a href="{{ Cc::url(Cc::segmento($cof) . '/' . (int) $cabecera['codigo'] . '/formula') }}" class="@if($pestana == 'formula') on @endif">Forma de cálculo</a>
</div>
@endif
