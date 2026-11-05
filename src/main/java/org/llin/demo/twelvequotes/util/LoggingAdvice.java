package org.llin.demo.twelvequotes.util;

import java.time.Duration;
import java.time.Instant;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAdvice {

	private static final Logger logger = LoggerFactory.getLogger(LoggingAdvice.class);
	private static final String PACKAGE = "org.llin.demo.twelvequotes";

	@Around("execution(* " + PACKAGE + ".controller.*.*(..))")
	public Object aroundController(ProceedingJoinPoint joinPoint) throws Throwable {
		return logExecutionTime("CONTROLLER", joinPoint);
	}

	@Around("execution(* " + PACKAGE + ".menu.*.*(..))")
	public Object aroundMenu(ProceedingJoinPoint joinPoint) throws Throwable {
		return logExecutionTime("MENU", joinPoint);
	}

	@Around("execution(* " + PACKAGE + ".service.*.*(..))")
	public Object aroundService(ProceedingJoinPoint joinPoint) throws Throwable {
		return logExecutionTime("SERVICE", joinPoint);
	}

	@Around("execution(* " + PACKAGE + ".util.*.*(..))")
	public Object aroundUtility(ProceedingJoinPoint joinPoint) throws Throwable {
		return logExecutionTime("UTILITY", joinPoint);
	}

	private Object logExecutionTime(String layer, ProceedingJoinPoint joinPoint) throws Throwable {
		Signature signature = joinPoint.getSignature();
		String methodName = signature.getName();
		String className = signature.getDeclaringTypeName().replace(PACKAGE + ".", ""); // cleaner name

		logger.trace("START {} -> {}.{}", layer, className, methodName);
		Instant start = Instant.now();

		try {
			return joinPoint.proceed();
		} catch (Throwable e) {
			// Log the exception at standard ERROR level with the stack trace
			logger.error("EXCEPTION in {} -> {}.{} | Message: {}", layer, className, methodName, e.getMessage(), e);
			throw e; // Rethrow the exception so standard Spring exception handling works
		} finally {
			long millis = Duration.between(start, Instant.now()).toMillis();
			long seconds = millis / 1000;
			logger.trace("END {} -> {}.{} | {} ms ({} s)", layer, className, methodName, millis, seconds);
		}
	}

	@AfterThrowing(pointcut = "execution(* org.llin.demo.twelvequotes.controller.*.*(..)) || "
					        + "execution(* org.llin.demo.twelvequotes.service.*.*(..))", throwing = "ex")
	public void logException(JoinPoint joinPoint, Throwable ex) {
		String methodName = joinPoint.getSignature().getName();
		logger.error("Exception thrown in method {} with message: {}", methodName, ex.getMessage(), ex);
	}

}