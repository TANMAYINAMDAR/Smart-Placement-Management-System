// Recruiter Dashboard Controller

let currentCompany = null;
let companyJobs = [];
let allApplicants = [];
let activeApplicationIdForInterview = null;
let activeInterviewIdForDecision = null;

document.addEventListener('DOMContentLoaded', async () => {
    const user = App.requireRole('RECRUITER');
    if (!user) return;

    App.setupHeader();
    setupTabs();

    await loadCompanyProfile(user.email);
    await loadCompanyJobs();
    await loadCompanyApplications();
    await loadCompanyInterviews();

    // Bind Post Job Form
    const postJobForm = document.getElementById('postJobForm');
    if (postJobForm) {
        postJobForm.addEventListener('submit', handlePostJob);
    }

    // Bind Schedule Interview Form
    const scheduleForm = document.getElementById('scheduleInterviewForm');
    if (scheduleForm) {
        scheduleForm.addEventListener('submit', handleScheduleInterview);
    }

    // Bind Interview Decision Form
    const decisionForm = document.getElementById('interviewDecisionForm');
    if (decisionForm) {
        decisionForm.addEventListener('submit', handleRecordDecision);
    }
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

// 1. Company Profile
async function loadCompanyProfile(email) {
    try {
        const res = await fetch(`/api/companies/recruiter/${encodeURIComponent(email)}`);
        if (!res.ok) throw new Error('Could not load company profile');
        currentCompany = await res.json();

        document.getElementById('companyNameDisplay').innerText = currentCompany.name;
        document.getElementById('companyMetaDisplay').innerText = `${currentCompany.industry} • ${currentCompany.location}`;
    } catch (err) {
        console.error(err);
        App.showToast(err.message, 'danger');
    }
}

// 2. Company Jobs
async function loadCompanyJobs() {
    if (!currentCompany) return;
    const tableBody = document.getElementById('jobsTableBody');
    try {
        const res = await fetch(`/api/jobs/company/${currentCompany.id}`);
        companyJobs = await res.json();

        document.getElementById('statActiveJobs').innerText = companyJobs.length;

        // Populate job filter dropdown in applicant tab
        const jobFilterSelect = document.getElementById('applicantJobFilter');
        if (jobFilterSelect) {
            jobFilterSelect.innerHTML = '<option value="ALL">All Company Positions</option>';
            companyJobs.forEach(j => {
                jobFilterSelect.innerHTML += `<option value="${j.id}">${j.title}</option>`;
            });
        }

        if (companyJobs.length === 0) {
            tableBody.innerHTML = '<tr><td colspan="7" class="text-muted" style="text-align:center; padding: 2rem;">No jobs posted yet. Click "Post New Job" above.</td></tr>';
            return;
        }

        tableBody.innerHTML = companyJobs.map(job => `
            <tr>
                <td><strong>${job.title}</strong></td>
                <td><span class="badge badge-info">${job.jobType}</span></td>
                <td>${job.salary ? job.salary + ' LPA' : 'Competitive'}</td>
                <td>Min ${job.minimumCgpa}</td>
                <td><div class="skills-wrap" style="margin:0;">${(job.requiredSkills || '').split(',').slice(0, 3).map(s => `<span class="skill-chip">${s.trim()}</span>`).join('')}</div></td>
                <td><span class="badge ${job.active ? 'badge-success' : 'badge-danger'}">${job.active ? 'Active' : 'Closed'}</span></td>
                <td>
                    <button onclick="viewJobRankedApplicants(${job.id})" class="btn btn-secondary btn-sm">View Ranked</button>
                    <button onclick="deleteJob(${job.id})" class="btn btn-danger btn-sm" style="padding:0.25rem 0.5rem;">Delete</button>
                </td>
            </tr>
        `).join('');

    } catch (err) {
        tableBody.innerHTML = `<tr><td colspan="7" class="text-danger">${err.message}</td></tr>`;
    }
}

// 3. Post New Job
async function handlePostJob(e) {
    e.preventDefault();
    if (!currentCompany) return;

    const payload = {
        company: { id: currentCompany.id },
        title: document.getElementById('jobTitle').value.trim(),
        description: document.getElementById('jobDescription').value.trim(),
        jobType: document.getElementById('jobType').value,
        salary: parseFloat(document.getElementById('jobSalary').value) || 0,
        location: document.getElementById('jobLocation').value.trim(),
        minimumCgpa: parseFloat(document.getElementById('jobMinCgpa').value) || 6.0,
        eligibleBranches: document.getElementById('jobEligibleBranches').value.trim(),
        requiredSkills: document.getElementById('jobRequiredSkills').value.trim(),
        applicationDeadline: document.getElementById('jobDeadline').value
    };

    try {
        const res = await fetch('/api/jobs', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });

        if (!res.ok) throw new Error('Failed to post job');

        App.showToast('Job opening posted successfully!', 'success');
        App.closeModal('postJobModal');
        document.getElementById('postJobForm').reset();
        await loadCompanyJobs();
    } catch (err) {
        App.showToast(err.message, 'danger');
    }
}

async function deleteJob(id) {
    if (!confirm('Are you sure you want to delete this job posting?')) return;
    try {
        const res = await fetch(`/api/jobs/${id}`, { method: 'DELETE' });
        if (!res.ok) throw new Error('Failed to delete job');
        App.showToast('Job removed', 'info');
        await loadCompanyJobs();
    } catch (err) {
        App.showToast(err.message, 'danger');
    }
}

// 4. Load Applicants
async function loadCompanyApplications() {
    const user = App.getCurrentUser();
    if (!user) return;
    const tableBody = document.getElementById('applicantsTableBody');

    try {
        const res = await fetch(`/api/applications/recruiter/${encodeURIComponent(user.email)}`);
        allApplicants = await res.json();

        document.getElementById('statTotalApplicants').innerText = allApplicants.length;

        renderApplicants(allApplicants);
    } catch (err) {
        tableBody.innerHTML = `<tr><td colspan="7" class="text-danger">${err.message}</td></tr>`;
    }
}

function renderApplicants(list) {
    const tableBody = document.getElementById('applicantsTableBody');
    if (list.length === 0) {
        tableBody.innerHTML = '<tr><td colspan="7" class="text-muted" style="text-align:center; padding: 2rem;">No applicants currently found.</td></tr>';
        return;
    }

    tableBody.innerHTML = list.map(app => {
        const s = app.student;
        const j = app.job;

        let statusClass = 'badge-info';
        if (app.status === 'SELECTED') statusClass = 'badge-success';
        else if (app.status === 'REJECTED') statusClass = 'badge-danger';
        else if (app.status === 'SHORTLISTED') statusClass = 'badge-warning';
        else if (app.status === 'INTERVIEW_SCHEDULED') statusClass = 'badge-purple';

        let scoreClass = 'badge-danger';
        if ((app.matchScore || 0) >= 75) scoreClass = 'badge-success';
        else if ((app.matchScore || 0) >= 50) scoreClass = 'badge-warning';

        return `
            <tr>
                <td>
                    <strong>${s ? s.name : 'Candidate'}</strong>
                    <div style="font-size:0.75rem; color:var(--text-muted);">${s ? s.email : ''} • Roll: ${s ? s.rollNumber : 'N/A'}</div>
                </td>
                <td>${j ? j.title : 'Job'}</td>
                <td>
                    <strong>${s ? s.cgpa : 'N/A'}</strong>
                    <div style="font-size:0.75rem; color:var(--text-muted);">${s ? s.branch : ''}</div>
                </td>
                <td>
                    <span class="badge ${scoreClass}">${app.matchScore || 0}% Match</span>
                    <div style="font-size:0.75rem; margin-top:0.2rem;">
                        <span class="badge ${app.isEligible ? 'badge-success' : 'badge-danger'}">
                            ${app.isEligible ? 'Eligible' : 'Below Criteria'}
                        </span>
                    </div>
                </td>
                <td>
                    <div class="skills-wrap" style="max-width:200px;">
                        ${(s && s.skills ? s.skills.split(',').slice(0, 3) : []).map(skill => `<span class="skill-chip">${skill.trim()}</span>`).join('')}
                    </div>
                </td>
                <td><span class="badge ${statusClass}">${app.status}</span></td>
                <td>
                    <div style="display:flex; gap:0.35rem; flex-wrap:wrap;">
                        <button onclick="updateApplicantStatus(${app.id}, 'SHORTLISTED')" class="btn btn-secondary btn-sm" title="Shortlist">Shortlist</button>
                        <button onclick="openScheduleModal(${app.id})" class="btn btn-primary btn-sm" title="Schedule Interview">Interview</button>
                        <button onclick="updateApplicantStatus(${app.id}, 'REJECTED')" class="btn btn-danger btn-sm" title="Reject">✕</button>
                    </div>
                </td>
            </tr>
        `;
    }).join('');
}

function filterApplicants() {
    const q = document.getElementById('applicantSearch').value.toLowerCase().trim();
    const jobId = document.getElementById('applicantJobFilter').value;
    const eligibleOnly = document.getElementById('filterEligibleOnly').checked;

    let filtered = allApplicants.filter(app => {
        const s = app.student;
        const matchesQuery = !q || (s && s.name.toLowerCase().includes(q)) ||
            (s && s.skills && s.skills.toLowerCase().includes(q)) ||
            (s && s.branch && s.branch.toLowerCase().includes(q));

        const matchesJob = jobId === 'ALL' || (app.job && String(app.job.id) === jobId);
        const matchesEligible = !eligibleOnly || app.isEligible;

        return matchesQuery && matchesJob && matchesEligible;
    });

    renderApplicants(filtered);
}

// 5. Update Applicant Status
async function updateApplicantStatus(applicationId, newStatus) {
    try {
        const res = await fetch(`/api/applications/${applicationId}/status`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ status: newStatus, notes: `Status updated to ${newStatus} by recruiter` })
        });

        if (!res.ok) throw new Error('Failed to update application status');

        App.showToast(`Application status updated to ${newStatus}`, 'success');
        await loadCompanyApplications();
    } catch (err) {
        App.showToast(err.message, 'danger');
    }
}

