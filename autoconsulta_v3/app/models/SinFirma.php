<?php

class SinFirma extends Model
{
    public $timestamps = false;

    protected $primaryKey = 'P18NOV';

    protected $table = 'novp18_sinfirma';

    public function agente()
    {
        return $this->belongsTo(Migweba::class, 'legajo', 'P18LEG');
    }
}
