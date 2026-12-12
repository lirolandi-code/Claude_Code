{{-- Requiere $pagina, $paginas, $total, $base y $parametros (array sin 'pagina'). --}}
<div class="pager">
    <span>{{ (int) $total }} {{ $total == 1 ? 'registro' : 'registros' }} · página {{ (int) $pagina }} de {{ (int) $paginas }}</span>
    @if($paginas > 1)
    <div class="pg">
        @if($pagina > 1)
        <a href="{{ Cc::e($base . Cc::query(array_merge($parametros, array('pagina' => $pagina - 1)))) }}">Previo</a>
        @endif
        @for($p = max(1, $pagina - 2); $p <= min($paginas, $pagina + 2); $p++)
        <a href="{{ Cc::e($base . Cc::query(array_merge($parametros, array('pagina' => $p)))) }}" class="@if($p == $pagina) on @endif">{{ (int) $p }}</a>
        @endfor
        @if($pagina < $paginas)
        <a href="{{ Cc::e($base . Cc::query(array_merge($parametros, array('pagina' => $pagina + 1)))) }}">Siguiente</a>
        @endif
    </div>
    @endif
</div>
