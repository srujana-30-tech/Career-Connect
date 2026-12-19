import { apiRequest } from "./api.js";
import { getActiveToken, getCurrentSession, signOutUser } from "./auth.js";
import {
  escapeHtml,
  formatDate,
  getCompanyInitial,
  refreshIcons,
  renderJobCard,
  renderSkeletonCards,
  showToast,
  statusBadgeClass
} from "./ui.js";

// App State
let currentUser = null;
let currentMode = "firebase";
let activeView = "dashboard";

// DOM Elements
const sidebar = document.getElementById("sidebar");
const sidebarBackdrop = document.getElementById("sidebarBackdrop");
const mobileMenuBtn = document.getElementById("mobileMenuBtn");
const navItems = document.querySelectorAll(".nav-item[data-view]");
const viewSections = document.querySelectorAll(".page-view");

const backendModeLabel = document.getElementById("backendModeLabel");
const userAvatar = document.getElementById("userAvatar");
const userNameEl = document.getElementById("userName");
const userEmailEl = document.getElementById("userEmail");
const dashboardGreeting = document.getElementById("dashboardGreeting");
const logoutBtn = document.getElementById("logoutBtn");

const topbarSearchForm = document.getElementById("topbarSearchForm");
const topbarSearchInput = document.getElementById("topbarSearchInput");

const statsGrid = document.getElementById("statsGrid");
const recentJobsGrid = document.getElementById("recentJobsGrid");

const exploreSearchInput = document.getElementById("exploreSearchInput");
const jobTypeFilter = document.getElementById("jobTypeFilter");
const searchBtn = document.getElementById("searchBtn");
const clearFilterBtn = document.getElementById("clearFilterBtn");
const exploreResultsMeta = document.getElementById("exploreResultsMeta");
const exploreJobsGrid = document.getElementById("exploreJobsGrid");

const applicationsContainer = document.getElementById("applicationsContainer");

init();

async function init() {
  refreshIcons();

  // Verify user session; redirect to login.html if unauthenticated
  const session = await getCurrentSession();
  if (!session) {
    window.location.replace("./login.html");
    return;
  }

  currentUser = session.user;
  currentMode = session.mode;

  renderUserInfo();
  bindEvents();

  // Restore initial view from URL hash if present
  const hashView = window.location.hash.replace("#", "").trim();
  const initialView = ["dashboard", "explore", "applications", "about"].includes(hashView)
    ? hashView
    : "dashboard";
  await switchView(initialView);
}

function renderUserInfo() {
  const displayName = currentUser.name || "Student";
  const initial = displayName.trim().charAt(0).toUpperCase() || "S";

  userAvatar.textContent = initial;
  userNameEl.textContent = displayName;
  userEmailEl.textContent = currentUser.email || "";
  dashboardGreeting.textContent = `Welcome to Career Connect, ${displayName}`;
  backendModeLabel.textContent =
    currentMode === "demo" ? "Local Demo Mode" : "Firebase Connected";
}

function bindEvents() {
  // Sidebar navigation
  navItems.forEach((btn) => {
    btn.addEventListener("click", () => {
      switchView(btn.dataset.view);
      closeMobileSidebar();
    });
  });

  // In-page navigation buttons (e.g., "View All", "Browse All Opportunities")
  document.addEventListener("click", (event) => {
    const navTrigger = event.target.closest("[data-navigate]");
    if (navTrigger) {
      switchView(navTrigger.dataset.navigate);
      return;
    }

    const applyBtn = event.target.closest(".apply-btn");
    if (applyBtn) {
      handleApply(applyBtn.dataset.jobId, applyBtn);
    }
  });

  // Mobile sidebar drawer
  mobileMenuBtn.addEventListener("click", openMobileSidebar);
  sidebarBackdrop.addEventListener("click", closeMobileSidebar);

  // Topbar quick search jumps to Explore Opportunities and filters immediately
  topbarSearchForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    exploreSearchInput.value = topbarSearchInput.value.trim();
    await switchView("explore");
  });

  // Explore search & filter controls
  searchBtn.addEventListener("click", () => loadExploreJobs());
  exploreSearchInput.addEventListener("keydown", (event) => {
    if (event.key === "Enter") {
      event.preventDefault();
      loadExploreJobs();
    }
  });
  jobTypeFilter.addEventListener("change", () => loadExploreJobs());
  clearFilterBtn.addEventListener("click", () => {
    exploreSearchInput.value = "";
    topbarSearchInput.value = "";
    jobTypeFilter.value = "ALL";
    loadExploreJobs();
  });

  // Logout
  logoutBtn.addEventListener("click", handleLogout);

  // Browser back/forward hash navigation
  window.addEventListener("hashchange", () => {
    const target = window.location.hash.replace("#", "").trim();
    if (["dashboard", "explore", "applications", "about"].includes(target) && target !== activeView) {
      switchView(target, false);
    }
  });
}

