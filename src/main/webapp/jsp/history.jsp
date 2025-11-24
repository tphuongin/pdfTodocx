<%@ page language="java" contentType="text/html; charset=UTF-8"
pageEncoding="UTF-8"%>
<%@ page import="java.util.List" %>
<%@ page import="model.bean.ConversionTask" %>
<%@ page import="model.bean.TaskStatus" %>

<%
List<ConversionTask> historyList = (List<ConversionTask>) request.getAttribute("historyList");
String username = (String) request.getAttribute("currentUsername");
String errorMessage = (String) request.getAttribute("errorMessage");
if (historyList == null) {
historyList = java.util.Collections.emptyList();
}
%>

<!DOCTYPE html>

<html>
<head>
<meta charset="UTF-8">
<title>Conversion History - <%= username %></title>
<link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700&display=swap" rel="stylesheet">
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
<style>
:root {
    --primary: #4361ee;
    --primary-dark: #3a56d4;
    --success: #06d6a0;
    --danger: #ff5757;
    --light: #f8f9fa;
    --dark: #212529;
    --gray: #6c757d;
    --gray-light: #e9ecef;
    --shadow: 0 10px 25px rgba(0,0,0,0.08);
    --radius: 12px;
    --transition: all 0.3s ease;
}
* { margin: 0; padding: 0; box-sizing: border-box; }
body { font-family: 'Poppins', sans-serif; background: linear-gradient(135deg, #f0f4f8, #d9e2ec); min-height: 100vh; padding: 30px; }
.container { width: 100%; max-width: 1000px; margin: 0 auto; }
.header { text-align: center; margin-bottom: 30px; position: relative; }
.header h1 { font-size: 2.2rem; font-weight: 700; color: var(--primary-dark); margin-bottom: 5px; }
.header p { color: var(--gray); }
.btn-back { position: absolute; top: 0; left: 0; background: var(--gray); padding: 8px 12px; border-radius: 8px; color: white; text-decoration: none; }
.btn-back:hover { background: var(--dark); }
.card { background: white; padding: 30px; border-radius: var(--radius); box-shadow: var(--shadow); width: 100%; overflow-x: auto; }
table { width: 100%; border-collapse: separate; border-spacing: 0; text-align: left; font-size: 14px; }
th, td { padding: 12px 15px; border-bottom: 1px solid var(--gray-light); }
th { background: var(--primary); color: white; font-weight: 600; text-transform: uppercase; letter-spacing: 0.5px; }
tr:nth-child(even) { background: var(--light); }
tr:hover { background: #e6ebf7; }
.status-Finish { color: var(--success); font-weight: 600; }
.status-Fail { color: var(--danger); font-weight: 600; }
.status-Pending, .status-Processing { color: #f9b234; font-weight: 600; }
.btn { padding: 6px 12px; font-size: 14px; border: none; border-radius: 8px; cursor: pointer; font-weight: 500; transition: var(--transition); text-decoration: none; display: inline-flex; align-items: center; gap: 5px; }
.btn-download { background: var(--primary); color: white; }
.btn-download:hover { background: var(--primary-dark); }
.message-box { padding: 20px; border-radius: var(--radius); margin-top: 20px; font-weight: 600; text-align: center; }
.message-error { background: #ffe3e3; color: var(--danger); border: 1px solid var(--danger); }
.total-info { margin-top: 20px; text-align: right; font-weight: 500; color: var(--primary-dark); }
@media (max-width: 600px) { .card { padding: 20px; } th, td { padding: 8px 10px; font-size: 13px; } }
</style>
</head>
<body>

<div class="container">
    <div class="header">
        <a href="<%= request.getContextPath() %>/index.jsp" class="btn-back">
             <i class="fas fa-arrow-left"></i> Back
        </a>
        <h1>Conversion History</h1>
        <p>Viewing history for user: <strong><%= username %></strong></p>
    </div>

<div class="card">
    <% if (errorMessage != null) { %>
        <div class="message-box message-error"><%= errorMessage %></div>
    <% } else if (historyList.isEmpty()) { %>
        <div class="message-box" style="background: var(--gray-light); color: var(--gray);">No conversion history found for this user.</div>
    <% } else { %>
        <table>
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Original File</th>
                    <th>Size</th>
                    <th>Status</th>
                    <th>Action</th>
                </tr>
            </thead>
            <tbody>
                <%
                    long totalSize = 0;
                    for (ConversionTask task : historyList) {
                        String statusClass = task.getStatus().name().substring(0,1) + task.getStatus().name().substring(1).toLowerCase();
                        String statusText = task.getStatus().name();
                        boolean canDownload = task.getStatus() == TaskStatus.FINISHED;
                        totalSize += task.getFileSize();
                        String downloadToken = task.getPdfFilePath().split("/")[0];
                %>
                <tr>
                    <td><%= task.getId() %></td>
                    <td><%= task.getOriginalName() %></td>
                    <td><%= task.getFileSize() / 1024 %> KB</td>
                    <td class="status-<%= statusClass %>"><%= statusText %></td>
                    <td>
                        <% if (canDownload) { %>
                            <a href="<%= request.getContextPath() %>/DownloadServlet?sessionToken=<%= downloadToken %>" class="btn btn-download">
                                <i class="fas fa-download"></i> Download
                            </a>
                        <% } else if (task.getStatus() == TaskStatus.FAILED) { %>
                            <span style="color: var(--danger); font-weight: 600;">Failed</span>
                        <% } else { %>
                            <span style="color: var(--gray); font-weight: 600;">Processing...</span>
                        <% } %>
                    </td>
                </tr>
                <% } %>
            </tbody>
        </table>
        <div class="total-info">
            Total Tasks: <%= historyList.size() %> | Total Data: <%= totalSize / (1024 * 1024) %> MB
        </div>
    <% } %>
</div>

</div>

</body>
</html>
