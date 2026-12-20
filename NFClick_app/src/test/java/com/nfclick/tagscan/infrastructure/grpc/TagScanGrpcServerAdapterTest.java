package com.nfclick.tagscan.infrastructure.grpc;

import com.nfclick.tagscan.application.exception.TagScanRemoteException;
import com.nfclick.tagscan.application.service.TagScanService;
import com.nfclick.tagscan.domain.model.TagScan;
import com.nfclick.tagscan.grpc.v1.RegisterScanRequest;
import com.nfclick.tagscan.grpc.v1.TagScanTransportGrpc;
import com.nfclick.tagscan.infrastructure.persistence.inmemory.InMemoryTagScanRepository;
import io.grpc.ManagedChannel;
import io.grpc.Server;
import io.grpc.inprocess.InProcessChannelBuilder;
import io.grpc.inprocess.InProcessServerBuilder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.AbstractList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TagScanGrpcServerAdapterTest {

    private Server server;
    private ManagedChannel channel;

    @AfterEach
    void shutDownGrpc() {
        if (channel != null) {
            channel.shutdownNow();
        }
        if (server != null) {
            server.shutdownNow();
        }
    }

    @Test
    void registersAndStreamsScans() throws Exception {
        startServer(new TagScanService(new InMemoryTagScanRepository()));
        TagScanGrpcClient client = new TagScanGrpcClient(channel, Duration.ofSeconds(2));

        client.registerScan(new TagScan("tag-1", "reader-1"), "key-1", "request-1");
        List<TagScan> scans = client.getAllScans("request-2");

        assertEquals(1, scans.size());
        assertEquals("tag-1", scans.getFirst().getTagUid());
        assertEquals("reader-1", scans.getFirst().getDeviceId());
    }

    @Test
    void reportsInvalidDataAndIdempotencyConflictsAsProtocolStatuses() throws Exception {
        startServer(new TagScanService(new InMemoryTagScanRepository()));
        TagScanGrpcClient client = new TagScanGrpcClient(channel, Duration.ofSeconds(2));
        TagScanTransportGrpc.TagScanTransportBlockingStub stub =
                TagScanTransportGrpc.newBlockingStub(channel);

        var invalid = assertThrows(
                io.grpc.StatusRuntimeException.class,
                () -> stub.registerScan(RegisterScanRequest.newBuilder()
                        .setDeviceId("reader-1")
                        .setIdempotencyKey("invalid-key")
                        .setRequestId("request-1")
                        .build())
        );
        assertEquals(io.grpc.Status.Code.INVALID_ARGUMENT, invalid.getStatus().getCode());

        client.registerScan(new TagScan("tag-1", "reader-1"), "same-key", "request-2");
        TagScanRemoteException conflict = assertThrows(
                TagScanRemoteException.class,
                () -> client.registerScan(new TagScan("tag-2", "reader-1"), "same-key", "request-3")
        );
        assertEquals(409, conflict.getStatusCode());
    }

    @Test
    void deadlineCancelsAnInProgressServerStream() throws Exception {
        AtomicInteger rowsRead = new AtomicInteger();
        TagScanService slowService = new TagScanService(new InMemoryTagScanRepository()) {
            @Override
            public List<TagScan> getScansList() {
                return new AbstractList<>() {
                    @Override
                    public TagScan get(int index) {
                        rowsRead.incrementAndGet();
                        try {
                            Thread.sleep(10);
                        } catch (InterruptedException exception) {
                            Thread.currentThread().interrupt();
                            throw new IllegalStateException(exception);
                        }
                        return TagScan.restore(
                                (long) index + 1,
                                "tag-" + index,
                                "reader-1",
                                LocalDateTime.now()
                        );
                    }

                    @Override
                    public int size() {
                        return 100;
                    }
                };
            }
        };
        startServer(slowService);
        TagScanGrpcClient client = new TagScanGrpcClient(channel, Duration.ofMillis(50));

        TagScanRemoteException timeout = assertThrows(
                TagScanRemoteException.class,
                () -> client.getAllScans("deadline-test")
        );
        Thread.sleep(100);

        assertEquals(504, timeout.getStatusCode());
        assertTrue(rowsRead.get() < 100);
    }

    @Test
    void unavailableServerMapsToServiceUnavailable() {
        String serverName = InProcessServerBuilder.generateName();
        channel = InProcessChannelBuilder.forName(serverName).build();
        TagScanGrpcClient client = new TagScanGrpcClient(channel, Duration.ofSeconds(1));

        TagScanRemoteException unavailable = assertThrows(
                TagScanRemoteException.class,
                () -> client.getAllScans("unavailable-test")
        );

        assertEquals(503, unavailable.getStatusCode());
    }

    private void startServer(TagScanService tagScanService) throws Exception {
        String serverName = InProcessServerBuilder.generateName();
        server = InProcessServerBuilder.forName(serverName)
                .addService(new TagScanGrpcServerAdapter(tagScanService))
                .build()
                .start();
        channel = InProcessChannelBuilder.forName(serverName).build();
    }
}
