import React from 'react';
import { CheckCircle2, AlertTriangle, AlertOctagon, HelpCircle, Activity, Sparkles } from 'lucide-react';
import { HealthCondition } from '../types';

interface StatusBadgeProps {
  status?: HealthCondition | string;
  size?: 'sm' | 'md' | 'lg';
  showIcon?: boolean;
}

export const StatusBadge: React.FC<StatusBadgeProps> = ({
  status = 'HEALTHY',
  size = 'md',
  showIcon = true,
}) => {
  const getBadgeConfig = () => {
    switch (status?.toUpperCase()) {
      case 'HEALTHY':
        return {
          label: 'Healthy Canopy',
          bg: 'bg-emerald-50 text-emerald-800 border-emerald-200/80',
          dot: 'bg-emerald-600',
          icon: CheckCircle2,
        };
      case 'STRESSED_DRY':
      case 'STRESSED':
      case 'DRY':
        return {
          label: 'Moisture Stressed',
          bg: 'bg-amber-50 text-amber-800 border-amber-200/80',
          dot: 'bg-amber-600',
          icon: AlertTriangle,
        };
      case 'POSSIBLY_DISEASED':
      case 'DISEASED':
        return {
          label: 'Suspected Disease',
          bg: 'bg-orange-50 text-orange-800 border-orange-200/80',
          dot: 'bg-orange-600',
          icon: AlertOctagon,
        };
      case 'CRITICAL':
        return {
          label: 'Critical Distress',
          bg: 'bg-rose-50 text-rose-800 border-rose-200/80 font-medium',
          dot: 'bg-rose-600 animate-pulse',
          icon: AlertOctagon,
        };
      case 'VERIFIED_RECOVERED':
      case 'RECOVERED':
        return {
          label: 'Verified Recovered',
          bg: 'bg-teal-50 text-teal-800 border-teal-200/80',
          dot: 'bg-teal-600',
          icon: Sparkles,
        };
      case 'UNDER_INTERVENTION':
      case 'IN_PROGRESS':
        return {
          label: 'Under Intervention',
          bg: 'bg-blue-50 text-blue-800 border-blue-200/80',
          dot: 'bg-blue-600 animate-pulse',
          icon: Activity,
        };
      default:
        return {
          label: status || 'Pending Triage',
          bg: 'bg-stone-100 text-stone-700 border-stone-200',
          dot: 'bg-stone-400',
          icon: HelpCircle,
        };
    }
  };

  const config = getBadgeConfig();
  const Icon = config.icon;

  const sizeClasses = {
    sm: 'px-2 py-0.5 text-[11px] gap-1',
    md: 'px-2.5 py-1 text-xs gap-1.5',
    lg: 'px-3 py-1.5 text-sm gap-2',
  };

  return (
    <span
      className={`inline-flex items-center rounded-full border transition-colors select-none ${config.bg} ${sizeClasses[size]}`}
    >
      {showIcon ? (
        <Icon className={size === 'lg' ? 'w-4 h-4' : 'w-3.5 h-3.5'} />
      ) : (
        <span className={`w-1.5 h-1.5 rounded-full ${config.dot}`} />
      )}
      <span className="font-medium">{config.label}</span>
    </span>
  );
};
