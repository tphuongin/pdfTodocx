<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Login - PDF to Word Converter</title>

    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;600&display=swap" rel="stylesheet">

    <style>
        /* (Giữ nguyên phần body) */
        body {
            margin: 0;
            font-family: 'Poppins', sans-serif;
            background: linear-gradient(135deg, #eef2f3, #dfe9f3);
            min-height: 100vh;
            display: flex;
            justify-content: center;
            align-items: center;
        }


        .login-card {
            background: #fff;
            padding: 35px 45px;
            border-radius: 18px;
            box-shadow: 0px 10px 30px rgba(0, 0, 0, 0.12);
            width: 380px;
            text-align: center;
            animation: fadeIn 0.4s ease;
        }

        @keyframes fadeIn {
            from { opacity: 0; transform: translateY(15px); }
            to   { opacity: 1; transform: translateY(0); }
        }

        .login-card h2 {
            font-size: 26px;
            margin-bottom: 25px; 
            font-weight: 600;
            color: #2c2c2c;
        }
        
        .input-field {
            width: 100%;
            padding: 14px 15px;
            margin-bottom: 15px; 
            border: 1px solid #e0e0e0;
            border-radius: 10px;
            font-size: 15px;
            transition: border-color 0.2s, box-shadow 0.2s;
            box-sizing: border-box;
        }

        .input-field:focus {
            border-color: #007bff;
            box-shadow: 0 0 0 3px rgba(0, 123, 255, 0.15);
            outline: none;
        }

        .btn-submit {
            width: 100%;
            padding: 14px 22px;
            font-size: 17px;
            border: none;
            border-radius: 10px;
            background: #007bff;
            color: white;
            cursor: pointer;
            font-weight: 600;
            transition: 0.3s;
            margin-top: 5px; 
        }

        .btn-submit:hover {
            background: #0056d2;
            transform: translateY(-1px);
        }
        
        .footer-link {
            margin-top: 25px;
            font-size: 14px;
            color: #777;
        }

        .footer-link a {
            color: #007bff;
            text-decoration: none;
            font-weight: 600;
        }

        .footer-link a:hover {
            text-decoration: underline;
        }

        .error-box {
            background: #fff3f3;
            padding: 12px 16px;
            border-left: 5px solid #ff4d4d;
            border-radius: 8px;
            color: #cc0000;
            font-size: 14px;
            margin-bottom: 20px;
            text-align: left;
            animation: fadeIn 0.25s ease;
        }
    </style>

    <script>
        function checkLogin() {
            let u = document.getElementById("username").value.trim();
            let p = document.getElementById("password").value.trim();
            let err = document.getElementById("client-error");

            err.innerHTML = "";
            err.style.display = "none";
            
            document.getElementById("username").style.borderColor = "#e0e0e0";
            document.getElementById("password").style.borderColor = "#e0e0e0";

            if (u === "") {
                err.innerHTML = "Vui lòng nhập tên đăng nhập.";
                err.style.display = "block";
                document.getElementById("username").style.borderColor = "#ff4d4d";
                return false;
            }

            if (p === "") {
                err.innerHTML = "Vui lòng nhập mật khẩu.";
                err.style.display = "block";
                document.getElementById("password").style.borderColor = "#ff4d4d";
                return false;
            }

            return true;
        }
    </script>
</head>

<body>

    <div class="login-card">

        <h2>Welcome back to Converter</h2>

        <% 
            String error = (String) request.getAttribute("errorMsg");
            if (error != null) {
        %>
            <div class="error-box"><%= error %></div>
        <% } %>

        <div id="client-error" class="error-box" style="display:none;"></div>

        <form action="<%= request.getContextPath() %>/LoginServlet" method="post" onsubmit="return checkLogin()">
            <input id="username" type="text" name="username" placeholder="Tên đăng nhập" class="input-field">
            <input id="password" type="password" name="password" placeholder="Mật khẩu" class="input-field">
            <button type="submit" class="btn-submit">Đăng nhập</button>
        </form>

        <div class="footer-link">
            <p>Bạn chưa có tài khoản? <a href="signup.jsp">Đăng kí ngay</a></p>
        </div>

    </div>

</body>
</html>