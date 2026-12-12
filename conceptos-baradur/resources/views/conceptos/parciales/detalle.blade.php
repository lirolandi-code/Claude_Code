{{-- Fragmento: definición de un operador ("Trabajar con operadores" del sistema actual). --}}
<div class="card-b">
    @if($op)
    <dl class="cc-dl">
        <dt>Definición operador</dt><dd class="mono">{{ Cc::e($op['nombre']) }}</dd>
        <dt>Tipo</dt><dd>{{ Cc::e($op['tipoNombre']) }}</dd>
        @foreach($op['detalle'] as $etiqueta => $valor)
        <dt>{{ Cc::e($etiqueta) }}</dt><dd class="mono">{{ Cc::e($valor) }}</dd>
        @endforeach
    </dl>
    <p class="muted" style="margin:12px 0 0">{{ Cc::e($op['descripcion']) }}</p>
    <div style="margin-top:14px"><a class="btn sm" href="{{ Cc::e(Cc::url('operadores/ver' . Cc::query(array('n' => $op['nombre'])))) }}" target="_blank" rel="noopener">Abrir la ficha del operador</a></div>
    @elseif($texto !== '')
    <p style="margin:0"><span class="mono">{{ Cc::e($nombre) }}</span> · {{ Cc::e($texto) }}</p>
    @elseif($nombre === '')
    <p class="muted" style="margin:0">Escriba o elija un operador primero.</p>
    @else
    <p style="margin:0">No existe el operador <span class="mono">{{ Cc::e($nombre) }}</span>. Si es un valor de tabla en una comparación, se guarda como constante sin comillas.</p>
    @endif
</div>
