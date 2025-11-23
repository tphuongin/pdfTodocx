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
    max-width: 600px;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 20px;
}
.card {
    background: white;
    padding: 40px 30px;
    border-radius: var(--radius);
    box-shadow: var(--shadow);
    width: 100%;
    text-align: center;
}
.header h1 {
    font-size: 2rem;
    font-weight: 700;
    color: var(--primary-dark);
    margin-bottom: 8px;
}

/* Spinner CSS */
.spinner {
    border: 6px solid var(--gray-light);
    border-top: 6px solid var(--primary);
    border-radius: 50%;
    width: 40px;
    height: 40px;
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
    padding: 6px 12px;
    border-radius: 6px;
    font-weight: 600;
    margin-top: 10px;
}
.status-PENDING, .status-NOT_FOUND { background: #ffeb3b; color: #795548; }
.status-PROCESSING { background: var(--secondary); color: white; }
.status-FINISHED { background: var(--success); color: white; }
.status-FAILED { background: var(--danger); color: white; }

/* Button Styles */
.btn {
    padding: 12px 25px;
    font-size: 16px;
    border: none;
    border-radius: 10px;
    color: white;
    cursor: pointer;
    font-weight: 600;
    transition: var(--transition);
    margin-top: 25px;
}
.btn-success { background: var(--success); }
.btn-success:hover { background: var(--success-dark); }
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
        <div id="processingSection">
            <div class="spinner"></div>
            <h2>Processing Tasks...</h2>
            <p id="progressMessage" style="color: var(--gray); margin-top: 15px;">Waiting for worker. <i class="fas fa-tasks"></i></p>
            <div class="status-label status-PROCESSING" id="statusIndicator">PENDING</div>
        </div>
        
        <div id="finishedSection" class="hidden">
            <h2 style="color: var(--success);">🎉 Conversion Complete!</h2>
            <p>Your file(s) are ready to download.</p>
            <button id="downloadButton" class="btn btn-success hidden">
                <i class="fas fa-download"></i> Download Files
            </button>
            <p id="downloadTip" style="font-size: 12px; margin-top: 5px; color: var(--gray);"></p>
        </div>

        <div id="failedSection" class="hidden">
            <h2 style="color: var(--danger);">❌ Conversion Failed</h2>
            <p id="failureReason">One or more tasks failed during processing.</p>
        </div>
        
        <button onclick="window.location.href='<%= request.getContextPath() %>/index.jsp'" class="btn btn-secondary" style="margin-top: 30px; background: var(--gray);">
            <i class="fas fa-redo"></i> Start New Conversion
        </button>
    </div>
</div>

<script>
    const SESSION_TOKEN = '<%= sessionToken %>';
    const STATUS_API_URL = '<%= request.getContextPath() %>/JobStatusServlet';
    const DOWNLOAD_API_URL = '<%= request.getContextPath() %>/DownloadServlet'; // Cần tạo DownloadServlet

    const processingSection = document.getElementById('processingSection');
    const finishedSection = document.getElementById('finishedSection');
    const failedSection = document.getElementById('failedSection');
    const statusIndicator = document.getElementById('statusIndicator');
    const progressMessage = document.getElementById('progressMessage');
    const downloadButton = document.getElementById('downloadButton');
    const failureReason = document.getElementById('failureReason');
    
    let pollInterval;
    let pollAttempts = 0;

    /**
     * Hàm gọi JobStatusServlet để kiểm tra trạng thái Task.
     */
    function checkJobStatus() {
        pollAttempts++;
        
        fetch(`${STATUS_API_URL}?sessionToken=${SESSION_TOKEN}`)
            .then(response => response.text())
            .then(text => {
                // Phân tích phản hồi dạng Plain Text: "STATUS:FINISHED|3/3 files processed."
                const parts = text.split('|');
                if (parts.length < 2 || !parts[0].startsWith('STATUS:')) {
                    handleFatalError("Invalid response format from server.");
                    return;
                }
                
                const status = parts[0].substring(7).trim(); // FINISHED, PROCESSING, PENDING, FAILED
                const message = parts[1].trim();

                updateUI(status, message);
            })
            .catch(error => {
                console.error('Polling network error:', error);
                if (pollAttempts > 10) {
                    handleFatalError("Network connection failed repeatedly.");
                }
                // Nếu lỗi mạng, tiếp tục polling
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
            const downloadLink = `${DOWNLOAD_API_URL}?token=${SESSION_TOKEN}`;
            downloadButton.href = downloadLink;
            downloadButton.classList.remove('hidden');
            
            document.getElementById('downloadTip').textContent = `The link uses session token to retrieve all ${message.split('/')[1].split(' ')[0]} converted files.`;
            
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
    }

    // Bắt đầu Polling sau 2 giây (để server kịp xử lý Job đầu tiên)
    pollInterval = setInterval(checkJobStatus, 3000); 
    // Kiểm tra lần đầu ngay lập tức
    checkJobStatus();
</script>
</body>
</html>