// 6. View Ranked Applicants for a Job
async function viewJobRankedApplicants(jobId) {
    try {
        const res = await fetch(`/api/jobs/${jobId}/ranked-applicants`);
        const ranked = await res.json();

        const modalBody = document.getElementById('rankedApplicantsModalBody');
        if (ranked.length === 0) {
            modalBody.innerHTML = '<p class="text-muted">No students currently registered to evaluate.</p>';
        } else {
            modalBody.innerHTML = `
                <p style="margin-bottom:1rem; font-size:0.85rem; color:var(--text-muted);">
                    Candidates automatically ranked by overall eligibility, skill match overlap, and academic CGPA.
                </p>
                <div class="table-container">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Rank</th>
                                <th>Candidate</th>
                                <th>CGPA & Branch</th>
                                <th>Match Score</th>
                                <th>Status</th>
                            </tr>
                        </thead>
                        <tbody>
                            ${ranked.map((r, i) => `
                                <tr>
                                    <td><strong>#${i + 1}</strong></td>
                                    <td>
                                        <strong>${r.student.name}</strong>
                                        <div style="font-size:0.75rem; color:var(--text-muted);">${r.student.email}</div>
                                    </td>
                                    <td>
                                        <strong>${r.student.cgpa}</strong>
                                        <div style="font-size:0.75rem; color:var(--text-muted);">${r.student.branch}</div>
                                    </td>
                                    <td>
                                        <span class="badge ${r.matchScore >= 75 ? 'badge-success' : r.matchScore >= 50 ? 'badge-warning' : 'badge-danger'}">
                                            ${r.matchScore}% Match
                                        </span>
                                    </td>
                                    <td>
                                        <span class="badge ${r.eligible ? 'badge-success' : 'badge-danger'}">
                                            ${r.eligible ? 'Eligible' : 'Ineligible'}
                                        </span>
                                    </td>
                                </tr>
                            `).join('')}
                        </tbody>
                    </table>
                </div>
            `;
        }

        App.openModal('rankedApplicantsModal');
    } catch (err) {
        App.showToast(err.message, 'danger');
    }
}

