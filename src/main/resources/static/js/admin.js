// Placement Administrator (TPO) Dashboard Controller

let allStudents = [];

document.addEventListener('DOMContentLoaded', async () => {
    const user = App.requireRole('ADMIN');
    if (!user) return;

    App.setupHeader();
    setupTabs();

    await loadAdminAnalytics();
    await loadStudentDirectory();
    await loadCompaniesAndJobs();
});

function setupTabs() {
    const tabBtns = document.querySelectorAll('.tab-btn');
    tabBtns.forEach(btn => {
        btn.addEventListener('click', () => {
            tabBtns.forEach(b => b.classList.remove('active'));
            document.querySelectorAll('.tab-content').forEach(c => c.classList.remove('active'));

            btn.classList.add('active');
            const target = document.getElementById(btn.dataset.tab);
            if (target) target.classList.add('active');
        });
    });
}

// 1. Load Admin KPI Analytics
async function loadAdminAnalytics() {
    try {
        const res = await fetch('/api/admin/stats');
        const stats = await res.json();

        document.getElementById('statTotalStudents').innerText = stats.totalStudents;
        document.getElementById('statPlacementRate').innerText = `${stats.placementRate}%`;
        document.getElementById('statPlacedCount').innerText = `${stats.placedStudents} Placed`;
        document.getElementById('statAvgPackage').innerText = `${stats.averagePackage} LPA`;
        document.getElementById('statHighestPackage').innerText = `${stats.highestPackage} LPA`;
        document.getElementById('statTotalCompanies').innerText = stats.totalCompanies;
        document.getElementById('statActiveJobs').innerText = stats.activeJobs;
        document.getElementById('statTotalApplications').innerText = stats.totalApplications;

        // Render Branch Breakdown
        const branchContainer = document.getElementById('branchStatsContainer');
        if (branchContainer) {
            branchContainer.innerHTML = (stats.branchWiseStats || []).map(b => `
                <div style="background:white; padding:1.25rem; border-radius:var(--radius-md); border:1px solid var(--border); box-shadow:var(--shadow-sm); margin-bottom:1rem;">
                    <div style="display:flex; justify-content:space-between; align-items:center;">
                        <h4 style="font-weight:700; font-size:1.05rem;">${b.branch}</h4>
                        <span class="badge ${b.placementRate >= 70 ? 'badge-success' : 'badge-warning'}">${b.placementRate}% Placed</span>
                    </div>
                    <div style="font-size:0.85rem; color:var(--text-muted); margin:0.35rem 0;">
                        ${b.placed} placed out of ${b.total} students
                    </div>
                    <div class="progress-bar-bg" style="height:10px;">
                        <div class="progress-bar-fill" style="width:${b.placementRate}%; background:${b.placementRate >= 70 ? 'var(--success)' : 'var(--warning)'};"></div>
                    </div>
                </div>
            `).join('');
        }

    } catch (err) {
        console.error(err);
        App.showToast(err.message, 'danger');
    }
}

// 2. Student Directory
async function loadStudentDirectory() {
    const tableBody = document.getElementById('studentTableBody');
    try {
        const res = await fetch('/api/students');
        allStudents = await res.json();
        renderStudents(allStudents);
    } catch (err) {
        tableBody.innerHTML = `<tr><td colspan="7" class="text-danger">${err.message}</td></tr>`;
    }
}

function renderStudents(list) {
    const tableBody = document.getElementById('studentTableBody');
    if (list.length === 0) {
        tableBody.innerHTML = '<tr><td colspan="7" class="text-muted" style="text-align:center; padding: 2rem;">No students found matching filters.</td></tr>';
        return;
    }

    tableBody.innerHTML = list.map(s => {
        let statusBadge = 'badge-info';
        if (s.placementStatus === 'PLACED') statusBadge = 'badge-success';
        else if (s.placementStatus === 'IN_PROCESS') statusBadge = 'badge-warning';

        return `
            <tr>
                <td><strong>${s.name}</strong><div style="font-size:0.75rem; color:var(--text-muted);">${s.email}</div></td>
                <td>${s.rollNumber || 'N/A'}</td>
                <td>${s.branch}</td>
                <td><strong>${s.cgpa}</strong></td>
                <td>
                    <div class="skills-wrap" style="max-width:240px; margin:0;">
                        ${(s.skills || '').split(',').slice(0, 3).map(sk => `<span class="skill-chip">${sk.trim()}</span>`).join('')}
                    </div>
                </td>
                <td>
                    <span class="badge ${statusBadge}">${s.placementStatus}</span>
                    ${s.selectedCompany ? `<div style="font-size:0.75rem; font-weight:600; color:var(--success); margin-top:0.2rem;">${s.selectedCompany} (${s.packageLpa} LPA)</div>` : ''}
                </td>
                <td>
                    <button onclick="editPlacementStatus(${s.id})" class="btn btn-secondary btn-sm">Update Status</button>
                </td>
            </tr>
        `;
    }).join('');
}

