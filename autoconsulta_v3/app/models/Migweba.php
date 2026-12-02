<?php

class Migweba extends Model
{
    protected $table = 'sv_usrpa01';
    protected $primaryKey = 'A01A01';

    public function liquidaciones()
    {
        return $this->hasMany(Migweblq::class, 'A01A22', 'A01A22')
                    ->leftJoin('migweblc', 'migweblq.HABLIQ', 'migweblc.HABLIQ')
                    ->addSelect(['migweblc.HABDES','migweblc.HABFED AS FECHA_APO','migweblc.HABMES AS FECHA_PAGO'])
                    ->where('migweblc.ESTADO','C')
                    ->orderBy('migweblq.A04A13', 'ASC');
    }

    public function liquidacionesListado()
    {
        return $this->hasMany(Migweblq::class, 'A01A22', 'A01A22')
                    ->select([
                        'migweblq.HABLIQ',
                        'migweblq.HABMES',
                        'migweblq.HABANIO',
                        'migweblq.A04A01',
                        DB::raw('MAX(migweblc.HABDES) AS HABDES'),
                        DB::raw('MAX(migweblc.HABFED) AS FECHA_APO'),
                        DB::raw('MAX(migweblc.HABMES) AS FECHA_PAGO'),
                        // DB::raw('MAX(migweblc.ESTADO) AS CERRADA'),
                        ])
                        ->leftJoin('migweblc', 'migweblq.HABLIQ', 'migweblc.HABLIQ')
                        ->where('migweblc.ESTADO','C')
                        ->groupBy(
                            'HABLIQ,
                            migweblq.HABMES,
                            migweblq.HABANIO,
                            migweblq.A04A01'
                        )
                        ->orderBy('migweblq.HABMES', 'desc');
    }

    public function ganancias()
    {
        return $this->hasMany(Migweblg::class, 'A07A01', 'A01A01');
    }


    public function totalizador()
    {
        return $this->hasMany(Novp20::class, 'P20LEG', 'A01A01')
                    ->select([
                        'P20NOV',
                        DB::raw('SUM(P20SDO) AS P20SDO'),
                        'P20ANY',
                        'novp05.descripcion'
                    ])
                    ->leftJoin('novp05', 'novp05.codigo', 'P20NOV')
                    ->groupBy('P20NOV , P20ANY, novp05.descripcion')
                    ->orderBy('P20ANY', 'desc');
    }

    public function novedades()
    {
        return $this->hasMany(Novp18::class, 'P18LEG', 'A01A01')
                    ->select([
                        'novp05.codigo AS title',
                        DB::raw('CASE WHEN P18HDE != "" AND P18HDE != ":" THEN DATE_FORMAT(TIMESTAMP(P18FDE,P18HDE),"%Y-%m-%dT%T") ELSE DATE_FORMAT(P18FDE,"%Y-%m-%d")END AS start'),
                        DB::raw('CASE WHEN P18DNO > 1 THEN	CASE WHEN P18HHA != "" 	THEN DATE_FORMAT(TIMESTAMP(P18FHA,P18HHA),"%Y-%m-%dT%T") ELSE DATE_FORMAT(P18FHA,"%Y-%m-%dT23:59:00") END ELSE CASE WHEN P18HHA != "" THEN DATE_FORMAT(TIMESTAMP(P18FHA,P18HHA),"%Y-%m-%dT%T") ELSE DATE_FORMAT(P18FHA,"%Y-%m-%d") END	END as end'),
                        'novp05.descripcion',
                        DB::raw('IF(P18JUS = "s", " ", IF(P18JUS = "n", "red",IF(P18JUS = "Z", "#ff5c01", " "))) AS color'),
                        DB::raw('IF(P18JUS = "Z", "#000000", "#FFFFFF") AS textColor'),
                        'P18NOV AS novedad',
                        'P18LEG AS legajo',
                        'P18LCA AS usuario',
                        DB::raw('CASE WHEN P18HDE != "" AND P18HDE != ":" THEN "false" ELSE "true" END AS allday'),
                    ])
                    ->leftJoin('novp05', 'P18CNO', 'novp05.codigo')
                    ->where('P18JUS', '<>', 'o')
                    ->where('P18CNO', '<>', '104');
    }

