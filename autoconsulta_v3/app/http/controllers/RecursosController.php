<?php

/* 
ID DE SECCION:
--------------------------------------------------------------------------------------
1		dice selector de familiar pero no está en uso
2 ok	campos fecha desde y fecha hasta
3 ok	selector de año... de donde sale esa lista? USRPP33
4 ok	campos fecha desde, fecha hasta y tilde justificado
5 ok	campos hora desde y hora hasta
6 ok	todos los campos de domicilio
7 ok	selector de familiar
8 ok	campos fecha desde, fecha hasta y tilde justificado + leyenda de año/dias?


NOVEDADES:
--------------------------------------------------------------------------------------
Todas tienen que tener los campos:
P18LCA - Usuario que carga la novdedad


Primero se guardan en la tabla *sin_firma* para mostrar en una lista aparte
Cuando se firman se eliminan de esa tabla y se guardan en la novp18 con los campos:
P18FFI - Fecha de firma
P18HFI - Hora de firma
P18LFI - Usuario que firma


Justificaciones - P18JUS
------------------------
(vacio) - (por defecto - pendiente de justificacion)
Z - (solo servicio medico)
o - Anulada
s - Justificada
n - Injustificada
A - 
D - 
V - 

*/

class RecursosController extends Controller
{
	// Verifica que el usuario actual tenga permisos
	// sobre la dependencia del agente a consultar

	public $url = ' https://sv3000-prod.mecon.gob.ar/';
	private function autorizarAgente($agente)
	{
		if ($_SESSION['user'] != 'SIPADM') {
			if (!in_array($agente->dependencia->P20V72, $_SESSION['dependencias'])) {
				abort(403);
			}
		}
	}

	// Elimina los articulos que no se pueden usar por falta de datos
	private function limpiarArticulos($articulos, $agente)
	{
		// Esta funcion busca las novedades que usan periodos del agente
		// Si el agente no tiene periodos elimina esas novedades de la lista
		// para que no se puedan usar en el formulario
		$f_articulos = new Collection();
		foreach ($articulos as $art) {
			$ok = true;
			foreach ($art->secciones as $sec) {
				if ($sec->idSeccion == 3 && $agente->periodos->count() == 0) {
					$ok = false;
					break;
				}
			}
			if ($ok) {
				$f_articulos->push($art);
			}
		}
		$articulos = $f_articulos;


		// Esta funcion busca las novedades que usan familiares del agente
		// Si el agente no tiene familiares elimina esas novedades de la lista
		// para que no se puedan usar en el formulario
		$f_articulos = new Collection();
		foreach ($articulos as $art) {
			$ok = true;
			foreach ($art->secciones as $sec) {
				if ($sec->idSeccion == 7 && $agente->familiares->count() == 0) {
					$ok = false;
					break;
				}
			}
			if ($ok) {
				$f_articulos->push($art);
			}
		}
		$articulos = $f_articulos;

		return $articulos;
	}

	public function tabs($gap,$tipo,$edit = false,$activo,$menu)
	{
		$infoUsuario  = Migweba::where('A01A01', Auth::user()->primario()->first()->A01A01)
                    ->first();

		
		if($tipo == 'D'){
			if($edit){
				$urlSalida = $this->url."gaps/".$gap."/agente.php?edit=true&legajo=".$infoUsuario->A01A01."&iframe=1";
				$Log = new Log();
				$Log->usuario = Auth::user()->Usuarios;  // o como lo tengas
				$Log->dni     = Auth::user()->dni;
				$Log->menu    = 'Datos personales - Verificar mis datos';
				$Log->accion  = '';
				$Log->fecha   = date('Y-m-d H:i:s');
				$Log->save();
			}
			else{
				$urlSalida = $this->url."gaps/".$gap."/agente.php?legajo=".$infoUsuario->A01A01."&iframe=1";
			}
		}
		else{
			$urlSalida = $this->url."gaps/".$gap."/registros.php?legajo=".$infoUsuario->A01A01."&iframe=1";
			//switch para guardar en el log
			switch ($gap) {
				case 'P0602':
					$Log = new Log();
					$Log->usuario = Auth::user()->Usuarios;  // o como lo tengas
					$Log->dni     = Auth::user()->dni;
					$Log->menu    = 'Datos personales - Actos administrativos';
					$Log->accion  = '';
					$Log->fecha   = date('Y-m-d H:i:s');
					$Log->save();
					break;
				case 'S2302':
					$Log = new Log();
					$Log->usuario = Auth::user()->Usuarios;  // o como lo tengas
					$Log->dni     = Auth::user()->dni;
					$Log->menu    = 'Datos personales - Documentacion requerida';
					$Log->accion  = '';
					$Log->fecha   = date('Y-m-d H:i:s');
					$Log->save();
					break;
				case 'O6704':
					$Log = new Log();
					$Log->usuario = Auth::user()->Usuarios;  // o como lo tengas
					$Log->dni     = Auth::user()->dni;
					$Log->menu    = 'cursos - evaluaciones';
					$Log->accion  = '';
					$Log->fecha   = date('Y-m-d H:i:s');
					$Log->save();
					break;
				default:
					break;
			}

		}

		$subtab = $menu;

		$active = $activo;
		
		return view('verificar-datos', compact('urlSalida','active','subtab'));
	}

	// Tomamos las observaciones del usuario actual sin leer
	public function getUnreadObs()
	{
		$observaciones = Migweba::where('A01A01', Auth::user()->primario()->first()->A01A01)->first()->observaciones()->orderBy('fecha', 'DESC')
								->get();

		if ($observaciones->isEmpty()) {
			return view('partials.no-messages');
		}

		return view('partials.message-list', compact('observaciones'));
	}

	public function getUnreadCount()
	{
		$count = Migweba::where('A01A01', Auth::user()->primario()->first()->A01A01)->first()->observaciones()
						->where('estado', 0)
						->count();
		if(!$count)
			{
				$count = 0;
			}
		return response(['count' => $count], 200);
	}

	// Marcar como leida una observacion
	public function markAsRead()
	{
		$observacion = Migweba::where('A01A01', Auth::user()->primario()->first()->A01A01)->first()->observaciones()->update(['estado' => 1]);

		return response(['success' => true], 200);
	}

