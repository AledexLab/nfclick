import http from "k6/http";
import { check } from "k6";
import { Client, Stream } from "k6/net/grpc";
import { Trend } from "k6/metrics";

const PROTOCOL = __ENV.PROTOCOL || "rest";
const SERVICE_HTTP_URL = __ENV.SERVICE_HTTP_URL || "http://localhost:8081";
const APP_URL = __ENV.APP_URL || "http://localhost:8080";
const GRPC_ADDRESS = __ENV.GRPC_ADDRESS || "127.0.0.1:9090";
const VUS = parseInt(__ENV.VUS || "1", 10);
const ITERATIONS_PER_VU = parseInt(__ENV.ITERATIONS_PER_VU || "10", 10);
const RPC_METHOD = "nfclick.tagscan.v1.TagScanTransport/StreamScans";
const latency = new Trend("transport_latency_ms", true);
const payloadBytes = new Trend("transport_payload_bytes");
const rowsReceived = new Trend("transport_rows");
const firstCallLatency = new Trend("first_call_latency_ms", true);
const grpcClient = new Client();
let grpcConnected = false;

if (!["rest", "grpc", "rest-gateway", "grpc-gateway"].includes(PROTOCOL)) {
  throw new Error(`Unsupported PROTOCOL: ${PROTOCOL}`);
}
if (PROTOCOL === "grpc") {
  grpcClient.load(["../src/main/proto"], "tagscan.proto");
}

export const options = {
  scenarios: {
    protocol_comparison: {
      executor: "shared-iterations",
      vus: VUS,
      iterations: VUS * ITERATIONS_PER_VU,
      maxDuration: "15m",
    },
  },
  thresholds: {
    checks: ["rate==1"],
  },
  summaryTrendStats: ["avg", "med", "p(95)", "p(99)", "max"],
};

function getField(record, camelCase, snakeCase) {
  return record[camelCase] ?? record[snakeCase] ?? "";
}

function varintSize(value) {
  let number = Math.max(0, Math.trunc(Number(value)));
  let size = 1;
  while (number > 127) {
    number = Math.floor(number / 128);
    size++;
  }
  return size;
}

function stringFieldSize(fieldNumber, value) {
  const length = String(value).length;
  if (length === 0) return 0;
  return varintSize((fieldNumber << 3) | 2) + varintSize(length) + length;
}

function scanFrameSize(record) {
  const scanId = Number(getField(record, "scanId", "scan_id"));
  const scanIdSize = scanId === 0 ? 0 : varintSize(8) + varintSize(scanId);
  const messageSize =
    scanIdSize +
    stringFieldSize(2, getField(record, "tagUid", "tag_uid")) +
    stringFieldSize(3, getField(record, "deviceId", "device_id")) +
    stringFieldSize(4, getField(record, "scanDate", "scan_date"));
  return 5 + messageSize;
}

export default async function () {
  const firstCall = __ITER === 0;
  const started = Date.now();

  if (PROTOCOL === "rest" || PROTOCOL.endsWith("-gateway")) {
    const url = PROTOCOL === "rest" ? SERVICE_HTTP_URL : APP_URL;
    const response = http.get(`${url}/api/scans`, { timeout: "10s" });
    const elapsed = Date.now() - started;
    const valid = check(response, { "REST returns 200": (result) => result.status === 200 });
    if (!valid) return;

    let rows;
    try {
      rows = JSON.parse(response.body);
    } catch (error) {
      throw new Error(`REST response was not valid JSON: ${error}`);
    }
    latency.add(elapsed);
    payloadBytes.add(response.body.length);
    rowsReceived.add(rows.length);
    if (firstCall) firstCallLatency.add(elapsed);
    return;
  }

  if (!grpcConnected) {
    grpcClient.connect(GRPC_ADDRESS, { plaintext: true });
    grpcConnected = true;
  }

  let bytes = 0;
  let rows = 0;
  const stream = new Stream(grpcClient, RPC_METHOD, null);
  await new Promise((resolve, reject) => {
    stream.on("data", (record) => {
      rows++;
      bytes += scanFrameSize(record);
    });
    stream.on("error", reject);
    stream.on("end", resolve);
    stream.write({ requestId: `lab3-${__VU}-${__ITER}` });
    stream.end();
  });

  const elapsed = Date.now() - started;
  check({ rows }, { "gRPC stream returned records": (result) => result.rows > 0 });
  latency.add(elapsed);
  payloadBytes.add(bytes);
  rowsReceived.add(rows);
  if (firstCall) firstCallLatency.add(elapsed);
}
