package com.nfclick.tagscan.infrastructure.grpc;

import com.nfclick.tagscan.application.exception.TagScanRemoteException;
import com.nfclick.tagscan.application.port.TagScanGateway;
import com.nfclick.tagscan.domain.model.TagScan;
import com.nfclick.tagscan.grpc.v1.RegisterScanRequest;
import com.nfclick.tagscan.grpc.v1.StreamScansRequest;
import com.nfclick.tagscan.grpc.v1.TagScanTransportGrpc;
import io.grpc.ManagedChannel;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
@Profile("!tagscan-service")
@ConditionalOnProperty(prefix = "tagscan", name = "transport", havingValue = "grpc")
public class TagScanGrpcClient implements TagScanGateway {

    private final ManagedChannel channel;
    private final Duration deadline;

    public TagScanGrpcClient(
            ManagedChannel tagScanGrpcChannel,
            @Value("${tagscan.grpc.deadline:3000ms}") Duration deadline
    ) {
        this.channel = tagScanGrpcChannel;
        this.deadline = deadline;
    }

    @Override
    public void registerScan(TagScan scan, String idempotencyKey, String requestId) {
        RegisterScanRequest request = RegisterScanRequest.newBuilder()
                .setTagUid(scan.getTagUid())
                .setDeviceId(scan.getDeviceId())
                .setIdempotencyKey(idempotencyKey)
                .setRequestId(requestId)
                .setSource("rest-gateway")
                .build();
        try {
            stub().registerScan(request);
        } catch (StatusRuntimeException exception) {
            throw toRemoteException(exception);
        }
    }

    @Override
    public List<TagScan> getAllScans(String requestId) {
        try {
            var scans = stub().streamScans(
                    StreamScansRequest.newBuilder().setRequestId(requestId).build()
            );
            List<TagScan> result = new ArrayList<>();
            while (scans.hasNext()) {
                var scan = scans.next();
                result.add(TagScan.restore(
                        scan.getScanId(),
                        scan.getTagUid(),
                        scan.getDeviceId(),
                        LocalDateTime.parse(scan.getScanDate())
                ));
            }
            return List.copyOf(result);
        } catch (StatusRuntimeException exception) {
            throw toRemoteException(exception);
        } catch (RuntimeException exception) {
            throw new TagScanRemoteException(
                    502,
                    "Tag-scan service returned an invalid response.",
                    null,
                    exception
            );
        }
    }

    private TagScanTransportGrpc.TagScanTransportBlockingStub stub() {
        return TagScanTransportGrpc.newBlockingStub(channel)
                .withDeadlineAfter(deadline.toMillis(), TimeUnit.MILLISECONDS);
    }

    private TagScanRemoteException toRemoteException(StatusRuntimeException exception) {
        Status status = exception.getStatus();
        int httpStatus = switch (status.getCode()) {
            case INVALID_ARGUMENT -> 400;
            case ALREADY_EXISTS -> 409;
            case DEADLINE_EXCEEDED -> 504;
            case UNAVAILABLE -> 503;
            default -> 502;
        };
        String message = switch (status.getCode()) {
            case INVALID_ARGUMENT -> "Tag-scan service rejected the request.";
            case ALREADY_EXISTS -> "Tag-scan idempotency key conflicts with an existing request.";
            case DEADLINE_EXCEEDED -> "Tag-scan service timed out.";
            case UNAVAILABLE -> "Tag-scan service is unavailable.";
            default -> "Tag-scan service returned an error.";
        };
        return new TagScanRemoteException(httpStatus, message, null, exception);
    }
}
