import React, { useState, useEffect } from 'react';
import { Modal } from '../common/Modal';
import { Button } from '../common/Button';
import { Select } from '../common/Select';
import { Priority } from '../../types/complaint';
import { adminService } from '../../services/adminService';

interface PriorityUpdateModalProps {
  isOpen: boolean;
  onClose: () => void;
  complaintId: string;
  ticketNumber: string;
  currentPriority: Priority;
  onPriorityUpdated: () => void;
}

export const PriorityUpdateModal: React.FC<PriorityUpdateModalProps> = ({
  isOpen,
  onClose,
  complaintId,
  ticketNumber,
  currentPriority,
  onPriorityUpdated,
}) => {
  const [priority, setPriority] = useState<Priority>(currentPriority);
  const [comment, setComment] = useState<string>('');
  const [isLoading, setIsLoading] = useState<boolean>(false);
  const [error, setError] = useState<string>('');

  useEffect(() => {
    if (isOpen) {
      setPriority(currentPriority);
      setComment('');
      setError('');
    }
  }, [isOpen, currentPriority]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (priority === currentPriority) {
      setError(`Priority is already set to ${currentPriority}.`);
      return;
    }

    setIsLoading(true);
    setError('');
    try {
      await adminService.updatePriority(complaintId, priority, comment.trim() || undefined);
      onPriorityUpdated();
      onClose();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to update priority');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <Modal isOpen={isOpen} onClose={onClose} title={`Adjust Priority: ${ticketNumber}`}>
      <form onSubmit={handleSubmit} className="space-y-4">
        {error && (
          <div className="p-3 bg-rose-50 border border-rose-200 text-rose-700 rounded-lg text-sm">
            {error}
          </div>
        )}

        <Select
          label="New Priority"
          options={[
            { value: 'LOW', label: 'LOW - 1.5x SLA Target' },
            { value: 'MEDIUM', label: 'MEDIUM - 1.0x SLA Target' },
            { value: 'HIGH', label: 'HIGH - 0.5x SLA Target' },
            { value: 'URGENT', label: 'URGENT - 0.25x SLA Target' },
          ]}
          value={priority}
          onChange={(e) => setPriority(e.target.value as Priority)}
        />

        <div>
          <label className="block text-sm font-medium text-slate-700 mb-1">
            Reason for Priority Adjustment (Optional)
          </label>
          <textarea
            rows={2}
            className="w-full rounded-lg border border-slate-300 p-2.5 text-sm focus:border-brand-500 focus:outline-none"
            placeholder="Customer escalated, system severity increased, etc."
            value={comment}
            onChange={(e) => setComment(e.target.value)}
          />
        </div>

        <div className="flex justify-end gap-3 pt-2">
          <Button type="button" variant="outline" onClick={onClose}>
            Cancel
          </Button>
          <Button type="submit" variant="primary" isLoading={isLoading}>
            Save Priority
          </Button>
        </div>
      </form>
    </Modal>
  );
};
