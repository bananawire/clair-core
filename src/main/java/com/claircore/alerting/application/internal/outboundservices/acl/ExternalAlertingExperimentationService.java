package com.claircore.alerting.application.internal.outboundservices.acl;

import com.claircore.experimentation.interfaces.acl.ExperimentationContextFacade;
import org.springframework.stereotype.Service;

import java.util.UUID;

/** Consumer-side ACL for the variant assignment owned by the Experimentation bounded context. */
@Service
public class ExternalAlertingExperimentationService {

    static final String ACTIONABLE_ALERTS_EXPERIMENT = "EXP-01";

    private final ExperimentationContextFacade experimentationContextFacade;

    public ExternalAlertingExperimentationService(ExperimentationContextFacade experimentationContextFacade) {
        this.experimentationContextFacade = experimentationContextFacade;
    }

    /** True when the account is in the treatment of EXP-01 and must see the recommendation. */
    public boolean showsAlertRecommendations(UUID userId) {
        return "B".equals(experimentationContextFacade.variantFor(userId, ACTIONABLE_ALERTS_EXPERIMENT));
    }
}
