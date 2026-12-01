package com.newrol.exceptions;

public class ConnectorException  extends Exception {
	
	
	public ConnectorException(String msg) {
        super(msg);
    }

static void verifica( String data ) throws Exception {
	if (data.toUpperCase().startsWith("Error")){
		throw new ConnectorException("Error");
	}

}
}
