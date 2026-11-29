package com.claircore.experimentation.interfaces.acl;

import java.util.UUID;

/** Published contract for contexts that change their behavior per experiment variant. */
public interface ExperimentationContextFacade {

    /**
     * @param experimentCode an experiment id such as {@code EXP-01}
     * @return {@code "A"} or {@code "B"}; unknown or inactive experiments answer {@code "A"}
     */
    String variantFor(UUID userId, String experimentCode);
}
