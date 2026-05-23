package com.hongik.benppang.global.lock;

import static com.hongik.benppang.global.exception.ErrorCode.*;

import com.hongik.benppang.global.exception.CustomException;
import java.lang.reflect.Method;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.context.expression.MethodBasedEvaluationContext;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.core.annotation.Order;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.stereotype.Component;

@Order(1) // 트랜잭션 AOP보다 먼저 실행되어야 한다.
@Aspect
@Component
@RequiredArgsConstructor
public class LockAspect {

    private final LockUtil lockUtil;
    private final ExpressionParser parser = new SpelExpressionParser();
    private final ParameterNameDiscoverer parameterNameDiscoverer = new DefaultParameterNameDiscoverer();

    @Around("@annotation(com.hongik.benppang.global.lock.DistributedLock)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        DistributedLock distributedLock = method.getAnnotation(DistributedLock.class);

        String key = parseLockKey(distributedLock, method, joinPoint.getArgs(), joinPoint.getTarget());
        boolean lockAcquired = lockUtil.acquireLock(key, distributedLock.timeoutSec());
        if (!lockAcquired) {
            throw CustomException.from(LOCK_ACQUIRE_FAILED);
        }

        try {
            return joinPoint.proceed();
        } finally {
            lockUtil.releaseLock(key);
        }
    }

    private String parseLockKey(DistributedLock distributedLock, Method method, Object[] args, Object target) {
        String key = distributedLock.key();
        if (key.isEmpty()) {
            return String.format("%s:%s", target.getClass().getSimpleName(), method.getName());
        }
        MethodBasedEvaluationContext context =
                new MethodBasedEvaluationContext(target, method, args, parameterNameDiscoverer);
        String resolved = parser.parseExpression(key).getValue(context, String.class);
        if (resolved == null) {
            throw CustomException.from(LOCK_ACQUIRE_FAILED);
        }
        return resolved;
    }
}
