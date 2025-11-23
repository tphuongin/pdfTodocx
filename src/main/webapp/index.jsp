<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%
// Kiểm tra phiên người dùng
Object user = session.getAttribute("user");

if (user == null) {
    response.sendRedirect("jsp/login.jsp");
    return;
}
%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>PDF to Word Converter</title>
<link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700&display=swap" rel="stylesheet">
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">

<style>
/* --- KHÔNG THAY ĐỔI CSS HIỆN CÓ --- */
:root {
    --primary: #4361ee;
    --primary-dark: #3a56d4;
    --secondary: #4cc9f0;
    --success: #06d6a0;
    --success-dark: #05b888;
    --danger: #f72585;
    --danger-dark: #e11575;
    --light: #f8f9fa;
    --dark: #212529;
    --gray: #6c757d;
    --gray-light: #e9ecef;
    --shadow: 0 10px 30px rgba(0,0,0,0.08);
    --shadow-hover: 0 15px 40px rgba(0,0,0,0.12);
    --radius: 16px;
    --transition: all 0.3s ease;
}

* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
}

body {
    font-family: 'Poppins', sans-serif;
    background: linear-gradient(135deg, #f0f4f8, #d9e2ec);
    min-height: 100vh;
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 20px;
}

.container {
    width: 100%;
    max-width: 500px;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 20px;
}

.header {
    text-align: center;
    margin-bottom: 10px;
}

.header h1 {
    font-size: 2.5rem;
    font-weight: 700;
    background: linear-gradient(135deg, var(--primary), var(--secondary));
    -webkit-background-clip: text;
    background-clip: text;
    color: transparent;
    margin-bottom: 8px;
}

.header p {
    color: var(--gray);
    margin: 5px 0;
    font-size: 1rem;
}

.brand {
    font-weight: 600;
    color: var(--primary);
}

.upload-card {
    background: white;
    padding: 40px 30px;
    border-radius: var(--radius);
    box-shadow: var(--shadow);
    width: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 25px;
    transition: var(--transition);
    position: relative;
    overflow: hidden;
}

.upload-card::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 5px;
    background: linear-gradient(90deg, var(--primary), var(--secondary));
}

.upload-card:hover {
    transform: translateY(-8px);
    box-shadow: var(--shadow-hover);
}

.upload-icon {
    width: 80px;
    height: 80px;
    background: linear-gradient(135deg, var(--primary), var(--secondary));
    border-radius: 50%;
    display: flex;
    justify-content: center;
    align-items: center;
    margin-bottom: 5px;
    transition: var(--transition);
}

.upload-card:hover .upload-icon {
    /* transform: scale(1.1) rotate(5deg); */ /* Bỏ hiệu ứng này để icon chuyển đổi mượt hơn */
}

.upload-icon i {
    font-size: 32px;
    color: white;
}

.upload-card p {
    color: var(--gray);
    text-align: center;
    font-size: 1rem;
    margin: 0;
}

.btn {
    padding: 14px 30px;
    font-size: 16px;
    border: none;
    border-radius: 12px;
    color: white;
    cursor: pointer;
    font-weight: 600;
    transition: var(--transition);
    width: 100%;
    display: flex;
    justify-content: center;
    align-items: center;
    gap: 8px;
    position: relative;
    overflow: hidden;
}

.btn::after {
    content: '';
    position: absolute;
    top: 0;
    left: -100%;
    width: 100%;
    height: 100%;
    background: linear-gradient(90deg, transparent, rgba(255,255,255,0.3), transparent);
    transition: 0.5s;
}

.btn:hover::after {
    left: 100%;
}

.btn-primary {
    background: linear-gradient(90deg, var(--primary), var(--secondary));
}

.btn-primary:hover {
    background: linear-gradient(90deg, var(--primary-dark), var(--secondary));
    transform: translateY(-2px);
}

