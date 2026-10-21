// Student Dashboard Controller

let currentStudent = null;
let allRecommendations = [];
let currentTestQuestions = [];
let activeTakingTestId = null;
let activeApplicationForTest = null;

document.addEventListener('DOMContentLoaded', async () => {
    const user = App.requireRole('STUDENT');
    if (!user) return;

    App.setupHeader();
    setupTabs();

    await loadStudentProfile(user.userId);
    await loadRecommendations();
    await loadMyApplications();
    await loadAvailableTests();
    await loadMyInterviews();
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

// 1. Load Student Profile
async function loadStudentProfile(userId) {
    try {
        const res = await fetch(`/api/students/user/${userId}`);
        if (!res.ok) throw new Error('Could not load student profile');
        currentStudent = await res.json();

        // Update UI
        document.getElementById('studentName').innerText = currentStudent.name;
        document.getElementById('studentRoll').innerText = currentStudent.rollNumber || 'N/A';
        document.getElementById('studentBranch').innerText = currentStudent.branch;
        document.getElementById('studentCgpa').innerText = currentStudent.cgpa.toFixed(2);

        const statusBadge = document.getElementById('studentStatusBadge');
        statusBadge.className = 'badge';
        if (currentStudent.placementStatus === 'PLACED') {
            statusBadge.classList.add('badge-success');
            statusBadge.innerText = `PLACED (${currentStudent.selectedCompany} - ${currentStudent.packageLpa} LPA)`;
        } else if (currentStudent.placementStatus === 'IN_PROCESS') {
            statusBadge.classList.add('badge-warning');
            statusBadge.innerText = 'IN RECRUITMENT PROCESS';
        } else {
            statusBadge.classList.add('badge-info');
            statusBadge.innerText = 'OPEN FOR PLACEMENT';
        }

        renderSkills(currentStudent.skills);

    } catch (err) {
        console.error(err);
        App.showToast(err.message, 'danger');
    }
}

function renderSkills(skillsStr) {
    const container = document.getElementById('studentSkillsContainer');
    if (!container) return;
    container.innerHTML = '';
    if (!skillsStr) return;

    skillsStr.split(',').forEach(s => {
        const span = document.createElement('span');
        span.className = 'skill-chip';
        span.innerText = s.trim();
        container.appendChild(span);
    });
}

// 2. Load Job Recommendations with AI Matching & Eligibility Screening
async function loadRecommendations() {
    if (!currentStudent) return;
    const container = document.getElementById('jobListContainer');
    container.innerHTML = '<p class="text-muted">Analyzing your profile and matching with live job postings...</p>';

    try {
        const res = await fetch(`/api/students/${currentStudent.id}/recommendations`);
        if (!res.ok) throw new Error('Failed to load recommended jobs');
        allRecommendations = await res.json();

        renderJobs(allRecommendations);
        document.getElementById('statTotalJobs').innerText = allRecommendations.length;
        const eligibleCount = allRecommendations.filter(r => r.eligibility && r.eligibility.eligible).length;
        document.getElementById('statEligibleJobs').innerText = eligibleCount;

    } catch (err) {
        container.innerHTML = `<p class="text-danger">${err.message}</p>`;
    }
}

function renderJobs(list) {
    const container = document.getElementById('jobListContainer');
    container.innerHTML = '';

    if (list.length === 0) {
        container.innerHTML = '<p class="text-muted">No job postings found matching your search.</p>';
        return;
    }

    list.forEach(item => {
        const job = item.job;
        const score = item.matchScore;
        const isEligible = item.eligibility ? item.eligibility.eligible : false;

        let scoreBadgeClass = 'badge-danger';
        if (score >= 75) scoreBadgeClass = 'badge-success';
        else if (score >= 50) scoreBadgeClass = 'badge-warning';

        const card = document.createElement('div');
        card.className = 'job-card';
        card.innerHTML = `
            <div>
                <div class="job-header">
                    <div>
                        <h3 class="job-title">${job.title}</h3>
                        <div class="company-name">${job.company ? job.company.name : 'Enterprise'}</div>
                    </div>
                    <span class="badge ${isEligible ? 'badge-success' : 'badge-danger'}">
                        ${isEligible ? '✓ Eligible' : '✕ Ineligible'}
                    </span>
                </div>

                <div class="job-meta">
                    <span>📍 ${job.location || 'Pan India'}</span>
                    <span>💼 ${job.jobType}</span>
                    <span>💰 ${job.salary ? job.salary + ' LPA' : 'Competitive'}</span>
                    <span>🎓 Min CGPA: ${job.minimumCgpa}</span>
                </div>

                <p class="job-desc">${job.description}</p>

                <div style="margin: 0.75rem 0;">
                    <div style="display:flex; justify-content:space-between; font-size:0.75rem; font-weight:600;">
                        <span>Skills Match Score</span>
                        <span class="badge ${scoreBadgeClass}">${score}% Match</span>
                    </div>
                    <div class="progress-bar-bg">
                        <div class="progress-bar-fill" style="width: ${score}%; background: ${score >= 75 ? 'var(--success)' : score >= 50 ? 'var(--warning)' : 'var(--danger)'};"></div>
                    </div>
                </div>

                <div class="skills-wrap">
                    ${Array.from(item.matchedSkills || []).map(s => `<span class="skill-chip match">✓ ${s}</span>`).join('')}
                    ${Array.from(item.skillGaps || []).map(s => `<span class="skill-chip gap">Missing: ${s}</span>`).join('')}
                </div>
            </div>

            <div class="job-footer">
                <button onclick="showEligibilityModal(${job.id})" class="btn btn-secondary btn-sm">Screening Details</button>
                <button onclick="applyJob(${job.id}, ${isEligible})" class="btn btn-primary btn-sm" ${!isEligible ? 'style="opacity:0.8;"' : ''}>
                    ${isEligible ? 'Apply Now' : 'Apply (Below Criteria)'}
                </button>
            </div>
        `;
        container.appendChild(card);
    });
}

function filterJobs() {
    const q = document.getElementById('jobSearchInput').value.toLowerCase().trim();
    const branchFilter = document.getElementById('jobBranchFilter').value;

    let filtered = allRecommendations.filter(item => {
        const job = item.job;
        const matchesQuery = !q || job.title.toLowerCase().includes(q) ||
            (job.company && job.company.name.toLowerCase().includes(q)) ||
            (job.requiredSkills && job.requiredSkills.toLowerCase().includes(q));

        const matchesBranch = !branchFilter || branchFilter === 'ALL' ||
            !job.eligibleBranches || job.eligibleBranches.toLowerCase().includes(branchFilter.toLowerCase()) ||
            job.eligibleBranches.toLowerCase().includes('all');

        return matchesQuery && matchesBranch;
    });

    renderJobs(filtered);
}

// 3. Show Eligibility Screening Modal
async function showEligibilityModal(jobId) {
    if (!currentStudent) return;
    try {
        const res = await fetch(`/api/eligibility/check?studentId=${currentStudent.id}&jobId=${jobId}`);
        const data = await res.json();

        document.getElementById('modalJobTitle').innerText = 'Eligibility Screening Breakdown';
        const body = document.getElementById('eligibilityModalBody');

        body.innerHTML = `
            <div style="margin-bottom: 1.25rem; padding: 1rem; border-radius: var(--radius-sm); background: ${data.eligible ? 'var(--success-light)' : 'var(--danger-light)'};">
                <h4 style="color: ${data.eligible ? '#065f46' : '#991b1b'}; font-weight: 700; margin-bottom: 0.35rem;">
                    ${data.verdict}
                </h4>
                <p style="font-size: 0.85rem; color: #334155;">Candidate CGPA: <strong>${data.studentCgpa}</strong> (Required: <strong>${data.minimumCgpa}</strong>)</p>
            </div>

            <h5 style="margin-bottom: 0.5rem; font-weight: 600;">Criteria Validation Details:</h5>
            <ul style="padding-left: 1.25rem; font-size: 0.88rem; line-height: 1.8;">
                ${data.reasons.map(r => `<li>${r}</li>`).join('')}
            </ul>

            <div style="margin-top: 1.25rem;">
                <h5 style="margin-bottom: 0.35rem; font-weight: 600;">Matched Skills:</h5>
                <div class="skills-wrap">
                    ${data.matchedSkills.length > 0
                        ? data.matchedSkills.map(s => `<span class="skill-chip match">✓ ${s}</span>`).join('')
                        : '<span class="text-muted" style="font-size:0.8rem;">No matched skills found</span>'}
                </div>
            </div>

            <div style="margin-top: 1rem;">
                <h5 style="margin-bottom: 0.35rem; font-weight: 600;">Missing Skills to Acquire:</h5>
                <div class="skills-wrap">
                    ${data.missingSkills.length > 0
                        ? data.missingSkills.map(s => `<span class="skill-chip gap">Missing: ${s}</span>`).join('')
                        : '<span class="text-muted" style="font-size:0.8rem;">None! You possess all required skills.</span>'}
                </div>
            </div>
        `;

        App.openModal('eligibilityModal');
    } catch (err) {
        App.showToast(err.message, 'danger');
    }
}

// 4. Submit Job Application
async function applyJob(jobId, isEligible) {
    if (!currentStudent) return;

    if (!isEligible) {
        const confirmApply = confirm("Notice: Your profile does not fully meet all company criteria for this opening. Proceed with application anyway?");
        if (!confirmApply) return;
    }

    try {
        const res = await fetch('/api/applications/apply', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                studentId: currentStudent.id,
                jobId: jobId,
                notes: 'Applied through Smart Placement Student Portal'
            })
        });

        const data = await res.json();
        if (!res.ok) throw new Error(data.message || 'Application failed');

        App.showToast('Application successfully submitted!', 'success');
        await loadMyApplications();

    } catch (err) {
        App.showToast(err.message, 'danger');
    }
}

