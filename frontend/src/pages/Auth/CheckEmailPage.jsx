
import { useState } from 'react'
import { Link, useLocation } from 'react-router-dom'
import {
  Mail,
  ArrowLeft,
  RefreshCw,
  Info,
} from 'lucide-react'
import api from '../../services/api'

function CheckEmailPage() {
  const location = useLocation()
  const initialEmail = location.state?.email || ''
  const isExistingAccount = location.state?.reason === 'existing'

  const [email, setEmail] = useState(initialEmail)
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  const [sending, setSending] = useState(false)

  async function handleResend(event) {
    event.preventDefault()
    setMessage('')
    setError('')

    const normalizedEmail = email.trim().toLowerCase()

    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(normalizedEmail)) {
      setError('Please enter a valid email address.')
      return
    }

    setSending(true)

    try {
      await api.post('/auth/resend-verification', {
        email: normalizedEmail,
      })

      setMessage(
        'Your request has been received. If this account still needs verification, a new verification email will be sent. Please check your inbox and spam folder.'
      )
    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.response?.data?.detail ||
        'We could not process your request. Please try again.'
      )
    } finally {
      setSending(false)
    }
  }

  return (
    <main className="auth-page">
      <section className="auth-visual">
        <Link to="/login" className="auth-brand">
          <span className="auth-brand-mark">T</span>
          <span>TrailBlaze</span>
        </Link>

        <div className="auth-visual-content">
          <span className="auth-eyebrow">ONE LAST STEP</span>
          <h1>
            Your journey
            <br />
            is almost
            <br />
            <span>ready.</span>
          </h1>
          <p>
            Verify your email address to secure your account
            and begin building your career roadmap.
          </p>
        </div>

        <div className="auth-visual-footer">
          INTELLIGENT CAREER GUIDANCE
          <span>01 — EXPLORE. LEARN. GROW.</span>
        </div>
      </section>

      <section className="auth-form-section">
        <div className="auth-form-container">
          <div className="auth-mobile-brand">
            <span className="auth-brand-mark">T</span>
            TrailBlaze
          </div>

          <div className="auth-heading">
            <Mail size={38} className="auth-status-icon" />

            <span className="auth-eyebrow">
              {isExistingAccount ? 'ACCOUNT VERIFICATION' : 'CHECK YOUR INBOX'}
            </span>

            <h2>Verify your email</h2>

            <p>
              {isExistingAccount
                ? 'This email is already associated with a TrailBlaze account. If it has not been verified yet, you can request another verification link.'
                : 'To access your TrailBlaze account, you need to verify your email address before signing in.'}
            </p>

            <p className="auth-email-highlight">
              {email || 'Enter your registered email address below'}
            </p>

            <div className="auth-verification-instructions">
              <p>
                <strong>What to do next</strong>
              </p>
              <ol>
                <li>Open the verification email from TrailBlaze.</li>
                <li>Click the Verify Email link.</li>
                <li>Return to TrailBlaze and sign in.</li>
              </ol>
              <p>
                Email delivery may take a few moments. If you don't see it, check your spam or junk folder. You can also request another verification link below.
              </p>
            </div>
          </div>

          <form className="auth-form" onSubmit={handleResend}>
            <label htmlFor="resendEmail">Email address</label>

            <div className="auth-input-wrap">
              <Mail size={18} />
              <input
                id="resendEmail"
                type="email"
                placeholder="you@example.com"
                value={email}
                onChange={(event) => {
                  setEmail(event.target.value)
                  setMessage('')
                  setError('')
                }}
                autoComplete="email"
                required
              />
            </div>

            {error && (
              <div className="auth-error" role="alert">
                {error}
              </div>
            )}

            {message && (
              <div className="auth-success" role="status">
                <Info size={17} />
                <span>{message}</span>
              </div>
            )}

            <button
              className="auth-submit"
              type="submit"
              disabled={sending}
            >
              {sending ? 'Sending request...' : 'Resend verification email'}
              {!sending && <RefreshCw size={17} />}
            </button>
          </form>

          <p className="auth-switch">
            Already verified? <Link to="/login">Sign in</Link>
          </p>

          <Link to="/register" className="auth-back-link">
            <ArrowLeft size={15} />
            Back to registration
          </Link>
        </div>
      </section>
    </main>
  )
}

export default CheckEmailPage
