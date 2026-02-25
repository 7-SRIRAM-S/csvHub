(function init() {
const text = document.querySelector("#inputText");
const submitBtn = document.querySelector("#submit-btn");
const importAction = document.getElementById("import");
const exportAction = document.getElementById("export");
const importContainer = document.getElementById("import-container")
const exportContainer = document.getElementById("export-container")
const fileInput = document.querySelector("#csv-file");
const importBtn = document.querySelector("#import-btn");
const table = document.querySelector("table");
const chooseFile = document.querySelector("#chooseFile");
const closeData = document.querySelector("#closeData");
const showCsvData = document.querySelector("#show-csv-data");
const importbox = document.querySelector("#importbox");
const thead = document.querySelector("thead");
const tbody = document.querySelector("tbody");
const uploadedFilesList = document.querySelector("#uploaded-files-list"); 
const logo = document.querySelector("#logo");


logo.addEventListener("click",()=>{
	window.location.reload();	
})

async function storeFile(){
	const file=fileInput.files[0];
	if(!file){
		openPopup("import any file");
		return;
	}	
	const formData=new FormData();
	formData.append("csvFile",file);
	try {
		const response=await fetch("/CsvHub/FileHandlerServelet",{
			method:"POST",
			body:formData
		});
		const data=await response.json();
		if(!response.ok){
			throw new Error(response.status);
		}
		else{
			if(data.status==="idle"){
				return;
			}
			else if(data.status==="success"){
				fetchUploadedFiles();
				openPopup("server response : "+data.message);
			}
			else{
				openPopup("please try again later");
				return;
			}
		}
	}
	catch(err){
		openPopup("problem in storing file");
		console.log("Error : "+err);
	}		
}





submitBtn.addEventListener("click", () => {

     if (text.value.trim() != "") {

          const sanitizedContent = DOMPurify.sanitize(text.value);

          const content = "data:text/csv;charset=utf-8," + sanitizedContent;

          var encodedUri = encodeURI(content);

          downloadAsCSV(encodedUri);

     }
})

function downloadAsCSV(encodedUri) {
     let link = document.createElement("a");
     link.setAttribute("href", encodedUri);
     link.setAttribute("download", "mydata.csv");
     document.body.appendChild(link);
     link.click();
     document.body.removeChild(link);
}


importAction.addEventListener("click", () => {
     importContainer.style.display = "flex";
     exportContainer.style.display = "none";
     importAction.classList.add("active");
  	 exportAction.classList.remove("active");
     
})

exportAction.addEventListener("click", () => {
     importContainer.style.display = "none";
     exportContainer.style.display = "flex";
     exportAction.classList.add("active");
  	 importAction.classList.remove("active");
})




chooseFile.addEventListener("click", () => {
     fileInput.click(); 
 });
 
 importBtn.addEventListener("click", () => {
     if (!fileInput.files.length) {
          openPopup("first upload files then import");
         fileInput.click();
         return; 
     }
      readData();
 });
 

function readData() {
	 storeFile();
     thead.innerHTML = "";
     const file = fileInput.files[0];
     const fileReader = new FileReader();
     showCsvData.style.display = "flex";
     tbody.innerHTML = "";
     importbox.style.display = "none";

     fileReader.readAsText(file);
     fileReader.onload = () => {
          const result = fileReader.result.trim().split("\n");
          if (result.length <= 1) {
               openPopup('no values found in this file');
               closeData.click();
               return;
          }
          const headerColumns = result[0].split(",");
          length = headerColumns.length;
          setHeading(headerColumns);
          let isValid = true;
          for (let i = 1; i < result.length; i++) {
               let rowData = result[i].split(",");
               if (rowData.length != length) {
                    isValid = false;
                    addColumns(rowData, true);
               } else {
                    addColumns(rowData);
               }
          }
          if (!isValid) {
               openPopup('import valid file with right columns values');
          }
     }
}

function addColumns(data, hasNoData = false) {
     const row = document.createElement("tr");
     let value;
     for (let i = 0; i < length; i++) {
          const col = document.createElement("td");
          if (hasNoData || !data[i]) {
               value = "no-data";
          }
          else {
               value = data[i];
          }
          col.textContent = value;
          row.appendChild(col);
     }

     tbody.appendChild(row);
}

function setHeading(headingColumns) {
     const header = document.querySelector("thead");
     const row = document.createElement("tr");
     header.appendChild(row);
     headingColumns.map((data) => {
          const col = document.createElement("td");
          col.textContent = data;
          row.appendChild(col);
     })
}


closeData.addEventListener("click", () => {
     importbox.style.display = "block";
     showCsvData.style.display = "none"
})


async function fetchUploadedFiles() {
    try {
        const response = await fetch("/CsvHub/FileHandlerServelet?action=listfiles");  
        const data = await response.json();

        if (data.status=="success"&&data.fileNames&&data.fileNames.length>0){
            uploadedFilesList.innerHTML = ''; 

            data.fileNames.forEach(file => {
                const fileBox = document.createElement("div");
                fileBox.classList.add("file-box");

                const fileName = document.createElement("p");
                fileName.classList.add("file-name");
                fileName.textContent = file.fileName;

                const button = document.createElement("button");
                button.textContent = "Download";
                button.classList.add("download-button");

                button.onclick = function () {
                    sendFileIdToServer(file.fileId,file.fileName);  
                };

                fileBox.appendChild(fileName);
                fileBox.appendChild(button);

                uploadedFilesList.appendChild(fileBox);
            });
        } else {
           const div=document.createElement("div");
           div.textContent="no file found";
           
        }
    } catch (error) {
        console.error("Error fetching files:", error);
        const div=document.createElement("div");
        div.textContent="Failed to load files";
    }
}

fetchUploadedFiles();

async function sendFileIdToServer(fileId,fileName) {
      try {
        const response = await fetch(`/CsvHub/FileHandlerServelet?action=download&file_id=${fileId}`);

        const contentType = response.headers.get('Content-Type');

        if (contentType && contentType.includes('application/json')) {
            const data = await response.json();

            if (data.status == "invalid") {
                openPopup(data.message); 
                return; 
            }
        }

        if (contentType&&contentType.includes('application/octet-stream')) {
            const fileBlob = await response.blob();
            const downloadUrl = URL.createObjectURL(fileBlob); 
            const link = document.createElement("a");
            link.href = downloadUrl;
            link.download = fileName; 
            document.body.appendChild(link);
            link.click(); 
            document.body.removeChild(link); 
            URL.revokeObjectURL(downloadUrl);
        }
    } catch (error) {
        console.error("Error downloading file:", error);
        openPopup("There was an error fetching the file.");
    }
}



function openPopup(msg) {
  document.getElementById("popup-msg").textContent=msg;
  document.getElementById("popup").style.display = "block";
}

document.getElementById("popup-close-btn").addEventListener("click",()=>{
	 document.getElementById("popup").style.display = "none";
})


})();