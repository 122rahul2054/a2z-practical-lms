
import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import {
  Atom,
  Bot,
  BookOpen,
  CheckCircle2,
  ChevronRight,
  ClipboardCheck,
  CreditCard,
  FlaskConical,
  GraduationCap,
  LogOut,
  Menu,
  MessageCircle,
  Send,
  ShieldCheck,
  User,
  X,
  Headphones,
  LifeBuoy,
  Mail,
  Phone,
  MessageSquare,
  ArrowLeft,
  Sparkles
} from "lucide-react";
import { SITE_CONFIG } from "./config";

const API = "/api";

const getToken = () => localStorage.getItem("cpa_token");

async function api(path, options = {}) {
  const headers = {
    "Content-Type": "application/json",
    ...(options.headers || {})
  };

  if (getToken()) {
    headers.Authorization = `Bearer ${getToken()}`;
  }

  const response = await fetch(`${API}${path}`, {
    ...options,
    headers
  });

  const raw = await response.text();
  let data = null;

  try {
    data = raw ? JSON.parse(raw) : null;
  } catch {
    data = raw;
  }

  if (!response.ok) {
    throw new Error(
      data?.message ||
      data?.detail ||
      data?.error ||
      (typeof data === "string" ? data : "Request failed")
    );
  }

  return data;
}

const money = n =>
  new Intl.NumberFormat("en-IN", {
    style: "currency",
    currency: "INR",
    maximumFractionDigits: 0
  }).format(n);

const boardMeta = {
  CBSE: {
    full: "Central Board of Secondary Education",
    emoji: "🧪",
    color: "from-sky-500 to-blue-700"
  },
  ICSE: {
    full: "Indian Certificate of Secondary Education",
    emoji: "⚗️",
    color: "from-violet-500 to-indigo-700"
  },
  RBSE: {
    full: "Rajasthan Board of Secondary Education",
    emoji: "🔬",
    color: "from-orange-500 to-rose-600"
  },
  HSC: {
    full: "Higher Secondary Certificate",
    emoji: "🧫",
    color: "from-emerald-500 to-teal-700"
  },
  GSEB: {
    full: "Gujarat Secondary and Higher Secondary Education Board",
    emoji: "🧬",
    color: "from-amber-500 to-orange-700"
  }
};

// HEADER

function Header({ user, onLogout }) {
  return (
    <header className="sticky top-0 z-40 border-b border-slate-200 bg-white/95 backdrop-blur">
      <div className="container-shell flex h-16 items-center justify-between">
        <Link to="/" className="flex items-center gap-2.5">
          <span className="grid h-10 w-10 place-items-center rounded-2xl bg-teal-700 text-white">
            <Atom size={23} />
          </span>

          <span>
            <b className="block text-sm">{SITE_CONFIG.academyName}</b>
            <small className="font-bold uppercase tracking-[.2em] text-teal-700">
              Chemistry Practical Courses
            </small>
          </span>
        </Link>

        <nav className="flex items-center gap-3 text-sm font-bold">
          <a
            className="hidden text-slate-600 hover:text-teal-700 sm:block"
            href="#courses"
          >
            Courses
          </a>

          {user && (
            <span className="hidden text-slate-500 sm:block">
              {user.fullName}
            </span>
          )}

          {user ? (
            <>
              <a
                href="#dashboard"
                className="rounded-xl bg-teal-50 px-3 py-2 text-teal-800"
              >
                Dashboard
              </a>

              <button
                onClick={onLogout}
                className="rounded-xl border border-slate-200 p-2 text-slate-600"
                title="Logout"
              >
                <LogOut size={17} />
              </button>
            </>
          ) : (
            <a
              href="#account"
              className="rounded-xl bg-teal-700 px-4 py-2.5 text-white"
            >
              Login / Register
            </a>
          )}
        </nav>
      </div>
    </header>
  );
}

// AUTHENTICATION