function openMobileSidebar() {
  sidebar.classList.add("open");
  sidebarBackdrop.classList.add("open");
}

function closeMobileSidebar() {
  sidebar.classList.remove("open");
  sidebarBackdrop.classList.remove("open");
}

async function switchView(viewName, updateHash = true) {
  activeView = viewName;
  if (updateHash) {
    window.location.hash = viewName;
  }

  navItems.forEach((btn) => {
    btn.classList.toggle("active", btn.dataset.view === viewName);
  });

  viewSections.forEach((section) => {
    section.classList.toggle("hidden", section.id !== `view-${viewName}`);
  });

  if (viewName === "dashboard") {
    await loadDashboard();
  } else if (viewName === "explore") {
    await loadExploreJobs();
  } else if (viewName === "applications") {
    await loadApplications();
  } else {
    refreshIcons();
  }
}

async function loadDashboard() {
  statsGrid.innerHTML = `
    <div class="skeleton-card skeleton-stat"></div>
    <div class="skeleton-card skeleton-stat"></div>
    <div class="skeleton-card skeleton-stat"></div>
  `;
  recentJobsGrid.innerHTML = renderSkeletonCards(4);

  try {
    const token = await getActiveToken();
    const [stats, recentJobs] = await Promise.all([
      apiRequest("/api/stats", {}, token),
      apiRequest("/api/jobs/recent?limit=4", {}, token)
    ]);

    statsGrid.innerHTML = `
      <div class="card stat-card">
        <div>
          <div class="stat-label">Available Opportunities</div>
          <div class="stat-value">${escapeHtml(stats.totalJobs)}</div>
          <div class="stat-sub">Curated jobs &amp; internships</div>
        </div>
        <div class="stat-icon">
          <i data-lucide="briefcase"></i>
        </div>
      </div>

      <div class="card stat-card">
        <div>
          <div class="stat-label">My Applications</div>
          <div class="stat-value">${escapeHtml(stats.totalApplications)}</div>
          <div class="stat-sub">Submitted by you</div>
        </div>
        <div class="stat-icon">
          <i data-lucide="file-check-2"></i>
        </div>
      </div>

      <div class="card stat-card">
        <div>
          <div class="stat-label">Open Vacancies</div>
          <div class="stat-value">${escapeHtml(stats.openVacancies)}</div>
          <div class="stat-sub">Seats remaining across roles</div>
        </div>
        <div class="stat-icon">
          <i data-lucide="users"></i>
        </div>
      </div>
    `;

    if (!recentJobs.length) {
      recentJobsGrid.innerHTML = `
        <div class="empty-state" style="grid-column: 1 / -1;">
          <div class="empty-icon"><i data-lucide="inbox"></i></div>
          <h3>No opportunities available yet</h3>
          <p>Check back soon for new internships and full-time roles.</p>
        </div>
      `;
    } else {
      recentJobsGrid.innerHTML = recentJobs.map(renderJobCard).join("");
    }
    refreshIcons();
  } catch (err) {
    showToast(err.message, "error");
    statsGrid.innerHTML = `<div class="card" style="grid-column: 1 / -1; color: #991B1B;">${escapeHtml(err.message)}</div>`;
    recentJobsGrid.innerHTML = "";
  }
}

