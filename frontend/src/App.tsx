import { useState } from 'react';
import { AuthProvider } from './context/AuthContext';

import { Navbar } from './components/Navbar';
import { Footer } from './components/Footer';

import { LandingPage } from './pages/LandingPage';
import { ScanPage } from './pages/ScanPage';
import { MapPage } from './pages/MapPage';
import { TreeProfilePage } from './pages/TreeProfilePage';
import { AuthorityQueuePage } from './pages/AuthorityQueuePage';
import { RecoveryPage } from './pages/RecoveryPage';
import { EcoScorePage } from './pages/EcoScorePage';
import { AnalyticsPage } from './pages/AnalyticsPage';

export function App() {
  const [currentTab, setCurrentTab] = useState<string>('landing');
  const [selectedTreeId, setSelectedTreeId] = useState<string>('tree-01');
  const [isDemoMode, setIsDemoMode] = useState<boolean>(true);

  const handleSelectTree = (treeId: string) => {
    setSelectedTreeId(treeId);
    setCurrentTab('tree-profile');
  };

  return (
    <AuthProvider>
      <div className="min-h-screen flex flex-col bg-[#fafaf7] text-stone-900 font-sans selection:bg-emerald-900/15 selection:text-emerald-950">

        <Navbar
          currentTab={currentTab}
          onSelectTab={setCurrentTab}
          isDemoMode={isDemoMode}
          onToggleDemoMode={() => setIsDemoMode(!isDemoMode)}
        />

        <main className="flex-1 flex flex-col">

          {currentTab === 'landing' && (
            <LandingPage
              onNavigateToScan={() => setCurrentTab('scan')}
              onNavigateToMap={() => setCurrentTab('map')}
              onNavigateToAuthority={() => setCurrentTab('authority')}
            />
          )}

          {currentTab === 'scan' && (
            <ScanPage
              onNavigateToTree={handleSelectTree}
              onNavigateToMap={() => setCurrentTab('map')}
              isDemoMode={isDemoMode}
            />
          )}

          {currentTab === 'map' && (
            <MapPage
              onSelectTree={handleSelectTree}
            />
          )}

          {currentTab === 'tree-profile' && (
            <TreeProfilePage
              treeId={selectedTreeId}
              onBack={() => setCurrentTab('map')}
              onScanTree={() => setCurrentTab('scan')}
            />
          )}

          {currentTab === 'authority' && (
            <AuthorityQueuePage
              onSelectTree={handleSelectTree}
            />
          )}

          {currentTab === 'recovery' && (
            <RecoveryPage />
          )}

          {currentTab === 'ecoscore' && (
            <EcoScorePage />
          )}

          {currentTab === 'analytics' && (
            <AnalyticsPage />
          )}

        </main>

        <Footer />

      </div>
    </AuthProvider>
  );
}

export default App;