// 5. Load Applications Pipeline
async function loadMyApplications() {
    if (!currentStudent) return;
    const container = document.getElementById('myApplicationsContainer');
    try {
        const res = await fetch(`/api/applications/student/${currentStudent.id}`);
        const apps = await res.json();

        document.getElementById('statTotalApplications').innerText = apps.length;

        if (apps.length === 0) {
            container.innerHTML = '<p class="text-muted">You have not submitted any applications yet.</p>';
            return;
        }

        container.innerHTML = apps.map(app => {
            const steps = ['APPLIED', 'SHORTLISTED', 'TEST_SCHEDULED', 'TEST_CLEARED', 'INTERVIEW_SCHEDULED', 'SELECTED'];
            const currentIdx = steps.indexOf(app.status);

            let statusBadge = 'badge-info';
            if (app.status === 'SELECTED') statusBadge = 'badge-success';
            else if (app.status === 'REJECTED') statusBadge = 'badge-danger';
            else if (app.status === 'INTERVIEW_SCHEDULED') statusBadge = 'badge-purple';
            else if (app.status === 'SHORTLISTED') statusBadge = 'badge-warning';

            return `
                <div class="job-card" style="margin-bottom: 1.25rem;">
                    <div class="job-header">
                        <div>
                            <h3 class="job-title">${app.job ? app.job.title : 'Job Posting'}</h3>
                            <div class="company-name">${app.job && app.job.company ? app.job.company.name : ''}</div>
                        </div>
                        <span class="badge ${statusBadge}">${app.status}</span>
                    </div>

                    <div class="job-meta">
                        <span>Applied on: ${app.appliedDate}</span>
                        <span>Match Rating: ${app.matchScore || 0}%</span>
                        ${app.notes ? `<span>Notes: ${app.notes}</span>` : ''}
                    </div>

                    ${app.status === 'REJECTED' ? `
                        <div style="background: var(--danger-light); padding: 0.6rem 1rem; border-radius: 4px; font-size: 0.82rem; color: #991b1b; margin-top: 0.75rem;">
                            Status: Application Not Selected
                        </div>
                    ` : `
                        <div class="pipeline-steps">
                            <div class="pipeline-step ${currentIdx >= 0 ? 'completed' : ''}">
                                <div class="step-circle">1</div>
                                <span>Applied</span>
                            </div>
                            <div class="pipeline-step ${currentIdx >= 1 ? 'completed' : ''}">
                                <div class="step-circle">2</div>
                                <span>Shortlisted</span>
                            </div>
                            <div class="pipeline-step ${currentIdx >= 3 ? 'completed' : currentIdx === 2 ? 'active' : ''}">
                                <div class="step-circle">3</div>
                                <span>Assessment</span>
                            </div>
                            <div class="pipeline-step ${currentIdx >= 4 ? 'completed' : ''}">
                                <div class="step-circle">4</div>
                                <span>Interview</span>
                            </div>
                            <div class="pipeline-step ${currentIdx >= 5 ? 'completed' : ''}">
                                <div class="step-circle">5</div>
                                <span>Selected</span>
                            </div>
                        </div>
                    `}
                </div>
            `;
        }).join('');

    } catch (err) {
        container.innerHTML = `<p class="text-danger">${err.message}</p>`;
    }
}

