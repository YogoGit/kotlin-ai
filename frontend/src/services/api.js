
// GET /api/expenses — fetches a list of expenses, optionally filtered by month and/or category
export async function getExpenses({ month, category } = {}) {
  const params = new URLSearchParams();
  if (month) params.set('month', month);
  if (category) params.set('category', category);
  const query = params.toString() ? `?${params.toString()}` : '';
  const res = await fetch(`/api/expenses${query}`);
  if (!res.ok) {
    throw new Error(`Failed to fetch expenses (${res.status})`);
  }
  return res.json();
}

// GET /api/expenses/:id — fetches full detail for a single expense by id
export async function getExpenseById(id) {
  const res = await fetch(`/api/expenses/${id}`);
  if (!res.ok) {
    if (res.status === 404) throw new Error('Expense not found');
    throw new Error(`Failed to fetch expense (${res.status})`);
  }
  return res.json();
}

// POST /api/expenses — creates a new expense, returns the created object
export async function createExpense(data) {
  const res = await fetch('/api/expenses', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });
  if (!res.ok) {
    const body = await res.json().catch(() => ({}));
    throw new Error(body.error || `Failed to create expense (${res.status})`);
  }
  return res.json();
}

// PUT /api/expenses/:id — updates an existing expense by id, returns the updated object
export async function updateExpense(id, data) {
  const res = await fetch(`/api/expenses/${id}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });
  if (!res.ok) {
    if (res.status === 404) throw new Error('Expense not found');
    const body = await res.json().catch(() => ({}));
    throw new Error(body.error || `Failed to update expense (${res.status})`);
  }
  return res.json();
}

// DELETE /api/expenses/:id — deletes an expense by id, returns nothing on success
export async function deleteExpense(id) {
  const res = await fetch(`/api/expenses/${id}`, { method: 'DELETE' });
  if (!res.ok) {
    if (res.status === 404) throw new Error('Expense not found');
    throw new Error(`Failed to delete expense (${res.status})`);
  }
}

// GET /api/categories — fetches the list of distinct category strings
export async function getCategories() {
  const res = await fetch('/api/categories');
  if (!res.ok) {
    throw new Error(`Failed to fetch categories (${res.status})`);
  }
  return res.json();
}

// GET /api/summary — fetches spending totals, optionally filtered by month
export async function getSummary({ month } = {}) {
  const params = new URLSearchParams();
  if (month) params.set('month', month);
  const query = params.toString() ? `?${params.toString()}` : '';
  const res = await fetch(`/api/summary${query}`);
  if (!res.ok) {
    throw new Error(`Failed to fetch summary (${res.status})`);
  }
  return res.json();
}
