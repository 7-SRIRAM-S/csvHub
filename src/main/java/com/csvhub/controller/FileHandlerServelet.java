package com.csvhub.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

import org.json.JSONArray;
import org.json.JSONObject;

import com.csvhub.model.FileUploader;


public class FileHandlerServelet extends HttpServlet {
	
	private static final long serialVersionUID = 1L;
	
    public FileHandlerServelet() {
        super();
    }

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        JSONObject JSON = new JSONObject();
		String action=request.getParameter("action");
		if(action.equalsIgnoreCase("listfiles")) {
			listFiles(response,JSON);
			return;
		}
		else if(action.equalsIgnoreCase("download")) {
			downloadFile(request,response,JSON);
			return;
		}
		else {
			JSON.put("status", "error");
			JSON.put("message","invalid action");
			response.setContentType("application/json");
			response.getWriter().write(JSON.toString());
		}
		
	}

	

	private void downloadFile(HttpServletRequest request, HttpServletResponse response,JSONObject JSON) throws IOException {
		String fileId=request.getParameter("file_id");
		String fileName=FileUploader.getFileNameById(fileId);
		String uploadPath = getServletContext().getInitParameter("uploadPath");
	    File file = new File(uploadPath, fileName);
		if(fileId==null||fileId.length()<=0||fileName==null||!file.exists()) {
			JSON.put("status", "invalid");
			JSON.put("message", "no file found");
			response.setContentType("application/json");
			response.getWriter().write(JSON.toString());
			return;
		}
		
	    response.setContentType("application/octet-stream");
	    response.setHeader("Content-Disposition","attachment; filename=\""+fileName+"\"");
	    response.setContentLengthLong(file.length());

	    Files.copy(file.toPath(),response.getOutputStream());
	    response.getOutputStream().flush();
		
	}	

	private void listFiles(HttpServletResponse response,JSONObject JSON) throws IOException {
		Map<String, String> fileDetailsMap = FileUploader.getAllFiles();
        if (fileDetailsMap.isEmpty()) {
            JSON.put("status", "warn");
            JSON.put("message", "No files stored yet");
        } else {
            JSONArray filesArray = new JSONArray();
            for (Map.Entry<String, String> entry : fileDetailsMap.entrySet()) {
                JSONObject fileInfo = new JSONObject();
                fileInfo.put("fileId", entry.getKey());  
                fileInfo.put("fileName", entry.getValue());  
                filesArray.put(fileInfo);
            }
            JSON.put("status", "success");
            JSON.put("fileNames", filesArray);
        }
		response.setContentType("application/json");
		response.getWriter().write(JSON.toString());
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		JSONObject JSON=new JSONObject();
		String filePath=getServletContext().getInitParameter("uploadPath");
		Part filePart=request.getPart("csvFile");
		if(filePart==null||filePart.getSize()==0) {
			JSON.put("status", "warn");
			JSON.put("message", "No file uploaded");
			response.setContentType("application/json"); 
		    response.getWriter().write(JSON.toString());
			return;
		}
	    String fileName=Paths.get(filePart.getSubmittedFileName()).getFileName().toString().toLowerCase();
	    if(FileUploader.hasFile(fileName)) {
	    	JSON.put("status", "idle");
	    	JSON.put("message", "already stored the file");
	    	response.setContentType("application/json"); 
	    	response.getWriter().write(JSON.toString());
	    	return;
	    }
	    boolean isFileSaved=FileUploader.saveFile(filePart,fileName,filePath);
	    if(isFileSaved) {
	    	JSON.put("status", "success");
	    	JSON.put("message", "file Stored successfully");
	    }
	    else {
	    	JSON.put("status", "error");
	    	JSON.put("message", "problem in storing file");
	    	
	    }
		response.setContentType("application/json"); 

	    response.getWriter().write(JSON.toString());
	}
	


}
