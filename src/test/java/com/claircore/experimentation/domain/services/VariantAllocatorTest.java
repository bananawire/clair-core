package com.claircore.experimentation.domain.services;

import com.claircore.experimentation.domain.model.valueobjects.ExperimentKey;
import com.claircore.experimentation.domain.model.valueobjects.Variant;
import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class VariantAllocatorTest {

    @Test
    void givesTheSameAccountTheSameVariantEveryTime() {
        UUID userId = UUID.fromString("7f0c9b2e-4a59-4c3f-9a7e-1d2b3c4d5e6f");

        var first = VariantAllocator.allocate(ExperimentKey.EXP_01, userId);

        IntStream.range(0, 20).forEach(i ->
                assertThat(VariantAllocator.allocate(ExperimentKey.EXP_01, userId)).isEqualTo(first));
    }

    @Test
    void splitsAccountsCloseToFiftyFifty() {
        long treatment = IntStream.range(0, 10_000)
                .mapToObj(i -> VariantAllocator.allocate(ExperimentKey.EXP_01, UUID.randomUUID()))
                .filter(variant -> variant == Variant.B)
                .count();

        // V-01 (sample ratio mismatch) tolerates a few percentage points; 10 000 draws stay well inside 46–54 %.
        assertThat(treatment).isBetween(4_600L, 5_400L);
    }

    @Test
    void allocatesEachExperimentIndependently() {
        long sameVariant = IntStream.range(0, 10_000)
                .mapToObj(i -> UUID.randomUUID())
                .filter(id -> VariantAllocator.allocate(ExperimentKey.EXP_02, id)
                        == VariantAllocator.allocate(ExperimentKey.EXP_05, id))
                .count();

        // Independent hashes agree about half the time; a shared hash would agree always.
        assertThat(sameVariant).isBetween(4_600L, 5_400L);
    }

    @Test
    void rejectsMissingArguments() {
        assertThatThrownBy(() -> VariantAllocator.allocate(null, UUID.randomUUID()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> VariantAllocator.allocate(ExperimentKey.EXP_01, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void parsesExperimentCodesLeniently() {
        assertThat(ExperimentKey.fromCode("EXP-01")).isEqualTo(ExperimentKey.EXP_01);
        assertThat(ExperimentKey.fromCode("exp-03")).isEqualTo(ExperimentKey.EXP_03);
        assertThat(ExperimentKey.fromCode("EXP_06")).isEqualTo(ExperimentKey.EXP_06);
        assertThatThrownBy(() -> ExperimentKey.fromCode("EXP-99")).isInstanceOf(IllegalArgumentException.class);
    }
}
