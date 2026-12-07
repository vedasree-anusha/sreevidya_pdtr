
import React, { useEffect, useState } from "react";
import { apiDelete, apiGet, apiPost, apiPut } from "./api";
import collegeBuildingPhoto from "./resources/college_building_photo.png";
import "./styles.css";

function Header({ college }) {
  return (
    <header className="header">
      <div className="container nav">
        <a href="#home" className="logo">
          <span className="logo-icon">SV</span>
          <span>{college?.collegeName || "SreeVidya Junior College"}</span>
        </a>

        <nav>
          <a href="#home">Home</a>
          <a href="#about">About</a>
          <a href="#academics">Academics</a>
          <a href="#faculty">Faculty</a>
          <a href="#announcements">Updates</a>
          <a href="#admissions" className="nav-button">Admissions</a>
        </nav>
      </div>
    </header>
  );
}

function Hero({ college }) {
  return (
    <section className="hero" id="home">
      <div className="container hero-content">
        <p className="eyebrow">WELCOME TO SREEVIDYA</p>

        <h1>
          Building Knowledge.
          <br />
          <span>Shaping Futures.</span>
        </h1>

        <p className="hero-description">
          {college?.tagline ||
            "Empowering students with knowledge, confidence and opportunities for a brighter future."}
        </p>

        <div className="hero-actions">
          <a href="#admissions" className="primary-button">
            Apply for Admission
          </a>
          <a href="#about" className="secondary-button">
            Explore College
          </a>
        </div>
      </div>
    </section>
  );
}

function About({ college }) {
  return (
    <section className="section" id="about">
      <div className="container about-grid">
        <div>
          <p className="eyebrow">ABOUT OUR COLLEGE</p>
          <h2>Learning Today, Leading Tomorrow</h2>

          <p>
            {college?.description ||
              "SreeVidya Junior College is committed to providing quality intermediate education and helping students build a strong academic foundation."}
          </p>

          <p>
            We aim to create an environment where students can develop
            their knowledge, skills and confidence.
          </p>

          {college?.principalName && (
            <p className="principal">
              <strong>Principal:</strong> {college.principalName}
            </p>
          )}
        </div>

        <div className="about-highlight">
          <img
            className="about-image"
            src={collegeBuildingPhoto}
            alt="SreeVidya Junior College building"
          />
        </div>
      </div>
    </section>
  );
}

function Academics({ streams }) {
  return (
    <section className="section section-light" id="academics">
      <div className="container">
        <div className="section-heading">
          <p className="eyebrow">ACADEMICS</p>
          <h2>Our Academic Programs</h2>
          <p>
            Explore the intermediate courses offered at our college.
          </p>
        </div>

        {streams.length === 0 ? (
          <p className="empty-message">
            Academic programs will be updated soon.
          </p>
        ) : (
          <div className="card-grid">
            {streams.map((stream) => (
              <article className="info-card" key={stream.id}>
                <div className="card-icon">📚</div>
                <h3>{stream.name}</h3>
                <p>{stream.description}</p>
              </article>
            ))}
          </div>
        )}
      </div>
    </section>
  );
}

function Faculty({ faculty }) {
  return (
    <section className="section" id="faculty">
      <div className="container">
        <div className="section-heading">
          <p className="eyebrow">OUR TEAM</p>
          <h2>Meet Our Faculty</h2>
          <p>
            Dedicated educators committed to guiding our students.
          </p>
        </div>

        {faculty.length === 0 ? (
          <p className="empty-message">
            Faculty profiles will be available soon.
          </p>
        ) : (
          <div className="card-grid">
            {faculty.map((member) => (
              <article className="faculty-card" key={member.id}>
                {member.imageUrl ? (
                  <img
                    src={member.imageUrl}
                    alt={member.name}
                    className="faculty-image"
                  />
                ) : (
                  <div className="faculty-placeholder">👤</div>
                )}

                <h3>{member.name}</h3>
                <p>{member.designation}</p>
                {member.subject && (
                  <span>{member.subject}</span>
                )}
              </article>
            ))}
          </div>
        )}
      </div>
    </section>
  );
}

