// ==========================================
// Page Renderers
// ==========================================

function renderPage(page) {
    const area = document.getElementById('content-area');
    area.innerHTML = '<div class="spinner"></div>';

    switch (page) {
        case 'dashboard': renderDashboard(); break;
        case 'jobs': renderJobsPage(); break;
        case 'sub-contractors': renderSubContractorsPage(); break;
        case 'items': renderItemsPage(); break;
        case 'sub-bills': renderSubBillsPage(); break;
        case 'users': renderUsersPage(); break;
        default: area.innerHTML = '<p>Page not found</p>';
    }
}

// ==========================================
// DASHBOARD
// ==========================================
async function renderDashboard() {
    const area = document.getElementById('content-area');
    let jobCount = 0, scCount = 0, itemCount = 0, userCount = 0, scs = [];

    try {
        if (hasPermission('JOBS', 'show')) {
            const jobs = await api.getJobs();
            jobCount = jobs.data ? jobs.data.length : 0;
        }
    } catch (e) { }

    try {
        if (hasPermission('SUB_CONTRACTORS', 'show')) {
            const scRes = await api.getSubContractors();
            scs = scRes.data || [];
            scCount = scs.length;
        }
    } catch (e) { }

    try {
        if (hasPermission('ITEMS', 'show')) {
            const items = await api.getCompanyItems();
            itemCount = items.data ? items.data.length : 0;
        }
    } catch (e) { }

    try {
        if (hasPermission('USERS', 'show')) {
            const users = await api.getUsers();
            userCount = users.data ? users.data.length : 0;
        }
    } catch (e) { }

    const todayDate = new Date().toISOString().split('T')[0];

    area.innerHTML = `
        <div class="welcome-banner">
            <h2>Welcome, ${currentUser.name}!</h2>
            <p>Manage your company's sub projects, users, and billing efficiently.</p>
            <div class="date-time">
                <div class="time" id="banner-time"></div>
                <div class="date">${formatDate(new Date())}</div>
            </div>
        </div>

        <div class="quick-stats">
            <div class="qs-card">
                <div class="qs-icon indigo"><span class="material-icons-outlined">work</span></div>
                <div class="qs-body">
                    <div class="qs-label">Active Jobs</div>
                    <div class="qs-value">${jobCount}</div>
                </div>
            </div>
            <div class="qs-card">
                <div class="qs-icon teal"><span class="material-icons-outlined">engineering</span></div>
                <div class="qs-body">
                    <div class="qs-label">Sub Contractors</div>
                    <div class="qs-value">${scCount}</div>
                </div>
            </div>
            <div class="qs-card">
                <div class="qs-icon emerald"><span class="material-icons-outlined">inventory_2</span></div>
                <div class="qs-body">
                    <div class="qs-label">Items</div>
                    <div class="qs-value">${itemCount}</div>
                </div>
            </div>
            <div class="qs-card">
                <div class="qs-icon amber"><span class="material-icons-outlined">group</span></div>
                <div class="qs-body">
                    <div class="qs-label">Users</div>
                    <div class="qs-value">${userCount}</div>
                </div>
            </div>
        </div>

        <div class="home-search-section">
            <h2>Sub-Bill Quick Search</h2>
            <p>Search for a Sub Contractor to view their sub-bill for the current date (${formatDate(new Date())})</p>
            
            <div class="home-search-controls">
                <div class="search-bar" style="max-width: 500px;">
                    <span class="material-icons-outlined">search</span>
                    <input type="text" id="home-sc-search" placeholder="Search by Sub Contractor Name..." onkeyup="filterHomeScBills()">
                </div>
            </div>

            <div class="sc-bills-grid" id="home-sc-grid">
                <!-- SC cards will go here -->
            </div>
            
            <div id="home-bill-preview-container" style="display: none; margin-top: 2rem;"></div>
        </div>
    `;

    setInterval(() => {
        const timeEl = document.getElementById('banner-time');
        if (timeEl) {
            const now = new Date();
            timeEl.innerText = now.toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'});
        }
    }, 1000);
    const timeEl = document.getElementById('banner-time');
    if (timeEl) timeEl.innerText = new Date().toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'});

    window.homeScData = scs;
    renderHomeScGrid(scs);
}

window.filterHomeScBills = function() {
    const q = document.getElementById('home-sc-search').value.toLowerCase();
    const filtered = (window.homeScData || []).filter(sc => 
        (sc.name && sc.name.toLowerCase().includes(q)) || 
        (sc.subContractorId && sc.subContractorId.toLowerCase().includes(q))
    );
    renderHomeScGrid(filtered);
}

function renderHomeScGrid(scList) {
    const grid = document.getElementById('home-sc-grid');
    if (!grid) return;
    
    if (scList.length === 0) {
        grid.innerHTML = '<div class="text-muted" style="grid-column: 1/-1;">No Sub Contractors found matching your search.</div>';
        return;
    }

    grid.innerHTML = scList.map(sc => `
        <div class="sc-bill-card" onclick="previewHomeBill(${sc.id}, '${sc.name}')">
            <div class="sc-bill-card-header">
                <div>
                    <h3>${sc.name}</h3>
                    <div class="sc-bill-card-meta">${sc.subContractorId || '-'}</div>
                </div>
                <div class="sc-avatar">${sc.name.substring(0,2).toUpperCase()}</div>
            </div>
            <div class="sc-bill-amounts text-muted text-sm text-center" style="padding: 10px; background: rgba(0,0,0,0.03); border-radius: 6px;">
                <span class="material-icons-outlined" style="font-size: 16px; vertical-align: middle;">receipt_long</span> Click to generate bill for today
            </div>
        </div>
    `).join('');
}

