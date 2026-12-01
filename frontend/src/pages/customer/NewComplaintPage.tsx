import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { categoryService } from '../../services/categoryService';
import { complaintService } from '../../services/complaintService';
import { Category } from '../../types/category';
import { Priority } from '../../types/complaint';
import { Input } from '../../components/common/Input';
import { Select } from '../../components/common/Select';
import { Button } from '../../components/common/Button';
import { ArrowLeft, Send, AlertCircle, Info } from 'lucide-react';

export const NewComplaintPage: React.FC = () => {
  const [categories, setCategories] = useState<Category[]>([]);
  const [categoryId, setCategoryId] = useState<string>('');
  const [priority, setPriority] = useState<Priority>('MEDIUM');
  const [title, setTitle] = useState<string>('');
  const [description, setDescription] = useState<string>('');
  const [isLoading, setIsLoading] = useState<boolean>(false);
  const [error, setError] = useState<string>('');
  const navigate = useNavigate();

  useEffect(() => {
    categoryService.getActiveCategories()
      .then((data) => {
        setCategories(data);
        if (data.length > 0) {
          setCategoryId(String(data[0].id));
        }
      })
      .catch((err) => {
        console.error('Failed to load categories', err);
        setError('Failed to load issue categories. Please refresh the page.');
      });
  }, []);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!categoryId) {
      setError('Please select an issue category.');
      return;
    }
    if (title.trim().length < 5) {
      setError('Title must be at least 5 characters long.');
      return;
    }
    if (description.trim().length < 10) {
      setError('Description must be at least 10 characters long.');
      return;
    }

    setIsLoading(true);
    setError('');
    try {
      const complaint = await complaintService.createComplaint({
        categoryId: Number(categoryId),
        title: title.trim(),
        description: description.trim(),
        priority,
      });
      navigate(`/customer/complaints/${complaint.id}`);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to submit complaint. Please check your input.');
    } finally {
      setIsLoading(false);
    }
  };

  const categoryOptions = categories.map((cat) => ({
    value: cat.id,
    label: `${cat.name} (${cat.defaultSlaHours}h standard SLA)`,
  }));

  const priorityOptions = [
    { value: 'LOW', label: 'LOW - General query or low impact (1.5x SLA)' },
    { value: 'MEDIUM', label: 'MEDIUM - Standard service request (1.0x SLA)' },
    { value: 'HIGH', label: 'HIGH - Major functionality impacted (0.5x SLA)' },
    { value: 'URGENT', label: 'URGENT - Critical blocker or system down (0.25x SLA)' },
  ];

  const selectedCategory = categories.find((c) => c.id === Number(categoryId));

  return (
    <div className="max-w-3xl mx-auto space-y-6">
      <button
        onClick={() => navigate(-1)}
        className="inline-flex items-center gap-1.5 text-sm text-slate-500 hover:text-slate-800 transition-colors"
      >
        <ArrowLeft className="w-4 h-4" /> Back to Dashboard
      </button>

      <div className="bg-white p-6 sm:p-8 rounded-2xl border border-slate-200 shadow-sm">
        <div className="border-b border-slate-100 pb-4 mb-6">
          <h1 className="text-xl font-bold text-slate-900 tracking-tight">Submit a Customer Complaint</h1>
          <p className="text-xs text-slate-500 mt-1">
            Provide details of the problem. Our support team will be assigned immediately.
          </p>
        </div>

        {error && (
          <div className="mb-6 flex items-center gap-2 p-3 bg-rose-50 border border-rose-200 text-rose-700 rounded-lg text-sm">
            <AlertCircle className="w-5 h-5 flex-shrink-0" />
            <span>{error}</span>
          </div>
        )}

        <form onSubmit={handleSubmit} className="space-y-5">
          <Select
            label="Complaint Category"
            options={categoryOptions}
            value={categoryId}
            onChange={(e) => setCategoryId(e.target.value)}
          />

          {selectedCategory?.description && (
            <div className="flex items-start gap-2 p-3 bg-slate-50 rounded-lg border border-slate-200 text-xs text-slate-600">
              <Info className="w-4 h-4 text-brand-600 flex-shrink-0 mt-0.5" />
              <span>{selectedCategory.description}</span>
            </div>
          )}

          <Select
            label="Severity & Priority"
            options={priorityOptions}
            value={priority}
            onChange={(e) => setPriority(e.target.value as Priority)}
          />

          <Input
            label="Complaint Title / Summary"
            required
            placeholder="e.g., Billing discrepancy on November statement"
            value={title}
            onChange={(e) => setTitle(e.target.value)}
          />

          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">
              Detailed Description <span className="text-rose-500">*</span>
            </label>
            <textarea
              rows={5}
              required
              className="w-full rounded-lg border border-slate-300 p-3 text-sm focus:border-brand-500 focus:ring-2 focus:ring-brand-200 focus:outline-none"
              placeholder="Describe what happened, error codes or invoice numbers, and expected outcome..."
              value={description}
              onChange={(e) => setDescription(e.target.value)}
            />
            <p className="mt-1 text-xs text-slate-400">Please provide clear context so our engineers can quickly diagnose the issue.</p>
          </div>

          <div className="flex justify-end gap-3 pt-4 border-t border-slate-100">
            <Button type="button" variant="outline" onClick={() => navigate(-1)}>
              Cancel
            </Button>
            <Button type="submit" variant="primary" isLoading={isLoading}>
              <Send className="w-4 h-4" />
              Submit Ticket
            </Button>
          </div>
        </form>
      </div>
    </div>
  );
};
