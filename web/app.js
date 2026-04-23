/**
 * app.js — Frontend Logic for NDBI Banking System
 * =================================================
 * Handles all API calls, tab navigation, and dynamic UI updates.
 */

const API_BASE = '/api/account';
let totalAccounts = 0;

// ──────────────────────────────────────────────
//  TAB NAVIGATION
// ──────────────────────────────────────────────
document.querySelectorAll('.nav-tab').forEach(tab => {
  tab.addEventListener('click', () => {
    // Remove active from all tabs and panels
    document.querySelectorAll('.nav-tab').forEach(t => t.classList.remove('active'));
    document.querySelectorAll('.panel').forEach(p => p.classList.remove('active'));

    // Activate clicked tab and corresponding panel
    tab.classList.add('active');
    const panelId = 'panel-' + tab.dataset.tab;
    document.getElementById(panelId).classList.add('active');
  });
});

// ──────────────────────────────────────────────
//  ACCOUNT TYPE SELECTOR
// ──────────────────────────────────────────────
function selectAccountType(type) {
  document.querySelectorAll('.account-type-option').forEach(opt => opt.classList.remove('selected'));
  document.querySelector(`[data-type="${type}"]`).classList.add('selected');
  document.getElementById('accountType').value = type;

  // Update min deposit placeholder
  const minDeposit = type === 'savings' ? '1,000' : '5,000';
  document.getElementById('initialDeposit').placeholder = `Minimum ₹${minDeposit}`;
}

// ──────────────────────────────────────────────
//  API HELPER
// ──────────────────────────────────────────────
async function apiCall(endpoint, method = 'GET', body = null) {
  const options = {
    method,
    headers: { 'Content-Type': 'application/json' }
  };

  if (body) {
    options.body = JSON.stringify(body);
  }

  const res = await fetch(API_BASE + endpoint, options);
  return await res.json();
}

// ──────────────────────────────────────────────
//  SHOW RESULT
// ──────────────────────────────────────────────
function showResult(elementId, success, title, detail) {
  const box = document.getElementById(elementId);
  box.className = `result-box show ${success ? 'success' : 'error'}`;
  box.innerHTML = `
    <div class="result-icon">${success ? '✅' : '❌'}</div>
    <div class="result-title">${title}</div>
    <div class="result-detail">${detail}</div>
  `;
}

function showAccountCreated(data) {
  const box = document.getElementById('createResult');
  box.className = 'result-box show success';
  box.innerHTML = `
    <div class="account-created-card">
      <div class="success-icon">🎉</div>
      <div class="result-title">Account Created Successfully!</div>
      <div class="acc-number">${data.accountNumber}</div>
      <div class="acc-detail">
        <strong>${data.fullName}</strong> &bull; ${data.accountType} Account &bull; Balance: ₹${parseFloat(data.balance).toFixed(2)}
      </div>
      <div class="acc-detail" style="margin-top: 8px; color: var(--accent-amber);">
        ⚠️ Save your Account Number for future transactions!
      </div>
    </div>
  `;
}

function updateAccountCount() {
  totalAccounts++;
  document.getElementById('accountCountBadge').textContent = `Accounts: ${totalAccounts}`;
}

// ──────────────────────────────────────────────
//  1. CREATE ACCOUNT
// ──────────────────────────────────────────────
async function handleCreate(event) {
  event.preventDefault();
  const btn = document.getElementById('createBtn');
  btn.disabled = true;
  btn.innerHTML = '<span class="spinner"></span> Creating...';

  try {
    const data = await apiCall('/create', 'POST', {
      accountType: document.getElementById('accountType').value,
      fullName: document.getElementById('fullName').value,
      phone: document.getElementById('phone').value,
      email: document.getElementById('email').value,
      address: document.getElementById('address').value,
      initialDeposit: document.getElementById('initialDeposit').value
    });

    if (data.success) {
      showAccountCreated(data);
      updateAccountCount();
      document.getElementById('createForm').reset();
      selectAccountType('savings');
    } else {
      showResult('createResult', false, 'Account Creation Failed', data.error);
    }
  } catch (e) {
    showResult('createResult', false, 'Connection Error', 'Could not connect to server.');
  }

  btn.disabled = false;
  btn.innerHTML = '🚀 Create Account';
  return false;
}

// ──────────────────────────────────────────────
//  2. DEPOSIT
// ──────────────────────────────────────────────
async function handleDeposit(event) {
  event.preventDefault();
  const btn = document.getElementById('depositBtn');
  btn.disabled = true;
  btn.innerHTML = '<span class="spinner"></span> Processing...';

  try {
    const data = await apiCall('/deposit', 'POST', {
      accountNumber: document.getElementById('depositAccNo').value.trim(),
      amount: document.getElementById('depositAmount').value
    });

    if (data.success) {
      showResult('depositResult', true, data.message,
        `Account: ${data.accountNumber} &bull; New Balance: ₹${parseFloat(data.newBalance).toFixed(2)}`);
      document.getElementById('depositForm').reset();
    } else {
      showResult('depositResult', false, 'Deposit Failed', data.error);
    }
  } catch (e) {
    showResult('depositResult', false, 'Connection Error', 'Could not connect to server.');
  }

  btn.disabled = false;
  btn.innerHTML = '💰 Deposit Funds';
  return false;
}

