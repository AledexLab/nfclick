import http from "k6/http";
import { check } from "k6";

const SCENARIO = __ENV.SCENARIO || "registration";
const RPS = parseInt(__ENV.RPS || "20");
const WARMUP = __ENV.WARMUP || "5s";
const DURATION = __ENV.DURATION || "15s";
const BASE = __ENV.BASE_URL || "http://localhost:8080";

function stage(startTime, duration, tag) {
  return {
    executor: "constant-arrival-rate",
    rate: RPS,
    timeUnit: "1s",
    duration,
    startTime,
    preAllocatedVUs: Math.max(20, RPS),
    maxVUs: Math.max(100, RPS * 4),
    tags: { phase: tag },
    exec: "run",
  };
}

export const options = {
  scenarios: {
    warmup: stage("0s", WARMUP, "warmup"),
    measure: stage(WARMUP, DURATION, "measure"),
  },
  summaryTrendStats: ["avg", "med", "p(95)", "p(99)", "max"],
};

function headers() {
  return { headers: { "Content-Type": "application/json" } };
}

export function run() {
  let response;
  if (SCENARIO === "registration") {
    const uid = `lab5-load-${__VU}-${__ITER}`;
    response = http.post(
      `${BASE}/api/reg-tags`,
      JSON.stringify({
        tag_uid: uid,
        user_email: `${uid}@example.com`,
        user_phone: `+7999${String(__VU).padStart(4, "0")}${String(__ITER).padStart(4, "0")}`,
      }),
      headers()
    );
    check(response, { "registration 201": (r) => r.status === 201 });
  } else if (SCENARIO === "operation") {
    response = http.post(
      `${BASE}/api/operations`,
      JSON.stringify({
        tag_uid: "T00000001",
        operation_type: "ADD",
        operation_count: 1,
      }),
      headers()
    );
    check(response, { "operation 201": (r) => r.status === 201 });
  } else if (SCENARIO === "scan") {
    response = http.post(
      `${BASE}/api/scans`,
      JSON.stringify({ tag_uid: "T00000001", device_id: "lab5-load" }),
      {
        headers: {
          "Content-Type": "application/json",
          "Idempotency-Key": `lab5-load-${__VU}-${__ITER}`,
        },
      }
    );
    check(response, { "scan 201": (r) => r.status === 201 });
  } else {
    throw new Error(`Unknown SCENARIO: ${SCENARIO}`);
  }
}
