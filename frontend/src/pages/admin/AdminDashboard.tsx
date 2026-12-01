import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { analyticsService } from '../../services/analyticsService';
import { DashboardStats } from '../../types/analytics';
import { StatCard } from '../../components/common/StatCard';
import { Button } from '../../components/common/Button';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import { 
  Inbox, 
  Clock, 
  CheckCircle, 
  AlertTriangle, 
  Users, 
  TrendingUp, 
  RefreshCw, 
  ShieldCheck, 
  PieChart 
} from 'lucide-react';

export const AdminDashboard: React.FC = () => {
  const [stats, setStats] = useState<DashboardStats | null>(null);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [isScanning, setIsScanning] = useState<boolean>(false);
  const [scanMessage, setScanMessage] = useState<string>('');

  const fetchStats = async () => {
    setIsLoading(true);
    try {
      const data = await analyticsService.getDashboardStats();
      setStats(data);
    } catch (err) {
      console.error('Failed to load dashboard metrics', err);
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchStats();
  }, []);

  const handleScanSla = async () => {
    setIsScanning(true);
    setScanMessage('');
    try {
      await analyticsService.triggerSlaScan();
      setScanMessage('SLA scan completed! Deduplicated breach alerts dispatched to staff & admin in-app notifications.');
      await fetchStats();
    } catch (err) {
      console.error('Failed to trigger SLA scan', err);
    } finally {
      setIsScanning(false);
    }
  };

  if (isLoading || !stats) {
    return <LoadingSpinner size="lg" className="py-20" />;
  }

  return (
    <div className="space-y-6">
      {/* Top Banner */}
      <div className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-900 tracking-tight">Executive Operations Dashboard</h1>
          <p className="text-sm text-slate-500 mt-1">
            Real-time organizational complaint lifecycle, SLA compliance, and support efficiency metrics
          </p>
        </div>
        <div className="flex items-center gap-3">
          <Button
            variant="outline"
            size="sm"
            onClick={handleScanSla}
            isLoading={isScanning}
          >
            <RefreshCw className="w-4 h-4" /> Trigger SLA Breach Scan
          </Button>
          <Link to="/admin/complaints">
            <Button variant="primary" size="sm">
              Manage Complaints
            </Button>
          </Link>
        </div>
      </div>

      {scanMessage && (
        <div className="p-3 bg-emerald-50 border border-emerald-200 text-emerald-800 rounded-xl text-xs font-medium flex items-center gap-2">
          <CheckCircle className="w-4 h-4 text-emerald-600 flex-shrink-0" />
          <span>{scanMessage}</span>
        </div>
      )}

      {/* Primary KPI Grid */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard
          title="Total Complaints"
          value={stats.totalComplaints}
          subtitle={`${stats.totalCustomers} registered customers`}
          icon={<Inbox className="w-6 h-6" />}
          color="blue"
        />
        <StatCard
          title="SLA Compliance"
          value={`${stats.slaComplianceRate}%`}
          subtitle={`${stats.metSlaComplaints} on-time vs ${stats.resolvedLateComplaints} late`}
          icon={<ShieldCheck className="w-6 h-6" />}
          color="emerald"
        />
        <StatCard
          title="Active Overdue"
          value={stats.overdueComplaints}
          subtitle="Tickets past SLA deadline"
          icon={<AlertTriangle className="w-6 h-6" />}
          color="rose"
        />
        <StatCard
          title="Avg Resolution Time"
          value={`${stats.avgResolutionHours} hrs`}
          subtitle="Across resolved tickets"
          icon={<Clock className="w-6 h-6" />}
          color="purple"
        />
      </div>

      {/* Second Row: Status Distribution & Category Breakdown */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Status Breakdown */}
        <div className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm">
          <h2 className="text-base font-bold text-slate-900 mb-4 flex items-center gap-2">
            <PieChart className="w-4 h-4 text-brand-600" /> Ticket Status Distribution
          </h2>
          <div className="space-y-3">
            {Object.entries(stats.statusBreakdown).map(([status, count]) => {
              const total = stats.totalComplaints || 1;
              const pct = Math.round((count / total) * 100);
              return (
                <div key={status}>
                  <div className="flex justify-between text-xs font-semibold mb-1">
                    <span className="text-slate-700">{status}</span>
                    <span className="text-slate-500">{count} ({pct}%)</span>
                  </div>
                  <div className="w-full bg-slate-100 rounded-full h-2 overflow-hidden">
                    <div
                      className={`h-2 rounded-full ${
                        status === 'RESOLVED' || status === 'CLOSED'
                          ? 'bg-emerald-500'
                          : status === 'IN_PROGRESS'
                          ? 'bg-brand-500'
                          : status === 'REJECTED'
                          ? 'bg-slate-400'
                          : 'bg-amber-400'
                      }`}
                      style={{ width: `${pct}%` }}
                    />
                  </div>
                </div>
              );
            })}
          </div>
        </div>

        {/* Category Breakdown */}
        <div className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm">
          <h2 className="text-base font-bold text-slate-900 mb-4 flex items-center gap-2">
            <TrendingUp className="w-4 h-4 text-brand-600" /> Category Breakdown
          </h2>
          <div className="space-y-3">
            {stats.monthlyTrends.map((cat) => {
              const total = stats.totalComplaints || 1;
              const pct = Math.round((cat.count / total) * 100);
              return (
                <div key={cat.categoryName}>
                  <div className="flex justify-between text-xs font-semibold mb-1">
                    <span className="text-slate-700 line-clamp-1">{cat.categoryName}</span>
                    <span className="text-slate-500">{cat.count} ({pct}%)</span>
                  </div>
                  <div className="w-full bg-slate-100 rounded-full h-2 overflow-hidden">
                    <div
                      className="bg-brand-600 h-2 rounded-full"
                      style={{ width: `${pct}%` }}
                    />
                  </div>
                </div>
              );
            })}
            {stats.monthlyTrends.length === 0 && (
              <p className="text-xs text-slate-400 italic">No category data recorded yet.</p>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};
