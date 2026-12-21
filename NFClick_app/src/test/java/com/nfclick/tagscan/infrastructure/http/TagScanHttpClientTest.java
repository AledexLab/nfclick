package com.nfclick.tagscan.infrastructure.http;

import com.nfclick.tagscan.application.exception.TagScanRemoteException;
import com.nfclick.tagscan.domain.model.TagScan;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.net.SocketTimeoutException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class TagScanHttpClientTest {

    @Test
    void retriesOneConnectionFailureAfterBackoff() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://tagscan");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://tagscan/api/scans"))
                .andRespond(withException(new IOException("connection reset")));
        server.expect(requestTo("http://tagscan/api/scans"))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));
        TagScanHttpClient client = new TagScanHttpClient(builder.build());

        assertTrue(client.getAllScans("request-1").isEmpty());
        server.verify();
    }

    @Test
    void stopsAfterOneRetryWhenConnectionRemainsUnavailable() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://tagscan");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://tagscan/api/scans"))
                .andRespond(withException(new IOException("connection refused")));
        server.expect(requestTo("http://tagscan/api/scans"))
                .andRespond(withException(new IOException("connection refused")));
        TagScanHttpClient client = new TagScanHttpClient(builder.build());

        TagScanRemoteException exception = assertThrows(
                TagScanRemoteException.class,
                () -> client.getAllScans("request-2")
        );

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE.value(), exception.getStatusCode());
        server.verify();
    }

    @Test
    void preservesServiceUnavailableFromLoadBalancerWithoutRetrying() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://tagscan");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://tagscan/api/scans"))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));
        TagScanHttpClient client = new TagScanHttpClient(builder.build());

        TagScanRemoteException exception = assertThrows(
                TagScanRemoteException.class,
                () -> client.getAllScans("request-3")
        );

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE.value(), exception.getStatusCode());
        server.verify();
    }

    @Test
    void doesNotRetryTimedOutRequest() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://tagscan");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://tagscan/api/scans"))
                .andRespond(withException(new SocketTimeoutException("read timed out")));
        TagScanHttpClient client = new TagScanHttpClient(builder.build());

        TagScanRemoteException exception = assertThrows(
                TagScanRemoteException.class,
                () -> client.getAllScans("request-timeout")
        );

        assertEquals(HttpStatus.GATEWAY_TIMEOUT.value(), exception.getStatusCode());
        server.verify();
    }

    @Test
    void preservesIdempotencyKeyWhenRetryingRegistration() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://tagscan");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://tagscan/api/scans"))
                .andExpect(header("Idempotency-Key", "scan-key"))
                .andRespond(withException(new IOException("connection reset")));
        server.expect(requestTo("http://tagscan/api/scans"))
                .andExpect(header("Idempotency-Key", "scan-key"))
                .andRespond(withStatus(HttpStatus.CREATED));
        TagScanHttpClient client = new TagScanHttpClient(builder.build());

        client.registerScan(new TagScan("UID1", "device-1"), "scan-key", "request-register");

        server.verify();
    }
}
