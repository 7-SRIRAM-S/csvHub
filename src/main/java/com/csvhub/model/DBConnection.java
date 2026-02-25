package com.csvhub.model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
	Connection con;
	static DBConnection instance;
	
	private DBConnection() {
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
			con=DriverManager.getConnection("jdbc:mysql://localhost:3306/csvhub","root","Sri@2005");
		} catch (SQLException e) {
			e.printStackTrace();
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		}
	}
	
	public static DBConnection getInstance() {
		if(instance==null) {
			try {
				instance=new DBConnection();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		return instance;
	}
	
	public Connection getConnection() {
		return con;
	}
}
