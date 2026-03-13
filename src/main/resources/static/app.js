const API_BASE = 'http://localhost:8080/api/policies';

// DOM Elements
const policyForm = document.getElementById('policyForm');
const policiesTableBody = document.getElementById('policiesTableBody');
const searchName = document.getElementById('searchName');
const searchBtn = document.getElementById('searchBtn');
const filterStatus = document.getElementById('filterStatus');
const clearFiltersBtn = document.getElementById('clearFiltersBtn');
const editModal = new bootstrap.Modal(document.getElementById('editModal'));
const editPolicyForm = document.getElementById('editPolicyForm');
const updateBtn = document.getElementById('updateBtn');

// Load all policies on page load
document.addEventListener('DOMContentLoaded', loadPolicies);

// Event Listeners
policyForm.addEventListener('submit', handleCreatePolicy);
searchBtn.addEventListener('click', handleSearch);
searchName.addEventListener('keypress', function(e) {
    if (e.key === 'Enter') {
        handleSearch();
    }
});
filterStatus.addEventListener('change', handleFilter);
clearFiltersBtn.addEventListener('click', clearFilters);
updateBtn.addEventListener('click', handleUpdatePolicy);

// Functions
async function loadPolicies() {
    try {
        showLoading(true);
        const response = await fetch(API_BASE);
        const policies = await response.json();
        displayPolicies(policies);
    } catch (error) {
        console.error('Error loading policies:', error);
        showAlert('Error loading policies', 'danger');
    } finally {
        showLoading(false);
    }
}

function displayPolicies(policies) {
    policiesTableBody.innerHTML = '';
    if (policies.length === 0) {
        const emptyRow = document.createElement('tr');
        emptyRow.innerHTML = '<td colspan="9" class="text-center text-muted">No policies found</td>';
        policiesTableBody.appendChild(emptyRow);
        return;
    }

    policies.forEach(policy => {
        const row = createPolicyRow(policy);
        policiesTableBody.appendChild(row);
    });
}

function createPolicyRow(policy) {
    const row = document.createElement('tr');

    // Check if policy is expired based on end date
    const endDate = new Date(policy.endDate);
    const today = new Date();
    const isExpired = endDate < today || policy.status === 'EXPIRED';

    if (isExpired) {
        row.classList.add('expired-row');
    }

    row.innerHTML = `
        <td>${policy.id}</td>
        <td>${policy.policyHolderName}</td>
        <td>${policy.policyType}</td>
        <td>$${policy.premiumAmount}</td>
        <td>${formatDate(policy.startDate)}</td>
        <td>${formatDate(policy.endDate)}</td>
        <td><span class="badge bg-${getStatusBadgeClass(policy.status)}">${policy.status}</span></td>
        <td>${formatDateTime(policy.createdDateTime)}</td>
        <td>
            <button class="btn btn-sm btn-warning" onclick="editPolicy(${policy.id})">Edit</button>
            <button class="btn btn-sm btn-danger" onclick="deletePolicy(${policy.id})">Delete</button>
        </td>
    `;
    return row;
}

function getStatusBadgeClass(status) {
    switch (status) {
        case 'ACTIVE': return 'success';
        case 'EXPIRED': return 'danger';
        case 'CANCELLED': return 'secondary';
        default: return 'primary';
    }
}

function formatDate(dateString) {
    const date = new Date(dateString);
    return date.toLocaleDateString();
}

function formatDateTime(dateTimeString) {
    const date = new Date(dateTimeString);
    return date.toLocaleString();
}

async function handleCreatePolicy(e) {
    e.preventDefault();

    const startDate = new Date(document.getElementById('startDate').value);
    const endDate = new Date(document.getElementById('endDate').value);
    const today = new Date();

    // Client-side validation
    if (startDate >= endDate) {
        showAlert('Start date must be before end date', 'danger');
        return;
    }

    if (endDate < today) {
        if (!confirm('The end date is in the past. The policy will be marked as EXPIRED. Continue?')) {
            return;
        }
    }

    const policyData = {
        policyHolderName: document.getElementById('policyHolderName').value.trim(),
        policyType: document.getElementById('policyType').value,
        premiumAmount: parseFloat(document.getElementById('premiumAmount').value),
        startDate: document.getElementById('startDate').value,
        endDate: document.getElementById('endDate').value
    };

    // Show loading state
    const submitBtn = e.target.querySelector('button[type="submit"]');
    const originalText = submitBtn.textContent;
    submitBtn.textContent = 'Creating...';
    submitBtn.disabled = true;

    try {
        const response = await fetch(API_BASE, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(policyData)
        });

        if (response.ok) {
            showAlert('Policy created successfully', 'success');
            policyForm.reset();
            loadPolicies();
        } else {
            const error = await response.text();
            showAlert(error || 'Error creating policy', 'danger');
        }
    } catch (error) {
        console.error('Error creating policy:', error);
        showAlert('Error creating policy', 'danger');
    } finally {
        submitBtn.textContent = originalText;
        submitBtn.disabled = false;
    }
}

