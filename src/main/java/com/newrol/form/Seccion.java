package com.newrol.form;

public class Seccion {
	
	String fechaDesde;
	String fechaHasta;
	String fecha;
	String calle;
	String numero;
	String piso;
	String depto;
	String entreCalle;
	String entreCalleCruza;
	String localidad;
	String provincia;
	String observacion;
	String observacionDomicilio;
	String seccionActual;
	String seccionProxima;
	String codigoNovedad;
	String justificado;
	String horaDesde;
	String horaHasta;
	String cursorY;
	String cursorX;
	int seccionId;

	public String getCodigoNovedad() {
		return codigoNovedad;
	}
	public void setCodigoNovedad(String codigoNovedad) {
		this.codigoNovedad = codigoNovedad;
	}
	public String getFechaDesde() {
		return fechaDesde;
	}
	public void setFechaDesde(String fechaDesde) {
		this.fechaDesde = fechaDesde;
	}
	public String getFechaHasta() {
		return fechaHasta;
	}
	public void setFechaHasta(String fechaHasta) {
		this.fechaHasta = fechaHasta;
	}
	public String getFecha() {
		return fecha;
	}
	public void setFecha(String fecha) {
		this.fecha = fecha;
	}
	public String getCalle() {
		return calle;
	}
	public void setCalle(String calle) {
		this.calle = calle;
	}
	public String getNumero() {
		return numero;
	}
	public void setNumero(String numero) {
		this.numero = numero;
	}
	public String getDepto() {
		return depto;
	}
	public void setDepto(String depto) {
		this.depto = depto;
	}
	public String getEntreCalle() {
		return entreCalle;
	}
	public void setEntreCalle(String entreCalle) {
		this.entreCalle = entreCalle;
	}
	public String getEntreCalleCruza() {
		return entreCalleCruza;
	}
	public void setEntreCalleCruza(String entreCalleCruza) {
		this.entreCalleCruza = entreCalleCruza;
	}
	public String getLocalidad() {
		return localidad;
	}
	public void setLocalidad(String localidad) {
		this.localidad = localidad;
	}
	public String getProvincia() {
		return provincia;
	}
	public void setProvincia(String provincia) {
		this.provincia = provincia;
	}
	public String getObservacion() {
		return observacion;
	}
	public void setObservacion(String observacion) {
		this.observacion = observacion;
	}
	public String getSeccionActual() {
		return seccionActual;
	}
	public void setSeccionActual(String seccionActual) {
		this.seccionActual = seccionActual;
	}
	public String getSeccionProxima() {
		return seccionProxima;
	}
	public void setSeccionProxima(String seccionProxima) {
		this.seccionProxima = seccionProxima;
	}
	public String getPiso() {
		return piso;
	}
	public void setPiso(String piso) {
		this.piso = piso;
	}
	public String getObservacionDomicilio() {
		return observacionDomicilio;
	}
	public void setObservacionDomicilio(String observacionDomicilio) {
		this.observacionDomicilio = observacionDomicilio;
	}
	public String getJustificado() {
		return justificado;
	}
	public void setJustificado(String justificado) {
		this.justificado = justificado;
	}
	public String getHoraDesde() {
		return horaDesde;
	}
	public void setHoraDesde(String horaDesde) {
		this.horaDesde = horaDesde;
	}
	public String getHoraHasta() {
		return horaHasta;
	}
	public void setHoraHasta(String horaHasta) {
		this.horaHasta = horaHasta;
	}
	public int getSeccionId() {
		return seccionId;
	}
	public void setSeccionId(int seccionId) {
		this.seccionId = seccionId;
	}
	public String getCursorY() {
		return cursorY;
	}
	public void setCursorY(String cursorY) {
		this.cursorY = cursorY;
	}
	public String getCursorX() {
		return cursorX;
	}
	public void setCursorX(String cursorX) {
		this.cursorX = cursorX;
	}
	@Override
	public String toString() {
		return "Seccion [fechaDesde=" + fechaDesde + ", fechaHasta=" + fechaHasta + ", fecha=" + fecha + ", calle="
				+ calle + ", numero=" + numero + ", piso=" + piso + ", depto=" + depto + ", entreCalle=" + entreCalle
				+ ", entreCalleCruza=" + entreCalleCruza + ", localidad=" + localidad + ", provincia=" + provincia
				+ ", observacion=" + observacion + ", observacionDomicilio=" + observacionDomicilio + ", seccionActual="
				+ seccionActual + ", seccionProxima=" + seccionProxima + ", codigoNovedad=" + codigoNovedad
				+ ", justificado=" + justificado + ", horaDesde=" + horaDesde + ", horaHasta=" + horaHasta
				+ ", cursorY=" + cursorY + ", cursorX=" + cursorX + ", seccionId=" + seccionId + "]";
	}


}