// 7. Schedule Interview
function openScheduleModal(appId) {
    activeApplicationIdForInterview = appId;
    document.getElementById('scheduleInterviewForm').reset();
    // Default to tomorrow 11:00 AM
    const tomorrow = new Date();
    tomorrow.setDate(tomorrow.getDate() + 1);
    document.getElementById('interviewDate').value = tomorrow.toISOString().split('T')[0];
    document.getElementById('interviewTime').value = '11:00';
    document.getElementById('meetingLink').value = 'https://meet.google.com/recruiter-interview-' + Math.floor(1000 + Math.random() * 9000);

    App.openModal('scheduleInterviewModal');
}

async function handleScheduleInterview(e) {
    e.preventDefault();
    if (!activeApplicationIdForInterview) return;

    const payload = {
        applicationId: activeApplicationIdForInterview,
        roundName: document.getElementById('interviewRound').value,
        interviewDate: document.getElementById('interviewDate').value,
        interviewTime: document.getElementById('interviewTime').value + ':00',
        mode: document.getElementById('interviewMode').value,
        meetingLinkOrVenue: document.getElementById('meetingLink').value.trim(),
        interviewerName: document.getElementById('interviewerName').value.trim()
    };

    try {
        const res = await fetch('/api/interviews/schedule', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });

        if (!res.ok) throw new Error('Failed to schedule interview');

        App.showToast('Interview scheduled! Applicant notified.', 'success');
        App.closeModal('scheduleInterviewModal');
        await loadCompanyApplications();
        await loadCompanyInterviews();
    } catch (err) {
        App.showToast(err.message, 'danger');
    }
}

