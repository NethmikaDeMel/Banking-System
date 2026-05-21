package lk.jiat.app.process.interceptor;

import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import lk.jiat.app.core.util.FileLogger;

import java.io.Serializable;
import java.util.Arrays;

@Interceptor
@AuditLog
public class AuditInterceptor implements Serializable {

    @AroundInvoke
    public Object logMethodEntryAndExit(InvocationContext ic) throws Exception {
        long startTime = System.currentTimeMillis();
        String methodName = ic.getMethod().getName();
        String className = ic.getMethod().getDeclaringClass().getName();
        String fullMethodName = className + "." + methodName;

        StringBuilder logMessage = new StringBuilder();
        logMessage.append("Method Invoked: ").append(fullMethodName);
        logMessage.append(" Arguments: ").append(Arrays.toString(ic.getParameters()));

        FileLogger.log("--- AUDIT LOG START ---");
        FileLogger.log(logMessage.toString());

        Object result;
        try {
            result = ic.proceed();
            FileLogger.log("Method Exited Successfully: " + fullMethodName);

        } catch (Exception e) {
            FileLogger.logError("Method Exited with Exception: " + fullMethodName);
            FileLogger.logError("Exception Type: " + e.getClass().getName());
            FileLogger.logError("Exception Message: " + e.getMessage());
            throw e;
        } finally {
            long endTime = System.currentTimeMillis();
            FileLogger.log("Execution Time: " + (endTime - startTime) + " ms");
            FileLogger.log("--- AUDIT LOG END ---");
        }
        return result;
    }
}
