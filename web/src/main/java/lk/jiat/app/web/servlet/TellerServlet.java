package lk.jiat.app.web.servlet;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lk.jiat.app.core.exception.BankingException;
import lk.jiat.app.core.model.AccountType;
import lk.jiat.app.core.model.User;
import lk.jiat.app.core.service.AccountService;
import lk.jiat.app.core.service.UserService;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/teller")
public class TellerServlet extends HttpServlet {

    @EJB
    private AccountService accountService;
    @EJB
    private UserService userService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("/teller/home.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        try {
            if ("deposit".equals(action)) {
                String accountNumber = request.getParameter("accountNumber");
                BigDecimal amount = new BigDecimal(request.getParameter("amount"));
                accountService.deposit(accountNumber, amount);
                request.setAttribute("successMessage", "Deposit successful!");
            } else if ("withdraw".equals(action)) {
                String accountNumber = request.getParameter("accountNumber");
                BigDecimal amount = new BigDecimal(request.getParameter("amount"));
                accountService.withdraw(accountNumber, amount);
                request.setAttribute("successMessage", "Withdrawal successful!");
            } else if ("createAccount".equals(action)) {
                String userEmail = request.getParameter("userEmail");
                String accountNumber = request.getParameter("accountNumber");
                BigDecimal initialBalance = new BigDecimal(request.getParameter("initialBalance"));
                AccountType accountType = AccountType.valueOf(request.getParameter("accountType").toUpperCase());

                User user = userService.findUserByEmail(userEmail);
                if (user == null) {
                    throw new BankingException("User with email " + userEmail + " not found.");
                }
                accountService.createAccount(user, accountNumber, initialBalance, accountType);
                request.setAttribute("successMessage", "Account created successfully for " + userEmail + "!");
            }

        } catch (BankingException e) {
            request.setAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            request.setAttribute("errorMessage", "An unexpected error occurred: " + e.getMessage());
            e.printStackTrace();
        }
        request.getRequestDispatcher("/teller/home.jsp").forward(request, response);
    }
}