<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Admin Home - Banking App</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            background-color: #f4f4f4;
            margin: 0;
            padding: 20px;
        }
        .header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            background-color: #dc3545;
            color: white;
            padding: 10px 20px;
            border-radius: 8px;
            margin-bottom: 20px;
        }
        .header h1 {
            margin: 0;
            font-size: 24px;
        }
        .header a {
            color: white;
            text-decoration: none;
            padding: 8px 15px;
            border: 1px solid white;
            border-radius: 4px;
            transition: background-color 0.3s ease;
        }
        .header a:hover {
            background-color: #c82333;
        }
        .message.error {
            color: #dc3545;
            background-color: #f8d7da;
            border: 1px solid #f5c6cb;
            padding: 10px;
            border-radius: 5px;
            margin-bottom: 15px;
        }
        .message.success {
            color: #28a745;
            background-color: #d4edda;
            border: 1px solid #c3e6cb;
            padding: 10px;
            border-radius: 5px;
            margin-bottom: 15px;
        }
        .card-container {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
            gap: 20px;
            max-width: 1200px;
            margin: 0 auto;
        }
        .card {
            background-color: #fff;
            padding: 25px;
            border-radius: 8px;
            box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
            text-align: center;
            transition: transform 0.2s ease;
        }
        .card:hover {
            transform: translateY(-5px);
        }
        .card h3 {
            color: #333;
            margin-top: 0;
            margin-bottom: 15px;
        }
        .card p {
            color: #666;
            font-size: 14px;
            line-height: 1.6;
        }
        .card form {
            margin-top: 20px;
            text-align: left;
        }
        .card .form-group {
            margin-bottom: 10px;
        }
        .card label {
            display: block;
            margin-bottom: 5px;
            font-weight: bold;
            color: #555;
        }
        .card input[type="email"] {
            width: calc(100% - 20px);
            padding: 8px;
            border: 1px solid #ddd;
            border-radius: 4px;
            font-size: 14px;
        }
        .card button {
            width: 100%;
            padding: 10px;
            background-color: #dc3545;
            color: white;
            border: none;
            border-radius: 4px;
            font-size: 16px;
            cursor: pointer;
            transition: background-color 0.3s ease;
            margin-top: 10px;
        }
        .card button:hover {
            background-color: #c82333;
        }
    </style>
</head>
<body>
<div class="header">
    <h1>Admin Dashboard - Welcome, <c:out value="${pageContext.request.userPrincipal.name}"/>!</h1>
    <a href="<%= request.getContextPath() %>/auth?action=logout">Logout</a>
</div>

<c:if test="${not empty errorMessage}">
    <p class="message error">${errorMessage}</p>
</c:if>
<c:if test="${not empty successMessage}">
    <p class="message success">${successMessage}</p>
</c:if>

<div class="card-container">
    <div class="card">
        <h3>Manage Users</h3>
        <p>Activate or deactivate user accounts.</p>
        <form action="<%= request.getContextPath() %>/admin" method="post">
            <div class="form-group">
                <label for="userEmailDeactivate">User Email:</label>
                <input type="email" id="userEmailDeactivate" name="userEmail" required>
            </div>
            <button type="submit" name="action" value="deactivateUser" style="background-color: #ffc107; color: #333;">Deactivate User</button>
            <button type="submit" name="action" value="activateUser" style="background-color: #17a2b8;">Activate User</button>
        </form>
    </div>

    <div class="card">
        <h3>Manual Scheduled Tasks</h3>
        <p>Manually trigger automated banking processes for testing or specific needs.</p>
        <form action="<%= request.getContextPath() %>/admin" method="post">
            <button type="submit" name="action" value="triggerInterest">Trigger Monthly Interest Calculation</button>
        </form>
        <form action="<%= request.getContextPath() %>/admin" method="post" style="margin-top: 10px;">
            <button type="submit" name="action" value="triggerScheduledTransfers">Trigger Scheduled Transfers Processing</button>
        </form>
    </div>

<%--    <div class="card">--%>
<%--        <h3>System Reports</h3>--%>
<%--        <p>Generate various system reports (future implementation).</p>--%>
<%--        <p>Placeholder for report generation links/forms.</p>--%>
<%--    </div>--%>
</div>
</body>
</html>