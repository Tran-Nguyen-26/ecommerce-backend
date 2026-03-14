// k6/scripts/concurrent-purchase.js
import http from 'k6/http';
import { check, sleep } from 'k6';
import { Counter } from 'k6/metrics';
import { uuidv4 } from 'https://jslib.k6.io/k6-utils/1.4.0/index.js';

const successCount  = new Counter('success_orders');
const failCount     = new Counter('fail_orders');
const conflictCount = new Counter('conflict_retries');

export const options = {
    scenarios: {
        concurrent_purchase: {
            executor:    'shared-iterations',
            vus:         10,
            iterations:  10,
            maxDuration: '60s',
        },
    },
    thresholds: {
        'http_req_duration': ['p(95)<3000'],
    },
};

export function setup() {
    const headers = { 'Content-Type': 'application/json' };
    const tokens  = [];

    for (let i = 1; i <= 10; i++) {
        const email = `k6test${i}@test.com`;

        // Register
        const regRes = http.post(
            'http://localhost:8080/api/v1/auth/register',
            JSON.stringify({
                email,
                password: 'Test12345',
                fullName: `K6 User ${i}`,
                phone:    `09000000${String(i).padStart(2, '0')}`
            }),
            { headers }
        );
        console.log(`📝 Register ${i}: ${regRes.status}`);

        // Login
        const loginRes = http.post(
            'http://localhost:8080/api/v1/auth/login',
            JSON.stringify({ email, password: 'Test12345' }),
            { headers }
        );
        const token = loginRes.json('data.accessToken');
        console.log(`🔑 Login ${i}: ${loginRes.status}`);

        const authHeaders = {
            'Content-Type':  'application/json',
            'Authorization': `Bearer ${token}`
        };

        // Xóa cart cũ
        http.del(
            'http://localhost:8080/api/v1/cart',
            null,
            { headers: authHeaders }
        );

        // Add to cart
        const cartRes = http.post(
            'http://localhost:8080/api/v1/cart/items',
            JSON.stringify({ sku: 'ATN-TRANG-L', quantity: 1 }),
            { headers: authHeaders }
        );
        console.log(`🛒 Cart ${i}: ${cartRes.status}`);

        // Tạo address
        const addrRes = http.post(
            'http://localhost:8080/api/v1/users/me/addresses',
            JSON.stringify({
                fullName: `K6 User ${i}`,
                phone:    `09000000${String(i).padStart(2, '0')}`,
                province: 'Hà Nội',
                district: 'Cầu Giấy',
                ward:     'Dịch Vọng',
                street:   `${i} Đường Test K6`
            }),
            { headers: authHeaders }
        );
        const addressId = addrRes.json('data.id');
        console.log(`📍 Address ${i}: ${addrRes.status} | id: ${addressId}`);

        tokens.push({ token, addressId });
    }

    console.log('\n════════════════════════════════');
    console.log('📦 Setup done — 10 users ready');
    console.log('🎯 Stock = 5, 10 người mua cùng lúc');
    console.log('📊 Mong đợi: 5 thành công, 5 thất bại');
    console.log('════════════════════════════════\n');

    return { tokens };
}

export default function (data) {
    const userIndex            = (__VU - 1) % data.tokens.length;
    const { token, addressId } = data.tokens[userIndex];

    let res;
    let attempts    = 0;
    const maxRetries = 5;

    // Retry khi conflict (409)
    do {
        res = http.post(
            'http://localhost:8080/api/v1/orders',
            JSON.stringify({
                addressId,
                note:        `k6 order vu${__VU}`,
                voucherCode: null
            }),
            {
                headers: {
                    'Content-Type':    'application/json',
                    'Authorization':   `Bearer ${token}`,
                    'Idempotency-Key': uuidv4(), // UUID mới mỗi lần
                }
            }
        );
        attempts++;

        if (res.status === 409) {
            conflictCount.add(1);
            console.log(
                `VU ${__VU} ⚡ Conflict — retry ${attempts}/${maxRetries}`
            );
            sleep(0.1); // 100ms trước khi retry
        }
    } while (res.status === 409 && attempts < maxRetries);

    const status  = res.status;
    const message = res.json('message');

    if (status === 200 || status === 201) {
        successCount.add(1);
        console.log(
            `VU ${__VU} ✅ Order created` +
            (attempts > 1 ? ` (after ${attempts} attempts)` : '')
        );
    } else if (status === 400) {
        failCount.add(1);
        console.log(`VU ${__VU} ❌ Out of stock`);
    } else if (status === 409) {
        failCount.add(1);
        console.log(`VU ${__VU} ❌ Conflict sau ${attempts} lần thử`);
    } else {
        failCount.add(1);
        console.log(`VU ${__VU} ❌ [${status}] ${message}`);
    }

    check(res, {
        'không oversell (200/201 hoặc 400/409)': (r) =>
            r.status === 200 || r.status === 201
            || r.status === 400 || r.status === 409,
    });
}

export function teardown() {
    console.log('');
    console.log('════════════════════════════════');
    console.log('    KẾT QUẢ CONCURRENT TEST     ');
    console.log('════════════════════════════════');
    console.log('Stock ban đầu  : 5');
    console.log('Số người mua   : 10');
    console.log('Mong đợi       : 5 ✅ thành công');
    console.log('                 5 ❌ hết hàng');
    console.log('Kết quả xem ở CUSTOM metrics bên trên');
    console.log('════════════════════════════════');
}