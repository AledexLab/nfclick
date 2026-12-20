package com.nfclick.tagscan.infrastructure.grpc;

import com.nfclick.tagscan.grpc.v1.RegisterScanRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TagScanProtocolCompatibilityTest {

    @Test
    void additiveFieldIsIgnoredAndPreservedByOlderClient() throws Exception {
        RegisterScanRequest currentRequest = RegisterScanRequest.newBuilder()
                .setTagUid("tag-1")
                .setDeviceId("reader-1")
                .setIdempotencyKey("key-1")
                .setRequestId("request-1")
                .setSource("rest-gateway")
                .build();

        com.nfclick.tagscan.grpc.v1legacy.RegisterScanRequest legacyRequest =
                com.nfclick.tagscan.grpc.v1legacy.RegisterScanRequest.parseFrom(currentRequest.toByteArray());
        RegisterScanRequest upgradedRequest =
                RegisterScanRequest.parseFrom(legacyRequest.toByteArray());

        assertEquals("tag-1", legacyRequest.getTagUid());
        assertEquals("rest-gateway", upgradedRequest.getSource());
    }

    @Test
    void requestFromOlderClientUsesDefaultForNewField() throws Exception {
        com.nfclick.tagscan.grpc.v1legacy.RegisterScanRequest legacyRequest =
                com.nfclick.tagscan.grpc.v1legacy.RegisterScanRequest.newBuilder()
                        .setTagUid("tag-1")
                        .setDeviceId("reader-1")
                        .setIdempotencyKey("key-1")
                        .setRequestId("request-1")
                        .build();

        RegisterScanRequest currentRequest = RegisterScanRequest.parseFrom(legacyRequest.toByteArray());

        assertEquals("", currentRequest.getSource());
    }
}
