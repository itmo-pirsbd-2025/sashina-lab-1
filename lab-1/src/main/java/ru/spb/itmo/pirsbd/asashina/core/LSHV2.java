package ru.spb.itmo.pirsbd.asashina.core;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.*;
import java.util.stream.Collectors;

public class LSHV2 {

    private final int bandsNumber;
    private final List<Map<String, IntList>> buckets;
    private int counter;

    public LSHV2(int bandsNumber) {
        this.bandsNumber = bandsNumber;
        this.buckets = new ArrayList<>();
        for (var i = 0; i < bandsNumber; i++) {
            buckets.add(new HashMap<>());
        }
        this.counter = 0;
    }

    public int[][] makeSubvectors(int[] signature) {
        int length = signature.length;
        if (length % bandsNumber != 0) {
            throw new IllegalArgumentException("Invalid signature length");
        }
        int r = length / bandsNumber;
        var subvectors = new int[length / r][length];
        var index = 0;
        for (int i = 0; i < length; i += r) {
            subvectors[index] = Arrays.copyOfRange(signature, i, Math.min(i + r, length));
            index++;
        }
        return subvectors;
    }

    public void addHash(int[] signature) {
        var subvectors = makeSubvectors(signature);
        for (var i = 0; i < subvectors.length; i++) {
            String key = Arrays.stream(subvectors[i])
                    .mapToObj(String::valueOf)
                    .collect(Collectors.joining(","));
            var band = buckets.get(i);
            band.computeIfAbsent(key, k -> new IntArrayList()).add(counter);
        }
        counter++;
    }

    public Set<Candidates> checkCandidates() {
        Set<Candidates> candidates = new HashSet<>();
        for (var band : buckets) {
            for (var hits : band.values()) {
                if (hits.size() > 1) {
                    for (var i = 0; i < hits.size(); i++) {
                        for (var j = i + 1; j < hits.size(); j++) {
                            candidates.add(new Candidates(hits.getInt(i), hits.getInt(j)));
                        }
                    }
                }
            }
        }
        return candidates;
    }

    public record Candidates(int a, int b) {}

}
