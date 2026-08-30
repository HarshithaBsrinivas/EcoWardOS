import React from 'react';
import {
  Trees,
  Camera,
  Map,
  ShieldAlert,
  Sparkles,
  Award,
  BarChart3,
  Eye,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { Button } from './ui/Button';

interface NavbarProps {
  currentTab: string;
  onSelectTab: (tab: string) => void;
  isDemoMode: boolean;
  onToggleDemoMode: () => void;
}

export const Navbar: React.FC<NavbarProps> = ({
  currentTab,
  onSelectTab,
  isDemoMode,
  onToggleDemoMode,
}) => {
  const { user, loginAsDemo, logout } = useAuth();

  const navItems = [
    { id: 'landing', label: 'Overview', icon: Trees },
    { id: 'scan', label: 'Tree Scan', icon: Camera, highlight: true },
    { id: 'map', label: 'Intelligence Map', icon: Map },
    { id: 'authority', label: 'Municipal Queue', icon: ShieldAlert },
    { id: 'recovery', label: 'Recovery Stories', icon: Sparkles },
    { id: 'ecoscore', label: 'EcoScore', icon: Award },
    { id: 'analytics', label: 'Analytics', icon: BarChart3 },
  ];

  return (
    <header className="sticky top-0 z-40 bg-[#fafaf7]/90 backdrop-blur-md border-b border-stone-200/80 transition-all">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex items-center justify-between h-16 sm:h-18">

          {/* Logo */}
          <button
            onClick={() => onSelectTab('landing')}
            className="flex items-center gap-3 text-left group focus:outline-none"
          >
            <div className="w-10 h-10 rounded-2xl bg-forest-800 text-forest-50 flex items-center justify-center shadow-sm group-hover:bg-forest-900 transition-colors">
              <Trees className="w-5 h-5 text-emerald-300" />
            </div>

            <div>
              <div className="flex items-center gap-2">
                <span className="font-display font-bold text-lg text-stone-900 tracking-tight">
                  EcoWardOS
                </span>

                <span className="text-[10px] font-mono font-bold bg-forest-50 text-forest-800 border border-forest-200/90 px-2 py-0.5 rounded-md">
                  CIVIC-AI
                </span>
              </div>

              <p className="text-[11px] text-stone-500 hidden sm:block font-medium">
                Urban Environmental Intelligence
              </p>
            </div>
          </button>

          {/* Desktop Navigation */}
          <nav className="hidden lg:flex items-center gap-1 bg-stone-100/80 p-1 rounded-2xl border border-stone-200/70 text-xs font-medium">
            {navItems.map((item) => {
              const Icon = item.icon;
              const isActive = currentTab === item.id;

              return (
                <button
                  key={item.id}
                  onClick={() => onSelectTab(item.id)}
                  className={`flex items-center gap-1.5 px-3 py-1.5 rounded-xl transition-all ${
                    isActive
                      ? 'bg-white text-forest-900 shadow-sm font-semibold'
                      : item.highlight
                      ? 'text-forest-700 hover:text-forest-900 font-semibold'
                      : 'text-stone-600 hover:text-stone-900 hover:bg-stone-200/50'
                  }`}
                >
                  <Icon
                    className={`w-3.5 h-3.5 ${
                      isActive ? 'text-forest-700' : ''
                    }`}
                  />

                  <span>{item.label}</span>
                </button>
              );
            })}
          </nav>

          {/* Right Controls */}
          <div className="flex items-center gap-2 sm:gap-3">

            {/* Demo Mode */}
            <button
              onClick={onToggleDemoMode}
              title="Toggle Live API / Demo Mode"
              className={`hidden sm:flex items-center gap-1.5 px-2.5 py-1 rounded-xl text-xs font-medium border transition-all ${
                isDemoMode
                  ? 'bg-emerald-50 text-emerald-800 border-emerald-200 shadow-sm'
                  : 'bg-stone-100 text-stone-600 border-stone-200'
              }`}
            >
              <Eye className="w-3.5 h-3.5 text-emerald-700" />

              <span className="font-mono text-[11px] font-semibold">
                {isDemoMode ? 'Demo Mode Active' : 'Live API'}
              </span>
            </button>

            {/* Logged-in User */}
            {user ? (
              <div className="flex items-center gap-2">

                <div className="text-right hidden sm:block">
                  <p className="text-xs font-semibold text-stone-900">
                    {user.fullName}
                  </p>

                  <p className="text-[10px] text-stone-500 font-mono">
                    {user.role === 'ROLE_AUTHORITY'
                      ? 'Ward Authority'
                      : 'Citizen Steward'}
                  </p>
                </div>

                <Button
                  variant="outline"
                  size="sm"
                  onClick={logout}
                  className="text-xs"
                >
                  Sign Out
                </Button>
              </div>
            ) : (
              <div className="flex items-center gap-1.5">

                {/* Authority Login */}
                <Button
                  variant="outline"
                  size="sm"
                  onClick={() => loginAsDemo('authority')}
                  className="text-xs hidden sm:inline-flex"
                >
                  Authority View
                </Button>

                {/* Scan Tree */}
                <Button
                  variant="primary"
                  size="sm"
                  onClick={() => onSelectTab('scan')}
                  leftIcon={<Camera className="w-3.5 h-3.5" />}
                  className="text-xs"
                >
                  Scan Tree
                </Button>
              </div>
            )}
          </div>
        </div>

        {/* Mobile Navigation */}
        <div className="lg:hidden flex items-center gap-2 overflow-x-auto py-2.5 border-t border-stone-200/60 no-scrollbar">
          {navItems.map((item) => {
            const Icon = item.icon;
            const isActive = currentTab === item.id;

            return (
              <button
                key={item.id}
                onClick={() => onSelectTab(item.id)}
                className={`flex items-center gap-1.5 px-3 py-1.5 rounded-xl text-xs font-medium whitespace-nowrap ${
                  isActive
                    ? 'bg-forest-800 text-forest-50 shadow-sm'
                    : 'bg-white text-stone-700 border border-stone-200'
                }`}
              >
                <Icon className="w-3.5 h-3.5" />
                <span>{item.label}</span>
              </button>
            );
          })}
        </div>
      </div>
    </header>
  );
};