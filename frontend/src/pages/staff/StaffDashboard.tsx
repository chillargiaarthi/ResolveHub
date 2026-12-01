import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { staffService } from '../../services/staffService';
import { Complaint } from '../../types/complaint';
import { StatCard } from '../../components/common/StatCard';
import { ComplaintStatusBadge } from '../../components/complaints/ComplaintStatusBadge';
import { PriorityBadge } from '../../components/complaints/PriorityBadge';
import { StatusUpdateModal } from '../../components/complaints/StatusUpdateModal';
import { Button } from '../../components/common/Button';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import { 
  Inbox, 
  Clock, 
  CheckCircle, 
  AlertTriangle, 
  ArrowRight, 
  Edit3,
  Eye
} from 'lucide-react';

export const StaffDashboard: React.FC = () => {
  const [complaints, setComplaints] = useState<Complaint[]>([]);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [selectedComplaint, setSelectedComplaint] = useState<Complaint | null>(null);
  const [isModalOpen, setIsModalOpen] = useState<boolean>(false);
  const navigate = useNavigate();

  const fetchAssigned = async () => {
    setIsLoading(true);
    try {
      const data = await staffService.getAssignedComplaints();
      setComplaints(data);
    } catch (err) {
      console.error('Failed to load staff complaints', err);
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchAssigned();
  }, []);

  const total = complaints.length;
  const inProgress = complaints.filter((c) => c.status === 'IN_PROGRESS').length;
  const pending = complaints.filter((c) => c.status === 'ASSIGNED' || c.status === 'SUBMITTED').length;
  const resolved = complaints.filter((c) => c.status === 'RESOLVED' || c.status === 'CLOSED').length;
  const overdue = complaints.filter((c) => c.overdue).length;

  if (isLoading) {
    return <LoadingSpinner size="lg" className="py-20" />;
  }

  return (
    <div className="space-y-6">
      {/* Top Banner */}
      <div className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-900 tracking-tight">Support Staff Workspace</h1>
          <p className="text-sm text-slate-500 mt-1">
            Resolve customer complaints, meet resolution SLA commitments, and provide diagnostic feedback
          </p>
        </div>
        <Link to="/staff/assigned">
          <Button variant="primary">
            View Assigned Queue ({complaints.filter(c => c.status !== 'RESOLVED' && c.status !== 'CLOSED').length})
          </Button>
        </Link>
      </div>

      {/* KPI Stats */}
      <div className="grid grid-cols-1 sm:grid-cols-4 gap-4">
        <StatCard
          title="Assigned to You"
          value={total}
          subtitle="Total assigned tickets"
          icon={<Inbox className="w-6 h-6" />}
          color="blue"
        />
        <StatCard
          title="In Progress"
          value={inProgress}
          subtitle="Currently investigating"
          icon={<Clock className="w-6 h-6" />}
          color="amber"
        />
        <StatCard
          title="Resolved"
          value={resolved}
          subtitle="Successfully resolved"
          icon={<CheckCircle className="w-6 h-6" />}
          color="emerald"
        />
        <StatCard
          title="Overdue (Critical)"
          value={overdue}
          subtitle="SLA breached"
          icon={<AlertTriangle className="w-6 h-6" />}
          color="rose"
        />
      </div>

      {/* Actionable Complaints Queue */}
      <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden">
        <div className="flex items-center justify-between px-6 py-4 border-b border-slate-100">
          <div>
            <h2 className="text-base font-bold text-slate-900">Active Action Queue</h2>
            <p className="text-xs text-slate-500">Tickets requiring your review, progress update, or resolution</p>
          </div>
          <Link to="/staff/assigned" className="text-xs font-semibold text-brand-600 hover:text-brand-700 flex items-center gap-1">
            View all assigned <ArrowRight className="w-3.5 h-3.5" />
          </Link>
        </div>

        {complaints.length === 0 ? (
          <div className="text-center py-12 px-4">
            <CheckCircle className="w-12 h-12 text-emerald-400 mx-auto mb-3" />
            <h3 className="text-sm font-semibold text-slate-700">All clear!</h3>
            <p className="text-xs text-slate-500 mt-1">You currently have no open complaints in your queue.</p>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm text-slate-600">
              <thead className="bg-slate-50 text-xs font-semibold uppercase text-slate-500 border-b border-slate-200">
                <tr>
                  <th className="px-6 py-3">Ticket #</th>
                  <th className="px-6 py-3">Title & Customer</th>
                  <th className="px-6 py-3">Priority</th>
                  <th className="px-6 py-3">Status</th>
                  <th className="px-6 py-3">SLA Deadline</th>
                  <th className="px-6 py-3 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {complaints.slice(0, 8).map((ticket) => (
                  <tr
                    key={ticket.id}
                    onClick={() => navigate(`/staff/complaints/${ticket.id}`)}
                    className="group cursor-pointer hover:bg-slate-50/90 transition-colors"
                  >
                    <td className="px-6 py-4 font-mono font-bold text-brand-700 text-xs group-hover:underline">
                      {ticket.ticketNumber}
                    </td>
                    <td className="px-6 py-4">
                      <p className="font-semibold text-slate-800 line-clamp-1 group-hover:text-brand-700 transition-colors">
                        {ticket.title}
                      </p>
                      <span className="text-xs text-slate-400">{ticket.customerName} • {ticket.categoryName}</span>
                    </td>
                    <td className="px-6 py-4">
                      <PriorityBadge priority={ticket.priority} size="sm" />
                    </td>
                    <td className="px-6 py-4">
                      <ComplaintStatusBadge status={ticket.status} size="sm" />
                    </td>
                    <td className="px-6 py-4 text-xs">
                      {ticket.overdue ? (
                        <span className="text-rose-600 font-bold flex items-center gap-1">
                          <AlertTriangle className="w-3.5 h-3.5" /> BREACHED
                        </span>
                      ) : (
                        <span className="text-slate-500">
                          {new Date(ticket.slaDueAt).toLocaleDateString(undefined, {
                            month: 'short',
                            day: 'numeric',
                            hour: '2-digit',
                            minute: '2-digit',
                          })}
                        </span>
                      )}
                    </td>
                    <td className="px-6 py-4 text-right" onClick={(e) => e.stopPropagation()}>
                      <div className="inline-flex items-center justify-end gap-2">
                        <Button
                          size="sm"
                          variant="outline"
                          onClick={() => navigate(`/staff/complaints/${ticket.id}`)}
                          title="View full ticket details"
                        >
                          <Eye className="w-3.5 h-3.5" /> View
                        </Button>
                        <Button
                          size="sm"
                          variant="secondary"
                          onClick={() => {
                            setSelectedComplaint(ticket);
                            setIsModalOpen(true);
                          }}
                        >
                          <Edit3 className="w-3.5 h-3.5" /> Update Status
                        </Button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Update Status Modal */}
      {selectedComplaint && (
        <StatusUpdateModal
          isOpen={isModalOpen}
          onClose={() => {
            setIsModalOpen(false);
            setSelectedComplaint(null);
          }}
          complaintId={selectedComplaint.id}
          ticketNumber={selectedComplaint.ticketNumber}
          currentStatus={selectedComplaint.status}
          existingResolutionNotes={selectedComplaint.resolutionNotes}
          onStatusUpdated={fetchAssigned}
        />
      )}
    </div>
  );
};
