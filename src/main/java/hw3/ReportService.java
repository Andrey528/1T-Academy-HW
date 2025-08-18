package main.java.hw3;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Semaphore;

public class ReportService {
    public static void main(String[] args) throws InterruptedException {
        MyThreadPool pool = new MyThreadPool(3);
        int totalParts = 10;
        List<ReportBuilder> partBuilders = new ArrayList<>();
        CountDownLatch latch = new CountDownLatch(totalParts);
        Semaphore semaphore = new Semaphore(3);

        for (int i = 0; i < totalParts; i++) {
            final int index = i;
            semaphore.acquire();
            pool.execute(() -> {
                ReportBuilder builder = new ReportBuilder();
                builder.buildPart("Data part " + index);
                synchronized (partBuilders) {
                    partBuilders.add(builder);
                }
                latch.countDown();
                semaphore.release();
            });
        }

        latch.await();

        ReportBuilder finalBuilder = new ReportBuilder();

        List<ReportBuilder> allBuildersSnapshot;
        synchronized (partBuilders) {
            allBuildersSnapshot = new ArrayList<>(partBuilders);
        }

        finalBuilder.buildPart(ReportBuilder.collectResults(allBuildersSnapshot));
        System.out.println(finalBuilder.getResult());

        pool.shutdown();
        pool.awaitTermination();
    }
}
