package com.newrol.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;

@Entity(name="portalpaneles")
public class PortalPaneles {
	
	@Id
	@GeneratedValue
	private int id;
	
	@ManyToOne()
	@JoinColumn(name = "idPortal")
	private Portal portal;
	
	@OneToOne()
	@JoinColumn(name = "idPanel")
	private Panel panel; 

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public Portal getPortal() {
		return portal;
	}

	public void setPortal(Portal portal) {
		this.portal = portal;
	}

	public Panel getPanel() {
		return panel;
	}

	public void setPanel(Panel panel) {
		this.panel = panel;
	}
	
}