// 6. Assessments & Online Test Center
async function loadAvailableTests() {
    const container = document.getElementById('availableTestsContainer');
    try {
        const res = await fetch('/api/tests');
        const tests = await res.json();

        if (tests.length === 0) {
            container.innerHTML = '<p class="text-muted">No assessments currently assigned.</p>';
            return;
        }

        container.innerHTML = tests.map(test => `
            <div class="job-card" style="margin-bottom: 1rem;">
                <div class="job-header">
                    <div>
                        <h4 style="font-size: 1.1rem; font-weight:700;">${test.title}</h4>
                        <span class="badge badge-info" style="margin-top:0.25rem;">Category: ${test.skillCategory}</span>
                    </div>
                    <span class="badge badge-purple">Passing: ${test.passingScore}%</span>
                </div>
                <p class="job-desc" style="margin: 0.5rem 0;">${test.description || ''}</p>
                <div class="job-meta">
                    <span>⏱️ Duration: ${test.durationMinutes || 15} Mins</span>
                    <span>📝 Questions: ${test.totalQuestions || 5}</span>
                </div>
                <div style="text-align: right; margin-top: 0.5rem;">
                    <button onclick="startTest(${test.id})" class="btn btn-primary btn-sm">Take Assessment Now</button>
                </div>
            </div>
        `).join('');

    } catch (err) {
        container.innerHTML = `<p class="text-danger">${err.message}</p>`;
    }
}

