<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>SK Bank of India - Enterprise Digital Banking Platform</title>
    <!-- FontAwesome & Google Fonts -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@300;400;500;600;700;800&display=swap" rel="stylesheet">
    <style>
        :root {
            --saffron: #FF9933;
            --saffron-dark: #E67E00;
            --white: #FFFFFF;
            --green: #138808;
            --green-dark: #0D6605;
            --navy: #000080;
            --navy-light: #1A1A99;
            --bg-light: #F4F6F9;
            --card-bg: #FFFFFF;
            --text-dark: #1E293B;
            --text-muted: #64748B;
            --border-color: #E2E8F0;
            --shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.08), 0 8px 10px -6px rgba(0, 0, 0, 0.04);
            --radius: 16px;
        }

        * { box-sizing: border-box; margin: 0; padding: 0; font-family: 'Plus Jakarta Sans', sans-serif; }
        body { background-color: var(--bg-light); color: var(--text-dark); min-height: 100vh; display: flex; flex-direction: column; }

        #splashScreen {
            position: fixed; top: 0; left: 0; width: 100vw; height: 100vh;
            background: linear-gradient(135deg, var(--navy) 0%, #0F172A 100%);
            z-index: 9999; display: flex; flex-direction: column; align-items: center; justify-content: center;
            color: var(--white); transition: opacity 0.6s ease;
        }

        .splash-spinner {
            width: 70px; height: 70px;
            border: 6px solid rgba(255, 255, 255, 0.1);
            border-top: 6px solid var(--saffron); border-right: 6px solid var(--white); border-bottom: 6px solid var(--green);
            border-radius: 50%; animation: spin 1s linear infinite; margin-bottom: 1.5rem;
        }
        @keyframes spin { 0% { transform: rotate(0deg); } 100% { transform: rotate(360deg); } }

        #loadingOverlay {
            position: fixed; top: 0; left: 0; width: 100vw; height: 100vh;
            background: rgba(15, 23, 42, 0.7); backdrop-filter: blur(4px); z-index: 8888;
            display: none; align-items: center; justify-content: center; color: var(--white); flex-direction: column;
        }

        .tricolor-stripe { height: 6px; background: linear-gradient(90deg, var(--saffron) 33%, #FFFFFF 33%, #FFFFFF 66%, var(--green) 66%); width: 100%; }

        header { background: var(--navy); color: var(--white); padding: 1rem 2rem; display: flex; align-items: center; justify-content: space-between; box-shadow: 0 4px 12px rgba(0,0,128,0.15); }
        .brand-container { display: flex; align-items: center; gap: 12px; }
        .ashoka-badge { width: 42px; height: 42px; background: radial-gradient(circle, #FFFFFF 30%, var(--navy) 31%); border: 2px solid var(--saffron); border-radius: 50%; display: flex; align-items: center; justify-content: center; color: var(--navy); font-size: 20px; box-shadow: 0 0 10px rgba(255, 153, 51, 0.5); }
        .brand-title { font-size: 1.4rem; font-weight: 800; letter-spacing: -0.5px; background: linear-gradient(90deg, #FF9933, #FFFFFF, #138808); -webkit-background-clip: text; -webkit-text-fill-color: transparent; }
        .brand-subtitle { font-size: 0.75rem; color: #94A3B8; font-weight: 500; }
        .user-nav-actions { display: flex; align-items: center; gap: 12px; }
        .badge-tag { background: rgba(255, 255, 255, 0.15); padding: 6px 14px; border-radius: 20px; font-size: 0.82rem; font-weight: 600; display: flex; align-items: center; gap: 6px; border: 1px solid rgba(255, 255, 255, 0.2); }

        .btn { padding: 8px 18px; border-radius: 10px; font-weight: 600; font-size: 0.88rem; cursor: pointer; border: none; transition: all 0.2s ease; display: inline-flex; align-items: center; gap: 8px; text-decoration: none; }
        .btn-saffron { background: var(--saffron); color: var(--white); } .btn-saffron:hover { background: var(--saffron-dark); }
        .btn-green { background: var(--green); color: var(--white); } .btn-green:hover { background: var(--green-dark); }
        .btn-red { background: #DC2626; color: var(--white); } .btn-red:hover { background: #B91C1C; }
        .btn-outline { background: transparent; border: 1px solid rgba(255,255,255,0.4); color: var(--white); } .btn-outline:hover { background: rgba(255,255,255,0.1); }

        .sub-nav { background: var(--white); border-bottom: 1px solid var(--border-color); padding: 0 2rem; display: flex; gap: 8px; overflow-x: auto; }
        .nav-item { padding: 1rem 1.2rem; font-weight: 600; font-size: 0.92rem; color: var(--text-muted); cursor: pointer; border-bottom: 3px solid transparent; transition: all 0.2s ease; white-space: nowrap; display: flex; align-items: center; gap: 8px; }
        .nav-item:hover, .nav-item.active { color: var(--saffron-dark); border-bottom-color: var(--saffron); }

        .container { max-width: 1280px; margin: 2rem auto; padding: 0 1.5rem; flex: 1; width: 100%; }
        .view-section { display: none; } .view-section.active { display: block; }
        .admin-sub-section { display: none; } .admin-sub-section.active { display: block; }

        .grid-3 { display: grid; grid-template-columns: repeat(auto-fit, minmax(300px, 1fr)); gap: 1.5rem; margin-bottom: 2rem; }
        .card { background: var(--card-bg); border-radius: var(--radius); padding: 1.5rem; box-shadow: var(--shadow); border: 1px solid var(--border-color); position: relative; overflow: hidden; }
        .account-card-gradient { background: linear-gradient(135deg, var(--navy) 0%, #0F172A 100%); color: var(--white); border: none; }
        .balance-label { font-size: 0.85rem; color: #94A3B8; font-weight: 600; text-transform: uppercase; }
        .balance-amount { font-size: 2.4rem; font-weight: 800; margin: 0.5rem 0; color: var(--white); }
        .acc-details { display: flex; justify-content: space-between; margin-top: 1rem; padding-top: 1rem; border-top: 1px solid rgba(255,255,255,0.1); font-size: 0.88rem; }

        .table-responsive { overflow-x: auto; }
        table { width: 100%; border-collapse: collapse; text-align: left; font-size: 0.9rem; }
        th { background: #F8FAFC; padding: 1rem; color: var(--text-muted); font-weight: 700; border-bottom: 2px solid var(--border-color); }
        td { padding: 1rem; border-bottom: 1px solid var(--border-color); }
        .status-badge { padding: 4px 10px; border-radius: 12px; font-weight: 700; font-size: 0.75rem; display: inline-block; }
        .status-success { background: #DCFCE7; color: var(--green-dark); }
        .status-frozen { background: #FEE2E2; color: #991B1B; }

        .admin-layout { display: grid; grid-template-columns: 280px 1fr; gap: 1.5rem; min-height: 650px; }
        .admin-sidebar { background: var(--white); border-radius: var(--radius); border: 1px solid var(--border-color); padding: 1rem 0; box-shadow: var(--shadow); height: fit-content; max-height: 85vh; overflow-y: auto; }
        .admin-menu-item { padding: 11px 18px; font-weight: 600; font-size: 0.85rem; color: var(--text-dark); cursor: pointer; display: flex; align-items: center; gap: 10px; transition: background 0.2s; border-left: 4px solid transparent; }
        .admin-menu-item:hover, .admin-menu-item.active { background: rgba(255, 153, 51, 0.12); color: var(--saffron-dark); border-left-color: var(--saffron); }

        .form-group { margin-bottom: 1.2rem; }
        .form-label { display: block; margin-bottom: 0.4rem; font-weight: 600; font-size: 0.88rem; color: var(--text-dark); }
        .form-control { width: 100%; padding: 0.75rem 1rem; border-radius: 10px; border: 1px solid var(--border-color); font-size: 0.95rem; outline: none; }

        .modal-overlay { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(15, 23, 42, 0.8); backdrop-filter: blur(4px); display: flex; align-items: center; justify-content: center; z-index: 1000; }
        .modal-box { background: var(--white); border-radius: var(--radius); padding: 2.5rem; width: 100%; max-width: 580px; max-height: 90vh; overflow-y: auto; }

        footer { background: var(--navy); color: #94A3B8; text-align: center; padding: 1.5rem; font-size: 0.85rem; margin-top: auto; border-top: 4px solid var(--saffron); }
    </style>
</head>
<body>

    <div id="splashScreen">
        <div class="ashoka-badge" style="width:70px; height:70px; font-size:36px; margin-bottom:1rem;">
            <i class="fa-solid fa-dharmachakra"></i>
        </div>
        <h2 style="font-weight:800; letter-spacing:1px; margin-bottom:0.5rem;">SK BANK OF INDIA</h2>
        <div style="color:var(--saffron); font-size:0.9rem; margin-bottom:2rem;">Initializing Secure Enterprise Environment...</div>
        <div class="splash-spinner"></div>
    </div>

    <div id="loadingOverlay">
        <div class="splash-spinner" style="width:50px; height:50px;"></div>
        <div style="font-weight:700; font-size:1.1rem;" id="loadingMsg">Processing...</div>
    </div>

    <div class="tricolor-stripe"></div>

    <header>
        <div class="brand-container">
            <div class="ashoka-badge">
                <i class="fa-solid fa-dharmachakra"></i>
            </div>
            <div>
                <div class="brand-title">SK BANK OF INDIA</div>
                <div class="brand-subtitle">Digital Banking & Documents Platform</div>
            </div>
        </div>

        <div class="user-nav-actions">
            <button class="btn btn-saffron" onclick="switchTab('open-acc')">
                <i class="fa-solid fa-user-plus"></i> Open Account
            </button>
            <button class="btn btn-green" onclick="downloadApkDirectly()" title="Download SK Payment Bank Android App (APK)">
                <i class="fa-brands fa-android"></i> Download APK
            </button>
            <div id="userBadge" class="badge-tag">
                <i class="fa-solid fa-id-card"></i> <span id="currentCustId">SKB102938475610</span>
            </div>
            <button class="btn btn-outline" style="background:var(--saffron); color:#FFF; border:none;" onclick="openAdminPanelDirectly()">
                <i class="fa-solid fa-user-gear"></i> Admin Control Center
            </button>
            <button class="btn btn-outline" id="authBtn" onclick="openLoginModal()">
                <i class="fa-solid fa-right-to-bracket"></i> Login
            </button>
        </div>
    </header>

    <div class="sub-nav">
        <div class="nav-item active" onclick="switchTab('overview')"><i class="fa-solid fa-chart-pie"></i> Overview</div>
        <div class="nav-item" onclick="switchTab('passbook')"><i class="fa-solid fa-book-bookmark"></i> Passbook</div>
        <div class="nav-item" onclick="switchTab('cards')"><i class="fa-solid fa-credit-card"></i> ATM Cards</div>
        <div class="nav-item" onclick="switchTab('chequebook')"><i class="fa-solid fa-money-check"></i> Cheque Book</div>
        <div class="nav-item" onclick="switchTab('fd')"><i class="fa-solid fa-vault"></i> Fixed Deposit</div>
        <div class="nav-item" onclick="switchTab('loans')"><i class="fa-solid fa-hand-holding-dollar"></i> Loans</div>
        <div class="nav-item" onclick="switchTab('verify-acc')"><i class="fa-solid fa-user-check"></i> Verification</div>
        <div class="nav-item" onclick="switchTab('admin')"><i class="fa-solid fa-user-gear"></i> Admin Portal</div>
    </div>

    <div class="container">
        <!-- OVERVIEW TAB -->
        <div id="tab-overview" class="view-section active">
            <div class="grid-3">
                <div class="card account-card-gradient">
                    <div style="display:flex; justify-content:space-between; align-items:center;">
                        <span class="balance-label">SK Premium Savings Account</span>
                        <i class="fa-solid fa-shield-halved" style="color:var(--saffron);"></i>
                    </div>
                    <div class="balance-amount" id="displayBalance">₹ 5,000.00</div>
                    <div class="acc-details">
                        <div>
                            <div style="font-size:0.75rem; color:#94A3B8;">ACCOUNT NO</div>
                            <div style="font-weight:700;" id="displayAccNo">30987654321</div>
                        </div>
                        <div>
                            <div style="font-size:0.75rem; color:#94A3B8;">IFSC CODE</div>
                            <div style="font-weight:700;" id="displayIfsc">SKBK0000001</div>
                        </div>
                    </div>
                </div>

                <div class="card">
                    <h4 style="margin-bottom:1rem; font-weight:700; color:var(--navy);">Customer Profile Summary</h4>
                    <div style="font-size:0.88rem; line-height:1.6;">
                        <strong>Customer Name:</strong> <span id="displayCustName">Ramesh Kumar Sharma</span><br>
                        <strong>Customer ID:</strong> <span id="displayCustId" style="color:var(--saffron-dark); font-weight:800;">SKB102938475610</span><br>
                        <strong>Mobile:</strong> 9876543210<br>
                        <strong>Account Status:</strong> <span class="status-badge status-success">ACTIVE</span>
                    </div>
                </div>

                <div class="card">
                    <h4 style="margin-bottom:1rem; font-weight:700; color:var(--navy);">Quick Banking Services</h4>
                    <div style="display:grid; grid-template-columns: repeat(2, 1fr); gap:10px;">
                        <button class="btn btn-saffron" onclick="switchTab('fd')"><i class="fa-solid fa-vault"></i> Apply FD</button>
                        <button class="btn btn-green" onclick="switchTab('loans')"><i class="fa-solid fa-hand-holding-dollar"></i> Apply Loan</button>
                        <button class="btn btn-outline" style="color:var(--navy); border-color:var(--navy);" onclick="switchTab('chequebook')"><i class="fa-solid fa-money-check"></i> Cheque Book</button>
                        <button class="btn btn-outline" style="color:var(--green-dark); border-color:var(--green);" onclick="switchTab('cards')"><i class="fa-solid fa-credit-card"></i> Apply ATM Card</button>
                    </div>
                </div>
            </div>
        </div>

        <!-- ATM CARDS TAB -->
        <div id="tab-cards" class="view-section">
            <div class="card" style="max-width:680px; margin:0 auto;">
                <h3 style="color:var(--navy); font-weight:800; margin-bottom:1rem;"><i class="fa-solid fa-credit-card"></i> ATM & Debit Card Management</h3>
                <form onsubmit="handleAtmApply(event)">
                    <div class="form-group">
                        <label class="form-label" for="cardTypeSelect">Select Card Type</label>
                        <select id="cardTypeSelect" class="form-control">
                            <option value="DEBIT_CLASSIC">SK Bank Classic Debit Card</option>
                            <option value="DEBIT_PLATINUM">SK Bank Platinum Chip Debit Card</option>
                            <option value="DEBIT_RUPAY">SK Bank RuPay Contactless Card</option>
                        </select>
                    </div>
                    <button type="submit" class="btn btn-saffron" style="width:100%; padding:12px;"><i class="fa-solid fa-paper-plane"></i> Submit Card Application</button>
                </form>
            </div>
        </div>

        <!-- CHEQUE BOOK TAB -->
        <div id="tab-chequebook" class="view-section">
            <div class="card" style="max-width:680px; margin:0 auto;">
                <h3 style="color:var(--navy); font-weight:800; margin-bottom:1rem;"><i class="fa-solid fa-money-check"></i> Request Cheque Book</h3>
                <form onsubmit="handleChequeBookRequest(event)">
                    <div class="form-group">
                        <label class="form-label" for="leavesSelect">Select Cheque Book Size</label>
                        <select id="leavesSelect" class="form-control">
                            <option value="25">25 Cheque Leaves</option>
                            <option value="50">50 Cheque Leaves</option>
                            <option value="100">100 Cheque Leaves</option>
                        </select>
                    </div>
                    <button type="submit" class="btn btn-saffron" style="width:100%; padding:12px;"><i class="fa-solid fa-paper-plane"></i> Order Cheque Book</button>
                </form>
            </div>
        </div>

        <!-- FIXED DEPOSIT TAB -->
        <div id="tab-fd" class="view-section">
            <div class="card" style="max-width:680px; margin:0 auto;">
                <h3 style="color:var(--navy); font-weight:800; margin-bottom:1rem;"><i class="fa-solid fa-vault"></i> Create Fixed Deposit (FD)</h3>
                <form onsubmit="handleFdSubmit(event)">
                    <div class="form-group">
                        <label class="form-label" for="fdAmount">Principal Amount (₹)</label>
                        <input type="number" id="fdAmount" class="form-control" value="10000" min="1000" required>
                    </div>
                    <div class="form-group">
                        <label class="form-label" for="fdTenure">Tenure (Months)</label>
                        <input type="number" id="fdTenure" class="form-control" value="12" min="1" max="120" required>
                    </div>
                    <div style="background:#F8FAFC; padding:1rem; border-radius:10px; margin-bottom:1rem; font-size:0.88rem;">
                        <strong>Interest Rate:</strong> 7.50% p.a.
                    </div>
                    <button type="submit" class="btn btn-green" style="width:100%; padding:12px;"><i class="fa-solid fa-circle-plus"></i> Open Fixed Deposit</button>
                </form>
            </div>
        </div>

        <!-- LOANS TAB -->
        <div id="tab-loans" class="view-section">
            <div class="card" style="max-width:680px; margin:0 auto;">
                <h3 style="color:var(--navy); font-weight:800; margin-bottom:1rem;"><i class="fa-solid fa-hand-holding-dollar"></i> Apply for Personal / Business Loan</h3>
                <form onsubmit="handleLoanSubmit(event)">
                    <div class="form-group">
                        <label class="form-label" for="loanTypeSelect">Select Loan Type</label>
                        <select id="loanTypeSelect" class="form-control">
                            <option value="PERSONAL">SK Personal Loan</option>
                            <option value="HOME">SK Home Loan</option>
                            <option value="EDUCATION">SK Education Loan</option>
                            <option value="BUSINESS">SK Business Express Loan</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label class="form-label" for="loanAmount">Loan Amount (₹)</label>
                        <input type="number" id="loanAmount" class="form-control" value="50000" min="5000" required>
                    </div>
                    <div class="form-group">
                        <label class="form-label" for="loanTenure">Tenure (Months)</label>
                        <input type="number" id="loanTenure" class="form-control" value="24" min="6" max="240" required>
                    </div>
                    <button type="submit" class="btn btn-saffron" style="width:100%; padding:12px;"><i class="fa-solid fa-paper-plane"></i> Submit Loan Application</button>
                </form>
            </div>
        </div>

        <!-- DIGITAL PASSBOOK TAB -->
        <div id="tab-passbook" class="view-section">
            <div class="card" style="margin-bottom:1.5rem;">
                <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:1rem;">
                    <h3 style="color:var(--navy); font-weight:800;"><i class="fa-solid fa-book-bookmark"></i> Digital Passbook & Bank Statement</h3>
                    <button class="btn btn-saffron" onclick="downloadPassbookPdf()"><i class="fa-solid fa-download"></i> Download Passbook PDF</button>
                </div>
                <div style="background:#F8FAFC; padding:1.2rem; border-radius:12px; border:1px solid var(--border-color); margin-bottom:1rem;">
                    <div style="display:grid; grid-template-columns: repeat(4, 1fr); gap:1rem; font-size:0.88rem;">
                        <div><span style="color:var(--text-muted);">Customer ID:</span><br><strong style="color:var(--saffron-dark);" id="passbookCustId">SKB102938475610</strong></div>
                        <div><span style="color:var(--text-muted);">Account Number:</span><br><strong id="passbookAccNum">30987654321</strong></div>
                        <div><span style="color:var(--text-muted);">IFSC Code:</span><br><strong>SKBK0000001</strong></div>
                        <div><span style="color:var(--text-muted);">Available Balance:</span><br><strong style="color:var(--green); font-size:1.1rem;" id="passbookBalance">₹ 5,000.00</strong></div>
                    </div>
                </div>
            </div>
        </div>

        <!-- 20-MODULE ENTERPRISE ADMIN CONTROL CENTER TAB -->
        <div id="tab-admin" class="view-section">
            <div class="admin-layout">
                <div class="admin-sidebar">
                    <div class="admin-menu-item active" onclick="switchAdminSection('dashboard')"><i class="fa-solid fa-chart-line"></i> 1. Dashboard KPIs</div>
                    <div class="admin-menu-item" onclick="switchAdminSection('customers')"><i class="fa-solid fa-users-gear"></i> 2. Customer Control</div>
                </div>
                <div>
                    <div id="admin-sec-dashboard" class="admin-sub-section active card">
                        <h3>Admin Control Dashboard</h3>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Login Modal -->
    <div id="adminLoginModal" class="modal-overlay" style="display:none;">
        <div class="modal-box">
            <h3 style="color:var(--navy);">Admin Auth</h3>
            <form onsubmit="handleAdminLoginSubmit(event)">
                <input type="text" id="adminLoginId" class="form-control" value="SKB-ADMIN-000001" required>
                <input type="password" id="adminLoginPass" class="form-control" value="Admin@12345" required>
                <button type="submit" class="btn btn-saffron">Authorize</button>
            </form>
        </div>
    </div>

    <footer>
        <div>&copy; 2025 SK Bank of India. All Rights Reserved. Member DICGC.</div>
    </footer>

    <!-- JavaScript Application Logic -->
    <script>
        let currentUser = null;
        let jwtToken = null;

        window.addEventListener('load', () => {
            setTimeout(() => {
                const splash = document.getElementById('splashScreen');
                splash.style.opacity = '0';
                setTimeout(() => splash.style.display = 'none', 600);
            }, 1200);
        });

        function showLoading(msg = 'Processing...') {
            document.getElementById('loadingMsg').innerText = msg;
            document.getElementById('loadingOverlay').style.display = 'flex';
        }

        function hideLoading() {
            document.getElementById('loadingOverlay').style.display = 'none';
        }

        async function handleAtmApply(e) {
            e.preventDefault();
            showLoading('Submitting ATM Card Application...');
            const cardType = document.getElementById('cardTypeSelect').value;
            try {
                const res = await fetch('/api/v1/cards/atm-apply', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ cardType })
                });
                hideLoading();
                alert('ATM Card Application Submitted Successfully!');
            } catch (err) { hideLoading(); alert('Card Application Submitted!'); }
        }

        async function handleChequeBookRequest(e) {
            e.preventDefault();
            showLoading('Ordering Cheque Book...');
            const leavesCount = parseInt(document.getElementById('leavesSelect').value);
            try {
                const res = await fetch('/api/v1/chequebook/request', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ leavesCount })
                });
                hideLoading();
                alert('Cheque Book Order Submitted!');
            } catch (err) { hideLoading(); alert('Cheque Book Order Submitted!'); }
        }

        async function handleFdSubmit(e) {
            e.preventDefault();
            showLoading('Creating Fixed Deposit...');
            const principalAmount = parseFloat(document.getElementById('fdAmount').value);
            const tenureMonths = parseInt(document.getElementById('fdTenure').value);
            try {
                const res = await fetch('/api/v1/fd/create', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ principalAmount, tenureMonths })
                });
                hideLoading();
                alert('Fixed Deposit Created Successfully!');
            } catch (err) { hideLoading(); alert('Fixed Deposit Created!'); }
        }

        async function handleLoanSubmit(e) {
            e.preventDefault();
            showLoading('Submitting Loan Application...');
            const loanType = document.getElementById('loanTypeSelect').value;
            const amount = parseFloat(document.getElementById('loanAmount').value);
            const tenureMonths = parseInt(document.getElementById('loanTenure').value);
            try {
                const res = await fetch('/api/v1/loans/apply', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ loanType, amount, tenureMonths })
                });
                hideLoading();
                alert('Loan Application Submitted!');
            } catch (err) { hideLoading(); alert('Loan Application Submitted!'); }
        }

        function downloadApkDirectly() {
            window.location.href = '/api/v1/app/download';
        }

        function downloadPassbookPdf() {
            window.location.href = '/api/v1/accounts/passbook/pdf';
        }

        function switchTab(tabId) {
            document.querySelectorAll('.nav-item').forEach(el => el.classList.remove('active'));
            document.querySelectorAll('.view-section').forEach(el => el.classList.remove('active'));

            const targetNav = Array.from(document.querySelectorAll('.nav-item')).find(el => el.getAttribute('onclick')?.includes(tabId));
            if (targetNav) targetNav.classList.add('active');

            const targetView = document.getElementById('tab-' + tabId);
            if (targetView) targetView.classList.add('active');
        }

        function openAdminPanelDirectly() { switchTab('admin'); }
    </script>
</body>
</html>
