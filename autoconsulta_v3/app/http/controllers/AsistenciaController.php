<?php

/**
 * @Author: Romeo Brian
 * @Date:   2024-04-18 16:47:53
 * @Last Modified by:  Romeo Brian
 * @Last Modified time: 2024-04-18 16:51:39
 * @Description:""
 */

class AsistenciaController extends Controller
{
    /**
     * Display a listing of the resource.
     */
    public function index(Request $request)
    {
        $legajo = $request->legajo ? substr(base64_decode($request->legajo), 0, 6) : Auth::user()->primario()->first()->A01A01;
        $infoUsuario  = Migweba::where('A01A01', $legajo)
            ->first();

        $Log = new Log();
        $Log->usuario = Auth::user()->Usuarios;  // o como lo tengas
        $Log->dni     = Auth::user()->dni;
        $Log->menu    = 'Asistencia - acceso a menu asistencia';
        $Log->accion  = 'Calendario';
        $Log->fecha   = date('Y-m-d H:i:s');
        $Log->save();

        if($request->legajo) {
            $legajo_coded = $request->legajo;
            $year = $request->query('year', date('Y'));
            $month = $request->query('month', date('m'));
            return view('gerencial.asistencia', compact("infoUsuario", "legajo_coded", "year", "month"));
        }
        return view('asistencia', compact('legajo'));
    }

    public function dashboard(Request $request)
    {
        $legajo = $request->legajo ? substr(base64_decode($request->legajo), 0, 6) : "";
        $infoUsuario  = Migweba::where('A01A01', $legajo)
            ->first();

        $anio = $request->seleccionAnio ? $request->seleccionAnio : ($request->year ? $request->year : date('Y'));

        $horas_trabajadas = HorasTrabajadas::where('legajo', $legajo)
                        ->where('anio', $anio)
                        ->orderBy('mes', 'DESC')
                        ->get();

        // Paginator::useBootstrapFour();
        $legajo_coded = $request->legajo;
        $seleccionAnio = $request->seleccionAnio ? $request->seleccionAnio : $request->query('year', date('Y'));
        return view('gerencial.asistencia-dashboard', compact("infoUsuario", "horas_trabajadas", "seleccionAnio", "legajo_coded"));
    }

    public function licencias(Request $request)
    {
        $legajo = $request->legajo ? substr(base64_decode($request->legajo), 0, 6) : Auth::user()->primario()->first()->A01A01;
        $infoUsuario  = Migweba::where('A01A01', $legajo)
            ->first();
        $legajo = $infoUsuario->A01A01;
        $totalSaldos = $infoUsuario->totalizador()->where('P20ANY', date('Y'))->get();

        $Log = new Log();
        $Log->usuario = Auth::user()->Usuarios;  // o como lo tengas
        $Log->dni     = Auth::user()->dni;
        $Log->menu    = 'Asistencia - Licencias';
        $Log->accion  = 'informacion de licencias';
        $Log->fecha   = date('Y-m-d H:i:s');
        $Log->save();

        $vacaciones = Usrpp33::where('P33A01', $infoUsuario->A01A01)
            ->orderBy('P33W69', 'DESC')
            ->limit('2')
            ->get();


        if($request->legajo) {
            $legajo_coded = $request->legajo;
            $year = $request->query('year', date('Y'));
            $month = $request->query('month', date('m'));
            return view('gerencial.licencias', compact("totalSaldos", 'vacaciones', "infoUsuario", "legajo_coded", "year", "month"));
        }
        return view('licencias', compact("totalSaldos", 'vacaciones'));
    }

