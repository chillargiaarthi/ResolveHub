import React from 'react';
import { NavLink } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { 
  LayoutDashboard, 
  PlusCircle, 
  Inbox, 
  CheckSquare, 
  Users, 
  Tag, 
  BarChart3, 
  Clock 
} from 'lucide-react';

export const Sidebar: React.FC = () => {
  const { role } = useAuth();

  const navLinkClass = ({ isActive }: { isActive: boolean }) =>
    `flex items-center gap-3 px-3.5 py-2.5 rounded-lg text-sm font-medium transition-colors ${
      isActive
        ? 'bg-brand-50 text-brand-700 font-semibold border-r-4 border-brand-600'
        : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
    }`;

  return (
    <aside className="w-64 bg-white border-r border-slate-200 flex flex-col min-h-[calc(100vh-4rem)] p-4">
      <div className="flex-1 space-y-6">
        {/* Customer Navigation */}
        {role === 'ROLE_CUSTOMER' && (
          <div>
            <p className="px-3 text-xs font-semibold uppercase tracking-wider text-slate-400 mb-2">
              Customer Portal
            </p>
            <nav className="space-y-1">
              <NavLink to="/customer/dashboard" className={navLinkClass}>
                <LayoutDashboard className="w-4 h-4" />
                Dashboard
              </NavLink>
              <NavLink to="/customer/new-complaint" className={navLinkClass}>
                <PlusCircle className="w-4 h-4" />
                Submit Complaint
              </NavLink>
              <NavLink to="/customer/history" className={navLinkClass}>
                <Inbox className="w-4 h-4" />
                Complaint History
              </NavLink>
            </nav>
          </div>
        )}

        {/* Support Staff Navigation */}
        {role === 'ROLE_SUPPORT_STAFF' && (
          <div>
            <p className="px-3 text-xs font-semibold uppercase tracking-wider text-slate-400 mb-2">
              Support Engineer
            </p>
            <nav className="space-y-1">
              <NavLink to="/staff/dashboard" className={navLinkClass}>
                <LayoutDashboard className="w-4 h-4" />
                Staff Dashboard
              </NavLink>
              <NavLink to="/staff/assigned" className={navLinkClass}>
                <CheckSquare className="w-4 h-4" />
                Assigned Complaints
              </NavLink>
            </nav>
          </div>
        )}

        {/* Administrator Navigation */}
        {role === 'ROLE_ADMIN' && (
          <div>
            <p className="px-3 text-xs font-semibold uppercase tracking-wider text-slate-400 mb-2">
              Operations & Admin
            </p>
            <nav className="space-y-1">
              <NavLink to="/admin/dashboard" className={navLinkClass}>
                <LayoutDashboard className="w-4 h-4" />
                Executive Dashboard
              </NavLink>
              <NavLink to="/admin/complaints" className={navLinkClass}>
                <Inbox className="w-4 h-4" />
                All Complaints
              </NavLink>
              <NavLink to="/admin/staff" className={navLinkClass}>
                <Users className="w-4 h-4" />
                Staff Management
              </NavLink>
              <NavLink to="/admin/categories" className={navLinkClass}>
                <Tag className="w-4 h-4" />
                Category & SLA
              </NavLink>
              <NavLink to="/admin/reports" className={navLinkClass}>
                <BarChart3 className="w-4 h-4" />
                Reports & Power BI
              </NavLink>
            </nav>
          </div>
        )}
      </div>

      {/* Support Status Footer */}
      <div className="pt-4 border-t border-slate-100 text-xs text-slate-500">
        <p className="font-semibold text-slate-700">ResolveHub Core v1.0</p>
        <p className="text-[11px] text-slate-400">PostgreSQL + Spring Boot</p>
      </div>
    </aside>
  );
};
