import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { authAPI } from '../api/axios';
import { GoogleLogin } from '@react-oauth/google';

export default function LoginPage() {
  const [isSignup, setIsSignup] = useState(false);
  const [form, setForm] = useState({ name: '', email: '', password: '', role: 'WORKER' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const res = isSignup
        ? await authAPI.signup(form)
        : await authAPI.login({ email: form.email, password: form.password });

      if (res.data.success) {
        login(res.data.data);
        navigate('/');
      } else {
        setError(res.data.message || 'Authentication failed');
      }
    } catch (err) {
      const msg = err.response?.data?.message || err.response?.data?.errors
        ? (err.response.data.errors ? Object.values(err.response.data.errors).join('. ') : err.response.data.message)
        : 'Network error. Is the server running?';
      setError(msg);
    } finally {
      setLoading(false);
    }
  };

  const handleGoogleSuccess = async (credentialResponse) => {
    try {
      setLoading(true);
      setError('');
      // credentialResponse.credential is the ID token!
      const res = await authAPI.google({ idToken: credentialResponse.credential });
      if (res.data.success) {
        login(res.data.data);
        navigate('/');
      } else {
        setError(res.data.message || 'Google Auth failed');
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Google Auth failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-background px-4">
      <div className="w-full max-w-[420px]">
        {/* Brand */}
        <div className="text-center mb-8">
          <div className="w-14 h-14 rounded-2xl bg-primary flex items-center justify-center text-on-primary mx-auto mb-4 shadow-lg">
            <span className="material-symbols-outlined text-[28px]">science</span>
          </div>
          <h1 className="text-[28px] font-black text-primary tracking-tight">AgroLab</h1>
          <p className="text-[13px] text-on-surface-variant mt-1">AI-Powered Plant Health Management</p>
        </div>

        {/* Card */}
        <div className="bg-surface-container-lowest border border-outline-variant rounded-2xl p-8 shadow-[0_4px_24px_rgba(0,0,0,0.06)]">
          <h2 className="text-[20px] font-semibold text-on-surface mb-1">
            {isSignup ? 'Create Account' : 'Welcome Back'}
          </h2>
          <p className="text-[13px] text-on-surface-variant mb-6">
            {isSignup ? 'Register to get started with plant diagnostics' : 'Sign in to your diagnostic workspace'}
          </p>

          {error && (
            <div className="bg-error-container text-on-error-container text-[13px] px-4 py-3 rounded-lg mb-4 flex items-center gap-2">
              <span className="material-symbols-outlined text-[18px]">error</span>
              {error}
            </div>
          )}

          <form onSubmit={handleSubmit} className="flex flex-col gap-4">
            {isSignup && (
              <div>
                <label className="block text-[11px] font-semibold text-on-surface-variant uppercase tracking-wider mb-1.5">
                  Full Name
                </label>
                <input
                  type="text" name="name" value={form.name} onChange={handleChange} required
                  placeholder="Dr. Jane Smith"
                  className="w-full bg-surface-container-lowest border border-outline-variant rounded-lg px-3 py-2.5 text-[14px] text-on-surface placeholder:text-on-surface-variant/50 transition-all"
                />
              </div>
            )}
            <div>
              <label className="block text-[11px] font-semibold text-on-surface-variant uppercase tracking-wider mb-1.5">
                Email
              </label>
              <input
                type="email" name="email" value={form.email} onChange={handleChange} required
                placeholder="researcher@agrolab.com"
                className="w-full bg-surface-container-lowest border border-outline-variant rounded-lg px-3 py-2.5 text-[14px] text-on-surface placeholder:text-on-surface-variant/50 transition-all"
              />
            </div>
            {isSignup && (
              <div>
                <label className="block text-[11px] font-semibold text-on-surface-variant uppercase tracking-wider mb-1.5">
                  Account Type
                </label>
                <select
                  name="role" value={form.role} onChange={handleChange}
                  className="w-full bg-surface-container-lowest border border-outline-variant rounded-lg px-3 py-2.5 text-[14px] text-on-surface transition-all"
                >
                  <option value="WORKER">Worker</option>
                  <option value="ADMIN">Administrator</option>
                </select>
              </div>
            )}
            <div>
              <label className="block text-[11px] font-semibold text-on-surface-variant uppercase tracking-wider mb-1.5">
                Password
              </label>
              <input
                type="password" name="password" value={form.password} onChange={handleChange} required
                placeholder="••••••••"
                className="w-full bg-surface-container-lowest border border-outline-variant rounded-lg px-3 py-2.5 text-[14px] text-on-surface placeholder:text-on-surface-variant/50 transition-all"
              />
            </div>

            <button
              type="submit" disabled={loading}
              className="w-full bg-primary hover:bg-on-primary-fixed-variant text-on-primary text-[12px] font-semibold py-3 rounded-lg transition-colors duration-200 shadow-sm disabled:opacity-60 cursor-pointer mt-2"
            >
              {loading ? (
                <span className="flex items-center justify-center gap-2">
                  <span className="material-symbols-outlined text-[18px] animate-spin">progress_activity</span>
                  {isSignup ? 'Creating account...' : 'Signing in...'}
                </span>
              ) : (
                isSignup ? 'Create Account' : 'Sign In'
              )}
            </button>
          </form>

          <div className="mt-4 flex items-center gap-4">
            <div className="flex-1 h-px bg-outline-variant"></div>
            <span className="text-[11px] text-on-surface-variant font-medium uppercase tracking-wider">or</span>
            <div className="flex-1 h-px bg-outline-variant"></div>
          </div>

          <div className="mt-4 flex justify-center">
            <GoogleLogin
              onSuccess={handleGoogleSuccess}
              onError={() => setError('Google login failed')}
              useOneTap
              theme="outline"
              size="large"
              width="100%"
            />
          </div>

          <div className="mt-6 text-center">
            <button
              onClick={() => { setIsSignup(!isSignup); setError(''); }}
              className="text-[13px] text-primary hover:text-on-primary-fixed-variant font-medium transition-colors cursor-pointer"
            >
              {isSignup ? 'Already have an account? Sign in' : "Don't have an account? Create one"}
            </button>
          </div>
        </div>

        <p className="text-center text-[11px] text-on-surface-variant mt-6">
          Default admin: admin@nurseryexpert.com / Admin@12345
        </p>
      </div>
    </div>
  );
}
