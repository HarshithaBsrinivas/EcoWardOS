import React from 'react';
import { X, ShieldCheck, HelpCircle } from 'lucide-react';
import { Button } from './Button';

interface Factor {
  label: string;
  points: number;
  category: string;
  reason: string;
}

interface PriorityBreakdownModalProps {
  isOpen: boolean;
  onClose: () => void;
  treeCode?: string;
  totalScore: number;
  factors?: Factor[];
  humanExplanation?: string;
}

export const PriorityBreakdownModal: React.FC<PriorityBreakdownModalProps> = ({
  isOpen,
  onClose,
  treeCode = 'EW-1042',
  totalScore = 88,
  factors = [
    { label: 'Health Severity (Critical/Diseased)', points: 40, category: 'AI Diagnostics', reason: 'Active defoliation and severe crown dieback detected in multi-angle inference.' },
    { label: 'Public Pathway & Pedestrian Proximity', points: 20, category: 'Civic Risk', reason: 'Spatial intersection located within 3 meters of active primary sidewalk.' },
    { label: 'Citizen Incident Density', points: 15, category: 'Community Input', reason: '3 independent verified citizen reports submitted within the last 14 days.' },
    { label: 'Inspection Recency Deficit', points: 10, category: 'Operational SLA', reason: 'Ward SLA exceeded: 62 days elapsed since last certified arborist audit.' },
    { label: 'Urban Canopy Ecological Value', points: 3, category: 'Biodiversity', reason: 'Mature native species with canopy diameter > 8 meters.' },
  ],
  humanExplanation = 'Immediate municipal inspection is recommended because the tree exhibits severe crown dieback and is adjacent to a heavily trafficked pedestrian walkway with repeated citizen observations.',
}) => {
  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-stone-900/60 backdrop-blur-sm animate-fadeIn">
      <div className="bg-white rounded-3xl max-w-xl w-full p-6 sm:p-8 shadow-2xl border border-stone-200 max-h-[90vh] overflow-y-auto">
        <div className="flex items-center justify-between pb-4 border-b border-stone-100">
          <div>
            <div className="flex items-center gap-2">
              <span className="text-xs font-mono font-bold text-forest-700 bg-forest-50 px-2 py-0.5 rounded-md border border-forest-200">
                {treeCode}
              </span>
              <h3 className="text-lg font-bold text-stone-900">Explainable Priority Breakdown</h3>
            </div>
            <p className="text-xs text-stone-500 mt-0.5">Auditable multi-factor triage formulation</p>
          </div>
          <button
            onClick={onClose}
            className="w-8 h-8 rounded-full bg-stone-100 hover:bg-stone-200 text-stone-600 flex items-center justify-center transition-colors"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        {/* Score Header */}
        <div className="mt-6 p-4 rounded-2xl bg-forest-50/60 border border-forest-200/70 flex items-center justify-between">
          <div>
            <span className="text-xs font-bold uppercase tracking-wider text-forest-800">Total Calculated Triage Score</span>
            <p className="text-xs text-stone-600 mt-0.5">Scale: 0 (Normal) to 100 (Immediate Emergency)</p>
          </div>
          <div className="text-right">
            <span className="font-mono text-3xl font-extrabold text-forest-900">{totalScore}</span>
            <span className="text-xs text-stone-500 font-mono"> / 100</span>
          </div>
        </div>

        {/* Factor Breakdown List */}
        <div className="mt-6 space-y-3">
          <h4 className="text-xs font-bold text-stone-700 uppercase tracking-wider">Factor Contributions</h4>
          {factors.map((f, idx) => (
            <div key={idx} className="p-3.5 rounded-xl bg-stone-50 border border-stone-200/80 space-y-1">
              <div className="flex items-center justify-between">
                <span className="text-xs font-semibold text-stone-900">{f.label}</span>
                <span className="font-mono font-bold text-emerald-700 bg-emerald-50 px-2 py-0.5 rounded border border-emerald-200 text-xs">
                  +{f.points} pts
                </span>
              </div>
              <p className="text-[11px] text-stone-500">{f.reason}</p>
            </div>
          ))}
        </div>

        {/* Human Language Synthesis */}
        <div className="mt-6 p-4 rounded-2xl bg-amber-50/70 border border-amber-200 text-xs space-y-2">
          <div className="flex items-center gap-1.5 text-amber-900 font-bold">
            <HelpCircle className="w-4 h-4" />
            <span>Why this matters for ward triage</span>
          </div>
          <p className="text-amber-950 leading-relaxed">
            "{humanExplanation}"
          </p>
        </div>

        {/* Trust & AI Transparency Footer */}
        <div className="mt-6 pt-4 border-t border-stone-100 flex items-center justify-between text-xs text-stone-500">
          <div className="flex items-center gap-1.5">
            <ShieldCheck className="w-4 h-4 text-forest-700" />
            <span>Deterministic formula • No black-box prioritization</span>
          </div>
          <Button variant="primary" size="sm" onClick={onClose}>
            Done
          </Button>
        </div>
      </div>
    </div>
  );
};
