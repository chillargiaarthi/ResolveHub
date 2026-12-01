import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { Input } from '../../components/common/Input';
import { Button } from '../../components/common/Button';
import {
  Coffee,
  Layers,
  UserCheck,
  ShieldCheck,
  User,
  AlertCircle,
  ChevronDown,
  ChevronUp,
  ArrowRight,
  Check
} from 'lucide-react';

export const LoginPage: React.FC = () => {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [selectedRoleCard, setSelectedRoleCard] = useState<string>('');
  const [showAllAccounts, setShowAllAccounts] = useState<boolean>(false);
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleDemoSelect = (demoEmail: string, demoPass: string, roleKey: string) => {
    setEmail(demoEmail);
    setPassword(demoPass);
    setSelectedRoleCard(roleKey);
    setError('');
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!email || !password) {
      setError('Please provide both email and password.');
      return;
    }

    setIsLoading(true);
    setError('');
    try {
      await login({ email, password });
      const savedUser = JSON.parse(localStorage.getItem('user') || '{}');
      if (savedUser.role === 'ROLE_ADMIN') {
        navigate('/admin/dashboard');
      } else if (savedUser.role === 'ROLE_SUPPORT_STAFF') {
        navigate('/staff/dashboard');
      } else {
        navigate('/customer/dashboard');
      }
    } catch (err: any) {
      setError(err.response?.data?.message || 'Invalid email or password. Please try again.');
    } finally {
      setIsLoading(false);
    }
  };

  // All 10 demo accounts list
  const allDemoAccounts = [
    { role: 'CUSTOMER', name: 'Sophia Martinez', email: 'sophia.martinez@demo.resolvehub.com', desc: 'Gold Rewards Member' },
    { role: 'CUSTOMER', name: 'Liam Chen', email: 'liam.chen@demo.resolvehub.com', desc: 'Mobile Order Regular' },
    { role: 'CUSTOMER', name: 'Olivia Taylor', email: 'olivia.taylor@demo.resolvehub.com', desc: 'Corporate Catering & Auto-Reload' },
    { role: 'CUSTOMER', name: 'Noah Patel', email: 'noah.patel@demo.resolvehub.com', desc: 'Drive-Thru Regular' },
    { role: 'CUSTOMER', name: 'Emma Wilson', email: 'emma.wilson@demo.resolvehub.com', desc: 'Loyalty Member' },
    { role: 'SUPPORT_STAFF', name: 'Elena Rostova', email: 'rewards.support@demo.resolvehub.com', desc: 'Rewards & Loyalty Support' },
    { role: 'SUPPORT_STAFF', name: 'David Kim', email: 'tech.support@demo.resolvehub.com', desc: 'Mobile App & Technical Support' },
    { role: 'SUPPORT_STAFF', name: 'Sarah Jenkins', email: 'store.ops@demo.resolvehub.com', desc: 'Store Operations Support' },
    { role: 'SUPPORT_STAFF', name: 'Michael Chang', email: 'billing.support@demo.resolvehub.com', desc: 'Payments & Billing Support' },
    { role: 'ADMIN', name: 'Marcus Vance', email: 'admin@demo.resolvehub.com', desc: 'Operations & SLA Administrator' },
  ];

  return (
    <div className="min-h-screen bg-slate-50 flex flex-col justify-center py-12 px-4 sm:px-6 lg:px-8">
      {/* 1. Main Heading & 2. Subtitle */}
      <div className="sm:mx-auto sm:w-full sm:max-w-2xl text-center mb-8">
        <div className="inline-flex items-center justify-center gap-3 mb-3">
          <div className="h-12 w-12 rounded-2xl bg-brand-600 flex items-center justify-center text-white shadow-lg shadow-brand-500/30">
            <Layers className="h-6 w-6" />
          </div>
          <h1 className="text-4xl font-extrabold text-slate-900 tracking-tight">
            Resolve<span className="text-brand-600">Hub</span>
          </h1>
        </div>
        <p className="text-base sm:text-lg font-medium text-slate-600 max-w-xl mx-auto">
          Customer Complaint and Service Request Management System
        </p>
      </div>

      <div className="sm:mx-auto sm:w-full sm:max-w-2xl space-y-6">
        {/* 3. Starbucks Demo Environment Section & 4. Instant Demo Logins */}
        <section className="bg-white rounded-2xl border border-emerald-200/80 shadow-md shadow-emerald-950/5 overflow-hidden">
          <div className="bg-gradient-to-r from-emerald-900 via-emerald-800 to-teal-900 px-6 py-4 text-white flex items-center justify-between gap-2">
            <div className="flex items-center gap-2.5">
              <div className="p-1.5 rounded-lg bg-white/10 border border-white/15">
                <Coffee className="w-4 h-4 text-emerald-200" />
              </div>
              <h2 className="text-base font-bold tracking-tight">
                Starbucks Demo Environment
              </h2>
            </div>
          </div>

          <div className="p-6">
            <div className="flex items-center justify-between mb-4">
              <p className="text-xs font-semibold uppercase tracking-wider text-slate-500">
                Instant Demo Logins
              </p>
              <span className="text-xs text-slate-400">Select an account to populate credentials</span>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
              {/* Customer Card */}
              <button
                type="button"
                onClick={() => handleDemoSelect('sophia.martinez@demo.resolvehub.com', 'Password123!', 'customer')}
                className={`p-4 rounded-xl border text-left transition-all relative ${
                  selectedRoleCard === 'customer'
                    ? 'border-emerald-600 bg-emerald-50/70 ring-2 ring-emerald-500/30 shadow-sm'
                    : 'border-slate-200 bg-slate-50/60 hover:bg-white hover:border-emerald-300 hover:shadow-sm'
                }`}
              >
                <div className="flex items-center justify-between mb-2.5">
                  <span className="inline-block px-2 py-0.5 rounded-md text-[10px] font-bold uppercase tracking-wider bg-emerald-100 text-emerald-800 border border-emerald-200">
                    Customer
                  </span>
                  {selectedRoleCard === 'customer' ? (
                    <Check className="w-4 h-4 text-emerald-600" />
                  ) : (
                    <User className="w-4 h-4 text-emerald-600" />
                  )}
                </div>
                <p className="text-sm font-bold text-slate-900">Sophia Martinez</p>
                <p className="text-[11px] font-mono text-slate-500 mt-0.5 truncate" title="sophia.martinez@demo.resolvehub.com">
                  sophia.martinez@demo.resolvehub.com
                </p>
                <p className="text-[11px] text-emerald-700 font-medium mt-2">Gold Rewards Member</p>
              </button>

              {/* Support Staff Card */}
              <button
                type="button"
                onClick={() => handleDemoSelect('rewards.support@demo.resolvehub.com', 'Password123!', 'staff')}
                className={`p-4 rounded-xl border text-left transition-all relative ${
                  selectedRoleCard === 'staff'
                    ? 'border-brand-600 bg-brand-50/60 ring-2 ring-brand-500/30 shadow-sm'
                    : 'border-slate-200 bg-slate-50/60 hover:bg-white hover:border-brand-300 hover:shadow-sm'
                }`}
              >
                <div className="flex items-center justify-between mb-2.5">
                  <span className="inline-block px-2 py-0.5 rounded-md text-[10px] font-bold uppercase tracking-wider bg-blue-100 text-blue-800 border border-blue-200">
                    Support Staff
                  </span>
                  {selectedRoleCard === 'staff' ? (
                    <Check className="w-4 h-4 text-brand-600" />
                  ) : (
                    <UserCheck className="w-4 h-4 text-brand-600" />
                  )}
                </div>
                <p className="text-sm font-bold text-slate-900">Elena Rostova</p>
                <p className="text-[11px] font-mono text-slate-500 mt-0.5 truncate" title="rewards.support@demo.resolvehub.com">
                  rewards.support@demo.resolvehub.com
                </p>
                <p className="text-[11px] text-brand-700 font-medium mt-2">Rewards & Loyalty Support</p>
              </button>

              {/* Administrator Card */}
              <button
                type="button"
                onClick={() => handleDemoSelect('admin@demo.resolvehub.com', 'Password123!', 'admin')}
                className={`p-4 rounded-xl border text-left transition-all relative ${
                  selectedRoleCard === 'admin'
                    ? 'border-purple-600 bg-purple-50/60 ring-2 ring-purple-500/30 shadow-sm'
                    : 'border-slate-200 bg-slate-50/60 hover:bg-white hover:border-purple-300 hover:shadow-sm'
                }`}
              >
                <div className="flex items-center justify-between mb-2.5">
                  <span className="inline-block px-2 py-0.5 rounded-md text-[10px] font-bold uppercase tracking-wider bg-purple-100 text-purple-800 border border-purple-200">
                    Administrator
                  </span>
                  {selectedRoleCard === 'admin' ? (
                    <Check className="w-4 h-4 text-purple-600" />
                  ) : (
                    <ShieldCheck className="w-4 h-4 text-purple-600" />
                  )}
                </div>
                <p className="text-sm font-bold text-slate-900">Marcus Vance</p>
                <p className="text-[11px] font-mono text-slate-500 mt-0.5 truncate" title="admin@demo.resolvehub.com">
                  admin@demo.resolvehub.com
                </p>
                <p className="text-[11px] text-purple-700 font-medium mt-2">Operations & SLA Admin</p>
              </button>
            </div>

            {/* Expandable Directory for All 10 Demo Accounts */}
            <div className="mt-4 pt-3 border-t border-slate-100 text-center">
              <button
                type="button"
                onClick={() => setShowAllAccounts(!showAllAccounts)}
                className="inline-flex items-center gap-1.5 text-xs font-semibold text-brand-600 hover:text-brand-700 transition-colors"
              >
                {showAllAccounts
                  ? 'Hide demo account directory'
                  : 'View all 10 demo accounts (5 Customers, 4 Staff, 1 Admin)'}
                {showAllAccounts ? (
                  <ChevronUp className="w-3.5 h-3.5" />
                ) : (
                  <ChevronDown className="w-3.5 h-3.5" />
                )}
              </button>

              {showAllAccounts && (
                <div className="mt-3 overflow-x-auto text-left border border-slate-200 rounded-xl max-h-60 overflow-y-auto divide-y divide-slate-100 bg-slate-50/40">
                  {allDemoAccounts.map((acc) => (
                    <div
                      key={acc.email}
                      onClick={() => handleDemoSelect(acc.email, 'Password123!', acc.email)}
                      className={`p-3 hover:bg-emerald-50/50 cursor-pointer flex items-center justify-between gap-3 transition-colors text-xs ${
                        email === acc.email ? 'bg-emerald-50/80' : ''
                      }`}
                    >
                      <div className="min-w-0">
                        <div className="flex flex-wrap items-center gap-2">
                          <span className="font-bold text-slate-900">{acc.name}</span>
                          <span className="text-[10px] px-1.5 py-0.5 rounded bg-white border border-slate-200 text-slate-600 font-mono">
                            {acc.role}
                          </span>
                          <span className="text-[11px] text-slate-500">{acc.desc}</span>
                        </div>
                        <div className="flex flex-wrap items-center gap-2 mt-1 text-[11px] text-slate-500 font-mono">
                          <span>{acc.email}</span>
                          <span className="text-slate-300">•</span>
                          <span>Password123!</span>
                        </div>
                      </div>
                      <Button size="sm" variant="outline" className="text-[11px] py-1 px-2.5 flex-shrink-0">
                        Use <ArrowRight className="w-3 h-3 ml-1" />
                      </Button>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>
        </section>

        {/* 5. Sign In Form Card */}
        <section className="bg-white py-8 px-6 sm:px-10 shadow-xl shadow-slate-200/60 rounded-2xl border border-slate-200">
          <div className="mb-6">
            <h3 className="text-lg font-bold text-slate-900 tracking-tight">Sign In</h3>
            <p className="text-xs text-slate-500 mt-1">
              Enter your account credentials or choose a demo profile above
            </p>
          </div>

          {error && (
            <div className="mb-5 flex items-center gap-2 p-3 bg-rose-50 border border-rose-200 text-rose-700 rounded-lg text-sm">
              <AlertCircle className="w-5 h-5 flex-shrink-0" />
              <span>{error}</span>
            </div>
          )}

          <form onSubmit={handleSubmit} className="space-y-4">
            <Input
              label="Email Address"
              type="email"
              autoComplete="email"
              required
              placeholder="name@demo.resolvehub.com"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
            />

            <Input
              label="Password"
              type="password"
              autoComplete="current-password"
              required
              placeholder="••••••••"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
            />

            <Button type="submit" variant="primary" className="w-full mt-2 py-2.5" isLoading={isLoading}>
              Sign In
            </Button>
          </form>

          <div className="mt-6 text-center text-xs text-slate-500 border-t border-slate-100 pt-4">
            <span>
              New customer?{' '}
              <Link to="/register" className="font-semibold text-brand-600 hover:text-brand-700">
                Register Customer Account
              </Link>
            </span>
          </div>
        </section>
      </div>
    </div>
  );
};
