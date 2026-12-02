<?php

/*
SE AGREGO LA OPCION DE PROCESAR DISTINTAS TABLAS DESDE DISTINTOS SERVIDORES.
ESTE PROCESO TAMBIEN ARGEGA UN TABLERO INTEGRADOR A LA PANTALLA PRINCIPAL
PARA PODER SUMAR LOS DATOS DEL RESTO DE LOS SERVIDORES EN UNO.
LOS TABLEROS QUE SE ENVIAN EN EL POST PARA PROCESAR PUEDEN SER LOS SIGUIENTES:

'resultado'     Este se usa al procesar una tabla unica
                Es la opcion que se usa por defecto en el tablero normal
                
'0'             Este es el tablero integrador que al usarse
                Procesa todos los tableros integrados y suma los totales

'x'             Esta x se reemplaza por la key que figura en reposv.php
                Se utiliza para obtener datos de un tablero integrado

*/

class HomeController extends Controller
{
    public $config;
    public $encabezados_agregados;

    private $situaciones_particulares = [];

    public function __construct()
    {
        $this->config = config('reposv');
    }

    private function limpiarArchivos()
    {
        $path = Storage::path('public/');
        $actual = date("Ymd");
        $archivos = scandir($path);

        foreach ($archivos as $file) {
            if (is_file($path . $file)) {
                $mod_date = date("Ymd", filemtime($path . $file));
                //dump($file . "::" . $mod_date . ":" . $actual);
                if ($actual > $mod_date && substr($file, 8) != "default_") {
                    //dump("Eliminando " . $file);
                    Storage::delete('public/' . $file);
                } /* else {
                    dump("Actual " . $path . $file);
                } */
            }
        }
    }

    public function getData($periodo, $situacion = null)
    {
        //dd($periodo, $situacion);
        //unset($_SESSION['data']);
        if (
            isset($_SESSION['data']) && $_SESSION['data']['periodo'] == $periodo
            /* && $_SESSION['data']['situacion_personal'] == $situacion */
        ) {
            return response($_SESSION['data']);
        }

        if (!$situacion) {
            $situacion = $_SESSION['resultado']['sel_situacion_personal'];

            if (!$situacion) {
                $situacion = 'activo';
            }
        }
        //dd($periodo, $situacion);

        $respuesta = [
            'periodo' => $periodo,
            'tipos_planta' => DatosService::getTiposPlanta($periodo),
            'dependencias' => DatosService::getDependencias($periodo),
            'niveles_estudio' => DatosService::getNivelesEstudio($periodo),
            'niveles_estudio_mayor' => DatosService::getNivelesEstudioMayor($periodo),
            'grupos_liquidacion' => DatosService::getGruposLiquidacion($periodo),
            'secretarias' => DatosService::getSecretarias($periodo),
            'subsecretarias' => DatosService::getSubsecretarias($periodo),
            'dir_generales' => DatosService::getDireccionesGenerales($periodo),
            'ubicacion2' => DatosService::getUbicacion2($periodo),
            'ubicacion3' => DatosService::getUbicacion3($periodo),
            'total_agentes' => DatosService::getTotalAgentes($periodo, null, $situacion),
            'situacion_personal' => $situacion
        ];

        //dd($respuesta);

        $_SESSION['data'] = $respuesta;

        return response($respuesta);
    }


    private function revisarSituacionParticular($legajo, $valores, $anio)
    {
        if (!isset($this->situaciones_particulares[$legajo])) {
            return $valores;
        }

        $res = [];

        for ($i = 1; $i <= 12; $i++) {
            if ($valores['justificado'] == '') {
                $mes = $anio . str_pad($i, 2, '0', STR_PAD_LEFT);

                if (
                    $mes >= $this->situaciones_particulares[$legajo]['desde']
                    && $mes <= $this->situaciones_particulares[$legajo]['hasta']
                ) {
                    $res[$i] = [
                        'porcentaje' => $valores[$i]['porcentaje'],
                        'justificado' => 'SPART',
                        'color' => $valores[$i]['color']
                    ];
                } else {
                    $res[$i] = $valores[$i];
                }
            }
        }

        return $res;
    }
    public function getAgentes($periodo)
    {
        if (
            !isset($_SESSION['resultado'])
            || $_SESSION['resultado']['periodo'] != $periodo
            || count($_SESSION['resultado']['legajos']) == 0
        ) {
            return response([]);
        }

        $dependencias = [];

        foreach ($_SESSION['data']['dependencias'] as $d) {
            $dependencias[$d['value']] = $d['text'];
        }

        $respuesta = [];

        $datos = DB::table($periodo, 'BI');

        if (isset($_SESSION['last_query'])) {
            $datos = unserialize($_SESSION['last_query']);
        }

        $datos = $datos->whereIn($this->config['columnas']['legajo'], $_SESSION['resultado']['legajos']);

        $buscar = request()->buscar;
        $buscar = str_replace('"', "", trim($buscar));

        if ($buscar != '') {
            $datos = $datos->whereAny(
                [$this->config['columnas']['legajo'], $this->config['columnas']['dni'], $this->config['columnas']['nombre']],
                'LIKE',
                '%' . $buscar . '%'
            );
        }

        $datos = $datos->limit(50);

        $datos = DB::select($datos->toPlainSql());

        $leg_cumplimiento = [];

        foreach ($datos as $d) {
            $item = [];
            foreach ($this->config['preview'] as $key => $val) {
                $item[$val]  = trim($d->$key);
            }

            $leg_cumplimiento[] = $d->{$this->config['columnas']['legajo']};
            $respuesta['preview'][] = $item;

            # Nueva imagen: datos adicionales para el panel "Ver datos" del agente
            $respuesta['extra'][intval($d->{$this->config['columnas']['legajo']})] = $this->datosExtraAgente($d);
        }


        # Datos para cumplimiento horario
        $periodo = $_SESSION['resultado']['periodo'];
        $hanio = intval(date('Y'));

        if ($periodo != 'qrydatosbi') {
            $hanio = substr($periodo, -4);
            $hanio = 2000 + intval(substr($hanio, 0, 2));
        }

        $cregistros = DB::table('horas_trabajadas')
            ->whereIn('legajo', $leg_cumplimiento)
            ->where('anio', $hanio)
            ->get();

        foreach ($cregistros as $cregistro) {
            $color = '#a9f7a9';
            if (intval($cregistro->cumplimiento) < 75) $color = '#ffff71';
            if (intval($cregistro->cumplimiento) < 50) $color = '#ff8b8b';

            $justificado = '';
            if ($cregistro->dias_novedades > 0 && $cregistro->cumplimiento < 100) {
                $justificado = 'JUST';
            } elseif ($cregistro->reduccion > 0) {
                $justificado = 'REDUC';
            }

            $cumplimiento[$cregistro->legajo][$cregistro->mes] = [
                'porcentaje' => intval($cregistro->cumplimiento),
                'justificado' => $justificado,
                'color' => $color
            ];
        }

        foreach ($respuesta['preview'] as $key => $item) {
            $legajo = intval($item['LEGAJO']);
            $datos_cumplimiento = [];
            for ($i = 1; $i <= 12; $i++) {
                $datos_cumplimiento[$i] = isset($cumplimiento[$legajo][$i]) ? $cumplimiento[$legajo][$i] : [
                    'porcentaje' => 0,
                    'justificado' => '',
                    'color' => 'transparent'
                ];
            }
            $respuesta['cumplimiento'][$legajo] = $datos_cumplimiento;
            $respuesta['dependencias'][$legajo] = $dependencias[$item['DEPENDENCIA']];
        }

        $desdesp = '2' . substr($hanio, -2) . '0101';
        $hastasp = '2' . substr($hanio, -2) . '1231';
        $sit_particular = [];

        $cregistros = DB::table('sv_usrps37')
            ->whereIn('S37A01', $leg_cumplimiento)
            ->where('S37U47', '<=', $desdesp)
            ->where('S37T03', '>=', $hastasp)
            ->where('S37J78', '!=', 'ATL')
            ->get();

        foreach ($cregistros as $s) {
            $this->situaciones_particulares[$s->S37A01] = [
                'desde' => '20' . substr(substr($s->S37U47, -6), 0, 4),
                'hasta' => '20' . substr(substr($s->S37T03, -6), 0, 4)
            ];
        }

        foreach ($respuesta['cumplimiento'] as $legajo => $valores) {
            $respuesta['cumplimiento'][$legajo] = $this->revisarSituacionParticular($legajo, $valores, $hanio);
        }

        return response($respuesta);
    }

