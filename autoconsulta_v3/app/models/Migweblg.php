<?php

class Migweblg extends Model
{
    protected $table = 'migweblg';
    protected $primaryKey = 'A07A01';

    public function ganancias(){
        return $this->belongsTo(Migweba::class,'A07A01','legajo');
    }

    public function liquidaciones()
    {
        return $this->belongsTo(Migweblq::class, 'HABLIQ', 'HABLIQ');
    }
}

