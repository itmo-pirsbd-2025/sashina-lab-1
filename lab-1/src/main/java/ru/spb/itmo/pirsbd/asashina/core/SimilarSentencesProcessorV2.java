package ru.spb.itmo.pirsbd.asashina.core;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.Set;

import static ru.spb.itmo.pirsbd.asashina.utils.LSHUtils.*;

public class SimilarSentencesProcessorV2 {

    private static final int DEFAULT_K_VALUE = 2;
    private static final int DEFAULT_BANDS_VALUE = 5;
    private static final int DEFAULT_RESOLUTION_VALUE = 10;

    private final Set<String> sentences;
    private final List<LSHV2.Candidates> candidateList = new ArrayList<>();

    private int k = DEFAULT_K_VALUE;
    private int bands = DEFAULT_BANDS_VALUE;
    private int resolution = DEFAULT_RESOLUTION_VALUE;

    public SimilarSentencesProcessorV2(Set<String> sentences) {
        this.sentences = sentences;
        findCandidates();
    }

    public SimilarSentencesProcessorV2(Set<String> sentences, int k, int resolution, int bands) {
        this.sentences = sentences;
        this.k = k;
        this.resolution = resolution;
        this.bands = bands;
        findCandidates();
    }

    public List<LSHV2.Candidates> getFirstNSimilarSentences(int n) {
        return candidateList.subList(0, Math.min(n, candidateList.size()));
    }

    private void findCandidates() {
        List<Set<String>> shingles = new ArrayList<>();
        for (var sentence : sentences) {
            shingles.add(buildShingles(sentence, k));
        }
        var vocabulary = buildVocabularyV2(shingles);
        var shinglesArray = new BitSet[shingles.size()];
        for (var i = 0; i < shingles.size(); i++) {
            shinglesArray[i] = oneHotV2(shingles.get(i), vocabulary);
        }

        var minhashArray = buildMinHashArrayV2(vocabulary, resolution);
        var signatures = new int[shinglesArray.length][minhashArray.length];
        for (var i = 0; i < shinglesArray.length; i++) {
            signatures[i] = getSignatureV2(minhashArray, shinglesArray[i]);
        }

        var lsh = new LSHV2(bands);
        for (var signature : signatures) {
            lsh.addHash(signature);
        }
        Set<LSHV2.Candidates> candidatePairs = lsh.checkCandidates();
        candidateList.addAll(candidatePairs);
    }

}
