import React, { useState, useEffect } from 'react';
import { Modal } from '../common/Modal';
import { Button } from '../common/Button';
import { Select } from '../common/Select';
import { ComplaintStatus } from '../../types/complaint';
import { staffService } from '../../services/staffService';

interface StatusUpdateModalProps {
  isOpen: boolean;
  onClose: () => void;
  complaintId: string;
  ticketNumber: string;
  currentStatus: ComplaintStatus;
  existingResolutionNotes?: string;
  onStatusUpdated: () => void;
}

export const StatusUpdateModal: React.FC<StatusUpdateModalProps> = ({
  isOpen,
  onClose,
  complaintId,
  ticketNumber,
  currentStatus,
  existingResolutionNotes,
  onStatusUpdated,
}) => {
  const [status, setStatus] = useState<ComplaintStatus>(currentStatus);
  const [resolutionNotes, setResolutionNotes] = useState<string>(existingResolutionNotes || '');
  const [comment, setComment] = useState<string>('');
  const [isLoading, setIsLoading] = useState<boolean>(false);
  const [error, setError] = useState<string>('');

  useEffect(() => {
    if (isOpen) {
      setStatus(currentStatus);
      setResolutionNotes(existingResolutionNotes || '');
      setComment('');
      setError('');
    }
  }, [isOpen, currentStatus, existingResolutionNotes]);

  const statusOptions: Array<{ value: ComplaintStatus; label: string }> = [
    { value: 'ASSIGNED', label: 'ASSIGNED - Ticket received' },
    { value: 'IN_PROGRESS', label: 'IN_PROGRESS - Investigating / Working' },
    { value: 'RESOLVED', label: 'RESOLVED - Issue solved' },
    { value: 'CLOSED', label: 'CLOSED - Verified & Completed' },
    { value: 'REJECTED', label: 'REJECTED - Not actionable / Invalid' },
  ];

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (status === currentStatus) {
      setError(`Ticket is already in status: ${currentStatus}. Select a different status.`);
      return;
    }
    if (status === 'RESOLVED' && (!resolutionNotes || resolutionNotes.trim().length < 5)) {
      setError('Please provide resolution notes (minimum 5 characters) explaining how the issue was resolved.');
      return;
    }

    setIsLoading(true);
    setError('');
    try {
      await staffService.updateComplaintStatus(complaintId, {
        status,
        resolutionNotes: status === 'RESOLVED' ? resolutionNotes.trim() : undefined,
        comment: comment.trim() || undefined,
      });
      onStatusUpdated();
      onClose();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to update status');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <Modal isOpen={isOpen} onClose={onClose} title={`Update Status: ${ticketNumber}`}>
      <form onSubmit={handleSubmit} className="space-y-4">
        {error && (
          <div className="p-3 bg-rose-50 border border-rose-200 text-rose-700 rounded-lg text-sm">
            {error}
          </div>
        )}

        <Select
          label="New Ticket Status"
          options={statusOptions}
          value={status}
          onChange={(e) => setStatus(e.target.value as ComplaintStatus)}
        />

        {status === 'RESOLVED' && (
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">
              Resolution Notes <span className="text-rose-500">*</span>
            </label>
            <textarea
              rows={3}
              required
              className="w-full rounded-lg border border-slate-300 p-2.5 text-sm focus:border-brand-500 focus:ring-2 focus:ring-brand-200 focus:outline-none"
              placeholder="Detail the technical fix, steps taken, or solution provided to the customer..."
              value={resolutionNotes}
              onChange={(e) => setResolutionNotes(e.target.value)}
            />
          </div>
        )}

        <div>
          <label className="block text-sm font-medium text-slate-700 mb-1">
            Progress Comment (Optional)
          </label>
          <textarea
            rows={2}
            className="w-full rounded-lg border border-slate-300 p-2.5 text-sm focus:border-brand-500 focus:ring-2 focus:ring-brand-200 focus:outline-none"
            placeholder="Add internal notes or customer-visible activity log..."
            value={comment}
            onChange={(e) => setComment(e.target.value)}
          />
        </div>

        <div className="flex justify-end gap-3 pt-2">
          <Button type="button" variant="outline" onClick={onClose}>
            Cancel
          </Button>
          <Button type="submit" variant={status === 'RESOLVED' ? 'success' : 'primary'} isLoading={isLoading}>
            Update Status
          </Button>
        </div>
      </form>
    </Modal>
  );
};
