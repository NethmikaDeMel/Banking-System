<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Internal Server Error - 500 Error</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            background-color: #f8f8f8;
            color: #333;
            text-align: center;
            padding: 50px;
        }
        .container {
            max-width: 600px;
            margin: 0 auto;
            background-color: #fff;
            padding: 30px;
            border-radius: 8px;
            box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
        }
        h1 {
            color: #d9534f;
            font-size: 3em;
            margin-bottom: 10px;
        }
        p {
            font-size: 1.2em;
            margin-bottom: 20px;
        }
        a {
            color: #007bff;
            text-decoration: none;
            font-weight: bold;
        }
        a:hover {
            text-decoration: underline;
        }
        .error-details {
            background-color: #eee;
            border: 1px solid #ddd;
            padding: 15px;
            margin-top: 20px;
            text-align: left;
            font-family: monospace;
            white-space: pre-wrap;
            word-wrap: break-word;
        }
    </style>
</head>
<body>
<div class="container">
    <h1>500</h1>
    <h2>Internal Server Error</h2>
    <p>Oops! Something went wrong on our server. We are working to fix it.</p>
    <p>Please try again later or contact support if the problem persists.</p>
    <p><a href="${pageContext.request.contextPath}/">Go to Homepage</a></p>

    <%
        Throwable exception = (Throwable) request.getAttribute("jakarta.servlet.error.exception");
        if (exception != null && application.getInitParameter("displayErrorDetails") != null &&
                application.getInitParameter("displayErrorDetails").equalsIgnoreCase("true")) {
    %>
    <div class="error-details">
        <h3>Error Details:</h3>
        <p>Message: <%= exception.getMessage() != null ? exception.getMessage() : "No message" %></p>
        <p>Type: <%= exception.getClass().getName() %></p>
        <p>Stack Trace:</p>
        <pre><%= exception %></pre>
    </div>
    <%
        }
    %>
</div>
</body>
</html>