.btn-success {
    background: linear-gradient(90deg, var(--success), #4cd3c2);
    margin-top: 10px;
}

.btn-success:hover {
    background: linear-gradient(90deg, var(--success-dark), #3dc1b0);
    transform: translateY(-2px);
}

/* BỔ SUNG: CSS cho nút Back */
.btn-secondary {
    background: var(--primary-dark);
}
.btn-secondary:hover {
    background: var(--dark);
    transform: translateY(-2px);
}

.btn i {
    font-size: 18px;
}

#fileList {
    width: 100%;
    display: flex;
    flex-direction: column;
    gap: 12px;
    margin-top: 10px;
    max-height: 220px;
    overflow-y: auto;
    padding-right: 5px;
}

/* Custom scrollbar */
#fileList::-webkit-scrollbar {
    width: 6px;
}

#fileList::-webkit-scrollbar-track {
    background: var(--gray-light);
    border-radius: 10px;
}

#fileList::-webkit-scrollbar-thumb {
    background: var(--primary);
    border-radius: 10px;
}

.file-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px 16px;
    border-radius: 12px;
    background: var(--light);
    font-size: 14px;
    transition: var(--transition);
    border: 1px solid transparent;
    animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
    from { opacity: 0; transform: translateY(5px); }
    to { opacity: 1; transform: translateY(0); }
}

.file-item:hover {
    background: white;
    border-color: var(--primary);
    box-shadow: 0 4px 12px rgba(0,0,0,0.05);
}

.file-icon {
    width: 32px;
    height: 32px;
    background: linear-gradient(135deg, var(--primary), var(--secondary));
    border-radius: 8px;
    display: flex;
    justify-content: center;
    align-items: center;
    flex-shrink: 0;
}

.file-icon i {
    color: white;
    font-size: 16px;
}

.file-name-text {
    flex-grow: 1;
    overflow: hidden;
    white-space: nowrap;
    text-overflow: ellipsis;
    font-weight: 500;
    color: var(--dark);
}

.delete-icon {
    cursor: pointer;
    font-size: 16px;
    color: var(--danger);
    transition: var(--transition);
    width: 24px;
    height: 24px;
    display: flex;
    justify-content: center;
    align-items: center;
    border-radius: 50%;
    flex-shrink: 0;
}

.delete-icon:hover {
    background: var(--danger);
    color: white;
    transform: scale(1.1);
}

.form-container {
    width: 100%;
    display: flex;
    flex-direction: column;
    gap: 15px;
}

.hidden {
    display: none !important;
}

/* --- CSS BỔ SUNG cho Loading/Convert --- */
.loading-area, .convert-area {
    padding: 20px 0;
    width: 100%;
    text-align: center;
}

.progress-bar-container {
    background: var(--gray-light);
    border-radius: 8px;
    height: 12px;
    width: 100%;
    overflow: hidden;
    margin: 15px 0;
}
.btn-primary{
    margin: 15px 0;
}

.progress-bar {
    height: 100%;
    width: 0%; /* Bắt đầu từ 0% */
    background: linear-gradient(90deg, var(--success), var(--secondary));
    transition: width 0.3s ease;
    border-radius: 8px;
}

.loading-text {
    font-weight: 500;
    color: var(--dark);
    margin-bottom: 5px;
}

.status-message {
    margin-top: 15px;
    font-size: 14px;
    color: var(--gray);
}

.status-message.error {
    color: var(--danger);
    font-weight: 600;
}
/* --- HẾT CSS BỔ SUNG --- */

@media (max-width: 576px) {
    .container {
        max-width: 100%;
    }
    
    .upload-card {
        padding: 30px 20px;
    }
    
    .header h1 {
        font-size: 2rem;
    }
}
</style>

</head>
<body>

