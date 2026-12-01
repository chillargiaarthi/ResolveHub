export type NotificationType = 'ASSIGNMENT' | 'STATUS_CHANGE' | 'RESOLUTION' | 'SLA_BREACH' | 'FEEDBACK';

export interface NotificationItem {
  id: number;
  complaintId?: string;
  title: string;
  message: string;
  type: NotificationType;
  isRead: boolean;
  createdAt: string;
}
