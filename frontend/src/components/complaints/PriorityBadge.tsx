import React from 'react';
import { Priority } from '../../types/complaint';
import { Badge } from '../common/Badge';

interface PriorityBadgeProps {
  priority: Priority;
  size?: 'sm' | 'md';
}

export const PriorityBadge: React.FC<PriorityBadgeProps> = ({ priority, size = 'md' }) => {
  switch (priority) {
    case 'LOW':
      return <Badge variant="gray" size={size}>Low</Badge>;
    case 'MEDIUM':
      return <Badge variant="blue" size={size}>Medium</Badge>;
    case 'HIGH':
      return <Badge variant="amber" size={size}>High</Badge>;
    case 'URGENT':
      return <Badge variant="red" size={size}>Urgent</Badge>;
    default:
      return <Badge variant="gray" size={size}>{priority}</Badge>;
  }
};
