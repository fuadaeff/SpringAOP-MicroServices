package org.example.springaop.controller;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;

@Slf4j
@Aspect
@Component
public class LoggingAspect {


    @Pointcut("within(org.example.springaop.controller..*)")
    public void controllerPointcut() {}


    @Pointcut("within(org.example.springaop.controller..*)")
    public void servicePointcut() {}


    @Around("controllerPointcut()")
    public Object logAroundController(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String className = signature.getDeclaringTypeName();
        String methodName = signature.getName();


        String requestInfo = getRequestInfo();

        log.info(">>> [CONTROLLER] {}.{}() | {} | Args: {}",
                className, methodName, requestInfo,
                Arrays.toString(joinPoint.getArgs()));

        long startTime = System.currentTimeMillis();
        Object result;

        try {
            result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - startTime;

            log.info("<<< [CONTROLLER] {}.{}() | Duration: {} ms | Status: SUCCESS",
                    className, methodName, duration);

            return result;
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("<<< [CONTROLLER] {}.{}() | Duration: {} ms | Status: FAILED | Error: {}",
                    className, methodName, duration, e.getMessage());
            throw e;
        }
    }


    @Around("servicePointcut()")
    public Object logAroundService(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String className = signature.getDeclaringTypeName();
        String methodName = signature.getName();

        log.debug(">>> [SERVICE] {}.{}() | Args: {}",
                className, methodName, Arrays.toString(joinPoint.getArgs()));

        long startTime = System.currentTimeMillis();
        Object result;

        try {
            result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - startTime;

            log.debug("<<< [SERVICE] {}.{}() | Duration: {} ms | Status: SUCCESS",
                    className, methodName, duration);

            return result;
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("<<< [SERVICE] {}.{}() | Duration: {} ms | Status: FAILED | Error: {}",
                    className, methodName, duration, e.getMessage());
            throw e;
        }
    }

    private String getRequestInfo() {
        try {
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                return request.getMethod() + " " + request.getRequestURI();
            }
        } catch (Exception ignored) {}
        return "N/A";
    }
}