import React from 'react';
import { PriorityLevel } from '../../types';
import { Info } from 'lucide-react';

interface PriorityScoreProps {
  score: number;
  level?: PriorityLevel;
  size?: 'sm' | 'md' | 'lg';
  onExplainClick?: () => void;
}

export const PriorityScore: React.FC<PriorityScoreProps> = ({
  score,
  level,
  size = 'md',
  onExplainClick,
}) => {
  const calculatedLevel = level || (score >= 80 ? 'CRITICAL' : score >= 60 ? 'HIGH' : score >= 40 ? 'MODERATE' : 'NORMAL');

  const getColorConfig = () => {
    switch (calculatedLevel) {
      case 'CRITICAL':
        return {
          bg: 'bg-rose-50 text-rose-800 border-rose-200',
          badge: 'bg-rose-600 text-white',
          ring: 'text-rose-600',
        };
      case 'HIGH':
        return {
          bg: 'bg-orange-50 text-orange-800 border-orange-200',
          badge: 'bg-orange-600 text-white',
          ring: 'text-orange-600',
        };
      case 'MODERATE':
        return {
          bg: 'bg-amber-50 text-amber-800 border-amber-200',
          badge: 'bg-amber-600 text-white',
          ring: 'text-amber-600',
        };
      default:
        return {
          bg: 'bg-emerald-50 text-emerald-800 border-emerald-200',
          badge: 'bg-emerald-600 text-white',
          ring: 'text-emerald-600',
        };
    }
  };

  const config = getColorConfig();

  if (size === 'sm') {
    return (
      <div className={`inline-flex items-center gap-1.5 px-2 py-0.5 rounded-lg border text-xs font-mono font-bold ${config.bg}`}>
        <span>P-{score}</span>
        <span className="text-[10px] font-sans font-medium uppercase opacity-80">({calculatedLevel.toLowerCase()})</span>
      </div>
    );
  }

  return (
    <div className={`p-4 rounded-2xl border flex items-center justify-between ${config.bg}`}>
      <div className="flex items-center gap-3">
        <div className="w-12 h-12 rounded-xl bg-white/90 shadow-sm border border-black/5 flex flex-col items-center justify-center font-mono">
          <span className="text-xs text-stone-400 font-sans uppercase font-medium">Score</span>
          <span className="text-lg font-bold text-stone-900 leading-none">{score}</span>
        </div>
        <div>
          <div className="flex items-center gap-2">
            <span className={`text-[11px] font-bold uppercase tracking-wider px-2 py-0.5 rounded-md ${config.badge}`}>
              {calculatedLevel} PRIORITY
            </span>
          </div>
          <p className="text-xs text-stone-600 mt-1 font-medium">
            {score >= 80 ? 'Immediate municipal dispatch required' : score >= 60 ? 'Scheduled inspection within 72h' : score >= 40 ? 'Routine ward maintenance' : 'Standard seasonal monitoring'}
          </p>
        </div>
      </div>

      {onExplainClick && (
        <button
          onClick={onExplainClick}
          className="text-xs font-medium underline underline-offset-2 flex items-center gap-1 hover:opacity-80 transition-opacity"
        >
          <Info className="w-3.5 h-3.5" />
          <span>Why this priority?</span>
        </button>
      )}
    </div>
  );
};
