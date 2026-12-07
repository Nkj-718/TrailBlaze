
import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { ArrowRight, LockKeyhole, Mail, UserRound } from 'lucide-react'

import { useAuth } from '../../context/useAuth'

function RegisterPage() {
  const { register } = useAuth()
  const navigate = useNavigate()

  const [fullName, setFullName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [accountExists, setAccountExists] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    setAccountExists(false)

    const normalizedEmail = email.trim().toLowerCase()
    const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

    if (!emailPattern.test(normalizedEmail)) {
      setError('Please enter a valid email address.')
      return
    }

    const passwordBytes = new TextEncoder().encode(password).length

    if (password.length < 8 || passwordBytes > 72) {
      setError(
        'Password must contain 8–72 characters within the supported byte limit.'
      )
      return
    }

    if (
      !/[a-z]/.test(password) ||
      !/[A-Z]/.test(password) ||
      !/[0-9]/.test(password) ||
      !/[^A-Za-z0-9\s]/.test(password)
    ) {
      setError(
        'Include uppercase, lowercase, a number and a special character in your password.'
      )
      return
    }

    if (password !== confirmPassword) {
      setError('Passwords do not match.')
      return
    }

    if (fullName.trim().length < 2) {
      setError('Please enter your full name.')
      return
    }

    setSubmitting(true)

    try {
      console.log('Registration request started')

      const result = await register(
        fullName.trim(),
        normalizedEmail,
        password,
        confirmPassword
      )
    
      console.log('Registration response received:', result)
    
      navigate('/check-email', {
        replace: true,
        state: {
          email: normalizedEmail,
          reason: 'new',
        },
      })
    } catch (err) {
      if (err.response?.status === 409) {
        setAccountExists(true)
        setError('An account with this email already exists.')
      } else if (!err.response) {
        setError(
          'Unable to reach TrailBlaze. Check your internet connection and try again.'
        )
      } else {
        setError(
          err.response?.data?.message ||
          err.response?.data?.detail ||
          'We could not create your account. Please try again.'
        )
      }
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <main className="auth-page">
      <section className="auth-visual">
        <Link to="/register" className="auth-brand">
          <span className="auth-brand-mark">T</span>
          <span>TrailBlaze</span>
        </Link>

        <div className="auth-visual-content">
          <span className="auth-eyebrow">START WITH CLARITY</span>
          <h1>
            Your next
            <br />
            chapter starts
            <br />
            <span>here.</span>
          </h1>
          <p>
            Map your skills, uncover opportunities and take the next
            step towards a career that fits your ambitions.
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
            <span className="auth-eyebrow">GET STARTED</span>
            <h2>Create your account</h2>
            <p>Let's begin building your career roadmap.</p>
          </div>

          <form className="auth-form" onSubmit={handleSubmit} noValidate>
            <label htmlFor="fullName">Full name</label>
            <div className="auth-input-wrap">
              <UserRound size={18} />
              <input
                id="fullName"
                type="text"
                placeholder="Your full name"
                autoComplete="name"
                maxLength={150}
                value={fullName}
                onChange={(event) => setFullName(event.target.value)}
                required
              />
            </div>

            <label htmlFor="registerEmail">Email address</label>
            <div className="auth-input-wrap">
              <Mail size={18} />
              <input
                id="registerEmail"
                type="email"
                placeholder="you@example.com"
                autoComplete="email"
                maxLength={255}
                value={email}
                onChange={(event) => setEmail(event.target.value)}
                required
              />
            </div>

            <label htmlFor="registerPassword">Password</label>
            <div className="auth-input-wrap">
              <LockKeyhole size={18} />
              <input
                id="registerPassword"
                type="password"
                placeholder="At least 8 characters"
                autoComplete="new-password"
                value={password}
                onChange={(event) => setPassword(event.target.value)}
                required
              />
            </div>

            <label htmlFor="confirmPassword">Confirm password</label>
            <div className="auth-input-wrap">
              <LockKeyhole size={18} />
              <input
                id="confirmPassword"
                type="password"
                placeholder="Enter your password again"
                autoComplete="new-password"
                value={confirmPassword}
                onChange={(event) => setConfirmPassword(event.target.value)}
                required
              />
            </div>

            {error && (
              <div className="auth-error" role="alert">
                {error}
              </div>
            )}

            {accountExists && (
              <div className="auth-existing-account">
                <p>
                  This email is already associated with a TrailBlaze
                  account. You don't need to register again.
                </p>

                <p>
                  If you haven't verified your email address yet,
                  you can request another verification link.
                </p>

                <div className="auth-existing-actions">
                  <Link to="/login" className="auth-existing-login">
                    Go to Login
                  </Link>

                  <button
                    type="button"
                    className="auth-existing-resend"
                    onClick={() =>
                      navigate('/check-email', {
                        state: { email: normalizedEmail },
                      })
                    }
                  >
                    Resend Verification Email
                  </button>
                </div>
              </div>
            )}

            <button
              className="auth-submit"
              type="submit"
              disabled={submitting}
            >
              {submitting ? 'Creating account...' : 'Create account'}
              {!submitting && <ArrowRight size={18} />}
            </button>
          </form>

          <p className="auth-switch">
            Already have an account? <Link to="/login">Sign in</Link>
          </p>

          <p className="auth-legal">
            By creating an account, you agree to use TrailBlaze responsibly.
          </p>
        </div>
      </section>
    </main>
  )
}

export default RegisterPage
