export type Priority = 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT';

export type ComplaintStatus = 
  | 'SUBMITTED' 
  | 'ASSIGNED' 
  | 'IN_PROGRESS' 
  | 'RESOLVED' 
  | 'CLOSED' 
  | 'REJECTED';

export type ActivityType = 
  | 'TICKET_CREATED' 
  | 'STAFF_ASSIGNED' 
  | 'STAFF_REASSIGNED' 
  | 'STATUS_CHANGED' 
  | 'PRIORITY_CHANGED' 
  | 'NOTE_ADDED' 
  | 'RESOLVED' 
  | 'CLOSED' 
  | 'FEEDBACK_SUBMITTED';

export interface Feedback {
  id: number;
  complaintId: string;
  customerId: string;
  customerName: string;
  rating: number;
  comments?: string;
  createdAt: string;
}

export interface Complaint {
  id: string;
  ticketNumber: string;
  title: string;
  description: string;
  priority: Priority;
  status: ComplaintStatus;
  categoryId: number;
  categoryName: string;
  customerId: string;
  customerName: string;
  customerEmail?: string;
  assignedStaffId?: string;
  assignedStaffName?: string;
  slaDueAt: string;
  resolvedAt?: string;
  closedAt?: string;
  resolutionNotes?: string;
  overdue: boolean;
  slaStatus: 'MET_SLA' | 'RESOLVED_LATE' | 'PENDING_ON_TRACK' | 'PENDING_OVERDUE' | 'OTHER';
  feedback?: Feedback;
  createdAt: string;
  updatedAt: string;
}

export interface ComplaintActivity {
  id: number;
  complaintId: string;
  actorId: string;
  actorName: string;
  actorRole: string;
  activityType: ActivityType;
  oldValue?: string;
  newValue?: string;
  comment?: string;
  createdAt: string;
}

export interface CreateComplaintInput {
  categoryId: number;
  title: string;
  description: string;
  priority: Priority;
}

export interface UpdateStatusInput {
  status: ComplaintStatus;
  resolutionNotes?: string;
  comment?: string;
}
