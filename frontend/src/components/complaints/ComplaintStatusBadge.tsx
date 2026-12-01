import React from 'react';
import { ComplaintStatus } from '../../types/complaint';
import { Badge } from '../common/Badge';

interface ComplaintStatusBadgeProps {
  status: ComplaintStatus;
  size?: 'sm' | 'md';
}

export const ComplaintStatusBadge: React.FC<ComplaintStatusBadgeProps> = ({ status, size = 'md' }) => {
  switch (status) {
    case 'SUBMITTED':
      return <Badge variant="blue" size={size}>Submitted</Badge>;
    case 'ASSIGNED':
      return <Badge variant="purple" size={size}>Assigned</Badge>;
    case 'IN_PROGRESS':
      return <Badge variant="amber" size={size}>In Progress</Badge>;
    case 'RESOLVED':
      return <Badge variant="green" size={size}>Resolved</Badge>;
    case 'CLOSED':
      return <Badge variant="gray" size={size}>Closed</Badge>;
    case 'REJECTED':
      return <Badge variant="red" size={size}>Rejected</Badge>;
    default:
      return <Badge variant="gray" size={size}>{status}</Badge>;
  }
};
