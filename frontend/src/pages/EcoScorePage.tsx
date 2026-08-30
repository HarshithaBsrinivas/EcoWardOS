import React, { useState, useEffect } from 'react';
import { Award, Loader2, Users } from 'lucide-react';
import { ecoscoreApi } from '../services/api';
import { DEMO_ECOSCORE } from '../services/demoData';
import { UserScoreSummary, LeaderboardEntry } from '../types';

export const EcoScorePage: React.FC = () => {
  const [scoreData, setScoreData] = useState<UserScoreSummary | null>(null);
  const [leaderboard, setLeaderboard] = useState<LeaderboardEntry[]>([]);
  const [isLoading, setIsLoading] = useState<boolean>(true);

  useEffect(() => {
    let isMounted = true;
    setIsLoading(true);

    Promise.allSettled([
      ecoscoreApi.getMyScore(),
      ecoscoreApi.getLeaderboard(),
    ]).then(([scoreRes, leadRes]) => {
      if (isMounted) {
        if (scoreRes.status === 'fulfilled' && scoreRes.value) {
          setScoreData(scoreRes.value);
        } else {
          setScoreData(DEMO_ECOSCORE);
        }

        if (leadRes.status === 'fulfilled' && leadRes.value && leadRes.value.length > 0) {
          setLeaderboard(leadRes.value);
        } else {
          setLeaderboard([
            { userId: '1', fullName: 'Dr. K. Venkatesh', ecoScore: 320, organization: 'BBMP Urban Forestry', treesScanned: 24, reportsSubmitted: 8, treesAdopted: 4 },
            { userId: '2', fullName: 'Priya Nair', ecoScore: 240, organization: 'Bengaluru Canopy Volunteers', treesScanned: 18, reportsSubmitted: 5, treesAdopted: 2 },
            { userId: '3', fullName: 'Aarav Sharma', ecoScore: 185, organization: 'Indiranagar RWA', treesScanned: 12, reportsSubmitted: 3, treesAdopted: 1 },
          ]);
        }
        setIsLoading(false);
      }
    });

    return () => {
      isMounted = false;
    };
  }, []);

  if (isLoading || !scoreData) {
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
          <Award className="w-3.5 h-3.5 text-emerald-600" />
          <span>Civic Contribution & Environmental Impact</span>
        </div>
        <h1 className="text-2xl sm:text-3xl font-display font-bold text-stone-900 tracking-tight">
          Your Ward Stewardship
        </h1>
        <p className="text-xs text-stone-600 mt-1 leading-relaxed">
          EcoScore measures genuine civic participation: validated field observations, continuous tree adoptions, and arborist-verified report contributions.
        </p>
      </div>

      {/* Main Score Banner */}
      <div className="grid grid-cols-1 md:grid-cols-4 gap-6">
        
        <div className="bg-forest-900 text-white p-6 rounded-3xl shadow-md space-y-4 md:col-span-2 flex flex-col justify-between">
          <div className="flex items-center justify-between">
            <span className="text-xs font-mono font-bold text-emerald-300 uppercase">Personal Contribution</span>
            <span className="text-xs font-mono bg-forest-800 px-2.5 py-1 rounded-lg border border-forest-700">
              Ward Rank #{scoreData.rank || 3}
            </span>
          </div>
          <div>
            <span className="text-4xl sm:text-5xl font-extrabold font-mono text-emerald-300">
              {scoreData.currentScore}
            </span>
            <span className="text-xs text-forest-200 ml-2 font-mono">Stewardship Points</span>
          </div>
          <p className="text-xs text-forest-200 leading-relaxed">
            Your observations help ward arborist units prioritize and resolve critical canopy hazards across municipal corridors.
          </p>
        </div>

        <div className="bg-white p-6 rounded-3xl border border-stone-200 shadow-sm space-y-2">
          <span className="text-[10px] font-bold text-stone-400 uppercase">Trees Scanned</span>
          <p className="text-3xl font-bold font-mono text-stone-900">{scoreData.treesScanned}</p>
          <p className="text-xs text-stone-500">Verified botanical observations</p>
        </div>

        <div className="bg-white p-6 rounded-3xl border border-stone-200 shadow-sm space-y-2">
          <span className="text-[10px] font-bold text-stone-400 uppercase">Trees Adopted</span>
          <p className="text-3xl font-bold font-mono text-stone-900">{scoreData.treesAdopted}</p>
          <p className="text-xs text-stone-500">Active municipal guardianship</p>
        </div>

      </div>

      {/* Community Leaderboard & Milestones */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-8">
        
        {/* Left: Badges (7 Cols) */}
        <div className="lg:col-span-7 bg-white p-6 sm:p-8 rounded-3xl border border-stone-200 shadow-sm space-y-6">
          <h3 className="text-base font-bold text-stone-900 font-display">Stewardship Milestones</h3>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            {scoreData.badges?.map((b) => (
              <div
                key={b.id}
                className={`p-4 rounded-2xl border ${
                  b.unlocked
                    ? 'bg-forest-50/60 border-forest-200 text-stone-900'
                    : 'bg-stone-50/60 border-stone-200 opacity-60 text-stone-500'
                } space-y-2`}
              >
                <div className="flex items-center justify-between">
                  <span className="font-bold text-xs">{b.title}</span>
                  {b.unlocked && <span className="text-[10px] bg-emerald-100 text-emerald-800 px-1.5 py-0.5 rounded font-mono font-bold">Earned</span>}
                </div>
                <p className="text-[11px] text-stone-600 leading-relaxed">{b.description}</p>
              </div>
            ))}
          </div>
        </div>

        {/* Right: Leaderboard (5 Cols) */}
        <div className="lg:col-span-5 bg-white p-6 sm:p-8 rounded-3xl border border-stone-200 shadow-sm space-y-5">
          <div className="flex items-center justify-between">
            <h3 className="text-base font-bold text-stone-900 font-display">Ward Community Leaderboard</h3>
            <Users className="w-4 h-4 text-stone-400" />
          </div>

          <div className="divide-y divide-stone-100">
            {leaderboard.map((user, idx) => (
              <div key={user.userId} className="py-3 flex items-center justify-between text-xs">
                <div className="flex items-center gap-3">
                  <span className="font-mono font-bold text-stone-400 w-4">#{idx + 1}</span>
                  <div>
                    <p className="font-bold text-stone-900">{user.fullName}</p>
                    <p className="text-[10px] text-stone-500">{user.organization || 'Civic Volunteer'}</p>
                  </div>
                </div>
                <span className="font-mono font-bold text-forest-800">{user.ecoScore} pts</span>
              </div>
            ))}
          </div>
        </div>

      </div>

    </div>
  );
};
