package com.football.config;

import com.football.entity.SysLog;
import com.football.service.SysLogService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import javax.servlet.http.HttpServletRequest;

@Aspect
@Component
public class LogAspect {

    @Autowired
    private SysLogService sysLogService;

    @Pointcut("execution(* com.football.controller.*.*(..)) && !execution(* com.football.controller.SysLogController.*(..))")
    public void logPointcut() {}

    @Around("logPointcut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        Object result = point.proceed();
        try {
            saveLog(point);
        } catch (Exception e) {
            // ignore log error
        }
        return result;
    }

    private void saveLog(ProceedingJoinPoint point) {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) return;
        HttpServletRequest request = attributes.getRequest();
        String method = request.getMethod();
        // Only log write operations
        if ("GET".equalsIgnoreCase(method)) return;

        SysLog sysLog = new SysLog();
        String userId = request.getHeader("X-User-Id");
        if (userId != null && !userId.isEmpty()) {
            try { sysLog.setUserId(Long.parseLong(userId)); } catch (NumberFormatException ignored) {}
        }
        sysLog.setUsername(request.getHeader("X-Username"));

        String className = point.getTarget().getClass().getSimpleName();
        String methodName = point.getSignature().getName();
        sysLog.setMethod(className + "." + methodName);
        sysLog.setOperation(getOperationDesc(className, methodName, method));
        sysLog.setIp(getIpAddr(request));

        String uri = request.getRequestURI();
        sysLog.setParams(method + " " + uri);
        sysLogService.add(sysLog);
    }

    private String getOperationDesc(String className, String methodName, String httpMethod) {
        String module = className.replace("Controller", "");
        String action;
        if (methodName.startsWith("add") || methodName.startsWith("register") || "POST".equals(httpMethod)) {
            action = "新增";
        } else if (methodName.startsWith("update") || methodName.startsWith("confirm") || "PUT".equals(httpMethod)) {
            action = "修改";
        } else if (methodName.startsWith("delete") || methodName.startsWith("cancel") || "DELETE".equals(httpMethod)) {
            action = "删除";
        } else {
            action = methodName;
        }
        return module + "-" + action;
    }

    private String getIpAddr(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
