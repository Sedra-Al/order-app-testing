import { test, expect } from '@playwright/test';

const STUDENT_ID = '202310825';

test.describe('Orders API', () => {
  test('creates a valid order and returns 201 with id, status, and total', async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: {
        customerId: 'student-' + STUDENT_ID,
        quantity: 2,
        unitPrice: 25.0,
      },
    });

    expect(response.status()).toBe(201);
    const body = await response.json();
    expect(body.id).toBeTruthy();
    expect(body.customerId).toBe('student-' + STUDENT_ID);
    expect(body.total).toBe(50.0);
    expect(['PAID', 'FAILED']).toContain(body.status);
  });

  test('retrieves an existing order by id via GET /api/orders/{id}', async ({ request }) => {
    const createRes = await request.post('/api/orders', {
      data: {
        customerId: 'lookup-' + STUDENT_ID,
        quantity: 3,
        unitPrice: 10.0,
      },
    });
    expect(createRes.status()).toBe(201);
    const created = await createRes.json();

    const getRes = await request.get('/api/orders/' + created.id);
    expect(getRes.status()).toBe(200);
    const fetched = await getRes.json();
    expect(fetched.id).toBe(created.id);
    expect(fetched.total).toBe(30.0);
  });

  test('rejects invalid input (zero quantity or blank customer) with 400', async ({ request }) => {
    const zeroQtyRes = await request.post('/api/orders', {
      data: {
        customerId: 'invalid-' + STUDENT_ID,
        quantity: 0,
        unitPrice: 15.0,
      },
    });
    expect(zeroQtyRes.status()).toBe(400);

    const blankCustomerRes = await request.post('/api/orders', {
      data: {
        customerId: '',
        quantity: 2,
        unitPrice: 15.0,
      },
    });
    expect(blankCustomerRes.status()).toBe(400);
  });

  test('returns 404 when reading a non-existent order', async ({ request }) => {
    const response = await request.get('/api/orders/non-existent-order-id-999');
    expect(response.status()).toBe(404);
  });
});