<div class="container">
    <div class="header">
        <h1>PDF to Word Converter</h1>
        <p>Convert your PDF files quickly and accurately</p>
        <p>Powered by <span class="brand">PKV</span></p>
    </div>

    <div class="upload-card">
        
        <button type="button" id="globalBackBtn" class="btn btn-secondary hidden" style="position: absolute; top: 15px; left: 15px; width: 100px; padding: 8px 10px; font-size: 14px; border-radius: 8px;">
            <i class="fas fa-arrow-left"></i> Back 
        </button>

        <div class="upload-icon" id="cardIcon">
            <i class="fas fa-file-pdf"></i>
        </div>
        <p id="cardMessage">Select your PDF file(s)</p>

        <div class="form-container" id="step1">
            <form id="uploadForm" action="<%= request.getContextPath() %>/UploadServlet" method="post" enctype="multipart/form-data">
                <input type="file" id="fileInput" name="file" accept="application/pdf" multiple style="display:none">
                
                <button type="button" id="chooseBtn" class="btn btn-primary">
                    <i class="fas fa-folder-open"></i> Choose PDF File(s)
                </button>
                
                <div id="fileList"></div>
                
                <button type="button" id="nextBtn" class="btn btn-success hidden">
                    <i class="fas fa-arrow-right"></i> Next 
                </button>
            </form>
        </div>
        
        <div class="loading-area hidden" id="step2">
            <p class="loading-text">Uploading files... <span id="progressPercent">0%</span></p>
            <div class="progress-bar-container">
                <div class="progress-bar" id="progressBar"></div>
            </div>
            <p class="status-message" id="uploadStatus"></p>
            </div>
        
        <div class="convert-area hidden" id="step3">
            <p class="loading-text" style="color: var(--success);" id="step3Title">✅ Upload Complete!</p>
            <button type="button" id="convertBtn" class="btn btn-primary">
                <i class="fas fa-magic"></i> Convert to Word
            </button>
            <p class="status-message" id="finalStatus"></p>
        </div>
    </div>
</div>

<script>
const chooseBtn = document.getElementById("chooseBtn");
const fileInput = document.getElementById("fileInput");
const fileList = document.getElementById("fileList");
const nextBtn = document.getElementById("nextBtn");
const uploadForm = document.getElementById("uploadForm");
const maxFiles = 5;

// Các phần tử mới cho giao diện Loading/Convert
const step1 = document.getElementById("step1");
const step2 = document.getElementById("step2");
const step3 = document.getElementById("step3");
const progressBar = document.getElementById("progressBar");
const progressPercent = document.getElementById("progressPercent");
const uploadStatus = document.getElementById("uploadStatus");
const convertBtn = document.getElementById("convertBtn");
const cardIcon = document.getElementById("cardIcon");
const cardMessage = document.getElementById("cardMessage");
const finalStatus = document.getElementById("finalStatus");
const step3Title = document.getElementById("step3Title");

// BỔ SUNG: Nút Back/Cancel toàn cục mới
const globalBackBtn = document.getElementById("globalBackBtn");

// Biến lưu trữ token sau khi upload
let UPLOAD_TOKEN = null; 
let UPLOADED_FILENAMES = []; 
// BỔ SUNG: Biến lưu trữ XHR hiện tại
let currentXhr = null; 

chooseBtn.onclick = () => fileInput.click();

fileInput.onchange = () => {
    const files = Array.from(fileInput.files);
    
    // Nếu hủy chọn hoặc không có file nào
    if (files.length === 0) {
        updateUI(null);
        return;
    }

    // Lọc file: chỉ giữ lại tối đa maxFiles
    const validFiles = files.slice(0, maxFiles);
    
    if (files.length > maxFiles) {
        let message = "You selected " + files.length + " files. Only the first " + maxFiles + " PDF files will be kept.";
        alert(message);
    }
    
    // Tạo lại DataTransfer để cập nhật fileInput.files chỉ với các file hợp lệ
    const dt = new DataTransfer();
    validFiles.forEach(f => dt.items.add(f));
    fileInput.files = dt.files;

    updateUI(validFiles);
};

