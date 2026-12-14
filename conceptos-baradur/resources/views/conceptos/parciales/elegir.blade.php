{{-- Fragmento: lista de operadores de un tipo para elegir uno desde el editor de fórmulas. --}}
<div class="card-b cc-elegir" data-tipo="{{ Cc::e($tipo) }}">
    <div class="cc-elegir-h">
        <button type="button" class="btn ghost sm" data-volver-tipos><svg class="i"><use xlink:href="#i-back"></use></svg>Tipos</button>
        <b>{{ Cc::e(isset($tipos[$tipo]) ? $tipos[$tipo] : 'Operadores') }}</b>
    </div>
    <div class="input-icon" style="margin:12px 0">
        <svg class="i"><use xlink:href="#i-search"></use></svg>
        <input class="input" type="search" value="{{ Cc::e($buscar) }}" placeholder="Buscar por nombre o definición" data-buscar aria-label="Buscar operador">
    </div>

    @if($tipo == '4')
        @if(count($sistema))
        <div class="cc-opciones">
            @foreach($sistema as $valor => $desc)
            <button type="button" class="cc-opcion" data-valor="{{ Cc::e($valor) }}"><span class="mono">{{ Cc::e($valor) }}</span><small>{{ Cc::e($desc) }}</small></button>
            @endforeach
        </div>
        @else
        <div class="empty">No hay valores del sistema que coincidan.</div>
        @endif
    @else
        @if(count($filas))
        <div class="cc-opciones">
            @foreach($filas as $f)
            @if(!empty($f['destino']))
            <div class="cc-opcion-fila">
                <button type="button" class="cc-opcion" data-valor="{{ Cc::e($f['nombre']) }}"><span class="mono">{{ Cc::e($f['nombre']) }}</span><small>{{ Cc::e($f['descripcion']) }}</small></button>
                <a class="icon-btn cc-ir-aux" href="{{ Cc::e(Cc::urlFormula($f['destino']['cof'], $f['destino']['cod'])) }}" target="_blank" rel="noopener" title="{{ Cc::e($f['destino']['texto']) }} (en otra pestaña)" aria-label="{{ Cc::e($f['destino']['texto']) }}"><svg class="i"><use xlink:href="#i-file"></use></svg></a>
            </div>
            @else
            <button type="button" class="cc-opcion" data-valor="{{ Cc::e($f['nombre']) }}"><span class="mono">{{ Cc::e($f['nombre']) }}</span><small>{{ Cc::e($f['descripcion']) }}</small></button>
            @endif
            @endforeach
        </div>
        @if($total > count($filas))
        <p class="muted" style="margin:10px 0 0">Se muestran {{ count($filas) }} de {{ (int) $total }}. Escriba para acotar la búsqueda.</p>
        @endif
        @else
        <div class="empty">No hay operadores que coincidan.</div>
        @endif
        @if($puedeEditar)
        <div style="margin-top:14px">
            <a class="btn primary sm" href="{{ Cc::e(Cc::url('operadores/nuevo' . Cc::query(array('tipo' => $tipo, 'nombre' => $buscar, 'volver' => $volver)))) }}" data-crear><svg class="i"><use xlink:href="#i-plus"></use></svg>Crear operador de este tipo</a>
            <small class="muted"> Se pierden los cambios sin guardar de la fórmula.</small>
        </div>
        @endif
    @endif
</div>