// ──────────────────────────────────────────────
//  3. WITHDRAW
// ──────────────────────────────────────────────
async function handleWithdraw(event) {
  event.preventDefault();
  const btn = document.getElementById('withdrawBtn');
  btn.disabled = true;
  btn.innerHTML = '<span class="spinner"></span> Processing...';

  try {
    const data = await apiCall('/withdraw', 'POST', {
      accountNumber: document.getElementById('withdrawAccNo').value.trim(),
      amount: document.getElementById('withdrawAmount').value
    });

    if (data.success) {
      showResult('withdrawResult', true, data.message,
        `Account: ${data.accountNumber} &bull; Remaining Balance: ₹${parseFloat(data.newBalance).toFixed(2)}`);
      document.getElementById('withdrawForm').reset();
    } else {
      showResult('withdrawResult', false, 'Withdrawal Failed', data.error);
    }
  } catch (e) {
    showResult('withdrawResult', false, 'Connection Error', 'Could not connect to server.');
  }

  btn.disabled = false;
  btn.innerHTML = '💸 Withdraw Funds';
  return false;
}

// ──────────────────────────────────────────────
//  4. CHECK BALANCE
// ──────────────────────────────────────────────
async function handleBalance() {
  const accNo = document.getElementById('balanceAccNo').value.trim();
  if (!accNo) { alert('Please enter an account number.'); return; }

  const btn = document.getElementById('balanceBtn');
  btn.disabled = true;
  btn.innerHTML = '<span class="spinner"></span>';

  try {
    const data = await apiCall(`/balance?accNo=${encodeURIComponent(accNo)}`);

    if (data.success) {
      document.getElementById('balanceDisplay').innerHTML = `
        <div class="balance-display">
          <div class="balance-label">Current Balance</div>
          <div class="balance-amount">₹${parseFloat(data.balance).toLocaleString('en-IN', {minimumFractionDigits: 2, maximumFractionDigits: 2})}</div>
          <div class="balance-meta">
            <div class="balance-meta-item">
              <div class="meta-label">Account</div>
              <div class="meta-value">${data.accountNumber}</div>
            </div>
            <div class="balance-meta-item">
              <div class="meta-label">Holder</div>
              <div class="meta-value">${data.fullName}</div>
            </div>
            <div class="balance-meta-item">
              <div class="meta-label">Type</div>
              <div class="meta-value">${data.accountType}</div>
            </div>
            <div class="balance-meta-item">
              <div class="meta-label">Min Balance</div>
              <div class="meta-value">₹${parseFloat(data.minimumBalance).toFixed(0)}</div>
            </div>
          </div>
        </div>
      `;
    } else {
      document.getElementById('balanceDisplay').innerHTML = `
        <div class="empty-state">
          <div class="empty-icon">❌</div>
          <p>${data.error}</p>
        </div>
      `;
    }
  } catch (e) {
    document.getElementById('balanceDisplay').innerHTML = `
      <div class="empty-state"><div class="empty-icon">🔌</div><p>Connection error</p></div>
    `;
  }

  btn.disabled = false;
  btn.textContent = 'Check';
}

// ──────────────────────────────────────────────
//  5. STATEMENT
// ──────────────────────────────────────────────
async function handleStatement() {
  const accNo = document.getElementById('statementAccNo').value.trim();
  if (!accNo) { alert('Please enter an account number.'); return; }

  const btn = document.getElementById('statementBtn');
  btn.disabled = true;
  btn.innerHTML = '<span class="spinner"></span>';

  try {
    const data = await apiCall(`/statement?accNo=${encodeURIComponent(accNo)}`);

    if (data.success) {
      let html = `
        <div style="margin-bottom: 1rem; display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 8px;">
          <div>
            <strong>${data.fullName}</strong>
            <span style="color: var(--text-muted);"> &bull; ${data.accountNumber} &bull; ${data.accountType}</span>
          </div>
          <div style="font-weight: 700; font-size: 1.1rem;">
            Balance: ₹${parseFloat(data.balance).toFixed(2)}
          </div>
        </div>
      `;

      if (data.transactions && data.transactions.length > 0) {
        html += `
          <div class="txn-table-wrapper">
            <table class="txn-table">
              <thead>
                <tr>
                  <th>#</th>
                  <th>Date & Time</th>
                  <th>Type</th>
                  <th>Amount (₹)</th>
                  <th>Balance (₹)</th>
                  <th>Description</th>
                </tr>
              </thead>
              <tbody>
        `;

        data.transactions.forEach((txn, idx) => {
          const typeClass = txn.type.toLowerCase();
          html += `
            <tr>
              <td>${idx + 1}</td>
              <td>${txn.date}</td>
              <td><span class="txn-type ${typeClass}">${txn.type === 'DEPOSIT' ? '↗' : txn.type === 'INTEREST' ? '★' : '↙'} ${txn.type}</span></td>
              <td style="font-weight: 600; color: ${txn.type === 'WITHDRAWAL' ? 'var(--accent-rose)' : 'var(--accent-emerald)'}">
                ${txn.type === 'WITHDRAWAL' ? '-' : '+'}₹${parseFloat(txn.amount).toFixed(2)}
              </td>
              <td>₹${parseFloat(txn.balanceAfter).toFixed(2)}</td>
              <td style="color: var(--text-secondary);">${txn.description}</td>
            </tr>
          `;
        });

        html += '</tbody></table></div>';
      } else {
        html += `<div class="empty-state"><div class="empty-icon">📭</div><p>No transactions found.</p></div>`;
      }

      document.getElementById('statementDisplay').innerHTML = html;
    } else {
      document.getElementById('statementDisplay').innerHTML = `
        <div class="empty-state"><div class="empty-icon">❌</div><p>${data.error}</p></div>
      `;
    }
  } catch (e) {
    document.getElementById('statementDisplay').innerHTML = `
      <div class="empty-state"><div class="empty-icon">🔌</div><p>Connection error</p></div>
    `;
  }

  btn.disabled = false;
  btn.textContent = 'View Statement';
}

