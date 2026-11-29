package com.claircore.experimentation.domain.services;

import com.claircore.experimentation.domain.model.valueobjects.ExperimentKey;
import com.claircore.experimentation.domain.model.valueobjects.Variant;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

/**
 * Deterministic 50/50 allocation. The experiment code salts the hash, so the variant an account
 * gets in one experiment says nothing about the variant it gets in another (one independent hash
 * per experiment, as section 8.2.6 of the report requires).
 */
public final class VariantAllocator {

    private VariantAllocator() {
    }

    public static Variant allocate(ExperimentKey experiment, UUID userId) {
        if (experiment == null || userId == null) {
            throw new IllegalArgumentException("Experiment and user are required");
        }
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest((experiment.code() + ":" + userId).getBytes(StandardCharsets.UTF_8));
            return (digest[0] & 1) == 0 ? Variant.A : Variant.B;
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }
}
