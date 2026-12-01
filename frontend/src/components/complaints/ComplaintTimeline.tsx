import React from 'react';
import { ComplaintActivity } from '../../types/complaint';
import { 
  PlusCircle, 
  UserCheck, 
  Clock, 
  CheckCircle, 
  AlertTriangle, 
  MessageSquare, 
  Star 
} from 'lucide-react';

interface ComplaintTimelineProps {
  activities: ComplaintActivity[];
}

export const ComplaintTimeline: React.FC<ComplaintTimelineProps> = ({ activities }) => {
  if (!activities || activities.length === 0) {
    return <p className="text-sm text-slate-500 italic">No timeline events recorded yet.</p>;
  }

  const getEventIcon = (type: string) => {
    switch (type) {
      case 'TICKET_CREATED':
        return <PlusCircle className="w-4 h-4 text-brand-600" />;
      case 'STAFF_ASSIGNED':
      case 'STAFF_REASSIGNED':
        return <UserCheck className="w-4 h-4 text-purple-600" />;
      case 'STATUS_CHANGED':
        return <Clock className="w-4 h-4 text-amber-600" />;
      case 'RESOLVED':
      case 'CLOSED':
        return <CheckCircle className="w-4 h-4 text-emerald-600" />;
      case 'PRIORITY_CHANGED':
        return <AlertTriangle className="w-4 h-4 text-rose-600" />;
      case 'FEEDBACK_SUBMITTED':
        return <Star className="w-4 h-4 text-amber-500" />;
      default:
        return <MessageSquare className="w-4 h-4 text-slate-500" />;
    }
  };

  const formatActivityText = (act: ComplaintActivity) => {
    switch (act.activityType) {
      case 'TICKET_CREATED':
        return `Ticket created by ${act.actorName}`;
      case 'STAFF_ASSIGNED':
        return `Assigned to ${act.newValue} by ${act.actorName}`;
      case 'STAFF_REASSIGNED':
        return `Reassigned from ${act.oldValue} to ${act.newValue} by ${act.actorName}`;
      case 'STATUS_CHANGED':
        return `Status changed from ${act.oldValue} to ${act.newValue}`;
      case 'RESOLVED':
        return `Ticket marked as RESOLVED by ${act.actorName}`;
      case 'CLOSED':
        return `Ticket closed`;
      case 'PRIORITY_CHANGED':
        return `Priority changed from ${act.oldValue} to ${act.newValue}`;
      case 'FEEDBACK_SUBMITTED':
        return `Customer submitted feedback: ${act.newValue}`;
      default:
        return act.comment || 'Activity logged';
    }
  };

  return (
    <div className="flow-root">
      <ul className="-mb-8">
        {activities.map((activity, idx) => {
          const isLast = idx === activities.length - 1;
          return (
            <li key={activity.id}>
              <div className="relative pb-8">
                {!isLast && (
                  <span
                    className="absolute top-4 left-4 -ml-px h-full w-0.5 bg-slate-200"
                    aria-hidden="true"
                  />
                )}
                <div className="relative flex space-x-3">
                  <div>
                    <span className="h-8 w-8 rounded-full bg-slate-100 border border-slate-200 flex items-center justify-center ring-4 ring-white">
                      {getEventIcon(activity.activityType)}
                    </span>
                  </div>
                  <div className="flex min-w-0 flex-1 justify-between space-x-4 pt-1.5">
                    <div>
                      <p className="text-sm font-medium text-slate-900">
                        {formatActivityText(activity)}
                      </p>
                      {activity.comment && (
                        <p className="mt-1 text-xs text-slate-600 bg-slate-50 p-2 rounded-md border border-slate-100">
                          {activity.comment}
                        </p>
                      )}
                    </div>
                    <div className="whitespace-nowrap text-right text-xs text-slate-400">
                      {new Date(activity.createdAt).toLocaleString(undefined, {
                        month: 'short',
                        day: 'numeric',
                        hour: '2-digit',
                        minute: '2-digit',
                      })}
                    </div>
                  </div>
                </div>
              </div>
            </li>
          );
        })}
      </ul>
    </div>
  );
};
