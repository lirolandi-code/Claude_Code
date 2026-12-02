<?php

class Novp05 extends Model
{
    public $timestamps = false;

    protected $primaryKey = 'codigo';

    protected $table = 'novp05';

    public function secciones()
    {
        return $this->hasMany(Seccion::class, 'cod_nov', 'codigo')
            ->where('paso', '!=', 0)
            ->select('cod_nov', 'idSeccion')
            ->orderBy('paso');
    }

    public function restricciones()
    {
        return $this->hasMany(Restriccion::class, 'novedad', 'codigo')
            ->addSelect('estpref0.ESTNOM', 'ddupref0.DDUDES')
            ->leftJoin('estpref0', 'estpref0.ESTCES', 'novp05_restricciones.estructura')
            ->leftJoin('ddupref0', 'ddupref0.DDUCOD', 'novp05_restricciones.campo')
            ->orderBy('id');
    }
}

