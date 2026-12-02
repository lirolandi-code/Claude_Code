@extends('layouts.appBlanqueo')

@section('content')

<div class="container mt-2">

    <form action="" method="GET" id="form_buscar">
      <mi-buscador valor="{{$buscar}}" form="form_buscar"
        placeholder="Buscar por nombre, DNI o legajo">
        <!-- El cuadro de texto de busqueda se genera con javascript-->
      </mi-buscador>
    </form>

    <div class="card">
      <table class="table table-striped mt-3">
          <thead class="custom-head">
            <tr>
              <th></th>
              <th>LEGAJO</th>
              <th>DOCUMENTO</th>
              <th>NOMBRE</th>
            </tr>
          </thead>
          <tbody>
            @foreach ($agentes as $agente)
            <tr>
              <td style="padding:5px 5px 5px 12px;">
                <img src="{{ asset('assets/'.$agente->foto) }}" class="tabla-avatar" alt="">
              </td>
              <td>
                <a href="#" class="agente-link"  data-dni="{{$agente->nro_doc}}" data-legajo="{{ $agente->legajo }}" data-nombre="{{ $agente->nombre }}">
                  {{ $agente->legajo }}
                </a>
              </td>
              <td>
                <a href="#" class="agente-link" data-dni="{{$agente->nro_doc}}" data-legajo="{{ $agente->legajo }}" data-nombre="{{ $agente->nombre }}">
                  {{ $agente->nro_doc }}
                </a>
              </td>
              <td>
                <a href="#" class="agente-link" data-dni="{{$agente->nro_doc}}" data-legajo="{{ $agente->legajo }}" data-nombre="{{ $agente->nombre }}">
                  {{ $agente->nombre }}
                </a>
              </td>
            </tr>
            @endforeach
          </tbody>
      </table>
    </div>

    <br>


    {{ $agentes->appends(request()->query())->links() }}

    <!-- Modal para mostrar el resultado -->
    <div class="modal fade" id="resultadoModal" tabindex="-1" aria-labelledby="resultadoModalLabel" aria-hidden="true">
        <div class="modal-dialog">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title" id="resultadoModalLabel">Resultado del Blanqueo</h5>
                    <button type="button" class="btn-close" data-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body">
                    <div id="modalMensaje"></div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-dismiss="modal">Cerrar</button>
                </div>
            </div>
        </div>
    </div>
</div>


@endsection

@push('js')
<script src="{{ asset('assets/js/buscador-bootstrap.js') }}"></script>
<script>
document.addEventListener('DOMContentLoaded', function() {
  let modalInstance = null;
    
    // Inicializar el modal
    const modalElement = document.getElementById('resultadoModal');
    modalElement.addEventListener('hidden.bs.modal', function () {
        // Limpiar el contenido cuando se cierra el modal
        document.getElementById('modalMensaje').innerHTML = '';
    });  
  
  // Agregar evento a todos los enlaces de agentes
    document.querySelectorAll('.agente-link').forEach(link => {
        link.addEventListener('click', function(e) {
            e.preventDefault();
            
            const legajo = this.getAttribute('data-legajo');
            const nombre = this.getAttribute('data-nombre');
            const dni = this.getAttribute('data-dni');
            
            // Mostrar loading en el enlace
            const originalText = this.innerHTML;
            this.innerHTML = '<span class="spinner-border spinner-border-sm" role="status"></span> Procesando...';
            
            // Hacer la petición a la API
            fetch(`https://sv3000-tfn.mecon.gob.ar/autoconsulta_v3/api/blanqueo/${dni}`, {
                method: 'GET',
                headers: {
                    'Content-Type': 'application/json',
                    'X-Requested-With': 'XMLHttpRequest'
                }
            })
            .then(response => {
                if (!response.ok) {
                    throw new Error('Error en la respuesta de la API');
                }
                return response.json();
            })
            .then(data => {
                // Restaurar texto original
                this.innerHTML = originalText;
                
                // Mostrar el mensaje en el modal
                const mensaje = data.message || 'Operación completada';
                document.getElementById('modalMensaje').innerHTML = `
                    <div class="alert alert-success">
                        <strong>Agente:</strong> ${nombre} (Legajo: ${legajo})<br>
                        <strong>Resultado:</strong> ${mensaje}
                    </div>
                `;
                
                // Mostrar el modal
                if (!modalInstance) {
                    modalInstance = new bootstrap.Modal(modalElement);
                }
                modalInstance.show();
            })
            .catch(error => {
                // Restaurar texto original
                this.innerHTML = originalText;
                
                console.error('Error:', error);
                
                // Mostrar error en el modal
                document.getElementById('modalMensaje').innerHTML = `
                    <div class="alert alert-danger">
                        <strong>Agente:</strong> ${nombre} (Legajo: ${legajo})<br>
                        <strong>Error:</strong> No se pudo procesar la solicitud. Intente nuevamente.
                    </div>
                `;
                
                // Mostrar el modal con el error
                if (!modalInstance) {
                    modalInstance = new bootstrap.Modal(modalElement);
                }
                modalInstance.show();
            });
        });
    });
});
</script>
@endpush
