<?php

class HashController extends Controller
{

    public function hash(Request $request) {
        // Validar que se envíe la contraseña
        $request->validate([
            'password' => 'required',
        ]);
    
        // Obtener la contraseña del cuerpo de la solicitud
        
        $plainPassword = $request->password;
        // Hashear la contraseña
        $hashedPassword = Hash::make($plainPassword);
        //dd($hashedPassword);
        // Devolver la contraseña hasheada como respuesta JSON
        return response([
            'password' => $plainPassword,
            'hashed_password' => $hashedPassword,
        ],200);
    }
    public function verify (Request $request) {
        // Validar que se envíe la contraseña y el hash
        // $request->validate([
        //     'password' => 'required|string|min:6',
        //     'hashed_password' => 'required|string',
        // ]);
    
        // Obtener la contraseña y el hash del cuerpo de la solicitud
        $plainPassword = $request->input('password');
        $hashedPassword = $request->input('hashed_password');
    
        // Verificar la contraseña
        $isValid = Hash::check($plainPassword, $hashedPassword);
    
        // Devolver el resultado de la verificación como respuesta JSON
        return response()->json([
            'is_valid' => $isValid,
        ], 200);
    }

    public function alta(Request $request) {
        // Validar que se envíe la contraseña
        $request->validate([
            'usuario' => 'required',
            'password' => 'required',
            'dni' => 'required',
            'nombre' => 'required',
            'email' => 'email',
        ]);
    
        // Obtener la contraseña del cuerpo de la solicitud
        $plainPassword = $request->password;
        $usuario = $request->usuario;
        $dni = $request->dni;
        $nombre = $request->nombre;
        $email = $request->email;
    
        // Hashear la contraseña
        $hashedPassword = Hash::make($plainPassword);
    
        // Guardar el usuario con la contraseña hasheada
        User::create([
            'Usuarios' => $usuario,
            'Contrasena' => $hashedPassword,
            'dni' => $dni,
            'contrasenavieja' => $plainPassword,
            'nombre' => $nombre,
            'email' => $email,
            // Otros campos necesarios para el usuario
        ]);
    
        // Devolver una respuesta de éxito
        return response(['message' => 'Usuario creado exitosamente'], 201);
    }

    public function blanqueo(Request $request, $dni): mixed
    {       
        // // Validar que se envíe la contraseña
        // $request->validate([
        //     'usuario' => 'required'
        // ]);

        // Obtener el usuario del cuerpo de la solicitud
        // $usuario = $request->usuario;
        $usuario = $dni;

        // Buscar el usuario en la base de datos
        $user = User::where('Usuarios', $usuario)->first();
        if (!$user) {
            return response(['error' => 'Usuario no encontrado'], 404);
        }
        // Generar una nueva contraseña aleatoria
        $resetPass = $user->contrasenavieja;

        $hashedPassword = Hash::make($resetPass);
        // Actualizar la contraseña hasheada del usuario
        $user->Contrasena = $hashedPassword;
        $user->save();

        // Devolver una respuesta de éxito
        return response(['message' => 'Contraseña blanqueada exitosamente, clave: '.$resetPass], 200);
    }

    public function altas(Request $request)
    {
        // Obtener el contenido del body como array asociativo
        $contenidoRaw = $request->input("Usuarios");
        $usuarios = json_decode(json_encode($contenidoRaw), true); // true => convertir a array

        // Validar que sea un arreglo
        if (!is_array($usuarios)) {
            return response(['error' => 'El cuerpo debe ser un arreglo de usuarios'], 400);
        }

        $errores = [];
        $usuariosCreados = [];

        foreach ($usuarios as $index => $datosUsuario) {
            try {
                // Validación
                $validator = Validator::make($datosUsuario, [
                    'usuario' => 'required',
                    'password' => 'required',
                    'dni' => 'required',
                    'nombre' => 'required',
                    'email' => 'email|nullable',
                ]);

                if ($validator->fails()) {
                    throw new ValidationException($validator);
                }

                // Hashear la contraseña
                $hashedPassword = Hash::make($datosUsuario['password']);

                // Crear usuario
                $user = User::create([
                    'Usuarios' => $datosUsuario['usuario'],
                    'Contrasena' => $hashedPassword,
                    'dni' => $datosUsuario['dni'],
                    'contrasenavieja' => $datosUsuario['password'],
                    'nombre' => $datosUsuario['nombre'],
                    'email' => $datosUsuario['email'] ?? null,
                ]);

                $usuariosCreados[] = $user;

            } catch (ValidationException $e) {
                $errores[$index] = $e->errors();
            } catch (Exception $exception) {
                $errores[$index] = 'Error interno al crear este usuario';
            }
        }

        // Si hay errores, devolver respuesta parcial
        if (!empty($errores)) {
            return response([
                'message' => 'Algunos usuarios no se crearon correctamente',
                'usuarios_creados' => $usuariosCreados,
                'errores' => $errores
            ], 207);
        }

        return response(['message' => 'Todos los usuarios fueron creados exitosamente'], 201);
    }

    /*public function listar()
    {
        $usuarios = User::selectRaw('Usuarios, Contrasena, contrasenavieja')->get();

        foreach ($usuarios as $usuario) {
            //$usuario->clave = $usuario->Contrasena;
            $clave2 = Hash::make($usuario->Contrasena);
            $usuario->Contrasena = $clave2;
            $usuario->save();
        }

        dd($usuarios->toArray());
    }*/

}
