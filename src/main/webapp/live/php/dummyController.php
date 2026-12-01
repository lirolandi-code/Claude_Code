<?php

include("db.php");
include("dummyDao.php");

if ($_SERVER['REQUEST_METHOD']=="GET"){
	if(isset($_GET['id'])) {
		return getDummyById($db,$_GET["id"]);
	}else{
			return getDummy($db);
	}

}
if ($_SERVER['REQUEST_METHOD']=="POST"){
	$postdata = file_get_contents("php://input");
	$request = json_decode($postdata);
	return saveDummy($db,$request);
}
if ($_SERVER['REQUEST_METHOD']=="PUT"){
	$postdata = file_get_contents("php://input");
	$request = json_decode($postdata);
	return updateDummy($db,$request);
}

?>