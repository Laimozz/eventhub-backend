import http from 'k6/http';
import { check } from 'k6';
import { Counter } from 'k6/metrics';

/**
 * k6 Load & Concurrency Test: 1.000 người dùng cùng đặt 10 vé còn lại (chống bán vượt kho).
 *
 * Cách chạy:
 *   k6 run -e BASE_URL=http://localhost:8080 -e EVENT_ID=21 -e TICKET_TYPE_ID=1 load-test/booking-1000-users.js
 */
const created201 = new Counter('booking_created_201');
const conflict409 = new Counter('booking_conflict_409');
const unexpected = new Counter('booking_unexpected');

export const options = {
  scenarios: {
    flash_sale_1000_users: {
      executor: 'shared-iterations',
      vus: 100,          // 100 người dùng ảo bắn đồng thời
      iterations: 1000,  // Tổng đúng 1.000 lượt đặt vé
      maxDuration: '2m',
    },
  },
  thresholds: {
    booking_created_201: ['count==10'],     // Đúng 10 lượt mua được vé
    booking_conflict_409: ['count==990'],   // Đúng 990 lượt bị báo hết vé
    booking_unexpected: ['count==0'],       // Không lỗi 500 hay rớt mạng
  },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const EMAIL = __ENV.EMAIL || 'demo20.customer1@example.test';
const PASSWORD = __ENV.PASSWORD || 'EventHub@123';
const EVENT_ID = Number(__ENV.EVENT_ID || 21);
const TICKET_TYPE_ID = Number(__ENV.TICKET_TYPE_ID || 1);

export function setup() {
  const res = http.post(
    `${BASE_URL}/api/auth/login`,
    JSON.stringify({ email: EMAIL, password: PASSWORD }),
    { headers: { 'Content-Type': 'application/json', 'X-CSRF-Protection': '1' } }
  );
  check(res, { 'login 200': (r) => r.status === 200 });
  const token = res.cookies.access_token?.[0]?.value;
  if (!token) {
    throw new Error(`Không lấy được access_token cookie (status=${res.status})`);
  }
  return { token };
}

export default function (data) {
  const res = http.post(
    `${BASE_URL}/api/bookings`,
    JSON.stringify({
      eventId: EVENT_ID,
      items: [{ ticketTypeId: TICKET_TYPE_ID, quantity: 1 }],
    }),
    {
      headers: {
        'Content-Type': 'application/json',
        'X-CSRF-Protection': '1',
        Cookie: `access_token=${data.token}`,
      },
    }
  );

  if (res.status === 201) {
    created201.add(1);
  } else if (res.status === 409) {
    conflict409.add(1);
  } else {
    unexpected.add(1);
  }

  check(res, {
    'status is 201 or 409': (r) => r.status === 201 || r.status === 409,
  });
}

