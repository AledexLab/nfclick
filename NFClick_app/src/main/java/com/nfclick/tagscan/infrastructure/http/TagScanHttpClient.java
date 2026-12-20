package com.nfclick.tagscan.infrastructure.http;

import com.nfclick.tagscan.application.exception.TagScanRemoteException;
import com.nfclick.tagscan.application.port.TagScanGateway;
import com.nfclick.tagscan.domain.model.TagScan;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeoutException;

@Component
@Profile("!tagscan-service")
@ConditionalOnProperty(prefix = "tagscan", name = "transport", havingValue = "rest", matchIfMissing = true)
public class TagScanHttpClient implements TagScanGateway {

    private static final String REQUEST_ID_HEADER = RequestIdFilter.REQUEST_ID_HEADER;
    private static final String IDEMPOTENCY_KEY_HEADER = "Idempotency-Key";
    private final RestClient restClient;

    public TagScanHttpClient(RestClient tagScanRestClient) {
        this.restClient = tagScanRestClient;
    }

    @Override
    public void registerScan(TagScan scan, String idempotencyKey, String requestId) {
        execute(() -> restClient.post()
                .uri("/api/scans")
                .header(REQUEST_ID_HEADER, requestId)
                .header(IDEMPOTENCY_KEY_HEADER, idempotencyKey)
                .body(new ScanRequest(scan.getTagUid(), scan.getDeviceId()))
                .retrieve()
                .toBodilessEntity());
    }

    @Override
    public List<TagScan> getAllScans(String requestId) {
        return execute(() -> {
            List<ScanResponse> response = restClient.get()
                    .uri("/api/scans")
                    .header(REQUEST_ID_HEADER, requestId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<ScanResponse>>() {});
            if (response == null) {
                throw new TagScanRemoteException(
                        HttpStatus.BAD_GATEWAY.value(),
                        "Tag-scan service returned an empty response.",
                        null
                );
            }
            return response.stream()
                    .map(scan -> TagScan.restore(
                            scan.scan_id(),
                            scan.tag_uid(),
                            scan.device_id(),
                            scan.scan_date()
                    ))
                    .toList();
        });
    }

    private <T> T execute(CheckedSupplier<T> request) {
        try {
            return request.get();
        } catch (HttpStatusCodeException e) {
            if (e.getStatusCode().is4xxClientError()) {
                throw new TagScanRemoteException(
                        e.getStatusCode().value(),
                        "Tag-scan service rejected the request.",
                        e.getResponseBodyAsString()
                );
            }
            throw new TagScanRemoteException(
                    HttpStatus.BAD_GATEWAY.value(),
                    "Tag-scan service returned an error.",
                    null
            );
        } catch (ResourceAccessException e) {
            int status = isTimeout(e) ? HttpStatus.GATEWAY_TIMEOUT.value() : HttpStatus.SERVICE_UNAVAILABLE.value();
            String message = status == HttpStatus.GATEWAY_TIMEOUT.value()
                    ? "Tag-scan service timed out."
                    : "Tag-scan service is unavailable.";
            throw new TagScanRemoteException(status, message, null);
        } catch (RestClientException e) {
            throw new TagScanRemoteException(
                    HttpStatus.BAD_GATEWAY.value(),
                    "Tag-scan service returned an invalid response.",
                    null
            );
        }
    }

    private boolean isTimeout(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof HttpTimeoutException
                    || cause instanceof SocketTimeoutException
                    || cause instanceof TimeoutException) {
                return true;
            }
        }
        return false;
    }

    @FunctionalInterface
    private interface CheckedSupplier<T> {
        T get();
    }

    private record ScanRequest(String tag_uid, String device_id) {}

    private record ScanResponse(
            Long scan_id,
            String tag_uid,
            String device_id,
            LocalDateTime scan_date
    ) {}
}
