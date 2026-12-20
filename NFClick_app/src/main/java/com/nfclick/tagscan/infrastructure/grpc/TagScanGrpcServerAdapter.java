package com.nfclick.tagscan.infrastructure.grpc;

import com.nfclick.tagscan.application.dto.TagScanRequest;
import com.nfclick.tagscan.application.service.TagScanService;
import com.nfclick.tagscan.domain.exception.IdempotencyConflictException;
import com.nfclick.tagscan.domain.exception.InvalidTagScanException;
import com.nfclick.tagscan.domain.model.TagScan;
import com.nfclick.tagscan.grpc.v1.RegisterScanRequest;
import com.nfclick.tagscan.grpc.v1.RegisterScanResponse;
import com.nfclick.tagscan.grpc.v1.ScanRecord;
import com.nfclick.tagscan.grpc.v1.StreamScansRequest;
import com.nfclick.tagscan.grpc.v1.TagScanTransportGrpc;
import io.grpc.Context;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("tagscan-service")
public class TagScanGrpcServerAdapter extends TagScanTransportGrpc.TagScanTransportImplBase {

    private static final Logger LOGGER = LoggerFactory.getLogger(TagScanGrpcServerAdapter.class);

    private final TagScanService tagScanService;

    public TagScanGrpcServerAdapter(TagScanService tagScanService) {
        this.tagScanService = tagScanService;
    }

    @Override
    public void registerScan(
            RegisterScanRequest request,
            StreamObserver<RegisterScanResponse> responseObserver
    ) {
        String requestId = request.getRequestId();
        try {
            String idempotencyKey = request.getIdempotencyKey().isBlank()
                    ? requestId
                    : request.getIdempotencyKey();
            if (idempotencyKey.isBlank() || idempotencyKey.length() > 128) {
                responseObserver.onError(Status.INVALID_ARGUMENT
                        .withDescription("idempotency_key must contain 1 to 128 characters.")
                        .asRuntimeException());
                return;
            }

            TagScan scan = tagScanService.registerScan(
                    new TagScanRequest(request.getTagUid(), request.getDeviceId()),
                    idempotencyKey
            );
            responseObserver.onNext(RegisterScanResponse.newBuilder().setScan(toProto(scan)).build());
            responseObserver.onCompleted();
        } catch (InvalidTagScanException exception) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription(exception.getMessage())
                    .asRuntimeException());
        } catch (IdempotencyConflictException exception) {
            responseObserver.onError(Status.ALREADY_EXISTS
                    .withDescription(exception.getMessage())
                    .asRuntimeException());
        } catch (RuntimeException exception) {
            LOGGER.error("TagScan gRPC registration failed, requestId={}", requestId, exception);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Tag-scan registration failed.")
                    .withCause(exception)
                    .asRuntimeException());
        }
    }

    @Override
    public void streamScans(
            StreamScansRequest request,
            StreamObserver<ScanRecord> responseObserver
    ) {
        try {
            for (TagScan scan : tagScanService.getScansList()) {
                if (Context.current().isCancelled()) {
                    return;
                }
                responseObserver.onNext(toProto(scan));
            }
            responseObserver.onCompleted();
        } catch (RuntimeException exception) {
            LOGGER.error("TagScan gRPC stream failed, requestId={}", request.getRequestId(), exception);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Tag-scan stream failed.")
                    .withCause(exception)
                    .asRuntimeException());
        }
    }

    private static ScanRecord toProto(TagScan scan) {
        return ScanRecord.newBuilder()
                .setScanId(scan.getScanId())
                .setTagUid(scan.getTagUid())
                .setDeviceId(scan.getDeviceId())
                .setScanDate(scan.getScanDate().toString())
                .build();
    }
}
