package lk.jiat.app.web.servlet;

import jakarta.ejb.EJB;
import jakarta.security.enterprise.AuthenticationStatus;
import jakarta.security.enterprise.authentication.mechanism.http.AuthenticationParameters;
import jakarta.security.enterprise.credential.UsernamePasswordCredential;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.security.enterprise.SecurityContext;
import jakarta.inject.Inject; // For SecurityContext

import lk.jiat.app.core.exception.BankingException;
import lk.jiat.app.core.model.User;
import lk.jiat.app.core.model.UserType;
import lk.jiat.app.core.service.UserService;

import java.io.IOException;

@WebServlet("/auth")
public class AuthServlet extends HttpServlet {

    @EJB
    private UserService userService;

    @Inject
    private SecurityContext securityContext;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        if ("logout".equals(action)) {

            request.logout();
            request.getSession().invalidate();
            response.sendRedirect(request.getContextPath() + "/index.jsp?message=Logged out successfully!");
            return;
        }

        response.sendRedirect(request.getContextPath() + "/index.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");

        if ("login".equals(action)) {
            handleLogin(request, response);
        } else if ("register".equals(action)) {
            handleRegister(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unknown action");
        }
    }

    private void handleLogin(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String email = request.getParameter("email").trim();
        String password = request.getParameter("password").trim();

        try {
            AuthenticationParameters parameters = AuthenticationParameters.withParams()
                    .credential(new UsernamePasswordCredential(email, password));

            AuthenticationStatus status = securityContext.authenticate(request,response, parameters);

            if (request.isUserInRole("ADMIN")) {
                response.sendRedirect(request.getContextPath() + "/admin/home.jsp");
            } else if (request.isUserInRole("TELLER")) {
                response.sendRedirect(request.getContextPath() + "/teller/home.jsp");
            } else if (request.isUserInRole("USER")) {
                response.sendRedirect(request.getContextPath() + "/user/home.jsp");
            } else {
                request.setAttribute("errorMessage", "Authentication successful, but no role found.");
                request.getRequestDispatcher("/index.jsp").forward(request, response);
            }

        } catch (ServletException e) {
            request.setAttribute("errorMessage", "Invalid email or password.");
            request.getRequestDispatcher("/index.jsp").forward(request, response);
        } catch (Exception e) {

            request.setAttribute("errorMessage", "An unexpected error occurred during login: " + e.getMessage());
            request.getRequestDispatcher("/index.jsp").forward(request, response);
        }
    }

    private void handleRegister(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String name = request.getParameter("name");
        String contact  = request.getParameter("contact");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        try {
            User newUser = userService.registerUser(new User(name,contact, email, password));
            request.setAttribute("successMessage", "Registration successful! Please log in.");
            request.getRequestDispatcher("/index.jsp").forward(request, response);
        } catch (BankingException e) {
            request.setAttribute("errorMessage", "Registration failed: " + e.getMessage());
            request.getRequestDispatcher("/register.jsp").forward(request, response);
        } catch (Exception e) {
            request.setAttribute("errorMessage", "An unexpected error occurred during registration: " + e.getMessage());
            request.getRequestDispatcher("/register.jsp").forward(request, response);
        }
    }
}
