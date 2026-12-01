import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { adminService } from '../../services/adminService';
import { categoryService } from '../../services/categoryService';
import { Complaint } from '../../types/complaint';
import { Category } from '../../types/category';
import { ComplaintStatusBadge } from '../../components/complaints/ComplaintStatusBadge';
import { PriorityBadge } from '../../components/complaints/PriorityBadge';
import { AssignModal } from '../../components/complaints/AssignModal';
import { PriorityUpdateModal } from '../../components/complaints/PriorityUpdateModal';
import { Button } from '../../components/common/Button';
import { Input } from '../../components/common/Input';
import { Select } from '../../components/common/Select';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import { 
  UserCheck, 
  AlertTriangle, 
  Search, 
  ArrowUpDown, 
  ChevronLeft, 
  ChevronRight,
  Eye
} from 'lucide-react';

export const AllComplaintsPage: React.FC = () => {
  const [complaints, setComplaints] = useState<Complaint[]>([]);
  const [totalPages, setTotalPages] = useState<number>(1);
  const [page, setPage] = useState<number>(0);
  const [totalElements, setTotalElements] = useState<number>(0);

  // Filters
  const [search, setSearch] = useState<string>('');
  const [statusFilter, setStatusFilter] = useState<string>('');
  const [priorityFilter, setPriorityFilter] = useState<string>('');
  const [categoryFilter, setCategoryFilter] = useState<string>('');

  const [categories, setCategories] = useState<Category[]>([]);

  // Modals state
  const [assignTarget, setAssignTarget] = useState<Complaint | null>(null);
  const [priorityTarget, setPriorityTarget] = useState<Complaint | null>(null);

  const [isLoading, setIsLoading] = useState<boolean>(true);
  const navigate = useNavigate();

  const fetchComplaints = async () => {
    setIsLoading(true);
    try {
      const data = await adminService.getAllComplaints({
        status: statusFilter || undefined,
        priority: priorityFilter || undefined,
        categoryId: categoryFilter ? Number(categoryFilter) : undefined,
        search: search.trim() || undefined,
        page,
        size: 10,
      });
      setComplaints(data.content);
      setTotalPages(data.totalPages);
      setTotalElements(data.totalElements);
    } catch (err) {
      console.error('Failed to load complaints', err);
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    categoryService.getActiveCategories().then(setCategories).catch(console.error);
  }, []);

  useEffect(() => {
    fetchComplaints();
  }, [page, statusFilter, priorityFilter, categoryFilter]);

  const handleSearchSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setPage(0);
    fetchComplaints();
  };

  return (
    <div className="space-y-6">
      <div className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm">
        <h1 className="text-2xl font-bold text-slate-900 tracking-tight">All Organization Complaints</h1>
        <p className="text-sm text-slate-500 mt-1">
          Master operations registry: Assign support engineers, adjust priorities, and inspect SLA health
        </p>
      </div>

      {/* Filter and Search Bar */}
      <div className="bg-white p-5 rounded-2xl border border-slate-200 shadow-sm space-y-4">
        <form onSubmit={handleSearchSubmit} className="flex flex-col sm:flex-row gap-3">
          <div className="flex-1">
            <Input
              placeholder="Search by ticket #, title, or customer name..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
          </div>
          <Button type="submit" variant="primary">
            <Search className="w-4 h-4" /> Search
          </Button>
        </form>

        <div className="grid grid-cols-1 sm:grid-cols-3 gap-3 pt-3 border-t border-slate-100 text-xs">
          <Select
            label="Filter Status"
            options={[
              { value: '', label: 'All Statuses' },
              { value: 'SUBMITTED', label: 'SUBMITTED' },
              { value: 'ASSIGNED', label: 'ASSIGNED' },
              { value: 'IN_PROGRESS', label: 'IN_PROGRESS' },
              { value: 'RESOLVED', label: 'RESOLVED' },
              { value: 'CLOSED', label: 'CLOSED' },
              { value: 'REJECTED', label: 'REJECTED' },
            ]}
            value={statusFilter}
            onChange={(e) => {
              setStatusFilter(e.target.value);
              setPage(0);
            }}
          />

          <Select
            label="Filter Priority"
            options={[
              { value: '', label: 'All Priorities' },
              { value: 'LOW', label: 'LOW' },
              { value: 'MEDIUM', label: 'MEDIUM' },
              { value: 'HIGH', label: 'HIGH' },
              { value: 'URGENT', label: 'URGENT' },
            ]}
            value={priorityFilter}
            onChange={(e) => {
              setPriorityFilter(e.target.value);
              setPage(0);
            }}
          />

          <Select
            label="Filter Category"
            options={[
              { value: '', label: 'All Categories' },
              ...categories.map((c) => ({ value: String(c.id), label: c.name })),
            ]}
            value={categoryFilter}
            onChange={(e) => {
              setCategoryFilter(e.target.value);
              setPage(0);
            }}
          />
        </div>
      </div>

      {/* Master Complaints Table */}
      <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden">
        {isLoading ? (
          <LoadingSpinner size="lg" className="py-20" />
        ) : complaints.length === 0 ? (
          <div className="text-center py-16 px-4">
            <AlertTriangle className="w-12 h-12 text-slate-300 mx-auto mb-3" />
            <h3 className="text-sm font-semibold text-slate-700">No complaints found</h3>
            <p className="text-xs text-slate-500 mt-1">Try resetting your search query or filters.</p>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm text-slate-600">
              <thead className="bg-slate-50 text-xs font-semibold uppercase text-slate-500 border-b border-slate-200">
                <tr>
                  <th className="px-6 py-3">Ticket #</th>
                  <th className="px-6 py-3">Issue Details</th>
                  <th className="px-6 py-3">Priority</th>
                  <th className="px-6 py-3">Status</th>
                  <th className="px-6 py-3">Assigned Staff</th>
                  <th className="px-6 py-3">SLA Status</th>
                  <th className="px-6 py-3 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {complaints.map((ticket) => (
                  <tr
                    key={ticket.id}
                    onClick={() => navigate(`/admin/complaints/${ticket.id}`)}
                    className="group cursor-pointer hover:bg-slate-50/90 transition-colors"
                  >
                    <td className="px-6 py-4 font-mono font-bold text-brand-700 text-xs group-hover:underline">
                      {ticket.ticketNumber}
                    </td>
                    <td className="px-6 py-4">
                      <p className="font-semibold text-slate-800 line-clamp-1 group-hover:text-brand-700 transition-colors">
                        {ticket.title}
                      </p>
                      <span className="text-xs text-slate-400">
                        {ticket.customerName} • {ticket.categoryName}
                      </span>
                    </td>
                    <td className="px-6 py-4" onClick={(e) => e.stopPropagation()}>
                      <div className="flex items-center gap-1.5">
                        <PriorityBadge priority={ticket.priority} size="sm" />
                        <button
                          onClick={() => setPriorityTarget(ticket)}
                          className="text-slate-400 hover:text-slate-600 p-0.5 rounded"
                          title="Change Priority"
                        >
                          <ArrowUpDown className="w-3.5 h-3.5" />
                        </button>
                      </div>
                    </td>
                    <td className="px-6 py-4">
                      <ComplaintStatusBadge status={ticket.status} size="sm" />
                    </td>
                    <td className="px-6 py-4 text-xs font-medium text-slate-700">
                      {ticket.assignedStaffName ? (
                        <span className="text-slate-800">{ticket.assignedStaffName}</span>
                      ) : (
                        <span className="text-amber-600 font-semibold italic">Unassigned</span>
                      )}
                    </td>
                    <td className="px-6 py-4 text-xs">
                      <span
                        className={`font-semibold ${
                          ticket.slaStatus === 'MET_SLA'
                            ? 'text-emerald-600'
                            : ticket.slaStatus === 'RESOLVED_LATE' || ticket.slaStatus === 'PENDING_OVERDUE'
                            ? 'text-rose-600 font-bold'
                            : 'text-amber-600'
                        }`}
                      >
                        {ticket.slaStatus.replace('_', ' ')}
                      </span>
                    </td>
                    <td className="px-6 py-4 text-right" onClick={(e) => e.stopPropagation()}>
                      <div className="inline-flex items-center justify-end gap-2">
                        <Button
                          size="sm"
                          variant="outline"
                          onClick={() => navigate(`/admin/complaints/${ticket.id}`)}
                          title="View full ticket details"
                        >
                          <Eye className="w-3.5 h-3.5" /> View
                        </Button>
                        <Button
                          size="sm"
                          variant="secondary"
                          onClick={() => setAssignTarget(ticket)}
                        >
                          <UserCheck className="w-3.5 h-3.5" />
                          {ticket.assignedStaffId ? 'Reassign' : 'Assign'}
                        </Button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {/* Pagination Footer */}
        {totalPages > 1 && (
          <div className="flex items-center justify-between px-6 py-3 border-t border-slate-100 bg-slate-50/50 text-xs text-slate-500">
            <span>
              Showing {complaints.length} of {totalElements} complaints
            </span>
            <div className="flex items-center gap-2">
              <Button
                size="sm"
                variant="outline"
                disabled={page === 0}
                onClick={() => setPage(page - 1)}
              >
                <ChevronLeft className="w-3.5 h-3.5" /> Prev
              </Button>
              <span className="font-semibold text-slate-700">
                Page {page + 1} of {totalPages}
              </span>
              <Button
                size="sm"
                variant="outline"
                disabled={page >= totalPages - 1}
                onClick={() => setPage(page + 1)}
              >
                Next <ChevronRight className="w-3.5 h-3.5" />
              </Button>
            </div>
          </div>
        )}
      </div>

      {/* Assignment Modal */}
      {assignTarget && (
        <AssignModal
          isOpen={!!assignTarget}
          onClose={() => setAssignTarget(null)}
          complaintId={assignTarget.id}
          ticketNumber={assignTarget.ticketNumber}
          currentStaffId={assignTarget.assignedStaffId}
          onAssigned={fetchComplaints}
        />
      )}

      {/* Priority Change Modal */}
      {priorityTarget && (
        <PriorityUpdateModal
          isOpen={!!priorityTarget}
          onClose={() => setPriorityTarget(null)}
          complaintId={priorityTarget.id}
          ticketNumber={priorityTarget.ticketNumber}
          currentPriority={priorityTarget.priority}
          onPriorityUpdated={fetchComplaints}
        />
      )}
    </div>
  );
};
