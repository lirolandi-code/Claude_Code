
<?php

function getDummy($db){
	$json = array();
	//Recupero instalacion
	$sqlClientes = "select * from personas";

		$json = array();
		//Recupero instalacion
		//$eventos = "SELECT * FROM Eventos  ";
		$resultClientes = $db->query($sqlClientes) or die(print_r($db->errorInfo()));



		$rows = array();
		while($r = mysqli_fetch_assoc($resultClientes)) {
			$rows[] = $r;
		}


		$jsonData = $rows;

		echo json_encode($jsonData);
}
function getDummyById($db,$id){
		$json = array();
		$sqlList="SELECT * from personas where id='".$id."'" ;
		$resultUsuarios = $db->query($sqlList) or die(print_r($db->errorInfo()));
		$rows = array();
		while($r = mysqli_fetch_assoc($resultUsuarios)) {
			$rows[] = $r;
		}

		$jsonData = $rows;

		echo json_encode($jsonData);
}
function saveDummy($db,$request){
	$insert="INSERT INTO  `Personas` (`nombre`)	VALUES ('".$request->nombre."');";
	if (!mysqli_query($db,$insert)) {
		printf("Errormessage: %s\n", mysql_error());
	}else{
		return "ok";
	}
}
function updateDummy($db,$request){
	$update="UPDATE`Personas`  set Nombre='".$request-> nombre."'  where  id='".$request->id."'";
	if (!mysqli_query($db,$update)) {
		printf("Errormessage: %s\n", mysql_error());
	}else{
			return "ok";
	}
}


	?>