    public function accesos(Request $request)
    {
        $legajo = $request->legajo ? substr(base64_decode($request->legajo), 0, 6) : Auth::user()->primario()->first()->A01A01;
        $infoUsuario  = Migweba::where('A01A01', $legajo)
            ->first();
        $legajo = $infoUsuario->A01A01;
        $anio = $request->query('year', date('Y'));
        $mes = $request->query('month', date('m'));

        $Log = new Log();
        $Log->usuario = Auth::user()->Usuarios;  // o como lo tengas
        $Log->dni     = Auth::user()->dni;
        $Log->menu    = 'Asistencia - Accesos';
        $Log->accion  = 'listado de fichadas';
        $Log->fecha   = date('Y-m-d H:i:s');
        $Log->save();

        $accesos = Fichada::selectRaw("FECHA, HORA, SUBSTRING(sv_fichadas.TIPO, LOCATE('.', sv_fichadas.TIPO) + 1) AS TIPO, SUBSTRING(sv_fichadas.TIPO,1, LOCATE('.', sv_fichadas.TIPO) -1) AS MOLINETE")
            ->where("sv_fichadas.DNI", $infoUsuario->A01A22)
            // ->where(DB::raw('MONTH(sv_fichadas.DATE) = ' . $mes . ''))
            ->where(DB::raw('YEAR(sv_fichadas.DATE) = ' . $anio . ''))
            ->orderBy('sv_fichadas.DATE', 'DESC')
            ->paginate(15);


        $salidas = Novp18::selectRaw("DATE(sip400_bronovp182.P18FDE) FECHA, sip400_bronovp182.P18HDE AS HORA_DESDE, sip400_bronovp182.P18HHA AS HORA_HASTA, novp05.descripcion AS TIPO")
            ->leftJoin('novp05', 'sip400_bronovp182.P18CNO', 'novp05.codigo')
            ->where("sip400_bronovp182.P18DAG", $infoUsuario->A01A22)
            ->whereIn("sip400_bronovp182.P18CNO", ["Ato", "ATP"])
            ->where('sip400_bronovp182.P18JUS', '<>', 'o')
            ->where(DB::raw('MONTH(DATE(sip400_bronovp182.P18FDE)) = ' . $mes . ''))
            ->where(DB::raw('YEAR(DATE(sip400_bronovp182.P18FDE)) = ' . $anio . ''))
            ->orderBy(DB::raw("DATE(sip400_bronovp182.P18FDE)"), 'DESC')
            ->get();
        // dd($salidas);

        Paginator::useBootstrapFour();

            if($request->legajo) {
                $legajo_coded = $request->legajo;
                $year = $request->query('year', date('Y'));
                $month = $request->query('month', date('m'));
                return view('gerencial.acceso', compact('accesos', 'salidas', "infoUsuario", "legajo_coded", "year", "month"));
            }
        return view('acceso', compact('accesos', 'salidas'));
    }

    public function novedades(Request $request)
    {
        $infoUsuario  = Migweba::where('A01A01', Auth::user()->primario()->first()->A01A01)
            ->first();
        $legajo = $infoUsuario->A01A01;
        //dd($legajo, $infoUsuario);

        $start = $request->start;
        $end = $request->end;
        $fichadasFinales = array();
        // Limpiar zona horaria si existe
        $start = preg_replace('/[Z+-]\d{2}:\d{2}$/', '', $start);
        $end = preg_replace('/[Z+-]\d{2}:\d{2}$/', '', $end);

        $ts1 = strtotime($start);
        $ts2 = strtotime($end);

        if ($ts1 === false || $ts2 === false) {
            return Response::json([]);
        }

        $inicio = substr($start, 0, 10);
        $fin = substr($end, 0, 10);

        $desde = str_replace('-', '', $inicio);
        $hasta = str_replace('-', '', $fin);


        $novedades = Novp18::select([
            'novp05.codigo AS title',
            DB::raw('CASE WHEN P18HDE != "" AND P18HDE != ":" THEN DATE_FORMAT(TIMESTAMP(P18FDE,P18HDE),"%Y-%m-%dT%T") ELSE DATE_FORMAT(P18FDE,"%Y-%m-%d")END AS start'),
            DB::raw('CASE WHEN P18DNO > 1 THEN CASE WHEN P18HHA != ":" AND  P18HHA <> "" THEN DATE_FORMAT(TIMESTAMP(P18FHA,P18HHA),"%Y-%m-%dT%T") ELSE DATE_FORMAT(P18FHA,"%Y-%m-%dT23:59:00") END ELSE CASE WHEN P18HHA != ":" AND P18HHA != "" THEN DATE_FORMAT(TIMESTAMP(P18FHA,P18HHA),"%Y-%m-%dT%T") ELSE DATE_FORMAT(P18FHA,"%Y-%m-%d") END END AS end'),
            'novp05.descripcion',
            DB::raw('IF(P18JUS = "n" OR P18JUS = "V" , "red",IF(P18JUS = "Z" AND (novp05.A05SME = "S" OR novp05.A05DME = "S"), "#ff5c01", IF(novp05_secciones.horario > 1, "#cc66cc", "#009999"))) AS color'),
            //DB::raw('"#009999" AS color'),
            DB::raw('IF(P18JUS = "Z", "#000000", "#FFFFFF") AS textColor'),
            'P18NOV AS novedad',
            'P18LEG AS legajo',
            'P18LCA AS usuario',
            DB::raw('CASE WHEN P18HDE != "" AND P18HDE != ":" THEN "false" ELSE "true" END AS allday'),
        ])
            ->leftJoin('novp05', 'P18CNO', 'novp05.codigo')
            ->leftJoin('novp05_secciones', 'novp05_secciones.codigo', 'P18CNO')
            ->where('P18JUS', '<>', 'o')
            ->where('P18CNO', '<>', '104')
            ->where('P18LEG', $legajo)
            //->where(DB::raw("(P18FDE BETWEEN DATE_FORMAT('$inicio', '%Y%m%d') AND DATE_FORMAT('$fin', '%Y%m%d') OR P18FHA BETWEEN DATE_FORMAT('$inicio', '%Y%m%d') AND DATE_FORMAT('$fin', '%Y%m%d'))"))
            ->where('P18FDE', '<=', $hasta)
            ->where('P18FHA', '>=', $desde)
            ->where('novp05.A05INF', '<>', 'S')
            ->where('novp05.A05NRH', 'N')
            #->where('novp05_secciones.horario', 1)
            ->get();

        //dd($novedades);

        // $novedades = $infoUsuario->novedades()->get();
        foreach ($novedades as $novedad) {
            $novedad->adjuntos = Adjunto::where('novedad', $novedad->novedad)
                ->where('legajo', $novedad->legajo)->pluck('usuario', 'nombre')->toArray();
        }

        return response($novedades, 200);
    }

