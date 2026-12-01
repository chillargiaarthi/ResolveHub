import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { complaintService } from '../../services/complaintService';
import { Complaint } from '../../types/complaint';
import { StatCard } from '../../components/common/StatCard';
import { ComplaintStatusBadge } from '../../components/complaints/ComplaintStatusBadge';
import { PriorityBadge } from '../../components/complaints/PriorityBadge';
import { Button } from '../../components/common/Button';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import { 
  Inbox, 
  Clock, 
  CheckCircle, 
  PlusCircle, 
  ArrowRight, 
  AlertCircle 
} from 'lucide-react';

export const CustomerDashboard: React.FC = () => {
  const [complaints, setComplaints] = useState<Complaint[]>([]);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const navigate = useNavigate();

  useEffect(() => {
    complaintService.getMyComplaints()
      .then(setComplaints)
      .catch((err) => console.error('Failed to fetch complaints', err))
      .finally(() => setIsLoading(false));
  }, []);

  const total = complaints.length;
  const active = complaints.filter(
    (c) => c.status === 'SUBMITTED' || c.status === 'ASSIGNED' || c.status === 'IN_PROGRESS'
  ).length;
  const resolved = complaints.filter(
    (c) => c.status === 'RESOLVED' || c.status === 'CLOSED'
  ).length;

  if (isLoading) {
    return <LoadingSpinner size="lg" className="py-20" />;
  }

  return (
    <div className="space-y-6">
      {/* Top Banner */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4 bg-white p-6 rounded-2xl border border-slate-200 shadow-sm">
        <div>
          <h1 className="text-2xl font-bold text-slate-900 tracking-tight">Customer Service Portal</h1>
          <p className="text-sm text-slate-500 mt-1">
            Submit service requests, follow ticket lifecycles, and review resolution progress
          </p>
        </div>
        <Link to="/customer/new-complaint">
          <Button variant="primary">
            <PlusCircle className="w-4 h-4" />
            File New Complaint
          </Button>
        </Link>
      </div>

      {/* KPI Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-5">
        <StatCard
          title="Total Filed"
          value={total}
          subtitle="All lifetime tickets"
          icon={<Inbox className="w-6 h-6" />}
          color="blue"
        />
        <StatCard
          title="Active Tickets"
          value={active}
          subtitle="Currently being resolved"
          icon={<Clock className="w-6 h-6" />}
          color="amber"
        />
        <StatCard
          title="Resolved"
          value={resolved}
          subtitle="Successfully closed issues"
          icon={<CheckCircle className="w-6 h-6" />}
          color="emerald"
        />
      </div>

      {/* Recent Complaints Section */}
      <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden">
        <div className="flex items-center justify-between px-6 py-4 border-b border-slate-100">
          <div>
            <h2 className="text-base font-bold text-slate-900">Recent Complaints</h2>
            <p className="text-xs text-slate-500">Your latest filed requests and current state</p>
          </div>
          <Link to="/customer/history" className="text-xs font-semibold text-brand-600 hover:text-brand-700 flex items-center gap-1">
            View full history <ArrowRight className="w-3.5 h-3.5" />
          </Link>
        </div>

        {complaints.length === 0 ? (
          <div className="text-center py-12 px-4">
            <Inbox className="w-12 h-12 text-slate-300 mx-auto mb-3" />
            <h3 className="text-sm font-semibold text-slate-700">No complaints filed yet</h3>
            <p className="text-xs text-slate-500 max-w-sm mx-auto mt-1 mb-4">
              If you are facing any issues with billing, software, or account access, submit a ticket.
            </p>
            <Link to="/customer/new-complaint">
              <Button size="sm" variant="primary">
                <PlusCircle className="w-4 h-4" />
                Submit Your First Ticket
              </Button>
            </Link>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm text-slate-600">
              <thead className="bg-slate-50 text-xs font-semibold uppercase text-slate-500 border-b border-slate-200">
                <tr>
                  <th className="px-6 py-3">Ticket #</th>
                  <th className="px-6 py-3">Title & Category</th>
                  <th className="px-6 py-3">Priority</th>
                  <th className="px-6 py-3">Status</th>
                  <th className="px-6 py-3">SLA Target</th>
                  <th className="px-6 py-3 text-right">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {complaints.slice(0, 5).map((ticket) => (
                  <tr
                    key={ticket.id}
                    onClick={() => navigate(`/customer/complaints/${ticket.id}`)}
                    className="group cursor-pointer hover:bg-slate-50/90 transition-colors"
                  >
                    <td className="px-6 py-4 font-mono font-bold text-brand-700 text-xs group-hover:underline">
                      {ticket.ticketNumber}
                    </td>
                    <td className="px-6 py-4">
                      <p className="font-semibold text-slate-800 line-clamp-1 group-hover:text-brand-700 transition-colors">
                        {ticket.title}
                      </p>
                      <span className="text-xs text-slate-400">{ticket.categoryName}</span>
                    </td>
                    <td className="px-6 py-4">
                      <PriorityBadge priority={ticket.priority} size="sm" />
                    </td>
                    <td className="px-6 py-4">
                      <ComplaintStatusBadge status={ticket.status} size="sm" />
                    </td>
                    <td className="px-6 py-4 text-xs text-slate-500">
                      {ticket.overdue ? (
                        <span className="text-rose-600 font-semibold flex items-center gap-1">
                          <AlertCircle className="w-3.5 h-3.5" /> Overdue
                        </span>
                      ) : (
                        new Date(ticket.slaDueAt).toLocaleDateString(undefined, {
                          month: 'short',
                          day: 'numeric',
                          hour: '2-digit',
                          minute: '2-digit',
                        })
                      )}
                    </td>
                    <td className="px-6 py-4 text-right" onClick={(e) => e.stopPropagation()}>
                      <Link to={`/customer/complaints/${ticket.id}`}>
                        <Button size="sm" variant="outline">
                          View Details
                        </Button>
                      </Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
};
