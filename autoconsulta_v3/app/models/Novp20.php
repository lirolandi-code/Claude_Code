<?php

class Novp20 extends Model
{
    protected $table = 'novp20';
    protected $primaryKey = 'P20LEG';


    public function migweba()
    {
        return $this->belongsTo(Migweba::class, 'P20LEG', 'legajo');
    }

    public function descripcion()
    {
        return $this->hasMany(Novp05::class, 'P20NOV', 'codigo');
    }

}