    public function pendientes(Request $request)
    {
        $infoUsuario  = Migweba::where('A01A01', Auth::user()->primario()->first()->A01A01)
            ->first();
        $legajo = $infoUsuario->A01A01;
        // $pendientes = $infoUsuario->pendientes()->get();

        $start = $request->start;
        $end = $request->end;
        $fichadasFinales = array();
        // Limpiar zona horaria si existe
        $start = preg_replace('/[Z+-]\d{2}:\d{2}$/', '', $start);
        $end = preg_replace('/[Z+-]\d{2}:\d{2}$/', '', $end);

        $ts1 = strtotime($start);
        $ts2 = strtotime($end);

        if ($ts1 === false || $ts2 === false) {
            return Response::json([]);
        }

        $inicio = substr($start, 0, 10);
        $fin = substr($end, 0, 10);

        $pendientes = SinFirma::select([
            'novp05.codigo AS title',
            DB::raw('CASE WHEN P18HDE != "" THEN DATE_FORMAT(TIMESTAMP(P18FDE,P18HDE),"%Y-%m-%dT%T") ELSE DATE_FORMAT(P18FDE,"%Y-%m-%d")END AS start'),
            DB::raw('CASE WHEN P18DNO > 1 THEN	CASE WHEN P18HHA != ":" AND P18HHA != "" THEN DATE_FORMAT(TIMESTAMP(P18FHA,P18HHA),"%Y-%m-%dT%T") ELSE DATE_FORMAT(P18FHA,"%Y-%m-%dT23:59:00") END ELSE CASE WHEN P18HHA != ":" AND P18HHA != "" THEN DATE_FORMAT(TIMESTAMP(P18FHA,P18HHA),"%Y-%m-%dT%T") ELSE DATE_FORMAT(P18FHA,"%Y-%m-%d") END	END as end'),
            'novp05.descripcion',
            DB::raw('"#000000" AS color'),
            DB::raw('"#FFFFFF" AS textColor'),
            'P18NOV AS novedad',
            'P18LEG AS legajo',
            'P18LCA AS usuario',
            DB::raw('CASE WHEN P18HDE != "" THEN "false" ELSE "true" END AS allday'),
        ])
            ->leftJoin('novp05', 'P18CNO', 'novp05.codigo')
            ->where('P18CNO', '<>', '104')
            ->where('P18LEG', $legajo)
            ->where(DB::raw("(P18FDE BETWEEN DATE_FORMAT('$inicio', '%Y%m%d') AND DATE_FORMAT('$fin', '%Y%m%d') OR P18FHA BETWEEN DATE_FORMAT('$inicio', '%Y%m%d') AND DATE_FORMAT('$fin', '%Y%m%d'))"))
            ->where('novp05.A05INF', '<>', 'S')
            ->get();

        foreach ($pendientes as $pendiente) {
            $pendiente->adjuntos = Adjunto::where('novedad', $pendiente->novedad)
                ->where('legajo', $pendiente->legajo)->pluck('usuario', 'nombre')->toArray();
        }



        return response($pendientes, 200);
    }

