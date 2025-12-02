package ru.spb.itmo.pirsbd.asashina.utils;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class LSHUtils {

    private final static Random RANDOM = ThreadLocalRandom.current();

    public static Set<String> buildShingles(String sentence, int k) {
        Set<String> shingles = new HashSet<>();
        var length = sentence.length();
        for (var i = 0; i < length - k; i++) {
            shingles.add(sentence.substring(i, i + k));
        }
        return shingles;
    }

    public static Map<String, Integer> buildVocabularyV1(List<Set<String>> shingleSets) {
        Set<String> fullSet = new HashSet<>();
        shingleSets.forEach(fullSet::addAll);

        Map<String, Integer> vocabulary = new HashMap<>();
        var index = 0;
        for (String shingle : fullSet) {
            vocabulary.put(shingle, index++);
        }
        return vocabulary;
    }

    public static Object2IntMap<String> buildVocabularyV2(List<Set<String>> shingleSets) {
        Set<String> fullSet = new HashSet<>();
        shingleSets.forEach(fullSet::addAll);

        Object2IntMap<String> vocabulary = new Object2IntOpenHashMap<>(fullSet.size());
        var index = 0;
        for (var shingle : fullSet) {
            vocabulary.put(shingle, index++);
        }
        return vocabulary;
    }

    public static double[] oneHotV1(Set<String> shingles, Map<String, Integer> vocabulary) {
        var vector = new double[vocabulary.size()];
        for (var shingle : shingles) {
            var index = vocabulary.get(shingle);
            if (index != null) {
                vector[index] = 1.0;
            }
        }
        return vector;
    }

    public static BitSet oneHotV2(Set<String> shingles, Object2IntMap<String> vocabulary) {
        var bits = new BitSet(vocabulary.size());
        for (var shingle : shingles) {
            var index = vocabulary.getInt(shingle);
            if (index != -1) {
                bits.set(index);
            }
        }
        return bits;
    }

    public static int[][] buildMinHashArrayV1(Map<String, Integer> vocabulary, int resolution) {
        var length = vocabulary.size();
        var arr = new int[resolution][length];

        for (var i = 0; i < resolution; i++) {
            List<Integer> permutation = new ArrayList<>();
            for (var j = 0; j < length; j++) {
                permutation.add(j);
            }
            Collections.shuffle(permutation, RANDOM);
            for (var j = 0; j < length; j++) {
                arr[i][j] = permutation.get(j) + 1;
            }
        }
        return arr;
    }

    public static int[][] buildMinHashArrayV2(Object2IntMap<String> vocabulary, int resolution) {
        var length = vocabulary.size();
        var arr = new int[resolution][length];

        for (var i = 0; i < resolution; i++) {
            IntList permutation = new IntArrayList(length);
            for (int j = 0; j < length; j++) {
                permutation.add(j);
            }
            Collections.shuffle(permutation, RANDOM);
            for (var j = 0; j < length; j++) {
                arr[i][j] = permutation.getInt(j) + 1;
            }
        }
        return arr;
    }

    public static int[] getSignatureV1(int[][] minhash, double[] vector) {
        List<Integer> indices = new ArrayList<>();
        for (var i = 0; i < vector.length; i++) {
            if (vector[i] == 1.0) {
                indices.add(i);
            }
        }
        if (indices.isEmpty()) {
            throw new IllegalArgumentException("Vector contains only zeros");
        }
        var signature = new int[minhash.length];
        for (var i = 0; i < minhash.length; i++) {
            var min = Integer.MAX_VALUE;
            for (var idx : indices) {
                if (minhash[i][idx] < min) {
                    min = minhash[i][idx];
                }
            }
            signature[i] = min;
        }
        return signature;
    }

    public static int[] getSignatureV2(int[][] minhash, BitSet vector) {
        IntList indices = new IntArrayList(vector.length());
        for (var i = 0; i < vector.length(); i++) {
            if (vector.get(i)) {
                indices.add(i);
            }
        }
        if (indices.isEmpty()) {
            throw new IllegalArgumentException("Vector contains only zeros");
        }
        var signature = new int[minhash.length];
        for (var i = 0; i < minhash.length; i++) {
            var min = Integer.MAX_VALUE;
            for (var idx : indices) {
                if (minhash[i][idx] < min) {
                    min = minhash[i][idx];
                }
            }
            signature[i] = min;
        }
        return signature;
    }

}
