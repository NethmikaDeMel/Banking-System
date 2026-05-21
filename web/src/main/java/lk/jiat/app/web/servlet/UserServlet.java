package lk.jiat.app.web.servlet;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lk.jiat.app.core.exception.BankingException;
import lk.jiat.app.core.model.Transaction;
import lk.jiat.app.core.service.AccountService;
import lk.jiat.app.core.service.TransactionService;

import java.io.IOException;
import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.List;

@WebServlet("/user")
public class UserServlet extends HttpServlet {

    @EJB
    private AccountService accountService;
    @EJB
    private TransactionService transactionService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("/user/home.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        Principal currentUser = request.getUserPrincipal();

        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/index.jsp?message=Please log in.");
            return;
        }

        try {
            switch (action) {
                case "transferFunds":
                    String sourceAccount = request.getParameter("sourceAccount");
                    String targetAccount = request.getParameter("targetAccount");
                    BigDecimal amount = new BigDecimal(request.getParameter("amount"));
                    String description = request.getParameter("description");

                    transactionService.transferFunds(sourceAccount, targetAccount, amount, description);
                    request.setAttribute("successMessage", "Funds transferred successfully!");
                    break;

                case "viewBalance":
                    String accountNumber1 = request.getParameter("accountNumber1");

                    BigDecimal balance = accountService.getAccountByNumber(accountNumber1).getBalance();
                    request.setAttribute("accountBalance", balance);
                    request.setAttribute("infoMessage", "Balance for Account " + accountNumber1 + " retrieved.");
                    break;

                case "schedulePayment":
                    String fromAccountNumber = request.getParameter("fromAccountNumber");
                    String toAccountNumber = request.getParameter("toAccountNumber");
                    String amountStr = request.getParameter("amount1"); // Corrected parameter name from 'amount1' back to 'amount' from JSP
                    String paymentDateStr = request.getParameter("paymentDate");
                    String frequency = request.getParameter("frequency"); // This 'frequency' needs to be handled

                    // Validate required fields for scheduled payment
                    if (fromAccountNumber == null || fromAccountNumber.trim().isEmpty() ||
                            toAccountNumber == null || toAccountNumber.trim().isEmpty() ||
                            amountStr == null || amountStr.trim().isEmpty() ||
                            paymentDateStr == null || paymentDateStr.trim().isEmpty() ||
                            frequency == null || frequency.trim().isEmpty()) {
                        request.setAttribute("errorMessage", "All fields are required for scheduled payment.");
                        break;
                    }

                    BigDecimal amount2 = new BigDecimal(amountStr);
                    LocalDate localPaymentDate = LocalDate.parse(paymentDateStr);
                    Date scheduledDate = Date.from(localPaymentDate.atStartOfDay(ZoneId.systemDefault()).toInstant());

                    try {

                        Transaction scheduledTx = transactionService.scheduleTransfer(
                                fromAccountNumber, toAccountNumber, amount2, "Scheduled Payment", scheduledDate
                        );

                        String confirmation = "Payment of Rs." + amount2 + " from " + fromAccountNumber +
                                " to " + toAccountNumber + " has been scheduled for " + paymentDateStr +
                                ". Reference: " + scheduledTx.getReferenceNumber();

                        request.setAttribute("scheduledPaymentConfirmation", confirmation);
                        request.setAttribute("infoMessage", "Payment scheduled successfully!");

                    } catch (BankingException e) {
                        request.setAttribute("errorMessage", "Failed to schedule payment: " + e.getMessage());
                        e.printStackTrace();
                    } catch (NumberFormatException e) {
                        request.setAttribute("errorMessage", "Invalid amount format. Please enter a valid number.");
                        e.printStackTrace();
                    } catch (DateTimeParseException e) {
                        request.setAttribute("errorMessage", "Invalid date format. Please use YYYY-MM-DD.");
                        e.printStackTrace();
                    } catch (Exception e) {
                        e.printStackTrace();
                        request.setAttribute("errorMessage", "An unexpected error occurred during scheduling: " + e.getMessage());
                    }
                    break;

//                case "viewTransactions":
//                    String accountNumber2 = request.getParameter("accountNumber2");
//
//                    List<Transaction> transactions = accountService.getTransactions(accountNumber2);
//                    request.setAttribute("transactionList", transactions);
//                    request.setAttribute("infoMessage", "Transaction history for Account " + accountNumber2 + " retrieved.");
//                    break;

            }

        } catch (BankingException e) {
            request.setAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            request.setAttribute("errorMessage", "An unexpected error occurred: " + e.getMessage());
            e.printStackTrace();
        }
        request.getRequestDispatcher("/user/home.jsp").forward(request, response);
    }
}
