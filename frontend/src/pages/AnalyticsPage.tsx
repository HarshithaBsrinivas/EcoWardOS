import React, { useState, useEffect } from 'react';
import { BarChart3, Loader2 } from 'lucide-react';
import { analyticsApi } from '../services/api';
import { DEMO_ANALYTICS } from '../services/demoData';
import { AnalyticsOverview } from '../types';

export const AnalyticsPage: React.FC = () => {
  const [data, setData] = useState<AnalyticsOverview | null>(null);
  const [isLoading, setIsLoading] = useState<boolean>(true);

  useEffect(() => {
    let isMounted = true;
    setIsLoading(true);

    analyticsApi.getOverview()
      .then((res) => {
        if (isMounted) {
          setData(res);
          setIsLoading(false);
        }
      })
      .catch(() => {
        if (isMounted) {
          setData(DEMO_ANALYTICS);
          setIsLoading(false);
        }
      });

    return () => {
      isMounted = false;
    };
  }, []);

  if (isLoading || !data) {
    return (
      <div className="flex-1 flex items-center justify-center py-20">
        <Loader2 className="w-8 h-8 text-forest-700 animate-spin" />
      </div>
    );
  }

  return (
    <div className="flex-1 max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 sm:py-12 w-full space-y-8">
      
      {/* Header */}
      <div className="max-w-2xl">
        <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-forest-50 border border-forest-200/80 text-forest-800 text-xs font-semibold mb-3">
          <BarChart3 className="w-3.5 h-3.5 text-forest-700" />
          <span>Municipal Canopy Intelligence & SLA Benchmarks</span>
        </div>
        <h1 className="text-2xl sm:text-3xl font-display font-bold text-stone-900 tracking-tight">
          Ward Environmental Analytics
        </h1>
        <p className="text-xs text-stone-600 mt-1 leading-relaxed">
          Aggregated canopy density, health distribution, and intervention resolution rates across municipal wards.
        </p>
      </div>

      {/* Metrics Row */}
      <div className="grid grid-cols-2 md:grid-cols-4 gap-4 sm:gap-6">
        <div className="bg-white p-5 rounded-3xl border border-stone-200 shadow-sm space-y-1">
          <span className="text-[10px] font-bold text-stone-400 uppercase">Total Indexed Trees</span>
          <p className="text-2xl sm:text-3xl font-mono font-bold text-stone-900">{data.totalTrees}</p>
          <span className="text-[11px] text-emerald-600 font-medium">PostGIS Geo-indexed</span>
        </div>

        <div className="bg-white p-5 rounded-3xl border border-stone-200 shadow-sm space-y-1">
          <span className="text-[10px] font-bold text-stone-400 uppercase">Healthy Canopy</span>
          <p className="text-2xl sm:text-3xl font-mono font-bold text-emerald-700">{data.healthyTrees}</p>
          <span className="text-[11px] text-stone-500">Baseline healthy</span>
        </div>

        <div className="bg-white p-5 rounded-3xl border border-stone-200 shadow-sm space-y-1">
          <span className="text-[10px] font-bold text-stone-400 uppercase">Active Interventions</span>
          <p className="text-2xl sm:text-3xl font-mono font-bold text-amber-600">{data.activeInterventions}</p>
          <span className="text-[11px] text-stone-500">Under arborist care</span>
        </div>

        <div className="bg-white p-5 rounded-3xl border border-stone-200 shadow-sm space-y-1">
          <span className="text-[10px] font-bold text-stone-400 uppercase">Recovery Success Rate</span>
          <p className="text-2xl sm:text-3xl font-mono font-bold text-teal-700">{data.averageRecoveryRate}%</p>
          <span className="text-[11px] text-teal-600 font-medium">Verified post-intervention</span>
        </div>
      </div>

      {/* Ward Comparison Grid */}
      <div className="bg-white p-6 sm:p-8 rounded-3xl border border-stone-200 shadow-sm space-y-6">
        <h3 className="text-base font-bold text-stone-900 font-display">Canopy Health Index by Administrative Ward</h3>
        <div className="space-y-4">
          {data.wardHealthStats?.map((w) => (
            <div key={w.wardId} className="p-4 rounded-2xl bg-stone-50 border border-stone-200/80 space-y-2">
              <div className="flex items-center justify-between text-xs">
                <span className="font-bold text-stone-900">{w.wardNumber}: {w.wardName}</span>
                <span className="font-mono font-bold text-forest-800">Index: {w.canopyHealthIndex}/100</span>
              </div>
              <div className="w-full bg-stone-200 rounded-full h-2 overflow-hidden flex">
                <div style={{ width: `${(w.healthyCount / Math.max(1, w.totalTrees)) * 100}%` }} className="bg-emerald-500 h-full" title="Healthy" />
                <div style={{ width: `${(w.stressedCount / Math.max(1, w.totalTrees)) * 100}%` }} className="bg-amber-500 h-full" title="Stressed" />
                <div style={{ width: `${(w.diseasedCount / Math.max(1, w.totalTrees)) * 100}%` }} className="bg-orange-500 h-full" title="Diseased" />
                <div style={{ width: `${(w.criticalCount / Math.max(1, w.totalTrees)) * 100}%` }} className="bg-rose-500 h-full" title="Critical" />
              </div>
              <div className="flex items-center justify-between text-[10px] text-stone-500 font-mono">
                <span>Healthy: {w.healthyCount}</span>
                <span>Stressed: {w.stressedCount}</span>
                <span>Diseased: {w.diseasedCount}</span>
                <span>Critical: {w.criticalCount}</span>
              </div>
            </div>
          ))}
        </div>
      </div>

    </div>
  );
};
