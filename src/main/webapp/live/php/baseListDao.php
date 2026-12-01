<?php
//include("db.php");


function getList($sqlList){
		global $db;
		$json = array();
		//Recupero instalacion
		//$eventos = "SELECT * FROM Eventos  ";
		$resultEventos = $db->query($sqlList) or die(print_r($db->errorInfo()));



		$rows = array();
		while($r = mysqli_fetch_assoc($resultEventos)) {

			$rows[] = $r;
		}


		$jsonData = $rows;

		echo json_encode($jsonData);

}


	?>