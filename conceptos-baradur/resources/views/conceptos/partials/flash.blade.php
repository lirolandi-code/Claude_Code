@if(!$puedeEditar)
<div class="flash warn" role="status">
    <svg class="i"><use xlink:href="#i-eye"></use></svg>
    <span>Modo consulta: su usuario puede ver los conceptos pero no modificarlos.</span>
</div>
@endif
@if($flash)
<div class="flash {{ $flash['tipo'] == 'ok' ? 'ok' : ($flash['tipo'] == 'warn' ? 'warn' : 'danger') }}" role="status">
    <svg class="i"><use xlink:href="#i-{{ $flash['tipo'] == 'ok' ? 'check' : 'alert' }}"></use></svg>
    <span>{{ Cc::e($flash['texto']) }}</span>
</div>
@endif
