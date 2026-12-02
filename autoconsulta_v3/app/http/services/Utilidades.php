<?php

class Utilidades
{
	public static $usuarios = [
		'AACLUR' => ['funcion' => 'ADMINISTRATIVO', 'dni' => 36684915],
		'SSTRAZ' => ['funcion' => 'ADMINISTRATIVO', 'dni' => 24795273],
		'AGRYSZ' => ['funcion' => 'ADMINISTRATIVO', 'dni' => 43241294],
		'LPEREI' => ['funcion' => 'ADMINISTRATIVO', 'dni' => 50387889],
		'NINSAU' => ['funcion' => 'ADMINISTRATIVO', 'dni' => 35166633],
		'JOLOPE' => ['funcion' => 'ADMINISTRATIVO', 'dni' => 17910765],
		'LDEBRI' => ['funcion' => 'ADMINISTRATIVO', 'dni' => 38079509],
		'LCGARRO' => ['funcion' => 'ADMINISTRATIVO', 'dni' => 93953812],
		'PFLYNN' => ['funcion' => 'ADMINISTRATIVO', 'dni' => 33403536],
		'LBENEDETTI' => ['funcion' => 'MEDICO', 'dni' => 29076340],
		'MTABURRIN' => ['funcion' => 'MEDICO', 'dni' => 23553682],
		'SMARTINEZ' => ['funcion' => 'MEDICO', 'dni' => 26416386],
		'PGIORDANO' => ['funcion' => 'MEDICO', 'dni' => 20225709],
		'LMILEI' => ['funcion' => 'MEDICO', 'dni' => 14867795],
		'MDIPER' => ['funcion' => 'MEDICO', 'dni' => 31525962],
		'MROMER1' => ['funcion' => 'MASTER', 'dni' => 36556128],
		'MFERRE' => ['funcion' => 'MASTER', 'dni' => 36556128],
		'SIPADM' => ['funcion' => 'MASTER', 'dni' => 12345678]
	];

	public static $novedades = [
		'Pat' => 2,
		'VACCOV19' => 2,
		'0' => 0,
		'1' => 0,
		'2' => 0,
		'5' => 0,
		'10a' => 1,
		'10a/c' => 1,
		'10a/d' => 1,
		'10a/e' => 0,
		'10a/CD' => 1,
		'10b' => 2,
		'10c' => 2,
		'10c/CD' => 1,
		'10c/50' => 1,
		'10d' => 1,
		'10d/re' => 0,
		'10d/ri' => 0,
		'10d/CD' => 2,
		'10d/50' => 2,
		'10e' => 0,
		'10e/tl' => 0,
		'10ep' => 0,
		'10g' => 2,
		'10g/ne' => 1,
		'10g/EXT' => 2,
		'10j' => 1,
		'10j/c' => 1,
		'10j/CD' => 1,
		'11c' => 0,
		'11c/e' => 0,
		'11c/i' => 0,
		'142bis' => 0,
		'142ter' => 0,
		'15b' => 0
	];

	public static function buscarAgente($dni)
	{
		foreach (self::$usuarios as $key => $value) {
			if ($value['dni'] == $dni) {
				return $key;
			}
		}

		return null;
	}

	public static function convertirFecha($fecha)
	{
		if ($fecha == '0') {
			return "";
		}

		if (strlen($fecha) == 8) {
			return substr($fecha, -2) . '/' . substr($fecha, 4, 2) . '/' . substr($fecha, 0, 4);
		}

		if ($fecha < 2000000) $fecha = '19' . $fecha;
		else $fecha = substr($fecha, 0, 1) . '0' . substr($fecha, 1);

		return substr($fecha, -2) . '/' . substr($fecha, 4, 2) . '/' . substr($fecha, 0, 4);
	}

	public static function convertirCuil($cuil)
	{
		return substr($cuil, 0, 2) . '-' . substr($cuil, 2, 8) . '-' . substr($cuil, -1);
	}

	public static function stripFecha($fecha)
	{
		$fecha = str_replace('-', '', $fecha);

		return $fecha == '' ? 0 : $fecha;
	}

	public static function convertirFechaHtml($fecha, $separador = '-')
	{
		return substr($fecha, 0, 4) . $separador . substr($fecha, 4, 2) . $separador . substr($fecha, -2);
	}

	public static function convertirHora($hora)
	{
		if (strpos($hora, ':') > 0) {
			$h = substr($hora, 0, strpos($hora, ':'));
			$m = substr($hora, strpos($hora, ':') + 1, 2);
			return str_pad($h, 2, '0', STR_PAD_LEFT) . ':' . $m;
		}

		return substr($hora, 0, 2) . ':' . substr($hora, 2, 2);
	}