// ──────────────────────────────────────────────
//  6. INTEREST
// ──────────────────────────────────────────────
async function handleInterest(event) {
  event.preventDefault();
  const btn = document.getElementById('interestBtn');
  btn.disabled = true;
  btn.innerHTML = '<span class="spinner"></span> Calculating...';

  try {
    const data = await apiCall('/interest', 'POST', {
      accountNumber: document.getElementById('interestAccNo').value.trim()
    });

    if (data.success) {
      showResult('interestResult', true, data.message,
        `Interest Rate: ${data.interestRate}% p.a. &bull; Interest: ₹${parseFloat(data.interestAmount).toFixed(2)} &bull; New Balance: ₹${parseFloat(data.newBalance).toFixed(2)}`);
    } else {
      showResult('interestResult', false, 'Interest Calculation Failed', data.error);
    }
  } catch (e) {
    showResult('interestResult', false, 'Connection Error', 'Could not connect to server.');
  }

  btn.disabled = false;
  btn.innerHTML = '📈 Calculate & Credit Interest';
  return false;
}

// ──────────────────────────────────────────────
//  7. ACCOUNT INFO
// ──────────────────────────────────────────────
async function handleInfo() {
  const accNo = document.getElementById('infoAccNo').value.trim();
  if (!accNo) { alert('Please enter an account number.'); return; }

  const btn = document.getElementById('infoBtn');
  btn.disabled = true;
  btn.innerHTML = '<span class="spinner"></span>';

  try {
    const data = await apiCall(`/info?accNo=${encodeURIComponent(accNo)}`);

    if (data.success) {
      let extras = '';
      if (data.interestRate) extras += `
        <div class="info-item">
          <div class="info-label">Interest Rate</div>
          <div class="info-value">${data.interestRate}% per annum</div>
        </div>`;
      if (data.overdraftLimit) extras += `
        <div class="info-item">
          <div class="info-label">Overdraft Limit</div>
          <div class="info-value">₹${parseFloat(data.overdraftLimit).toFixed(0)}</div>
        </div>`;

      document.getElementById('infoDisplay').innerHTML = `
        <div class="info-grid">
          <div class="info-item">
            <div class="info-label">Account Number</div>
            <div class="info-value">${data.accountNumber}</div>
          </div>
          <div class="info-item">
            <div class="info-label">Account Type</div>
            <div class="info-value">${data.accountType}</div>
          </div>
          <div class="info-item">
            <div class="info-label">Full Name</div>
            <div class="info-value">${data.fullName}</div>
          </div>
          <div class="info-item">
            <div class="info-label">Phone</div>
            <div class="info-value">${data.phone}</div>
          </div>
          <div class="info-item">
            <div class="info-label">Email</div>
            <div class="info-value">${data.email}</div>
          </div>
          <div class="info-item">
            <div class="info-label">Address</div>
            <div class="info-value">${data.address}</div>
          </div>
          <div class="info-item">
            <div class="info-label">Balance</div>
            <div class="info-value" style="color: var(--accent-emerald); font-size: 1.2rem;">₹${parseFloat(data.balance).toFixed(2)}</div>
          </div>
          <div class="info-item">
            <div class="info-label">Minimum Balance</div>
            <div class="info-value">₹${parseFloat(data.minimumBalance).toFixed(0)}</div>
          </div>
          ${extras}
          <div class="info-item" style="grid-column: 1 / -1;">
            <div class="info-label">Account Rules</div>
            <div class="info-value">${data.rules}</div>
          </div>
        </div>
      `;
    } else {
      document.getElementById('infoDisplay').innerHTML = `
        <div class="empty-state"><div class="empty-icon">❌</div><p>${data.error}</p></div>
      `;
    }
  } catch (e) {
    document.getElementById('infoDisplay').innerHTML = `
      <div class="empty-state"><div class="empty-icon">🔌</div><p>Connection error</p></div>
    `;
  }

  btn.disabled = false;
  btn.textContent = 'View Info';
}
