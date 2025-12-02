package ru.spb.itmo.pirsbd.asashina.core;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LSHTest {

    private static final Set<String> TEST_DATA1 = Set.of(
            "Children in red shirts are playing in the leaves",
            "Two young women are sparring in a kickboxing fight",
            "Two young women are not sparring in a kickboxing fight"
    );

    private static final Set<String> TEST_DATA2 = Set.of(
            "Children in red shirts are playing in the leaves",
            "Two young women are sparring in a kickboxing fight"
    );

    @Test
    void findSimilarSentencesV1Test() {
        var processor = new SimilarSentencesProcessorV1(TEST_DATA1);

        var result = processor.getFirstNSimilarSentences(2);
        assertEquals(1, result.size());
    }

    @Test
    void findCompletelyDifferentSentencesV1Test() {
        var processor = new SimilarSentencesProcessorV1(TEST_DATA2);

        var result = processor.getFirstNSimilarSentences(2);
        assertEquals(0, result.size());
    }

    @Test
    void findSimilarSentencesV2Test() {
        var processor = new SimilarSentencesProcessorV2(TEST_DATA1);

        var result = processor.getFirstNSimilarSentences(2);
        assertEquals(1, result.size());
    }

    @Test
    void findCompletelyDifferentSentencesV2Test() {
        var processor = new SimilarSentencesProcessorV2(TEST_DATA2);

        var result = processor.getFirstNSimilarSentences(2);
        assertEquals(0, result.size());
    }

}