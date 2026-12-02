<?php

class FuncionJson
{

    #include('/var/www/html/properties_sistemasv/properties.php');
    #include('/var/www/html/funciones_descarga_JSON/FuncionJason.php');

    public static function sistemaUrl()
    {
        return env('SISTEMA_URL');
    }

    public static function getUser()
    {
        $key = isset($_GET['key']) ? $_GET['key'] : (isset($_SESSION['key']) ? $_SESSION['key'] : '');
        if ($key == '') return null;
        $decoded = explode('*', base64_decode($key));
        return strtoupper($decoded[0]);
    }

    public static function getPassword()
    {
        $key = isset($_GET['key']) ? $_GET['key'] : (isset($_SESSION['key']) ? $_SESSION['key'] : '');
        if ($key == '') return null;
        $decoded = explode('*', base64_decode($key));
        return $decoded[2];
    }

    public static function storeKey()
    {
        if (isset($_GET['key']))
            $_SESSION['key'] = $_GET['key'];
    }

    public static function ejecutar($script, $completo = true)
    {
        if (file_exists('/var/www/html/properties_sistemasv/properties.php')) {
            require('/var/www/html/properties_sistemasv/properties.php');
        } else {
            $sistemaurl = self::sistemaUrl();
        }

        $user = 'SIPADM';
        $pass = 'SIPADM';

        $res = self::SendRequest($user, $sistemaurl, $script, $pass, false);

        return json_decode($res, true);
    }


    private static function SendRequest($user, $url, $comando, $clave = null)
    {
        $urldefine = '' . $url . '/Sv_Web/connectToNovedades';
        //Initiate cURL.
        $ch = curl_init($urldefine);

        //The JSON data.
        $jsonData = array(
            'user' => $user,
            'pass' => $clave
        );

        //Encode the array into JSON.
        $jsonDataEncoded = json_encode($jsonData);

        //Tell cURL that we want to send a POST request.
        //curl_setopt($ch, CURLOPT_POST, 1);

        //Attach our encoded JSON string to the POST fields.
        curl_setopt($ch, CURLOPT_POSTFIELDS, $jsonDataEncoded);

        //Set the content type to application/json
        curl_setopt($ch, CURLOPT_HTTPHEADER, array('Content-Type: application/json'));
        curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);

        //Execute the request
        $result = curl_exec($ch);
        curl_close($ch);

        $response = substr($result, strpos($result, 'responseString', 100));
        $sessionString = substr($response, 17, strpos($response, '"') - 2);
        $url2 = '' . $url . '/Sv_Web/gap/dinamicoReporte/' . $sessionString . '';
        //var_dump($url2);

        //Initiate cURL.
        $ch2 = curl_init($url2);

        //The JSON data.
        $jsonData2 = array(
            "call" => "" . $comando . ""
        );

        $jsonDataEncoded2 = json_encode($jsonData2);

        //Tell cURL that we want to send a POST request.
        //curl_setopt($ch2, CURLOPT_POST, 1);

        //Attach our encoded JSON string to the POST fields.
        curl_setopt($ch2, CURLOPT_POSTFIELDS, $jsonDataEncoded2);

        set_time_limit(3600);
        ignore_user_abort(true);
        //Set the content type to application/json
        curl_setopt($ch2, CURLOPT_HTTPHEADER, array('Content-Type: application/json'));
        curl_setopt($ch2, CURLOPT_RETURNTRANSFER, true);
        //Execute the request
        $result2 = curl_exec($ch2);
        //dd($result2);
        curl_close($ch2);
        //echo $jsonDataEncoded2;
        //echo $result2;

        //Initiate cURL.
        $ch3 = curl_init($url2);

        //The JSON data.
        $jsonData3 = array(
            "call" => "CALL SIGNOFFCL"
        );

        //Encode the array into JSON.
        $jsonDataEncoded3 = json_encode($jsonData3);

        //Tell cURL that we want to send a POST request.
        //curl_setopt($ch2, CURLOPT_POST, 1);

        //Attach our encoded JSON string to the POST fields.
        curl_setopt($ch3, CURLOPT_POSTFIELDS, $jsonDataEncoded3);

        //Set the content type to application/json
        curl_setopt($ch3, CURLOPT_HTTPHEADER, array('Content-Type: application/json'));
        curl_setopt($ch3, CURLOPT_RETURNTRANSFER, true);
        //Execute the request
        $result3 = curl_exec($ch3);
        curl_close($ch3);

        return $result2;
    }
}