    // Esta ruta sirve para avisar a la app que vamos a
    // ecesitar filtrar por dependencias todos los usuarios
    public function porDependencia()
    {
        unset($_SESSION['resultado']);
        unset($_SESSION['arbol']);
        unset($_SESSION['data']);
        unset($_SESSION['filtrar_usuario']);
        unset($_SESSION['filtrar_dependencias']);
        unset($_SESSION['filtrar_dependencias_array']);

        $key = isset($_GET['key']) ? $_GET['key'] : null;

        if (!$key) {
            die("ACCESO NO AUTORIZADO");
        }

        $decoded = base64_decode($key);
        $usersolo = substr($decoded, 0, 6);

        if ($usersolo == 'SIPADM') {
            //return to_route('index');
            return $this->index();
        }

        $res = DB::select("SELECT * FROM sv_usrpr03 WHERE R03X98 = '$usersolo'");

        if (count($res) == 0) {
            die("ACCESO NO AUTORIZADO");
        }

        $res = reset($res);
        $usuario = $res->R03A01;
        $_SESSION['filtrar_usuario'] = $usuario;

        $res = DB::select("SELECT * FROM sv_usrpp30 WHERE P30A01 = $usuario");

        $dependencias = [];
        $dependenciasa = [];

        foreach ($res as $r) {
            $dependencias[] = "'" . $r->P30V72 . "'";
            $dependenciasa[] = $r->P30V72;
        }

        if (count($dependencias) == 0) {
            die("ACCESO NO AUTORIZADO");
        }

        $_SESSION['filtrar_dependencias'] = implode(', ', $dependencias);
        $_SESSION['filtrar_dependencias_array'] = $dependenciasa;

        //dd($_SESSION);

        //return to_route('index');
        return $this->index();
    }