// 8. Load Interviews & Hiring Decisions
async function loadCompanyInterviews() {
    const user = App.getCurrentUser();
    if (!user) return;
    const container = document.getElementById('recruiterInterviewsContainer');

    try {
        const res = await fetch(`/api/interviews/recruiter/${encodeURIComponent(user.email)}`);
        const list = await res.json();

        document.getElementById('statScheduledInterviews').innerText = list.length;

        if (list.length === 0) {
            container.innerHTML = '<p class="text-muted">No interviews scheduled yet.</p>';
            return;
        }

        container.innerHTML = list.map(item => {
            const s = item.application ? item.application.student : null;
            const j = item.application ? item.application.job : null;

            return `
                <div class="job-card" style="margin-bottom: 1rem;">
                    <div class="job-header">
                        <div>
                            <h4 style="font-size: 1.1rem; font-weight:700;">${item.roundName}</h4>
                            <div class="company-name">Candidate: ${s ? s.name : 'Student'} (${s ? s.email : ''})</div>
                            <div style="font-size:0.8rem; color:var(--text-muted); margin-top:0.2rem;">Position: ${j ? j.title : 'Job'}</div>
                        </div>
                        <span class="badge ${item.status === 'COMPLETED' ? 'badge-success' : 'badge-purple'}">${item.status} (${item.result})</span>
                    </div>

                    <div class="job-meta">
                        <span>📅 ${item.interviewDate}</span>
                        <span>⏰ ${item.interviewTime}</span>
                        <span>👔 Mode: ${item.mode}</span>
                        <span>Interviewer: ${item.interviewerName || 'Panel'}</span>
                    </div>

                    ${item.meetingLinkOrVenue ? `
                        <div style="font-size:0.82rem; margin: 0.5rem 0;">
                            <strong>Link/Venue:</strong> <a href="${item.meetingLinkOrVenue}" target="_blank">${item.meetingLinkOrVenue}</a>
                        </div>
                    ` : ''}

                    ${item.feedback ? `
                        <div style="background:#f8fafc; padding:0.6rem 0.85rem; border-radius:4px; font-size:0.82rem; margin: 0.5rem 0;">
                            <strong>Feedback:</strong> ${item.feedback}
                        </div>
                    ` : ''}

                    <div class="job-footer" style="padding-top:0.75rem; margin-top:0.5rem;">
                        <button onclick="openDecisionModal(${item.id})" class="btn btn-primary btn-sm">Record Decision / Hire</button>
                    </div>
                </div>
            `;
        }).join('');

    } catch (err) {
        container.innerHTML = `<p class="text-danger">${err.message}</p>`;
    }
}

function openDecisionModal(interviewId) {
    activeInterviewIdForDecision = interviewId;
    document.getElementById('interviewDecisionForm').reset();
    App.openModal('interviewDecisionModal');
}

async function handleRecordDecision(e) {
    e.preventDefault();
    if (!activeInterviewIdForDecision) return;

    const result = document.getElementById('decisionResult').value;
    const feedback = document.getElementById('decisionFeedback').value.trim();

    try {
        const res = await fetch(`/api/interviews/${activeInterviewIdForDecision}/result`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                result: result,
                feedback: feedback,
                updateApplicationStatus: true
            })
        });

        if (!res.ok) throw new Error('Failed to record interview decision');

        App.showToast(`Decision saved: Candidate marked as ${result}!`, 'success');
        App.closeModal('interviewDecisionModal');
        await loadCompanyInterviews();
        await loadCompanyApplications();
    } catch (err) {
        App.showToast(err.message, 'danger');
    }
}

window.viewJobRankedApplicants = viewJobRankedApplicants;
window.updateApplicantStatus = updateApplicantStatus;
window.openScheduleModal = openScheduleModal;
window.openDecisionModal = openDecisionModal;
window.deleteJob = deleteJob;
window.filterApplicants = filterApplicants;
