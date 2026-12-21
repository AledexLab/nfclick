package com.nfclick.operation.infrastructure.integration;

import com.nfclick.operation.application.port.RegisteredTagLookup;
import com.nfclick.operation.domain.exception.RegisteredTagNotFoundException;
import com.nfclick.regtag.application.service.TagRegistryQueryService;
import org.springframework.stereotype.Component;

@Component
public class RegisteredTagLookupAdapter implements RegisteredTagLookup {

    private final TagRegistryQueryService tagRegistry;

    public RegisteredTagLookupAdapter(TagRegistryQueryService tagRegistry) {
        this.tagRegistry = tagRegistry;
    }

    @Override
    public void requireRegistered(String tagUid) {
        if (!tagRegistry.isRegistered(tagUid)) {
            throw new RegisteredTagNotFoundException(tagUid);
        }
    }
}
