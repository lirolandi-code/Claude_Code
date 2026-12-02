<?php

class BlanqueoController extends Controller
{

	private function agregarFoto($agente) {
		$foto = Fotolegajo::selectRaw('legajofotos.*, fotos.Nombre, variables.Valor')
			->leftJoin('fotos', 'fotos.Id', 'legajofotos.IdFoto')
			->leftJoin('variables', 'variables.Id', DB::raw(3))
			->where('Legajo', (int)$agente->legajo)
			->first();

		if ($foto) {
			$agente->foto = $foto->Valor . '/' . $foto->Nombre;
		} else {
			$agente->foto = "/default_avatar_male.png";
		}
	}

	private function agregarFotos($agentes) {
		$array_agentes = array();

		foreach ($agentes as $agente) {
			$array_agentes[] = (int)$agente->legajo;
		}

		if (count($array_agentes) == 0) return;

		$fotos = Fotolegajo::selectRaw('legajofotos.*, fotos.Nombre, variables.Valor')
			->leftJoin('fotos', 'fotos.Id', 'legajofotos.IdFoto')
			->leftJoin('variables', 'variables.Id', DB::raw(3))
			->whereIn('Legajo', $array_agentes)
            ->get();

		foreach ($agentes as $agente) {
			$foto = $fotos->where('Legajo', (int)$agente->legajo)->first();
			$agente->foto = $foto ? $foto->Valor . '/' . $foto->Nombre : "/default_avatar_male.png";
		}
	}

	private function cargarAgente($id_agente) {
		$agente = Migweba::findOrFail($id_agente);

		$agente->cuit = Utilidades::convertirCuil($agente->cuil);
		$agente->fecha_ingreso = Utilidades::convertirFecha($agente->fecha_ingreso);

		$this->agregarFoto($agente);

		return $agente;
	}

    public function index() {

        $buscar = request()->buscar;

		$agentes = Migweba::selectRaw('legajo, nro_doc, nombre');
        
		if ($buscar) {
			$agentes = $agentes->where('legajo', 'LIKE', "%$buscar%")
				->orWhere('nro_doc', 'LIKE', "%$buscar%")
				->orWhere('nombre', 'LIKE', "%$buscar%");
		}

		$agentes = $agentes->orderBy('legajo')->paginate(20);

		$this->agregarFotos($agentes);

		$breadcrumb = array(
			'Inicio' => '#'
		);

		$seccion = 'blanqueo';
        Paginator::useBootstrapFour();

		return view('blanqueo.index', compact('agentes', 'buscar', 'breadcrumb', 'seccion'));

    }

	public function seleccion($agentelegajo) {
		$legajo = $agentelegajo;

		$breadcrumb = array(
			'Inicio' => route('certificados.index'),
			'Seleccion' => '#'
		);

		$seccion = 'certificados';

		return view('certificados.seleccion', compact('legajo', 'breadcrumb', 'seccion'));
	}

}