function updateUI(files) {
    fileList.innerHTML = "";

    if (files && files.length > 0) {
        files.forEach((file, index) => {
            const div = document.createElement("div");
            div.classList.add("file-item");
            div.setAttribute("data-index", index);

            const iconSpan = document.createElement("div");
            iconSpan.classList.add("file-icon");
            const icon = document.createElement("i");
            icon.classList.add("fas", "fa-file-pdf");
            iconSpan.appendChild(icon);

            const nameSpan = document.createElement("span");
            nameSpan.classList.add("file-name-text");
            nameSpan.textContent = file.name;

            const deleteBtn = document.createElement("span");
            deleteBtn.classList.add("delete-icon");
            deleteBtn.innerHTML = "<i class='fas fa-times'></i>";

            deleteBtn.onclick = () => {
                removeFile(index);
            };

            div.appendChild(iconSpan);
            div.appendChild(nameSpan);
            div.appendChild(deleteBtn);
            fileList.appendChild(div);
        });

        nextBtn.classList.remove("hidden");
    } else {
        nextBtn.classList.add("hidden");
    }
}

function removeFile(index) {
    const files = Array.from(fileInput.files);
    const dt = new DataTransfer();

    files.splice(index, 1);

    files.forEach(f => dt.items.add(f));

    fileInput.files = dt.files;

    updateUI(Array.from(fileInput.files));
}

// --- Logic xử lý Upload AJAX, Chuyển đổi giao diện và CleanUp ---

function generateUUID() {
    return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, function(c) {
        var r = Math.random() * 16 | 0, v = c == 'x' ? r : (r & 0x3 | 0x8);
        return v.toString(16);
    });
}

function transitionToStep(step) {
    step1.classList.add("hidden");
    step2.classList.add("hidden");
    step3.classList.add("hidden");
    globalBackBtn.classList.add("hidden"); // Mặc định ẩn nút Back

    
    if (step === 1) {
        step1.classList.remove("hidden");
        cardIcon.innerHTML = "<i class='fas fa-file-pdf'></i>";
        cardMessage.textContent = "Select your PDF file(s)";
        // Clear file input khi quay lại bước 1
        fileInput.value = ""; 
        updateUI(null);
    } else if (step === 2) {
        step2.classList.remove("hidden");
        cardIcon.innerHTML = "<i class='fas fa-upload'></i>";
        cardMessage.textContent = "Uploading your files...";
        globalBackBtn.classList.remove("hidden"); // Hiển thị nút Back
    } else if (step === 3) {
        step3.classList.remove("hidden");
        globalBackBtn.classList.remove("hidden"); // Hiển thị nút Back
    }
}

/**
 * Hàm gọi server để xóa thư mục tải lên tạm thời
 * @param {string} token - Upload token của thư mục cần xóa (ví dụ: 'token_xxxxxxxx-xxxx...')
 */
function cleanUploadedFiles(token) {
    if (!token) return;

    // Gửi yêu cầu AJAX đến CleanUploadServlet (dùng GET như trong CleanUploadServlet của bạn)
    const cleanupXhr = new XMLHttpRequest();
    // THAY ĐỔI: Sử dụng CleanUploadServlet với tham số 'token'
    cleanupXhr.open("GET", "<%= request.getContextPath() %>/CleanUploadServlet?token=" + token, true);

    cleanupXhr.onload = () => {
        // Log kết quả dọn dẹp (có thể bỏ qua nếu không cần hiển thị)
        if (cleanupXhr.status === 200) {
            console.log("Cleanup successful for token:", token);
        } else {
            console.error("Cleanup failed for token:", token, "Status:", cleanupXhr.status);
        }
    };
    
    cleanupXhr.onerror = () => {
        console.error("Cleanup network error for token:", token);
    };

    cleanupXhr.send();
}