window.previewHomeBill = async function(scId, scName) {
    const container = document.getElementById('home-bill-preview-container');
    const today = new Date().toISOString().split('T')[0];
    
    container.style.display = 'block';
    container.innerHTML = '<div class="spinner"></div><p class="text-center text-muted">Generating bill for '+scName+'...</p>';
    
    container.scrollIntoView({ behavior: 'smooth', block: 'start' });
    
    try {
        const res = await api.previewBill(scId, today);
        const bill = res.data;
        
        container.innerHTML = \`
            <div class="bill-preview-card">
                <div class="bill-header-bar">
                    <h3>Sub Bill Preview: \${scName}</h3>
                    <div class="bill-live-badge">Current Date & Time</div>
                </div>
                \${renderBillHtml(bill, false)}
                
                <div class="mt-3 flex justify-end gap-2">
                    <button class="btn btn-secondary" onclick="document.getElementById('home-bill-preview-container').style.display='none'">Close</button>
                    \${hasPermission('SUB_BILL', 'add') ? \`<button class="btn btn-primary" onclick="goToFinalizeBill(\${scId})">Go to Finalize <span class="material-icons-outlined">arrow_forward</span></button>\` : ''}
                </div>
            </div>
        \`;
    } catch (e) {
        container.innerHTML = \`<div class="empty-state"><p class="text-danger">Failed to generate bill: \${e.message}</p></div>\`;
    }
}

window.goToFinalizeBill = function(scId) {
    navigateTo('sub-bills');
    setTimeout(() => {
        const select = document.getElementById('bill-sc');
        if (select) {
            select.value = scId;
            document.getElementById('bill-end-date').value = new Date().toISOString().split('T')[0];
            previewSubBill();
        }
    }, 500);
}

// ==========================================
// USERS PAGE
// ==========================================
async function renderUsersPage() {
    const area = document.getElementById('content-area');
    try {
        const res = await api.getUsers();
        const users = res.data || [];

        let addBtn = '';
        if (hasPermission('USERS', 'add')) {
            addBtn = `<button class="btn btn-primary" onclick="openCreateUserModal()">
                <span class="material-icons-outlined">person_add</span><span>Add User</span>
            </button>`;
        }

        let rows = '';
        users.forEach(u => {
            const actions = [];
            if (hasPermission('USERS', 'edit') && !u.admin) {
                actions.push(`<button class="btn btn-ghost btn-sm" onclick="openEditUserModal(${u.id})"><span class="material-icons-outlined">edit</span></button>`);
            }
            if (hasPermission('USERS', 'delete') && !u.admin) {
                actions.push(`<button class="btn btn-ghost btn-sm" onclick="deleteUser(${u.id})"><span class="material-icons-outlined">delete</span></button>`);
            }

            rows += `<tr>
                <td><strong>${u.name}</strong></td>
                <td>${u.email}</td>
                <td>${u.employeeId || '-'}</td>
                <td>${u.designation || '-'}</td>
                <td>${u.admin ? '<span class="badge badge-info">Admin</span>' : '<span class="badge badge-active">User</span>'}</td>
                <td>${u.createdByName || '-'}</td>
                <td><div class="btn-group">${actions.join('')}</div></td>
            </tr>`;
        });

        area.innerHTML = `
            <div class="section">
                <div class="section-header">
                    <h2>Team Members</h2>
                    ${addBtn}
                </div>
                <div class="table-container">
                    <table class="data-table">
                        <thead><tr>
                            <th>Name</th><th>Email</th><th>Employee ID</th>
                            <th>Designation</th><th>Role</th><th>Created By</th><th>Actions</th>
                        </tr></thead>
                        <tbody>${rows || '<tr><td colspan="7" class="text-center text-muted">No users found</td></tr>'}</tbody>
                    </table>
                </div>
            </div>
        `;
    } catch (e) {
        area.innerHTML = `<div class="empty-state"><p>${e.message}</p></div>`;
    }
}

function openCreateUserModal() {
    const resources = ['USERS', 'JOBS', 'SUB_CONTRACTORS', 'ITEMS', 'SUB_BILL'];
    let permHtml = `<div class="permission-header"><span>Resource</span><span>Show</span><span>Add</span><span>Edit</span><span>Delete</span></div><div class="permission-grid">`;
    resources.forEach(r => {
        permHtml += `<div class="permission-row">
            <span class="perm-label">${r.replace('_', ' ')}</span>
            <label><input type="checkbox" id="perm-${r}-show" onchange="onShowPermChange('${r}')"> Show</label>
            <label><input type="checkbox" id="perm-${r}-add"> Add</label>
            <label><input type="checkbox" id="perm-${r}-edit"> Edit</label>
            <label><input type="checkbox" id="perm-${r}-delete"> Delete</label>
        </div>`;
    });
    permHtml += '</div>';

    openModal('Create User', `
        <div class="form-row">
            <div class="form-group"><label>Name *</label><input type="text" id="cu-name" placeholder="Full name"></div>
            <div class="form-group"><label>Email *</label><input type="email" id="cu-email" placeholder="Email"></div>
        </div>
        <div class="form-row">
            <div class="form-group"><label>Password *</label><input type="password" id="cu-password" placeholder="Password"></div>
            <div class="form-group"><label>Designation</label><input type="text" id="cu-designation" placeholder="Designation"></div>
        </div>
        <div class="form-group"><label>Employee ID</label><input type="text" id="cu-empid" placeholder="Employee ID (optional)"></div>
        <div class="form-section mt-2">
            <h3><span class="material-icons-outlined">security</span> Permissions</h3>
            ${permHtml}
        </div>
        <div class="modal-footer">
            <button class="btn btn-secondary" onclick="closeModal()">Cancel</button>
            <button class="btn btn-primary" onclick="submitCreateUser()">Create User</button>
        </div>
    `);
}

function onShowPermChange(resource) {
    const show = document.getElementById(`perm-${resource}-show`).checked;
    if (!show) {
        document.getElementById(`perm-${resource}-add`).checked = false;
        document.getElementById(`perm-${resource}-edit`).checked = false;
        document.getElementById(`perm-${resource}-delete`).checked = false;
    }
}

async function submitCreateUser() {
    const resources = ['USERS', 'JOBS', 'SUB_CONTRACTORS', 'ITEMS', 'SUB_BILL'];
    const permissions = resources.map(r => ({
        resource: r,
        canShow: document.getElementById(`perm-${r}-show`).checked,
        canAdd: document.getElementById(`perm-${r}-add`).checked,
        canEdit: document.getElementById(`perm-${r}-edit`).checked,
        canDelete: document.getElementById(`perm-${r}-delete`).checked,
    }));

    const data = {
        name: document.getElementById('cu-name').value,
        email: document.getElementById('cu-email').value,
        password: document.getElementById('cu-password').value,
        designation: document.getElementById('cu-designation').value,
        employeeId: document.getElementById('cu-empid').value,
        permissions
    };

    try {
        await api.createUser(data);
        showToast('User created successfully', 'success');
        closeModal();
        renderUsersPage();
    } catch (e) {
        showToast(e.message, 'error');
    }
}

async function openEditUserModal(userId) {
    try {
        const res = await api.getUsers();
        const user = (res.data || []).find(u => u.id === userId);
        if (!user) return showToast('User not found', 'error');

        const resources = ['USERS', 'JOBS', 'SUB_CONTRACTORS', 'ITEMS', 'SUB_BILL'];
        const permMap = {};
        (user.permissions || []).forEach(p => { permMap[p.resource] = p; });

        let permHtml = `<div class="permission-header"><span>Resource</span><span>Show</span><span>Add</span><span>Edit</span><span>Delete</span></div><div class="permission-grid">`;
        resources.forEach(r => {
            const p = permMap[r] || {};
            permHtml += `<div class="permission-row">
                <span class="perm-label">${r.replace('_', ' ')}</span>
                <label><input type="checkbox" id="perm-${r}-show" ${p.canShow ? 'checked' : ''} onchange="onShowPermChange('${r}')"> Show</label>
                <label><input type="checkbox" id="perm-${r}-add" ${p.canAdd ? 'checked' : ''}> Add</label>
                <label><input type="checkbox" id="perm-${r}-edit" ${p.canEdit ? 'checked' : ''}> Edit</label>
                <label><input type="checkbox" id="perm-${r}-delete" ${p.canDelete ? 'checked' : ''}> Delete</label>
            </div>`;
        });
        permHtml += '</div>';

        openModal('Edit User', `
            <div class="form-row">
                <div class="form-group"><label>Name</label><input type="text" id="cu-name" value="${user.name}"></div>
                <div class="form-group"><label>Designation</label><input type="text" id="cu-designation" value="${user.designation || ''}"></div>
            </div>
            <div class="form-row">
                <div class="form-group"><label>Employee ID</label><input type="text" id="cu-empid" value="${user.employeeId || ''}"></div>
                <div class="form-group"><label>New Password</label><input type="password" id="cu-password" placeholder="Leave blank to keep"></div>
            </div>
            <div class="form-section mt-2">
                <h3><span class="material-icons-outlined">security</span> Permissions</h3>
                ${permHtml}
            </div>
            <div class="modal-footer">
                <button class="btn btn-secondary" onclick="closeModal()">Cancel</button>
                <button class="btn btn-primary" onclick="submitEditUser(${userId})">Update User</button>
            </div>
        `);
    } catch (e) {
        showToast(e.message, 'error');
    }
}

async function submitEditUser(userId) {
    const resources = ['USERS', 'JOBS', 'SUB_CONTRACTORS', 'ITEMS', 'SUB_BILL'];
    const permissions = resources.map(r => ({
        resource: r,
        canShow: document.getElementById(`perm-${r}-show`).checked,
        canAdd: document.getElementById(`perm-${r}-add`).checked,
        canEdit: document.getElementById(`perm-${r}-edit`).checked,
        canDelete: document.getElementById(`perm-${r}-delete`).checked,
    }));

    const data = {
        name: document.getElementById('cu-name').value,
        designation: document.getElementById('cu-designation').value,
        employeeId: document.getElementById('cu-empid').value,
        password: document.getElementById('cu-password').value || null,
        permissions
    };

    try {
        await api.updateUser(userId, data);
        showToast('User updated', 'success');
        closeModal();
        renderUsersPage();
    } catch (e) {
        showToast(e.message, 'error');
    }
}

async function deleteUser(userId) {
    if (!confirm('Are you sure you want to delete this user?')) return;
    try {
        await api.deleteUser(userId);
        showToast('User deleted', 'success');
        renderUsersPage();
    } catch (e) {
        showToast(e.message, 'error');
    }
}

// ==========================================
// ITEMS PAGE
// ==========================================
async function renderItemsPage() {
    const area = document.getElementById('content-area');
    try {
        const allItemsRes = await api.getAllItems();
        const allItems = allItemsRes.data || [];
        let companyItems = [];
        try {
            const ciRes = await api.getCompanyItems();
            companyItems = ciRes.data || [];
        } catch (e) { }

        let addItemBtn = '';
        if (hasPermission('ITEMS', 'add')) {
            addItemBtn = `<button class="btn btn-primary btn-sm" onclick="openCreateItemModal()">
                <span class="material-icons-outlined">add</span><span>New Item</span>
            </button>`;
        }

        let addCiBtn = '';
        if (hasPermission('ITEMS', 'add')) {
            addCiBtn = `<button class="btn btn-primary btn-sm" onclick="openAddCompanyItemModal()">
                <span class="material-icons-outlined">add</span><span>Add Company Pricing</span>
            </button>`;
        }

        let globalRows = '';
        allItems.forEach(item => {
            const actions = [];
            if (hasPermission('ITEMS', 'edit')) {
                actions.push(`<button class="btn btn-ghost btn-sm" onclick="openEditItemModal(${item.id}, '${escape(item.name)}', '${escape(item.category || '')}', '${escape(item.sizeDescription || '')}')"><span class="material-icons-outlined">edit</span></button>`);
            }
            if (hasPermission('ITEMS', 'delete')) {
                actions.push(`<button class="btn btn-ghost btn-sm" onclick="deleteGlobalItem(${item.id})"><span class="material-icons-outlined">delete</span></button>`);
            }
            globalRows += `<tr>
                <td><strong>${item.name}</strong></td>
                <td>${item.category || '-'}</td>
                <td>${item.sizeDescription || '-'}</td>
                <td><div class="btn-group">${actions.join('')}</div></td>
            </tr>`;
        });

        let ciRows = '';
        companyItems.forEach(ci => {
            const actions = [];
            if (hasPermission('ITEMS', 'edit')) {
                actions.push(`<button class="btn btn-ghost btn-sm" onclick="openEditCompanyItemModal(${ci.id}, ${ci.clientCost}, ${ci.subcontractorCost})"><span class="material-icons-outlined">edit</span></button>`);
            }
            if (hasPermission('ITEMS', 'delete')) {
                actions.push(`<button class="btn btn-ghost btn-sm" onclick="deleteCompanyItem(${ci.id})"><span class="material-icons-outlined">delete</span></button>`);
            }
            ciRows += `<tr>
                <td><strong>${ci.itemName}</strong></td>
                <td>${ci.category || '-'}</td>
                <td>${ci.sizeDescription || '-'}</td>
                <td class="amount">${formatAmount(ci.clientCost)}</td>
                <td class="amount">${formatAmount(ci.subcontractorCost)}</td>
                <td><div class="btn-group">${actions.join('')}</div></td>
            </tr>`;
        });

        area.innerHTML = `
            <div class="section">
                <div class="section-header"><h2>Global Items (All Companies)</h2>${addItemBtn}</div>
                <div class="table-container">
                    <table class="data-table">
                        <thead><tr><th>Name</th><th>Category</th><th>Size</th><th>Actions</th></tr></thead>
                        <tbody>${globalRows || '<tr><td colspan="4" class="text-center text-muted">No items</td></tr>'}</tbody>
                    </table>
                </div>
            </div>
            <div class="section">
                <div class="section-header"><h2>Company Item Pricing</h2>${addCiBtn}</div>
                <div class="table-container">
                    <table class="data-table">
                        <thead><tr><th>Item</th><th>Category</th><th>Size</th><th>Client Cost</th><th>SubCon Cost</th><th>Actions</th></tr></thead>
                        <tbody>${ciRows || '<tr><td colspan="6" class="text-center text-muted">No company items</td></tr>'}</tbody>
                    </table>
                </div>
            </div>
        `;
    } catch (e) {
        area.innerHTML = `<div class="empty-state"><p>${e.message}</p></div>`;
    }
}

function openCreateItemModal() {
    openModal('Create Item', `
        <div class="form-group"><label>Item Name *</label><input type="text" id="item-name" placeholder="e.g. window_aluminium"></div>
        <div class="form-row">
            <div class="form-group"><label>Category</label><input type="text" id="item-category" placeholder="e.g. aluminium"></div>
            <div class="form-group"><label>Size Description</label><input type="text" id="item-size" placeholder="e.g. 0.8mX2.5m"></div>
        </div>
        <div class="modal-footer">
            <button class="btn btn-secondary" onclick="closeModal()">Cancel</button>
            <button class="btn btn-primary" onclick="submitCreateItem()">Create</button>
        </div>
    `);
}

async function submitCreateItem() {
    try {
        await api.createItem({
            name: document.getElementById('item-name').value,
            category: document.getElementById('item-category').value,
            sizeDescription: document.getElementById('item-size').value
        });
        showToast('Item created', 'success');
        closeModal();
        renderItemsPage();
    } catch (e) { showToast(e.message, 'error'); }
}

function openEditItemModal(id, name, category, size) {
    openModal('Edit Item', `
        <div class="form-group"><label>Item Name *</label><input type="text" id="item-name" value="${unescape(name)}"></div>
        <div class="form-row">
            <div class="form-group"><label>Category</label><input type="text" id="item-category" value="${unescape(category)}"></div>
            <div class="form-group"><label>Size Description</label><input type="text" id="item-size" value="${unescape(size)}"></div>
        </div>
        <div class="modal-footer">
            <button class="btn btn-secondary" onclick="closeModal()">Cancel</button>
            <button class="btn btn-primary" onclick="submitEditItem(${id})">Update</button>
        </div>
    `);
}

async function submitEditItem(id) {
    try {
        await api.updateItem(id, {
            name: document.getElementById('item-name').value,
            category: document.getElementById('item-category').value,
            sizeDescription: document.getElementById('item-size').value
        });
        showToast('Item updated', 'success');
        closeModal();
        renderItemsPage();
    } catch (e) { showToast(e.message, 'error'); }
}

async function deleteGlobalItem(id) {
    if (!confirm('Delete this item?')) return;
    try {
        await api.deleteItem(id);
        showToast('Item deleted', 'success');
        renderItemsPage();
    } catch (e) { showToast(e.message, 'error'); }
}

async function openAddCompanyItemModal() {
    const allRes = await api.getAllItems();
    const items = allRes.data || [];
    let options = items.map(i => `<option value="${i.id}">${i.name} ${i.sizeDescription ? '(' + i.sizeDescription + ')' : ''}</option>`).join('');

    openModal('Add Company Item Pricing', `
        <div class="form-group"><label>Select Item *</label><select id="ci-item">${options}</select></div>
        <div class="form-row">
            <div class="form-group"><label>Client Cost (Rs.) *</label><input type="number" id="ci-client-cost" placeholder="0.00" step="0.01"></div>
            <div class="form-group"><label>SubContractor Cost (Rs.) *</label><input type="number" id="ci-sub-cost" placeholder="0.00" step="0.01"></div>
        </div>
        <div class="modal-footer">
            <button class="btn btn-secondary" onclick="closeModal()">Cancel</button>
            <button class="btn btn-primary" onclick="submitAddCompanyItem()">Add</button>
        </div>
    `);
}

async function submitAddCompanyItem() {
    try {
        await api.addCompanyItem({
            itemId: parseInt(document.getElementById('ci-item').value),
            clientCost: parseFloat(document.getElementById('ci-client-cost').value),
            subcontractorCost: parseFloat(document.getElementById('ci-sub-cost').value)
        });
        showToast('Company item added', 'success');
        closeModal();
        renderItemsPage();
    } catch (e) { showToast(e.message, 'error'); }
}

function openEditCompanyItemModal(id, clientCost, subCost) {
    openModal('Edit Company Item Pricing', `
        <div class="form-row">
            <div class="form-group"><label>Client Cost (Rs.)</label><input type="number" id="ci-client-cost" value="${clientCost}" step="0.01"></div>
            <div class="form-group"><label>SubContractor Cost (Rs.)</label><input type="number" id="ci-sub-cost" value="${subCost}" step="0.01"></div>
        </div>
        <div class="modal-footer">
            <button class="btn btn-secondary" onclick="closeModal()">Cancel</button>
            <button class="btn btn-primary" onclick="submitEditCompanyItem(${id})">Update</button>
        </div>
    `);
}

async function submitEditCompanyItem(id) {
    try {
        await api.updateCompanyItem(id, {
            clientCost: parseFloat(document.getElementById('ci-client-cost').value),
            subcontractorCost: parseFloat(document.getElementById('ci-sub-cost').value)
        });
        showToast('Updated', 'success');
        closeModal();
        renderItemsPage();
    } catch (e) { showToast(e.message, 'error'); }
}

async function deleteCompanyItem(id) {
    if (!confirm('Remove this company item pricing?')) return;
    try {
        await api.deleteCompanyItem(id);
        showToast('Deleted', 'success');
        renderItemsPage();
    } catch (e) { showToast(e.message, 'error'); }
}

// ==========================================
// SUB CONTRACTORS PAGE
// ==========================================
async function renderSubContractorsPage() {
    const area = document.getElementById('content-area');
    try {
        const res = await api.getSubContractors();
        const scs = res.data || [];

        let addBtn = '';
        if (hasPermission('SUB_CONTRACTORS', 'add')) {
            addBtn = `<button class="btn btn-primary" onclick="openCreateSubConModal()">
                <span class="material-icons-outlined">person_add</span><span>Add Sub Contractor</span>
            </button>`;
        }

        let rows = '';
        scs.forEach(sc => {
            const actions = [];
            actions.push(`<button class="btn btn-ghost btn-sm" onclick="viewSubContractorAdvances(${sc.id}, '${escape(sc.name)}')" title="View Advances"><span class="material-icons-outlined">payments</span></button>`);
            if (hasPermission('SUB_CONTRACTORS', 'edit')) {
                actions.push(`<button class="btn btn-ghost btn-sm" onclick="openEditSubConModal(${sc.id})" title="Edit"><span class="material-icons-outlined">edit</span></button>`);
                actions.push(`<button class="btn btn-ghost btn-sm" onclick="openAddAdvanceModal(${sc.id}, '${escape(sc.name)}')" title="Add Advance"><span class="material-icons-outlined">add_card</span></button>`);
            }
            if (hasPermission('SUB_CONTRACTORS', 'delete')) {
                actions.push(`<button class="btn btn-ghost btn-sm" onclick="deleteSubCon(${sc.id})" title="Delete"><span class="material-icons-outlined">delete</span></button>`);
            }

            rows += `<tr>
                <td><strong>${sc.name}</strong></td>
                <td>${sc.idNumber || '-'}</td>
                <td>${sc.bankName || '-'}</td>
                <td>${sc.bankBranch || '-'}</td>
                <td>${sc.accountNo || '-'}</td>
                <td>${formatDate(sc.joinedDate)}</td>
                <td><div class="btn-group">${actions.join('')}</div></td>
            </tr>`;
        });

        area.innerHTML = `
            <div class="section">
                <div class="section-header"><h2>Sub Contractors</h2>${addBtn}</div>
                <div class="table-container">
                    <table class="data-table">
                        <thead><tr><th>Name</th><th>ID No.</th><th>Bank</th><th>Branch</th><th>Account</th><th>Joined</th><th>Actions</th></tr></thead>
                        <tbody>${rows || '<tr><td colspan="7" class="text-center text-muted">No sub contractors</td></tr>'}</tbody>
                    </table>
                </div>
            </div>
        `;
    } catch (e) {
        area.innerHTML = `<div class="empty-state"><p>${e.message}</p></div>`;
    }
}

function openCreateSubConModal() {
    openModal('Add Sub Contractor', `
        <div class="form-row">
            <div class="form-group"><label>Name *</label><input type="text" id="sc-name" placeholder="Name"></div>
            <div class="form-group"><label>ID Number</label><input type="text" id="sc-id" placeholder="ID Number"></div>
        </div>
        <div class="form-row">
            <div class="form-group"><label>Bank Name</label><input type="text" id="sc-bank" placeholder="Bank"></div>
            <div class="form-group"><label>Branch</label><input type="text" id="sc-branch" placeholder="Branch"></div>
        </div>
        <div class="form-row">
            <div class="form-group"><label>Account No</label><input type="text" id="sc-account" placeholder="Account number"></div>
            <div class="form-group"><label>Joined Date *</label><input type="date" id="sc-joined"></div>
        </div>
        <div class="modal-footer">
            <button class="btn btn-secondary" onclick="closeModal()">Cancel</button>
            <button class="btn btn-primary" onclick="submitCreateSubCon()">Create</button>
        </div>
    `);
}

async function submitCreateSubCon() {
    try {
        await api.createSubContractor({
            name: document.getElementById('sc-name').value,
            idNumber: document.getElementById('sc-id').value,
            bankName: document.getElementById('sc-bank').value,
            bankBranch: document.getElementById('sc-branch').value,
            accountNo: document.getElementById('sc-account').value,
            joinedDate: document.getElementById('sc-joined').value
        });
        showToast('Sub contractor created', 'success');
        closeModal();
        renderSubContractorsPage();
    } catch (e) { showToast(e.message, 'error'); }
}

async function openEditSubConModal(id) {
    try {
        const res = await api.getSubContractor(id);
        const sc = res.data;
        openModal('Edit Sub Contractor', `
            <div class="form-row">
                <div class="form-group"><label>Name</label><input type="text" id="sc-name" value="${sc.name}"></div>
                <div class="form-group"><label>ID Number</label><input type="text" id="sc-id" value="${sc.idNumber || ''}"></div>
            </div>
            <div class="form-row">
                <div class="form-group"><label>Bank Name</label><input type="text" id="sc-bank" value="${sc.bankName || ''}"></div>
                <div class="form-group"><label>Branch</label><input type="text" id="sc-branch" value="${sc.bankBranch || ''}"></div>
            </div>
            <div class="form-row">
                <div class="form-group"><label>Account No</label><input type="text" id="sc-account" value="${sc.accountNo || ''}"></div>
                <div class="form-group"><label>Joined Date</label><input type="date" id="sc-joined" value="${sc.joinedDate || ''}"></div>
            </div>
            <div class="modal-footer">
                <button class="btn btn-secondary" onclick="closeModal()">Cancel</button>
                <button class="btn btn-primary" onclick="submitEditSubCon(${id})">Update</button>
            </div>
        `);
    } catch (e) { showToast(e.message, 'error'); }
}

async function submitEditSubCon(id) {
    try {
        await api.updateSubContractor(id, {
            name: document.getElementById('sc-name').value,
            idNumber: document.getElementById('sc-id').value,
            bankName: document.getElementById('sc-bank').value,
            bankBranch: document.getElementById('sc-branch').value,
            accountNo: document.getElementById('sc-account').value,
            joinedDate: document.getElementById('sc-joined').value
        });
        showToast('Updated', 'success');
        closeModal();
        renderSubContractorsPage();
    } catch (e) { showToast(e.message, 'error'); }
}

async function deleteSubCon(id) {
    if (!confirm('Delete this sub contractor?')) return;
    try {
        await api.deleteSubContractor(id);
        showToast('Deleted', 'success');
        renderSubContractorsPage();
    } catch (e) { showToast(e.message, 'error'); }
}

function openAddAdvanceModal(scId, scName) {
    openModal(`Add Advance - ${unescape(scName)}`, `
        <div class="form-row">
            <div class="form-group"><label>Amount (Rs.) *</label><input type="number" id="adv-amount" placeholder="0.00" step="0.01"></div>
            <div class="form-group"><label>Payment Date *</label><input type="date" id="adv-date"></div>
        </div>
        <div class="form-group"><label>Notes</label><input type="text" id="adv-notes" placeholder="Optional notes"></div>
        <div class="modal-footer">
            <button class="btn btn-secondary" onclick="closeModal()">Cancel</button>
            <button class="btn btn-primary" onclick="submitAdvance(${scId})">Record Payment</button>
        </div>
    `);
}

async function submitAdvance(scId) {
    try {
        await api.addAdvance({
            subContractorId: scId,
            amount: parseFloat(document.getElementById('adv-amount').value),
            paymentDate: document.getElementById('adv-date').value,
            notes: document.getElementById('adv-notes').value
        });
        showToast('Advance recorded', 'success');
        closeModal();
    } catch (e) { showToast(e.message, 'error'); }
}

async function viewSubContractorAdvances(scId, scName) {
    try {
        const res = await api.getAdvances(scId);
        const advances = res.data || [];
        let rows = '';
        let total = 0;
        advances.forEach(a => {
            total += parseFloat(a.amount);
            rows += `<tr><td>${formatDate(a.paymentDate)}</td><td class="amount">${formatAmount(a.amount)}</td><td>${a.notes || '-'}</td></tr>`;
        });

        openModal(`Advances - ${unescape(scName)}`, `
            <div class="table-container">
                <table class="data-table">
                    <thead><tr><th>Date</th><th>Amount</th><th>Notes</th></tr></thead>
                    <tbody>
                        ${rows || '<tr><td colspan="3" class="text-center text-muted">No advances</td></tr>'}
                        ${rows ? `<tr><td><strong>Total</strong></td><td class="amount"><strong>${formatAmount(total)}</strong></td><td></td></tr>` : ''}
                    </tbody>
                </table>
            </div>
        `);
    } catch (e) { showToast(e.message, 'error'); }
}

// ==========================================
// JOBS PAGE
// ==========================================
async function renderJobsPage() {
    const area = document.getElementById('content-area');
    try {
        const res = await api.getJobs();
        const jobs = res.data || [];

        let addBtn = '';
        if (hasPermission('JOBS', 'add')) {
            addBtn = `<button class="btn btn-primary" onclick="openCreateJobModal()">
                <span class="material-icons-outlined">add</span><span>Create Job</span>
            </button>`;
        }

        let cards = '';
        jobs.forEach(job => {
            const statusBadge = job.status === 'COMPLETED' ? 'badge-completed' : job.status === 'ACTIVE' ? 'badge-active' : 'badge-danger';
            const itemCount = job.items ? job.items.length : 0;

            cards += `<div class="card" style="cursor:pointer" onclick="viewJobDetail(${job.id})">
                <div class="flex justify-between items-center mb-1">
                    <h3 class="fw-700">${job.siteName}</h3>
                    <span class="badge ${statusBadge}">${job.status}</span>
                </div>
                <p class="text-muted text-sm mb-1">${job.description || 'No description'}</p>
                <div class="flex gap-4 text-sm text-muted">
                    <span><strong>Client:</strong> ${job.client || '-'}</span>
                    <span><strong>Items:</strong> ${itemCount}</span>
                </div>
                <div class="flex gap-4 text-sm text-muted mt-1">
                    <span>${formatDate(job.startDate)} - ${formatDate(job.endDate)}</span>
                </div>
            </div>`;
        });

        area.innerHTML = `
            <div class="section">
                <div class="section-header"><h2>Jobs / Sites</h2>${addBtn}</div>
                ${cards ? `<div class="card-grid">${cards}</div>` : '<div class="empty-state"><span class="material-icons-outlined">work_off</span><h3>No jobs yet</h3><p>Create your first job to get started</p></div>'}
            </div>
        `;
    } catch (e) {
        area.innerHTML = `<div class="empty-state"><p>${e.message}</p></div>`;
    }
}

async function openCreateJobModal() {
    let ciRes;
    try {
        ciRes = await api.getCompanyItems();
    } catch (e) {
        showToast('Load company items first', 'error');
        return;
    }
    const companyItems = ciRes.data || [];
    let itemOptions = companyItems.map(ci =>
        `<option value="${ci.id}">${ci.itemName} ${ci.sizeDescription ? '(' + ci.sizeDescription + ')' : ''} - SubCon: ${formatAmount(ci.subcontractorCost)}</option>`
    ).join('');

    openModal('Create Job', `
        <div class="form-row">
            <div class="form-group"><label>Site Name *</label><input type="text" id="job-site" placeholder="Site name"></div>
            <div class="form-group"><label>Client</label><input type="text" id="job-client" placeholder="Client name"></div>
        </div>
        <div class="form-group"><label>Description</label><textarea id="job-desc" placeholder="Job description"></textarea></div>
        <div class="form-row">
            <div class="form-group"><label>Start Date</label><input type="date" id="job-start"></div>
            <div class="form-group"><label>End Date</label><input type="date" id="job-end"></div>
        </div>
        <div class="form-section mt-2">
            <h3><span class="material-icons-outlined">inventory_2</span> Items</h3>
            <div id="job-items-list"></div>
            <button class="btn btn-secondary btn-sm mt-1" onclick="addJobItemRow()">
                <span class="material-icons-outlined">add</span> Add Item
            </button>
        </div>
        <div class="modal-footer">
            <button class="btn btn-secondary" onclick="closeModal()">Cancel</button>
            <button class="btn btn-primary" onclick="submitCreateJob()">Create Job</button>
        </div>
    `);

    // Store items for the select
    window._jobCompanyItems = companyItems;
    window._jobItemOptions = itemOptions;
    addJobItemRow();
}

function addJobItemRow() {
    const list = document.getElementById('job-items-list');
    const idx = list.children.length;
    const row = document.createElement('div');
    row.className = 'form-row items-center';
    row.innerHTML = `
        <div class="form-group" style="flex:3"><select id="job-item-${idx}">${window._jobItemOptions}</select></div>
        <div class="form-group" style="flex:1"><input type="number" id="job-qty-${idx}" placeholder="Qty" min="1" value="1"></div>
        <button class="btn btn-ghost btn-sm" onclick="this.parentElement.remove()"><span class="material-icons-outlined">close</span></button>
    `;
    list.appendChild(row);
}

async function submitCreateJob() {
    const list = document.getElementById('job-items-list');
    const items = [];
    for (let i = 0; i < list.children.length; i++) {
        const sel = document.getElementById(`job-item-${i}`);
        const qty = document.getElementById(`job-qty-${i}`);
        if (sel && qty) {
            items.push({ companyItemId: parseInt(sel.value), quantity: parseInt(qty.value) });
        }
    }

    try {
        await api.createJob({
            siteName: document.getElementById('job-site').value,
            client: document.getElementById('job-client').value,
            description: document.getElementById('job-desc').value,
            startDate: document.getElementById('job-start').value || null,
            endDate: document.getElementById('job-end').value || null,
            items
        });
        showToast('Job created', 'success');
        closeModal();
        renderJobsPage();
    } catch (e) { showToast(e.message, 'error'); }
}

async function viewJobDetail(jobId) {
    const area = document.getElementById('content-area');
    area.innerHTML = '<div class="spinner"></div>';

    try {
        const res = await api.getJob(jobId);
        const job = res.data;

        let scRes;
        try { scRes = await api.getSubContractors(); } catch (e) { scRes = { data: [] }; }
        const subContractors = scRes.data || [];
        const scOptions = subContractors.map(sc => `<option value="${sc.id}">${sc.name}</option>`).join('');

        let itemsHtml = '';
        (job.items || []).forEach(item => {
            let totalAssigned = 0;
            let assignmentCards = '';
            (item.assignments || []).forEach(a => {
                totalAssigned += a.assignedQuantity;
                const pct = a.assignedQuantity > 0 ? Math.min(100, Math.round((a.completedQuantity / a.assignedQuantity) * 100)) : 0;
                const statusBadge = a.status === 'COMPLETED' ? 'badge-completed' : 'badge-in-progress';

                let progressBtns = '';
                if (a.status !== 'COMPLETED' && hasPermission('JOBS', 'edit')) {
                    progressBtns = `
                        <div class="flex gap-2 mt-1">
                            <input type="number" id="prog-${a.id}" placeholder="Qty" min="1" style="width:80px;padding:0.3rem 0.5rem;background:var(--bg-input);border:1px solid var(--border);border-radius:var(--radius-xs);color:var(--text-primary)">
                            <button class="btn btn-sm btn-secondary" onclick="updateAssignmentProgress(${a.id})">Update</button>
                            <button class="btn btn-sm btn-success" onclick="completeAssignment(${a.id}, ${jobId})">Complete</button>
                        </div>
                    `;
                }

                assignmentCards += `
                    <div class="assignment-card">
                        <div class="assignment-header">
                            <strong>${a.subContractorName}</strong>
                            <span class="badge ${statusBadge}">${a.status}</span>
                        </div>
                        <div class="assignment-info">
                            <span>Assigned: <strong>${a.assignedQuantity}</strong></span>
                            <span>Completed: <strong>${a.completedQuantity}</strong></span>
                        </div>
                        <div class="progress-bar-container"><div class="progress-bar" style="width:${pct}%"></div></div>
                        <div class="progress-info"><span>${pct}% complete</span><span>${a.completedQuantity}/${a.assignedQuantity}</span></div>
                        ${progressBtns}
                    </div>
                `;
            });

            const remaining = item.quantity - totalAssigned;
            let assignBtn = '';
            if (remaining > 0 && hasPermission('JOBS', 'edit')) {
                assignBtn = `
                    <div class="flex gap-2 items-center mt-1">
                        <select id="assign-sc-${item.id}" style="padding:0.3rem;background:var(--bg-input);border:1px solid var(--border);border-radius:var(--radius-xs);color:var(--text-primary)">${scOptions}</select>
                        <input type="number" id="assign-qty-${item.id}" placeholder="Qty" max="${remaining}" min="1" value="${remaining}" style="width:80px;padding:0.3rem;background:var(--bg-input);border:1px solid var(--border);border-radius:var(--radius-xs);color:var(--text-primary)">
                        <button class="btn btn-sm btn-primary" onclick="assignItemToSC(${item.id}, ${jobId})">Assign</button>
                    </div>
                `;
            }

            itemsHtml += `
                <div class="card mb-2">
                    <div class="flex justify-between items-center mb-1">
                        <div>
                            <h3 class="fw-700">${item.itemName} ${item.sizeDescription ? '(' + item.sizeDescription + ')' : ''}</h3>
                            <span class="text-sm text-muted">Qty: ${item.quantity} | Client: ${formatAmount(item.clientCost)} | SubCon: ${formatAmount(item.subcontractorCost)}</span>
                        </div>
                        <span class="text-sm">${remaining > 0 ? `<span class="badge badge-warning">${remaining} unassigned</span>` : '<span class="badge badge-completed">All assigned</span>'}</span>
                    </div>
                    ${assignmentCards}
                    ${assignBtn}
                </div>
            `;
        });

        area.innerHTML = `
            <div class="section">
                <div class="flex gap-3 items-center mb-2">
                    <button class="btn btn-ghost" onclick="renderJobsPage()">
                        <span class="material-icons-outlined">arrow_back</span>
                    </button>
                    <div>
                        <h2 class="fw-700">${job.siteName}</h2>
                        <span class="text-sm text-muted">${job.client || ''} | ${formatDate(job.startDate)} - ${formatDate(job.endDate)}</span>
                    </div>
                    <span class="badge ${job.status === 'COMPLETED' ? 'badge-completed' : 'badge-active'}" style="margin-left:auto">${job.status}</span>
                </div>
                ${job.description ? `<p class="text-muted mb-2">${job.description}</p>` : ''}
            </div>
            <div class="section">
                <h2 class="fw-700 mb-1">Items & Assignments</h2>
                ${itemsHtml || '<div class="empty-state"><p>No items in this job</p></div>'}
            </div>
        `;
    } catch (e) {
        area.innerHTML = `<div class="empty-state"><p>${e.message}</p></div>`;
    }
}

async function assignItemToSC(jobItemId, jobId) {
    const scId = document.getElementById(`assign-sc-${jobItemId}`).value;
    const qty = document.getElementById(`assign-qty-${jobItemId}`).value;
    try {
        await api.assignItem({ jobItemId, subContractorId: parseInt(scId), quantity: parseInt(qty) });
        showToast('Item assigned', 'success');
        viewJobDetail(jobId);
    } catch (e) { showToast(e.message, 'error'); }
}

async function updateAssignmentProgress(assignmentId) {
    const qty = document.getElementById(`prog-${assignmentId}`).value;
    if (!qty || qty <= 0) return showToast('Enter quantity', 'error');
    try {
        await api.updateProgress(assignmentId, { quantityCompleted: parseInt(qty) });
        showToast('Progress updated', 'success');
        // Refresh if on job detail
        const backBtn = document.querySelector('.btn-ghost[onclick*="renderJobsPage"]');
        if (backBtn) {
            // Re-render current job - find job id from URL-like breadcrumb
            setTimeout(() => navigateTo('jobs'), 0);
        }
    } catch (e) { showToast(e.message, 'error'); }
}

async function completeAssignment(assignmentId, jobId) {
    if (!confirm('Mark this assignment as complete?')) return;
    try {
        await api.completeAssignment(assignmentId);
        showToast('Assignment completed', 'success');
        viewJobDetail(jobId);
    } catch (e) { showToast(e.message, 'error'); }
}

// ==========================================
// SUB BILLS PAGE
// ==========================================
async function renderSubBillsPage() {
    const area = document.getElementById('content-area');
    try {
        let scRes;
        try { scRes = await api.getSubContractors(); } catch (e) { scRes = { data: [] }; }
        const scs = scRes.data || [];

        let scOptions = scs.map(sc => `<option value="${sc.id}">${sc.name}</option>`).join('');

        area.innerHTML = `
            <div class="section">
                <div class="section-header"><h2>Sub Bill Generator</h2></div>
                <div class="card">
                    <div class="form-row">
                        <div class="form-group"><label>Sub Contractor</label><select id="bill-sc">${scOptions}</select></div>
                        <div class="form-group"><label>End Date</label><input type="date" id="bill-end-date"></div>
                    </div>
                    <div class="btn-group">
                        <button class="btn btn-primary" onclick="previewSubBill()">
                            <span class="material-icons-outlined">preview</span> Preview Bill
                        </button>
                        <button class="btn btn-secondary" onclick="viewBillHistory()">
                            <span class="material-icons-outlined">history</span> Bill History
                        </button>
                    </div>
                </div>
            </div>
            <div id="bill-preview-area"></div>
        `;
    } catch (e) {
        area.innerHTML = `<div class="empty-state"><p>${e.message}</p></div>`;
    }
}

async function previewSubBill() {
    const scId = document.getElementById('bill-sc').value;
    const endDate = document.getElementById('bill-end-date').value;
    if (!scId) return showToast('Select a sub contractor', 'error');

    const previewArea = document.getElementById('bill-preview-area');
    previewArea.innerHTML = '<div class="spinner"></div>';

    try {
        const res = await api.previewBill(scId, endDate || null);
        const bill = res.data;
        previewArea.innerHTML = renderBillHtml(bill, true);
    } catch (e) {
        previewArea.innerHTML = `<div class="empty-state"><p>${e.message}</p></div>`;
    }
}

function renderBillHtml(bill, showActions) {
    let siteRows = '';
    (bill.siteGroups || []).forEach(group => {
        siteRows += `<tr class="site-header"><td colspan="4"><strong>${group.siteName}</strong></td></tr>`;
        (group.items || []).forEach(item => {
            siteRows += `<tr>
                <td>${item.itemName}</td>
                <td style="text-align:right">${item.quantity}</td>
                <td style="text-align:right">${formatAmount(item.amountPerItem)}</td>
                <td style="text-align:right">${formatAmount(item.totalAmount)}</td>
            </tr>`;
        });
    });

    if (!siteRows) {
        siteRows = '<tr><td colspan="4" class="text-center text-muted">No completed items in this period</td></tr>';
    }

    let advanceRows = '';
    (bill.advances || []).forEach(adv => {
        advanceRows += `<div class="bill-advance-item">
            <span>${formatDate(adv.paymentDate)}</span>
            <span>${formatAmount(adv.amount)}</span>
        </div>`;
    });

    let actionsHtml = '';
    if (showActions && hasPermission('SUB_BILL', 'add')) {
        actionsHtml = `
            <div class="no-print flex gap-2 mt-2" style="justify-content:center">
                <div class="form-group" style="margin:0;max-width:200px">
                    <input type="number" id="partial-payment" placeholder="Partial Payment (Rs.)" step="0.01"
                        style="padding:0.5rem;background:var(--bg-input);border:1px solid var(--border);border-radius:var(--radius-xs);color:var(--text-primary);width:100%">
                </div>
                <button class="btn btn-success" onclick="finalizeBill(${bill.subContractorId})">
                    <span class="material-icons-outlined">check_circle</span> Finalize Bill
                </button>
                <button class="btn btn-secondary" onclick="window.print()">
                    <span class="material-icons-outlined">print</span> Print
                </button>
            </div>
        `;
    }

    const pastBalanceLabel = bill.pastBillBalance < 0 ? 'From Past Bill (Owed)' : 'From Past Bill (Credit)';

    return `
        <div class="bill-container">
            <h2>SUB CONTRACTOR BILL</h2>
            <p class="bill-subtitle">${bill.finalized ? 'FINALIZED' : 'PREVIEW'}</p>
            <div class="bill-info-grid">
                <span><strong>Sub Contractor:</strong> ${bill.subContractorName}</span>
                <span><strong>Bill Period:</strong> ${formatDate(bill.startDate)} to ${formatDate(bill.endDate)}</span>
                ${bill.finalizedDate ? `<span><strong>Finalized:</strong> ${formatDate(bill.finalizedDate)}</span>` : ''}
            </div>
            <table class="bill-table">
                <thead><tr><th>Item</th><th style="text-align:right">Qty</th><th style="text-align:right">Amount/Item (Rs.)</th><th style="text-align:right">Amount (Rs.)</th></tr></thead>
                <tbody>
                    ${siteRows}
                    <tr class="total-row">
                        <td colspan="3" style="text-align:right"><strong>Total</strong></td>
                        <td style="text-align:right"><strong>${formatAmount(bill.totalAmount)}</strong></td>
                    </tr>
                </tbody>
            </table>

            <div class="bill-summary">
                ${advanceRows ? `
                    <div class="bill-summary-row"><span class="label">Advance Payments:</span><span class="value"></span></div>
                    ${advanceRows}
                    <div class="bill-summary-row"><span class="label"><strong>Total Advance</strong></span><span class="value"><strong>${formatAmount(bill.totalAdvance)}</strong></span></div>
                ` : ''}
                ${bill.pastBillBalance && bill.pastBillBalance !== 0 ? `
                    <div class="bill-summary-row"><span class="label">${pastBalanceLabel}</span><span class="value">${formatAmount(Math.abs(bill.pastBillBalance))}</span></div>
                ` : ''}
                ${bill.partialPayment && bill.partialPayment > 0 ? `
                    <div class="bill-summary-row"><span class="label">Partial Payment</span><span class="value">${formatAmount(bill.partialPayment)}</span></div>
                ` : ''}
                <div class="bill-summary-row total">
                    <span class="label">Payable Amount</span>
                    <span class="value">${formatAmount(bill.payableAmount)}</span>
                </div>
            </div>
            ${actionsHtml}
        </div>
    `;
}

async function finalizeBill(scId) {
    if (!confirm('Are you sure you want to finalize this bill? This action cannot be undone.')) return;
    const endDate = document.getElementById('bill-end-date').value;
    const partialPayment = document.getElementById('partial-payment')?.value;

    try {
        const res = await api.finalizeBill(scId, endDate || null, partialPayment || null);
        const bill = res.data;
        showToast('Bill finalized successfully!', 'success');
        document.getElementById('bill-preview-area').innerHTML = renderBillHtml(bill, false);
    } catch (e) { showToast(e.message, 'error'); }
}

async function viewBillHistory() {
    const scId = document.getElementById('bill-sc').value;
    if (!scId) return showToast('Select a sub contractor', 'error');

    const previewArea = document.getElementById('bill-preview-area');
    previewArea.innerHTML = '<div class="spinner"></div>';

    try {
        const res = await api.getBillHistory(scId);
        const bills = res.data || [];

        if (bills.length === 0) {
            previewArea.innerHTML = '<div class="empty-state"><h3>No finalized bills</h3></div>';
            return;
        }

        let rows = '';
        bills.forEach(b => {
            rows += `<tr style="cursor:pointer" onclick="viewBillDetail(${b.id})">
                <td>${formatDate(b.startDate)}</td>
                <td>${formatDate(b.endDate)}</td>
                <td class="amount">${formatAmount(b.totalAmount)}</td>
                <td class="amount">${formatAmount(b.totalAdvance)}</td>
                <td class="amount fw-700">${formatAmount(b.payableAmount)}</td>
                <td>${b.finalized ? '<span class="badge badge-completed">Finalized</span>' : '<span class="badge badge-warning">Draft</span>'}</td>
            </tr>`;
        });

        previewArea.innerHTML = `
            <div class="section mt-2">
                <h2 class="fw-700 mb-1">Bill History</h2>
                <div class="table-container">
                    <table class="data-table">
                        <thead><tr><th>Start</th><th>End</th><th>Total</th><th>Advance</th><th>Payable</th><th>Status</th></tr></thead>
                        <tbody>${rows}</tbody>
                    </table>
                </div>
            </div>
        `;
    } catch (e) { previewArea.innerHTML = `<div class="empty-state"><p>${e.message}</p></div>`; }
}

async function viewBillDetail(billId) {
    const previewArea = document.getElementById('bill-preview-area');
    previewArea.innerHTML = '<div class="spinner"></div>';
    try {
        const res = await api.getBill(billId);
        previewArea.innerHTML = renderBillHtml(res.data, false);
    } catch (e) { previewArea.innerHTML = `<div class="empty-state"><p>${e.message}</p></div>`; }
}