    public function pendientes()
    {
        return $this->hasMany(SinFirma::class, 'P18LEG', 'A01A01')
                    ->select([
                        'novp05.codigo AS title',
                        DB::raw('CASE WHEN P18HDE != "" THEN DATE_FORMAT(TIMESTAMP(P18FDE,P18HDE),"%Y-%m-%dT%T") ELSE DATE_FORMAT(P18FDE,"%Y-%m-%d")END AS start'),
                        DB::raw('CASE WHEN P18DNO > 1 THEN	CASE WHEN P18HHA != "" 	THEN DATE_FORMAT(TIMESTAMP(P18FHA,P18HHA),"%Y-%m-%dT%T") ELSE DATE_FORMAT(P18FHA,"%Y-%m-%dT23:59:00") END ELSE CASE WHEN P18HHA != "" THEN DATE_FORMAT(TIMESTAMP(P18FHA,P18HHA),"%Y-%m-%dT%T") ELSE DATE_FORMAT(P18FHA,"%Y-%m-%d") END	END as end'),
                        'novp05.descripcion',
                        DB::raw('"#000000" AS color'),
                        DB::raw('"#FFFFFF" AS textColor'),
                        'P18NOV AS novedad',
                        'P18LEG AS legajo',
                        'P18LCA AS usuario',
                        DB::raw('CASE WHEN P18HDE != "" THEN "false" ELSE "true" END AS allday'),
                    ])
                    ->leftJoin('novp05', 'P18CNO', 'novp05.codigo')
                    ->where('P18CNO', '<>', '104');
    }


    public function periodos()
    {
        return $this->hasMany(Usrpp33::class, 'P33A01', 'A01A01')
            ->where('P33W69', '>=', (date('Y') - 2));
    }

    public function familiares()
    {
        return $this->hasMany(Migwebf::class, 'fam_legajo', 'A01A01')
            ->selectRaw('fam_legajo, fam_parentesco, fam_nombre');
    }

    public function dependencia()
    {
        return $this->hasOne(Usrpp20::class, 'P20A01', 'A01A01');
    }

    public function cursos()
    {
        return $this->hasMany(Migwebc::class, 'O71A01', 'A01A01')
        ->join('nr_infinite_curpdat0', 'sv_usrpo71.O71S74', 'nr_infinite_curpdat0.CURCOD')
        ->addSelect('nr_infinite_curpdat0.CURDES', 'nr_infinite_curpdat0.CURCRE')
        ->orderBy(O71S31, 'DESC');
    }

    public function observaciones(){
        return $this->hasMany(Observacion::class, 'agente_dni', 'A01A22');
    }

    public function Fotolegajo()
    {
        return $this->hasMany(Fotolegajo::class, 'legajo', 'A01A01');
    }

    public function contrato()
    {
        return $this->hasMany(Usrps08::class,'S08A01','A01A01');
    }

    public function domicilio()
    {
        return $this->hasMany(Usrpo63::class,'O63A01','A01A01');
    }

    public function datosBasicos()
    {
        return $this->hasMany(Usrpo74::class,'O74A01','A01A01');
    }

    public function estudios()
    {
        return $this->hasMany(Usrpo87::class,'O87A01','A01A01')
                ->select('sv_usrpo87.O87T40')
                ->addSelect('nr_infinite_tabpdat2.TABNOM')
                ->leftJoin('nr_infinite_tabpdat2', 'sv_usrpo87.O87T81', 'nr_infinite_tabpdat2.TABITE')
                ->where('nr_infinite_tabpdat2.TABCOD', 'TES')
                ->orderBy('nr_infinite_tabpdat2.TABNUM', 'DESC');
    }

    public function usrpo10()
    {
        return $this->hasMany(Usrpo10::class,'O10A01','A01A01');
    }

    public function form1359()
    {
        return $this->hasOne(F1359::class, 'LEGAJO', 'A01A01');
    }
}