	// Lista las novedades sin firma
	private function listarNovedadesSinFirma($buscar = '', $usuario = '')
	{
		$consultas = SinFirma::with('agente.familiares')
			->leftJoin('migweba', 'migweba.legajo', 'novp18_sinfirma.P18LEG')
			->addSelect('migweba.nombre')
			->leftJoin('novp05', 'novp05.codigo', 'novp18_sinfirma.P18CNO')
			->where('novp05.A05SME', '!=', 'S');

		// Filtramos los agentes por dependencia
		// Excepto para SIPADM que puede ver todo
		if ($_SESSION['user'] != 'SIPADM') {
			$consultas = $consultas->whereIn('P18DEP', $_SESSION['dependencias']);
		}

		if (filled($buscar)) {
			$consultas = $consultas->where(function ($q) use ($buscar) {
				$q->where('P18LEG', 'LIKE', "%$buscar%");
				$q->orWhere('P18DAG', 'LIKE', "%$buscar%");
				$q->orWhere('migweba.nombre', 'LIKE', "%$buscar%");
			});
		}

		$_SESSION['user_carga'] = $usuario;

		if (filled($usuario)) {
			$consultas = $consultas->where('P18LCA', $usuario);
		}

		$consultas = $consultas->orderBy('P18NOV', 'DESC')
			->orderBy('P18LEG', 'DESC')
			->paginate(20);

		foreach ($consultas as $consulta) {
			$consulta->fecha_consulta = Utilidades::convertirFecha($consulta->P18FCO);
			$consulta->fecha_desde = Utilidades::convertirFecha($consulta->P18FDE);
			$consulta->fecha_hasta = Utilidades::convertirFecha($consulta->P18FHA);
			$consulta->fecha_vuelve = $consulta->P18DNO == 0 ? '' : Utilidades::convertirFecha($consulta->P18FTR);
			//$consulta->descripcion = $novp05->where('codigo', $consulta->tcode)->first()->descripcion;
		}

		return $consultas;
	}

	// Genera un array con los usuarios que cargaron novedades
	private function listarUsuariosDeCarga()
	{
		$consultas = SinFirma::leftJoin('migweba', 'migweba.legajo', 'novp18_sinfirma.P18LEG')
			->addSelect('migweba.nombre')
			->leftJoin('novp05', 'novp05.codigo', 'novp18_sinfirma.P18CNO')
			->where('novp05.A05SME', '!=', 'S');

		// Filtramos los agentes por dependencia
		// Excepto para SIPADM que puede ver todo
		if ($_SESSION['user'] != 'SIPADM') {
			$consultas = $consultas->whereIn('P18DEP', $_SESSION['dependencias']);
		}

		$consultas = $consultas->distinct('P18LCA')->pluck('P18LCA');

		return $consultas->toArray();
	}

	// Muestra lista de novedades sin firma
	public function index()
	{
		$user_carga = request()->usuario_carga ? request()->usuario_carga : $_SESSION['user_carga'];
		if ($user_carga == 'all') {
			$user_carga = null;
		}

		$buscar = request()->buscar;

		$usuarios_carga = $this->listarUsuariosDeCarga();

		$consultas = $this->listarNovedadesSinFirma($buscar, $user_carga);

		foreach ($consultas as $consulta) {
			$consulta->fecha = Utilidades::convertirFecha($consulta->P18FCO);
			$consulta->desde = $consulta->P18FDE == 0 ? '' : Utilidades::convertirFecha($consulta->P18FDE);
			$consulta->hasta = $consulta->P18FDE == 0 ? '' : Utilidades::convertirFecha($consulta->P18FHA);
			$consulta->dias = $consulta->P18DNO > 0 ? $consulta->P18DNO : '';
			$consulta->hora = Utilidades::convertirHora($consulta->P18HCO);
			$consulta->P18ONO = $consulta->P18ONO == 'null' ? '' : $consulta->P18ONO;
		}

		$articulos = Novp05::with('secciones')
			->selectRaw('TRIM(codigo) as codigo, TRIM(descripcion) as descripcion')
			->get();

		$breadcrumb = [
			'Inicio' => route('rrhh.index'),
			'Novedades sin firma' => '#'
		];

		session()->flash('agente_actual', null);
		session()->reflash();

		return view('rrhh.sin_firma', compact('consultas', 'articulos', 'buscar', 'breadcrumb', 'usuarios_carga'));
	}

	// Api para buscar agentes
	public function listarAgentes()
	{
		$buscar = request()->q ? request()->q : '';
		$buscar = str_replace('%20', ' ', $buscar);

		$agentes = Migweba::selectRaw('A01A01, A01A22, A01A02');

		// Filtramos los agentes por dependencia
		// Excepto para SIPADM que puede ver todo
		if ($_SESSION['user'] != 'SIPADM') {
			$agentes = $agentes->leftJoin('nr_infinite_usrpp20', 'nr_infinite_usrpp20.P20A01', 'legajo')
				->addSelect('nr_infinite_usrpp20.P20V72')
				->whereIn('nr_infinite_usrpp20.P20V72', $_SESSION['dependencias']);
		}

		if (trim($buscar) != '') {
			$agentes = $agentes->where('A01A01', 'LIKE', "%$buscar%")
				->orWhere('A01', 'LIKE', "%$buscar%")
				->orWhere('nombre', 'LIKE', "%$buscar%");
		}

		$agentes = $agentes->orderBy('nombre')->paginate(20);


		$response = [];

		foreach ($agentes as $agente) {
			$response[] = array(
				"id"    => (int)$agente->legajo,
				"text"  =>  str_pad($agente->legajo, 6, '0', STR_PAD_LEFT) . ': ' . $agente->nombre . " (DNI $agente->nro_doc)"
			);
		}

		return response()->json(array("results" => $response), 200);
	}