async function loadExploreJobs() {
  exploreJobsGrid.innerHTML = renderSkeletonCards(4);
  exploreResultsMeta.textContent = "Loading opportunities...";

  const query = exploreSearchInput.value.trim();
  const type = jobTypeFilter.value || "ALL";
  const params = new URLSearchParams();
  if (query) params.set("query", query);
  params.set("type", type);

  try {
    const token = await getActiveToken();
    const jobs = await apiRequest(`/api/jobs/search?${params.toString()}`, {}, token);

    const countLabel = `${jobs.length} ${jobs.length === 1 ? "opportunity" : "opportunities"} found`;
    exploreResultsMeta.textContent = query || type !== "ALL"
      ? `${countLabel} matching your filters`
      : `Showing all ${jobs.length} available opportunities`;

    if (!jobs.length) {
      exploreJobsGrid.innerHTML = `
        <div class="empty-state" style="grid-column: 1 / -1;">
          <div class="empty-icon"><i data-lucide="search-x"></i></div>
          <h3>No opportunities found. Try a different keyword or filter.</h3>
          <p>Try searching for a broader role like "Java", "Intern", or "Google", or reset the job type filter to All Types.</p>
          <button type="button" class="btn btn-secondary" id="emptyResetBtn">Reset Filters</button>
        </div>
      `;
      const resetBtn = document.getElementById("emptyResetBtn");
      if (resetBtn) {
        resetBtn.addEventListener("click", () => {
          exploreSearchInput.value = "";
          topbarSearchInput.value = "";
          jobTypeFilter.value = "ALL";
          loadExploreJobs();
        });
      }
    } else {
      exploreJobsGrid.innerHTML = jobs.map(renderJobCard).join("");
    }
    refreshIcons();
  } catch (err) {
    exploreResultsMeta.textContent = "";
    exploreJobsGrid.innerHTML = `
      <div class="empty-state" style="grid-column: 1 / -1;">
        <div class="empty-icon"><i data-lucide="alert-circle"></i></div>
        <h3>Could not load opportunities</h3>
        <p>${escapeHtml(err.message)}</p>
      </div>
    `;
    showToast(err.message, "error");
    refreshIcons();
  }
}

async function handleApply(jobId, buttonEl) {
  if (!jobId) return;

  const originalHtml = buttonEl.innerHTML;
  buttonEl.disabled = true;
  buttonEl.innerHTML = `<span class="spinner" aria-hidden="true"></span><span>Applying...</span>`;

  try {
    const token = await getActiveToken();
    const application = await apiRequest(
      "/api/applications",
      {
        method: "POST",
        body: JSON.stringify({ jobId })
      },
      token
    );

    showToast(
      `Application submitted for ${application.position} at ${application.company}!`,
      "success"
    );

    // Refresh the active view so vacancies decrement and the button updates to "Applied"
    if (activeView === "dashboard") {
      await loadDashboard();
    } else if (activeView === "explore") {
      await loadExploreJobs();
    }
  } catch (err) {
    showToast(err.message, err.status === 409 ? "warning" : "error");
    buttonEl.disabled = false;
    buttonEl.innerHTML = originalHtml;
    refreshIcons();
  }
}

async function loadApplications() {
  applicationsContainer.innerHTML = renderSkeletonCards(2);

  try {
    const token = await getActiveToken();
    const applications = await apiRequest("/api/applications/my", {}, token);

    if (!applications.length) {
      applicationsContainer.innerHTML = `
        <div class="empty-state">
          <div class="empty-icon"><i data-lucide="file-text"></i></div>
          <h3>No applications yet</h3>
          <p>Start exploring internships and full-time roles and submit your first application to track it here.</p>
          <button type="button" class="btn btn-primary" data-navigate="explore">
            <i data-lucide="compass"></i>
            <span>Explore Opportunities</span>
          </button>
        </div>
      `;
      refreshIcons();
      return;
    }

    const rowsHtml = applications
      .map(
        (app) => `
        <tr>
          <td>
            <div class="table-company-cell">
              <div class="company-monogram-sm" aria-hidden="true">${escapeHtml(getCompanyInitial(app.company))}</div>
              <span>${escapeHtml(app.company)}</span>
            </div>
          </td>
          <td><strong>${escapeHtml(app.position)}</strong></td>
          <td>${escapeHtml(formatDate(app.appliedDate))}</td>
          <td>
            <span class="${statusBadgeClass(app.status)}">${escapeHtml(app.status)}</span>
          </td>
        </tr>
      `
      )
      .join("");

    applicationsContainer.innerHTML = `
      <div class="card table-card">
        <div class="table-responsive">
          <table class="data-table">
            <thead>
              <tr>
                <th>Company</th>
                <th>Position</th>
                <th>Application Date</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              ${rowsHtml}
            </tbody>
          </table>
        </div>
      </div>
    `;
    refreshIcons();
  } catch (err) {
    applicationsContainer.innerHTML = `
      <div class="empty-state">
        <div class="empty-icon"><i data-lucide="alert-circle"></i></div>
        <h3>Could not load applications</h3>
        <p>${escapeHtml(err.message)}</p>
      </div>
    `;
    showToast(err.message, "error");
    refreshIcons();
  }
}

async function handleLogout() {
  try {
    await signOutUser();
    window.location.replace("./login.html");
  } catch (err) {
    showToast("Failed to sign out: " + err.message, "error");
  }
}
