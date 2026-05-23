package com.hongik.benppang.global.lock;

import static org.assertj.core.api.Assertions.*;

import com.hongik.benppang.config.helper.BaseIntegrationTest;
import com.hongik.benppang.global.exception.CustomException;
import com.hongik.benppang.global.exception.ErrorCode;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

@Import(LockAspectTest.LockedTargetConfig.class)
class LockAspectTest extends BaseIntegrationTest {

    @Autowired
    private LockedTarget lockedTarget;

    @Autowired
    private LockUtil lockUtil;

    @Test
    void 동일_키로_호출되는_메서드는_상호_배제된다() throws InterruptedException {
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threadCount);
        AtomicInteger maxConcurrent = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    start.await();
                    lockedTarget.run("same-key", maxConcurrent);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }
        start.countDown();
        done.await(10, TimeUnit.SECONDS);
        executor.shutdownNow();

        assertThat(maxConcurrent.get()).isEqualTo(1);
    }

    @Test
    void 다른_키로_호출되는_메서드는_병렬로_수행된다() throws InterruptedException {
        int threadCount = 8;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threadCount);
        AtomicInteger maxConcurrent = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            int finalI = i;
            executor.submit(() -> {
                try {
                    start.await();
                    lockedTarget.run("key-" + finalI, maxConcurrent);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }
        start.countDown();
        done.await(10, TimeUnit.SECONDS);
        executor.shutdownNow();

        assertThat(maxConcurrent.get()).isGreaterThan(1);
    }

    @Test
    void 락_획득에_실패하면_LOCK_ACQUIRE_FAILED_예외가_발생한다() throws InterruptedException {
        String key = "lock-aspect-test:held-key";
        CountDownLatch acquired = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        Thread holder = new Thread(() -> {
            lockUtil.acquireLock(key, 1);
            acquired.countDown();
            try {
                release.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            lockUtil.releaseLock(key);
        });
        holder.start();
        acquired.await();

        try {
            assertThatThrownBy(() -> lockedTarget.runWithZeroTimeout("held-key"))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(ErrorCode.LOCK_ACQUIRE_FAILED);
        } finally {
            release.countDown();
            holder.join();
        }
    }

    static class LockedTarget {

        private final AtomicInteger concurrent = new AtomicInteger(0);

        @DistributedLock(key = "'lock-aspect-test:' + #key", timeoutSec = 5)
        public void run(String key, AtomicInteger maxConcurrent) throws InterruptedException {
            int now = concurrent.incrementAndGet();
            maxConcurrent.accumulateAndGet(now, Math::max);
            Thread.sleep(20);
            concurrent.decrementAndGet();
        }

        @DistributedLock(key = "'lock-aspect-test:' + #key", timeoutSec = 0)
        public void runWithZeroTimeout(String key) {
            // no-op
        }
    }

    @TestConfiguration
    static class LockedTargetConfig {

        @Bean
        LockedTarget lockedTarget() {
            return new LockedTarget();
        }
    }
}
