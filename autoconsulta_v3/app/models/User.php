<?php

class User extends Authenticatable
{
    use HasFeatures, Notifiable;

    protected $table = 'Usuariosweb';

    protected $primaryKey = 'Usuarios';

    public $timestamps = false;

    protected $hidden = ['Contrasena'];

    


    public function getAuthPassword()
    {
        return $this->Contrasena;
    }

    /*
    public function isAdmin() : Attribute
    {
        return new Attribute(
            get: fn() => $this->roles->pluck('name')->contains('Administrador')
        );
    }
    */
   
    public function getImageAttribute() 
    {
        // if (Storage::exists('users/'.$this->dni.'.jpg'))
        //     return asset('storage/users/' . $this->dni . '.jpg');
        $datos_legajo = Migweba::where('A01A22', $this->dni)->first();
        // dd($datos_legajo);
        $foto = $datos_legajo->Fotolegajo()->first();
        if($foto)
        {
            return asset("assets/docs/".$foto->fotos->Nombre);
        }

        return asset("assets/images/not-found.png");
    }

    public function primario()
    {
        return $this->hasOne(Migweba::class, 'A01A22', $this->dni)
                ->select('sv_usrpa01.A01A01')
                ->leftJoin('sv_usrpo10', 'sv_usrpa01.A01A01', 'sv_usrpo10.O10A01')
                ->leftJoin('sv_usrpq19', 'sv_usrpa01.A01A01', 'sv_usrpq19.Q19A01')
                // ->whereIn('O10O08', [1,2,3,4,5,6])
                // ->where('sv_usrpa01.A01A18','M')
                // ->where('sv_usrpa01.A01A05', '<>', 'S')
                ->where('sv_usrpa01.A01A41', 0)
                ->where('sv_usrpq19.Q19Z87', 'R')
                ->where('sv_usrpa01.A01A22', $this->dni);
    }

    protected function nombre(): Attribute
    {
        return new Attribute(
            get: fn ($value) => $value?? $this->nombre
        );
    }
    /* public function getEmailAttribute($value)
    {
        return Str::mask($value, '*', 1, '@');
    } */
    
}