	public static function convertirDatos($motivo, $examen, $tratamiento, $observaciones)
	{
		$arr = [];

		if ($motivo != 0) $arr[] = $motivo;
		if ($examen != 0) $arr[] = $examen;
		if ($tratamiento != 0) $arr[] = $tratamiento;
		if ($observaciones != 0) $arr[] = $observaciones;

		if (count($arr) == 0) {
			return [
				'motivo' => '',
				'examen' => '',
				'tratamiento' =>  '',
				'observaciones' => ''
			];
		}

		$datos = Serp03::whereIn('MINDEX', $arr)
			->orderByRaw('MINDEX, MORDEN')
			->get();

		return [
			'motivo' => $datos->where('MINDEX', $motivo)->implode('MTEXTO', ''),
			'examen' => $datos->where('MINDEX', $examen)->implode('MTEXTO', ''),
			'tratamiento' =>  $datos->where('MINDEX', $tratamiento)->implode('MTEXTO', ''),
			'observaciones' => $datos->where('MINDEX', $observaciones)->implode('MTEXTO', '')
		];
	}

	public static function obtenerTopes($agente, $medicina = true)
	{
		//SELECT DISTINCT(P18CNO) AS codigo, SUM(P18DNO) AS cuenta
		//FROM sip400_bronovp182
		//LEFT JOIN novp05sm ON novp05sm.codigo = TRIM(LEADING "0" FROM sip400_bronovp182.P18CNO)
		//WHERE sip400_bronovp182.P18LEG = 650162 AND novp05sm.A05SME = 'S'
		//GROUP BY P18CNO

		$usado = [];
		$topes = [];

		$tabla_usado = Novp18::selectRaw('P18CNO as codigo, P18DNO as dias, P18FDE as desde, P18FHA as hasta')
			->leftJoin('novp05sm', 'novp05sm.codigo', new Expression('TRIM(LEADING "0" FROM sip400_bronovp182.P18CNO)'))
			->where('sip400_bronovp182.P18LEG', $agente);
		if ($medicina) {
			$tabla_usado = $tabla_usado->where('novp05sm.A05SME', 'S');
		} else {
			$tabla_usado = $tabla_usado->where('novp05sm.A05SME', '!=', 'S');
		}
		$tabla_usado = $tabla_usado->get();

		foreach ($tabla_usado as $item) {
			$anio = substr($item->desde, 0, 4);
			if ((int)$item->dias > 1 && substr($item->desde, 0, 4) != substr($item->hasta, 0, 4)) {
				$inicio = Carbon::parse(self::convertirFechaHtml($item->desde));
				$inicio2 = Carbon::parse($inicio)->endOfYear();
				$fin = Carbon::parse(self::convertirFechaHtml($item->hasta));

				$dias1 = $inicio->diffInDays($inicio2);
				$dias2 = $fin->diffInDays($inicio) - $dias1;

				$usado[$item->codigo][$anio] = $usado[$item->codigo][$anio] + (int)$dias1;

				$anio = substr($item->hasta, 0, 4);
				$usado[$item->codigo][$anio] = $usado[$item->codigo][$anio] + (int)$dias2;

				$usado[$item->codigo]['total'] = $usado[$item->codigo]['total'] + (int)$item->dias;
			} else {
				$usado[$item->codigo][$anio] = $usado[$item->codigo][$anio] + (int)$item->dias;

				$usado[$item->codigo]['total'] = $usado[$item->codigo]['total'] + (int)$item->dias;
			}
		}

		$tabla_topes = Novp15::leftJoin('novp05sm', 'novp15.P15CNO', 'novp05sm.codigo');
		if ($medicina) {
			$tabla_topes = $tabla_topes->where('novp05sm.A05SME', 'S');
		} else {
			$tabla_topes = $tabla_topes->where('novp05sm.A05SME', '!=', 'S');
		}
		$tabla_topes = $tabla_topes->where('P15TOP', '!=', 0)->get();

		foreach ($tabla_topes as $tope) {
			$codigo = trim($tope->P15CNO);
			if (is_numeric($codigo)) {
				$codigo = str_pad($codigo, 3, '0', STR_PAD_LEFT);
			}
			$topes[$codigo][$tope->P15PTO] = (int)$tope->P15TOP;
		}

		return [
			'usado' => $usado,
			'topes' => $topes
		];
	}