function Announcements({ announcements }) {
  return (
    <section className="section section-light" id="announcements">
      <div className="container">
        <div className="section-heading">
          <p className="eyebrow">LATEST UPDATES</p>
          <h2>Announcements</h2>
        </div>

        {announcements.length === 0 ? (
          <p className="empty-message">
            No announcements at the moment. Please check back later.
          </p>
        ) : (
          <div className="announcement-list">
            {announcements.map((item) => (
              <article className="announcement-card" key={item.id}>
                <div>
                  <h3>{item.title}</h3>
                  <p>{item.description}</p>
                  {item.createdAt && (
                    <small>
                      {new Date(item.createdAt).toLocaleDateString()}
                    </small>
                  )}
                </div>
              </article>
            ))}
          </div>
        )}
      </div>
    </section>
  );
}

function Admissions() {
  const [formData, setFormData] = useState({
    studentName: "",
    parentName: "",
    phone: "",
    group: "",
    message: "",
  });

  const [submitting, setSubmitting] = useState(false);
  const [feedback, setFeedback] = useState("");

  function handleChange(event) {
    const { name, value } = event.target;

    setFormData((previous) => ({
      ...previous,
      [name]: value,
    }));
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setSubmitting(true);
    setFeedback("");

    try {
      await apiPost("/public/admission-enquiries", formData);

      setFeedback("Your enquiry has been submitted successfully!");

      setFormData({
        studentName: "",
        parentName: "",
        phone: "",
        group: "",
        message: "",
      });
    } catch (error) {
      setFeedback(
        error.message || "Unable to submit your enquiry. Please try again."
      );
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <section className="section admissions-section" id="admissions">
      <div className="container admissions-grid">
        <div>
          <p className="eyebrow">ADMISSIONS</p>
          <h2>Start Your Journey With Us</h2>
          <p>
            Interested in joining SreeVidya Junior College?
            Submit an enquiry and our team will get in touch with you.
          </p>
        </div>

        <form className="admission-form" onSubmit={handleSubmit}>
          <h3>Admission Enquiry</h3>

          <label htmlFor="studentName">Student Name</label>
          <input
            id="studentName"
            name="studentName"
            value={formData.studentName}
            onChange={handleChange}
            placeholder="Enter student name"
            required
          />

          <label htmlFor="parentName">Parent Name</label>
          <input
            id="parentName"
            name="parentName"
            value={formData.parentName}
            onChange={handleChange}
            placeholder="Enter parent name"
            required
          />

          <label htmlFor="phone">Phone Number</label>
          <input
            id="phone"
            name="phone"
            type="tel"
            value={formData.phone}
            onChange={handleChange}
            placeholder="Enter phone number"
            required
          />

          <label htmlFor="group">Interested Group</label>
          <select
            id="group"
            name="group"
            value={formData.group}
            onChange={handleChange}
            required
          >
            <option value="">Select a group</option>
            <option value="MPC">MPC</option>
            <option value="BiPC">BiPC</option>
            <option value="CEC">CEC</option>
            <option value="MEC">MEC</option>
          </select>

          <label htmlFor="message">Message (Optional)</label>
          <textarea
            id="message"
            name="message"
            value={formData.message}
            onChange={handleChange}
            placeholder="Any questions or additional information?"
            rows="4"
          />

          <button
            type="submit"
            className="primary-button submit-button"
            disabled={submitting}
          >
            {submitting ? "Submitting..." : "Submit Enquiry"}
          </button>

          {feedback && (
            <p className="form-feedback" role="status">
              {feedback}
            </p>
          )}
        </form>
      </div>
    </section>
  );
}

function Contact({ college }) {
  return (
    <section className="section section-light" id="contact">
      <div className="container">
        <div className="section-heading">
          <p className="eyebrow">GET IN TOUCH</p>
          <h2>Contact Us</h2>
        </div>

        <div className="contact-grid">
          <div className="contact-card">
            <span>📍</span>
            <h3>Address</h3>
            <p>{college?.address || "Address will be updated soon."}</p>
          </div>

          <div className="contact-card">
            <span>📞</span>
            <h3>Phone</h3>
            <p>{college?.phone || "Contact number will be updated soon."}</p>
          </div>

          <div className="contact-card">
            <span>✉️</span>
            <h3>Email</h3>
            <p>{college?.email || "Email will be updated soon."}</p>
          </div>
        </div>
      </div>
    </section>
  );
}

function Footer({ college }) {
  return (
    <footer className="footer">
      <div className="container">
        <h3>{college?.collegeName || "SreeVidya Junior College"}</h3>
        <p>{college?.tagline || "Building Knowledge. Shaping Futures."}</p>
        <a className="admin-login-link" href="/admin/login">
          Admin Login
        </a>
        <p className="copyright">
          © {new Date().getFullYear()} SreeVidya Junior College.
          All rights reserved.
        </p>
      </div>
    </footer>
  );
}

const adminSections = {
  college: {
    title: "College Details",
    fields: [
      { name: "collegeName", label: "College name", required: true },
      { name: "tagline", label: "Tagline" },
      { name: "description", label: "Description", type: "textarea" },
      { name: "address", label: "Address", type: "textarea" },
      { name: "phone", label: "Phone" },
      { name: "email", label: "Email", type: "email" },
      { name: "principalName", label: "Principal name" },
    ],
  },
  faculty: {
    title: "Faculty",
    endpoint: "/admin/faculty",
    fields: [
      { name: "fullName", label: "Full name", required: true },
      { name: "designation", label: "Designation" },
      { name: "qualification", label: "Qualification" },
      { name: "subjects", label: "Subjects" },
      { name: "biography", label: "Biography", type: "textarea" },
      { name: "photoUrl", label: "Photo URL", type: "url" },
      { name: "displayOrder", label: "Display order", type: "number", initial: 0 },
      { name: "published", label: "Visible on public site", type: "checkbox", initial: false },
    ],
  },
  streams: {
    title: "Academic Streams",
    endpoint: "/admin/streams",
    fields: [
      { name: "name", label: "Name", required: true },
      { name: "description", label: "Description", type: "textarea" },
      { name: "displayOrder", label: "Display order", type: "number", initial: 0 },
      { name: "active", label: "Visible on public site", type: "checkbox", initial: true },
    ],
  },
  announcements: {
    title: "Announcements",
    endpoint: "/admin/announcements",
    fields: [
      { name: "title", label: "Title", required: true },
      { name: "description", label: "Description", type: "textarea" },
      { name: "publishedOn", label: "Publish date", type: "date", required: true },
      { name: "active", label: "Visible on public site", type: "checkbox", initial: true },
    ],
  },
};

function AdminFields({ fields, values, onChange }) {
  return fields.map((field) => (
    <label
      className={field.type === "checkbox" ? "admin-checkbox-field" : ""}
      key={field.name}
      htmlFor={`admin-${field.name}`}
    >
      {field.type === "checkbox" ? (
        <>
          <input
            id={`admin-${field.name}`}
            type="checkbox"
            checked={Boolean(values[field.name])}
            onChange={(event) => onChange(field.name, event.target.checked)}
          />
          {field.label}
        </>
      ) : (
        <>
          {field.label}
          {field.type === "textarea" ? (
            <textarea
              id={`admin-${field.name}`}
              value={values[field.name] ?? ""}
              required={field.required}
              rows="3"
              onChange={(event) => onChange(field.name, event.target.value)}
            />
          ) : (
            <input
              id={`admin-${field.name}`}
              type={field.type || "text"}
              value={values[field.name] ?? ""}
              required={field.required}
              onChange={(event) =>
                onChange(
                  field.name,
                  field.type === "number" && event.target.value !== ""
                    ? Number(event.target.value)
                    : event.target.value
                )
              }
            />
          )}
        </>
      )}
    </label>
  ));
}

function emptyValues(fields) {
  return Object.fromEntries(
    fields.map((field) => [
      field.name,
      field.initial ?? (field.type === "checkbox" ? false : ""),
    ])
  );
}

function AdminCollection({
  section,
  items,
  accessToken,
  onRefresh,
}) {
  const [values, setValues] = useState(() => emptyValues(section.fields));
  const [editingId, setEditingId] = useState(null);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  function startCreate() {
    setEditingId(null);
    setValues(emptyValues(section.fields));
    setError("");
  }

  function startEdit(item) {
    setEditingId(item.id);
    setValues(
      Object.fromEntries(
        section.fields.map((field) => [
          field.name,
          item[field.name] ?? field.initial ?? "",
        ])
      )
    );
    setError("");
  }

  function updateField(name, value) {
    setValues((current) => ({ ...current, [name]: value }));
  }

  async function save(event) {
    event.preventDefault();
    setSaving(true);
    setError("");
    try {
      if (editingId === null) {
        await apiPost(section.endpoint, values, accessToken);
      } else {
        await apiPut(`${section.endpoint}/${editingId}`, values, accessToken);
      }
      await onRefresh();
      startCreate();
    } catch (saveError) {
      setError(saveError.message || `Unable to save ${section.title.toLowerCase()}.`);
    } finally {
      setSaving(false);
    }
  }

  async function hideItem(item) {
    setError("");
    try {
      await apiDelete(`${section.endpoint}/${item.id}`, accessToken);
      await onRefresh();
    } catch (deleteError) {
      setError(deleteError.message || "Unable to hide this item.");
    }
  }

  return (
    <div className="admin-content-grid">
      <form className="admission-form admin-editor" onSubmit={save}>
        <h2>{editingId === null ? `Add ${section.title}` : `Edit ${section.title}`}</h2>
        <AdminFields fields={section.fields} values={values} onChange={updateField} />
        <div className="admin-form-actions">
          <button className="primary-button" type="submit" disabled={saving}>
            {saving ? "Saving..." : editingId === null ? "Add" : "Save changes"}
          </button>
          {editingId !== null && (
            <button className="secondary-button admin-cancel" type="button" onClick={startCreate}>
              Cancel
            </button>
          )}
        </div>
        {error && <p className="admin-login-error" role="alert">{error}</p>}
      </form>

      <section className="admin-items">
        <h2>Existing {section.title}</h2>
        {items.length === 0 ? (
          <p className="empty-message">No items yet.</p>
        ) : (
          <ul>
            {items.map((item) => {
              const labelField = section.fields.find(
                (field) => field.type !== "checkbox"
              );
              const isVisible = item.published ?? item.active ?? true;
              return (
                <li className="admin-item" key={item.id}>
                  <div>
                    <strong>{item[labelField.name] || section.title}</strong>
                    <span>{isVisible ? "Published" : "Hidden"}</span>
                  </div>
                  <div className="admin-item-actions">
                    <button type="button" onClick={() => startEdit(item)}>Edit</button>
                    {isVisible && (
                      <button type="button" onClick={() => hideItem(item)}>Hide</button>
                    )}
                  </div>
                </li>
              );
            })}
          </ul>
        )}
      </section>
    </div>
  );
}

function AdminContentManager({ accessToken, onLogout }) {
  const [content, setContent] = useState(null);
  const [sectionName, setSectionName] = useState("college");
  const [loadingContent, setLoadingContent] = useState(true);
  const [loadError, setLoadError] = useState("");
  const [collegeValues, setCollegeValues] = useState(null);
  const [savingCollege, setSavingCollege] = useState(false);

  async function loadContent() {
    const data = await apiGet("/admin/content", accessToken);
    setContent(data);
    setCollegeValues({
      collegeName: data.college.collegeName || "",
      tagline: data.college.tagline || "",
      description: data.college.description || "",
      address: data.college.address || "",
      phone: data.college.phone || "",
      email: data.college.email || "",
      principalName: data.college.principalName || "",
    });
  }

  useEffect(() => {
    let active = true;
    apiGet("/admin/content", accessToken)
      .then((data) => {
        if (active) {
          setContent(data);
          setCollegeValues({
            collegeName: data.college.collegeName || "",
            tagline: data.college.tagline || "",
            description: data.college.description || "",
            address: data.college.address || "",
            phone: data.college.phone || "",
            email: data.college.email || "",
            principalName: data.college.principalName || "",
          });
        }
      })
      .catch((loadErrorValue) => {
        if (active) setLoadError(loadErrorValue.message || "Unable to load admin content.");
      })
      .finally(() => {
        if (active) setLoadingContent(false);
      });

    return () => { active = false; };
  }, [accessToken]);

  async function saveCollege(event) {
    event.preventDefault();
    setSavingCollege(true);
    setLoadError("");
    try {
      await apiPut("/admin/college", collegeValues, accessToken);
      await loadContent();
    } catch (saveError) {
      setLoadError(saveError.message || "Unable to save college details.");
    } finally {
      setSavingCollege(false);
    }
  }

  if (loadingContent) {
    return <p className="admin-loading">Loading editable college content...</p>;
  }

  if (!content) {
    return (
      <div className="admin-load-error" role="alert">
        <p>{loadError}</p>
        <button type="button" className="primary-button" onClick={() => {
          setLoadingContent(true);
          loadContent().catch((error) => setLoadError(error.message)).finally(() => setLoadingContent(false));
        }}>Retry</button>
        <button type="button" className="admin-error-signout" onClick={onLogout}>
          Sign Out
        </button>
      </div>
    );
  }

  const section = adminSections[sectionName];
  const collectionItems = {
    faculty: content.faculty,
    streams: content.streams,
    announcements: content.announcements,
  };

  return (
    <main className="admin-workspace">
      <header className="admin-workspace-header">
        <div>
          <span className="logo-icon">SV</span>
          <div>
            <p className="eyebrow">ADMINISTRATION</p>
            <h1>Manage Website Content</h1>
          </div>
        </div>
        <button type="button" className="secondary-button admin-logout" onClick={onLogout}>
          Sign Out
        </button>
      </header>

      <nav className="admin-tabs" aria-label="Content sections">
        {Object.entries(adminSections).map(([key, item]) => (
          <button
            key={key}
            type="button"
            className={sectionName === key ? "active" : ""}
            aria-current={sectionName === key ? "page" : undefined}
            onClick={() => setSectionName(key)}
          >
            {item.title}
          </button>
        ))}
      </nav>

      {loadError && <p className="admin-login-error" role="alert">{loadError}</p>}

      {sectionName === "college" ? (
        <form className="admission-form admin-college-form" onSubmit={saveCollege}>
          <h2>Edit College Details</h2>
          <AdminFields
            fields={section.fields}
            values={collegeValues}
            onChange={(name, value) =>
              setCollegeValues((current) => ({ ...current, [name]: value }))
            }
          />
          <button className="primary-button submit-button" type="submit" disabled={savingCollege}>
            {savingCollege ? "Saving..." : "Save college details"}
          </button>
        </form>
      ) : (
        <AdminCollection
          key={sectionName}
          section={section}
          items={collectionItems[sectionName]}
          accessToken={accessToken}
          onRefresh={loadContent}
        />
      )}
    </main>
  );
}

function AdminLogin() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [dashboard, setDashboard] = useState(null);
  const [checkingSession, setCheckingSession] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    const accessToken = sessionStorage.getItem("adminAccessToken");

    if (!accessToken) {
      setCheckingSession(false);
      return () => {
        active = false;
      };
    }

    apiGet("/admin/dashboard", accessToken)
      .then((data) => {
        if (active) {
          setDashboard(data);
        }
      })
      .catch(() => {
        sessionStorage.removeItem("adminAccessToken");
        if (active) {
          setError("Your session expired. Please sign in again.");
        }
      })
      .finally(() => {
        if (active) {
          setCheckingSession(false);
        }
      });

    return () => {
      active = false;
    };
  }, []);

  async function handleLogin(event) {
    event.preventDefault();
    setSubmitting(true);
    setError("");

    try {
      const login = await apiPost("/auth/login", { email, password });

      if (!login.roles?.includes("ADMIN")) {
        throw new Error("This account does not have administrator access.");
      }

      const dashboardData = await apiGet(
        "/admin/dashboard",
        login.accessToken
      );

      sessionStorage.setItem("adminAccessToken", login.accessToken);
      setDashboard(dashboardData);
      setPassword("");
      window.history.replaceState({}, "", "/admin");
    } catch (loginError) {
      setError(loginError.message || "Unable to sign in. Please try again.");
    } finally {
      setSubmitting(false);
    }
  }

  function handleLogout() {
    sessionStorage.removeItem("adminAccessToken");
    setDashboard(null);
    setPassword("");
    setError("");
    window.history.replaceState({}, "", "/admin/login");
  }

  if (checkingSession) {
    return (
      <div className="page-status">
        <h2>Checking admin session...</h2>
      </div>
    );
  }

  if (dashboard) {
    return <AdminContentManager accessToken={sessionStorage.getItem("adminAccessToken")} onLogout={handleLogout} />;
  }

  return (
    <main className="admin-page">
      <form className="admission-form admin-card" onSubmit={handleLogin}>
        <a className="admin-back-link" href="/">
          ← Back to website
        </a>
        <span className="logo-icon admin-logo">SV</span>
        <p className="eyebrow">SREEVIDYA JUNIOR COLLEGE</p>
        <h1>Admin Login</h1>

        <label htmlFor="adminEmail">Email</label>
        <input
          id="adminEmail"
          name="email"
          type="email"
          autoComplete="username"
          value={email}
          onChange={(event) => setEmail(event.target.value)}
          required
        />

        <label htmlFor="adminPassword">Password</label>
        <input
          id="adminPassword"
          name="password"
          type="password"
          autoComplete="current-password"
          value={password}
          onChange={(event) => setPassword(event.target.value)}
          required
        />

        <button
          type="submit"
          className="primary-button submit-button"
          disabled={submitting}
        >
          {submitting ? "Signing in..." : "Sign In"}
        </button>

        {error && (
          <p className="admin-login-error" role="alert">
            {error}
          </p>
        )}
      </form>
    </main>
  );
}

