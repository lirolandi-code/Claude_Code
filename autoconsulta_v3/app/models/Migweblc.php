<?php

class Migweblc extends Model
{
    protected $table = 'migweblc';
    protected $primaryKey = 'HABLIQ';

    public function anios()
    {
        return $this->hasMany(Migweblq::class, 'HABLIQ', 'HABLIQ');
    }

}