	public static function cargarNovp18Agente($agente)
	{
		if (request()->server['HTTP_HOST'] != 'localhost') {
			while (file_exists('/transferencias/bajadas/NOVP18TR.CSV.lock')) {
				sleep(1);
			}

			touch('/transferencias/bajadas/NOVP18TR.CSV.lock');
			//FuncionJson::ejecutar("CALL GE1LENOVC PARM('" . str_pad($agente, 6, '0', STR_PAD_LEFT) . "')");
			shell_exec("sudo -u root rm /transferencias/bajadas/NOVP18TR.CSV");
			Process::timeout(10)->run("sudo -u root sh /sip400/scripts/runcl.sh " . str_pad($agente, 6, '0', STR_PAD_LEFT));
			shell_exec("sudo -u root chmod 777 /transferencias/bajadas/NOVP18TR.CSV");

			DB::statement("DELETE FROM sip400_bronovp182 where P18LEG = $agente");
			shell_exec("cat /transferencias/bajadas/NOVP18TR.CSV | tr '\200-\377' ' ' | tr -d '\"' > /transferencias/bajadas/NOVP18TR.CSV.mysql");
			$ctl = "LOAD DATA INFILE '/transferencias/bajadas/NOVP18TR.CSV.mysql' INTO TABLE milegajo.sip400_bronovp182 FIELDS TERMINATED BY ';' ENCLOSED BY '\"' (@P18LEG,@P18NOV,@P18DEM,@P18DAG,@P18CNO,@P18NOA,@P18NOC,@P18FCO,@P18FNO,@P18NFA,@P18ACE,@P18REC,@P18DNO,@P18FDE,@P18FHA,@P18FRA,@P18OJE,@P18DEP,@P18ONO,@P18HCO,@P18FFI,@P18HFI,@P18LFI,@P18LCA,@P18JUS,@P18CCO,@P18FME,@P18HME,@P18LME,@P18PAR,@P18SFT,@P18SFC,@P18FTR,@P18FTA,@P18HDE,@P18HHA,@P18SCO,@P18SFD,@P18SFH,@P18SFA,@P18USR,@P18HOR,@P18A.O,@P18DOM,@P18OJF,@P18CGH,@P18SEQ) SET P18LEG=TRIM(@P18LEG),P18NOV=TRIM(@P18NOV),P18DEM=TRIM(@P18DEM),P18DAG=TRIM(@P18DAG),P18CNO=TRIM(@P18CNO),P18NOA=TRIM(@P18NOA),P18NOC=TRIM(@P18NOC),P18FCO=TRIM(@P18FCO),P18FNO=TRIM(@P18FNO),P18NFA=TRIM(@P18NFA),P18ACE=TRIM(@P18ACE),P18REC=TRIM(@P18REC),P18DNO=TRIM(@P18DNO),P18FDE=TRIM(@P18FDE),P18FHA=TRIM(@P18FHA),P18FRA=TRIM(@P18FRA),P18OJE=TRIM(@P18OJE),P18DEP=TRIM(@P18DEP),P18ONO=TRIM(@P18ONO),P18HCO=TRIM(@P18HCO),P18FFI=TRIM(@P18FFI),P18HFI=TRIM(@P18HFI),P18LFI=TRIM(@P18LFI),P18LCA=TRIM(@P18LCA),P18JUS=TRIM(@P18JUS),P18CCO=TRIM(@P18CCO),P18FME=TRIM(@P18FME),P18HME=TRIM(@P18HME),P18LME=TRIM(@P18LME),P18PAR=TRIM(@P18PAR),P18SFT=TRIM(@P18SFT),P18SFC=TRIM(@P18SFC),P18FTR=TRIM(@P18FTR),P18FTA=TRIM(@P18FTA),P18HDE=TRIM(@P18HDE),P18HHA=TRIM(@P18HHA),P18SCO=TRIM(@P18SCO),P18SFD=TRIM(@P18SFD),P18SFH=TRIM(@P18SFH),P18SFA=TRIM(@P18SFA),P18USR=TRIM(@P18USR),P18HOR=TRIM(@P18HOR),`P18A.O`=TRIM(@P18A.O),P18DOM=TRIM(@P18DOM),P18OJF=TRIM(@P18OJF),P18CGH=TRIM(@P18CGH),P18SEQ=TRIM(@P18SEQ)";
			DB::unprepared($ctl);
			unlink('/transferencias/bajadas/NOVP18TR.CSV.lock');
		}
	}




	public static function verificarNovedad($agente, $codigo, $desde, $hasta)
	{
		dump($agente, $codigo, $desde, $hasta);
	}

	// public static function convertirFecha($fecha)
    // {
    //     $fecha = trim($fecha);

    //     // Si tiene 7 dígitos (ej: 2060511)
    //     if (strlen($fecha) == 7) {
    //         $anio = 2000 + intval(substr($fecha, 1, 2));
    //         $mes  = substr($fecha, 3, 2);
    //         $dia  = substr($fecha, 5, 2);
    //     }
    //     // Si tiene 6 dígitos (ej: 890102)
    //     elseif (strlen($fecha) == 6) {
    //         $anio = 1900 + intval(substr($fecha, 0, 2));
    //         $mes  = substr($fecha, 2, 2);
    //         $dia  = substr($fecha, 4, 2);
    //     } else {
    //         return false; // formato inválido
    //     }

    //     return sprintf("%02d/%02d/%04d", $dia, $mes, $anio);
    // }
}