function PublicSite() {
  const [college, setCollege] = useState(null);
  const [streams, setStreams] = useState([]);
  const [faculty, setFaculty] = useState([]);
  const [announcements, setAnnouncements] = useState([]);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadWebsiteData() {
      try {
        const [
          collegeData,
          streamsData,
          facultyData,
          announcementsData,
        ] = await Promise.all([
          apiGet("/public/college"),
          apiGet("/public/streams"),
          apiGet("/public/faculty"),
          apiGet("/public/announcements"),
        ]);

        setCollege(collegeData);
        setStreams(streamsData);
        setFaculty(facultyData);
        setAnnouncements(announcementsData);
      } catch (err) {
        setError(
          "Unable to load college information. Please check whether the backend is running."
        );
        console.error("Website API error:", err);
      } finally {
        setLoading(false);
      }
    }

    loadWebsiteData();
  }, []);

  if (loading) {
    return (
      <div className="page-status">
        <h2>Loading SreeVidya Junior College...</h2>
      </div>
    );
  }

  if (error) {
    return (
      <div className="page-status error">
        <h2>Something went wrong</h2>
        <p>{error}</p>
        <button
          className="primary-button"
          onClick={() => window.location.reload()}
        >
          Retry
        </button>
      </div>
    );
  }

  return (
    <>
      <Header college={college} />
      <main>
        <Hero college={college} />
        <About college={college} />
        <Academics streams={streams} />
        <Faculty faculty={faculty} />
        <Announcements announcements={announcements} />
        <Admissions />
        <Contact college={college} />
      </main>
      <Footer college={college} />
    </>
  );
}

export default function App() {
  return window.location.pathname.startsWith("/admin") ? (
    <AdminLogin />
  ) : (
    <PublicSite />
  );
}