function filterStudentDirectory() {
    const q = document.getElementById('studentSearch').value.toLowerCase().trim();
    const branch = document.getElementById('studentBranchFilter').value;
    const status = document.getElementById('studentStatusFilter').value;

    let filtered = allStudents.filter(s => {
        const matchesQuery = !q || s.name.toLowerCase().includes(q) ||
            s.email.toLowerCase().includes(q) ||
            (s.skills && s.skills.toLowerCase().includes(q));

        const matchesBranch = branch === 'ALL' || s.branch.equalsIgnoreCase(branch);
        const matchesStatus = status === 'ALL' || s.placementStatus.equalsIgnoreCase(status);

        return matchesQuery && matchesBranch && matchesStatus;
    });

    renderStudents(filtered);
}

// 3. Edit Student Placement Status
async function editPlacementStatus(studentId) {
    const s = allStudents.find(item => item.id === studentId);
    if (!s) return;

    const newStatus = prompt(`Update Placement Status for ${s.name} (PLACED, IN_PROCESS, NOT_PLACED):`, s.placementStatus);
    if (!newStatus) return;

    let company = s.selectedCompany;
    let pkg = s.packageLpa;

    if (newStatus.toUpperCase() === 'PLACED') {
        company = prompt('Enter Placed Company Name:', s.selectedCompany || 'Google');
        pkg = parseFloat(prompt('Enter Package in LPA:', s.packageLpa || '12.0')) || 0;
    }

    try {
        const res = await fetch(`/api/students/${studentId}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                placementStatus: newStatus.toUpperCase(),
                selectedCompany: company,
                packageLpa: pkg
            })
        });

        if (!res.ok) throw new Error('Failed to update student profile');

        App.showToast('Student placement record updated!', 'success');
        await loadStudentDirectory();
        await loadAdminAnalytics();
    } catch (err) {
        App.showToast(err.message, 'danger');
    }
}

// 4. Companies & Jobs Overview
async function loadCompaniesAndJobs() {
    const cTableBody = document.getElementById('companiesTableBody');
    const jTableBody = document.getElementById('allJobsTableBody');

    try {
        const cRes = await fetch('/api/companies');
        const companies = await cRes.json();
        cTableBody.innerHTML = companies.map(c => `
            <tr>
                <td><strong>${c.name}</strong></td>
                <td>${c.industry || 'IT'}</td>
                <td>${c.location || 'India'}</td>
                <td>${c.recruiterEmail}</td>
                <td><a href="${c.website || '#'}" target="_blank" style="color:var(--primary);">${c.website || 'Website'}</a></td>
            </tr>
        `).join('');

        const jRes = await fetch('/api/jobs');
        const jobs = await jRes.json();
        jTableBody.innerHTML = jobs.map(j => `
            <tr>
                <td><strong>${j.title}</strong></td>
                <td>${j.company ? j.company.name : ''}</td>
                <td>${j.salary ? j.salary + ' LPA' : 'Competitive'}</td>
                <td>Min ${j.minimumCgpa}</td>
                <td>${j.eligibleBranches}</td>
                <td><span class="badge ${j.active ? 'badge-success' : 'badge-danger'}">${j.active ? 'Active' : 'Closed'}</span></td>
            </tr>
        `).join('');

    } catch (err) {
        console.error(err);
    }
}

// 5. Seed / Reset Sample Demo Data
async function resetSampleData() {
    if (!confirm('This will populate or restore realistic mock student, job, company, and assessment data. Proceed?')) return;
    try {
        const res = await fetch('/api/admin/seed-sample-data', { method: 'POST' });
        const data = await res.json();
        App.showToast(data.message, 'success');
        await loadAdminAnalytics();
        await loadStudentDirectory();
        await loadCompaniesAndJobs();
    } catch (err) {
        App.showToast(err.message, 'danger');
    }
}

window.filterStudentDirectory = filterStudentDirectory;
window.editPlacementStatus = editPlacementStatus;
window.resetSampleData = resetSampleData;
