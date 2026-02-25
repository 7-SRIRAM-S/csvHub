package com.csvhub.model;

import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.Part;

public class FileUploader {
	private static Connection con=DBConnection.getInstance().getConnection(); 
	
	public static boolean saveFile(Part filePart,String fileName,String path) {
		File uploadDir=new File(path);
	    if (!uploadDir.exists()) {
	        uploadDir.mkdirs();
	    }
	    File fileToSave=new File(uploadDir, fileName);
	    try {
			filePart.write(fileToSave.toString());
			insertFileInfo(fileName);
			return true;
		} catch (IOException e) {
			e.printStackTrace();
		}
		return false;
	}
	

	
	public static void insertFileInfo(String fileName) {
		String query="insert into fileDetails values(?,aes_encrypt(?,?))";
		try {
			PreparedStatement ps=con.prepareStatement(query);
			ps.setString(1, String.valueOf(System.currentTimeMillis()));
			ps.setString(2, fileName);
			ps.setString(3, "mykey");
			ps.execute();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
	}
	
	public static Map<String, String> getAllFiles() {
        Map<String, String> fileDetailsMap = new HashMap<String, String>();
        String query = "select fileId, AES_DECRYPT(fileName, ?) as fileName from fileDetails";
        
        try{
        	PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, "mykey");  
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String fileId = rs.getString("fileId");
                String fileName = rs.getString("fileName");

                fileDetailsMap.put(fileId, fileName);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return fileDetailsMap;
    }

	public static String getFileNameById(String fileId) {
		String fileName=null;
		String query="select aes_decrypt(fileName,?) as fileName from fileDetails where fileId=?";
		try {
			PreparedStatement ps=con.prepareStatement(query);
			ps.setString(1, "mykey");
			ps.setString(2,fileId);
			
			ResultSet result=ps.executeQuery();
			while(result.next()) {
				fileName=result.getString("fileName");
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return fileName;
	}
	
	public static boolean hasFile(String fileName) {
		String query="select * from fileDetails where fileName=aes_encrypt(?,?)";
		try {
			PreparedStatement ps=con.prepareStatement(query);
			ps.setString(1, fileName);
			ps.setString(2, "mykey");
			ResultSet result=ps.executeQuery();
			while(result.next()) {
				return true;
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return false;
	}


}
