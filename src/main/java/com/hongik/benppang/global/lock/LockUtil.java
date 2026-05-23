package com.hongik.benppang.global.lock;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class LockUtil {

    private final Map<String, ReentrantLock> locks = new ConcurrentHashMap<>();

    public boolean acquireLock(String key, long timeoutSec) {
        ReentrantLock lock = locks.computeIfAbsent(key, k -> new ReentrantLock());
        try {
            boolean acquired = lock.tryLock(timeoutSec, TimeUnit.SECONDS);
            if (acquired) {
                log.debug("[LockUtil] 락 획득: {}", key);
            } else {
                log.debug("[LockUtil] 락 획득 실패: {}", key);
            }
            return acquired;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("[LockUtil] 락 획득 중 인터럽트: {}", key, e);
            return false;
        }
    }

    public boolean releaseLock(String key) {
        ReentrantLock lock = locks.get(key);
        if (lock == null) {
            log.debug("[LockUtil] 락 해제 실패, 존재하지 않는 락: {}", key);
            return false;
        }
        try {
            lock.unlock();
            log.debug("[LockUtil] 락 해제: {}", key);
            return true;
        } catch (IllegalMonitorStateException e) {
            log.error("[LockUtil] 락 해제 실패, 현재 스레드가 락을 소유하고 있지 않음: {}", key, e);
            return false;
        }
    }
}
