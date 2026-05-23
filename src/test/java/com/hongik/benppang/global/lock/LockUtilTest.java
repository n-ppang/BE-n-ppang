package com.hongik.benppang.global.lock;

import static org.assertj.core.api.Assertions.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class LockUtilTest {

    private final LockUtil lockUtil = new LockUtil();

    @Nested
    class 락을_획득할_때 {

        @Test
        void 락이_사용_중이_아니면_즉시_획득에_성공한다() {
            String key = "key-1";

            boolean acquired = lockUtil.acquireLock(key, 1);

            assertThat(acquired).isTrue();
            lockUtil.releaseLock(key);
        }

        @Test
        void 다른_스레드가_보유한_락은_대기_시간_내에_해제되면_획득에_성공한다() throws InterruptedException {
            String key = "key-2";
            CountDownLatch acquiredByOther = new CountDownLatch(1);
            CountDownLatch releaseSignal = new CountDownLatch(1);
            Thread holder = new Thread(() -> {
                lockUtil.acquireLock(key, 1);
                acquiredByOther.countDown();
                try {
                    releaseSignal.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                lockUtil.releaseLock(key);
            });
            holder.start();
            acquiredByOther.await();

            Thread releaser = new Thread(() -> {
                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                releaseSignal.countDown();
            });
            releaser.start();
            boolean acquired = lockUtil.acquireLock(key, 1);
            lockUtil.releaseLock(key);
            holder.join();
            releaser.join();

            assertThat(acquired).isTrue();
        }

        @Test
        void 다른_스레드가_보유한_락이_대기_시간_내에_해제되지_않으면_획득에_실패한다() throws InterruptedException {
            String key = "key-3";
            CountDownLatch acquiredByOther = new CountDownLatch(1);
            CountDownLatch releaseSignal = new CountDownLatch(1);
            Thread holder = new Thread(() -> {
                lockUtil.acquireLock(key, 1);
                acquiredByOther.countDown();
                try {
                    releaseSignal.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                lockUtil.releaseLock(key);
            });
            holder.start();
            acquiredByOther.await();

            boolean acquired = lockUtil.acquireLock(key, 0);

            assertThat(acquired).isFalse();
            releaseSignal.countDown();
            holder.join();
        }
    }

    @Nested
    class 동시_요청을_직렬화할_때 {

        @Test
        void 동일_키에_대한_동시_접근은_상호_배제된다() throws InterruptedException {
            String key = "key-mutex";
            int threadCount = 20;
            ExecutorService executor = Executors.newFixedThreadPool(threadCount);
            CountDownLatch start = new CountDownLatch(1);
            CountDownLatch done = new CountDownLatch(threadCount);
            AtomicInteger concurrent = new AtomicInteger(0);
            AtomicInteger maxConcurrent = new AtomicInteger(0);

            for (int i = 0; i < threadCount; i++) {
                executor.submit(() -> {
                    try {
                        start.await();
                        boolean acquired = lockUtil.acquireLock(key, 5);
                        try {
                            int now = concurrent.incrementAndGet();
                            maxConcurrent.accumulateAndGet(now, Math::max);
                            Thread.sleep(5);
                            concurrent.decrementAndGet();
                        } finally {
                            if (acquired) {
                                lockUtil.releaseLock(key);
                            }
                        }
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
    }
}
