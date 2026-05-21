<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>Teller Home - Banking App</title>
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
      background-color: #007bff;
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
      background-color: #0056b3;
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
    .card input[type="text"],
    .card input[type="number"],
    .card select {
      width: calc(100% - 20px);
      padding: 8px;
      border: 1px solid #ddd;
      border-radius: 4px;
      font-size: 14px;
    }
    .card button {
      width: 100%;
      padding: 10px;
      background-color: #007bff;
      color: white;
      border: none;
      border-radius: 4px;
      font-size: 16px;
      cursor: pointer;
      transition: background-color 0.3s ease;
      margin-top: 10px;
    }
    .card button:hover {
      background-color: #0056b3;
    }
  </style>
</head>
<body>
<div class="header">
  <h1>Teller Dashboard - Welcome, <c:out value="${pageContext.request.userPrincipal.name}"/>!</h1>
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
    <h3>Deposit Funds</h3>
    <p>Process a cash deposit into a customer's account.</p>
    <form action="<%= request.getContextPath() %>/teller" method="post">
      <input type="hidden" name="action" value="deposit">
      <div class="form-group">
        <label for="depositAccountNo">Account Number:</label>
        <input type="text" id="depositAccountNo" name="accountNumber" required>
      </div>
      <div class="form-group">
        <label for="depositAmount">Amount:</label>
        <input type="number" id="depositAmount" name="amount" step="0.01" required>
      </div>
      <button type="submit">Process Deposit</button>
    </form>
  </div>

  <div class="card">
    <h3>Withdraw Funds</h3>
    <p>Process a cash withdrawal from a customer's account.</p>
    <form action="<%= request.getContextPath() %>/teller" method="post">
      <input type="hidden" name="action" value="withdraw">
      <div class="form-group">
        <label for="withdrawAccountNo">Account Number:</label>
        <input type="text" id="withdrawAccountNo" name="accountNumber" required>
      </div>
      <div class="form-group">
        <label for="withdrawAmount">Amount:</label>
        <input type="number" id="withdrawAmount" name="amount" step="0.01" required>
      </div>
      <button type="submit">Process Withdrawal</button>
    </form>
  </div>

  <div class="card">
    <h3>Create New Account</h3>
    <p>Open a new bank account for an existing user.</p>
    <form action="<%= request.getContextPath() %>/teller" method="post">
      <input type="hidden" name="action" value="createAccount">
      <div class="form-group">
        <label for="userEmail">User Email:</label>
        <input type="email" id="userEmail" name="userEmail" required>
        <small>User must already be registered.</small>
      </div>
      <div class="form-group">
        <label for="newAccountNo">Account Number:</label>
        <input type="text" id="newAccountNo" name="accountNumber" required placeholder="e.g., BK123456789">
      </div>
      <div class="form-group">
        <label for="initialBalance">Initial Balance:</label>
        <input type="number" id="initialBalance" name="initialBalance" step="0.01" value="0.00" required>
      </div>
      <div class="form-group">
        <label for="accountType">Account Type:</label>
        <select id="accountType" name="accountType" required>
          <option value="SAVINGS">Savings</option>
          <option value="CURRENT">Current</option>
        </select>
      </div>
      <button type="submit">Create Account</button>
    </form>
  </div>
</div>
</body>
</html>