<option value="">{{ count($campos) ? 'Elija un campo…' : 'Elija primero la estructura' }}</option>
@foreach($campos as $c)
<option value="{{ Cc::e($c['codigo']) }}" data-tabla="{{ Cc::e($c['tabla']) }}" data-formato="{{ Cc::e($c['formato']) }}" @if(isset($actual) && $actual == $c['codigo']) selected @endif>{{ Cc::e($c['codigo']) }} · {{ Cc::e($c['nombre']) }}@if($c['formato'] !== '') ({{ Cc::e($c['formato']) }})@endif</option>
@endforeach
@if(isset($actual) && $actual !== '' && !Cc::hayCodigo($campos, $actual))
<option value="{{ Cc::e($actual) }}" selected>{{ Cc::e($actual) }} · (no figura en la estructura)</option>
@endif
