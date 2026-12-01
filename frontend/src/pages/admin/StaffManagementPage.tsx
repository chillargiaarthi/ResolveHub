import React, { useState, useEffect } from 'react';
import { adminService } from '../../services/adminService';
import { UserProfile, CreateStaffInput } from '../../types/user';
import { Button } from '../../components/common/Button';
import { Input } from '../../components/common/Input';
import { Modal } from '../../components/common/Modal';
import { Badge } from '../../components/common/Badge';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import { UserPlus, Shield, CheckCircle, XCircle, AlertCircle } from 'lucide-react';

export const StaffManagementPage: React.FC = () => {
  const [staffList, setStaffList] = useState<UserProfile[]>([]);
  const [isModalOpen, setIsModalOpen] = useState<boolean>(false);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [isSubmitting, setIsSubmitting] = useState<boolean>(false);
  const [error, setError] = useState<string>('');

  const [form, setForm] = useState<CreateStaffInput>({
    email: '',
    password: '',
    fullName: '',
    phone: '',
  });

  const fetchStaff = async () => {
    setIsLoading(true);
    try {
      const data = await adminService.getAllStaff();
      setStaffList(data);
    } catch (err) {
      console.error('Failed to load staff list', err);
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchStaff();
  }, []);

  const handleCreateStaff = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!form.email || !form.password || !form.fullName) {
      setError('Please fill in all mandatory fields.');
      return;
    }
    if (form.password.length < 8) {
      setError('Password must be at least 8 characters long.');
      return;
    }

    setIsSubmitting(true);
    setError('');
    try {
      await adminService.createStaff(form);
      setIsModalOpen(false);
      setForm({ email: '', password: '', fullName: '', phone: '' });
      fetchStaff();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to create staff member.');
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleToggleStatus = async (staffId: string) => {
    try {
      await adminService.toggleStaffStatus(staffId);
      fetchStaff();
    } catch (err) {
      console.error('Failed to toggle status', err);
    }
  };

  if (isLoading) {
    return <LoadingSpinner size="lg" className="py-20" />;
  }

  return (
    <div className="space-y-6">
      <div className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-900 tracking-tight">Support Staff Management</h1>
          <p className="text-sm text-slate-500 mt-1">
            Provision, monitor, and manage support engineer accounts authorized to resolve customer complaints
          </p>
        </div>
        <Button variant="primary" onClick={() => setIsModalOpen(true)}>
          <UserPlus className="w-4 h-4" /> Provision New Staff Member
        </Button>
      </div>

      {/* Staff Table */}
      <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden">
        <table className="w-full text-left text-sm text-slate-600">
          <thead className="bg-slate-50 text-xs font-semibold uppercase text-slate-500 border-b border-slate-200">
            <tr>
              <th className="px-6 py-3">Support Engineer</th>
              <th className="px-6 py-3">Email</th>
              <th className="px-6 py-3">Phone</th>
              <th className="px-6 py-3">Role</th>
              <th className="px-6 py-3">Status</th>
              <th className="px-6 py-3 text-right">Actions</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {staffList.map((staff) => (
              <tr key={staff.id} className="hover:bg-slate-50/80 transition-colors">
                <td className="px-6 py-4 font-semibold text-slate-900">
                  {staff.fullName}
                </td>
                <td className="px-6 py-4 text-slate-600 font-mono text-xs">{staff.email}</td>
                <td className="px-6 py-4 text-slate-500 text-xs">{staff.phone || '—'}</td>
                <td className="px-6 py-4">
                  <Badge variant="blue" size="sm">SUPPORT_STAFF</Badge>
                </td>
                <td className="px-6 py-4">
                  {staff.isActive ? (
                    <span className="inline-flex items-center gap-1 text-xs font-semibold text-emerald-600">
                      <CheckCircle className="w-3.5 h-3.5" /> Active
                    </span>
                  ) : (
                    <span className="inline-flex items-center gap-1 text-xs font-semibold text-slate-400">
                      <XCircle className="w-3.5 h-3.5" /> Deactivated
                    </span>
                  )}
                </td>
                <td className="px-6 py-4 text-right">
                  <Button
                    size="sm"
                    variant={staff.isActive ? 'outline' : 'secondary'}
                    onClick={() => handleToggleStatus(staff.id)}
                  >
                    {staff.isActive ? 'Deactivate' : 'Activate'}
                  </Button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* Provision Staff Modal */}
      <Modal isOpen={isModalOpen} onClose={() => setIsModalOpen(false)} title="Provision Support Staff Account">
        <form onSubmit={handleCreateStaff} className="space-y-4">
          {error && (
            <div className="p-3 bg-rose-50 border border-rose-200 text-rose-700 rounded-lg text-sm flex items-center gap-2">
              <AlertCircle className="w-4 h-4 flex-shrink-0" />
              <span>{error}</span>
            </div>
          )}

          <Input
            label="Full Name"
            required
            placeholder="Alex Morgan"
            value={form.fullName}
            onChange={(e) => setForm({ ...form, fullName: e.target.value })}
          />

          <Input
            label="Corporate Email Address"
            type="email"
            required
            placeholder="alex.morgan@company.com"
            value={form.email}
            onChange={(e) => setForm({ ...form, email: e.target.value })}
          />

          <Input
            label="Initial Password (min 8 characters)"
            type="password"
            required
            placeholder="••••••••"
            value={form.password}
            onChange={(e) => setForm({ ...form, password: e.target.value })}
          />

          <Input
            label="Contact Phone (Optional)"
            type="tel"
            placeholder="+1-555-0155"
            value={form.phone}
            onChange={(e) => setForm({ ...form, phone: e.target.value })}
          />

          <div className="flex justify-end gap-3 pt-3 border-t border-slate-100">
            <Button type="button" variant="outline" onClick={() => setIsModalOpen(false)}>
              Cancel
            </Button>
            <Button type="submit" variant="primary" isLoading={isSubmitting}>
              Create Staff Account
            </Button>
          </div>
        </form>
      </Modal>
    </div>
  );
};