// Xử lý sự kiện nhấn nút NEXT
nextBtn.onclick = () => {
    const filesToUpload = Array.from(fileInput.files);
    if (filesToUpload.length === 0) return;

    // 1. Chuyển sang giao diện Loading (Step 2)
    transitionToStep(2);
    
    // Reset Progress Bar
    progressBar.style.width = '0%';
    progressPercent.textContent = '0%';
    uploadStatus.textContent = "Connecting to server...";

    // 2. Chuẩn bị FormData
    const formData = new FormData();
    // Tạo token duy nhất cho lần upload này
    UPLOAD_TOKEN = "token_" + generateUUID(); // Đảm bảo khớp với định dạng thư mục trên server
    
    formData.append("uploadToken", UPLOAD_TOKEN);
    filesToUpload.forEach(file => {
        formData.append("file", file, file.name); // Thêm tất cả file đã chọn
    });

    // 3. Thực hiện AJAX Upload
    const xhr = new XMLHttpRequest();
    currentXhr = xhr; // LƯU XHR hiện tại
    xhr.open("POST", uploadForm.action, true);

    // Theo dõi tiến trình tải lên
    xhr.upload.onprogress = (event) => {
        if (event.lengthComputable) {
            const percent = Math.round((event.loaded / event.total) * 100);
            progressBar.style.width = percent + '%';
            progressPercent.textContent = percent + '%';
            uploadStatus.textContent = `Uploading ${event.loaded.toLocaleString()} / ${event.total.toLocaleString()} bytes...`;
        }
    };
    
    // Xử lý khi upload hoàn tất
    xhr.onload = () => {
        
        if (xhr.status === 200) {
            try {
                const response = JSON.parse(xhr.responseText);
                
                if (response.status === "success") {
                    // 4a. Upload thành công -> Chuyển sang giao diện Convert (Step 3)
                    UPLOADED_FILENAMES = response.files || [];
                    
                    cardIcon.innerHTML = "<i class='fas fa-check-circle' style='color: var(--success);'></i>";
                    cardMessage.textContent = "Upload successful! Ready to convert.";
                    
                    let statusMsg = response.message;
                    if (response.errors && response.errors.length > 0) {
                        statusMsg += "<br><small>Some files were skipped: " + response.errors.join(", ")+ "</small>";
                    }
                    
                    finalStatus.innerHTML = statusMsg;
                    finalStatus.classList.remove("error");
                    step3Title.style.color = 'var(--success)';
                    step3Title.textContent = "✅ Upload Complete!";
                    convertBtn.classList.remove("hidden");

                    transitionToStep(3);
                    
                } else {
                    // 4b. Xử lý lỗi từ Servlet (ví dụ: No valid files received)
                    handleUploadError(response.message, response.errors);
                    // Nếu lỗi server, ta vẫn nên thử clean token đã tạo
                    cleanUploadedFiles(UPLOAD_TOKEN);
                }
            } catch (e) {
                // Lỗi parsing JSON
                handleUploadError("Server returned an invalid response. Check console for details.", null);
                console.error("JSON Parse Error:", e);
                cleanUploadedFiles(UPLOAD_TOKEN);
            }
        } else {
            // Lỗi HTTP (ví dụ: 500 Internal Server Error)
            handleUploadError(`HTTP Error: ${xhr.status} ${xhr.statusText}`, null);
            cleanUploadedFiles(UPLOAD_TOKEN);
        }
    };

    // Xử lý lỗi mạng
    xhr.onerror = () => {
        handleUploadError("Network Error or connection failed.", null);
        cleanUploadedFiles(UPLOAD_TOKEN);
    };
    
    // BỔ SUNG: Xử lý khi quá trình tải lên bị HỦY (khi nhấn nút Back)
    xhr.onabort = () => {
        console.log("Upload aborted by user.");
        // GỌI HÀM CLEANUP VÀ QUAY LẠI BƯỚC 1
        cleanUploadedFiles(UPLOAD_TOKEN);
        transitionToStep(1);
    };

    xhr.send(formData);
};

function handleUploadError(mainErrorMessage, detailedErrors) {
    transitionToStep(3); // Chuyển sang bước 3 để hiển thị lỗi
    
    cardIcon.innerHTML = "<i class='fas fa-exclamation-circle' style='color: var(--danger);'></i>";
    cardMessage.textContent = "Upload Failed!";
    
    let fullMessage = `Error: ${mainErrorMessage}`;
    if (detailedErrors && detailedErrors.length > 0) {
        fullMessage += `<br><small>Details: ${detailedErrors.join(", ")}</small>`;
    }

    finalStatus.innerHTML = fullMessage;
    finalStatus.classList.add("error");
    step3Title.style.color = 'var(--danger)';
    step3Title.textContent = "❌ Upload Failed!";
    
    // Ẩn nút Convert khi có lỗi
    convertBtn.classList.add("hidden"); 
}

