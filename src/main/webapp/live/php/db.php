<?php
define('DB_SERVER', 'localhost');
define('DB_USERNAME', 'dummy');
define('DB_PASSWORD', 'dummy');
define('DB_DATABASE', 'dummy');

//$db = mysqli_connect(DB_SERVER,DB_USERNAME,DB_PASSWORD,DB_DATABASE);
$db = mysqli_connect('localhost', 'dummy', 'dummy', 'dummy');

if (mysqli_connect_errno()) {
    printf("Connect failed: %s\n", mysqli_connect_error());
    exit();
}else{
}
function closeConnection(){
	global $db;
	mysqli_close($db);
}
?>