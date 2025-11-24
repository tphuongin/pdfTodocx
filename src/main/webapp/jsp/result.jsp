<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%
    // Lấy sessionToken từ URL (do ConvertJobServlet điều hướng đến)
    String sessionToken = request.getParameter("sessionToken");
    
    // Nếu thiếu Token, chuyển hướng về trang chính
    if (sessionToken == null || sessionToken.isEmpty()) {
        response.sendRedirect(request.getContextPath() + "/index.jsp");
        return;
    }
%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Conversion Result - <%= sessionToken %></title>
<link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700&display=swap" rel="stylesheet">
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
<style>
/* Sử dụng lại CSS từ index.jsp */
:root {
    --primary: #4361ee;
    --primary-dark: #3a56d4;
    --secondary: #4cc9f0;
    --success: #06d6a0;
    --success-dark: #05b888;
    --danger: #ff5757; /* Màu đỏ tươi hơn cho UI */
    --danger-dark: #e14040;
    --light: #f8f9fa;
    --dark: #212529;
    --gray: #6c757d;
    --gray-light: #e9ecef;
    --shadow: 0 15px 45px rgba(0,0,0,0.1); /* Shadow sâu hơn */
    --shadow-hover: 0 20px 60px rgba(0,0,0,0.15);
    --radius: 16px;
    --transition: all 0.3s ease;
}

* { margin: 0; padding: 0; box-sizing: border-box; }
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
    max-width: 650px; /* Rộng hơn một chút */
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 25px;
}
.card {
    background: white;
    padding: 45px 35px;
    border-radius: var(--radius);
    box-shadow: var(--shadow);
    width: 100%;
    text-align: center;
    transition: var(--transition);
}
.card:hover {
    box-shadow: var(--shadow-hover);
}

.header h1 {
    font-size: 2.2rem;
    font-weight: 700;
    color: var(--primary-dark);
    margin-bottom: 5px;
}

/* Biểu tượng trạng thái lớn */
.status-icon {
    font-size: 4rem;
    margin: 20px auto 10px;
}

/* Spinner CSS */
.spinner {
    border: 6px solid var(--gray-light);
    border-top: 6px solid var(--primary);
    border-radius: 50%;
    width: 50px;
    height: 50px;
    animation: spin 1.5s linear infinite;
    margin: 20px auto;
}
@keyframes spin {
    0% { transform: rotate(0deg); }
    100% { transform: rotate(360deg); }
}

