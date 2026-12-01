import React, { useState, useEffect, useCallback } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { complaintService } from '../../services/complaintService';
import { Complaint, ComplaintActivity } from '../../types/complaint';
import { ComplaintStatusBadge } from '../../components/complaints/ComplaintStatusBadge';
import { PriorityBadge } from '../../components/complaints/PriorityBadge';
import { ComplaintTimeline } from '../../components/complaints/ComplaintTimeline';
import { FeedbackModal } from '../../components/complaints/FeedbackModal';
import { StatusUpdateModal } from '../../components/complaints/StatusUpdateModal';
import { AssignModal } from '../../components/complaints/AssignModal';
import { PriorityUpdateModal } from '../../components/complaints/PriorityUpdateModal';
import { Button } from '../../components/common/Button';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  ArrowLeft,
  Clock,
  UserCheck,
  AlertCircle,
  AlertTriangle,
  Star,
  CheckCircle2,
  MessageSquare,
  User,
  Mail,
  Tag,
  Calendar,
  Edit3,
  ArrowUpDown,
  ShieldAlert
} from 'lucide-react';

export const TicketDetailsPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const { role } = useAuth();
  const navigate = useNavigate();

  const [complaint, setComplaint] = useState<Complaint | null>(null);
  const [activities, setActivities] = useState<ComplaintActivity[]>([]);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [error, setError] = useState<string>('');
  const [activitiesError, setActivitiesError] = useState<string>('');

  // Modal states
  const [isFeedbackOpen, setIsFeedbackOpen] = useState<boolean>(false);
  const [isStatusModalOpen, setIsStatusModalOpen] = useState<boolean>(false);
  const [isAssignModalOpen, setIsAssignModalOpen] = useState<boolean>(false);
  const [isPriorityModalOpen, setIsPriorityModalOpen] = useState<boolean>(false);

  const getFallbackListRoute = () => {
    if (role === 'ROLE_ADMIN') return '/admin/complaints';
    if (role === 'ROLE_SUPPORT_STAFF') return '/staff/assigned';
    return '/customer/history';
  };

  const handleBack = () => {
    if (window.history.length > 2) {
      navigate(-1);
    } else {
      navigate(getFallbackListRoute());
    }
  };

  const loadData = useCallback(async () => {
    if (!id) {
      setError('Invalid ticket ID.');
      setIsLoading(false);
      return;
    }

    setIsLoading(true);
    setError('');
    setActivitiesError('');

    try {
      const data = await complaintService.getComplaintById(id);
      setComplaint(data);

      try {
        const acts = await complaintService.getActivities(id);
        setActivities(acts);
      } catch (actErr) {
        console.error('Failed to load ticket activities', actErr);
        setActivitiesError('Could not load activity timeline.');
      }
    } catch (err: any) {
      console.error('Failed to load ticket details', err);
      const status = err.response?.status;
      if (status === 401 || status === 403) {
        setError('You do not have permission to view this ticket.');
      } else if (status === 404) {
        setError('Ticket not found. It may have been removed or the ID is invalid.');
      } else {
        setError(err.response?.data?.message || 'Unable to load ticket details right now. Please try again.');
      }
    } finally {
      setIsLoading(false);
    }
  }, [id]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  const formatDateTime = (iso?: string) => {
    if (!iso) return 'Not available';
    return new Date(iso).toLocaleString(undefined, {
      month: 'short',
      day: 'numeric',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
  };

  const formatSlaStatusLabel = (slaStatus: Complaint['slaStatus']) => {
    return slaStatus.replace(/_/g, ' ');
  };

  if (isLoading) {
    return <LoadingSpinner size="lg" className="py-20" />;
  }

  if (error || !complaint) {
    return (
      <div className="max-w-lg mx-auto mt-8 bg-white p-8 rounded-2xl border border-slate-200 shadow-sm text-center">
        <AlertCircle className="w-12 h-12 text-rose-500 mx-auto mb-3" />
        <h2 className="text-lg font-bold text-slate-900">Unable to Open Ticket</h2>
        <p className="text-sm text-slate-500 mt-1 mb-6">{error || 'Complaint record could not be loaded.'}</p>
        <div className="flex items-center justify-center gap-3">
          <Button variant="outline" onClick={() => navigate(getFallbackListRoute())}>
            <ArrowLeft className="w-4 h-4" /> Back to Ticket List
          </Button>
          <Button variant="primary" onClick={loadData}>
            Retry
          </Button>
        </div>
      </div>
    );
  }

  const isResolvedOrClosed = complaint.status === 'RESOLVED' || complaint.status === 'CLOSED';
  const canUpdateStatus = role === 'ROLE_SUPPORT_STAFF' || role === 'ROLE_ADMIN';
  const canAdminManage = role === 'ROLE_ADMIN';
  const canSubmitFeedback = role === 'ROLE_CUSTOMER' && isResolvedOrClosed && !complaint.feedback;
  const hasResolutionDetails = Boolean(
    complaint.resolutionNotes || complaint.resolvedAt || complaint.closedAt
  );

  return (
    <div className="max-w-5xl mx-auto space-y-6 pb-10">
      {/* Top Navigation & Back Button */}
      <div className="flex items-center justify-between gap-4">
        <button
          onClick={handleBack}
          className="inline-flex items-center gap-2 text-sm font-medium text-slate-600 hover:text-slate-900 transition-colors"
        >
          <ArrowLeft className="w-4 h-4" />
          Back to Ticket List
        </button>

        <span className="text-xs font-mono text-slate-400 hidden sm:inline">
          Ref ID: {complaint.id}
        </span>
      </div>

      {/* Main Ticket Details Card */}
      <div className="bg-white p-6 sm:p-8 rounded-2xl border border-slate-200 shadow-sm space-y-6">
        {/* Header & RBAC Action Buttons */}
        <div className="flex flex-col lg:flex-row lg:items-start lg:justify-between gap-5 border-b border-slate-100 pb-6">
          <div className="space-y-2">
            <div className="flex flex-wrap items-center gap-2.5">
              <span className="font-mono text-sm font-extrabold text-brand-700 bg-brand-50 px-3 py-1 rounded-md border border-brand-100">
                {complaint.ticketNumber}
              </span>
              <ComplaintStatusBadge status={complaint.status} />
              <PriorityBadge priority={complaint.priority} />
              {complaint.overdue && (
                <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-xs font-bold bg-rose-50 text-rose-700 border border-rose-200">
                  <AlertTriangle className="w-3.5 h-3.5" /> SLA Overdue
                </span>
              )}
            </div>

            <h1 className="text-2xl font-bold text-slate-900 tracking-tight leading-snug">
              {complaint.title}
            </h1>

            <div className="flex flex-wrap items-center gap-x-4 gap-y-1 text-xs text-slate-500">
              <span className="inline-flex items-center gap-1.5">
                <Tag className="w-3.5 h-3.5 text-slate-400" />
                Category: <strong className="text-slate-700">{complaint.categoryName}</strong>
              </span>
              <span className="inline-flex items-center gap-1.5">
                <Calendar className="w-3.5 h-3.5 text-slate-400" />
                Submitted: <strong className="text-slate-700">{formatDateTime(complaint.createdAt)}</strong>
              </span>
            </div>
          </div>

          {/* Role-Based Action Controls */}
          <div className="flex flex-wrap items-center gap-2.5 flex-shrink-0">
            {canAdminManage && (
              <>
                <Button
                  variant="outline"
                  size="sm"
                  onClick={() => setIsPriorityModalOpen(true)}
                >
                  <ArrowUpDown className="w-4 h-4" />
                  Adjust Priority
                </Button>
                <Button
                  variant="secondary"
                  size="sm"
                  onClick={() => setIsAssignModalOpen(true)}
                >
                  <UserCheck className="w-4 h-4" />
                  {complaint.assignedStaffId ? 'Reassign Staff' : 'Assign Staff'}
                </Button>
              </>
            )}

            {canUpdateStatus && (
              <Button
                variant="primary"
                size="sm"
                onClick={() => setIsStatusModalOpen(true)}
              >
                <Edit3 className="w-4 h-4" />
                Update Status
              </Button>
            )}

            {canSubmitFeedback && (
              <Button
                variant="success"
                size="sm"
                onClick={() => setIsFeedbackOpen(true)}
              >
                <Star className="w-4 h-4 fill-white" />
                Rate & Give Feedback
              </Button>
            )}
          </div>
        </div>

        {/* Customer, Assignment, and SLA Metadata Grid */}
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 p-4 sm:p-5 bg-slate-50 rounded-xl border border-slate-200 text-xs">
          {/* Customer Name & Email */}
          <div>
            <span className="text-slate-400 block font-medium uppercase tracking-wider text-[10px]">
              Customer Details
            </span>
            <div className="flex items-start gap-2 mt-1.5">
              <User className="w-4 h-4 text-brand-600 flex-shrink-0 mt-0.5" />
              <div className="min-w-0">
                <p className="text-slate-900 font-semibold truncate">{complaint.customerName}</p>
                {complaint.customerEmail && (
                  <a
                    href={`mailto:${complaint.customerEmail}`}
                    className="inline-flex items-center gap-1 text-slate-500 hover:text-brand-600 break-all mt-0.5"
                  >
                    <Mail className="w-3 h-3 flex-shrink-0" />
                    <span>{complaint.customerEmail}</span>
                  </a>
                )}
              </div>
            </div>
          </div>

          {/* Assigned Support Staff */}
          <div>
            <span className="text-slate-400 block font-medium uppercase tracking-wider text-[10px]">
              Assigned Support Staff
            </span>
            <div className="flex items-center gap-2 text-slate-800 font-semibold mt-1.5">
              <UserCheck className="w-4 h-4 text-purple-600 flex-shrink-0" />
              <span className={complaint.assignedStaffName ? 'text-slate-900' : 'text-amber-700 italic'}>
                {complaint.assignedStaffName || 'Unassigned (Pending Triage)'}
              </span>
            </div>
          </div>

          {/* SLA Deadline */}
          <div>
            <span className="text-slate-400 block font-medium uppercase tracking-wider text-[10px]">
              SLA Deadline
            </span>
            <div className="flex items-center gap-2 text-slate-800 font-semibold mt-1.5">
              <Clock className={`w-4 h-4 flex-shrink-0 ${complaint.overdue ? 'text-rose-600' : 'text-brand-600'}`} />
              <span className={complaint.overdue ? 'text-rose-700' : 'text-slate-900'}>
                {formatDateTime(complaint.slaDueAt)}
              </span>
            </div>
          </div>

          {/* SLA Compliance Status */}
          <div>
            <span className="text-slate-400 block font-medium uppercase tracking-wider text-[10px]">
              SLA Status
            </span>
            <div className="flex items-center gap-1.5 mt-1.5">
              <ShieldAlert
                className={`w-4 h-4 flex-shrink-0 ${
                  complaint.slaStatus === 'MET_SLA'
                    ? 'text-emerald-600'
                    : complaint.slaStatus === 'RESOLVED_LATE' || complaint.slaStatus === 'PENDING_OVERDUE'
                    ? 'text-rose-600'
                    : 'text-amber-600'
                }`}
              />
              <span
                className={`font-bold ${
                  complaint.slaStatus === 'MET_SLA'
                    ? 'text-emerald-700'
                    : complaint.slaStatus === 'RESOLVED_LATE' || complaint.slaStatus === 'PENDING_OVERDUE'
                    ? 'text-rose-700'
                    : 'text-amber-700'
                }`}
              >
                {formatSlaStatusLabel(complaint.slaStatus)}
              </span>
            </div>
          </div>
        </div>

        {/* Complete Complaint Description */}
        <div>
          <h2 className="text-xs font-bold uppercase tracking-wider text-slate-500 mb-2">
            Complete Complaint Description
          </h2>
          <div className="p-5 bg-white rounded-xl border border-slate-200 text-sm text-slate-800 whitespace-pre-wrap leading-relaxed shadow-inner">
            {complaint.description}
          </div>
        </div>

        {/* Resolution Details (if available) */}
        {hasResolutionDetails && (
          <div className="p-5 bg-emerald-50/70 rounded-xl border border-emerald-200 text-emerald-950 space-y-2">
            <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-2">
              <h3 className="text-xs font-bold uppercase tracking-wider text-emerald-800 flex items-center gap-1.5">
                <CheckCircle2 className="w-4 h-4 text-emerald-600" /> Resolution Details
              </h3>
              <div className="flex flex-wrap gap-3 text-xs text-emerald-700">
                {complaint.resolvedAt && (
                  <span>
                    Resolved: <strong>{formatDateTime(complaint.resolvedAt)}</strong>
                  </span>
                )}
                {complaint.closedAt && (
                  <span>
                    Closed: <strong>{formatDateTime(complaint.closedAt)}</strong>
                  </span>
                )}
              </div>
            </div>
            {complaint.resolutionNotes ? (
              <p className="text-sm whitespace-pre-wrap leading-relaxed">{complaint.resolutionNotes}</p>
            ) : (
              <p className="text-xs italic text-emerald-700">
                No written resolution notes recorded for this ticket.
              </p>
            )}
          </div>
        )}

        {/* Customer Feedback & Rating (if available) */}
        {complaint.feedback && (
          <div className="p-5 bg-amber-50/70 rounded-xl border border-amber-200 space-y-2">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <h3 className="text-xs font-bold uppercase tracking-wider text-amber-900 flex items-center gap-1.5">
                <MessageSquare className="w-4 h-4 text-amber-600" /> Customer Feedback & Rating
              </h3>
              <div className="flex items-center gap-2">
                <div className="flex items-center gap-0.5" aria-label={`Rated ${complaint.feedback.rating} out of 5`}>
                  {[1, 2, 3, 4, 5].map((star) => (
                    <Star
                      key={star}
                      className={`w-4 h-4 ${
                        star <= complaint.feedback!.rating
                          ? 'fill-amber-400 text-amber-400'
                          : 'text-slate-300'
                      }`}
                    />
                  ))}
                </div>
                <span className="text-xs font-bold text-amber-800">
                  {complaint.feedback.rating} / 5
                </span>
              </div>
            </div>
            {complaint.feedback.comments ? (
              <p className="text-sm text-amber-950 italic leading-relaxed">
                "{complaint.feedback.comments}"
              </p>
            ) : (
              <p className="text-xs text-amber-700 italic">No written comment left by the customer.</p>
            )}
            <p className="text-[11px] text-amber-700">
              Submitted on {formatDateTime(complaint.feedback.createdAt)}
            </p>
          </div>
        )}
      </div>

      {/* Ticket Activity & History Timeline */}
      <div className="bg-white p-6 sm:p-8 rounded-2xl border border-slate-200 shadow-sm">
        <div className="flex items-center justify-between mb-6">
          <div>
            <h2 className="text-lg font-bold text-slate-900">Ticket Activity & History</h2>
            <p className="text-xs text-slate-500">Chronological audit trail of status transitions, assignments, and updates</p>
          </div>
          <span className="text-xs font-semibold text-slate-500 bg-slate-100 px-2.5 py-1 rounded-full">
            {activities.length} {activities.length === 1 ? 'Event' : 'Events'}
          </span>
        </div>

        {activitiesError ? (
          <div className="p-4 bg-rose-50 border border-rose-200 rounded-xl text-xs text-rose-700">
            {activitiesError}
          </div>
        ) : (
          <ComplaintTimeline activities={activities} />
        )}
      </div>

      {/* Role-Specific Modals */}
      {canSubmitFeedback && (
        <FeedbackModal
          isOpen={isFeedbackOpen}
          onClose={() => setIsFeedbackOpen(false)}
          complaintId={complaint.id}
          ticketNumber={complaint.ticketNumber}
          onFeedbackSubmitted={loadData}
        />
      )}

      {canUpdateStatus && (
        <StatusUpdateModal
          isOpen={isStatusModalOpen}
          onClose={() => setIsStatusModalOpen(false)}
          complaintId={complaint.id}
          ticketNumber={complaint.ticketNumber}
          currentStatus={complaint.status}
          existingResolutionNotes={complaint.resolutionNotes}
          onStatusUpdated={loadData}
        />
      )}

      {canAdminManage && (
        <>
          <AssignModal
            isOpen={isAssignModalOpen}
            onClose={() => setIsAssignModalOpen(false)}
            complaintId={complaint.id}
            ticketNumber={complaint.ticketNumber}
            currentStaffId={complaint.assignedStaffId}
            onAssigned={loadData}
          />
          <PriorityUpdateModal
            isOpen={isPriorityModalOpen}
            onClose={() => setIsPriorityModalOpen(false)}
            complaintId={complaint.id}
            ticketNumber={complaint.ticketNumber}
            currentPriority={complaint.priority}
            onPriorityUpdated={loadData}
          />
        </>
      )}
    </div>
  );
};
