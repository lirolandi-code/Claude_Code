@if($flash)
<div class="flash {{ $flash['tipo'] == 'ok' ? 'ok' : ($flash['tipo'] == 'warn' ? 'warn' : 'danger') }}" role="status">
    <svg class="i"><use xlink:href="#i-{{ $flash['tipo'] == 'ok' ? 'check' : 'alert' }}"></use></svg>
    <span>{{ Cc::e($flash['texto']) }}</span>
</div>
@endif