    public function feriados()
    {
        $feriados = Novp25::selectRaw('P25DES as descripcion
        , DATE_FORMAT(`P25FEC`,"%Y-%m-%d") as start, "#add9e6" as color, "background" as display,
        if(P25TIP = "F","FERIADO",IF(P25TIP = "N","NO LABORABLE",IF(P25TIP = "A","ASUETO",""))) AS title')
            ->get();

        return response($feriados, 200);
    }

    public function fichadas(Request $request)
    {
        $infoUsuario  = Migweba::where('A01A01', Auth::user()->primario()->first()->A01A01)
            ->first();

        $start = $request->start;
        $end = $request->end;
        $fichadasFinales = array();
        // Limpiar zona horaria si existe
        $start = preg_replace('/[Z+-]\d{2}:\d{2}$/', '', $start);
        $end = preg_replace('/[Z+-]\d{2}:\d{2}$/', '', $end);

        $ts1 = strtotime($start);
        $ts2 = strtotime($end);

        if ($ts1 === false || $ts2 === false) {
            return Response::json([]);
        }

        $dias = floor(abs($ts2 - $ts1) / 86400); // 86400 = segundos en un día

        $inicio = substr($start, 0, 10);
        $fin = substr($end, 0, 10);
        if ($dias == 1) {
            //para el detalle
            $fichadas = Fichada::selectRaw("SUBSTRING(sv_fichadas.TIPO, LOCATE('.', sv_fichadas.TIPO) + 1) AS title, DATE_FORMAT(sv_fichadas.DATE, '%Y-%m-%dT%H:%i:%s') AS start, '' AS 'end', '#228855' AS color")
                ->where("sv_fichadas.DNI", Auth::user()->dni)
                ->where(DB::raw("sv_fichadas.DATE BETWEEN '$inicio' AND '$fin'"))
                ->get();

            $franquicias = Novp18::selectRaw("sip400_bronovp182.P18CNO AS title, DATE_FORMAT(sip400_bronovp182.P18FDE, '%Y-%m-%dT%H:%i:%s') AS start, '' AS 'end', '#228855' AS color")
                ->where("P18DAG", Auth::user()->dni)
                ->where("P18CNO", "Ato")
                ->where('P18JUS', '<>', 'o')
                ->where(DB::raw("(P18FDE BETWEEN DATE_FORMAT('$inicio', '%Y%m%d') AND DATE_FORMAT('$fin', '%Y%m%d') OR P18FHA BETWEEN DATE_FORMAT('$inicio', '%Y%m%d') AND DATE_FORMAT('$fin', '%Y%m%d'))"))
                ->get();

            // Agregar fichadas
            foreach ($fichadas as $f) {
                $evento = new stdClass();
                $evento->title = $f->title;
                $evento->start = $f->start;
                $evento->end = $f->end;
                $evento->color = $f->color;
                $fichadasFinales[] = $evento;
            }

            // Agregar franquicias (novedades)
            foreach ($franquicias as $fr) {
                $evento = new stdClass();
                $evento->title = $fr->title;
                $evento->start = $fr->start;
                $evento->end = $fr->end;
                $evento->color = $fr->color;
                $fichadasFinales[] = $evento;
            }
        } else {
            //para la suma en la vista principal
            $fichadas = Fichada::selectRaw("
                DATE(sv_fichadas.DATE) as fecha_completa,
                sv_fichadas.DATE,
                sv_fichadas.HORA,
                TRIM(SUBSTRING(sv_fichadas.TIPO, LOCATE('.', sv_fichadas.TIPO) + 1)) AS tipo
            ")
                ->where("sv_fichadas.DNI", Auth::user()->dni)
                ->where(DB::raw("sv_fichadas.DATE BETWEEN '$inicio' AND '$fin'"))
                ->where(DB::raw("NOT EXISTS (
                    SELECT 1
                    FROM sv_usrps37 s
                    WHERE s.S37A01 = $infoUsuario->A01A01
                    AND s.S37J78 <> 'ATL'
                    AND DATE(sv_fichadas.DATE) BETWEEN
                        DATE(CONCAT('20', SUBSTRING(s.S37U47, 2, 6)))
                        AND
                        DATE(CONCAT('20', SUBSTRING(s.S37T03, 2, 6)))
            )"))
                ->orderBy('sv_fichadas.DATE')
                ->orderBy('sv_fichadas.HORA')
                ->get();

            $franquicias = Novp18::selectRaw("P18FDE AS fecha_nov,
                SUM(
                    (SUBSTRING(P18HHA, 1, 2) * 3600 + SUBSTRING(P18HHA, 3, 2) * 60) -
                    (SUBSTRING(P18HDE, 1, 2) * 3600 + SUBSTRING(P18HDE, 3, 2) * 60)
                    ) AS segundos_novedad")
                ->where("P18DAG", Auth::user()->dni)
                ->where("P18CNO", "Ato")
                ->where('P18JUS', '<>', 'o')
                ->where(DB::raw("(P18FDE BETWEEN DATE_FORMAT('$inicio', '%Y%m%d') AND DATE_FORMAT('$fin', '%Y%m%d') OR P18FHA BETWEEN DATE_FORMAT('$inicio', '%Y%m%d') AND DATE_FORMAT('$fin', '%Y%m%d'))"))
                ->groupBy("P18FDE")
                ->get();

            // 1. Convertir $franquicias a un array asociativo por fecha (clave: 'YYYY-MM-DD')
            $franquiciasPorDia = array();
            if (!empty($franquicias)) {
                foreach ($franquicias as $fran) {
                    // Asegurarse de que la fecha esté en formato Y-m-d
                    $fecha = date('Y-m-d', strtotime($fran->fecha_nov));
                    $franquiciasPorDia[$fecha] = (int) $fran->segundos_novedad;
                }
            }

            $fichadasPorDia = array();

            foreach ($fichadas as $f) {
                $fecha = substr($f->fecha_completa, 0, 10); // YYYY-MM-DD

                if (!isset($fichadasPorDia[$fecha])) {
                    $fichadasPorDia[$fecha] = array();
                }

                $fichadasPorDia[$fecha][] = $f;
            }

            foreach ($fichadasPorDia as $fecha => $lista) {

                $segundosDia = 0;
                $entrada = null;

                foreach ($lista as $f) {

                    $tipo = strtoupper(trim($f->tipo));
                    $segundos = $this->horaASegundos($f->HORA);

                    if (str_contains($f->tipo, 'ENTRADA')) {
                        $entrada = $segundos;
                    }

                    if (str_contains($f->tipo, 'SALIDA') && $entrada !== null) {
                        if ($segundos > $entrada) {
                            $segundosDia += ($segundos - $entrada);
                        }
                        $entrada = null;
                    }
                }

                // estado del día
                if ($entrada !== null) {
                    $title = ($fecha == date('Y-m-d')) ? 'En curso' : 'Inconsistencia';
                } else {
                    $h = floor($segundosDia / 3600);
                    $m = floor(($segundosDia % 3600) / 60);
                    $title = sprintf('%02d:%02d', $h, $m);
                }

                // sumar franquicia
                $segundosDia += isset($franquiciasPorDia[$fecha]) ? $franquiciasPorDia[$fecha] : 0;

                // evento final
                $evento = new stdClass();
                $evento->title = $title;
                $evento->start = $fecha . 'T00:00:00';
                $evento->end = '';
                $evento->color = ($title == 'Inconsistencia') ? '#fffe00' : '#228855';
                $evento->totalizador = true;

                $fichadasFinales[] = $evento;
            }
        }


        return response($fichadasFinales, 200);
    }

    private function horaASegundos($hora)
    {
        $hora = str_replace(':', '', trim($hora));

        $h = substr($hora, 0, 2);
        $m = substr($hora, 2, 2);
        $s = (strlen($hora) >= 6) ? substr($hora, 4, 2) : 0;

        return ($h * 3600) + ($m * 60) + $s;
    }


    public function bandasHorarias(Request $request)
    {
        setlocale(LC_TIME, 'es_ES.UTF-8');
        $legajo = $request->legajo ? substr(base64_decode($request->legajo), 0, 6) : Auth::user()->primario()->first()->A01A01;
        $infoUsuario  = Migweba::where('A01A01', $legajo)
            ->first();
        // $legajo = $infoUsuario->A01A01;

        $Log = new Log();
        $Log->usuario = Auth::user()->Usuarios;  // o como lo tengas
        $Log->dni     = Auth::user()->dni;
        $Log->menu    = 'Asistencia - acceso a menu asistencia';
        $Log->accion  = 'Bandas Horarias';
        $Log->fecha   = date('Y-m-d H:i:s');
        $Log->save();


        $anio = $request->query('year', date('Y'));
        $mes = $request->query('month', date('m'));
        $nombreMes = strftime('%B', mktime(0, 0, 0, $mes, 1));

        if($request->legajo) {
            $legajo_coded = $request->legajo;
            $year = $request->query('year', date('Y'));
            $month = $request->query('month', date('m'));
            return view('gerencial.bandas', compact("anio", 'mes', 'legajo','legajo_coded', 'nombreMes','infoUsuario', "year", "month"));
        }
        return view('bandas', compact("anio", 'mes', 'legajo', 'nombreMes'));
    }

    public function situacionParticular(Request $request, $legajo)
    {

        $situaciones = Usrps37::selectRaw("DATE_FORMAT(CONCAT('20', SUBSTRING(`S37U47`, 2, 6)),'%Y-%m-%dT%H:%i:%s') as start, DATE_FORMAT(CONCAT('20', SUBSTRING(`S37T03`, 2, 6)),'%Y-%m-%dT%23:%59:%59') as end, '#cccccc' as color, 
                                            true AS totalizador, true AS allDay")
            ->where('S37J78', '<>', 'ATL')
            ->where('S37A01', $legajo)
            ->get();
        return response($situaciones, 200);
    }

    public function envioReclamo(Request $request)
    {
        // ini_set('display_errors', true);
		// error_reporting(E_ALL + E_NOTICE);
        $mailFrom = $request->mailFrom;
        $subject = "Reclamo - " . $request->motivo;
        $body = '
        <!DOCTYPE html>
        <html lang="es">
        <head>
            <meta charset="UTF-8">
            <style>
                body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                .header { background: #009999; padding: 15px; color: white; border-radius: 5px 5px 0 0; }
                .content { padding: 20px; border: 1px solid #ddd; border-radius: 0 0 5px 5px; }
                .field { margin: 10px 0; }
                .label { font-weight: bold; color: #555; }
            </style>
        </head>
        <body>
            <div class="header">
                <h3>Nuevo Reclamo - Inconsistencia fichadas</h3>
            </div>
            <div class="content">
                <div class="field"><span class="label">Motivo:</span> ' . utf8_decode($request->motivo) . '</div>
                <div class="field"><span class="label">Descripción:</span><br>' . utf8_decode(nl2br($request->descripcion)) . '</div>
                <div class="field"><span class="label">Fecha/Hora:</span> ' . date('d/m/Y H:i') . '</div>
                <div class="field"><span class="label">Usuario:</span> ' . utf8_decode($request->nombre) . ' (' . $request->email . ')</div>
                <p><strong>Legajo:</strong> ' . $request->legajo . '</p>
                ' . ($request->banda_pdf_path ? '<p><strong>Adjunto:</strong> Banda horaria solicitada</p>' : '') . '
                <div class="field"><span class="label">dni:</span> ' . $request->dni . '</div>
            </div>
        </body>
        </html>';

        // if (empty($mailFrom)) {
        //     return response()->json(array('success' => false, 'message' => 'El campo "Correo electrónico" es obligatorio'), 400);
        // }

        // if (empty($request->motivo)) {
        //     return response()->json(array('success' => false, 'message' => 'El campo "Motivo" es obligatorio'), 400);
        // }

        // if (empty($request->descripcion)) {
        //     return response()->json(array('success' => false, 'message' => 'El campo "Descripción" es obligatorio'), 400);
        // }

		

        if ($request->banda_pdf_path) {
            $res = Mail::to('palope@mecon.gov.ar')
            ->cc(array('ootero@mecon.gov.ar'))
			->subject($subject)
            ->from($mailFrom)
            ->attach($request->banda_pdf_path)
			->send(utf8_decode($body));
        }
        else {
            $res = Mail::to('palope@mecon.gov.ar')
            ->cc(array('ootero@mecon.gov.ar'))
			->subject($subject)
            ->from($mailFrom)
			->send(utf8_decode($body));
        }

            return response()->json(array('success' => true, 'message' => 'Reclamo enviado correctamente'), 200);
            // return response('Reclamo enviado correctamente', 200);
        // return back()->with('message', 'Reclamo enviado correctamente');


		//dd("ENVIANDO CORREO", $res);
    }
}
