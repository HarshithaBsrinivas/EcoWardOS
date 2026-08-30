import React, { useState } from 'react';
import { Sparkles, CheckCircle2 } from 'lucide-react';

export const RecoveryPage: React.FC = () => {
  const [sliderPos, setSliderPos] = useState<number>(50);

  return (
    <div className="flex-1 max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 sm:py-12 w-full space-y-8">
      
      {/* Header */}
      <div className="max-w-2xl">
        <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-teal-50 border border-teal-200/80 text-teal-800 text-xs font-semibold mb-3">
          <Sparkles className="w-3.5 h-3.5 text-teal-600" />
          <span>Closed-Loop Restoration • Verified Botanical Outcomes</span>
        </div>
        <h1 className="text-2xl sm:text-3xl lg:text-4xl font-display font-bold text-stone-900 tracking-tight">
          Recovery Story & Verification
        </h1>
        <p className="text-sm text-stone-600 mt-2 leading-relaxed">
          Municipal intervention doesn't end when work is completed. EcoWardOS verifies post-treatment canopy regrowth and structural recovery with follow-up computer vision audits.
        </p>
      </div>

      {/* Interactive Before & After Showcase */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-8 items-center bg-white p-6 sm:p-8 rounded-3xl border border-stone-200 shadow-sm">
        
        {/* Left: Interactive Visual Comparison (7 Cols) */}
        <div className="lg:col-span-7 space-y-4">
          <div className="relative rounded-2xl overflow-hidden aspect-[4/3] border border-stone-200 select-none shadow-md">
            <img
              src="https://images.unsplash.com/photo-1448375240586-882707db888b?auto=format&fit=crop&w=1000&q=80"
              alt="Recovered Canopy"
              className="absolute inset-0 w-full h-full object-cover"
            />
            <div className="absolute top-4 right-4 z-10 bg-emerald-900/80 backdrop-blur-sm text-white text-xs font-bold px-3 py-1 rounded-lg border border-emerald-400/30">
              AFTER: 90 Days Post-Intervention (Healthy)
            </div>

            <div
              className="absolute inset-0 overflow-hidden border-r-2 border-white shadow-2xl"
              style={{ width: `${sliderPos}%` }}
            >
              <img
                src="https://images.unsplash.com/photo-1542601906990-b4d3fb778b09?auto=format&fit=crop&w=1000&q=80"
                alt="Critical Distress Before Intervention"
                className="absolute inset-0 w-full h-full object-cover max-w-none"
                style={{ width: '100%' }}
              />
              <div className="absolute top-4 left-4 bg-rose-900/80 backdrop-blur-sm text-white text-xs font-bold px-3 py-1 rounded-lg border border-rose-400/30">
                BEFORE: Critical Defoliation & Canker
              </div>
            </div>

            <input
              type="range"
              min="0"
              max="100"
              value={sliderPos}
              onChange={(e) => setSliderPos(Number(e.target.value))}
              className="absolute inset-0 opacity-0 cursor-ew-resize w-full h-full z-20"
            />
          </div>

          <div className="flex justify-between items-center text-xs text-stone-500 px-1 font-mono">
            <span>← Drag slider to compare clinical progression →</span>
            <span>Tree EW-1042</span>
          </div>
        </div>

        {/* Right: Verified Audit Findings (5 Cols) */}
        <div className="lg:col-span-5 space-y-5">
          <div className="space-y-1">
            <span className="text-xs font-mono font-bold text-forest-800 bg-forest-50 px-2 py-0.5 rounded border border-forest-200">
              CASE VERIFIED #REC-8842
            </span>
            <h3 className="text-lg font-bold text-stone-900 font-display mt-2">
              Rain Tree Canopy Regeneration
            </h3>
            <p className="text-xs text-stone-600 leading-relaxed">
              Arborist treatment applied on May 15. Follow-up diagnostic scan on August 28 confirmed 45% new vegetative shoot emergence and fungal lesion encapsulation.
            </p>
          </div>

          <div className="p-4 rounded-2xl bg-stone-50 border border-stone-200/80 space-y-3 text-xs">
            <div className="flex justify-between items-center">
              <span className="text-stone-600">Canopy Chlorophyll Regrowth</span>
              <span className="font-mono font-bold text-emerald-700">+48%</span>
            </div>
            <div className="flex justify-between items-center">
              <span className="text-stone-600">Basal Canker Active Area</span>
              <span className="font-mono font-bold text-emerald-700">-82%</span>
            </div>
            <div className="flex justify-between items-center">
              <span className="text-stone-600">Triage Priority Score</span>
              <span className="font-mono font-bold text-emerald-700">92 → 14 (Resolved)</span>
            </div>
          </div>

          <div className="p-4 rounded-2xl bg-teal-50/70 border border-teal-200 text-xs flex items-center gap-2.5 text-teal-950 font-medium">
            <CheckCircle2 className="w-5 h-5 text-teal-700 shrink-0" />
            <span>Closed-loop municipal verification complete. Case successfully archived.</span>
          </div>
        </div>

      </div>

    </div>
  );
};
