package lk.jiat.app.web.servlet;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lk.jiat.app.core.exception.BankingException;
import lk.jiat.app.core.service.AccountService;
import lk.jiat.app.core.service.UserService;
import lk.jiat.app.process.scheduler.SchedulerBean;

import java.io.IOException;

@WebServlet("/admin")
public class AdminServlet extends HttpServlet {

    @EJB
    private UserService userService;
    @EJB
    private AccountService accountService;
    @EJB
    private SchedulerBean schedulerBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("/admin/home.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        try {
            if ("deactivateUser".equals(action)) {
                String userEmail = request.getParameter("userEmail");
                userService.deactivateUser(userEmail);
                request.setAttribute("successMessage", "User " + userEmail + " deactivated.");
            } else if ("activateUser".equals(action)) {
                String userEmail = request.getParameter("userEmail");
                userService.activateUser(userEmail);
                request.setAttribute("successMessage", "User " + userEmail + " activated.");
            } else if ("triggerInterest".equals(action)) {
                schedulerBean.runMonthlyInterestCalculation();
                request.setAttribute("successMessage", "Monthly interest calculation manually triggered.");
            } else if ("triggerScheduledTransfers".equals(action)) {
                schedulerBean.processPendingScheduledTransfersManualExecution();
                request.setAttribute("successMessage", "Scheduled transfers processing manually triggered.");
            }


        } catch (BankingException e) {
            request.setAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            request.setAttribute("errorMessage", "An unexpected error occurred: " + e.getMessage());
            e.printStackTrace();
        }
        request.getRequestDispatcher("/admin/home.jsp").forward(request, response);
    }
}
