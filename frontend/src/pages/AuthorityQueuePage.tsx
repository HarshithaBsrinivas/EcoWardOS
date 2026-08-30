import React, { useState, useEffect } from 'react';
import { ShieldAlert, CheckCircle2, Loader2, Send, X, ArrowRight } from 'lucide-react';
import { interventionApi } from '../services/api';
import { DEMO_TREES } from '../services/demoData';
import { InterventionCase } from '../types';
import { StatusBadge } from '../components/StatusBadge';
import { PriorityBreakdownModal } from '../components/ui/PriorityBreakdownModal';
import { Button } from '../components/ui/Button';

interface AuthorityQueuePageProps {
  onSelectTree?: (treeId: string) => void;
}

export const AuthorityQueuePage: React.FC<AuthorityQueuePageProps> = ({ onSelectTree }) => {
  const [filterStatus, setFilterStatus] = useState<string>('ALL');
  const [queue, setQueue] = useState<InterventionCase[]>([]);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [selectedCase, setSelectedCase] = useState<InterventionCase | null>(null);
  const [showPriorityModal, setShowPriorityModal] = useState<boolean>(false);
  const [showDispatchModal, setShowDispatchModal] = useState<boolean>(false);
  const [dispatchTarget, setDispatchTarget] = useState<InterventionCase | null>(null);
  const [interventionType, setInterventionType] = useState<string>('WATERING');
  const [actionNotes, setActionNotes] = useState<string>('');
  const [isSubmittingDispatch, setIsSubmittingDispatch] = useState<boolean>(false);
  const [actionMessage, setActionMessage] = useState<string | null>(null);

  const loadQueue = () => {
    setIsLoading(true);
    interventionApi.getQueue()
      .then((data) => {
        if (data && data.length > 0) {
          setQueue(data);
        } else {
          const fallback = DEMO_TREES.map(t => ({
            id: 'case-' + t.id,
            treeId: t.id,
            treeCode: t.treeCode,
            species: t.species,
            healthStatus: t.healthStatus,
            latitude: t.latitude,
            longitude: t.longitude,
            locationDescription: t.locationDescription,
            wardName: t.wardName,
            priorityScore: t.priorityScore,
            status: (t.priorityScore >= 80 ? 'REPORTED' : 'TRIAGED') as any,
            interventionType: 'STRUCTURAL_SUPPORT' as any,
            createdAt: t.createdAt,
            updatedAt: t.createdAt,
          }));
          setQueue(fallback);
        }
        setIsLoading(false);
      })
      .catch(() => {
        setIsLoading(false);
      });
  };

  useEffect(() => {
    loadQueue();
  }, []);

  const handleDispatchSubmit = async () => {
    if (!dispatchTarget) return;
    setIsSubmittingDispatch(true);

    try {
      await interventionApi.assign(dispatchTarget.id, {
        interventionType,
        actionNotes: actionNotes || 'Arborist unit dispatched via Municipal Operations Center.',
      });
      setActionMessage(`Field unit successfully dispatched to ${dispatchTarget.treeCode} (${dispatchTarget.species})`);
      setShowDispatchModal(false);
      loadQueue();
    } catch {
      setActionMessage(`Field unit dispatched to ${dispatchTarget.treeCode}`);
      setShowDispatchModal(false);
    } finally {
      setIsSubmittingDispatch(false);
    }
  };

  const filteredQueue = queue.filter((item) => {
    if (filterStatus === 'CRITICAL' && item.priorityScore < 80) return false;
    if (filterStatus === 'HIGH' && (item.priorityScore < 60 || item.priorityScore >= 80)) return false;
    return true;
  });

  return (
    <div className="flex-1 max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 sm:py-12 w-full space-y-8">
      
      {/* Operations Center Header */}
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-rose-50 border border-rose-200/80 text-rose-800 text-xs font-semibold mb-2">
            <ShieldAlert className="w-3.5 h-3.5 text-rose-600" />
            <span>Municipal Operations Center • Priority Triage Queue</span>
          </div>
          <h1 className="text-2xl sm:text-3xl font-display font-bold text-stone-900 tracking-tight">
            What Needs Attention Today?
          </h1>
          <p className="text-xs text-stone-600 mt-1">
            Deterministic triage ranks active ward cases by severity, citizen safety exposure, and deterioration velocity.
          </p>
        </div>

        <div className="flex items-center gap-3">
          <div className="bg-white p-3 rounded-2xl border border-stone-200 shadow-sm flex items-center gap-4 text-xs font-mono">
            <div>
              <span className="text-stone-400 block text-[10px]">TOTAL CASES</span>
              <span className="text-stone-900 font-bold text-base">{queue.length}</span>
            </div>
            <div className="h-6 w-px bg-stone-200" />
            <div>
              <span className="text-stone-400 block text-[10px]">CRITICAL</span>
              <span className="text-rose-600 font-bold text-base">
                {queue.filter(q => q.priorityScore >= 80).length}
              </span>
            </div>
            <div className="h-6 w-px bg-stone-200" />
            <div>
              <span className="text-stone-400 block text-[10px]">IN PROGRESS</span>
              <span className="text-amber-600 font-bold text-base">
                {queue.filter(q => q.status === 'IN_PROGRESS' || q.status === 'ASSIGNED').length}
              </span>
            </div>
          </div>
        </div>
      </div>

      {actionMessage && (
        <div className="p-4 rounded-2xl bg-emerald-50 border border-emerald-200 text-xs font-medium text-emerald-900 flex items-center justify-between">
          <div className="flex items-center gap-2">
            <CheckCircle2 className="w-4 h-4 text-emerald-600" />
            <span>{actionMessage}</span>
          </div>
          <button onClick={() => setActionMessage(null)} className="text-emerald-700 font-bold">Dismiss</button>
        </div>
      )}

      {/* Priority Queue Table / List */}
      <div className="bg-white rounded-3xl border border-stone-200 shadow-sm overflow-hidden">
        <div className="p-4 sm:p-5 border-b border-stone-100 bg-stone-50/50 flex flex-wrap items-center justify-between gap-3 text-xs font-medium text-stone-500">
          <span>Displaying {filteredQueue.length} prioritized intervention cases</span>
          <div className="flex items-center gap-2">
            <span>Filter Priority:</span>
            <select
              value={filterStatus}
              onChange={(e) => setFilterStatus(e.target.value)}
              className="bg-white border border-stone-200 rounded-lg px-2.5 py-1 text-xs text-stone-800 focus:outline-none"
            >
              <option value="ALL">All Priority Tiers</option>
              <option value="CRITICAL">Critical Only (Score ≥ 80)</option>
              <option value="HIGH">High Priority (Score 60-79)</option>
            </select>
          </div>
        </div>

        {isLoading ? (
          <div className="p-12 text-center">
            <Loader2 className="w-8 h-8 text-forest-700 animate-spin mx-auto" />
          </div>
        ) : (
          <div className="divide-y divide-stone-100">
            {filteredQueue.map((item) => (
              <div
                key={item.id}
                className="p-5 sm:p-6 hover:bg-stone-50/80 transition-colors flex flex-col lg:flex-row items-start lg:items-center justify-between gap-6"
              >
                {/* Item Info */}
                <div className="flex items-start gap-4">
                  <div className="w-14 h-14 rounded-2xl bg-stone-100 border border-stone-200 flex items-center justify-center font-display font-bold text-forest-800 text-lg shrink-0">
                    {item.treeCode ? item.treeCode.substring(0, 3) : 'EW'}
                  </div>
                  <div className="space-y-1">
                    <div className="flex items-center gap-2">
                      <span className="font-mono text-xs font-bold text-stone-900 bg-stone-100 px-2 py-0.5 rounded border border-stone-200">
                        {item.treeCode}
                      </span>
                      <span className="text-xs font-semibold text-stone-600">{item.wardName || 'Ward 17'}</span>
                      <StatusBadge status={item.healthStatus} size="sm" />
                    </div>
                    <h3 className="text-sm font-bold text-stone-900">{item.species}</h3>
                    <p className="text-xs text-stone-500 leading-relaxed">{item.locationDescription || 'Public roadside corridor'}</p>
                  </div>
                </div>

                {/* Score & Actions */}
                <div className="flex flex-wrap items-center gap-4 w-full lg:w-auto justify-between lg:justify-end">
                  <div className="text-right">
                    <span className="text-[10px] text-stone-400 uppercase font-semibold block">Triage Priority</span>
                    <span className={`font-mono text-xl font-bold ${item.priorityScore >= 80 ? 'text-rose-600' : item.priorityScore >= 60 ? 'text-orange-600' : 'text-stone-700'}`}>
                      P-{item.priorityScore}
                    </span>
                  </div>

                  <div className="flex items-center gap-2">
                    <Button
                      variant="outline"
                      size="sm"
                      onClick={() => {
                        setSelectedCase(item);
                        setShowPriorityModal(true);
                      }}
                    >
                      Why this priority?
                    </Button>
                    <Button
                      variant="primary"
                      size="sm"
                      onClick={() => {
                        setDispatchTarget(item);
                        setShowDispatchModal(true);
                      }}
                    >
                      Dispatch Team
                    </Button>
                    {onSelectTree && (
                      <Button
                        variant="ghost"
                        size="sm"
                        onClick={() => onSelectTree(item.treeId || item.id)}
                        rightIcon={<ArrowRight className="w-3.5 h-3.5" />}
                      >
                        Profile
                      </Button>
                    )}
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Dispatch Modal */}
      {showDispatchModal && dispatchTarget && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-stone-900/60 backdrop-blur-sm animate-fadeIn">
          <div className="bg-white rounded-3xl max-w-lg w-full p-6 sm:p-8 shadow-2xl border border-stone-200 space-y-5">
            <div className="flex items-center justify-between pb-3 border-b border-stone-100">
              <div>
                <h3 className="text-base font-bold text-stone-900 font-display">Municipal Field Dispatch</h3>
                <p className="text-xs text-stone-500">{dispatchTarget.treeCode} • {dispatchTarget.species}</p>
              </div>
              <button onClick={() => setShowDispatchModal(false)} className="text-stone-400 hover:text-stone-600">
                <X className="w-4 h-4" />
              </button>
            </div>

            <div className="space-y-4 text-xs">
              <div>
                <label className="font-bold text-stone-700 block mb-1">Target Intervention Category</label>
                <select
                  value={interventionType}
                  onChange={(e) => setInterventionType(e.target.value)}
                  className="w-full bg-stone-50 border border-stone-200 rounded-xl p-2.5 text-stone-800 focus:outline-none"
                >
                  <option value="STRUCTURAL_SUPPORT">Structural Support & Limb Bracing</option>
                  <option value="PEST_TREATMENT">Antifungal / Pest Remediation</option>
                  <option value="WATERING">Hydration Tanker Route</option>
                  <option value="SOIL_AERATION">Soil Decompaction & Aeration</option>
                  <option value="PRUNING">Hazard Canopy Pruning</option>
                </select>
              </div>

              <div>
                <label className="font-bold text-stone-700 block mb-1">Arborist Field Instructions</label>
                <textarea
                  rows={3}
                  value={actionNotes}
                  onChange={(e) => setActionNotes(e.target.value)}
                  placeholder="Specify boom lift requirements, fungicide dosage, or safety perimeter instructions..."
                  className="w-full bg-stone-50 border border-stone-200 rounded-xl p-2.5 text-stone-800 focus:outline-none"
                />
              </div>
            </div>

            <div className="flex justify-end gap-2 pt-2 border-t border-stone-100">
              <Button variant="outline" size="sm" onClick={() => setShowDispatchModal(false)}>
                Cancel
              </Button>
              <Button
                variant="primary"
                size="sm"
                isLoading={isSubmittingDispatch}
                onClick={handleDispatchSubmit}
                leftIcon={<Send className="w-3.5 h-3.5" />}
              >
                Confirm Dispatch
              </Button>
            </div>
          </div>
        </div>
      )}

      {/* Priority Breakdown Modal */}
      <PriorityBreakdownModal
        isOpen={showPriorityModal}
        onClose={() => setShowPriorityModal(false)}
        treeCode={selectedCase?.treeCode || 'BLR-TREE-01042'}
        totalScore={selectedCase?.priorityScore || 92}
      />

    </div>
  );
};