	// Api para cargar datos del agente
	public function datosAgente($id_agente)
	{
		$agente = Migweba::with(['periodos', 'familiares'])
			->leftJoin('sv_usrpo10', 'sv_usrpo10.O10A01', 'sv_usrpa01.A01A01')
			->addSelect('sv_usrpo10.O10O06 as escalafon')
			->leftJoin('sv_usrpo74', 'sv_usrpo74.O74A01', 'sv_usrpa01.A01A01')
			->addSelect('sv_usrpo74.O74A23 as genero')
			->findOrFail($id_agente);

		$articulos = Novp05::with('secciones')
			->selectRaw('TRIM(codigo) as codigo, TRIM(descripcion) as descripcion, TRIM(A05SEX) as genero,
				TRIM(novp70.P70O06) AS escalafon, TRIM(novp70.P70A18) AS empresa')
			->leftJoin('novp70', 'novp70.P70COD', 'novp05.codigo')
			->where('novp70.P70O06', $agente->escalafon)
			->where('A051DI', 'A')
			/* ->where('A05SME', '!=', 'S') */
			->get();

		$articulos = $this->limpiarArticulos($articulos, $agente);

		//$topes = Utilidades::obtenerTopes($id_agente, false);

		$dependencia = Usrpp20::where('P20A01', $id_agente)->first();
		if ($dependencia) {
			$dependencia = $dependencia->toArray();
		}

		$response = [
			'agente' => $agente,
			'articulos' => $articulos,
			//'topes' => $topes,
			'dependencia' => $dependencia
		];

		return response()->json(array("results" => $response), 200);
	}

	public function crearNovedad()
	{
		$breadcrumb = [
			'Inicio' => route('rrhh.index'),
			'Agregar novedad' => '#'
		];

		$agente_legajo = null;
		$agente_texto = null;

		if (session('agente_actual')) {
			$arr = explode(' <<< ', session('agente_actual'));
			$agente_legajo = $arr[0];
			$agente_texto = $arr[1];
		}

		$articulos = Novp05::with('secciones')
			->selectRaw('TRIM(codigo) as codigo, TRIM(descripcion) as descripcion')
			->get();

		$seccion = 'rrhh';

		return view('rrhh.novedad-crear', compact(
			'articulos',
			'breadcrumb',
			'seccion',
			'agente_legajo',
			'agente_texto'
		));
	}

	public function guardarNovedad(Request $request)
	{
		//dd($request->all());
		$justifica = array_key_exists('justificar', $request->all());

		$numero1 = Novp18::where('P18NOV', '<', 50000000)->max('P18NOV');
		$numero2 = SinFirma::where('P18NOV', '<', 50000000)->max('P18NOV');

		$numero = $numero1 > $numero2 ? $numero1 : $numero2;

		if (!$numero) {
			$numero = 1;
		} else {
			$numero = intval($numero) + 1;
		}

		$consulta = new SinFirma();
		$consulta->P18LEG = $request->agente;
		$consulta->P18NOV = $numero;
		$consulta->P18DAG = (int)$request->documento;
		$consulta->P18DEM = Utilidades::$usuarios[$_SESSION['user']]['dni'];
		$consulta->P18CNO = trim($request->articulo);
		$consulta->P18FCO = Utilidades::stripFecha($request->fecha);
		$consulta->P18FNO = Utilidades::stripFecha($request->fecha);
		$consulta->P18DNO = $request->dias ? $request->dias : 0;
		$consulta->P18FDE = $request->fecha_desde ? Utilidades::stripFecha($request->fecha_desde) : 0;
		$consulta->P18FHA = $request->fecha_hasta ? Utilidades::stripFecha($request->fecha_hasta) : 0;
		$consulta->P18HCO = $request->hora . ':00';
		$consulta->P18JUS = 'Z';
		$consulta->P18HME = '';
		$consulta->P18SFC = '';
		$consulta->P18FTR = 0;
		$consulta->P18FTA = 0;
		$consulta->P18SCO = trim($request->articulo);
		$consulta->P18SFD = $request->fecha_desde ? Utilidades::stripFecha($request->fecha_desde) : 0;
		$consulta->P18SFH = $request->fecha_hasta ? Utilidades::stripFecha($request->fecha_hasta) : 0;
		$consulta->P18SFA = 0;
		$consulta->P18HOR = 0;
		$consulta->P18SEQ = 0;
		$consulta->P18DEP = $request->dependencia;
		$consulta->P18LME = '';
		$consulta->P18FME = 0;
		$consulta->P18NOA = '';
		$consulta->P18NOC = '';
		$consulta->P18NFA = '';
		$consulta->P18ACE = '';
		$consulta->P18REC = '';
		$consulta->P18FRA = '';
		$consulta->P18OJE = '';
		$consulta->P18ONO = $request->observaciones;
		$consulta->P18LCA = $request->usuario;
		$consulta->P18CCO = $numero;
		$consulta->P18PAR = '';
		$consulta->P18SFT = '';
		$consulta->P18HDE = $request->hora_desde ? $request->hora_desde : '';
		$consulta->P18HHA = $request->hora_hasta ? $request->hora_hasta : '';
		$consulta->P18DOM = '';
		$consulta->P18OJF = '';
		$consulta->P18CGH = '';
		$consulta->P18USR = '';
		$consulta->P18HFI = 0;
		$consulta->P18FFI = 0;
		$consulta->P18LFI = '';

		if (!$consulta->save()) {
			return back()->with('error', 'Hubo un error al guardar la consulta');
		}

		if ($request->agente_actual) {
			session()->flash('agente_actual', $request->agente_actual);
			session()->flash('_old', array());
			session()->reflash();
			return to_route('rrhh.novedades.crear')->with('message', 'Se guardaron los datos correctamente');
		}

		return to_route('rrhh.novedades.crear')->with('message', 'Se guardaron los datos correctamente');
	}

	public function eliminarNovedad(Request $request)
	{
		if (!$request->legajo || !$request->novedad) {
			return back()->with('error', 'Hubo un error al eliminar la novedad');
		}

		$consulta = SinFirma::where('P18LEG', $request->legajo)
			->where('P18NOV', $request->novedad)
			->firstOrFail();

		if (!$consulta->delete()) {
			return back()->with('error', 'Hubo un error al eliminar la novedad');
		}

		return to_route('asistencia.index')->with('message', 'Se eliminó la novedad correctamente');
	}

	public function visualizarNovedad($id_agente, $id_consulta)
	{
		$agente = Migweba::findOrFail($id_agente);

		$this->autorizarAgente($agente);

		$consulta = SinFirma::where('P18LEG', $id_agente)->where('P18NOV', $id_consulta)->firstOrFail();

		$breadcrumb = [
			'Inicio' => route('rrhh.index'),
			'Visualizar novedad' => '#'
		];

		$consulta->fecha = Utilidades::convertirFecha($consulta->P18FCO);
		$consulta->desde = $consulta->P18FDE == 0 ? '' : Utilidades::convertirFecha($consulta->P18FDE);
		$consulta->hasta = $consulta->P18FDE == 0 ? '' : Utilidades::convertirFecha($consulta->P18FHA);
		$consulta->dias = $consulta->P18DNO > 0 ? $consulta->P18DNO : '';
		$consulta->hora = Utilidades::convertirHora($consulta->P18HCO);
		$consulta->P18ONO = $consulta->P18ONO == 'null' ? '' : $consulta->P18ONO;

		$articulo = Novp05::where('codigo', $consulta->P18CNO)->first();

		$agente->cuit = Utilidades::convertirCuil($agente->cuit);

		$familiar = $consulta->P18NFA == '' ? null : Migwebf::where('fam_nro_doc', $consulta->P18NFA)->first();

		$seccion = 'rrhh';

		return view('rrhh.novedad-ver', compact('agente', 'consulta', 'articulo', 'familiar', 'breadcrumb', 'seccion'));
	}

	public function firmarNovedad(Request $request)
	{
		if (!$request->legajo || !$request->novedad) {
			return back()->with('error', 'Hubo un error al firmar la novedad');
		}

		$consulta = SinFirma::where('P18LEG', $request->legajo)
			->where('P18NOV', $request->novedad)
			->firstOrFail();

		$nueva = new Novp18();

		foreach ($nueva->getFillable() as $attr) {
			$nueva->{$attr} = $consulta->{$attr};
			$nueva->P18HFI = date('H:i');
			$nueva->P18FFI = date('Ymd');
			$nueva->P18LFI = $_SESSION['user'];
		}

		if ($nueva->save()) {
			$consulta->delete();
			return to_route('rrhh.index')->with('message', 'Se firmó la novedad correctamente');
		}
	}











	// Muestra lista de agentes
	// Lo cambiamos para tener todo en una sola vista
	public function index_bak()
	{
		$buscar = request()->buscar;

		$agentes = Migweba::selectRaw('legajo, nro_doc, nombre');

		// Filtramos los agentes por dependencia
		// Excepto para SIPADM que puede ver todo
		if ($_SESSION['user'] != 'SIPADM') {
			$agentes = $agentes->leftJoin('nr_infinite_usrpp20', 'nr_infinite_usrpp20.P20A01', 'legajo')
				->addSelect('nr_infinite_usrpp20.P20V72')
				->whereIn('nr_infinite_usrpp20.P20V72', $_SESSION['dependencias']);
		}

		if ($buscar) {
			$agentes = $agentes->where('legajo', 'LIKE', "%$buscar%")
				->orWhere('nro_doc', 'LIKE', "%$buscar%")
				->orWhere('nombre', 'LIKE', "%$buscar%");
		}

		$agentes = $agentes->orderBy('nombre')->paginate(20);

		$breadcrumb = [
			'Inicio' => '#'
		];

		$seccion = 'rrhh';
		$sin_firmar = 0;

		return view('index', compact('agentes', 'buscar', 'sin_firmar', 'breadcrumb', 'seccion'));
	}

	public function verAgente($agente)
	{
		//Utilidades::cargarNovp18Agente($agente);

		$agente = Migweba::with('dependencia')->findOrFail($agente);

		$this->autorizarAgente($agente);

		$breadcrumb = [
			'Inicio' => route('rrhh.index'),
			'Agente' => '#'
		];

		$consultas = $agente->consultas()->paginate(20);

		$descripciones = [];

		foreach ($consultas as $consulta) {
			if (is_numeric($consulta->P18CNO)) {
				$descripciones[$consulta->P18CNO] = intval($consulta->P18CNO);
				$consulta->tcode = intval($consulta->P18CNO);
			} else {
				$descripciones[$consulta->P18CNO] = trim($consulta->P18CNO);
				$consulta->tcode = trim($consulta->P18CNO);
			}

			$consulta->fecha_consulta = Utilidades::convertirFecha($consulta->P18FCO);
			$consulta->fecha_desde = Utilidades::convertirFecha($consulta->P18FDE);
			$consulta->fecha_hasta = Utilidades::convertirFecha($consulta->P18FHA);
			$consulta->fecha_vuelve = $consulta->P18DNO == 0 ? '' : Utilidades::convertirFecha($consulta->P18FTR);
			//$consulta->descripcion = $novp05->where('codigo', $consulta->tcode)->first()->descripcion;
		}

		$agente->cuit = Utilidades::convertirCuil($agente->cuit);

		$seccion = 'rrhh';

		return view('rrhh.agente', compact('agente', 'consultas', 'breadcrumb', 'seccion'));
	}

	public function crearConsulta($id_agente)
	{
		$breadcrumb = [
			'Inicio' => route('rrhh.index'),
			'Agente' => route('rrhh.agente', $id_agente),
			'Agregar novedad' => '#'
		];

		$Log = new Log();
        $Log->usuario = Auth::user()->Usuarios;  // o como lo tengas
        $Log->dni     = Auth::user()->dni;
        $Log->menu    = 'Asistencia - Solicitud de licencia';
        $Log->accion  = '';
        $Log->fecha   = date('Y-m-d H:i:s');
        $Log->save();

		$agente = Migweba::with(['periodos', 'familiares', 'dependencia'])->findOrFail($id_agente);
		// dd($agente);

		//$this->autorizarAgente($agente);

		$articulos = Novp05::with('secciones')
			->selectRaw('TRIM(codigo) as codigo, TRIM(descripcion) as descripcion')
			->where('A051DI','A')->get();
			/* ->where('A05SME', '!=', 'S') */
			

		$articulos = $this->limpiarArticulos($articulos, $agente);

		$agente->cuit = Utilidades::convertirCuil($agente->cuit);

		$seccion = 'rrhh';

		return view('rrhh.agente-consulta-crear', compact(
			'agente',
			'articulos',
			'breadcrumb',
			'seccion'
		));
	}

	public function guardarConsulta(Request $request, $agente)
	{
		$justifica = array_key_exists('justificar', $request->all());

		$indice = Indice::find('novp18')->first();

		if (!$indice) {
			$numero = 1;
		} else {
			$numero = (int)$indice->proximo;
		}

		$consulta = new SinFirma();
		$consulta->P18LEG = $agente;
		$consulta->P18NOV = $numero;
		$consulta->P18DAG = (int)$request->documento;
		$consulta->P18DEM = Auth::user()->dni;
		$consulta->P18CNO = trim($request->articulo);
		$consulta->P18FCO = Utilidades::stripFecha($request->fecha);
		$consulta->P18FNO = Utilidades::stripFecha($request->fecha);
		$consulta->P18DNO = $request->dias ? $request->dias : 0;
		$consulta->P18FDE = $request->fecha_desde ? Utilidades::stripFecha($request->fecha_desde) : 0;
		$consulta->P18FHA = $request->fecha_hasta ? Utilidades::stripFecha($request->fecha_hasta) : 0;
		$consulta->P18HCO = $request->hora . ':00';
		$consulta->P18JUS = 'Z';
		$consulta->P18HME = '';
		$consulta->P18SFC = '';
		$consulta->P18FTR = 0;
		$consulta->P18FTA = 0;
		$consulta->P18SCO = '';
		$consulta->P18SFD = 0;
		$consulta->P18SFH = 0;
		$consulta->P18SFA = 0;
		$consulta->P18HOR = 0;
		$consulta->P18SEQ = 0;
		$consulta->P18DEP = $request->dependencia;
		$consulta->P18FFI = 0;
		$consulta->P18HFI = 0;
		$consulta->P18LME = '';
		$consulta->P18FME = 0;
		$consulta->P18NOA = '';
		$consulta->P18NOC = '';
		$consulta->P18NFA = '';
		$consulta->P18ACE = '';
		$consulta->P18REC = '';
		$consulta->P18FRA = '';
		$consulta->P18OJE = '';
		$consulta->P18ONO = $request->observaciones;
		$consulta->P18LFI = '';
		$consulta->P18LCA = 'AUT';
		$consulta->P18CCO = $numero;
		$consulta->P18PAR = '';
		$consulta->P18SFT = '';
		$consulta->P18HDE = $request->hora_desde ? $request->hora_desde : '';
		$consulta->P18HHA = $request->hora_hasta ? $request->hora_hasta : '';
		$consulta->P18DOM = '';
		$consulta->P18OJF = '';
		$consulta->P18CGH = '';
		$consulta->P18USR = '';
		$consulta->P18ANO = substr($consulta->P18FDE, 0, 4);


		if (!$consulta->save()) {
			return back()->with('error', 'Hubo un error al guardar la consulta');
		}


		if ($request->hasFile('adjuntos')) // && $request->file('archivo')->isValid())
		{
			$prefijo = $agente . '_' . $numero . '_';

			foreach ($request->file('adjuntos') as $archivo) {
				$name = $prefijo . str_replace(' ', '_', strtolower($archivo->name()));
				$path = 'archivos/';
				$archivo->storeAs($path, $name);

				$adjunto = new Adjunto;
				$adjunto->legajo = $agente;
				$adjunto->novedad = $numero;
				$adjunto->llave = $agente . '_' . $numero;
				$adjunto->nombre = $name;
				$adjunto->usuario = 'AUT';
				$adjunto->save();
			}
		}

		// Actualizamos la tabla de indices
		if ($indice) {
			$indice->proximo = $numero + 1;
			$indice->save();
		}

		$Log = new Log();
        $Log->usuario = Auth::user()->Usuarios;  // o como lo tengas
        $Log->dni     = Auth::user()->dni;
        $Log->menu    = 'Asistencia - Solicitud de licencia';
        $Log->accion  = 'carga de novedad';
        $Log->fecha   = date('Y-m-d H:i:s');
        $Log->save();

		//shell_exec('sudo /var/www/html/script_subida/bajadasql_tablas_nuevo.sh novp18sme');
		//$res = FuncionJson::ejecutar("CALL NOVELISA PARM('          ')");

		return to_route('asistencia.index')->with('message', 'Se guardaron los datos correctamente');
	}

	public function verConsulta($id_agente, $id_consulta)
	{
		$agente = Migweba::findOrFail($id_agente);

		$this->autorizarAgente($agente);

		$consulta = Novp18::where('P18LEG', $id_agente)->where('P18NOV', $id_consulta)->firstOrFail();

		$breadcrumb = [
			'Inicio' => route('rrhh.index'),
			'Agente' => route('rrhh.agente', $id_agente),
			'Visualizar consulta' => '#'
		];

		$consulta->fecha = Utilidades::convertirFecha($consulta->P18FCO);
		$consulta->desde = $consulta->P18FDE == 0 ? '' : Utilidades::convertirFecha($consulta->P18FDE);
		$consulta->hasta = $consulta->P18FDE == 0 ? '' : Utilidades::convertirFecha($consulta->P18FHA);
		$consulta->dias = $consulta->P18DNO > 0 ? $consulta->P18DNO : '';
		$consulta->hora = Utilidades::convertirHora($consulta->P18HCO);
		$consulta->P18ONO = $consulta->P18ONO == 'null' ? '' : $consulta->P18ONO;

		$articulo = Novp05::where('codigo', $consulta->P18CNO)->first();

		$agente->cuit = Utilidades::convertirCuil($agente->cuit);

		$usuario = Utilidades::buscarAgente($consulta->P18DEM);

		$familiar = $consulta->P18NFA == '' ? null : Migwebf::where('fam_nro_doc', $consulta->P18NFA)->first();

		$seccion = 'rrhh';

		return view('rrhh.agente-consulta-ver', compact('agente', 'consulta', 'articulo', 'usuario', 'familiar', 'breadcrumb', 'seccion'));
	}

	public function editarConsulta($id_agente, $id_consulta)
	{
		$agente = Migweba::with(['periodos', 'familiares'])->findOrFail($id_agente);

		$this->autorizarAgente($agente);

		$consulta = SinFirma::where('P18LEG', $id_agente)->where('P18NOV', $id_consulta)->firstOrFail();
		$consulta->P18ONO = $consulta->P18ONO == 'null' ? '' : $consulta->P18ONO;

		$breadcrumb = [
			'Inicio' => route('rrhh.index'),
			'Agente' => route('rrhh.agente', $id_agente),
			'Modificar novedad' => '#'
		];

		$consulta->fecha = Utilidades::convertirFechaHtml($consulta->P18FCO);
		$consulta->desde = $consulta->P18FDE == 0 ? date('Y-m-d') : Utilidades::convertirFechaHtml($consulta->P18FDE);
		$consulta->hasta = $consulta->P18FDE == 0 ? date('Y-m-d') : Utilidades::convertirFechaHtml($consulta->P18FHA);
		$consulta->dias = $consulta->P18DNO > 0 ? $consulta->P18DNO : 1;
		$consulta->hora = Utilidades::convertirHora($consulta->P18HCO);

		$articulos = Novp05::with('secciones')
			->selectRaw('TRIM(codigo) as codigo, TRIM(descripcion) as descripcion')
			/* ->where('A05SME', '!=', 'S') */
			->get();

		$articulos = $this->limpiarArticulos($articulos, $agente);

		$diagnosticos = Diagnostico::orderBy('codigo')->get();

		$agente->cuit = Utilidades::convertirCuil($agente->cuit);

		$topes = Utilidades::obtenerTopes($id_agente);

		$usado = $topes['usado'];
		$topes = $topes['topes'];

		$seccion = 'rrhh';

		return view('rrhh.agente-consulta-editar', compact(
			'agente',
			'consulta',
			'articulos',
			'diagnosticos',
			'topes',
			'usado',
			'breadcrumb',
			'seccion'
		));
	}
	public function actualizarNovedad(Request $request)
	{
		// ACA SOLAMENTE VAMOS A RECIBIR ADJUNTOS
		// Asi que no hace falta procesar la novedad

		// Primero cargamos los que ya existen para 
		// ver que diferencias hay con el post
		$actuales = Adjunto::where('novedad', $request->novedad)
			->where('legajo', $request->legajo)->pluck('nombre')->toArray();

		// Armamos un array con lo que viene en el post
		$enviados = [];
		if ($request->hasFile('adjuntos')) {
			foreach ($request->file('adjuntos') as $archivo) {
				$enviados[] = $archivo->name();
			}
		}

		// Hacemos el diff para ver que agregar y eliminar
		$agregar = array_diff($enviados, $actuales);
		$eliminar = array_diff($actuales, $enviados);

		// Prefijo que usamos para agregar y eliminar
		$prefijo = $request->legajo . '_' . $request->novedad . '_';

		// Agregamos los adjuntos nuevos
		if ($request->hasFile('adjuntos')) {

			foreach ($request->file('adjuntos') as $archivo) {
				if (in_array($archivo->name(), $agregar)) {
					$name = $prefijo . str_replace(' ', '_', strtolower($archivo->name()));
					$path = 'archivos/';
					$archivo->storeAs($path, $name);

					$adjunto = new Adjunto;
					$adjunto->legajo = $request->legajo;
					$adjunto->novedad = $request->novedad;
					$adjunto->llave = $request->legajo . '_' . $request->novedad;
					$adjunto->nombre = $name;
					$adjunto->usuario = $_SESSION['user'];
					$adjunto->save();
				}
			}
		}

		// Eliminamos los que fueron borrados por el usuario (no estan en el post)
		foreach ($eliminar as $el) {
			Adjunto::where('legajo', $request->legajo)
				->where('novedad', $request->novedad)
				->where('nombre', $el)
				->delete();

			Storage::delete('archivos/' . $el);
		}

		return back();
	}


	public function actualizarConsulta(Request $request, $agente, $novedad)
	{
		$justifica = array_key_exists('justificar', $request->all());

		$consulta = SinFirma::findOrFail($novedad);
		$consulta->P18DAG = (int)$request->documento;
		$consulta->P18DEM = Utilidades::$usuarios[$_SESSION['user']]['dni'];
		$consulta->P18CNO = trim($request->articulo);
		$consulta->P18FCO = Utilidades::stripFecha($request->fecha);
		$consulta->P18FNO = Utilidades::stripFecha($request->fecha);
		$consulta->P18DNO = $request->dias ? $request->dias : 0;
		$consulta->P18FDE = $request->fecha_desde ? Utilidades::stripFecha($request->fecha_desde) : 0;
		$consulta->P18FHA = $request->fecha_hasta ? Utilidades::stripFecha($request->fecha_hasta) : 0;
		$consulta->P18HCO = $request->hora . ':00';
		$consulta->P18JUS = $justifica ? 's' : 'Z';
		$consulta->P18SCO = trim($request->articulo);
		$consulta->P18SFD = $request->fecha_desde ? Utilidades::stripFecha($request->fecha_desde) : 0;
		$consulta->P18SFH = $request->fecha_hasta ? Utilidades::stripFecha($request->fecha_hasta) : 0;
		$consulta->P18ONO = $request->observaciones;

		if (!$consulta->save()) {
			return back()->with('error', 'Hubo un error al guardar los datos');
		}

		//shell_exec('sudo /var/www/html/script_subida/bajadasql_tablas_nuevo.sh novp18sme');
		//$res = FuncionJson::ejecutar("CALL NOVELISA PARM('          ')");

		return back()->with('message', 'Se guardaron los cambios correctamente');
	}

	public function eliminarConsulta($agente, $novedad)
	{
		$consulta = SinFirma::where('P18LEG', $agente)
			->where('P18NOV', $novedad)
			->firstOrFail();

		if (!$consulta->delete()) {
			return back()->with('error', 'Hubo un error al eliminar la consulta');
		}

		return back()->with('message', 'Se eliminó la consulta correctamente');
	}

	// Funcion privada para obtener los topes segun codigo
	private function obtenerTopesConTipo($codigo)
	{
		$tabla_topes = Novp15::where('P15CNO', $codigo)
			->where('P15TOP', '!=', 0)
			->get()
			->toArray();

		$topes = [];
		$tipo_dias = 'L';

		foreach ($tabla_topes as $tope) {
			$codigo = trim($tope['P15CNO']);

			$topes[] = [
				'tipo' => $tope['P15PTO'],
				'valor' =>  (int)$tope['P15TOP'],
				'dias' => $tope['P15COR']
			];

			$tipo_dias = $tope['P15COR'];
		}

		return [$topes, $tipo_dias];
	}

	// Funcion privada para calcular dias totales de una novedad
	// Divide utilizando los dias laborales
	private function extraerDiasTotales($desde, $hasta)
	{
		$result = [];
		$publicHolidays = ['01-01', '04-02', '12-25'];
		$workSat = false;

		for ($i = $desde; $i <= $hasta; $i = strtotime("+1 day", $i)) {
			$day =  date("w", $i);
			$mmgg = date('m-d', $i);
			$mm = date('m', $i);
			$yy = date('Y', $i);

			if ($day != 0 && !in_array($mmgg, $publicHolidays) && !($day == 6 && $workSat == false)) {
				$result['laborales']['total'] += 1;
				$result['laborales']['anual'][$yy] += 1;
				$result['laborales']['mensual'][$yy][$mm] += 1;
			}

			$result['totales']['total'] += 1;
			$result['totales']['anual'][$yy] += 1;
			$result['totales']['mensual'][$yy][$mm] += 1;
		}

		return $result;
	}

	// Funcion privada para verificar el día anterior al inicio de la novedad
	// y el dia siguiente al fin de la novedad contra una novedad existente
	// Sirve para evitar trampas en topes de dias corridos, por ejemplo
	// que un usuario cargue 2 licencias por vacaciones salteando el fin de semana
	private function verificarDiasCorridos($existente, $desde, $hasta)
	{
		// Si la fecha desde solicita es el dia posterior a la novedad 
		// retornamos ok ya que no hace falta validar
		if ((int)$desde == (int)$existente['P18FHA'] + 1) {
			return 0;
		}

		// Si la fecha hasta solicita es el dia anterior a la novedad 
		// retornamos ok ya que no hace falta validar
		if ((int)$hasta == (int)$existente['P18FDE'] - 1) {
			return 0;
		}

		// Si los rangos de fecha se pisan, devolvemos error
		// ya que las novedades de dias corridos no pueden hacrlo
		if (($existente['P18FDE'] <= $desde && $existente['P18FHA'] >= $desde)
			|| ($existente['P18FDE'] <= $hasta && $existente['P18FHA'] >= $hasta)
			|| ($existente['P18FDE'] > $desde && $existente['P18FHA'] < $hasta)
		) {
			return 1;
		}

		// Buscamos el proximo dia habil de la novedad
		// Si coincide con la fecha "desde" solicitada retornamos error
		$inicial = strtotime($existente['P18FHA']);

		$done = false;
		$publicHolidays = ['01-01', '04-02', '12-25'];
		$workSat = false;
		$proximo = strtotime("+1 day", $inicial);

		while (!$done) {
			$day =  date("w", $proximo);
			$mmgg = date('m-d', $proximo);
			if ($day != 0 && !in_array($mmgg, $publicHolidays) && !($day == 6 && $workSat == false)) {
				$done = true;
			} else {
				$proximo = strtotime("+1 day", $proximo);
			}
		}

		if (date('Ymd', $proximo) == $desde) {
			return 2;
		}

		// Buscamos el dia habil anterior de la novedad
		// Si coincide con la fecha "hasta" solicitada retornamos error
		$inicial = strtotime($hasta);

		$done = false;
		$publicHolidays = ['01-01', '04-02', '12-25'];
		$workSat = false;
		$proximo = strtotime("+1 day", $inicial);

		while (!$done) {
			$day =  date("w", $proximo);
			$mmgg = date('m-d', $proximo);
			if ($day != 0 && !in_array($mmgg, $publicHolidays) && !($day == 6 && $workSat == false)) {
				$done = true;
			} else {
				$proximo = strtotime("+1 day", $proximo);
			}
		}

		if (date('Ymd', $proximo) == $existente['P18FDE']) {
			return 2;
		}

		// Todo perfecto
		return 0;
	}

	// Funcion privada para verificar una restriccion
	// Se utiliza en verificarRestricciones()
	private function verificarRestriccion($estructura, $restricciones, $campos)
	{
		//dump("Verificando", $estructura, $restricciones, $campos);

		/* 
		ESTA PARTE VERIFICA CAMPOS SIN USAR ESTRUCTURA
		(SOLAMENTE COMPARA UN CAMPO DE LA NOVEDAD CARGADA CONTRA UN VALOR)
		SE SACA DE LAS OPCIONES YA QUE NO TIENE MUCHO SENTIDO
		PERO QUIZAS SIRVA MAS ADELANTE PARA ALGUNA NOVEDAD ESPECIFICA

		if ($restriccion->estructura == "ninguna") {
			//dump("Comparando", $restriccion->toArray());
			if ($restriccion->comparacion == "=") {
				return $campos[$restriccion->campo] == $restriccion->valor_entrada;
			} elseif ($restriccion->comparacion == "<") {
				return $campos[$restriccion->campo] < $restriccion->valor_entrada;
			} elseif ($restriccion->comparacion == "<=") {
				return $campos[$restriccion->campo] <= $restriccion->valor_entrada;
			} elseif ($restriccion->comparacion == ">") {
				return $campos[$restriccion->campo] < $restriccion->valor_entrada;
			} elseif ($restriccion->comparacion == ">=") {
				return $campos[$restriccion->campo] < $restriccion->valor_entrada;
			} elseif ($restriccion->comparacion == "!=") {
				return $campos[$restriccion->campo] != $restriccion->valor_entrada;
			}
		} else { */

		// Construimos y ejecutamos la query
		// Si no trae resultados es porque no se pudo validar
		$query = DB::table('sv_usrp' . strtolower($estructura))
			->where($estructura . 'A01', $campos['P18LEG']);

		// Agregamos un WHERE para cada restriccion
		foreach ($restricciones as $restriccion) {
			if ($restriccion['campo_entrada'] == '') {
				$query = $query->where(
					$restriccion['estructura'] . $restriccion['campo'],
					$restriccion['comparacion'],
					$restriccion['valor_entrada']
				);
			} else {
				$val =  $campos[$restriccion['campo_entrada']];
				if ($restriccion['valor_entrada'] != '') {
					$val = date($restriccion['valor_entrada'], strtotime($val));
				}
				$query = $query->where(
					$restriccion['estructura'] . $restriccion['campo'],
					$restriccion['comparacion'],
					$val
				);
			}
		}

		$result = $query->count();

		//}

		return $result > 0;
	}

	// Funcion privada para verificar las restricciones
	// Las mismas se encuentran en la tabla novp05_restricciones
	private function verificarRestricciones($agente, $codigo, $desde, $hasta, $dependencia)
	{
		$campos = [
			"P18LEG" => $agente,
			"P18CNO" => $codigo,
			"P18FDE" => $desde,
			"P18FHA" => $hasta,
			"P18DEP" => $dependencia,
			"P18LCA" => $_SESSION['user']
		];

		$restricciones = Restriccion::where('novedad', $codigo)->get();

		// Antes de verificar unificamos las estructuras
		// Para vericar varias condiciones sobre la misma tabla y registro
		$datos = [];
		foreach ($restricciones as $rest) {
			$datos[$rest->estructura][] = $rest->toArray();
		}

		foreach ($datos as $estructura => $restricciones) {
			$res = $this->verificarRestriccion($estructura, $restricciones, $campos);

			if (!$res) {
				return [
					'error' => true,
					'mensaje' => 'Los datos ingresados no cumplen con las condiciones establecidas'
				];
			}
		}

		return [
			'error' => false
		];
	}

	public function verificarNovedad($agente, $codigo, $desde, $hasta, $dependencia = null)
	{
		$codigo = str_replace('___', '/', $codigo);
		$agente = (int)$agente;
		$desde = (int)$desde;
		$hasta = (int)$hasta;
		$dependencia = trim($dependencia);

		$fdesde = strtotime($desde);
		$fhasta = strtotime($hasta);

		// Primero verificamos las restricciones
		$res = $this->verificarRestricciones($agente, $codigo, $desde, $hasta, $dependencia);

		if ($res['error']) {
			return response([
				'error' => $res['mensaje']
			], 200);
		}


		// Generamos un array con los dias solicitados
		// divididos por año y mes para poder verificar los topes
		$array_solicitado = $this->extraerDiasTotales($fdesde, $fhasta);

		// Cargamos los topes de la novedad a guardar
		list($topes, $tipo_dias) = $this->obtenerTopesConTipo($codigo);

		// Verificamos que no se pase del tope de esa novedad
		// Usamos la tabla de novedades_cargadas para ir descontando
		// Si el articulo no tiene topes omitimos esta verificacion
		if (count($topes)) {

			// Cargamos las novedaes que tiene el agente con el mismo articulo
			$novedades_cargadas = DB::select(
				'SELECT u.* FROM
				(SELECT P18NOV, P18CNO, P18FDE, P18FHA, P18LEG, P18JUS, P18DNO
				FROM sip400_bronovp182
				UNION SELECT P18NOV, P18CNO, P18FDE, P18FHA, P18LEG, P18JUS, P18DNO
				FROM novp18_sinfirma) AS u
				WHERE u.P18LEG = ? AND u.P18JUS != ? AND u.P18CNO = ?',
				[$agente, 'o', $codigo]
			);

			$novedades_cargadas = collect($novedades_cargadas);

			// Cargamos los dias solicitados en un array para tener punto de partida
			// Utilizamos otro array con los mismos valores, en el cual vamos a ir sumando
			// los dias que ya fueron usados segun la lista de novedades cargadas
			$solicitado = $tipo_dias == 'H' ? $array_solicitado['laborales'] : $array_solicitado['totales'];
			$contador = $solicitado;

			// Recorremos las novedades cargadas para sumar
			foreach ($topes as $tope) {

				// Tope de dias corridos, verificamos al inicio de la funcion
				// ya que si no coincide no es necesario ver la cantidad de días

				if ($tope['dias'] == 'C') {
					foreach ($novedades_cargadas as $nov) {

						// Respuesta de verificarDiasCorridos():
						// 0 - Todo bien
						// 1 - Las fechas se pisan
						// 2 - No son dias corrridos
						$res = $this->verificarDiasCorridos($nov, $desde, $hasta);

						if ($res != 0) {
							if ($res == 1) {
								$e = 'Error: Las fechas solicitadas superponen el rango de fechas de una novedad existente';
							} elseif ($res == 2) {
								$e = 'Error: las fechas solicitadas deben ser dias corridos que coincidan con las novedades ya cargadas';
							}

							return response([
								'error' => $e,
								'novedad' => $nov
							], 200);
						}
					}
				}

				if ($tope['tipo'] == 'MA') {
					if ($solicitado['total'] > $tope['valor']) {
						return response([
							'error' => 'La cantidad de días solicitados sobrepasa el tope máximo para el articulo seleccionado',
							'solicitado' => $solicitado['total'],
							'tope' => $tope['valor']
						], 200);
					}
				}

				if ($tope['tipo'] == 'MI') {
					if ($solicitado['total'] < $tope['valor']) {
						return response([
							'error' => 'La cantidad de días solicitados es menor al mínimo establecido para el articulo seleccionado',
							'solicitado' => $solicitado['total'],
							'tope' => $tope['valor']
						], 200);
					}
				}

				if ($tope['tipo'] == 'ME') {
					foreach ($novedades_cargadas as $nov) {
						$fstart = strtotime($nov['P18FDE']);
						$fend = strtotime($nov['P18FHA']);

						$dias_cargados = $this->extraerDiasTotales($fstart, $fend);

						$cargado = $tipo_dias == 'H' ? $dias_cargados['laborales'] : $dias_cargados['totales'];

						foreach (array_keys($cargado['mensual']) as $anio) {
							foreach ($cargado['mensual'][$anio] as $mes => $valor) {
								$contador['mensual'][$anio][$mes] += $valor;

								if ($contador['mensual'][$anio][$mes] > $tope['valor']) {
									return response([
										'error' => 'La cantidad de días solicitados sobrepasa el tope mensual para el articulo seleccionado',
										'solicitado' => $solicitado['mensual'][$anio][$mes] . ' día(s) para el mes ' . $mes,
										'cargado' => ($contador['mensual'][$anio][$mes] - $solicitado['mensual'][$anio][$mes]) . ' días para el mes ' . $mes,
										'tope' => $tope['valor']
									], 200);
								}
							}
						}
					}
				}

				if ($tope['tipo'] == 'AN') {
					foreach ($novedades_cargadas as $nov) {
						$fstart = strtotime($nov['P18FDE']);
						$fend = strtotime($nov['P18FHA']);

						$dias_cargados = $this->extraerDiasTotales($fstart, $fend);

						$cargado = $tipo_dias == 'H' ? $dias_cargados['laborales'] : $dias_cargados['totales'];

						foreach ($cargado['anual'] as $anio => $valor) {
							$contador['anual'][$anio] += $valor;

							if ($contador['anual'][$anio] > $tope['valor']) {
								return response([
									'error' => 'La cantidad de días solicitados sobrepasa el tope anual para el articulo seleccionado',
									'solicitado' => $solicitado['anual'][$anio] . ' día(s) para el año ' . $anio,
									'cargado' => ($contador['anual'][$anio] - $solicitado['anual'][$anio]) . ' días para el año ' . $anio,
									'tope' => $tope['valor']
								], 200);
							}
						}
					}
				}

				if ($tope['tipo'] == 'TO') {

					foreach ($novedades_cargadas as $nov) {
						$fstart = strtotime($nov['P18FDE']);
						$fend = strtotime($nov['P18FHA']);

						$dias_cargados = $this->extraerDiasTotales($fstart, $fend);

						$cargado = $tipo_dias == 'H' ? $dias_cargados['laborales'] : $dias_cargados['totales'];

						$contador['total'] += $cargado['total'];

						if ($contador['total'] > $tope['valor']) {
							return response([
								'error' => 'La cantidad de días solicitados sobrepasa el tope total para el articulo seleccionado',
								'solicitado' => $solicitado['total'] . ' día(s)',
								'cargado' => ($contador['total'] - $solicitado['total']) . ' días',
								'tope' => $tope['valor']
							], 200);
						}
					}
				}
			}
		}

		// Buscamos el articulo en la tabpdat2 para ver si el articulo
		// puede anular otras novedades o no se puede cargar
		$cargado = Tabpdat2::where('TABCOD', 'NSM')->where('TABITE', $codigo)->first();

		if (!$cargado) {
			return response([
				'error' => 'Error: hubo un problema al verificar la novedad. Contactese con soporte.'
			], 200);
		}

		// No existen datos indicando si la novedad puede anular otras o no se puede cargar
		// Por lo tanto permitimos guardar incluso si es una novedad repetida
		if ($cargado->TABNUM == 0) {
			return response([
				'message' => 'ok'
			], 200);
		}

		// Cargamos todas las novedades que tiene el agente
		// durante las fechas solicitadas para ver si hay novedades
		// y si es el caso, verificamos que las mismas puedan anularse
		$tabla_usado = DB::select(
			'SELECT u.*, nr_infinite_tabpdat2.TABNUM  FROM
			(SELECT P18NOV, P18CNO, P18FDE, P18FHA, P18LEG, P18JUS
			FROM sip400_bronovp182
			UNION SELECT P18NOV, P18CNO, P18FDE, P18FHA, P18LEG, P18JUS
			FROM novp18_sinfirma) AS u
			LEFT JOIN nr_infinite_tabpdat2 ON nr_infinite_tabpdat2.TABITE = TRIM(LEADING "0" FROM u.P18CNO) 
			AND nr_infinite_tabpdat2.TABCOD = ?
			WHERE u.P18LEG = ? 
			AND u.P18JUS != ? 
			AND ((u.P18FDE <= ? AND u.P18FHA >= ?) 
			OR (u.P18FDE <= ? AND u.P18FHA >= ?) 
			OR (u.P18FDE > ? AND u.P18FHA < ?))',
			['NSM', $agente, 'o', $desde, $desde, $hasta, $hasta, $desde, $hasta]
		);

		// Generamos un array con los datos de novedades
		// existentes durante el rango de fechas solicitado
		$existentes = [];
		foreach ($tabla_usado as $usado) {
			$result = json_decode($usado, true);
			if ($result['TABNUM'] != 0) {
				$existentes[$result['P18NOV']] = trim($result['P18CNO']);
			}
		}

		// Si hay novedades generamos la respuesta de error
		if (count($existentes) > 0) {

			if (count($existentes) == 1) {
				return response([
					'error' => 'El agente tiene cargada la novedad ' . reset(array_keys($existentes)) .
						' con el artículo ' . reset(array_values($existentes))
				], 200);
			}

			$lista = '';
			$count = 1;

			foreach (array_keys($existentes) as $item) {
				if ($count == 1) $lista .= $item;
				elseif ($count == count($existentes)) $lista .= ' y ' . $item;
				else $lista .= ', ' . $item;
				$count++;
			}

			return response([
				'error' => 'El agente tiene cargadas las novedades ' . $lista
			], 200);
		}

		return response([
			'message' => 'ok'
		], 200);
	}
}