/* Status Colors */
.status-label {
    display: inline-block;
    padding: 8px 16px;
    border-radius: 10px;
    font-weight: 600;
    margin-top: 15px;
    box-shadow: 0 4px 10px rgba(0,0,0,0.1);
}
.status-PENDING, .status-NOT_FOUND { background: #ffeb3b; color: #795548; }
.status-PROCESSING { background: var(--secondary); color: white; }
.status-FINISHED { background: var(--success); color: white; }
.status-FAILED { background: var(--danger); color: white; }
.status-ERROR { background: var(--danger-dark); color: white; }

/* Button Styles */
.btn-group {
    display: flex;
    gap: 15px;
    justify-content: center;
    margin-top: 30px;
}
.btn {
    padding: 12px 25px;
    font-size: 16px;
    border: none;
    border-radius: 10px;
    color: white;
    cursor: pointer;
    font-weight: 600;
    transition: var(--transition);
    box-shadow: 0 4px 15px rgba(0,0,0,0.1);
}
.btn i { margin-right: 5px; }

/* Nút chính */
.btn-success { 
    background: linear-gradient(45deg, var(--success), #3dd69d); 
    box-shadow: 0 4px 15px rgba(6, 214, 160, 0.4);
}
.btn-success:hover { 
    background: var(--success-dark); 
    transform: translateY(-2px);
}

/* Nút phụ */
.btn-secondary { 
    background: var(--gray); 
}
.btn-secondary:hover { 
    background: var(--dark); 
    transform: translateY(-2px);
}
.btn-primary { 
    background: var(--primary); 
}
.btn-primary:hover { 
    background: var(--primary-dark); 
    transform: translateY(-2px);
}

.hidden { display: none !important; }
</style>
</head>
<body>

<div class="container">
    <div class="header">
        <h1>Conversion Result</h1>
        <p>Session ID: <strong><%= sessionToken %></strong></p>
    </div>

    <div class="card">
        <!-- PROCESSING/PENDING STATE -->
        <div id="processingSection">
            <div class="spinner"></div>
            <h2>Processing Tasks...</h2>
            <p id="progressMessage" style="color: var(--gray); margin-top: 15px;">Waiting for worker. <i class="fas fa-tasks"></i></p>
            <div class="status-label status-PROCESSING" id="statusIndicator">PENDING</div>
        </div>
        
        <!-- FINISHED STATE -->
        <div id="finishedSection" class="hidden">
            <i class="fas fa-check-circle status-icon" style="color: var(--success);"></i>
            <h2 style="color: var(--success);">🎉 Conversion Complete!</h2>
            <p id="finishedMessage"></p>
            <p id="downloadTip" style="font-size: 14px; margin-top: 10px; color: var(--gray);"></p>

            <div class="btn-group">
                <a id="downloadButton" class="btn btn-success hidden">
                    <i class="fas fa-download"></i> Download Files
                </a>
                
                <!-- BỔ SUNG: Nút History -->
                <button onclick="window.location.href='<%= request.getContextPath() %>/HistoryServlet'" class="btn btn-primary">
                    <i class="fas fa-history"></i> History
                </button>
            </div>
        </div>

        <!-- FAILED STATE -->
        <div id="failedSection" class="hidden">
            <i class="fas fa-times-circle status-icon" style="color: var(--danger);"></i>
            <h2 style="color: var(--danger);">❌ Conversion Failed</h2>
            <p id="failureReason" style="font-weight: 500;"></p>
            
            <div class="btn-group">
                <!-- BỔ SUNG: Nút History -->
                <button onclick="window.location.href='<%= request.getContextPath() %>/HistoryServlet'" class="btn btn-secondary">
                    <i class="fas fa-history"></i> History
                </button>
            </div>
        </div>
        
        <!-- Nút Quay lại (Chỉ hiển thị khi đã có kết quả cuối cùng) -->
        <button onclick="window.location.href='<%= request.getContextPath() %>/index.jsp'" class="btn btn-secondary" id="newConversionBtn" style="margin-top: 30px;">
            <i class="fas fa-redo"></i> Start New Conversion
        </button>
    </div>
</div>

<script>
    const SESSION_TOKEN = '<%= sessionToken %>';
    const STATUS_API_URL = '<%= request.getContextPath() %>/JobStatusServlet';
    const DOWNLOAD_API_URL = '<%= request.getContextPath() %>/DownloadServlet'; 

    const processingSection = document.getElementById('processingSection');
    const finishedSection = document.getElementById('finishedSection');
    const failedSection = document.getElementById('failedSection');
    const statusIndicator = document.getElementById('statusIndicator');
    const progressMessage = document.getElementById('progressMessage');
    const finishedMessage = document.getElementById('finishedMessage');
    const downloadButton = document.getElementById('downloadButton');
    const failureReason = document.getElementById('failureReason');
    const newConversionBtn = document.getElementById('newConversionBtn');
    
    let pollInterval;
    let pollAttempts = 0;

    /**
     * Hàm gọi JobStatusServlet để kiểm tra trạng thái Task.
     */
    function checkJobStatus() {
        pollAttempts++;
        
        fetch(STATUS_API_URL + "?sessionToken=" + SESSION_TOKEN)
            .then(response => {
                if (!response.ok) {
                    console.error('Polling HTTP error:', response.status);
                    // Lỗi 404 hoặc Redirect (Unauthenticated)
                    if (response.status === 404 || response.status === 302 || response.status === 401) {
                         handleFatalError("Session expired or unauthorized access (HTTP " + response.status + "). Please log in again.");
                    }
                    throw new Error('Server returned HTTP error ' + response.status);
                }
                return response.text();
            })
            .then(text => {
                const cleanedText = text.trim(); 
                console.log('Polling response:', cleanedText);
                
                // Phân tích phản hồi dạng Plain Text: "STATUS:FINISHED|3/3 files processed."
                const parts = cleanedText.split('|');
                
                if (parts.length < 2 || !parts[0].startsWith('STATUS:')) {
                    // Lỗi: Nhận được HTML/Server Error thay vì STATUS
                    handleFatalError("Invalid response format from server. Server might be sending HTML/Login page.");
                    return;
                }
                
                const status = parts[0].substring(7).trim(); // FINISHED, PROCESSING, PENDING, FAILED
                const message = parts[1].trim();

                updateUI(status, message);
            })
            .catch(error => {
                console.error('Polling error:', error);
                if (pollAttempts > 10) {
                    handleFatalError("Network/Server connection failed repeatedly.");
                }
            });
    }

    /**
     * Cập nhật giao diện dựa trên trạng thái nhận được.
     */
    function updateUI(status, message) {
        statusIndicator.textContent = status;
        statusIndicator.className = `status-label status-${status}`;
        progressMessage.textContent = message;

        if (status === 'FINISHED') {
            clearInterval(pollInterval);
            processingSection.classList.add('hidden');
            failedSection.classList.add('hidden');
            finishedSection.classList.remove('hidden');
            
            // ⭐ Gán link Download chính thức
            const downloadLink = DOWNLOAD_API_URL + "?sessionToken=" + SESSION_TOKEN;
            downloadButton.href = downloadLink;
            downloadButton.classList.remove('hidden');
            
            // Cập nhật tip tải xuống
            const totalFilesMatch = message.match(/(\d+)\/(\d+) files processed/);
            const totalFiles = totalFilesMatch ? totalFilesMatch[2] : 'all';
            finishedMessage.textContent = message; // Đặt thông báo tiến trình vào finishedSection
            document.getElementById('downloadTip').textContent = `The conversion is complete. The download link is active for this session.`;
            
        } else if (status === 'FAILED' || status === 'NOT_FOUND') {
            clearInterval(pollInterval);
            processingSection.classList.add('hidden');
            finishedSection.classList.add('hidden');
            failedSection.classList.remove('hidden');
            failureReason.textContent = message || "Conversion process failed unexpectedly.";
            
        } else {
            // PENDING, PROCESSING
            processingSection.classList.remove('hidden');
            finishedSection.classList.add('hidden');
            failedSection.classList.add('hidden');
        }
    }
    
    function handleFatalError(msg) {
        clearInterval(pollInterval);
        statusIndicator.textContent = 'ERROR';
        statusIndicator.className = 'status-label status-FAILED';
        processingSection.classList.add('hidden');
        failedSection.classList.remove('hidden');
        failureReason.textContent = msg;
        // Ẩn nút Start New Conversion nếu lỗi là do session
        newConversionBtn.classList.add('hidden'); 
    }

    // Bắt đầu Polling sau 2 giây (để server kịp xử lý Job đầu tiên)
    pollInterval = setInterval(checkJobStatus, 3000); 
    // Kiểm tra lần đầu ngay lập tức
    checkJobStatus();
</script>
</body>
</html>