    private function reestructurarArbol($arbol)
    {
        dump($arbol);
        foreach ($arbol as $keys => $secretaria) {
            if (isset($secretaria['subsecretarias'])) {

                foreach ($secretaria['subsecretarias'] as $keyss => $subsecretaria) {

                    if (isset($subsecretaria['direcciones'])) {
                        dump("Analizando subsecretaria: " . $keyss);

                        foreach ($subsecretaria['direcciones'] as $keydg => $dir_general) {
                            if (isset($dir_general['dependencias'])) {
                                /* dump("Analizando direccion: " . $keydg);
                                if ($keydg == $keys) {
                                    dump("Moviendo direccion " . $keydg . " a organismo");
                                    $arbol[$keydg] = $dependencia;
                                    //$arbol[$keydg]['tipo'] = 'dir_general';
                                } elseif ($keyd == $keyss) {
                                    dump("Moviendo direccion " . $keydg . " a secretaria");
                                    $arbol[$keys]['subsecretarias'][$keydg] = $dependencia;
                                    //$arbol[$keys]['subsecretarias'][$keyd]['tipo'] = 'dir_general';
                                } */

                                foreach ($dir_general['dependencias'] as $keyd => $dependencia) {
                                    dump("Analizando dependencia: " . $keydg);
                                    if ($keyd == $keys) {
                                        dump("Moviendo dependencia " . $keyd . " a organismo");
                                        $arbol[$keyd][] = $dependencia;
                                        //$arbol[$keyd]['tipo'] = 'dependencia';
                                    } elseif ($keyd == $keyss) {
                                        dump("Moviendo dependencia " . $keyd . " a secretaria");
                                        $arbol[$keys]['subsecretarias'][$keyd][] = $dependencia;
                                        //$arbol[$keys]['subsecretarias'][$keyd]['tipo'] = 'dependencia';
                                    } elseif ($keyd == $keydg) {
                                        dump("Moviendo dependencia " . $keyd . " a subsecretaria");
                                        $arbol[$keys]['subsecretarias'][$keyss]['direcciones'][$keyd][] = $dependencia;
                                        //$arbol[$keys]['subsecretarias'][$keyss]['direcciones'][$keyd]['tipo'] = 'dependencia';
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return $arbol;
    }


    public function index()
    {
        /* if (isset($_GET['periodo']) && isset($_SESSION['resultado'])) {
            if ($_SESSION['resultado']['periodo'] != $_GET['periodo']) {
                unset($_SESSION['resultado']);
                unset($_SESSION['data']);
                unset($_SESSION['arbol']);
            }
        } */

        //dd($_SESSION);
        $this->limpiarArchivos();

        if (isset($_SESSION['resultado'])) {
            $data = $_SESSION['resultado'];
            $arbol = $_SESSION['arbol'];
        }

        // Forzamos la carga de los datos si no hay sesion
        else {
            $_GET['periodo'] = isset($_GET['periodo']) ? $_GET['periodo'] : 'qrydatosbi';
            $_GET['situacion_personal'] = 'activo';
            $_GET['tablero'] = 'resultado';
            $_GET['edad'] = '0,99';
            $_GET['antiguedad'] = '0,80';
            $_GET['remuneracion'] = '0,50000000';

            $req = new Request();
            $req->generate();

            return $this->procesar($req);
        }

        $seleccionado = [
            'secretarias' => [],
            'subsecretarias' => [],
            'dir_generales' => [],
            'dependencias' => []
        ];

        if (count($_SESSION['resultado']['sel_secretarias']) != count($_SESSION['data']['secretarias'])) {
            $seleccionado['secretarias'] = $_SESSION['resultado']['sel_secretarias'];
        }

        if (count($_SESSION['resultado']['sel_subsecretarias']) != count($_SESSION['data']['subsecretarias'])) {
            $seleccionado['subsecretarias'] = $_SESSION['resultado']['sel_subsecretarias'];
        }

        if (count($_SESSION['resultado']['sel_dir_general']) != count($_SESSION['data']['dir_generales'])) {
            $seleccionado['dir_generales'] = $_SESSION['resultado']['sel_dir_general'];
        }

        if (count($_SESSION['resultado']['sel_dependencias']) != count($_SESSION['data']['dependencias'])) {
            $seleccionado['dependencias'] = $_SESSION['resultado']['sel_dependencias'];
        }

        $config = $this->config;

        return view('index', compact('data', 'arbol', 'config', 'seleccionado'));
    }

    public function getDataTablero($tablero, $periodo)
    {
        //unset($_SESSION['data_' . $tablero]);

        if (isset($_SESSION['data_' . $tablero]) && $_SESSION['data_' . $tablero]['periodo'] == $periodo) {
            return response($_SESSION['data_' . $tablero]);
        }

        if ($tablero == "0") {

            $respuesta = [];
            $respuesta['tablero'] = $tablero;
            $respuesta['periodo'] = $periodo;
            $respuesta['tipos_planta'] = [];
            $respuesta['dependencias'] = [];
            $respuesta['niveles_estudio'] = [];
            $respuesta['niveles_estudio_mayor'] = [];
            $respuesta['grupos_liquidacion'] = [];
            $respuesta['secretarias'] = [];
            $respuesta['subsecretarias'] = [];
            $respuesta['dir_generales'] = [];
            $respuesta['ubicacion2'] = [];
            $respuesta['ubicacion3'] = [];
            $respuesta['total_agentes'] = 0;

            foreach (array_keys($this->config['tableros']) as $tab) {
                if ($tab != 0) {

                    foreach (DatosService::getTiposPlanta($periodo, $tab) as $item) {
                        if (!in_array($item, $respuesta['tipos_planta'])) {
                            $respuesta['tipos_planta'][] = $item;
                        }
                    }

                    foreach (DatosService::getDependencias($periodo, $tab) as $item) {
                        if (!in_array($item, $respuesta['dependencias'])) {
                            $respuesta['dependencias'][] = $item;
                        }
                    }

                    foreach (DatosService::getNivelesEstudio($periodo, $tab) as $item) {
                        if (!in_array($item, $respuesta['niveles_estudio'])) {
                            $respuesta['niveles_estudio'][] = $item;
                        }
                    }

                    foreach (DatosService::getNivelesEstudioMayor($periodo, $tab) as $item) {
                        if (!in_array($item, $respuesta['niveles_estudio_mayor'])) {
                            $respuesta['niveles_estudio_mayor'][] = $item;
                        }
                    }

                    foreach (DatosService::getGruposLiquidacion($periodo, $tab) as $item) {
                        if (!in_array($item, $respuesta['grupos_liquidacion'])) {
                            $respuesta['grupos_liquidacion'][] = $item;
                        }
                    }

                    foreach (DatosService::getSecretarias($periodo, $tab) as $item) {
                        if (!in_array($item, $respuesta['secretarias'])) {
                            $respuesta['secretarias'][] = $item;
                        }
                    }

                    foreach (DatosService::getSubsecretarias($periodo, $tab) as $item) {
                        if (!in_array($item, $respuesta['subsecretarias'])) {
                            $respuesta['subsecretarias'][] = $item;
                        }
                    }

                    foreach (DatosService::getDireccionesGenerales($periodo, $tab) as $item) {
                        if (!in_array($item, $respuesta['dir_generales'])) {
                            $respuesta['dir_generales'][] = $item;
                        }
                    }

                    foreach (DatosService::getUbicacion2($periodo, $tab) as $item) {
                        if (!in_array($item, $respuesta['ubicacion2'])) {
                            $respuesta['ubicacion2'][] = $item;
                        }
                    }

                    foreach (DatosService::getUbicacion3($periodo, $tab) as $item) {
                        if (!in_array($item, $respuesta['ubicacion3'])) {
                            $respuesta['ubicacion3'][] = $item;
                        }
                    }

                    $respuesta['total_agentes'] += DatosService::getTotalAgentes($periodo, $tab);
                }
            }

            //echo "<pre>";
            //print_r($respuesta);
            //die();

            $_SESSION['data_' . $tablero] = $respuesta;

            return response($respuesta);
        }

        $respuesta = [
            'tablero' => $tablero,
            'periodo' => $periodo,
            'tipos_planta' => DatosService::getTiposPlanta($periodo, $tablero),
            'dependencias' => DatosService::getDependencias($periodo, $tablero),
            'niveles_estudio' => DatosService::getNivelesEstudio($periodo, $tablero),
            'niveles_estudio_mayor' => DatosService::getNivelesEstudioMayor($periodo, $tablero),
            'grupos_liquidacion' => DatosService::getGruposLiquidacion($periodo, $tablero),
            'secretarias' => DatosService::getSecretarias($periodo, $tablero),
            'subsecretarias' => DatosService::getSubsecretarias($periodo, $tablero),
            'dir_generales' => DatosService::getDireccionesGenerales($periodo, $tablero),
            'ubicacion2' => DatosService::getUbicacion2($periodo, $tablero),
            'ubicacion3' => DatosService::getUbicacion3($periodo, $tablero),
            'total_agentes' => DatosService::getTotalAgentes($periodo, $tablero)
        ];

        $_SESSION['data_' . $tablero] = $respuesta;

        return response($respuesta);
    }

    public function tablero()
    {
        $this->limpiarArchivos();

        $config = $this->config;

        $tableros = $this->config['tableros'];

        //dd($_SESSION);

        foreach (array_keys($tableros) as $tablero) {

            if (isset($_SESSION['resultado_' . $tablero])) {
                $data[$tablero] = $_SESSION['resultado_' . $tablero];
            } else {
                $data[$tablero] = [
                    'periodo' => 'qrydatosbi',
                    'periodos' => DatosService::getPeriodos($tablero),
                    'sel_edades' => '[0,99]',
                    'sel_antiguedad' => '[0,80]',
                    'sel_remuneraciones' => '[0,' . $this->config['tope_remuneracion'] . ']',
                    'sel_edades_max' => 99,
                    'sel_antiguedad_max' => 80,
                    'sel_remuneraciones_max' => $this->config['tope_remuneracion'],
                    'sel_edades_default' => '[0,99]',
                    'sel_antiguedad_default' => '[0,80]',
                    'sel_remuneraciones_default' => '[0,' . $this->config['tope_remuneracion'] . ']',
                ];
            }
        }

        if (!isset($_SESSION['actual'])) {
            $_SESSION['actual'] = reset(array_keys($this->config['tableros']));
        }

        $actual = $_SESSION['actual'];

        //dd($data, $actual, $tableros);

        return view('tablero', compact('data', 'config', 'actual', 'tableros'));
    }

    public function procesar(Request $request)
    {
        if (isset($_SESSION['resultado']) && $_SESSION['resultado']['periodo'] != $request->periodo) {
            unset($_SESSION['resultado']);
            unset($_SESSION['data']);
            unset($_SESSION['arbol']);

            //dump($request->all());
            $_GET = [
                'periodo' => $request->periodo,
                'situacion_personal' => 'activo',
                'tablero' => $request->tablero,
                'edad' => '0,99',
                'antiguedad' => '0,80',
                'remuneracion' => '0,50000000'
            ];
            $_POST = [];

            $req = new Request();
            $req->generate();

            $this->procesarTabla($req, $req->tablero, false);
            //dd($_SESSION);

            if ($request->tablero == 'resultado') {
                return to_route('index');
            }

            return to_route('tablero');
        }

        //dd($request->all(), $_SESSION);
        $request->secretaria = explode(',', $request->secretaria);
        $request->subsecretaria = explode(',', $request->subsecretaria);
        $request->dir_general = explode(',', $request->dir_general);
        $request->dependencia = explode(',', $request->dependencia);


        $this->encabezados_agregados = false;

        $_SESSION['actual'] = $request->tablero;

        if ($request->tablero == "0") {
            $_SESSION['resultado_0']['res_plantas'] = [];
            $_SESSION['resultado_0']['res_dependencias'] = [];
            $_SESSION['resultado_0']['res_estudios'] = [];
            $_SESSION['resultado_0']['res_estudios_mayor'] = [];
            $_SESSION['resultado_0']['res_edades'] = [];
            $_SESSION['resultado_0']['res_antiguedad'] = [];
            $_SESSION['resultado_0']['res_remuneraciones'] = [];
            $_SESSION['resultado_0']['res_ingresos_anual'] = [];
            $_SESSION['resultado_0']['res_ubicacion'] = [];
            $_SESSION['resultado_0']['preview'] = [];
            $_SESSION['resultado_0']['agentes'] = 0;
            $_SESSION['resultado_0']['kpi'] = null;

            foreach (array_keys($this->config['tableros']) as $tablero) {
                if ($tablero != 0) {
                    $this->procesarTabla($request, $tablero, true);
                }
            }

            return to_route('tablero');
        }

        $this->procesarTabla($request, $request->tablero, false);

        if ($request->tablero == 'resultado') {
            return to_route('index');
        }

        return to_route('tablero');
    }

    private function filtrarQuery($query, $request, $data)
    {
        //dd($request->all(), $_SESSION);
        # Filtramos la query
        $edades = explode(',', $request->edad);
        $antiguedad = explode(',', $request->antiguedad);
        $remuneraciones = explode(',', $request->remuneracion);

        if (isset($_SESSION['filtrar_dependencias_array'])) {
            $query = $query->whereIn('IDCDES', $_SESSION['filtrar_dependencias_array']);
        }

        //dd($request->all(), $data);

        if ($remuneraciones[1] == 'undefined') {
            $remuneraciones[1] = $this->config['tope_remuneracion'];
            $request->remuneracion = $remuneraciones[0] . ',' . $remuneraciones[1];
        }

        if ($antiguedad[1] == 'undefined') {
            $antiguedad[1] = 80;
            $request->antiguedad = $antiguedad[0] . ',' . $antiguedad[1];
        }

        if ($request->situacion_personal == 'activo' || !$request->situacion_personal) {
            $query = $query->whereIn($this->config['columnas']['situacion_personal'], [1, 2, 3, 4, 5, 6]);
        } elseif ($request->situacion_personal == 'baja') {
            $query = $query->whereNotIn($this->config['columnas']['situacion_personal'], [1, 2, 3, 4, 5, 6]);
        }

        if ($request->edad) {
            $query = $query->whereBetween(
                $this->config['columnas']['edad'],
                [(int)$edades[0], (int)$edades[1]]
            );
        }

        if ($request->antiguedad) {
            $query = $query->whereBetween(
                $this->config['columnas']['antiguedad'],
                [(int)$antiguedad[0], (int)$antiguedad[1]]
            );
        }

        if ($request->remuneracion) {
            $query = $query->whereBetween(
                $this->config['columnas']['remuneracion'],
                [(int)$remuneraciones[0], (int)$remuneraciones[1]]
            );
        }

        if ($request->planta && count($request->planta) != count($data['tipos_planta'])) {
            $query = $query->whereIn(
                $this->config['columnas']['tipo_planta'],
                DatosService::getArrayFromRequest($request->planta)
            );
            /* $array = $this->config['relacion_tipo_planta'];
            $titles = array();
            foreach ($array as $k => $v) {
                $titles[$v] = $k;
            }
            $datos = array();
            foreach ($request->estudios_mayor as $em) {
                $datos[] = $titles[$em];
            }
            $query = $query->whereIn(
                new Expression('TRIM(`BI`.`' . $this->config['columnas']['tipo_planta'] . '`)'),
                DatosService::getArrayFromRequest($datos)
            ); */
        }

        if ($request->estudios && count($request->estudios) != count($data['niveles_estudio'])) {
            $query = $query->whereIn(
                new Expression('TRIM(`BI`.`' . $this->config['columnas']['nivel_estudio'] . '`)'),
                DatosService::getArrayFromRequest($request->estudios)
            );
        }

        if ($request->estudios_mayor && count($request->estudios_mayor) != count($data['niveles_estudio_mayor'])) {
            $array = $this->config['relacion_estudio_mayor'];
            $titles = array();
            foreach ($array as $k => $v) {
                $titles[$v] = $k;
            }
            $datos = array();
            foreach ($request->estudios_mayor as $em) {
                $datos[] = $titles[$em];
            }
            $query = $query->whereIn(
                new Expression('TRIM(`BI`.`' . $this->config['columnas']['nivel_estudio_mayor'] . '`)'),
                DatosService::getArrayFromRequest($datos)
            );
        }

        if ($request->dependencia && count($request->dependencia) != count($data['dependencias'])) {
            $query = $query->whereIn(
                new Expression('TRIM(`BI`.`' . $this->config['columnas']['dependencia'] . '`)'),
                DatosService::getArrayFromRequest($request->dependencia)
            );
        }

        if ($request->secretaria && count($request->secretaria) != count($data['secretarias'])) {
            $query = $query->whereIn(
                new Expression('TRIM(`BI`.`' . $this->config['columnas']['secretaria'] . '`)'),
                DatosService::getArrayFromRequest($request->secretaria)
            );
        }

        if ($request->subsecretaria && count($request->subsecretaria) != count($data['subsecretarias'])) {
            $query = $query->whereIn(
                new Expression('TRIM(`BI`.`' . $this->config['columnas']['subsecretaria'] . '`)'),
                DatosService::getArrayFromRequest($request->subsecretaria)
            );
        }

        if ($request->dir_general && count($request->dir_general) != count($data['dir_generales'])) {
            $query = $query->whereIn(
                new Expression('TRIM(`BI`.`' . $this->config['columnas']['dir_general'] . '`)'),
                DatosService::getArrayFromRequest($request->dir_general)
            );
        }

        if ($request->ubicacion2 && count($request->ubicacion2) != count($data['ubicacion2'])) {
            $query = $query->whereIn(
                new Expression('TRIM(`BI`.`' . $this->config['columnas']['ubicacion2'] . '`)'),
                DatosService::getArrayFromRequest($request->ubicacion2)
            );
        }

        if ($request->ubicacion3 && count($request->ubicacion3) != count($data['ubicacion3'])) {
            $query = $query->whereIn(
                new Expression('TRIM(`BI`.`' . $this->config['columnas']['ubicacion3'] . '`)'),
                DatosService::getArrayFromRequest($request->ubicacion3)
            );
        }

        if ($request->grupos_liquidacion && count($request->grupos_liquidacion) != count($data['grupos_liquidacion'])) {
            $query = $query->whereIn(
                new Expression('TRIM(`BI`.`' . $this->config['columnas']['grupo_liquidacion'] . '`)'),
                DatosService::getArrayFromRequest($request->grupos_liquidacion)
            );
        }

        //dd($query);

        return $query;
    }

    // Cuando se usa el tablero integrador
    // tenemos que cambiar los textos de los arrays
    // de resultados porque no suma
    private function limpiarLlaves($tabla)
    {
        $res = [];
        $i = 1;

        foreach (array_values($tabla) as $val) {
            $res[$i] = $val;
            $i++;
        }

        return $res;
    }

    // Convertimos las fechas formato SIP a formato normal
    private function formatearFecha($fecha)
    {
        if (trim($fecha) == '' || trim($fecha) == "0") {
            return $fecha;
        }

        if (strlen($fecha) == 6) {
            return '19' . substr($fecha, 0, 2) . '-' . substr($fecha, 2, 2) . '-' . substr($fecha, 4, 2);
        }

        if (substr($fecha, 0, 1) == 1) {
            return '19' . substr($fecha, 1, 2) . '-' . substr($fecha, 3, 2) . '-' . substr($fecha, 5, 2);
        }

        return '20' . substr($fecha, 1, 2) . '-' . substr($fecha, 3, 2) . '-' . substr($fecha, 5, 2);
    }

    private function armarArbolNuevo($arbol, $registro)
    {
        $root = $this->config['codep_organismo'];
        $sec = $registro->{$this->config['columnas']['secretaria']};
        $sub = $registro->{$this->config['columnas']['subsecretaria']};
        $dir = $registro->{$this->config['columnas']['dir_general']};
        $dep = $registro->{$this->config['columnas']['dependencia']};
        $cum = $registro->cumplimiento;

        //if ($dep == 'A402020000') dump($registro->toArray());

        $arbol['total'] = isset($arbol['total']) ? $arbol['total'] + 1 : 1;

        // Especial - La dependencia en nivel raiz
        if ($dep == $root || ($sec == $sub && $sub == $dir && $dir == $root)) {
            $arbol[$dep]['descripcion'] = $registro->{$this->config['columnas']['dependencia_des']};
            $arbol[$dep]['contador'] = isset($arbol[$dep]['contador']) ? $arbol[$dep]['contador'] + 1 : 1;
            $arbol[$dep]['cumplimiento'] = isset($arbol[$dep]['cumplimiento']) ? $arbol[$dep]['cumplimiento'] + $cum : $cum;
            $arbol[$dep]['tipo'] = 'dependencia';
            return $arbol;
        }

        // Especial - La subsecretaria en nivel raiz
        if ($sec == $root && $sub != $root && $sub == $dep) {
            $arbol[$dep]['descripcion'] = $registro->{$this->config['columnas']['dependencia_des']};
            $arbol[$dep]['contador'] = isset($arbol[$dep]['contador']) ? $arbol[$dep]['contador'] + 1 : 1;
            $arbol[$dep]['cumplimiento'] = isset($arbol[$dep]['cumplimiento']) ? $arbol[$dep]['cumplimiento'] + $cum : $cum;
            $arbol[$dep]['tipo'] = 'dependencia';
            return $arbol;
        }

        // Especial - La direccion en nivel raiz
        if ($sec == $root && $sub == $root && $dir != $root) {
            $arbol[$dir]['descripcion'] = $registro->{$this->config['columnas']['dir_general_des']};
            $arbol[$dir]['contador'] = isset($arbol[$dir]['contador']) ? $arbol[$dir]['contador'] + 1 : 1;
            $arbol[$dir]['cumplimiento'] = isset($arbol[$dir]['cumplimiento']) ? $arbol[$dir]['cumplimiento'] + $cum : $cum;
            $arbol[$dir]['tipo'] = 'dir_general';

            $arbol[$dir]['subsecretarias'][$dep]['descripcion'] = $registro->{$this->config['columnas']['dependencia_des']};
            $arbol[$dir]['subsecretarias'][$dep]['contador'] = isset($arbol[$dir]['subsecretarias'][$dep]['contador']) ? $arbol[$dir]['subsecretarias'][$dep]['contador'] + 1 : 1;
            $arbol[$dir]['subsecretarias'][$dep]['cumplimiento'] = isset($arbol[$dir]['subsecretarias'][$dep]['cumplimiento']) ? $arbol[$dir]['subsecretarias'][$dep]['cumplimiento'] + $cum : $cum;
            $arbol[$dir]['subsecretarias'][$dep]['tipo'] = 'dependencia';
            return $arbol;
        }


        // Secretaria - Igual para todo el resto
        $arbol[$sec]['descripcion'] = $registro->{$this->config['columnas']['secretaria_des']};
        $arbol[$sec]['contador'] = isset($arbol[$sec]['contador']) ? $arbol[$sec]['contador'] + 1 : 1;
        $arbol[$sec]['cumplimiento'] = isset($arbol[$sec]['cumplimiento']) ? $arbol[$sec]['cumplimiento'] + $cum : $cum;
        $arbol[$sec]['tipo'] = 'secretaria';

        // La direccion dependende de la secretaria
        if ($sub == $sec && $dir != $sec) {
            $arbol[$sec]['subsecretarias'][$dir]['descripcion'] = $registro->{$this->config['columnas']['dir_general_des']};
            $arbol[$sec]['subsecretarias'][$dir]['contador'] = isset($arbol[$sec]['subsecretarias'][$dir]['contador']) ? $arbol[$sec]['subsecretarias'][$dir]['contador'] + 1 : 1;
            $arbol[$sec]['subsecretarias'][$dir]['cumplimiento'] = isset($arbol[$sec]['subsecretarias'][$dir]['cumplimiento']) ? $arbol[$sec]['subsecretarias'][$dir]['cumplimiento'] + $cum : $cum;
            $arbol[$sec]['subsecretarias'][$dir]['tipo'] = 'dir_general';

            if ($dep != $dir) {
                $arbol[$sec]['subsecretarias'][$dir]['direcciones'][$dep]['descripcion'] = $registro->{$this->config['columnas']['dependencia_des']};
                $arbol[$sec]['subsecretarias'][$dir]['direcciones'][$dep]['contador'] = isset($arbol[$sec]['subsecretarias'][$dir]['direcciones'][$dep]['contador']) ? $arbol[$sec]['subsecretarias'][$dir]['direcciones'][$dep]['contador'] + 1 : 1;
                $arbol[$sec]['subsecretarias'][$dir]['direcciones'][$dep]['cumplimiento'] = isset($arbol[$sec]['subsecretarias'][$dir]['direcciones'][$dep]['cumplimiento']) ? $arbol[$sec]['subsecretarias'][$dir]['direcciones'][$dep]['cumplimiento'] + $cum : $cum;
                $arbol[$sec]['subsecretarias'][$dir]['direcciones'][$dep]['tipo'] = 'dependencia';
            }
            return $arbol;
        }

        // La dependencia dependende de la secretaria
        if ($dep == $sec || ($sec == $sub && $sec == $dir)) {
            $arbol[$sec]['subsecretarias'][$dep]['descripcion'] = $registro->{$this->config['columnas']['dependencia_des']};
            $arbol[$sec]['subsecretarias'][$dep]['contador'] = isset($arbol[$sec]['subsecretarias'][$dep]['contador']) ? $arbol[$sec]['subsecretarias'][$dep]['contador'] + 1 : 1;
            $arbol[$sec]['subsecretarias'][$dep]['cumplimiento'] = isset($arbol[$sec]['subsecretarias'][$dep]['cumplimiento']) ? $arbol[$sec]['subsecretarias'][$dep]['cumplimiento'] + $cum : $cum;
            $arbol[$sec]['subsecretarias'][$dep]['tipo'] = 'dependencia';
            return $arbol;
        }


        // Subsecretaria
        $arbol[$sec]['subsecretarias'][$sub]['descripcion'] = $registro->{$this->config['columnas']['subsecretaria_des']};
        $arbol[$sec]['subsecretarias'][$sub]['contador'] = isset($arbol[$sec]['subsecretarias'][$sub]['contador']) ? $arbol[$sec]['subsecretarias'][$sub]['contador'] + 1 : 1;
        $arbol[$sec]['subsecretarias'][$sub]['cumplimiento'] = isset($arbol[$sec]['subsecretarias'][$sub]['cumplimiento']) ? $arbol[$sec]['subsecretarias'][$sub]['cumplimiento'] + $cum : $cum;
        $arbol[$sec]['subsecretarias'][$sub]['tipo'] = 'subsecretaria';

        if ($dep == $sub || $sub == $dir) {
            $arbol[$sec]['subsecretarias'][$sub]['direcciones'][$dep]['descripcion'] = $registro->{$this->config['columnas']['dependencia_des']};
            $arbol[$sec]['subsecretarias'][$sub]['direcciones'][$dep]['contador'] = isset($arbol[$sec]['subsecretarias'][$sub]['direcciones'][$dep]['contador']) ? $arbol[$sec]['subsecretarias'][$sub]['direcciones'][$dep]['contador'] + 1 : 1;
            $arbol[$sec]['subsecretarias'][$sub]['direcciones'][$dep]['cumplimiento'] = isset($arbol[$sec]['subsecretarias'][$sub]['direcciones'][$dep]['cumplimiento']) ? $arbol[$sec]['subsecretarias'][$sub]['direcciones'][$dep]['cumplimiento'] + $cum : $cum;
            $arbol[$sec]['subsecretarias'][$sub]['direcciones'][$dep]['tipo'] = 'dependencia';
            return $arbol;
        }

        // Direccion
        $arbol[$sec]['subsecretarias'][$sub]['direcciones'][$dir]['descripcion'] = $registro->{$this->config['columnas']['dir_general_des']};
        $arbol[$sec]['subsecretarias'][$sub]['direcciones'][$dir]['contador'] = isset($arbol[$sec]['subsecretarias'][$sub]['direcciones'][$dir]['contador']) ? $arbol[$sec]['subsecretarias'][$sub]['direcciones'][$dir]['contador'] + 1 : 1;
        $arbol[$sec]['subsecretarias'][$sub]['direcciones'][$dir]['cumplimiento'] = isset($arbol[$sec]['subsecretarias'][$sub]['direcciones'][$dir]['cumplimiento']) ? $arbol[$sec]['subsecretarias'][$sub]['direcciones'][$dir]['cumplimiento'] + $cum : $cum;
        $arbol[$sec]['subsecretarias'][$sub]['direcciones'][$dir]['tipo'] = 'dir_general';

        $arbol[$sec]['subsecretarias'][$sub]['direcciones'][$dir]['dependencias'][$dep]['descripcion'] = $registro->{$this->config['columnas']['dependencia_des']};
        $arbol[$sec]['subsecretarias'][$sub]['direcciones'][$dir]['dependencias'][$dep]['contador'] = isset($arbol[$sec]['subsecretarias'][$sub]['direcciones'][$dir]['dependencias'][$dep]['contador']) ? $arbol[$sec]['subsecretarias'][$sub]['direcciones'][$dir]['dependencias'][$dep]['contador'] + 1 : 1;
        $arbol[$sec]['subsecretarias'][$sub]['direcciones'][$dir]['dependencias'][$dep]['cumplimiento'] = isset($arbol[$sec]['subsecretarias'][$sub]['direcciones'][$dir]['dependencias'][$dep]['cumplimiento']) ? $arbol[$sec]['subsecretarias'][$sub]['direcciones'][$dir]['dependencias'][$dep]['cumplimiento'] + $cum : $cum;
        $arbol[$sec]['subsecretarias'][$sub]['direcciones'][$dir]['dependencias'][$dep]['tipo'] = 'dependencia';

        return $arbol;
    }

    private function limpiarArbol($arbol)
    {
        foreach ($arbol as $sec => $valores) {

            if (isset($valores['subsecretarias'])) {
                foreach ($valores['subsecretarias'] as $sub => $valores2) {
                    if ($sub == $sec && count($valores['subsecretarias']) == 1) {
                        dump("Eliminando subsecretaria " . $sub . " de " . $sec);
                        unset($arbol[$sec]['subsecretarias']);
                    }
                    if (isset($valores2['direcciones'])) {
                        foreach ($valores2['direcciones'] as $dir => $valores3) {
                            if ($dir == $sub && count($valores2['direcciones']) == 1) {
                                dump("Eliminando direccion " . $dir . " de " . $sub);
                                unset($arbol[$sec]['subsecretarias'][$sub]['direcciones']);
                            }
                            if (isset($valores3['dependencias'])) {
                                foreach ($valores3['dependencias'] as $dep => $valores4) {
                                    if ($dep == $dir && count($valores3['dependencias']) == 1) {
                                        dump("Eliminando dependencia " . $dep . " de " . $dir);
                                        unset($arbol[$sec]['subsecretarias'][$sub]['direcciones'][$dir]['dependencias']);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return $arbol;
    }

    private function ordenar_array(&$array)
    {
        foreach ($array as &$value) {
            if (is_array($value)) {
                $this->ordenar_array($value);
            }
        }

        ksort($array);
    }

    # ------------------------------------------------------------------
    # Nueva imagen: resumen de la nómina y panel del agente
    # ------------------------------------------------------------------

    private function kpiVacio()
    {
        return array(
            'n_edad' => 0, 's_edad' => 0, 'mayores_60' => 0,
            'n_ant' => 0, 's_ant' => 0, 'ingresos_anio' => 0,
            'n_rem' => 0, 's_rem' => 0,
            'n_pres_mes' => 0, 's_pres_mes' => 0,
            'n_pres_anio' => 0, 's_pres_anio' => 0
        );
    }

    private function numero($valor)
    {
        $v = trim((string) $valor);
        if ($v === '') return null;
        # 1234567.89 o 1234567,89
        $v = str_replace(' ', '', $v);
        if (strpos($v, ',') !== false && strpos($v, '.') === false) $v = str_replace(',', '.', $v);
        return is_numeric($v) ? floatval($v) : null;
    }

    private function acumularKpi(&$kpi, $registro, $cumplimiento, $hanio)
    {
        $c = $this->config['columnas'];

        # Edad: se ignoran los registros sin dato (0)
        $edad = isset($c['edad']) && isset($registro->{$c['edad']}) ? $this->numero($registro->{$c['edad']}) : null;
        if ($edad !== null && $edad > 0) {
            $kpi['n_edad']++;
            $kpi['s_edad'] += $edad;
            if ($edad >= 60) $kpi['mayores_60']++;

            # Antigüedad: 0 es válido (ingresó este año); se cuenta si el registro tiene edad
            $ant = isset($c['antiguedad']) && isset($registro->{$c['antiguedad']}) ? $this->numero($registro->{$c['antiguedad']}) : null;
            if ($ant !== null && $ant >= 0) {
                $kpi['n_ant']++;
                $kpi['s_ant'] += $ant;
            }
        }

        # Remuneración: se ignoran los registros sin liquidación (0)
        $rem = isset($c['remuneracion']) && isset($registro->{$c['remuneracion']}) ? $this->numero($registro->{$c['remuneracion']}) : null;
        if ($rem !== null && $rem > 0) {
            $kpi['n_rem']++;
            $kpi['s_rem'] += $rem;
        }

        # Ingresos del año (fecha dd/mm/aaaa)
        if (isset($c['ingresos_anual']) && isset($registro->{$c['ingresos_anual']})) {
            if ((int) substr(trim($registro->{$c['ingresos_anual']}), -4) == (int) $hanio) $kpi['ingresos_anio']++;
        }

        # Presencialidad del último mes cerrado
        $leg = $registro->{$c['legajo']};
        if (isset($cumplimiento[$leg])) {
            $kpi['n_pres_mes']++;
            $kpi['s_pres_mes'] += $cumplimiento[$leg];
        }
    }

    private function datosExtraAgente($d)
    {
        $c = $this->config['columnas'];
        $extra = array();

        if (isset($c['tipo_planta']) && isset($d->{$c['tipo_planta']})) {
            $cod = trim($d->{$c['tipo_planta']});
            $extra['vinculo'] = isset($this->config['relacion_tipo_planta'][$cod]) ? $this->config['relacion_tipo_planta'][$cod] : $cod;
        }
        if (isset($c['nivel_estudio']) && isset($d->{$c['nivel_estudio']})) {
            $extra['estudios'] = trim($d->{$c['nivel_estudio']});
        }
        if (isset($c['nivel_estudio_mayor']) && isset($d->{$c['nivel_estudio_mayor']})) {
            $cod = trim($d->{$c['nivel_estudio_mayor']});
            $extra['nivel_estudios'] = isset($this->config['relacion_estudio_mayor'][$cod]) ? $this->config['relacion_estudio_mayor'][$cod] : $cod;
        }
        if (isset($c['remuneracion']) && isset($d->{$c['remuneracion']})) {
            $extra['remuneracion'] = $this->numero($d->{$c['remuneracion']});
        }

        return $extra;
    }

    private function procesarTabla($request, $tablero, $multiple = false)
    {
        //dd($request->all(), $_SESSION);
        $data = [];
        $this->getData($request->periodo, $request->situacion_personal);
        $data = $_SESSION['data'];

        //unset($_SESSION['arbol']);

        # Hacemos un hash para guardar el archivo CSV
        # con los datos de la consulta
        $hash = md5(serialize($request->all()));

        # Si se volvió a procesar la última query
        # directamente volvemos al index ya que
        # los datos están almacenados en la sesion
        /* if (isset($_SESSION['resultado']['hash']) && $_SESSION['resultado']['hash']==$hash) {
            return to_route('index');
        } */



        # Datos para cumplimiento horario
        $cumplimiento = [];
        $hanio = intval(date('Y'));
        $hmes = intval(date('m')) - 1;

        if ($request->periodo != 'qrydatosbi') {
            $hanio = substr($request->periodo, -4);
            $hanio = 2000 + intval(substr($hanio, 0, 2));
            $hmes = intval(substr($request->periodo, -2));
        }

        # Creamos la query
        $res = DB::table($request->periodo, 'BI');
        $res = $this->filtrarQuery($res, $request, $data);
        $res = DatosService::processQuery($res);

        # Cambiamos la conexion
        $tconn = $tablero != 'resultado' ? $tablero : null;
        $res->sql_connector = DatosService::getConnection($tconn);

        $cols = [
            $this->config['columnas']['secretaria'],
            $this->config['columnas']['subsecretaria'],
            $this->config['columnas']['dir_general'],
            $this->config['columnas']['dependencia']
        ];

        $res = $res->orderByRaw(implode(',', $cols));

        $_SESSION['last_query'] = serialize($res);

        //dd($res->toPlainSql());

        # Generamos los archivos CSV
        # --------------------------
        $filename = Storage::path('public/' . $hash . '.csv');
        $filename2 = Storage::path('public/' . $hash . '2.csv');

        //$filename = str_replace('/storage/app', '/reposv_personal', $filename);

        if (file_exists($filename) && !$multiple) {
            @unlink($filename);
        }

        if (file_exists($filename2) && !$multiple) {
            @unlink($filename2);
        }

        $output = fopen($filename, $multiple ? 'a' : 'w') or die("Can't open $filename");

        $output2 = fopen($filename2, $multiple ? 'a' : 'w') or die("Can't open $filename2");

        # Primero los encabezados
        if (!$this->encabezados_agregados) {
            fputcsv($output, array_values($this->config['exportacion']), ';', '"');
            $this->encabezados_agregados = true;
        }

        fputcsv($output2, array('LEGAJO', 'DOCUMENTO', 'NOMBRE Y APELLIDO', 'DEPENDENCIA', 'ENE', 'FEB', 'MAR', 'ABR', 'MAY', 'JUN', 'JUL', 'AGO', 'SEP', 'OCT', 'NOV', 'DIC'), ';', '"');


        # Seteamos las columnas para los resultados
        $col_plantas = $this->config['columnas']['tipo_planta'];
        $col_dependencias = $this->config['columnas']['dependencia'];
        $col_estudios = $this->config['columnas']['nivel_estudio'];
        $col_estudios_mayor = $this->config['columnas']['nivel_estudio_mayor'];
        $col_edad = $this->config['columnas']['edad'];
        $col_antiguedad = $this->config['columnas']['antiguedad'];
        $col_remuneracion = $this->config['columnas']['remuneracion'];
        $col_ingresos = $this->config['columnas']['ingresos_anual'];
        $col_ubicacion2 = $this->config['columnas']['ubicacion2'];
        $col_grupo_liquidacion = $this->config['columnas']['col_grupo_liquidacion'];
        $col_legajo = $this->config['columnas']['legajo'];

        $estudios_titulos = $this->config['relacion_estudio_mayor'];
        $plantas_titulos = $this->config['relacion_tipo_planta'];
        $plantas = $multiple ? $_SESSION['resultado_0']['res_plantas'] : [];
        $dependencias = $multiple ? $_SESSION['resultado_0']['res_dependencias'] : [];
        $estudios = $multiple ? $_SESSION['resultado_0']['res_estudios'] : [];
        $estudios_mayor = $multiple ? $_SESSION['resultado_0']['res_estudios_mayor'] : [];
        $edades = $multiple ? $_SESSION['resultado_0']['res_edades'] : [];
        $antiguedad = $multiple ? $_SESSION['resultado_0']['res_antiguedad'] : [];
        $remuneraciones = $multiple ? $_SESSION['resultado_0']['res_remuneraciones'] : [];
        $ingresos_anual = $multiple ? $_SESSION['resultado_0']['res_ingresos_anual'] : [];
        $ubicacion2 = $multiple ? $_SESSION['resultado_0']['res_ubicacion'] : [];
        $preview = $multiple ? $_SESSION['resultado_0']['preview'] : [];
        $legajos = $multiple ? $_SESSION['resultado_0']['legajos'] : [];


        if ($multiple) {
            $remuneraciones = $this->limpiarLlaves($remuneraciones);
            $edades = $this->limpiarLlaves($edades);
            $antiguedad = $this->limpiarLlaves($antiguedad);
        }

        $arbol = [];

        # Nueva imagen: totales y promedios para el resumen (edad, antigüedad,
        # remuneración y presencialidad). En el tablero múltiple se acumulan.
        $kpi = ($multiple && isset($_SESSION['resultado_0']['kpi']) && is_array($_SESSION['resultado_0']['kpi']))
            ? $_SESSION['resultado_0']['kpi']
            : $this->kpiVacio();

        # Extraemos los datos de la query y los volcamos a los diferentes arrays
        # Necesitamos traer los datos en partes para no sobrecargar la memoria
        try {
            $registros = $res->clone()->take(100)->get();
        } catch (Exception $e) {
            dd($res->clone()->take(100)->toPlainSql());
        }
        $contador_actual = 100;
        $contador_agentes = 0;


        while ($registros->count() > 0) {
            $temp_legajos = $registros->pluck($col_legajo)->toArray();

            $cregistros = DB::table('horas_trabajadas')
                ->whereIn('legajo', $temp_legajos)
                ->where('anio', $hanio)
                ->where('mes', $hmes)
                ->get();

            foreach ($cregistros as $cregistro) {
                $cumplimiento[$cregistro->legajo] = intval($cregistro->cumplimiento);
            }

            foreach ($registros as $registro) {
                $contador_agentes++;

                $registro->cumplimiento = isset($cumplimiento[$registro->$col_legajo]) ? $cumplimiento[$registro->$col_legajo] : 0;

                $this->acumularKpi($kpi, $registro, $cumplimiento, $hanio);

                if (!isset($_SESSION['arbol'])) {
                    //$arbol = $this->armarArbol($arbol, $registro);
                    $arbol = $this->armarArbolNuevo($arbol, $registro);
                }

                if ($this->config['graficos']['tipo_planta']) {
                    //$k = trim($registro->$col_plantas) != '' ? trim($registro->$col_plantas) : '(VACIA)';
                    //$plantas[$k] = $plantas[$k] + 1;
                    $k = trim($registro->$col_plantas) != '' ? $plantas_titulos[trim($registro->$col_plantas)] : '(VACIO)';
                    //dump("Estudio:" . $k . ":" . trim($registro->$col_estudios_mayor));
                    $plantas[$k] = $plantas[$k] + 1;
                }

                if ($this->config['graficos']['dependencia']) {
                    $k = trim($registro->$col_dependencias) != '' ? trim($registro->$col_dependencias) : '(VACIA)';
                    $dependencias[$k] = $dependencias[$k] + 1;
                }

                if ($this->config['graficos']['ubicacion']) {
                    $k = trim($registro->$col_ubicacion2) != '' ? trim($registro->$col_ubicacion2) : '(VACIA)';
                    $ubicacion2[$k] = $ubicacion2[$k] + 1;
                }

                if ($this->config['graficos']['nivel_estudio']) {
                    $k = trim($registro->$col_estudios) != '' ? trim($registro->$col_estudios) : '(VACIO)';
                    $estudios[$k] = $estudios[$k] + 1;
                }

                if ($this->config['filtros']['nivel_estudio_mayor']) {
                    $k = trim($registro->$col_estudios_mayor) != '' ? $estudios_titulos[trim($registro->$col_estudios_mayor)] : '(VACIO)';
                    //dump("Estudio:" . $k . ":" . trim($registro->$col_estudios_mayor));
                    $estudios_mayor[$k] = $estudios_mayor[$k] + 1;
                }

                if ($this->config['graficos']['edad']) {
                    foreach ($this->config['rangos_edad'] as $key => $val) {
                        if ($registro->$col_edad >= $val['min'] && ($registro->$col_edad <= $val['max'] || $val['max'] == 0)) {
                            $edades[$key] = $edades[$key] + 1;
                        }
                    }
                }

                if ($this->config['graficos']['remuneracion']) {
                    foreach ($this->config['rangos_remuneracion'] as $key => $val) {
                        if ($registro->$col_remuneracion >= $val['min'] && ($registro->$col_remuneracion < $val['max'] || $val['max'] == 0)) {
                            $remuneraciones[$key] = $remuneraciones[$key] + 1;
                        }
                    }
                }

                if ($this->config['graficos']['antiguedad']) {
                    foreach ($this->config['rangos_antiguedad'] as $key => $val) {
                        if ($registro->$col_antiguedad >= $val['min'] && ($registro->$col_antiguedad <= $val['max'] || $val['max'] == 0)) {
                            $antiguedad[$key] = $antiguedad[$key] + 1;
                        }
                    }
                }

                /* if (config('reposv.graficos.antiguedad')) {
                    $antiguedad[$registro->$col_antiguedad] = $antiguedad[$registro->$col_antiguedad] + 1;
                } */

                if ($this->config['graficos']['ingresos_anual']) {
                    $key = (int) substr(trim($registro->$col_ingresos), -4);
                    $ingresos_anual[$key] = $ingresos_anual[$key] + 1;
                }

                /* if (count($preview) < 100) {
                    foreach ($this->config['preview'] as $key => $val) {
                        $item[$val]  = trim($registro->$key);
                    }
                    $preview[] = $item;
                } */


                $legajos[] = $registro->$col_legajo;

                # Guardamos el registro en el archivo CSV
                $linea = [];

                foreach (array_keys($this->config['exportacion']) as $key) {
                    $valor_col = $registro->$key ? $registro->$key : '';
                    if (isset($this->config['fechas']) && in_array($key, $this->config['fechas'])) {
                        $valor_col = $this->formatearFecha($valor_col);
                    }
                    $linea[] = $valor_col;
                }

                fputcsv($output, $linea, ';', '"');
            }


            # Guardamos el registro en el archivo CSV de cumplimiento horario
            $dependencias = [];
            $tabla_cump = [];

            foreach ($_SESSION['data']['dependencias'] as $d) {
                $dependencias[$d['value']] = $d['text'];
            }

            $cregistros = DB::table('horas_trabajadas')
                ->whereIn('legajo', $temp_legajos)
                ->where('anio', $hanio)
                ->get();

            foreach ($cregistros as $cregistro) {
                $tabla_cump[$cregistro->legajo][$cregistro->mes] = intval($cregistro->cumplimiento);
            }

            //dd($tabla_cump);

            foreach ($registros as $registro) {
                $linea = [];
                $linea[] = $registro->$col_legajo;
                $linea[] = $registro->{$this->config['columnas']['dni']};
                $linea[] = $registro->{$this->config['columnas']['nombre']};
                $linea[] = $registro->$col_dependencias;
                for ($i = 1; $i <= 12; $i++) {
                    if (isset($tabla_cump[$registro->$col_legajo][$i])) {
                        # Presencialidad del año: promedio de los meses con datos
                        $kpi['s_pres_anio'] += $tabla_cump[$registro->$col_legajo][$i];
                        $kpi['n_pres_anio']++;
                        $linea[] = $tabla_cump[$registro->$col_legajo][$i];
                    } else {
                        $linea[] = 0;
                    }
                }

                fputcsv($output2, $linea, ';', '"');
            }

            $registros = $res->clone()->skip($contador_actual)->take(100)->get();
            $contador_actual += 100;
        }

        fclose($output);
        fclose($output2);

        //dd($estudios_mayor);
        //dump("FIN", $antiguedad);

        //$this->ordenar_array($arbol);
        //dump($arbol);
        $arbol = $this->limpiarArbol($arbol);
        //dd($arbol);

        ksort($edades);
        ksort($remuneraciones);
        ksort($antiguedad);
        ksort($ingresos_anual);

        if (count($plantas) > 0) arsort($plantas);
        if (count($dependencias) > 0) arsort($dependencias);
        if (count($ubicacion2) > 0) arsort($ubicacion2);

        $periodo = $request->periodo;
        $periodos = DatosService::getPeriodos($tablero);

        $agentes = $multiple
            ? $_SESSION['resultado_0']['agentes']  + $contador_agentes
            : $contador_agentes;

        $res_edades = $multiple ? $_SESSION['resultado_0']['res_edades'] : [];
        if ($this->config['graficos']['edad']) {
            $temp_edades = [];
            foreach ($this->config['rangos_edad'] as $key => $val) {
                if ($val['max'] == 0) {
                    $titulo = 'Mayor a ' . $val['min'];
                } else {
                    $titulo = 'Entre ' . $val['min'] . ' y ' . $val['max'];
                }
                $temp_edades[$titulo] = $edades[$key];
            }
            foreach ($temp_edades as $key => $val) {
                if ($val) $res_edades[$key] = $val;
            }
        }

        $res_remuneraciones = $multiple ? $_SESSION['resultado_0']['res_remuneraciones'] : [];
        if ($this->config['graficos']['remuneracion']) {
            foreach ($this->config['rangos_remuneracion'] as $key => $val) {
                if ($val['max'] == 0) {
                    $titulo = 'Mayor a ' . $val['min'];
                } else {
                    $titulo = 'Entre ' . $val['min'] . ' y ' . $val['max'];
                }
                $res_remuneraciones[$titulo] = $remuneraciones[$key];
            }
        }

        //dump("FIN SUMADO", $res_remuneraciones);

        $res_antiguedad = $multiple ? $_SESSION['resultado_0']['res_antiguedad'] : [];
        if ($this->config['graficos']['antiguedad']) {
            foreach ($this->config['rangos_antiguedad'] as $key => $val) {
                if ($val['max'] == 0) {
                    $titulo = 'Mayor a ' . $val['min'];
                } else {
                    $titulo = 'Entre ' . $val['min'] . ' y ' . $val['max'];
                }
                $res_antiguedad[$titulo] = $antiguedad[$key];
            }
        }

        $tablero = $tablero;
        if ($tablero != 'resultado') {
            $tablero = 'resultado_' . $tablero;
        }

        //dd("HOLA", $plantas, $estudios, $estudios_mayor, $tablero);

        # Guardamos la busqueda actual
        $_SESSION[$multiple ? 'resultado_0' : $tablero] = [
            //'res_arbol' => $arbol,
            'res_plantas' => $plantas,
            'res_dependencias' => $dependencias,
            'res_ubicacion' => $ubicacion2,
            'res_estudios' => $estudios,
            'res_estudios_mayor' => $estudios_mayor,
            'res_edades' => $res_edades,
            'res_ingresos_anual' => $ingresos_anual,
            'res_remuneraciones' => $res_remuneraciones,
            'res_antiguedad' => $res_antiguedad,
            'sel_situacion_personal' => $request->situacion_personal ? $request->situacion_personal : null,
            'sel_plantas' => $request->planta ? $request->planta : [],
            'sel_dependencias' => $request->dependencia ? $request->dependencia : [],
            'sel_estudios' => $request->estudios ? $request->estudios : [],
            'sel_estudios_mayor' => $request->estudios_mayor ? $request->estudios_mayor : [],
            'sel_edades' => '[' . $request->edad . ']',
            'sel_antiguedad' => '[' . $request->antiguedad . ']',
            'sel_remuneraciones' => '[' . $request->remuneracion . ']',
            'sel_secretarias' => $request->secretaria ? $request->secretaria : [],
            'sel_subsecretarias' => $request->subsecretaria ? $request->subsecretaria : [],
            'sel_dir_general' => $request->dir_general ? $request->dir_general : [],
            'sel_ubicacion2' => $request->ubicacion2 ? $request->ubicacion2 : [],
            'sel_ubicacion3' => $request->ubicacion3 ? $request->ubicacion3 : [],
            'sel_grupos_liquidacion' => $request->grupos_liquidacion ? $request->grupos_liquidacion : [],
            'preview' => $preview,
            'periodo' => $periodo,
            'periodos' => $periodos,
            'agentes' => $agentes,
            'kpi' => array_merge($kpi, array('anio' => $hanio, 'mes' => $hmes)),
            'legajos' => $legajos,
            'hash' => $hash,
            'sel_edades_max' => 99,
            'sel_antiguedad_max' => 80,
            'sel_remuneraciones_max' => $this->config['tope_remuneracion'],
            'sel_edades_default' => '[0,99]',
            'sel_antiguedad_default' => '[0,80]',
            'sel_remuneraciones_default' => '[0,' . $this->config['tope_remuneracion'] . ']'
        ];

        if (!isset($_SESSION['arbol'])) {
            $_SESSION['arbol'] = $arbol;
        }

        //dd($_SESSION);
    }

    public function reiniciar()
    {
        unset($_SESSION['resultado']);
        unset($_SESSION['periodos']);
        unset($_SESSION['data']);
        unset($_SESSION['arbol']);

        //return back();

        return $this->index();
        //return to_route('index');
    }

    public function reiniciartablero($tablero)
    {
        unset($_SESSION['periodos_' . $tablero]);
        unset($_SESSION['data_' . $tablero]);
        unset($_SESSION['resultado_' . $tablero]);

        return to_route('tablero');
    }

    public function descargar($hash, $tablero)
    {
        $nombre = $tablero ? 'Reporte_de_Nomina_' . $tablero . '.csv' : 'Reporte_de_Nomina.csv';
        return Storage::download('public/' . $hash . '.csv', $nombre);
    }

    public function descargarPresencialidad($hash, $tablero)
    {
        $nombre = $tablero ? 'Reporte_de_Presencialidad_' . $tablero . '.csv' : 'Reporte_de_Presencialidad.csv';
        return Storage::download('public/' . $hash . '2.csv', $nombre);
    }


    public function habilitaciones()
    {
        $tableros = $this->config['tableros'];

        $keys = [];

        foreach (array_keys($tableros) as $key) {
            if ($key != '0') {
                $keys[] = $key;
            }
        }

        $datos = Habilitacion::whereIn('servidor', $keys)->get();

        $config = [];


        foreach ($datos as $dato) {
            $config[$dato->servidor]['altas'] = $dato->altas == 1;
            $config[$dato->servidor]['conceptos'] = $dato->conceptos == 1;
        }

        return view('habilitaciones', compact('tableros', 'config'));
    }

    public function guardarHabilitaciones(Request $request)
    {
        //dd($request->all());
        $tableros = $this->config['tableros'];

        foreach (array_keys($tableros) as $key) {
            if ($key != '0') {
                $tablero = Habilitacion::firstOrNew(['servidor' => $key], []);
                $tablero->altas = $request->{'altas_' . $key} ? 1 : 0;
                $tablero->conceptos = $request->{'conceptos_' . $key} ? 1 : 0;
                $tablero->save();
            }
        }

        $_SESSION['messages']['message'] = 'Se guardaron los cambios correctamente';

        return to_route('habilitaciones');
    }
}