// BỔ SUNG: Hàm xử lý khi nhấn nút Back toàn cục
function handleGlobalBack() {
    // Nếu quá trình tải lên đang diễn ra, hủy nó (sẽ kích hoạt xhr.onabort)
    if (currentXhr && currentXhr.readyState !== XMLHttpRequest.DONE) {
        currentXhr.abort(); 
    } else {
        // Nếu đã ở bước 3 (Hoàn tất/Lỗi), chỉ cần clean token và quay lại bước 1
        if (UPLOAD_TOKEN) {
            cleanUploadedFiles(UPLOAD_TOKEN);
        }
        transitionToStep(1);
    }
}

// GÁN SỰ KIỆN CHO NÚT BACK TOÀN CỤC
globalBackBtn.onclick = handleGlobalBack;

// Xử lý sự kiện nhấn nút CONVERT (bước tiếp theo)
function submitAllConversionJobs() {
    
    if (!UPLOAD_TOKEN || UPLOADED_FILENAMES.length === 0) {
        alert("Please upload file(s) first.");
        transitionToStep(1);
        return;
    }
    
    const files = Array.from(fileInput.files);
    const totalFiles = files.length;
    
    // 1. Thu thập dữ liệu
    let originalNames = [];
    let fileSizes = [];
    
    for (let i = 0; i < totalFiles; i++) {
        originalNames.push(files[i].name);
        fileSizes.push(files[i].size);
    }
    
    // 2. Tạo hoặc sử dụng Form ẩn để POST dữ liệu
    let hiddenForm = document.getElementById("jobSubmitForm");
    if (!hiddenForm) {
        hiddenForm = document.createElement("form");
        hiddenForm.id = "jobSubmitForm";
        hiddenForm.method = "POST";
        hiddenForm.action = "<%= request.getContextPath() %>/ConvertJobServlet"; // GO TO SERVLET
        hiddenForm.style.display = "none";
        document.body.appendChild(hiddenForm);
    } else {
         hiddenForm.innerHTML = ''; // Xóa nội dung cũ
    }
    
    // 3. Đưa các tham số vào Form (Sử dụng '|' làm ký tự phân tách)
    function addInput(name, value) {
        const input = document.createElement("input");
        input.type = "hidden";
        input.name = name;
        input.value = value;
        hiddenForm.appendChild(input);
    }
    
    // Tham số cần thiết cho Servlet
    addInput("uploadToken", UPLOAD_TOKEN);
    // ⭐ LẤY USERNAME TỪ SESSION ⭐
    <%
    String username = "GUEST";
    if (user != null) {
        username = session.getAttribute("user").toString();
    }
%>
    addInput("username", "<%= username %>"); 
    
    // Danh sách file cần được phân tích bởi Servlet
    addInput("originalNames", originalNames.join("|"));
    addInput("fileNamesInFolder", UPLOADED_FILENAMES.join("|"));
    addInput("fileSizes", fileSizes.join("|"));
    
    // 4. Cập nhật giao diện và Submit Form
    cardIcon.innerHTML = "<i class='fas fa-paper-plane' style='color: var(--primary);'></i>";
    cardMessage.textContent = `Submitting ${totalFiles} job(s) and redirecting...`;
    step3Title.textContent = "Redirecting...";
    finalStatus.innerHTML = "Submitting tasks and redirecting you to results page...";
    convertBtn.classList.add("hidden");

    hiddenForm.submit(); // ⭐ THỰC HIỆN POST VÀ CHUYỂN HƯỚNG ⭐
}

// GÁN SỰ KIỆN MỚI CHO NÚT CONVERT
convertBtn.onclick = submitAllConversionJobs;
</script>

</body>
</html>