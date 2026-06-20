package com.rentease.common;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

@Aspect
public class EnterpriseLoggingAspect {

    private static final Logger LOGGER = LoggerFactory.getLogger(EnterpriseLoggingAspect.class);

    @Around("within(@org.springframework.web.bind.annotation.RestController *) || within(@org.springframework.stereotype.Service *)")
    public Object logExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        String method = joinPoint.getSignature().toShortString();
        String correlationId = MDC.get(CorrelationIdFilter.MDC_KEY);
        try {
            Object result = joinPoint.proceed();
            LOGGER.info("method={} correlationId={} durationMs={} status=SUCCESS",
                    method, correlationId, System.currentTimeMillis() - start);
            return result;
        } catch (Throwable ex) {
            LOGGER.warn("method={} correlationId={} durationMs={} status=FAILED error={}",
                    method, correlationId, System.currentTimeMillis() - start, ex.getMessage());
            throw ex;
        }
    }
}
