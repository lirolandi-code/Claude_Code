<aside class="nav" id="nav">
    <a class="nav-brand" href="{{ Cc::url() }}"><span class="logo">E</span><span><b>EQUIPE</b><small>RECURSOS HUMANOS</small></span></a>

    <div class="nav-group">
        <div class="nav-label">Liquidación</div>
        <a class="item @if($seccion == 'conceptos') active @endif" href="{{ Cc::url() }}"><svg class="i"><use xlink:href="#i-calc"></use></svg><span>Conceptos</span></a>
        <a class="item @if($seccion == 'auxiliares') active @endif" href="{{ Cc::url('?tipo=X') }}"><svg class="i"><use xlink:href="#i-layers"></use></svg><span>Auxiliares</span></a>
        <a class="item @if($seccion == 'operadores') active @endif" href="{{ Cc::url('operadores') }}"><svg class="i"><use xlink:href="#i-sliders"></use></svg><span>Operadores</span></a>
    </div>

    <div class="nav-group">
        <div class="nav-label">Sistema</div>
        <a class="item" href="{{ Cc::e(rtrim((string) config('app.url'), '/') . '/') }}"><svg class="i"><use xlink:href="#i-grid"></use></svg><span>Volver a Portales</span></a>
    </div>

    <div class="nav-foot">Conceptos de cálculo · NEWROL RRHH</div>
</aside>
