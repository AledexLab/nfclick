import http from "k6/http";
import { check } from "k6";

// SCENARIO = S1 (100% чтение) | S2 (100% запись) | S3 (80/20)
// RPS, DURATION, WARMUP, N (число меток в БД) задаются через -e
const SCENARIO = __ENV.SCENARIO || "S1";
const RPS = parseInt(__ENV.RPS || "100");
const DURATION = __ENV.DURATION || "60s";
const WARMUP = __ENV.WARMUP || "20s";
const N = parseInt(__ENV.N || "1000000");
const BASE = __ENV.BASE_URL || "http://localhost:8080";

function scenario(startTime, duration, tag) {
  return {
    executor: "constant-arrival-rate",
    rate: RPS,
    timeUnit: "1s",
    duration,
    startTime,
    preAllocatedVUs: Math.max(20, RPS),
    maxVUs: Math.max(200, RPS * 4),
    tags: { phase: tag },
    exec: "run",
  };
}

export const options = {
  scenarios: {
    warmup: scenario("0s", WARMUP, "warmup"),
    measure: scenario(WARMUP, DURATION, "measure"),
  },
  summaryTrendStats: ["avg", "med", "p(95)", "p(99)", "max"],
  thresholds: {
    "http_req_duration{phase:measure}": ["p(95)>=0"],
    "http_req_failed{phase:measure}": ["rate>=0"],
    "http_reqs{phase:measure}": ["count>=0"],
  },

};


function uid() {
  const i = 1 + Math.floor(Math.random() * N);
  return "T" + String(i).padStart(8, "0");
}

function read() {
  const r = http.get(`${BASE}/api/balances/${uid()}`);
  check(r, { "read 200": (x) => x.status === 200 });
}

function write() {
  const r = http.post(
    `${BASE}/api/operations`,
    JSON.stringify({ tag_uid: uid(), operation_type: "ADD", operation_count: 1 }),
    { headers: { "Content-Type": "application/json" } }
  );
  check(r, { "write 201": (x) => x.status === 201 });
}

export function run() {
  if (SCENARIO === "S1") read();
  else if (SCENARIO === "S2") write();
  else Math.random() < 0.8 ? read() : write();
}
