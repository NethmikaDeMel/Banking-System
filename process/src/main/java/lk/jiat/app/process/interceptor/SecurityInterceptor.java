package lk.jiat.app.process.interceptor;

import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import jakarta.annotation.Resource;
import jakarta.ejb.SessionContext;
import lk.jiat.app.core.exception.BankingException;
import lk.jiat.app.core.model.User;
import lk.jiat.app.core.model.Account;

import java.io.Serializable;
import java.security.Principal;

@Interceptor
@SecureOperation
public class SecurityInterceptor implements Serializable {

    private static final long serialVersionUID = 1L;

    @Resource
    private SessionContext sessionContext;

    @AroundInvoke
    public Object checkSecurity(InvocationContext ic) throws Exception {
        Principal callerPrincipal = sessionContext.getCallerPrincipal();
        String callerEmail = callerPrincipal != null ? callerPrincipal.getName() : null;

        if (sessionContext.isCallerInRole("USER")) {
            Object[] params = ic.getParameters();
            String methodName = ic.getMethod().getName();

            if ("updateUser".equals(methodName) && params.length >= 1 && params[0] instanceof User) {
                User userToUpdate = (User) params[0];
                if (callerEmail == null || !callerEmail.equals(userToUpdate.getEmail())) {
                    throw new BankingException("Unauthorized: User can only update their own profile.");
                }
            }
//            else if ("changePassword".equals(methodName) && params.length >= 1 && params[0] instanceof Integer) {
//                int userIdToChange = (Integer) params[0];
//
//                System.out.println("SecurityInterceptor: User role attempting to change password for ID: " + userIdToChange);
//            }
            else if (("deposit".equals(methodName) || "withdraw".equals(methodName)) && params.length >= 1 && params[0] instanceof String) {
                String accountNumber = (String) params[0];

                System.out.println("SecurityInterceptor: User role attempting deposit/withdraw for account: " + accountNumber);
            } else if ("transferFunds".equals(methodName) && params.length >= 1 && params[0] instanceof String) {
                String sourceAccountNumber = (String) params[0];

                System.out.println("SecurityInterceptor: User role attempting transfer from account: " + sourceAccountNumber);
            }

        }

        return ic.proceed();
    }
}