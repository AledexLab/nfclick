import http from "k6/http";
import { check } from "k6";
import { Trend } from "k6/metrics";

const CALLS = parseInt(__ENV.CALLS || "1", 10);
const APP_URL = __ENV.APP_URL || "http://localhost:8080";
const SERVICE_URL = __ENV.SERVICE_URL || "http://localhost:8081";
const directBatch = new Trend("tagscan_direct_batch_ms", true);
const gatewayBatch = new Trend("tagscan_gateway_batch_ms", true);

export const options = {
  vus: 1,
  iterations: 100,
  summaryTrendStats: ["avg", "med", "p(95)", "p(99)", "max"],
};

export default function () {
  const requestId = `hops-${__VU}-${__ITER}`;

  let started = Date.now();
  for (let call = 0; call < CALLS; call++) {
    const response = http.get(`${SERVICE_URL}/api/scans`, {
      headers: { "X-Request-ID": `${requestId}-d-${call}` },
    });
    check(response, { "direct service returns 200": (r) => r.status === 200 });
  }
  directBatch.add(Date.now() - started, { calls: String(CALLS) });

  started = Date.now();
  for (let call = 0; call < CALLS; call++) {
    const response = http.get(`${APP_URL}/api/scans`, {
      headers: { "X-Request-ID": `${requestId}-g-${call}` },
    });
    check(response, { "gateway returns 200": (r) => r.status === 200 });
  }
  gatewayBatch.add(Date.now() - started, { calls: String(CALLS) });
}
