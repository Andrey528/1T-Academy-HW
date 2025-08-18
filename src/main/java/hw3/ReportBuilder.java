package main.java.hw3;

import java.util.ArrayList;
import java.util.List;

public class ReportBuilder {
    private static final ThreadLocal<String> threadLocalData = new ThreadLocal<>();
    private final List<String> partialResults;

    public ReportBuilder() {
        this.partialResults = new ArrayList<>();
    }

    public void buildPart(String data) {
        threadLocalData.set(data);

        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        partialResults.add("Part: " + data + "\n");
    }

    public String getResult() {
        return "Report: " + String.join(", ", partialResults);
    }

    public static String collectResults(List<ReportBuilder> builders) {
        StringBuilder sb = new StringBuilder("Final Report: \n");
        for (ReportBuilder builder : builders) {
            sb.append(builder.getResult());
        }
        return sb.toString();
    }
}