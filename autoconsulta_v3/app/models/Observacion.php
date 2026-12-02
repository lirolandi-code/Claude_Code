<?php

class Observacion extends Model
{
    public $timestamps = false;

    protected $primaryKey = 'id';

    protected $table = 'novp18_obs';

    public function usuario_carga()
    {
        return $this->belongsTo(Migweba::class, 'creador_dni', 'nro_doc');
    }

}
