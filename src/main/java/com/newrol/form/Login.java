package com.newrol.form;

public class Login {
	String user;
	String pass;
	String infinite;

	public Login() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Login(String user, String pass) {
		setUser(user);
		setPass(pass);
	}

	public String getUser() {
		return user;
	}

	public void setUser(String user) {
		this.user = user;
	}

	public String getPass() {
		return pass;
	}

	public void setPass(String pass) {
		this.pass = pass;
	}

	public String getInfinite() { return infinite;}

	public void setInfinite(String passEncripted) { this.infinite = passEncripted;}

	@Override
	public String toString() {
		return "Login [user=" + user + ", pass=" + pass + "]";
	}

}
