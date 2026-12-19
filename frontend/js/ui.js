/**
 * Reusable UI rendering helpers for Career Connect.
 */

export function escapeHtml(value) {
  if (value === null || value === undefined) return "";
  return String(value)
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}

export function refreshIcons() {
  if (window.lucide && typeof window.lucide.createIcons === "function") {
    window.lucide.createIcons();
  }
}

export function showToast(message, type = "success") {
  const container = document.getElementById("toastContainer");
  if (!container) return;

  const toast = document.createElement("div");
  toast.className = `toast toast-${type}`;
  toast.setAttribute("role", "status");

  const text = document.createElement("span");
  text.textContent = message;

  const closeBtn = document.createElement("button");
  closeBtn.className = "toast-close";
  closeBtn.type = "button";
  closeBtn.setAttribute("aria-label", "Dismiss notification");
  closeBtn.innerHTML = "&times;";
  closeBtn.addEventListener("click", () => toast.remove());

  toast.appendChild(text);
  toast.appendChild(closeBtn);
  container.appendChild(toast);

  setTimeout(() => {
    toast.remove();
  }, 4200);
}

export function formatJobType(jobType) {
  switch ((jobType || "").toUpperCase()) {
    case "INTERNSHIP":
      return "Internship";
    case "FULL_TIME":
      return "Full Time";
    case "PART_TIME":
      return "Part Time";
    case "REMOTE":
      return "Remote";
    default:
      return jobType || "Opportunity";
  }
}

export function jobTypeBadgeClass(jobType) {
  const key = (jobType || "internship").toLowerCase();
  return `badge badge-${key}`;
}

export function statusBadgeClass(status) {
  const normalized = (status || "applied").toLowerCase().replace(/\s+/g, "-");
  return `badge status-${normalized}`;
}

export function formatDate(isoDate) {
  if (!isoDate) return "—";
  const parsed = new Date(`${isoDate}T00:00:00`);
  if (Number.isNaN(parsed.getTime())) return escapeHtml(isoDate);
  return parsed.toLocaleDateString("en-IN", {
    day: "numeric",
    month: "short",
    year: "numeric"
  });
}

export function getCompanyInitial(company) {
  if (!company) return "C";
  return company.trim().charAt(0).toUpperCase();
}

/**
 * Generates HTML markup for a single opportunity card.
 */
export function renderJobCard(job) {
  const vacancies = Number(job.vacancies ?? 0);
  const isApplied = Boolean(job.alreadyApplied);
  const isClosed = vacancies <= 0;

  let buttonHtml;
  if (isApplied) {
    buttonHtml = `
      <button type="button" class="btn btn-applied" disabled>
        <i data-lucide="check-circle-2"></i>
        <span>Applied</span>
      </button>`;
  } else if (isClosed) {
    buttonHtml = `
      <button type="button" class="btn btn-closed" disabled>
        <i data-lucide="lock"></i>
        <span>Closed</span>
      </button>`;
  } else {
    buttonHtml = `
      <button type="button" class="btn btn-primary apply-btn" data-job-id="${escapeHtml(job.id)}">
        <i data-lucide="send"></i>
        <span>Apply Now</span>
      </button>`;
  }

  let vacancyClass = "job-vacancies";
  let vacancyText = `${vacancies} ${vacancies === 1 ? "vacancy" : "vacancies"} left`;
  if (isClosed) {
    vacancyClass += " none";
    vacancyText = "0 vacancies left";
  } else if (vacancies === 1) {
    vacancyClass += " low";
  }

  const skillsHtml = (job.skills || [])
    .map((skill) => `<span class="skill-chip">${escapeHtml(skill)}</span>`)
    .join("");

  const descriptionText = job.descriptionPreview || job.description || "";

  return `
    <article class="card card-interactive job-card">
      <div class="job-card-top">
        <div class="job-company-row">
          <div class="company-monogram" aria-hidden="true">${escapeHtml(getCompanyInitial(job.company))}</div>
          <div>
            <h3 class="job-title">${escapeHtml(job.title)}</h3>
            <div class="job-company">${escapeHtml(job.company)}</div>
          </div>
        </div>
        <span class="${jobTypeBadgeClass(job.jobType)}">${escapeHtml(formatJobType(job.jobType))}</span>
      </div>

      <div class="job-meta-row">
        <span class="job-meta-item">
          <i data-lucide="map-pin"></i>
          <span>${escapeHtml(job.location)}</span>
        </span>
        <span class="job-meta-item">
          <i data-lucide="calendar"></i>
          <span>Posted ${escapeHtml(formatDate(job.postedAt))}</span>
        </span>
      </div>

      <p class="job-description">${escapeHtml(descriptionText)}</p>

      <div class="skills-list" aria-label="Required skills">
        ${skillsHtml}
      </div>

      <div class="job-card-footer">
        <div>
          <div class="job-stipend">${escapeHtml(job.stipend)}</div>
          <div class="${vacancyClass}">${escapeHtml(vacancyText)}</div>
        </div>
        ${buttonHtml}
      </div>
    </article>
  `;
}

/**
 * Generates skeleton placeholder cards during data loading.
 */
export function renderSkeletonCards(count = 4) {
  return Array.from({ length: count })
    .map(() => `<div class="skeleton-card" aria-hidden="true"></div>`)
    .join("");
}
