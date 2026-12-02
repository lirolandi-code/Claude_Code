@extends('common.app')

@section('content')

<div class="container">

    <h2 class="mt-3 mb-0">Habilitaciones</h2>
    <hr>

    <div class="mt-3" style="width: 100%">
        <form action="{{ route('habilitaciones.guardar') }}" method="post">
            @csrf

            @foreach ($tableros as $key => $tablero)
            @if ($key != 0)

                <div class="card primary mb-3" style="padding: 1rem 1rem .5rem">
                    <div class="row">
                        <div class="col-6">
                            <strong>{{$tablero['nombre']}}</strong>
                        </div>
                        <div class="col-3">
                            <input type="checkbox" name="altas_{{$key}}" id="altas_{{$key}}" 
                            class="mr-1" @checked($config[$key]['altas'])>
                            <label for="altas_{{$key}}">Alta de agentes</label>
                        </div>
                        <div class="col-3">
                            <input type="checkbox" name="conceptos_{{$key}}" id="conceptos_{{$key}}" 
                            class="mr-1" @checked($config[$key]['conceptos'])>
                            <label for="conceptos_{{$key}}">Modificacion de conceptos</label>
                        </div>
                    </div>
                </div>

                
            @endif
            @endforeach

            <button class="btn btn-primary">Guardar cambios</button>
        </form>
    </div>

</div>

@endsection

