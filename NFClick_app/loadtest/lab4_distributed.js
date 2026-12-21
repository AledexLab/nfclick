import http from "k6/http";
import { check } from "k6";

const APP_URL = __ENV.APP_URL || "http://localhost:8080";
const VUS = Number(__ENV.VUS || 4);
const DURATION = __ENV.DURATION || "20s";
const RUN_ID = __ENV.RUN_ID || "manual";

export const options = {
  scenarios: {
    distributed_read: {
      executor: "constant-vus",
      vus: VUS,
      duration: DURATION,
    },
  },
  summaryTrendStats: ["avg", "med", "p(95)", "p(99)", "max"],
};

export default function () {
  const response = http.get(`${APP_URL}/api/scans`, {
    headers: {
      "X-Request-ID": `lab4-${RUN_ID}-${__VU}-${__ITER}`,
    },
  });
  check(response, {
    "gateway returns scan list": (result) => result.status === 200,
  });
}
