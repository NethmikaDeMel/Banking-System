<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>User Home - Banking App</title>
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
    .card input[type="number"] {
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
  <h1>Welcome, <c:out value="${pageContext.request.userPrincipal.name}"/>!</h1>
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
    <h3>Transfer Funds</h3>
    <p>Send money to another account quickly and securely.</p>
    <form action="<%= request.getContextPath() %>/user" method="post">
      <input type="hidden" name="action" value="transferFunds">
      <div class="form-group">
        <label for="sourceAccount">Your Account Number:</label>
        <input type="text" id="sourceAccount" name="sourceAccount" required>
      </div>
      <div class="form-group">
        <label for="targetAccount">Recipient Account Number:</label>
        <input type="text" id="targetAccount" name="targetAccount" required>
      </div>
      <div class="form-group">
        <label for="amount">Amount:</label>
        <input type="number" id="amount" name="amount" step="0.01" required>
      </div>
      <div class="form-group">
        <label for="description">Description:</label>
        <input type="text" id="description" name="description">
      </div>
      <button type="submit">Transfer</button>
    </form>
  </div>

  <div class="card">
    <h3>View Account Balance</h3>
    <p>Check the current balance of your accounts.</p>
    <form action="<%= request.getContextPath() %>/user" method="post">
      <input type="hidden" name="action" value="viewBalance">
      <div class="form-group">
        <label for="viewAccountNo">Account Number:</label>
        <input type="text" id="viewAccountNo" name="accountNumber1" required>
      </div>
      <button type="submit">View Balance</button>
    </form>
    <c:if test="${not empty accountBalance}">
      <p><strong>Balance:</strong> Rs.<c:out value="${accountBalance}"/></p>
    </c:if>
  </div>

  <div class="card">
    <h3>Schedule New Payment</h3>
    <p>Set up a future or recurring payment.</p>
    <form action="<%= request.getContextPath() %>/user" method="post">
      <input type="hidden" name="action" value="schedulePayment">

      <div class="form-group">
        <label for="fromAccount">From Account Number:</label>
        <input type="text" id="fromAccount" name="fromAccountNumber" required>
      </div>

      <div class="form-group">
        <label for="toAccount">To Account Number:</label>
        <input type="text" id="toAccount" name="toAccountNumber" required>
      </div>

      <div class="form-group">
        <label for="amount1">Amount:</label>
        <input type="number" id="amount1" name="amount1" step="0.01" min="0.01" required>
      </div>

      <div class="form-group">
        <label for="paymentDate">Payment Date:</label>
        <input type="date" id="paymentDate" name="paymentDate" required>
      </div>

      <div class="form-group">
        <label for="frequency">Frequency:</label>
        <select id="frequency" name="frequency" required>
          <option value="ONE_TIME">One-Time</option>
          <option value="DAILY">Daily</option>
          <option value="WEEKLY">Weekly</option>
          <option value="MONTHLY">Monthly</option>
          <option value="YEARLY">Yearly</option>
        </select>
      </div>

      <button type="submit">Schedule Payment</button>
    </form>

    <c:if test="${not empty scheduledPaymentConfirmation}">
      <p style="color: green;"><strong>Success:</strong> <c:out value="${scheduledPaymentConfirmation}"/></p>
    </c:if>
  </div>
</div>
</body>
</html>