async function startTest(testId) {
    activeTakingTestId = testId;
    try {
        const res = await fetch(`/api/tests/${testId}`);
        const test = await res.json();
        currentTestQuestions = test.questions || [];

        document.getElementById('testModalTitle').innerText = test.title;
        const qContainer = document.getElementById('testQuestionsContainer');
        qContainer.innerHTML = '';

        currentTestQuestions.forEach((q, idx) => {
            const div = document.createElement('div');
            div.style.marginBottom = '1.25rem';
            div.style.padding = '1rem';
            div.style.background = '#f8fafc';
            div.style.borderRadius = 'var(--radius-sm)';
            div.style.border = '1px solid var(--border)';

            div.innerHTML = `
                <div style="font-weight: 600; margin-bottom: 0.65rem;">${idx + 1}. ${q.questionText}</div>
                <div style="display:flex; flex-direction:column; gap:0.4rem; font-size:0.88rem;">
                    <label style="cursor:pointer;"><input type="radio" name="q_${q.id}" value="A"> A) ${q.optionA}</label>
                    <label style="cursor:pointer;"><input type="radio" name="q_${q.id}" value="B"> B) ${q.optionB}</label>
                    <label style="cursor:pointer;"><input type="radio" name="q_${q.id}" value="C"> C) ${q.optionC}</label>
                    <label style="cursor:pointer;"><input type="radio" name="q_${q.id}" value="D"> D) ${q.optionD}</label>
                </div>
            `;
            qContainer.appendChild(div);
        });

        document.getElementById('testResultView').style.display = 'none';
        document.getElementById('testFormView').style.display = 'block';

        App.openModal('testTakingModal');
    } catch (err) {
        App.showToast(err.message, 'danger');
    }
}

