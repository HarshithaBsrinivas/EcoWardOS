import React from 'react';

interface EvidenceMeterProps {
  label: string;
  value: number;
  severity?: 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL' | 'NORMAL';
  description?: string;
}

export const EvidenceMeter: React.FC<EvidenceMeterProps> = ({
  label,
  value,
  severity = 'MEDIUM',
  description,
}) => {
  const normalized = value <= 1.0 ? Math.round(value * 100) : Math.min(100, Math.round(value));
  
  const getBarColor = () => {
    if (severity === 'CRITICAL' || normalized >= 80) return 'bg-rose-500';
    if (severity === 'HIGH' || normalized >= 60) return 'bg-orange-500';
    if (severity === 'MEDIUM' || normalized >= 40) return 'bg-amber-500';
    return 'bg-emerald-600';
  };

  return (
    <div className="space-y-1.5">
      <div className="flex items-center justify-between text-xs">
        <span className="font-medium text-stone-700">{label}</span>
        <span className="font-mono font-semibold text-stone-900">{normalized}%</span>
      </div>
      <div className="w-full bg-stone-100 rounded-full h-2 overflow-hidden border border-stone-200/60">
        <div
          className={`h-full rounded-full transition-all duration-700 ease-out ${getBarColor()}`}
          style={{ width: `${normalized}%` }}
        />
      </div>
      {description && (
        <p className="text-[11px] text-stone-500 leading-tight">{description}</p>
      )}
    </div>
  );
};
