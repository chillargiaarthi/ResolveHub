import React, { useState, useEffect } from 'react';
import { analyticsService } from '../../services/analyticsService';
import { StaffPerformance } from '../../types/analytics';
import { Button } from '../../components/common/Button';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  BarChart3,
  RefreshCw,
  CheckCircle,
  Star,
  AlertTriangle,
  Download
} from 'lucide-react';

export const ReportsAnalyticsPage: React.FC = () => {
  const [performance, setPerformance] = useState<StaffPerformance[]>([]);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [isScanning, setIsScanning] = useState<boolean>(false);
  const [scanMessage, setScanMessage] = useState<string>('');
  const [isDownloading, setIsDownloading] = useState<boolean>(false);

  const loadData = async () => {
    setIsLoading(true);
    try {
      const data = await analyticsService.getStaffPerformance();
      setPerformance(data);
    } catch (err) {
      console.error('Failed to load staff performance', err);
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleScanSla = async () => {
    setIsScanning(true);
    setScanMessage('');
    try {
      await analyticsService.triggerSlaScan();
      setScanMessage('SLA breach scan completed! Deduplicated breach alerts dispatched to assigned staff and administrators.');
      loadData();
    } catch (err) {
      console.error('Failed to trigger scan', err);
    } finally {
      setIsScanning(false);
    }
  };

  const handleDownloadReport = async () => {
    setIsDownloading(true);
    try {
      // First attempt direct static asset download
      const link = document.createElement('a');
      link.href = '/powerbi/ResolveHub_PowerBI_Dashboard.pbix';
      link.download = 'ResolveHub_PowerBI_Dashboard.pbix';
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
    } catch (err) {
      console.warn('Direct static download failed, falling back to backend stream', err);
      try {
        const blob = await analyticsService.downloadReport();
        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = 'ResolveHub_PowerBI_Dashboard.pbix';
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        window.URL.revokeObjectURL(url);
      } catch (fallbackErr) {
        console.error('Report download failed', fallbackErr);
        alert('Could not download Power BI file automatically. The file is located at powerbi/ResolveHub_PowerBI_Dashboard.pbix in the repository.');
      }
    } finally {
      setIsDownloading(false);
    }
  };

  return (
    <div className="space-y-6 pb-12">
      {/* 1. Page Heading and Run SLA Breach Audit Button */}
      <div className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-900 tracking-tight">Reports & Business Intelligence</h1>
          <p className="text-sm text-slate-500 mt-1">
            Operational throughput, SLA compliance audits, and downloadable Power BI management reporting.
          </p>
        </div>
        <div className="flex items-center gap-3">
          <Button variant="outline" size="sm" onClick={handleScanSla} isLoading={isScanning}>
            <RefreshCw className="w-4 h-4 mr-2" /> Run SLA Breach Audit
          </Button>
        </div>
      </div>

      {scanMessage && (
        <div className="p-4 bg-emerald-50 border border-emerald-200 text-emerald-800 rounded-2xl text-xs font-medium flex items-center gap-3 shadow-sm">
          <CheckCircle className="w-5 h-5 text-emerald-600 flex-shrink-0" />
          <span>{scanMessage}</span>
        </div>
      )}

      {/* 2. Simple Power BI Analytics Report Download Section */}
      <div className="bg-white rounded-2xl border border-slate-200 shadow-sm p-6 sm:p-7">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-6">
          <div className="flex items-start gap-4">
            <div className="p-3.5 rounded-2xl bg-amber-50 text-amber-700 border border-amber-200 flex-shrink-0">
              <BarChart3 className="w-7 h-7" />
            </div>
            <div>
              <h2 className="text-lg font-bold text-slate-900 tracking-tight">Power BI Analytics Report</h2>
              <p className="text-sm text-slate-600 mt-1 max-w-2xl leading-relaxed">
                Explore ResolveHub's complaint trends, staff performance, resolution metrics, and SLA compliance through our Power BI Desktop report.
              </p>
            </div>
          </div>
          <div className="flex-shrink-0">
            <Button
              variant="primary"
              onClick={handleDownloadReport}
              isLoading={isDownloading}
              className="w-full sm:w-auto shadow-md"
            >
              <Download className="w-4 h-4 mr-2" /> Download Power BI Report (.pbix)
            </Button>
          </div>
        </div>
      </div>

      {/* 3. Support Staff Performance Table */}
      <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden">
        <div className="px-6 py-5 border-b border-slate-100 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-2">
          <div>
            <h2 className="text-base font-bold text-slate-900">Support Staff Performance</h2>
            <p className="text-xs text-slate-500">Live operational throughput, resolution duration, and customer ratings</p>
          </div>
          <span className="text-xs font-semibold text-emerald-800 bg-emerald-50 px-3 py-1 rounded-full border border-emerald-200 self-start sm:self-auto">
            Live Database Data
          </span>
        </div>

        {isLoading ? (
          <LoadingSpinner size="lg" className="py-16" />
        ) : performance.length === 0 ? (
          <div className="text-center py-12 px-4 text-slate-400 text-xs">
            No support staff members found.
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm text-slate-600">
              <thead className="bg-slate-50 text-xs font-semibold uppercase text-slate-500 border-b border-slate-200">
                <tr>
                  <th className="px-6 py-3">Support Staff</th>
                  <th className="px-6 py-3">Total Assigned</th>
                  <th className="px-6 py-3">Resolved</th>
                  <th className="px-6 py-3">On-Time vs Late</th>
                  <th className="px-6 py-3">Current Overdue</th>
                  <th className="px-6 py-3">Avg Resolution</th>
                  <th className="px-6 py-3">SLA Compliance</th>
                  <th className="px-6 py-3 text-right">Rating</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {performance.map((staff) => (
                  <tr key={staff.staffId} className="hover:bg-slate-50/80 transition-colors">
                    <td className="px-6 py-4 font-semibold text-slate-900">
                      {staff.staffName}
                      <span className="block text-xs font-normal text-slate-400">{staff.email}</span>
                    </td>
                    <td className="px-6 py-4 font-bold text-slate-800">{staff.totalAssigned}</td>
                    <td className="px-6 py-4 text-emerald-600 font-bold">{staff.totalResolved}</td>
                    <td className="px-6 py-4 text-xs">
                      <span className="text-emerald-700 font-semibold">{staff.onTimeResolutions} on-time</span>
                      <span className="text-slate-400"> / </span>
                      <span className="text-rose-600 font-semibold">{staff.lateResolutions} late</span>
                    </td>
                    <td className="px-6 py-4 text-xs">
                      {staff.currentOverdueTickets > 0 ? (
                        <span className="text-rose-600 font-bold flex items-center gap-1">
                          <AlertTriangle className="w-3.5 h-3.5" /> {staff.currentOverdueTickets} overdue
                        </span>
                      ) : (
                        <span className="text-slate-400">0</span>
                      )}
                    </td>
                    <td className="px-6 py-4 text-xs font-medium text-slate-700">
                      {staff.avgResolutionHours} hrs
                    </td>
                    <td className="px-6 py-4">
                      <div className="flex items-center gap-2">
                        <span className="text-xs font-bold text-slate-800">{staff.slaComplianceRate}%</span>
                        <div className="w-16 bg-slate-100 rounded-full h-1.5 overflow-hidden">
                          <div
                            className={`h-1.5 rounded-full ${
                              staff.slaComplianceRate >= 90
                                ? 'bg-emerald-500'
                                : staff.slaComplianceRate >= 70
                                ? 'bg-amber-500'
                                : 'bg-rose-500'
                            }`}
                            style={{ width: `${Math.min(100, staff.slaComplianceRate)}%` }}
                          />
                        </div>
                      </div>
                    </td>
                    <td className="px-6 py-4 text-right">
                      {staff.avgRating > 0 ? (
                        <span className="inline-flex items-center gap-1 text-xs font-bold text-amber-600 bg-amber-50 px-2.5 py-1 rounded-md border border-amber-200">
                          <Star className="w-3.5 h-3.5 fill-amber-400 text-amber-400" />
                          {staff.avgRating} / 5
                        </span>
                      ) : (
                        <span className="text-xs text-slate-400 italic">No ratings</span>
                      )}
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
