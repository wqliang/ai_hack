package com.streamclient.core;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread pool manager for concurrent session handling.
 */
public class ThreadPoolManager {

    private static final int DEFAULT_THREAD_POOL_SIZE = 10;
    private final ExecutorService executorService;

    public ThreadPoolManager() {
        this(DEFAULT_THREAD_POOL_SIZE);
    }

    public ThreadPoolManager(int threadPoolSize) {
        this.executorService = Executors.newFixedThreadPool(threadPoolSize, new StreamClientThreadFactory());
    }

    /**
     * Gets the executor service for submitting tasks.
     *
     * @return the executor service
     */
    public ExecutorService getExecutorService() {
        return executorService;
    }

    /**
     * Shuts down the thread pool gracefully.
     */
    public void shutdown() {
        executorService.shutdown();
    }

    /**
     * Custom thread factory for stream client threads.
     */
    private static class StreamClientThreadFactory implements ThreadFactory {
        private final AtomicInteger threadNumber = new AtomicInteger(1);

        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "StreamClient-" + threadNumber.getAndIncrement());
            t.setDaemon(false);
            return t;
        }
    }
}