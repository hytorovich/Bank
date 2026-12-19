package ru.learning.bank.infrastructure;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    @Around("execution(public * ru.learning.bank.services..*(..))")
    public Object logExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            // Не логируем аргументы и возвращаемые данные: среди них могут быть пароли.
            double ms = (System.nanoTime() - start) / 1_000_000.0;
            log.info("Сервис: {} | Время: {} мс", joinPoint.getSignature().toShortString(), ms);
        }
    }
}
