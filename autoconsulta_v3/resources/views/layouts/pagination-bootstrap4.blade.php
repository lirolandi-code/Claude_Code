
@if ($paginator)

<ul class="pagination justify-content-center">
    <li class="page-item {{ $paginator->first? '' : 'disabled' }}">
        @if ($paginator->first)
        <a class="page-link" href="?{{ $paginator->first }}">Primera</a>
        @else
        <a class="page-link">Primera</a>
        @endif
    </li>
    <li class="page-item {{ $paginator->previous? '' : 'disabled' }}">
        @if ($paginator->previous)
        <a class="page-link" href="?{{ $paginator->previous }}">Anterior</a>
        @else
        <a class="page-link">Anterior</a>
        @endif
    </li>
    <li class="page-item {{ $paginator->next? '' : 'disabled' }}">
        @if ($paginator->next)
        <a class="page-link" href="?{{ $paginator->next }}">Siguiente</a>
        @else
        <a class="page-link">Siguiente</a>
        @endif
    </li>
    <li class="page-item {{ $paginator->last? '' : 'disabled' }}">
        @if ($paginator->last)
        <a class="page-link" href="?{{ $paginator->last }}">Ultima</a>
        @else
        <a class="page-link">Ultima</a>
        @endif
    </li>
  </ul>
@endif