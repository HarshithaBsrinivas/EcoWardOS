import React from 'react';
import { Camera, Map, Sparkles, Sliders, Database } from 'lucide-react';
import { Button } from '../components/ui/Button';

interface LandingPageProps {
  onNavigateToScan: () => void;
  onNavigateToMap: () => void;
  onNavigateToAuthority: () => void;
}

export const LandingPage: React.FC<LandingPageProps> = ({
  onNavigateToScan,
  onNavigateToMap,
  onNavigateToAuthority,
}) => {
  return (
    <div className="flex-1 flex flex-col w-full">
      
      {/* Editorial Storytelling Hero */}
      <section className="relative pt-12 pb-20 lg:pt-24 lg:pb-32 border-b border-stone-200/80 bg-gradient-to-b from-[#f5f8f5] via-[#fafaf7] to-[#fafaf7] overflow-hidden">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 relative">
          
          <div className="max-w-3xl mx-auto text-center space-y-6">
            <div className="inline-flex items-center gap-2 px-3.5 py-1.5 rounded-full bg-forest-50 border border-forest-200/90 text-forest-800 text-xs font-semibold shadow-sm">
              <span className="w-2 h-2 rounded-full bg-emerald-600 animate-ping" />
              <span>Open-Source Civic Intelligence & Municipal Stewardship</span>
            </div>

            <h1 className="text-4xl sm:text-5xl lg:text-6xl font-display font-bold text-stone-900 tracking-tight leading-[1.12]">
              Protect Every Tree. <br />
              <span className="text-forest-800 italic">Build a Smarter Ward.</span>
            </h1>

            <p className="text-base sm:text-lg text-stone-600 leading-relaxed max-w-2xl mx-auto font-normal">
              EcoWardOS combines botanical computer vision, PostGIS spatial computing, and explainable decision support to help citizens and municipal teams detect distress and restore urban greenery.
            </p>

            <div className="flex flex-col sm:flex-row items-center justify-center gap-3 pt-4">
              <Button
                variant="primary"
                size="lg"
                onClick={onNavigateToScan}
                leftIcon={<Camera className="w-4 h-4" />}
                className="w-full sm:w-auto shadow-md"
              >
                SCAN A TREE
              </Button>
              <Button
                variant="outline"
                size="lg"
                onClick={onNavigateToMap}
                leftIcon={<Map className="w-4 h-4 text-forest-700" />}
                className="w-full sm:w-auto"
              >
                EXPLORE TREE MAP
              </Button>
              <Button
                variant="ghost"
                size="lg"
                onClick={onNavigateToAuthority}
                className="w-full sm:w-auto text-stone-700"
              >
                Operations Queue
              </Button>
            </div>
          </div>

          {/* Narrative Closed Loop: The Problem -> Observe -> Intervene -> Verify */}
          <div className="mt-16 p-6 sm:p-8 rounded-3xl bg-white border border-stone-200/90 shadow-sm">
            <div className="text-center max-w-xl mx-auto mb-8">
              <span className="text-xs font-bold uppercase tracking-wider text-forest-800">Operational Continuity</span>
              <h3 className="text-lg font-bold text-stone-900 font-display mt-1">
                The Closed-Loop Civic Product Cycle
              </h3>
            </div>

            <div className="grid grid-cols-2 sm:grid-cols-4 lg:grid-cols-7 gap-3 text-center text-xs">
              {[
                { step: '01', title: 'OBSERVE', desc: 'Citizen field photo' },
                { step: '02', title: 'UNDERSTAND', desc: 'Multi-spectral AI triage' },
                { step: '03', title: 'PRIORITIZE', desc: 'Explainable 0-100 score' },
                { step: '04', title: 'INDEX', desc: 'PostGIS spatial join' },
                { step: '05', title: 'INTERVENE', desc: 'Ward arborist action' },
                { step: '06', title: 'VERIFY', desc: 'Recovery audit scan' },
                { step: '07', title: 'RESTORE', desc: 'Canopy renewed' },
              ].map((item, idx) => (
                <div key={idx} className="p-3 rounded-2xl bg-stone-50 border border-stone-200/70 flex flex-col justify-between">
                  <span className="text-[10px] font-mono font-bold text-forest-700">{item.step}</span>
                  <span className="font-bold text-stone-900 my-1 font-display">{item.title}</span>
                  <span className="text-[10px] text-stone-500 leading-tight">{item.desc}</span>
                </div>
              ))}
            </div>
          </div>

        </div>
      </section>

      {/* Highlights Section */}
      <section className="py-16 sm:py-20 bg-stone-50/50 border-b border-stone-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 space-y-12">
          
          <div className="text-center max-w-2xl mx-auto">
            <h2 className="text-xs font-bold text-forest-800 uppercase tracking-widest">Engineering Depth</h2>
            <p className="text-2xl sm:text-3xl font-display font-bold text-stone-900 mt-2">
              Transforming Civic Observations into Municipal Precision
            </p>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
            <div className="bg-white p-7 rounded-3xl border border-stone-200 shadow-sm space-y-4">
              <div className="w-12 h-12 rounded-2xl bg-forest-50 text-forest-800 flex items-center justify-center font-bold">
                <Sparkles className="w-6 h-6 text-emerald-700" />
              </div>
              <h3 className="text-base font-bold text-stone-900 font-display">FastAPI Botanical Inference</h3>
              <p className="text-xs text-stone-600 leading-relaxed">
                PyTorch-driven deep learning models evaluate foliage chlorosis, canopy deficit, and structural canker with confidence calibration.
              </p>
            </div>

            <div className="bg-white p-7 rounded-3xl border border-stone-200 shadow-sm space-y-4">
              <div className="w-12 h-12 rounded-2xl bg-forest-50 text-forest-800 flex items-center justify-center font-bold">
                <Sliders className="w-6 h-6 text-emerald-700" />
              </div>
              <h3 className="text-base font-bold text-stone-900 font-display">Explainable Priority Engine</h3>
              <p className="text-xs text-stone-600 leading-relaxed">
                Deterministic 0–100 triage scoring factoring clinical severity (+40), public safety exposure (+20), and report density (+15).
              </p>
            </div>

            <div className="bg-white p-7 rounded-3xl border border-stone-200 shadow-sm space-y-4">
              <div className="w-12 h-12 rounded-2xl bg-forest-50 text-forest-800 flex items-center justify-center font-bold">
                <Database className="w-6 h-6 text-emerald-700" />
              </div>
              <h3 className="text-base font-bold text-stone-900 font-display">PostGIS Spatial Computing</h3>
              <p className="text-xs text-stone-600 leading-relaxed">
                Spatial indexing binds tree coordinates directly to municipal administrative ward boundaries for localized team dispatch.
              </p>
            </div>
          </div>

        </div>
      </section>

    </div>
  );
};
