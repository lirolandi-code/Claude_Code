<?php

class F1359 extends Model
{
    protected $table = 'f1359';
    protected $primaryKey = 'LEGAJO';
    public $timestamps = false;

    public function migweba()
    {
        return $this->belongsTo(Migweba::class, 'LEGAJO', 'A01A01');
    }
}

