package main.java.hw3;

import java.util.LinkedList;
import java.util.List;
import java.util.ArrayList;

public class MyThreadPool {
    private final int poolSize;
    private final List<Worker> workers;
    private final LinkedList<Runnable> taskQueue;
    private volatile boolean isShutdown = false;
    private final Object lock = new Object();

    public MyThreadPool(int poolSize) {
        if (poolSize <= 0) {
            throw new IllegalArgumentException("Pool size must be positive");
        }
        this.poolSize = poolSize;
        this.taskQueue = new LinkedList<>();
        this.workers = new ArrayList<>(poolSize);

        for (int i = 0; i < poolSize; i++) {
            Worker worker = new Worker();
            workers.add(worker);
            new Thread(worker, "Worker-" + i).start();
        }
    }

    public void execute(Runnable task) {
        synchronized (lock) {
            if (isShutdown) {
                throw new IllegalStateException("ThreadPool is shutdown, cannot accept new tasks");
            }
            taskQueue.addLast(task);
            lock.notify();
        }
    }

    public void shutdown() {
        synchronized (lock) {
            isShutdown = true;
            lock.notifyAll();
        }
    }

    public void awaitTermination() {
        for (Worker worker : workers) {
            try {
                worker.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private class Worker implements Runnable {
        private volatile boolean running = true;
        private Thread thread;

        public void run() {
            thread = Thread.currentThread();
            while (true) {
                Runnable task;
                synchronized (lock) {
                    while (taskQueue.isEmpty() && !isShutdown) {
                        try {
                            lock.wait();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            return;
                        }
                    }

                    if (isShutdown && taskQueue.isEmpty()) {
                        break;
                    }
                    task = taskQueue.pollFirst();
                }

                try {
                    if (task != null) {
                        task.run();
                    }
                } catch (RuntimeException e) {
                    e.printStackTrace();
                }
            }
        }

        public void join() throws InterruptedException {
            if (thread != null) {
                thread.join();
            }
        }
    }
}