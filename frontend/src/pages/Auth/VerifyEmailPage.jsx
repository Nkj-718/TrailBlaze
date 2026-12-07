
import { useEffect, useRef, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import {
  CheckCircle2,
  XCircle,
  LoaderCircle,
  Mail,
} from 'lucide-react'
import api from '../../services/api'

function VerifyEmailPage() {
  const [searchParams] = useSearchParams()
  const token = searchParams.get('token')

  const [status, setStatus] = useState('verifying')
  const [message, setMessage] = useState('')

  const requestStarted = useRef(false)

  useEffect(() => {
    if (requestStarted.current) return

    requestStarted.current = true

    if (!token) {
      setStatus('error')
      setMessage(
        'This verification link is incomplete because its security token is missing.'
      )
      return
    }

    async function verifyEmail() {
      try {
        const response = await api.post('/auth/verify-email', {
          token,
        })

        setStatus('success')
        setMessage(
          response.data?.message ||
          'Your email address has been verified successfully.'
        )
      } catch (err) {
        setStatus('error')

        const backendMessage =
          err.response?.data?.message ||
          err.response?.data?.detail

        setMessage(
          backendMessage ||
          'This verification link may have expired or already been used. You can request a new verification email.'
        )
      }
    }

    verifyEmail()
  }, [token])

  return (
    <main className="auth-page">
      <section className="auth-visual">
        <Link to="/login" className="auth-brand">
          <span className="auth-brand-mark">T</span>
          <span>TrailBlaze</span>
        </Link>

        <div className="auth-visual-content">
          <span className="auth-eyebrow">YOUR NEXT CHAPTER</span>
          <h1>
            Build skills.
            <br />
            Find direction.
            <br />
            <span>Move forward.</span>
          </h1>
          <p>
            A clearer path towards your career begins
            with understanding where you are and where
            you want to go.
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
            {status === 'verifying' && (
              <>
                <LoaderCircle
                  size={42}
                  className="auth-status-icon auth-spinner"
                />
                <span className="auth-eyebrow">PLEASE WAIT</span>
                <h2>Verifying your email</h2>
                <p>
                  We're confirming your email address.
                  This should only take a moment.
                </p>
              </>
            )}

            {status === 'success' && (
              <>
                <CheckCircle2
                  size={46}
                  className="auth-status-icon auth-status-success"
                />
                <span className="auth-eyebrow">VERIFICATION COMPLETE</span>
                <h2>Email verified!</h2>
                <p>{message}</p>
                <p>
                  Your account is now active. You can sign in
                  and start exploring TrailBlaze.
                </p>
              </>
            )}

            {status === 'error' && (
              <>
                <XCircle
                  size={46}
                  className="auth-status-icon auth-status-error"
                />
                <span className="auth-eyebrow">ACTION REQUIRED</span>
                <h2>We couldn't verify your email</h2>
                <p>{message}</p>
                <p>
                  Don't worry. You can request another verification
                  email and try again.
                </p>
              </>
            )}
          </div>

          {status === 'success' && (
            <Link to="/login" className="auth-submit auth-action-link">
              Continue to Login
            </Link>
          )}

          {status === 'error' && (
            <Link
              to="/check-email"
              className="auth-submit auth-action-link"
              state={{ email: '' }}
            >
              <Mail size={17} />
              Request a new verification email
            </Link>
          )}
        </div>
      </section>
    </main>
  )
}

export default VerifyEmailPage
