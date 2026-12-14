<header class="topbar">
    <button type="button" class="icon-btn menu-toggle" id="menuBtn" aria-label="Abrir menú"><svg class="i"><use xlink:href="#i-menu"></use></svg></button>
    <nav class="crumbs" aria-label="Ubicación">
        <a href="{{ Cc::url() }}">Liquidación</a>
        @foreach($migas as $i => $miga)
            <svg class="i"><use xlink:href="#i-chev"></use></svg>
            @if(is_array($miga))
                <a href="{{ Cc::e($miga['url']) }}">{{ Cc::e($miga['texto']) }}</a>
            @elseif($i == count($migas) - 1)
                <b>{{ Cc::e($miga) }}</b>
            @else
                <span>{{ Cc::e($miga) }}</span>
            @endif
        @endforeach
    </nav>
    <div class="top-actions" style="margin-left:auto">
        <button type="button" class="icon-btn" aria-label="Cambiar tema" data-tema><svg class="i"><use xlink:href="#i-moon"></use></svg></button>
        <div class="me"><span class="avatar" style="background:#1d5ca8">{{ Cc::e($iniciales) }}</span><span class="me-txt">{{ Cc::e($usuario) }}<small>@if($puedeEditar) Liquidación @else Solo consulta @endif</small></span></div>
    </div>
</header>