function AuthPanel({ onAuth }) {
  const [mode, setMode] = useState("login");
  const [step, setStep] = useState("details");

  const [form, setForm] = useState({
    fullName: "",
    email: "",
    mobile: "",
    password: ""
  });

  const [otp, setOtp] = useState("");
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  const [busy, setBusy] = useState(false);

  const change = e =>
    setForm({
      ...form,
      [e.target.name]: e.target.value
    });

  const submit = async e => {
    e.preventDefault();

    setError("");
    setMessage("");
    setBusy(true);

    try {
      if (mode === "register") {
        await api("/auth/register", {
          method: "POST",
          body: JSON.stringify({
            fullName: form.fullName,
            email: form.email,
            mobile: form.mobile,
            password: form.password
          })
        });

        setStep("otp");
        setMessage("OTP sent. Check your inbox and spam folder.");
      } else {
        const result = await api("/auth/login", {
          method: "POST",
          body: JSON.stringify({
            email: form.email,
            password: form.password
          })
        });

        localStorage.setItem("cpa_token", result.token);

        onAuth({
          fullName: result.fullName,
          email: result.email,
          mobile: result.mobile,
          role: result.role
        });
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  };

  const verify = async e => {
    e.preventDefault();

    setError("");
    setBusy(true);

    try {
      const result = await api("/auth/verify-email", {
        method: "POST",
        body: JSON.stringify({
          email: form.email,
          otp
        })
      });

      localStorage.setItem("cpa_token", result.token);

      onAuth({
        fullName: result.fullName,
        email: result.email,
        mobile: result.mobile,
        role: result.role
      });
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  };

  const resend = async () => {
    setError("");
    setMessage("");
    setBusy(true);

    try {
      const result = await api("/auth/resend-otp", {
        method: "POST",
        body: JSON.stringify({
          email: form.email
        })
      });

      setMessage(result.message || "A new OTP has been sent.");
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  };

  const switchMode = next => {
    setMode(next);
    setStep("details");
    setError("");
    setMessage("");
    setOtp("");
  };

  return (
    <section
      id="account"
      className="rounded-3xl border border-slate-200 bg-white p-6 shadow-soft"
    >
      <p className="eyebrow">Student account</p>

      <h2 className="mt-2 text-2xl font-black">
        {step === "otp"
          ? "Verify your email"
          : mode === "login"
          ? "Welcome back"
          : "Create your account"}
      </h2>

      <p className="mt-2 text-sm text-slate-500">
        {step === "otp"
          ? `Enter the 6-digit code sent to ${form.email}.`
          : "Your student details are collected directly by this LMS."}
      </p>

      {step === "details" && (
        <>
          <div className="mt-5 flex rounded-xl bg-slate-100 p-1">
            <button
              onClick={() => switchMode("login")}
              className={`flex-1 rounded-lg py-2 text-sm font-bold ${
                mode === "login" ? "bg-white shadow-sm" : "text-slate-500"
              }`}
            >
              Login
            </button>

            <button
              onClick={() => switchMode("register")}
              className={`flex-1 rounded-lg py-2 text-sm font-bold ${
                mode === "register" ? "bg-white shadow-sm" : "text-slate-500"
              }`}
            >
              Register
            </button>
          </div>

          <form onSubmit={submit} className="mt-4 space-y-3">
            {mode === "register" && (
              <input
                className="field"
                name="fullName"
                value={form.fullName}
                onChange={change}
                placeholder="Full name"
                maxLength="100"
                required
              />
            )}

            <input
              className="field"
              type="email"
              name="email"
              value={form.email}
              onChange={change}
              placeholder="Email address"
              autoComplete="email"
              required
            />

            {mode === "register" && (
              <input
                className="field"
                name="mobile"
                value={form.mobile}
                onChange={change}
                placeholder="Mobile number (optional)"
                maxLength="20"
              />
            )}

            <input
              className="field"
              type="password"
              name="password"
              value={form.password}
              onChange={change}
              placeholder="Password (minimum 8 characters)"
              minLength="8"
              maxLength="72"
              autoComplete={
                mode === "login" ? "current-password" : "new-password"
              }
              required
            />

            {error && (
              <p className="rounded-lg bg-red-50 p-3 text-sm text-red-700">
                {error}
              </p>
            )}

            {message && (
              <p className="rounded-lg bg-emerald-50 p-3 text-sm text-emerald-700">
                {message}
              </p>
            )}

            <button disabled={busy} className="btn-primary w-full justify-center">
              {busy
                ? "Please wait..."
                : mode === "login"
                ? "Login to account"
                : "Send verification OTP"}
            </button>
          </form>
        </>
      )}

      {step === "otp" && (
        <form onSubmit={verify} className="mt-5 space-y-3">
          <input
            className="field text-center text-xl tracking-[.5em]"
            inputMode="numeric"
            autoComplete="one-time-code"
            pattern="[0-9]{6}"
            maxLength="6"
            value={otp}
            onChange={e =>
              setOtp(e.target.value.replace(/\D/g, "").slice(0, 6))
            }
            placeholder="000000"
            required
          />

          {error && (
            <p className="rounded-lg bg-red-50 p-3 text-sm text-red-700">
              {error}
            </p>
          )}

          {message && (
            <p className="rounded-lg bg-emerald-50 p-3 text-sm text-emerald-700">
              {message}
            </p>
          )}

          <button
            disabled={busy || otp.length !== 6}
            className="btn-primary w-full justify-center"
          >
            {busy ? "Verifying..." : "Verify email and create account"}
          </button>

          <button
            type="button"
            disabled={busy}
            onClick={resend}
            className="w-full rounded-xl border border-slate-200 px-4 py-3 text-sm font-bold text-slate-700"
          >
            Resend OTP
          </button>

          <button
            type="button"
            onClick={() => {
              setStep("details");
              setError("");
              setMessage("");
            }}
            className="w-full text-sm font-semibold text-slate-500"
          >
            Back to registration
          </button>
        </form>
      )}
    </section>
  );
}

// COURSE CARD

function CourseCard({ course, onBuy, enrolled }) {
  const meta = boardMeta[course.board] || {};

  return (
    <article className="overflow-hidden rounded-3xl border border-slate-200 bg-white shadow-soft transition hover:-translate-y-1">
      <div
        className={`relative flex h-32 items-center justify-between bg-gradient-to-br ${
          meta.color || "from-teal-500 to-emerald-700"
        } p-6 text-white`}
      >
        <div>
          <p className="text-xs font-bold uppercase tracking-[.2em] text-white/75">
            Board course
          </p>

          <h3 className="mt-1 text-3xl font-black">{course.board}</h3>

          <p className="mt-1 text-xs text-white/80">{meta.full}</p>
        </div>

        <span className="text-5xl">{meta.emoji}</span>
      </div>

      <div className="p-5">
        <div className="flex items-center justify-between">
          <span className="rounded-full bg-teal-50 px-3 py-1 text-xs font-bold text-teal-800">
            149 practicals
          </span>

          <b>{money(SITE_CONFIG.price)}</b>
        </div>

        <h4 className="mt-4 font-extrabold">{course.title}</h4>

        <p className="mt-2 text-sm leading-6 text-slate-500">
          Chemistry-only practical lessons organised for {course.board} students.
        </p>

        {enrolled ? (
          <span className="mt-5 flex items-center gap-2 rounded-xl bg-emerald-50 px-4 py-3 text-sm font-bold text-emerald-800">
            <CheckCircle2 size={17} />
            Purchased · Access approved
          </span>
        ) : (
          <button
            onClick={() => onBuy(course)}
            className="mt-5 flex w-full items-center justify-between rounded-xl bg-slate-900 px-4 py-3 text-sm font-bold text-white hover:bg-teal-800"
          >
            Buy course
            <ChevronRight size={17} />
          </button>
        )}
      </div>
    </article>
  );
}

// PAYMENT MODAL

function PaymentModal({ course, onClose, user, onSubmitted }) {
  const [txn, setTxn] = useState("");
  const [note, setNote] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const [qrError, setQrError] = useState(false);

  const upi = `upi://pay?pa=${encodeURIComponent(
    SITE_CONFIG.upiId
  )}&pn=${encodeURIComponent(
    SITE_CONFIG.upiName
  )}&am=${SITE_CONFIG.price}&cu=INR&tn=${encodeURIComponent(
    course.board + " Chemistry Practical Course"
  )}`;

  const submit = async e => {
    e.preventDefault();
    setError("");
    setBusy(true);

    try {
      await api("/payments", {
        method: "POST",
        body: JSON.stringify({
          courseId: course.id,
          transactionId: txn,
          amount: Number(SITE_CONFIG.price),
          note
        })
      });

      onSubmitted();
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 grid place-items-center overflow-y-auto bg-slate-950/60 p-4">
      <div className="my-6 w-full max-w-3xl rounded-3xl bg-white p-6 shadow-2xl md:p-8">
        <div className="flex items-start justify-between">
          <div>
            <p className="eyebrow">Secure course enrolment request</p>
            <h2 className="mt-1 text-2xl font-black">
              Purchase {course.board} course
            </h2>
            <p className="mt-2 text-sm text-slate-500">
              Logged in as {user.email}
            </p>
          </div>

          <button onClick={onClose} className="rounded-xl bg-slate-100 p-2">
            <X />
          </button>
        </div>

        <div className="mt-6 grid gap-6 md:grid-cols-2">
          <div className="rounded-2xl bg-slate-50 p-5">
            <p className="text-sm font-bold text-slate-500">Amount to pay</p>
            <p className="mt-1 text-4xl font-black">
              {money(SITE_CONFIG.price)}
            </p>

            <div className="mt-5 grid min-h-48 place-items-center rounded-xl border border-dashed border-slate-300 bg-white p-4">
              {qrError ? (
                <p className="text-center text-xs text-slate-400">
                  Add your QR image at public/payment-qr.png
                </p>
              ) : (
                <img
                  src={SITE_CONFIG.qrImage}
                  alt="UPI QR code"
                  className="max-h-48 max-w-full object-contain"
                  onError={() => setQrError(true)}
                />
              )}
            </div>

            <p className="mt-4 text-xs font-bold uppercase tracking-wider text-slate-500">
              UPI ID
            </p>

            <p className="mt-1 break-all font-bold">{SITE_CONFIG.upiId}</p>

            <a
              href={upi}
              className="mt-4 flex justify-center rounded-xl bg-teal-700 px-4 py-3 text-sm font-extrabold text-white"
            >
              Pay using UPI app
            </a>
          </div>

          <form onSubmit={submit} className="space-y-3">
            <h3 className="font-extrabold">Submit your payment details</h3>

            <div className="rounded-xl bg-teal-50 p-3 text-xs leading-5 text-teal-900">
              Your account details: <b>{user.fullName}</b> · {user.email}
            </div>

            <label className="block text-xs font-bold text-slate-600">
              UPI transaction / UTR reference ID
            </label>

            <input
              required
              className="field"
              value={txn}
              onChange={e => setTxn(e.target.value)}
              placeholder="Enter transaction reference number"
            />

            <label className="block text-xs font-bold text-slate-600">
              Amount paid (₹)
            </label>

            <input
              required
              type="number"
              className="field"
              value={SITE_CONFIG.price}
              readOnly
            />

            <label className="block text-xs font-bold text-slate-600">
              Additional note (optional)
            </label>

            <textarea
              className="field min-h-24"
              value={note}
              onChange={e => setNote(e.target.value)}
              placeholder="Any payment details..."
            />

            <p className="text-xs leading-5 text-slate-500">
              Your request will remain pending until the admin verifies the payment.
            </p>

            {error && (
              <p className="rounded-lg bg-red-50 p-3 text-sm text-red-700">
                {error}
              </p>
            )}

            <button
              disabled={busy}
              className="btn-primary w-full justify-center"
            >
              {busy ? "Submitting..." : "Submit for manual verification"}
            </button>
          </form>
        </div>

        <p className="mt-5 text-center text-xs text-slate-400">
          Never enter or share your UPI PIN or OTP on this website.
        </p>
      </div>
    </div>
  );
}

// STUDENT DASHBOARD

function StudentDashboard({ user }) {
  const [courses, setCourses] = useState([]);
  const [payments, setPayments] = useState([]);
  const [liveClasses, setLiveClasses] = useState([]);
  const [resources, setResources] = useState([]);
  const [error, setError] = useState("");

  const load = async () => {
    try {
      const [c, p, l, r] = await Promise.all([
        api("/me/enrollments"),
        api("/payments/mine"),
        api("/me/live-classes"),
        api("/me/course-resources")
      ]);

      setCourses(c);
      setPayments(p);
      setLiveClasses(l);
      setResources(r);
      setError("");
    } catch (e) {
      setError(e.message);
    }
  };

  useEffect(() => {
    load();
  }, []);

  return (
    <section
      id="dashboard"
      className="scroll-mt-24 rounded-3xl border border-slate-200 bg-white p-6 shadow-soft"
    >
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <p className="eyebrow">Student dashboard</p>
          <h2 className="mt-1 text-2xl font-black">
            Hello, {user.fullName}
          </h2>
          <p className="mt-1 text-sm text-slate-500">{user.email}</p>
        </div>

        <span className="rounded-full bg-teal-50 px-3 py-2 text-xs font-bold text-teal-800">
          Student account
        </span>
      </div>

      {error && (
        <p className="mt-4 rounded-lg bg-red-50 p-3 text-sm text-red-700">
          {error}
        </p>
      )}

      <div className="mt-7">
        <h3 className="font-extrabold">
          Learning links for your purchased courses
        </h3>

        <p className="mt-1 text-xs text-slate-500">
          Meet, YouTube, Zoom, WhatsApp, Drive and other links shared for your courses.
        </p>

        {resources.length ? (
          resources.map(r => (
            <div
              key={r.id}
              className="mt-3 rounded-2xl border border-teal-200 bg-teal-50/50 p-4"
            >
              <div className="flex flex-wrap items-start justify-between gap-2">
                <div>
                  <b>{r.title}</b>

                  <p className="mt-1 text-sm text-slate-600">
                    {r.board} · {r.courseTitle} · {r.linkType}
                  </p>

                  {r.description && (
                    <p className="mt-1 text-sm text-slate-500">
                      {r.description}
                    </p>
                  )}

                  <p className="mt-1 text-xs text-slate-400">
                    Shared {r.createdAt ? new Date(r.createdAt).toLocaleString() : ""}
                  </p>
                </div>

                <span className="rounded-full bg-emerald-100 px-2.5 py-1 text-xs font-bold text-emerald-800">
                  Your course
                </span>
              </div>

              <a
                href={r.url}
                target="_blank"
                rel="noreferrer"
                className="mt-3 inline-flex rounded-xl bg-teal-700 px-4 py-2.5 text-sm font-bold text-white hover:bg-teal-800"
              >
                Open {r.linkType} link
              </a>
            </div>
          ))
        ) : (
          <p className="mt-3 rounded-xl border border-dashed p-5 text-sm text-slate-500">
            No learning links have been shared for your purchased courses yet.
          </p>
        )}
      </div>

      <div className="mt-7">
        <h3 className="font-extrabold">My individual live classes</h3>

        <p className="mt-1 text-xs text-slate-500">
          Personal Google Meet classes assigned to your account.
        </p>

        {liveClasses.map(l => (
          <div
            key={l.id}
            className="mt-3 rounded-2xl border border-slate-200 p-4"
          >
            <b>{l.title}</b>

            <p className="mt-1 text-sm text-slate-600">
              {l.board} · {l.courseTitle} · {new Date(l.scheduledAt).toLocaleString()}
            </p>

            <a
              href={l.meetUrl}
              target="_blank"
              rel="noreferrer"
              className="mt-3 inline-flex rounded-xl bg-slate-800 px-4 py-2.5 text-sm font-bold text-white"
            >
              Join Google Meet
            </a>
          </div>
        ))}
      </div>

      <div className="mt-7 grid gap-6 lg:grid-cols-2">
        <div>
          <h3 className="font-extrabold">Purchased courses</h3>

          {courses.length ? (
            courses.map(c => (
              <div
                key={c.id}
                className="mt-3 flex items-center justify-between rounded-xl bg-emerald-50 p-4"
              >
                <div>
                  <b>{c.board} Chemistry Practicals</b>
                  <p className="mt-1 text-xs text-slate-600">
                    149 practical lessons
                  </p>
                </div>

                <span className="text-xs font-bold text-emerald-800">
                  Unlocked
                </span>
              </div>
            ))
          ) : (
            <p className="mt-3 rounded-xl border border-dashed p-5 text-sm text-slate-500">
              No approved courses yet.
            </p>
          )}
        </div>

        <div>
          <h3 className="font-extrabold">Payment requests</h3>

          {payments.length ? (
            payments.map(p => (
              <div
                key={p.id}
                className="mt-3 rounded-xl border border-slate-200 p-4"
              >
                <div className="flex items-center justify-between">
                  <b>{p.board} course</b>

                  <span
                    className={`rounded-full px-2.5 py-1 text-xs font-bold ${
                      p.status === "APPROVED"
                        ? "bg-emerald-100 text-emerald-800"
                        : p.status === "REJECTED"
                        ? "bg-red-100 text-red-800"
                        : "bg-amber-100 text-amber-800"
                    }`}
                  >
                    {p.status}
                  </span>
                </div>

                <p className="mt-2 text-xs text-slate-500">
                  Transaction: {p.transactionId} · {money(p.amount)}
                </p>
              </div>
            ))
          ) : (
            <p className="mt-3 rounded-xl border border-dashed p-5 text-sm text-slate-500">
              No payment requests submitted.
            </p>
          )}
        </div>
      </div>
    </section>
  );
}

// ADMIN DASHBOARD

function AdminDashboard() {
  const [pending, setPending] = useState([]);
  const [students, setStudents] = useState([]);
  const [liveClasses, setLiveClasses] = useState([]);
  const [resources, setResources] = useState([]);
  const [courses, setCourses] = useState([]);

  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  const [busyId, setBusyId] = useState(null);

  const [classForm, setClassForm] = useState({
    studentId: "",
    courseId: "",
    title: "Chemistry Practical Live Class",
    scheduledAt: "",
    meetUrl: ""
  });

  const [resourceForm, setResourceForm] = useState({
    board: "",
    courseId: "",
    title: "",
    linkType: "Google Meet",
    url: "",
    description: ""
  });

  const load = async () => {
    try {
      const [p, s, l, r, c] = await Promise.all([
        api("/admin/payments"),
        api("/admin/enrollments"),
        api("/admin/live-classes"),
        api("/admin/course-resources"),
        api("/courses")
      ]);

      setPending(p);
      setStudents(s);
      setLiveClasses(l);
      setResources(r);
      setCourses(c);
      setError("");
    } catch (e) {
      setError(e.message);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const review = async (id, approve) => {
    setBusyId(id);
    setMessage("");

    try {
      await api(`/admin/payments/${id}/review`, {
        method: "PATCH",
        body: JSON.stringify({
          approve,
          note: approve
            ? "Payment manually verified by admin"
            : "Payment not verified by admin"
        })
      });

      setMessage(
        approve
          ? "Payment approved. Course access has been granted."
          : "Payment rejected."
      );

      await load();
    } catch (e) {
      setError(e.message);
    } finally {
      setBusyId(null);
    }
  };

  const createClass = async e => {
    e.preventDefault();
    setError("");
    setMessage("");
    setBusyId("create");

    try {
      const created = await api("/admin/live-classes", {
        method: "POST",
        body: JSON.stringify({
          ...classForm,
          studentId: Number(classForm.studentId),
          courseId: Number(classForm.courseId)
        })
      });

      setMessage(
        created.emailSent
          ? "Individual class created and email sent to the student."
          : "Class created, but email was not sent. Check SMTP settings."
      );

      setClassForm(f => ({
        ...f,
        meetUrl: "",
        scheduledAt: ""
      }));

      await load();
    } catch (e) {
      setError(e.message);
    } finally {
      setBusyId(null);
    }
  };

  const resend = async id => {
    setBusyId(id);
    setError("");

    try {
      await api(`/admin/live-classes/${id}/resend-email`, {
        method: "POST"
      });

      setMessage("Email sent successfully.");
      await load();
    } catch (e) {
      setError(e.message);
    } finally {
      setBusyId(null);
    }
  };

  const shareResource = async e => {
    e.preventDefault();

    setBusyId("resource");
    setError("");
    setMessage("");

    try {
      const result = await api("/admin/course-resources", {
        method: "POST",
        body: JSON.stringify({
          courseId: Number(resourceForm.courseId),
          title: resourceForm.title,
          linkType: resourceForm.linkType,
          url: resourceForm.url,
          description: resourceForm.description
        })
      });

      setMessage(
        `Link shared with ${result.recipients} enrolled students. Emails sent: ${result.emailsSent}; email failures: ${result.emailFailures}.`
      );

      setResourceForm({
        board: "",
        courseId: "",
        title: "",
        linkType: "Google Meet",
        url: "",
        description: ""
      });

      await load();
    } catch (e) {
      setError(e.message);
    } finally {
      setBusyId(null);
    }
  };

  const deleteResource = async id => {
    if (!window.confirm("Delete this shared link from student dashboards?")) {
      return;
    }

    setBusyId(id);

    try {
      await api(`/admin/course-resources/${id}`, {
        method: "DELETE"
      });

      setMessage("Shared link deleted.");
      await load();
    } catch (e) {
      setError(e.message);
    } finally {
      setBusyId(null);
    }
  };

  const selectedStudent = students.find(
    s => String(s.studentId) === classForm.studentId
  );

  const studentCourses = students.filter(
    s => String(s.studentId) === classForm.studentId
  );

  return (
    <section
      id="dashboard"
      className="rounded-3xl border border-slate-200 bg-white p-6 shadow-soft"
    >
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <p className="eyebrow">Administration</p>

          <h2 className="mt-1 text-2xl font-black">
            A2Z Practical Admin Dashboard
          </h2>

          <p className="mt-1 text-sm text-slate-500">
            Manage board-wise students and share learning links with every student enrolled in a course.
          </p>
        </div>

        <span className="rounded-full bg-amber-50 px-3 py-2 text-xs font-bold text-amber-800">
          {pending.length} pending payments
        </span>
      </div>

      {error && (
        <p className="mt-4 rounded-lg bg-red-50 p-3 text-sm text-red-700">
          {error}
        </p>
      )}

      {message && (
        <p className="mt-4 rounded-lg bg-emerald-50 p-3 text-sm text-emerald-800">
          {message}
        </p>
      )}

      <div className="mt-7">
        <h3 className="text-lg font-extrabold">
          Course-wise enrolled students
        </h3>

        <p className="mt-1 text-xs text-slate-500">
          Each row represents one student's approved course enrollment.
        </p>

        <div className="mt-3 overflow-x-auto rounded-xl border border-slate-200">
          <table className="w-full min-w-[620px] text-left text-sm">
            <thead className="bg-slate-50 text-xs uppercase text-slate-500">
              <tr>
                <th className="p-3">Student</th>
                <th className="p-3">Email</th>
                <th className="p-3">Mobile</th>
                <th className="p-3">Board / Course</th>
              </tr>
            </thead>

            <tbody>
              {students.map(s => (
                <tr
                  key={`${s.studentId}-${s.courseId}`}
                  className="border-t"
                >
                  <td className="p-3 font-bold">{s.studentName}</td>
                  <td className="p-3">{s.studentEmail}</td>
                  <td className="p-3">{s.mobile || "—"}</td>
                  <td className="p-3">
                    {s.board} · {s.courseTitle}
                  </td>
                </tr>
              ))}

              {!students.length && (
                <tr>
                  <td colSpan="4" className="p-5 text-center text-slate-500">
                    No approved enrollments yet.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>

      <div className="mt-7 grid gap-4 md:grid-cols-2">
        {[...new Set(students.map(s => s.board))]
          .sort()
          .map(board => (
            <div
              key={board}
              className="rounded-2xl border border-slate-200 p-4"
            >
              <div className="flex items-center justify-between">
                <h3 className="font-extrabold">{board} students</h3>

                <span className="rounded-full bg-teal-50 px-3 py-1 text-xs font-bold text-teal-800">
                  {
                    new Set(
                      students
                        .filter(s => s.board === board)
                        .map(s => s.studentId)
                    ).size
                  } students
                </span>
              </div>

              <div className="mt-3 space-y-2">
                {students
                  .filter(s => s.board === board)
                  .map(s => (
                    <div
                      key={`${s.studentId}-${s.courseId}`}
                      className="rounded-lg bg-slate-50 p-3 text-sm"
                    >
                      <b>{s.studentName}</b>
                      <p className="text-xs text-slate-500">
                        {s.studentEmail} · {s.courseTitle}
                      </p>
                    </div>
                  ))}
              </div>
            </div>
          ))}
      </div>

      <div className="mt-8 rounded-2xl border border-teal-200 bg-teal-50/50 p-5">
        <h3 className="text-lg font-extrabold">
          Share a link with all students of a course
        </h3>

        <p className="mt-1 text-sm text-slate-600">
          Share one common Meet, YouTube, Zoom, WhatsApp, Google Drive or other link with all enrolled students of the selected course.
        </p>

        <form
          onSubmit={shareResource}
          className="mt-4 grid gap-3 md:grid-cols-2"
        >
          <label className="text-xs font-bold text-slate-600">
            Select board

            <select
              required
              className="field mt-1"
              value={resourceForm.board}
              onChange={e =>
                setResourceForm(f => ({
                  ...f,
                  board: e.target.value,
                  courseId: ""
                }))
              }
            >
              <option value="">Choose board first</option>

              {[...new Set(courses.map(c => c.board))]
                .sort()
                .map(board => (
                  <option key={board} value={board}>
                    {board}
                  </option>
                ))}
            </select>
          </label>

          <label className="text-xs font-bold text-slate-600">
            Select course

            <select
              required
              className="field mt-1"
              value={resourceForm.courseId}
              onChange={e =>
                setResourceForm(f => ({
                  ...f,
                  courseId: e.target.value
                }))
              }
              disabled={!resourceForm.board}
            >
              <option value="">
                {resourceForm.board
                  ? "Select course"
                  : "Select a board first"}
              </option>

              {courses
                .filter(c => c.board === resourceForm.board)
                .map(c => (
                  <option key={c.id} value={c.id}>
                    {c.title}
                  </option>
                ))}
            </select>
          </label>

          <label className="text-xs font-bold text-slate-600">
            Link type

            <select
              className="field mt-1"
              value={resourceForm.linkType}
              onChange={e =>
                setResourceForm(f => ({
                  ...f,
                  linkType: e.target.value
                }))
              }
            >
              <option>Google Meet</option>
              <option>YouTube</option>
              <option>Zoom</option>
              <option>WhatsApp Group</option>
              <option>Google Drive / PDF</option>
              <option>Other URL</option>
            </select>
          </label>

          <label className="text-xs font-bold text-slate-600">
            Title

            <input
              required
              maxLength="150"
              className="field mt-1"
              placeholder="e.g. CBSE Chemistry WhatsApp Group"
              value={resourceForm.title}
              onChange={e =>
                setResourceForm(f => ({
                  ...f,
                  title: e.target.value
                }))
              }
            />
          </label>

          <label className="text-xs font-bold text-slate-600 md:col-span-2">
            Link URL

            <input
              required
              type="url"
              maxLength="2000"
              className="field mt-1"
              placeholder="https://..."
              value={resourceForm.url}
              onChange={e =>
                setResourceForm(f => ({
                  ...f,
                  url: e.target.value
                }))
              }
            />
          </label>

          <label className="text-xs font-bold text-slate-600 md:col-span-2">
            Description (optional)

            <textarea
              maxLength="1000"
              className="field mt-1 min-h-20"
              placeholder="Class timing, group instructions or chapter details"
              value={resourceForm.description}
              onChange={e =>
                setResourceForm(f => ({
                  ...f,
                  description: e.target.value
                }))
              }
            />
          </label>

          <div className="md:col-span-2">
            <button
              disabled={
                busyId === "resource" ||
                !resourceForm.board ||
                !resourceForm.courseId
              }
              className="rounded-xl bg-teal-700 px-5 py-3 text-sm font-bold text-white disabled:opacity-50"
            >
              {busyId === "resource"
                ? "Sharing..."
                : "Share with all enrolled students + email"}
            </button>
          </div>
        </form>
      </div>

      <div className="mt-7">
        <h3 className="text-lg font-extrabold">Shared course links</h3>

        <div className="mt-3 space-y-2">
          {resources.map(r => (
            <div
              key={r.id}
              className="flex flex-wrap items-center justify-between gap-3 rounded-xl border border-slate-200 p-4"
            >
              <div className="min-w-0">
                <b>{r.title}</b>

                <p className="text-xs text-slate-500">
                  {r.board} · {r.courseTitle} · {r.linkType}
                </p>

                <a
                  className="break-all text-xs text-teal-700 underline"
                  href={r.url}
                  target="_blank"
                  rel="noreferrer"
                >
                  {r.url}
                </a>
              </div>

              <button
                onClick={() => deleteResource(r.id)}
                disabled={busyId === r.id}
                className="rounded-lg border border-red-200 px-3 py-2 text-xs font-bold text-red-700"
              >
                Delete
              </button>
            </div>
          ))}

          {!resources.length && (
            <p className="rounded-xl border border-dashed p-4 text-sm text-slate-500">
              No course links shared yet.
            </p>
          )}
        </div>
      </div>

      <div className="mt-8 rounded-2xl border border-slate-200 p-5">
        <h3 className="text-lg font-extrabold">
          Optional: Schedule an individual Google Meet class
        </h3>

        <p className="mt-1 text-sm text-slate-600">
          This assigns a personal Google Meet link to one student.
        </p>

        <form
          onSubmit={createClass}
          className="mt-4 grid gap-3 md:grid-cols-2"
        >
          <label className="text-xs font-bold text-slate-600">
            Student

            <select
              required
              className="field mt-1"
              value={classForm.studentId}
              onChange={e =>
                setClassForm(f => ({
                  ...f,
                  studentId: e.target.value,
                  courseId: ""
                }))
              }
            >
              <option value="">Select student</option>

              {[...new Map(
                students.map(s => [s.studentId, s])
              ).values()].map(s => (
                <option key={s.studentId} value={s.studentId}>
                  {s.studentName} — {s.studentEmail}
                </option>
              ))}
            </select>
          </label>

          <label className="text-xs font-bold text-slate-600">
            Purchased course

            <select
              required
              className="field mt-1"
              value={classForm.courseId}
              onChange={e =>
                setClassForm(f => ({
                  ...f,
                  courseId: e.target.value
                }))
              }
            >
              <option value="">Select course</option>

              {studentCourses.map(s => (
                <option key={s.courseId} value={s.courseId}>
                  {s.board} — {s.courseTitle}
                </option>
              ))}
            </select>
          </label>

          <label className="text-xs font-bold text-slate-600">
            Class title

            <input
              required
              maxLength="120"
              className="field mt-1"
              value={classForm.title}
              onChange={e =>
                setClassForm(f => ({
                  ...f,
                  title: e.target.value
                }))
              }
            />
          </label>

          <label className="text-xs font-bold text-slate-600">
            Date and time

            <input
              required
              type="datetime-local"
              className="field mt-1"
              value={classForm.scheduledAt}
              onChange={e =>
                setClassForm(f => ({
                  ...f,
                  scheduledAt: e.target.value
                }))
              }
            />
          </label>

          <label className="text-xs font-bold text-slate-600 md:col-span-2">
            Google Meet URL

            <input
              required
              type="url"
              className="field mt-1"
              placeholder="https://meet.google.com/abc-defg-hij"
              value={classForm.meetUrl}
              onChange={e =>
                setClassForm(f => ({
                  ...f,
                  meetUrl: e.target.value
                }))
              }
            />
          </label>

          <div className="md:col-span-2">
            <button
              disabled={busyId === "create" || !selectedStudent}
              className="rounded-xl bg-teal-700 px-5 py-3 text-sm font-bold text-white disabled:opacity-50"
            >
              {busyId === "create"
                ? "Creating..."
                : "Create class & email student"}
            </button>
          </div>
        </form>
      </div>

      <div className="mt-8">
        <h3 className="text-lg font-extrabold">
          Scheduled individual classes
        </h3>

        <div className="mt-3 space-y-3">
          {liveClasses.map(l => (
            <div
              key={l.id}
              className="rounded-xl border border-slate-200 p-4"
            >
              <div className="flex flex-wrap items-start justify-between gap-2">
                <div>
                  <b>{l.studentName}</b>

                  <p className="text-xs text-slate-500">
                    {l.studentEmail} · {l.board} · {l.courseTitle}
                  </p>

                  <p className="mt-2 text-sm font-bold">{l.title}</p>

                  <p className="text-xs text-slate-500">
                    {new Date(l.scheduledAt).toLocaleString()}
                  </p>

                  <a
                    href={l.meetUrl}
                    target="_blank"
                    rel="noreferrer"
                    className="mt-2 inline-block break-all text-xs text-teal-700 underline"
                  >
                    {l.meetUrl}
                  </a>
                </div>

                <div className="flex flex-col items-end gap-2">
                  <span
                    className={`rounded-full px-2.5 py-1 text-xs font-bold ${
                      l.emailSent
                        ? "bg-emerald-100 text-emerald-800"
                        : "bg-amber-100 text-amber-800"
                    }`}
                  >
                    {l.emailSent ? "Email sent" : "Email not sent"}
                  </span>

                  <button
                    disabled={busyId === l.id}
                    onClick={() => resend(l.id)}
                    className="rounded-lg border border-slate-200 px-3 py-2 text-xs font-bold"
                  >
                    Resend email
                  </button>
                </div>
              </div>
            </div>
          ))}

          {!liveClasses.length && (
            <p className="rounded-xl border border-dashed p-5 text-sm text-slate-500">
              No live classes scheduled yet.
            </p>
          )}
        </div>
      </div>

      <div className="mt-8">
        <div className="flex items-center justify-between">
          <h3 className="text-lg font-extrabold">
            Pending payment verification
          </h3>

          <button
            onClick={load}
            className="rounded-xl border border-slate-200 px-4 py-2 text-sm font-bold"
          >
            Refresh
          </button>
        </div>

        <div className="mt-4 space-y-3">
          {pending.length ? (
            pending.map(p => (
              <div
                key={p.id}
                className="rounded-2xl border border-slate-200 p-5"
              >
                <div className="flex flex-wrap items-start justify-between gap-3">
                  <div>
                    <p className="text-lg font-extrabold">
                      {p.studentName}
                    </p>

                    <p className="text-sm text-slate-500">
                      {p.studentEmail}
                    </p>

                    <p className="mt-2 text-sm font-bold text-teal-800">
                      {p.board} Chemistry Practical Course · {money(p.amount)}
                    </p>
                  </div>

                  <span className="rounded-full bg-amber-100 px-3 py-1 text-xs font-bold text-amber-800">
                    Pending verification
                  </span>
                </div>

                <div className="mt-4 grid gap-2 rounded-xl bg-slate-50 p-4 text-sm sm:grid-cols-2">
                  <p>
                    <b>Transaction ID:</b>{" "}
                    <span className="break-all">{p.transactionId}</span>
                  </p>

                  <p>
                    <b>Submitted:</b>{" "}
                    {p.submittedAt
                      ? new Date(p.submittedAt).toLocaleString()
                      : "—"}
                  </p>

                  {p.note && (
                    <p className="sm:col-span-2">
                      <b>Student note:</b> {p.note}
                    </p>
                  )}
                </div>

                <div className="mt-4 flex flex-wrap gap-2">
                  <button
                    disabled={busyId === p.id}
                    onClick={() => review(p.id, true)}
                    className="rounded-xl bg-emerald-700 px-4 py-2.5 text-sm font-bold text-white hover:bg-emerald-800"
                  >
                    Approve & unlock course
                  </button>

                  <button
                    disabled={busyId === p.id}
                    onClick={() => review(p.id, false)}
                    className="rounded-xl border border-red-200 px-4 py-2.5 text-sm font-bold text-red-700 hover:bg-red-50"
                  >
                    Reject payment
                  </button>
                </div>
              </div>
            ))
          ) : (
            <div className="rounded-2xl border border-dashed border-slate-300 p-8 text-center">
              <ClipboardCheck className="mx-auto text-slate-300" size={32} />
              <p className="mt-2 font-bold">
                No pending payment requests
              </p>
            </div>
          )}
        </div>
      </div>
    </section>
  );
}

// CHATBOT RESPONSE ENGINE

function getChatbotReply(question) {
  const q = question.toLowerCase().trim();

  if (/^(hi|hello|hey|good morning|good evening)\b/.test(q)) {
    return "Hello! Welcome to A2Z Practical. 😊\n\nI can help you with:\n\n1. Registration and login\n2. OTP verification\n3. Course payment\n4. Course access\n5. WhatsApp group\n6. Learning links\n\nPlease select a topic or type your question.";
  }

  if (/register|registration|create account|sign up/.test(q)) {
    return "REGISTRATION HELP\n\n1. Open Login / Register.\n2. Select Register.\n3. Enter your name, email, mobile number and password.\n4. Click Send Verification OTP.\n5. Check your email for the OTP.\n6. Enter the OTP to activate your account.\n\nAfter registration, log in and select your board course.";
  }

  if (/otp|verification code|verify email/.test(q)) {
    return "OTP HELP\n\n1. Check your email address.\n2. Check Inbox, Spam and Promotions folders.\n3. Click Resend OTP on the registration screen.\n4. Enter the latest OTP received.\n\nIf you still do not receive the OTP, send your issue to our support team.";
  }

  if (/login|log in|sign in|password|forgot password/.test(q)) {
    return "LOGIN HELP\n\n1. Open Login / Register.\n2. Enter your registered email address.\n3. Enter your password.\n4. Click Login.\n\nIf your password is not accepted or you cannot log in, contact support with your registered email and the error message.";
  }

  if (/payment|upi|utr|transaction|paid|pay|149/.test(q)) {
    return "PAYMENT HELP\n\nCourse fee: ₹149.\n\n1. Select your board course.\n2. Click Buy Course.\n3. Pay using the displayed UPI ID or QR code.\n4. Enter your UPI transaction ID / UTR number.\n5. Submit your payment request.\n6. Wait for admin verification.\n\nYour course will be unlocked after payment approval.\n\nNever share your UPI PIN or OTP.";
  }

  if (/pending|approval|approved|rejected|payment status/.test(q)) {
    return "PAYMENT STATUS HELP\n\n1. Log in to your student account.\n2. Open Student Dashboard.\n3. Check Payment Requests.\n\nPENDING: Admin has not verified your payment yet.\n\nAPPROVED: Your course access is unlocked.\n\nREJECTED: The payment could not be verified.\n\nIf your payment remains pending, contact support with your transaction ID.";
  }

  if (/course|locked|unlock|enrol|enroll|access|purchased/.test(q)) {
    return "COURSE ACCESS HELP\n\nYour course is unlocked after the admin approves your payment.\n\n1. Log in to A2Z Practical.\n2. Open Student Dashboard.\n3. Check Purchased Courses.\n4. Open Learning Links to access shared materials.\n\nIf your payment is approved but your course is still locked, contact support with your board name and transaction ID.";
  }

  if (/whatsapp|whats app|group link|join group/.test(q)) {
    return "WHATSAPP GROUP HELP\n\n1. Log in to A2Z Practical.\n2. Make sure your course payment is approved.\n3. Open Student Dashboard.\n4. Find Learning Links for your purchased course.\n5. Click the WhatsApp Group link.\n\nAll enrolled students of that course receive the same group invite link.\n\nIf the link is missing, the admin may not have shared it yet. Contact support with your board name.";
  }

  if (/meet|youtube|zoom|drive|pdf|video|learning link|link not opening/.test(q)) {
    return "LEARNING LINK HELP\n\n1. Log in to your account.\n2. Open Student Dashboard.\n3. Go to Learning Links.\n4. Select the link you want to open.\n\nIf a Google Drive file asks for access, log in using the Google account that has permission to view it.\n\nIf the link is missing or not working, contact support with the course board and link title.";
  }

  if (/board|cbse|icse|rbse|hsc|gseb|gujarat/.test(q)) {
    return "AVAILABLE BOARDS\n\nA2Z Practical provides separate Chemistry Practical courses for:\n\n1. CBSE\n2. ICSE\n3. RBSE\n4. HSC\n5. GSEB – Gujarat Board\n\nSelect the board that matches your examination board before purchasing.\n\nCourse fee: ₹149 per course.";
  }

  if (/contact|support|human|person|admin|call|phone/.test(q)) {
    return "CONTACT SUPPORT\n\nFor personal assistance, open the Contact Support tab.\n\nEnter your name, phone number, email address and describe your issue. Our support team can use these details to contact you.";
  }

  if (/certificate|completion|practical file|record book/.test(q)) {
    return "PRACTICAL STUDY HELP\n\nPlease check the learning materials shared for your purchased board course.\n\nIf you need a specific practical, certificate or record-book detail that is not available in your course, send the exact requirement to our support team.";
  }

  return "Thank you for contacting A2Z Practical.\n\nI could not identify the exact issue from your message.\n\nPlease describe:\n1. Which board course you purchased.\n2. What you were trying to do.\n3. What error or problem you are facing.\n\nYou can also send your issue using the Contact Support tab.";
}

// SUPPORT CHATBOT - REDESIGNED

function SupportChatbot({ user }) {
  const [open, setOpen] = useState(false);
  const [activeTab, setActiveTab] = useState("chat");

  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const [question, setQuestion] = useState("");
  const [supportIssue, setSupportIssue] = useState("");

  const [form, setForm] = useState({
    name: user?.fullName || "",
    email: user?.email || "",
    mobile: user?.mobile || ""
  });

  const [messages, setMessages] = useState([
    {
      from: "bot",
      text: "Hello! Welcome to A2Z Practical Support. 😊\n\nI can help you with registration, OTP, login, payments, course access, WhatsApp groups and learning links.\n\nHow can I help you today?"
    }
  ]);

  useEffect(() => {
    setForm(current => ({
      ...current,
      name: user?.fullName || current.name,
      email: user?.email || current.email,
      mobile: user?.mobile || current.mobile
    }));
  }, [user?.fullName, user?.email, user?.mobile]);

  const topics = [
    {
      label: "Registration",
      question: "How can I register?"
    },
    {
      label: "OTP issue",
      question: "I have not received my OTP"
    },
    {
      label: "Payment",
      question: "How can I pay the course fee?"
    },
    {
      label: "Course locked",
      question: "My course is not unlocked"
    },
    {
      label: "WhatsApp group",
      question: "Where can I find my WhatsApp group link?"
    },
    {
      label: "Learning links",
      question: "My learning link is not opening"
    },
    {
      label: "Available boards",
      question: "Which boards are available?"
    }
  ];

  const askQuestion = e => {
    e.preventDefault();

    const text = question.trim();

    if (!text) return;

    const answer = getChatbotReply(text);

    setMessages(current => [
      ...current,
      { from: "user", text },
      { from: "bot", text: answer }
    ]);

    setQuestion("");
  };

  const chooseTopic = text => {
    const answer = getChatbotReply(text);

    setMessages(current => [
      ...current,
      { from: "user", text },
      { from: "bot", text: answer }
    ]);
  };

  const submitSupport = async e => {
    e.preventDefault();

    setError("");
    setSuccess("");

    if (!supportIssue.trim()) {
      setError("Please describe your issue.");
      return;
    }

    if (
      !form.name.trim() ||
      !form.email.trim() ||
      !form.mobile.trim()
    ) {
      setError("Please enter your name, email and mobile number.");
      return;
    }

    setBusy(true);

    try {
      const payload = {
        name: form.name.trim(),
        email: form.email.trim(),
        mobile: form.mobile.trim(),
        query: supportIssue.trim()
      };

      const result = await api("/support/query", {
        method: "POST",
        body: JSON.stringify(payload)
      });

      setSuccess(
        result?.message || "Your support request has been submitted successfully."
      );

      setSupportIssue("");

    } catch (err) {
      setError(
        err.message || "Unable to send your request. Please try again."
      );
    } finally {
      setBusy(false);
    }
  };

  const closeChat = () => {
    setOpen(false);
  };

  return (
    <>
      {open && (
        <section className="fixed bottom-24 right-3 z-[60] flex h-[min(680px,calc(100dvh-115px))] w-[min(430px,calc(100vw-24px))] flex-col overflow-hidden rounded-3xl border border-slate-200 bg-white shadow-2xl sm:right-5">

          {/* CHATBOT HEADER */}

          <header className="shrink-0 bg-gradient-to-r from-teal-800 to-teal-600 px-4 py-4 text-white">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-3">
                <div className="rounded-2xl bg-white/15 p-2.5">
                  <Bot size={24} />
                </div>

                <div>
                  <h3 className="font-extrabold">
                    A2Z Practical Help
                  </h3>

                  <div className="mt-1 flex items-center gap-1.5 text-xs text-teal-100">
                    <span className="h-2 w-2 rounded-full bg-green-300" />
                    Online assistance
                  </div>
                </div>
              </div>

              <button
                type="button"
                onClick={closeChat}
                className="rounded-xl p-2 hover:bg-white/15"
                aria-label="Close support"
              >
                <X size={21} />
              </button>
            </div>

            <p className="mt-3 text-xs leading-5 text-teal-50">
              Get instant answers or contact our support team.
            </p>
          </header>

          {/* CHAT AND SUPPORT TABS */}

          <div className="grid shrink-0 grid-cols-2 border-b border-slate-200 bg-white p-2">
            <button
              type="button"
              onClick={() => {
                setActiveTab("chat");
                setError("");
                setSuccess("");
              }}
              className={`flex items-center justify-center gap-2 rounded-xl px-3 py-3 text-sm font-bold transition ${
                activeTab === "chat"
                  ? "bg-teal-700 text-white shadow-sm"
                  : "text-slate-500 hover:bg-slate-100"
              }`}
            >
              <MessageCircle size={17} />
              Chat Assistant
            </button>

            <button
              type="button"
              onClick={() => {
                setActiveTab("support");
                setError("");
                setSuccess("");
              }}
              className={`flex items-center justify-center gap-2 rounded-xl px-3 py-3 text-sm font-bold transition ${
                activeTab === "support"
                  ? "bg-teal-700 text-white shadow-sm"
                  : "text-slate-500 hover:bg-slate-100"
              }`}
            >
              <Headphones size={17} />
              Contact Support
            </button>
          </div>

          {/* CHAT ASSISTANT TAB */}

          {activeTab === "chat" && (
            <>
              <div className="flex-1 space-y-3 overflow-y-auto bg-slate-50 p-4">

                <div className="mb-3 flex items-center gap-2">
                  <Sparkles size={16} className="text-teal-700" />
                  <span className="text-xs font-bold text-slate-500">
                    INSTANT HELP ASSISTANT
                  </span>
                </div>

                {messages.map((message, index) => (
                  <div
                    key={index}
                    className={`flex ${
                      message.from === "user"
                        ? "justify-end"
                        : "justify-start"
                    }`}
                  >
                    {message.from === "bot" && (
                      <div className="mr-2 mt-1 flex h-8 w-8 shrink-0 items-center justify-center rounded-xl bg-teal-100 text-teal-800">
                        <Bot size={17} />
                      </div>
                    )}

                    <div
                      className={`max-w-[85%] whitespace-pre-line rounded-2xl px-4 py-3 text-sm leading-6 ${
                        message.from === "bot"
                          ? "rounded-tl-sm bg-white text-slate-700 shadow-sm"
                          : "rounded-tr-sm bg-teal-700 text-white"
                      }`}
                    >
                      {message.text}
                    </div>
                  </div>
                ))}
              </div>

              {/* QUICK TOPICS */}

              <div className="shrink-0 border-t border-slate-200 bg-white p-3">
                <p className="mb-2 text-xs font-bold text-slate-500">
                  QUICK HELP TOPICS
                </p>

                <div className="flex flex-wrap gap-2">
                  {topics.map(topic => (
                    <button
                      key={topic.label}
                      type="button"
                      onClick={() => chooseTopic(topic.question)}
                      className="rounded-full border border-teal-100 bg-teal-50 px-3 py-1.5 text-xs font-bold text-teal-800 transition hover:bg-teal-100"
                    >
                      {topic.label}
                    </button>
                  ))}
                </div>

                <form
                  onSubmit={askQuestion}
                  className="mt-3 flex items-end gap-2"
                >
                  <textarea
                    maxLength="1500"
                    rows="2"
                    className="field min-h-12 flex-1 resize-none text-sm"
                    placeholder="Type your question..."
                    value={question}
                    onChange={e => setQuestion(e.target.value)}
                  />

                  <button
                    type="submit"
                    disabled={!question.trim()}
                    className="flex h-12 w-12 shrink-0 items-center justify-center rounded-xl bg-teal-700 text-white transition hover:bg-teal-800 disabled:cursor-not-allowed disabled:opacity-40"
                    aria-label="Send question"
                  >
                    <Send size={18} />
                  </button>
                </form>

                <button
                  type="button"
                  onClick={() => {
                    setActiveTab("support");
                    setError("");
                    setSuccess("");
                  }}
                  className="mt-3 flex w-full items-center justify-center gap-2 rounded-xl border border-teal-200 bg-teal-50 px-3 py-2.5 text-xs font-bold text-teal-800 transition hover:bg-teal-100"
                >
                  <Headphones size={15} />
                  Didn't find your answer? Contact our support team
                  <ChevronRight size={14} />
                </button>
              </div>
            </>
          )}

          {/* CONTACT SUPPORT TAB */}

          {activeTab === "support" && (
            <div className="flex-1 overflow-y-auto bg-slate-50 p-4">

              <div className="mb-4 rounded-2xl bg-gradient-to-br from-teal-800 to-teal-600 p-4 text-white">
                <div className="flex items-center gap-3">
                  <div className="rounded-xl bg-white/15 p-3">
                    <LifeBuoy size={25} />
                  </div>

                  <div>
                    <h3 className="font-extrabold">
                      How can we help you?
                    </h3>

                    <p className="mt-1 text-xs text-teal-100">
                      Send your issue directly to A2Z Practical.
                    </p>
                  </div>
                </div>
              </div>

              <div className="mb-4 grid grid-cols-2 gap-3">
                <div className="rounded-xl border border-slate-200 bg-white p-3">
                  <Mail size={18} className="text-teal-700" />
                  <p className="mt-2 text-xs font-bold text-slate-700">
                    Email Support
                  </p>
                  <p className="mt-1 text-[11px] text-slate-500">
                    Submit your email details
                  </p>
                </div>

                <div className="rounded-xl border border-slate-200 bg-white p-3">
                  <Phone size={18} className="text-teal-700" />
                  <p className="mt-2 text-xs font-bold text-slate-700">
                    Phone Support
                  </p>
                  <p className="mt-1 text-[11px] text-slate-500">
                    Share your mobile number
                  </p>
                </div>
              </div>

              <form onSubmit={submitSupport} className="space-y-3">

                <div>
                  <label className="mb-1.5 block text-xs font-bold text-slate-700">
                    Full name
                  </label>

                  <div className="relative">
                    <User
                      size={17}
                      className="absolute left-3 top-3.5 text-slate-400"
                    />

                    <input
                      required
                      maxLength="100"
                      className="field pl-10"
                      placeholder="Enter your full name"
                      value={form.name}
                      onChange={e =>
                        setForm(current => ({
                          ...current,
                          name: e.target.value
                        }))
                      }
                    />
                  </div>
                </div>

                <div>
                  <label className="mb-1.5 block text-xs font-bold text-slate-700">
                    Email address
                  </label>

                  <div className="relative">
                    <Mail
                      size={17}
                      className="absolute left-3 top-3.5 text-slate-400"
                    />

                    <input
                      required
                      type="email"
                      maxLength="150"
                      className="field pl-10"
                      placeholder="Enter your email address"
                      value={form.email}
                      onChange={e =>
                        setForm(current => ({
                          ...current,
                          email: e.target.value
                        }))
                      }
                    />
                  </div>
                </div>

                <div>
                  <label className="mb-1.5 block text-xs font-bold text-slate-700">
                    Mobile number
                  </label>

                  <div className="relative">
                    <Phone
                      size={17}
                      className="absolute left-3 top-3.5 text-slate-400"
                    />

                    <input
                      required
                      type="tel"
                      minLength="7"
                      maxLength="20"
                      className="field pl-10"
                      placeholder="Enter your mobile number"
                      value={form.mobile}
                      onChange={e =>
                        setForm(current => ({
                          ...current,
                          mobile: e.target.value
                        }))
                      }
                    />
                  </div>
                </div>

                <div>
                  <label className="mb-1.5 block text-xs font-bold text-slate-700">
                    Describe your issue
                  </label>

                  <div className="relative">
                    <MessageSquare
                      size={17}
                      className="absolute left-3 top-3.5 text-slate-400"
                    />

                    <textarea
                      required
                      maxLength="1500"
                      rows="5"
                      className="field min-h-32 resize-y pl-10"
                      placeholder="Please explain your problem in detail. For example: I have completed the payment but my course is still locked..."
                      value={supportIssue}
                      onChange={e => setSupportIssue(e.target.value)}
                    />
                  </div>

                  <p className="mt-1 text-right text-[10px] text-slate-400">
                    {supportIssue.length}/1500 characters
                  </p>
                </div>

                {error && (
                  <div className="rounded-xl border border-red-200 bg-red-50 p-3 text-sm text-red-700">
                    {error}
                  </div>
                )}

                {success && (
                  <div className="rounded-xl border border-emerald-200 bg-emerald-50 p-3 text-sm text-emerald-800">
                    <div className="flex items-center gap-2 font-bold">
                      <CheckCircle2 size={17} />
                      Request submitted
                    </div>

                    <p className="mt-1 text-xs leading-5">
                      {success}
                    </p>
                  </div>
                )}

                <button
                  type="submit"
                  disabled={busy || !supportIssue.trim()}
                  className="flex w-full items-center justify-center gap-2 rounded-xl bg-teal-800 px-4 py-3.5 text-sm font-extrabold text-white shadow-sm transition hover:bg-teal-900 disabled:cursor-not-allowed disabled:opacity-50"
                >
                  {busy ? (
                    <>
                      <span className="h-4 w-4 animate-spin rounded-full border-2 border-white/40 border-t-white" />
                      Sending your request...
                    </>
                  ) : (
                    <>
                      <Send size={17} />
                      Submit Support Request
                    </>
                  )}
                </button>
              </form>

              <div className="mt-4 rounded-xl border border-amber-200 bg-amber-50 p-3">
                <p className="text-xs font-bold text-amber-900">
                  Important security notice
                </p>

                <p className="mt-1 text-[11px] leading-5 text-amber-800">
                  Never share your password, email OTP, UPI PIN or banking details with anyone.
                </p>
              </div>

              <button
                type="button"
                onClick={() => {
                  setActiveTab("chat");
                  setError("");
                  setSuccess("");
                }}
                className="mt-4 flex w-full items-center justify-center gap-2 rounded-xl border border-slate-200 bg-white px-4 py-3 text-sm font-bold text-slate-600 transition hover:bg-slate-100"
              >
                <ArrowLeft size={16} />
                Back to Chat Assistant
              </button>
            </div>
          )}
        </section>
      )}

      {/* FLOATING HELP BUTTON */}

      <button
        type="button"
        onClick={() => setOpen(value => !value)}
        className="fixed bottom-5 right-5 z-[60] flex items-center gap-2 rounded-full bg-teal-800 px-5 py-3.5 text-sm font-extrabold text-white shadow-xl transition hover:-translate-y-1 hover:bg-teal-900"
      >
        {open ? (
          <X size={19} />
        ) : (
          <Headphones size={19} />
        )}

        {open ? "Close help" : "Need Help?"}
      </button>
    </>
  );
}

// MAIN APP

export default function App() {
  const [user, setUser] = useState(() => {
    try {
      return JSON.parse(localStorage.getItem("cpa_user"));
    } catch {
      return null;
    }
  });

  const [courses, setCourses] = useState([]);
  const [buy, setBuy] = useState(null);
  const [notice, setNotice] = useState("");

  const refreshUser = async () => {
    try {
      const u = await api("/me");

      setUser(u);
      localStorage.setItem("cpa_user", JSON.stringify(u));
    } catch {
      setUser(null);
      localStorage.removeItem("cpa_token");
      localStorage.removeItem("cpa_user");
    }
  };

  useEffect(() => {
    api("/courses")
      .then(setCourses)
      .catch(e => setNotice("Cannot load courses: " + e.message));

    if (getToken()) {
      refreshUser();
    }
  }, []);

  const logout = () => {
    localStorage.removeItem("cpa_token");
    localStorage.removeItem("cpa_user");

    setUser(null);
    setNotice("You have been logged out.");
  };

  const authDone = u => {
    setUser(u);
    localStorage.setItem("cpa_user", JSON.stringify(u));
    setNotice("Welcome! Your account is ready.");
  };

  const paymentDone = () => {
    setBuy(null);
    setNotice(
      "Payment request submitted. You can track its status in your dashboard."
    );
  };

  return (
    <div className="min-h-screen bg-[#f7faf9] text-slate-900">
      <Header user={user} onLogout={logout} />

      <section className="hero-grid bg-slate-950 text-white">
        <div className="container-shell grid items-center gap-10 py-16 md:grid-cols-[1.1fr_.9fr] md:py-20">
          <div>
            <span className="rounded-full border border-teal-300/25 bg-teal-300/10 px-3 py-1.5 text-xs font-bold text-teal-200">
              CHEMISTRY PRACTICAL LEARNING HUB
            </span>

            <h1 className="mt-6 text-4xl font-black leading-tight sm:text-5xl">
              Chemistry practicals made{" "}
              <span className="text-teal-300">
                simple and organised.
              </span>
            </h1>

            <p className="mt-5 max-w-xl text-sm leading-7 text-slate-300">
              Choose CBSE, ICSE, RBSE, HSC or GSEB. Pay using UPI and submit your transaction reference directly on this website. Course access is activated after manual admin verification.
            </p>

            <a href="#courses" className="btn-teal mt-7">
              Explore courses
              <ChevronRight size={17} />
            </a>
          </div>

          <div className="rounded-[2rem] border border-white/10 bg-white/[.06] p-6">
            <div className="flex items-center gap-3">
              <span className="rounded-2xl bg-teal-400/15 p-3 text-teal-200">
                <FlaskConical size={28} />
              </span>

              <div>
                <b className="text-lg">Your learning space</b>
                <p className="text-xs text-slate-400">
                  One subject · Five boards
                </p>
              </div>
            </div>

            <div className="mt-6 grid grid-cols-2 gap-3">
              {Object.entries(boardMeta).map(([b, m]) => (
                <div
                  key={b}
                  className="rounded-2xl border border-white/10 bg-slate-900/70 p-4"
                >
                  <span className="text-2xl">{m.emoji}</span>
                  <p className="mt-2 font-black">{b}</p>
                  <p className="text-xs text-slate-400">
                    149 practicals
                  </p>
                </div>
              ))}
            </div>
          </div>
        </div>
      </section>

      {notice && (
        <div className="container-shell mt-5 rounded-xl bg-teal-50 p-3 text-sm text-teal-900">
          {notice}

          <button
            onClick={() => setNotice("")}
            className="float-right font-bold"
          >
            ×
          </button>
        </div>
      )}

      <main className="container-shell py-12">
        <section id="courses" className="scroll-mt-24">
          <div className="mb-8 text-center">
            <p className="eyebrow">Board-wise courses</p>

            <h2 className="section-title">
              Choose your Chemistry course
            </h2>

            <p className="mt-3 text-sm text-slate-500">
              Each board has a separate course with 149 practical lesson slots.
            </p>
          </div>

          {courses.length ? (
            <div className="grid gap-6 sm:grid-cols-2 xl:grid-cols-5">
              {courses.map(c => (
                <CourseCard
                  key={c.id}
                  course={c}
                  onBuy={setBuy}
                  enrolled={false}
                />
              ))}
            </div>
          ) : (
            <p className="text-center text-sm text-slate-500">
              Loading courses...
            </p>
          )}
        </section>

        <div className="mt-12 grid items-start gap-6 lg:grid-cols-[.8fr_1.2fr]">
          {!user ? (
            <AuthPanel onAuth={authDone} />
          ) : user.role === "ADMIN" ? (
            <AdminDashboard />
          ) : (
            <StudentDashboard user={user} />
          )}

          <section className="rounded-3xl bg-teal-50 p-6">
            <div className="flex items-center gap-3">
              <ShieldCheck className="text-teal-800" />
              <h3 className="font-extrabold">
                Manual payment verification
              </h3>
            </div>

            <p className="mt-3 text-sm leading-7 text-slate-600">
              Students submit their transaction reference after paying. You verify the actual credit in your UPI/bank app and approve or reject the request from the admin dashboard. Only approved payments create course enrolments.
            </p>

            <div className="mt-4 rounded-xl bg-white p-4 text-xs leading-5 text-slate-500">
              Do not approve based only on a screenshot or a submitted transaction ID. Confirm the amount and reference in your own bank or UPI account.
            </div>
          </section>
        </div>
      </main>

      <footer className="mt-10 border-t border-slate-200 bg-white">
        <div className="container-shell flex flex-col gap-2 py-8 text-sm text-slate-500 sm:flex-row sm:justify-between">
          <b className="text-slate-800">
            {SITE_CONFIG.academyName}
          </b>

          <span>
            © {new Date().getFullYear()} · Chemistry-only practical learning
          </span>
        </div>
      </footer>

      {buy && user && (
        <PaymentModal
          course={buy}
          user={user}
          onClose={() => setBuy(null)}
          onSubmitted={paymentDone}
        />
      )}

      {buy && !user && (
        <div className="fixed inset-0 z-40 grid place-items-center bg-slate-950/50 p-4">
          <div className="max-w-sm rounded-2xl bg-white p-6">
            <h3 className="text-lg font-black">
              Please log in first
            </h3>

            <p className="mt-2 text-sm text-slate-500">
              Create a student account before purchasing a course.
            </p>

            <button
              className="btn-primary mt-4"
              onClick={() => setBuy(null)}
            >
              Okay
            </button>
          </div>
        </div>
      )}

      <SupportChatbot user={user} />
    </div>
  );
}
