<?php

require_once 'JSON2.php';

function json_encode2($arg)
{
	global $services_json2;
	if (!isset($services_json2)) {
		$services_json2 = new Services_JSON2();
	}
	return $services_json2->encode($arg);
}

function json_decode2($arg)
{
	global $services_json2;
	if (!isset($services_json2)) {
		$services_json2 = new Services_JSON2();
	}
	return $services_json2->decode($arg);
}

?>
