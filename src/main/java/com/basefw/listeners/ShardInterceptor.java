package com.basefw.listeners;

import com.basefw.config.Configuration;
import com.basefw.utils.BaseLog;
import org.testng.IMethodInstance;
import org.testng.IMethodInterceptor;
import org.testng.ITestContext;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Splits the tests between machines: with -Dshard=2/3 this run keeps only its share (the 2nd of 3).
 * Run the same command with 1/3, 2/3 and 3/3 on three machines and every test runs exactly once.
 *
 * Tests are split by class, so a class and its DataProvider rows stay on one machine. Classes are
 * handed out biggest first to the machine with the fewest tests so far. Every machine sees the same
 * classes and computes the same split, so nothing runs twice or gets lost. Without -Dshard every test runs.
 * Also read from the env var SHARD.
 */
public class ShardInterceptor implements IMethodInterceptor {

    @Override
    public List<IMethodInstance> intercept(List<IMethodInstance> methods, ITestContext context) {
        String spec = Configuration.get("shard", "").trim();
        if (spec.isEmpty() || methods.isEmpty()) {
            return methods;
        }
        String[] parts = spec.split("/");
        int index;
        int total;
        try {
            index = Integer.parseInt(parts[0].trim());
            total = Integer.parseInt(parts[1].trim());
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("shard must look like 2/3, got: " + spec);
        }
        if (total < 1 || index < 1 || index > total) {
            throw new IllegalArgumentException("shard must be between 1/" + total + " and " + total + "/" + total + ", got: " + spec);
        }

        // test methods per class, in a fixed order so every machine computes the same split
        Map<String, Integer> sizeByClass = new TreeMap<>();
        for (IMethodInstance m : methods) {
            sizeByClass.merge(className(m), 1, Integer::sum);
        }
        List<Map.Entry<String, Integer>> classes = new ArrayList<>(sizeByClass.entrySet());
        classes.sort(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder())
                .thenComparing(Map.Entry.comparingByKey()));

        int[] load = new int[total];
        Map<String, Integer> shardOf = new HashMap<>();
        for (Map.Entry<String, Integer> c : classes) {
            int target = 0;
            for (int i = 1; i < total; i++) {
                if (load[i] < load[target]) {
                    target = i;
                }
            }
            shardOf.put(c.getKey(), target + 1);
            load[target] += c.getValue();
        }

        List<IMethodInstance> mine = methods.stream()
                .filter(m -> shardOf.get(className(m)) == index)
                .collect(Collectors.toList());
        String myClasses = shardOf.entrySet().stream()
                .filter(e -> e.getValue() == index)
                .map(e -> e.getKey().substring(e.getKey().lastIndexOf('.') + 1))
                .sorted()
                .collect(Collectors.joining(", "));
        BaseLog.info(String.format("Shard %d/%d [%s]: %d of %d test methods -> %s",
                index, total, context.getName(), mine.size(), methods.size(), myClasses.isEmpty() ? "(none)" : myClasses));
        return mine;
    }

    private static String className(IMethodInstance m) {
        return m.getMethod().getRealClass().getName();
    }
}