async function submitCurrentTest() {
    if (!currentStudent || !activeTakingTestId) return;

    const answers = {};
    currentTestQuestions.forEach(q => {
        const checked = document.querySelector(`input[name="q_${q.id}"]:checked`);
        if (checked) {
            answers[q.id] = checked.value;
        }
    });

    try {
        const res = await fetch(`/api/tests/${activeTakingTestId}/submit`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                studentId: currentStudent.id,
                answers: answers
            })
        });

        const result = await res.json();
        if (!res.ok) throw new Error(result.message || 'Submission failed');

        // Render instant feedback view
        document.getElementById('testFormView').style.display = 'none';
        const resView = document.getElementById('testResultView');
        resView.style.display = 'block';

        resView.innerHTML = `
            <div style="text-align:center; padding: 1.5rem; background: ${result.passed ? 'var(--success-light)' : 'var(--danger-light)'}; border-radius: var(--radius-sm); margin-bottom: 1.5rem;">
                <h3 style="color: ${result.passed ? '#065f46' : '#991b1b'}; font-size: 1.5rem; font-weight:800;">
                    ${result.passed ? '🎉 Passed!' : 'Assessment Not Cleared'}
                </h3>
                <div style="font-size: 2.2rem; font-weight: 800; margin: 0.5rem 0;">${result.scorePercentage}%</div>
                <p style="font-size: 0.9rem; color: #334155;">${result.correctCount} of ${result.totalQuestions} questions answered correctly.</p>
                <p style="font-size: 0.85rem; font-weight: 600; margin-top: 0.35rem;">${result.feedback}</p>
            </div>

            <h4 style="font-weight: 700; margin-bottom: 0.75rem;">Question-by-Question Review:</h4>
            ${result.questionResults.map((q, idx) => `
                <div style="margin-bottom: 1rem; padding: 0.85rem; border-radius: var(--radius-sm); border: 1px solid ${q.correct ? '#a7f3d0' : '#fecaca'}; background: ${q.correct ? '#f0fdf4' : '#fff1f2'};">
                    <div style="font-weight: 600; font-size: 0.88rem;">${idx + 1}. ${q.questionText}</div>
                    <div style="font-size: 0.8rem; margin: 0.35rem 0;">
                        <span>Your Answer: <strong>Option ${q.selectedOption || 'None'}</strong></span>
                        <span style="margin-left: 1rem; color: #065f46;">Correct Option: <strong>Option ${q.correctOption}</strong></span>
                    </div>
                    <div style="font-size: 0.78rem; color: #475569; font-style: italic;">
                        Explanation: ${q.explanation}
                    </div>
                </div>
            `).join('')}
        `;

        await loadMyApplications();

    } catch (err) {
        App.showToast(err.message, 'danger');
    }
}

// 7. Load Student Interviews
async function loadMyInterviews() {
    if (!currentStudent) return;
    const container = document.getElementById('myInterviewsContainer');
    try {
        const res = await fetch(`/api/interviews/student/${currentStudent.id}`);
        const list = await res.json();

        document.getElementById('statTotalInterviews').innerText = list.length;

        if (list.length === 0) {
            container.innerHTML = '<p class="text-muted">No interviews currently scheduled.</p>';
            return;
        }

        container.innerHTML = list.map(item => `
            <div class="job-card" style="margin-bottom: 1rem;">
                <div class="job-header">
                    <div>
                        <h4 style="font-size: 1.1rem; font-weight: 700;">${item.roundName}</h4>
                        <div class="company-name">${item.application && item.application.job && item.application.job.company ? item.application.job.company.name : 'Recruiting Company'}</div>
                    </div>
                    <span class="badge ${item.status === 'COMPLETED' ? 'badge-success' : 'badge-purple'}">${item.status}</span>
                </div>
                <div class="job-meta">
                    <span>📅 Date: ${item.interviewDate}</span>
                    <span>⏰ Time: ${item.interviewTime}</span>
                    <span>👔 Mode: ${item.mode}</span>
                    <span>Interviewer: ${item.interviewerName || 'Technical Hiring Panel'}</span>
                </div>
                ${item.meetingLinkOrVenue ? `
                    <div style="margin-top: 0.75rem;">
                        <a href="${item.meetingLinkOrVenue}" target="_blank" class="btn btn-primary btn-sm">🔗 Join Virtual Interview Link</a>
                    </div>
                ` : ''}
                ${item.feedback ? `
                    <div style="background: #f8fafc; padding: 0.5rem 0.85rem; border-radius: 4px; font-size: 0.8rem; margin-top: 0.75rem;">
                        <strong>Feedback:</strong> ${item.feedback}
                    </div>
                ` : ''}
            </div>
        `).join('');

    } catch (err) {
        container.innerHTML = `<p class="text-danger">${err.message}</p>`;
    }
}

window.showEligibilityModal = showEligibilityModal;
window.applyJob = applyJob;
window.filterJobs = filterJobs;
window.startTest = startTest;
window.submitCurrentTest = submitCurrentTest;