async function handleSearch() {
    const name = searchName.value.trim();
    const status = filterStatus.value;

    let url = API_BASE;
    const params = new URLSearchParams();

    if (name) {
        params.append('name', name);
        url += '/search';
    }

    if (status) {
        if (name) {
            // If both search and filter are applied, we need to handle this differently
            // For now, prioritize search and then filter client-side
            url += '?' + params.toString();
            try {
                showLoading(true);
                const response = await fetch(url);
                let policies = await response.json();
                if (status) {
                    policies = policies.filter(policy => policy.status === status);
                }
                displayPolicies(policies);
            } catch (error) {
                console.error('Error searching policies:', error);
                showAlert('Error searching policies', 'danger');
            } finally {
                showLoading(false);
            }
            return;
        } else {
            params.append('status', status);
            url += '/filter';
        }
    }

    if (params.toString()) {
        url += '?' + params.toString();
    }

    try {
        showLoading(true);
        const response = await fetch(url);
        const policies = await response.json();
        displayPolicies(policies);
    } catch (error) {
        console.error('Error searching/filtering policies:', error);
        showAlert('Error searching/filtering policies', 'danger');
    } finally {
        showLoading(false);
    }
}

async function handleFilter() {
    // Reuse the search function since it handles both search and filter
    await handleSearch();
}

function clearFilters() {
    searchName.value = '';
    filterStatus.value = '';
    loadPolicies();
}

async function editPolicy(id) {
    try {
        const response = await fetch(`${API_BASE}/${id}`);
        const policy = await response.json();

        document.getElementById('editPolicyId').value = policy.id;
        document.getElementById('editPolicyHolderName').value = policy.policyHolderName;
        document.getElementById('editPolicyType').value = policy.policyType;
        document.getElementById('editPremiumAmount').value = policy.premiumAmount;
        document.getElementById('editStartDate').value = policy.startDate;
        document.getElementById('editEndDate').value = policy.endDate;
        document.getElementById('editStatus').value = policy.status;

        editModal.show();
    } catch (error) {
        console.error('Error loading policy for edit:', error);
        showAlert('Error loading policy', 'danger');
    }
}

async function handleUpdatePolicy() {
    const startDate = new Date(document.getElementById('editStartDate').value);
    const endDate = new Date(document.getElementById('editEndDate').value);

    // Client-side validation
    if (startDate >= endDate) {
        showAlert('Start date must be before end date', 'danger');
        return;
    }

    const id = document.getElementById('editPolicyId').value;
    const policyData = {
        policyHolderName: document.getElementById('editPolicyHolderName').value.trim(),
        policyType: document.getElementById('editPolicyType').value,
        premiumAmount: parseFloat(document.getElementById('editPremiumAmount').value),
        startDate: document.getElementById('editStartDate').value,
        endDate: document.getElementById('editEndDate').value,
        status: document.getElementById('editStatus').value
    };

    // Show loading state
    updateBtn.textContent = 'Updating...';
    updateBtn.disabled = true;

    try {
        const response = await fetch(`${API_BASE}/${id}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(policyData)
        });

        if (response.ok) {
            showAlert('Policy updated successfully', 'success');
            editModal.hide();
            loadPolicies();
        } else {
            const error = await response.text();
            showAlert(error || 'Error updating policy', 'danger');
        }
    } catch (error) {
        console.error('Error updating policy:', error);
        showAlert('Error updating policy', 'danger');
    } finally {
        updateBtn.textContent = 'Update';
        updateBtn.disabled = false;
    }
}

async function deletePolicy(id) {
    if (!confirm('Are you sure you want to delete this policy?')) {
        return;
    }

    try {
        const response = await fetch(`${API_BASE}/${id}`, {
            method: 'DELETE'
        });

        if (response.ok) {
            showAlert('Policy deleted successfully', 'success');
            loadPolicies();
        } else {
            showAlert('Error deleting policy', 'danger');
        }
    } catch (error) {
        console.error('Error deleting policy:', error);
        showAlert('Error deleting policy', 'danger');
    }
}

function showAlert(message, type) {
    const alertDiv = document.createElement('div');
    alertDiv.className = `alert alert-${type} alert-dismissible fade show position-fixed`;
    alertDiv.style.cssText = 'top: 20px; right: 20px; z-index: 9999; min-width: 300px;';
    alertDiv.innerHTML = `
        ${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    `;
    document.body.appendChild(alertDiv);

    setTimeout(() => {
        alertDiv.remove();
    }, 5000);
}

function showLoading(show) {
    let loadingIndicator = document.getElementById('loadingIndicator');
    if (!loadingIndicator) {
        loadingIndicator = document.createElement('div');
        loadingIndicator.id = 'loadingIndicator';
        loadingIndicator.className = 'text-center my-3';
        loadingIndicator.innerHTML = '<div class="spinner-border text-primary" role="status"><span class="visually-hidden">Loading...</span></div>';
        document.querySelector('.table-responsive').parentNode.insertBefore(loadingIndicator, document.querySelector('.table-responsive'));
    }
    loadingIndicator.style.display = show ? 'block' : 'none';
}