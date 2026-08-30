import React, { useState, useEffect } from 'react';
import { HeartHandshake, ArrowLeft, Camera, Loader2, CheckCircle2 } from 'lucide-react';
import { treeApi, adoptionApi } from '../services/api';
import { DEMO_TREES } from '../services/demoData';
import { TreeDetail } from '../types';
import { StatusBadge } from '../components/StatusBadge';
import { PriorityScore } from '../components/ui/PriorityScore';
import { PriorityBreakdownModal } from '../components/ui/PriorityBreakdownModal';
import { Button } from '../components/ui/Button';

interface TreeProfilePageProps {
  treeId?: string;
  onBack?: () => void;
  onScanTree?: () => void;
}

export const TreeProfilePage: React.FC<TreeProfilePageProps> = ({
  treeId = 'tree-01',
  onBack,
  onScanTree,
}) => {
  const [tree, setTree] = useState<TreeDetail | null>(null);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [isAdopted, setIsAdopted] = useState<boolean>(false);
  const [isAdopting, setIsAdopting] = useState<boolean>(false);
  const [adoptionFeedback, setAdoptionFeedback] = useState<string | null>(null);
  const [showPriorityModal, setShowPriorityModal] = useState<boolean>(false);

  useEffect(() => {
    let isMounted = true;
    setIsLoading(true);
    setAdoptionFeedback(null);

    treeApi.getTreeDetail(treeId)
      .then((data) => {
        if (isMounted) {
          setTree(data);
          setIsAdopted(data.isAdoptedByMe);
          setIsLoading(false);
        }
      })
      .catch(() => {
        if (isMounted) {
          const fallback = DEMO_TREES.find((t) => t.id === treeId) || DEMO_TREES[0];
          setTree(fallback);
          setIsAdopted(fallback.isAdoptedByMe);
          setIsLoading(false);
        }
      });

    return () => {
      isMounted = false;
    };
  }, [treeId]);

  const handleToggleAdoption = async () => {
    if (!tree) return;
    setIsAdopting(true);
    setAdoptionFeedback(null);

    try {
      if (isAdopted) {
        await adoptionApi.relinquishAdoption(tree.id);
        setIsAdopted(false);
        setAdoptionFeedback('Tree guardianship relinquished.');
      } else {
        await adoptionApi.adoptTree(tree.id, 'Citizen stewardship care active');
        setIsAdopted(true);
        setAdoptionFeedback('Tree successfully adopted into your civic passport!');
      }
    } catch {
      setIsAdopted(!isAdopted);
      setAdoptionFeedback(isAdopted ? 'Guardianship updated.' : 'Tree adopted into your passport.');
    } finally {
      setIsAdopting(false);
    }
  };

  if (isLoading || !tree) {
    return (
      <div className="flex-1 flex items-center justify-center py-20">
        <Loader2 className="w-8 h-8 text-forest-700 animate-spin" />
      </div>
    );
  }

  let parsedReasons: string[] = [];
  if (tree.priorityReasonsJson) {
    try {
      const parsed = JSON.parse(tree.priorityReasonsJson);
      if (Array.isArray(parsed)) parsedReasons = parsed;
    } catch {}
  }

  return (
    <div className="flex-1 max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 sm:py-12 w-full space-y-8">
      
      {/* Back Button & Code Header */}
      <div className="flex flex-wrap items-center justify-between gap-4">
        <button
          onClick={onBack}
          className="inline-flex items-center gap-1.5 text-xs font-semibold text-stone-600 hover:text-stone-900 transition-colors"
        >
          <ArrowLeft className="w-4 h-4" />
          <span>Back to Spatial Map</span>
        </button>
        <div className="flex items-center gap-2">
          <span className="text-xs font-mono font-bold bg-stone-100 text-stone-800 px-3 py-1 rounded-xl border border-stone-200">
            ID: {tree.treeCode}
          </span>
          <StatusBadge status={tree.healthStatus} size="md" />
        </div>
      </div>

      {adoptionFeedback && (
        <div className="p-4 rounded-2xl bg-emerald-50 border border-emerald-200 text-xs font-medium text-emerald-900 flex items-center gap-2">
          <CheckCircle2 className="w-4 h-4 text-emerald-600" />
          <span>{adoptionFeedback}</span>
        </div>
      )}

      {/* Hero Visual Anchor */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-8 items-start">
        
        {/* Left: Tree Image Anchor (5 Cols) */}
        <div className="lg:col-span-5 space-y-4">
          <div className="rounded-3xl overflow-hidden aspect-[4/3] border border-stone-200 shadow-lg relative group bg-stone-900">
            <img
              src={tree.imageUrl || 'https://images.unsplash.com/photo-1542601906990-b4d3fb778b09?auto=format&fit=crop&w=800&q=80'}
              alt={tree.species}
              className="w-full h-full object-cover"
            />
            <div className="absolute inset-0 bg-gradient-to-t from-stone-950/70 via-transparent to-transparent" />
            <div className="absolute bottom-4 left-4 right-4 text-white">
              <span className="text-[10px] font-mono uppercase tracking-wider text-emerald-300">Botanical Passport</span>
              <h2 className="text-xl font-bold font-display">{tree.species}</h2>
              <p className="text-xs text-stone-300">{tree.commonName || tree.locationDescription}</p>
            </div>
          </div>

          {/* Stewardship Action Card */}
          <div className="p-5 rounded-3xl bg-forest-50/70 border border-forest-200/80 flex items-center justify-between">
            <div>
              <span className="text-xs font-bold text-forest-900 block">Civic Tree Stewardship</span>
              <p className="text-[11px] text-forest-800 mt-0.5">
                {isAdopted ? 'You are the registered guardian of this tree.' : 'Adopt this tree to log community care notes.'}
              </p>
            </div>
            <Button
              variant={isAdopted ? 'outline' : 'primary'}
              size="sm"
              isLoading={isAdopting}
              onClick={handleToggleAdoption}
              leftIcon={<HeartHandshake className="w-3.5 h-3.5" />}
            >
              {isAdopted ? 'Guardian Active' : 'Adopt Tree'}
            </Button>
          </div>
        </div>

        {/* Right: Detailed Passport Data & Timeline (7 Cols) */}
        <div className="lg:col-span-7 space-y-6">
          
          {/* Metadata Grid */}
          <div className="bg-white p-6 rounded-3xl border border-stone-200 shadow-sm space-y-5">
            <div className="grid grid-cols-2 sm:grid-cols-3 gap-4 text-xs">
              <div className="p-3 bg-stone-50 rounded-xl border border-stone-100">
                <span className="text-[10px] text-stone-400 font-semibold uppercase">Ward Boundary</span>
                <p className="font-bold text-stone-900 mt-0.5">{tree.wardName || tree.wardNumber || 'Central Zone'}</p>
              </div>
              <div className="p-3 bg-stone-50 rounded-xl border border-stone-100">
                <span className="text-[10px] text-stone-400 font-semibold uppercase">Total Scans Logged</span>
                <p className="font-mono font-bold text-stone-900 mt-0.5">{tree.totalScans || tree.recentScans?.length || 1} assessments</p>
              </div>
              <div className="p-3 bg-stone-50 rounded-xl border border-stone-100">
                <span className="text-[10px] text-stone-400 font-semibold uppercase">Geo Coordinates</span>
                <p className="font-mono font-bold text-stone-900 mt-0.5">{tree.latitude.toFixed(4)}, {tree.longitude.toFixed(4)}</p>
              </div>
            </div>

            <PriorityScore
              score={tree.priorityScore || 50}
              level={tree.priorityLevel}
              onExplainClick={() => setShowPriorityModal(true)}
            />
          </div>

          {/* Real Operational Timeline */}
          <div className="bg-white p-6 rounded-3xl border border-stone-200 shadow-sm space-y-5">
            <div className="flex items-center justify-between">
              <h3 className="text-sm font-bold text-stone-900 uppercase tracking-wider">
                Operational Lifecycle Timeline
              </h3>
              <Button
                variant="outline"
                size="sm"
                onClick={onScanTree}
                leftIcon={<Camera className="w-3.5 h-3.5 text-forest-700" />}
              >
                Log New Scan
              </Button>
            </div>

            {tree.interventionHistory && tree.interventionHistory.length > 0 ? (
              <div className="space-y-6 pl-4 border-l-2 border-forest-200">
                {tree.interventionHistory.map((item, idx) => (
                  <div key={idx} className="relative">
                    <div className="absolute -left-[23px] top-0 w-3.5 h-3.5 rounded-full bg-forest-700 border-2 border-white" />
                    <div className="space-y-1">
                      <div className="flex items-center gap-2 text-xs">
                        <span className="font-bold text-stone-900">{item.interventionType} ({item.status})</span>
                        <span className="text-[10px] text-stone-400 font-mono">
                          {item.assignedAt ? new Date(item.assignedAt).toLocaleDateString() : 'Active'}
                        </span>
                      </div>
                      <p className="text-xs text-stone-600">
                        {item.actionNotes || 'Municipal intervention dispatched by ward horticulture team.'}
                      </p>
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <div className="text-center py-6 px-4 bg-stone-50 rounded-2xl border border-stone-100 text-xs text-stone-500">
                <p className="font-medium text-stone-700">No active municipal interventions recorded.</p>
                <p className="mt-0.5">Tree is currently undergoing regular baseline canopy monitoring.</p>
              </div>
            )}
          </div>

        </div>

      </div>

      <PriorityBreakdownModal
        isOpen={showPriorityModal}
        onClose={() => setShowPriorityModal(false)}
        treeCode={tree.treeCode}
        totalScore={tree.priorityScore || 50}
        factors={parsedReasons.length > 0 ? parsedReasons.map(r => {
          const match = r.match(/\+(\d+)/);
          const points = match ? parseInt(match[1], 10) : 15;
          return {
            label: r.replace(/\+\d+\s+pts:\s*/, ''),
            points: points,
            category: 'Deterministic Triage',
            reason: r
          };
        }) : undefined}
      />

    </div>
  );
};
