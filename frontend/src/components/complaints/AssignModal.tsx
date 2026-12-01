import React, { useState, useEffect } from 'react';
import { Modal } from '../common/Modal';
import { Button } from '../common/Button';
import { Select } from '../common/Select';
import { adminService } from '../../services/adminService';
import { UserProfile } from '../../types/user';

interface AssignModalProps {
  isOpen: boolean;
  onClose: () => void;
  complaintId: string;
  ticketNumber: string;
  currentStaffId?: string;
  onAssigned: () => void;
}

export const AssignModal: React.FC<AssignModalProps> = ({
  isOpen,
  onClose,
  complaintId,
  ticketNumber,
  currentStaffId,
  onAssigned,
}) => {
  const [staffList, setStaffList] = useState<UserProfile[]>([]);
  const [selectedStaffId, setSelectedStaffId] = useState<string>('');
  const [comment, setComment] = useState<string>('');
  const [isLoading, setIsLoading] = useState<boolean>(false);
  const [error, setError] = useState<string>('');

  useEffect(() => {
    if (isOpen) {
      adminService.getActiveStaff()
        .then((data) => {
          setStaffList(data);
          if (currentStaffId) {
            setSelectedStaffId(currentStaffId);
          } else if (data.length > 0) {
            setSelectedStaffId(data[0].id);
          }
        })
        .catch((err) => {
          console.error('Failed to load staff list:', err);
          setError('Failed to load active staff members');
        });
    }
  }, [isOpen, currentStaffId]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedStaffId) {
      setError('Please select a support staff member');
      return;
    }

    setIsLoading(true);
    setError('');
    try {
      await adminService.assignComplaint(complaintId, selectedStaffId, comment);
      onAssigned();
      onClose();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to assign complaint');
    } finally {
      setIsLoading(false);
    }
  };

  const staffOptions = staffList.map((s) => ({
    value: s.id,
    label: `${s.fullName} (${s.email})`,
  }));

  return (
    <Modal isOpen={isOpen} onClose={onClose} title={`Assign Ticket ${ticketNumber}`}>
      <form onSubmit={handleSubmit} className="space-y-4">
        {error && (
          <div className="p-3 bg-rose-50 border border-rose-200 text-rose-700 rounded-lg text-sm">
            {error}
          </div>
        )}

        <Select
          label="Support Staff Member"
          options={staffOptions}
          value={selectedStaffId}
          onChange={(e) => setSelectedStaffId(e.target.value)}
        />

        <div>
          <label className="block text-sm font-medium text-slate-700 mb-1">
            Assignment Note (Optional)
          </label>
          <textarea
            rows={3}
            className="w-full rounded-lg border border-slate-300 p-2.5 text-sm focus:border-brand-500 focus:ring-2 focus:ring-brand-200 focus:outline-none"
            placeholder="Reason for assignment or special instructions..."
            value={comment}
            onChange={(e) => setComment(e.target.value)}
          />
        </div>

        <div className="flex justify-end gap-3 pt-2">
          <Button type="button" variant="outline" onClick={onClose}>
            Cancel
          </Button>
          <Button type="submit" isLoading={isLoading}>
            Confirm Assignment
          </Button>
        </div>
      </form>
    </Modal>
  );
};
