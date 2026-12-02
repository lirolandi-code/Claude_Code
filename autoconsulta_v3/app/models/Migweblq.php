<?php

class Migweblq extends Model
{
    protected $table = 'migweblq';
    public $timestamps = false;
    protected $primaryKey = 'A01A22';

    public function liquidaciones(){
        return $this->belongsTo(Migweblc::class,'HABLIQ','HABLIQ');
    }

    public function ganancias()
    {
        return $this->hasMany(Migweblg::class, 'HABLIQ', 'HABLIQ');
    }

    public function scopeYear(Builder $query, int $anio): void
    {
        $query->where('HABANIO', $anio);
    }
}


