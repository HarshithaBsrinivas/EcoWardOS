import React, { useState, useEffect, useRef } from 'react';
import L from 'leaflet';
import { Search, MapPin, ArrowRight, Loader2 } from 'lucide-react';
import { treeApi } from '../services/api';
import { DEMO_TREES } from '../services/demoData';
import { TreeSummary, TreeDetail, HealthCondition } from '../types';
import { StatusBadge } from '../components/StatusBadge';
import { PriorityScore } from '../components/ui/PriorityScore';
import { Button } from '../components/ui/Button';

interface MapPageProps {
  onSelectTree?: (treeId: string) => void;
}

const createCustomMarker = (status: HealthCondition | string) => {
  const color = status === 'CRITICAL' ? '#ef4444' : status === 'POSSIBLY_DISEASED' ? '#f97316' : status === 'STRESSED_DRY' ? '#f59e0b' : '#10b981';
  const html = `
    <div style="
      width: 28px;
      height: 28px;
      background-color: ${color};
      border: 3px solid white;
      border-radius: 50%;
      box-shadow: 0 4px 12px rgba(0,0,0,0.25);
      display: flex;
      align-items: center;
      justify-content: center;
      cursor: pointer;
    ">
      <div style="width: 8px; height: 8px; background-color: white; border-radius: 50%;"></div>
    </div>
  `;
  return L.divIcon({
    html,
    className: 'custom-tree-pin',
    iconSize: [28, 28],
    iconAnchor: [14, 14],
  });
};

export const MapPage: React.FC<MapPageProps> = ({ onSelectTree }) => {
  const [selectedWard, setSelectedWard] = useState<string>('ALL');
  const [selectedHealth, setSelectedHealth] = useState<string>('ALL');
  const [searchQuery, setSearchQuery] = useState<string>('');
  
  const [trees, setTrees] = useState<TreeSummary[]>([]);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [activeTree, setActiveTree] = useState<TreeSummary | TreeDetail | null>(null);
  
  const mapContainerRef = useRef<HTMLDivElement>(null);
  const mapInstanceRef = useRef<L.Map | null>(null);
  const markersRef = useRef<L.Marker[]>([]);

  // Load real trees from backend
  useEffect(() => {
    let isMounted = true;
    setIsLoading(true);
    
    const params: any = {};
    if (selectedHealth !== 'ALL') params.healthStatus = selectedHealth;
    if (searchQuery.trim()) params.query = searchQuery.trim();

    treeApi.getTrees(params)
      .then((data) => {
        if (isMounted) {
          if (data && data.length > 0) {
            setTrees(data);
            setActiveTree(data[0]);
          } else {
            // Development fallback to demo seed when backend empty
            setTrees(DEMO_TREES);
            setActiveTree(DEMO_TREES[0]);
          }
          setIsLoading(false);
        }
      })
      .catch(() => {
        if (isMounted) {
          setTrees(DEMO_TREES);
          setActiveTree(DEMO_TREES[0]);
          setIsLoading(false);
        }
      });

    return () => {
      isMounted = false;
    };
  }, [selectedHealth, searchQuery]);

  const filteredTrees = trees.filter((t) => {
    if (selectedWard !== 'ALL' && t.wardId !== selectedWard) return false;
    return true;
  });

  useEffect(() => {
    if (!mapContainerRef.current) return;
    if (!mapInstanceRef.current) {
      const initialLat = filteredTrees[0]?.latitude || 12.9716;
      const initialLng = filteredTrees[0]?.longitude || 77.5946;
      const map = L.map(mapContainerRef.current, {
        center: [initialLat, initialLng],
        zoom: 14,
        zoomControl: false,
      });

      L.tileLayer('https://{s}.basemaps.cartocdn.com/rastertiles/voyager/{z}/{x}/{y}{r}.png', {
        attribution: '&copy; OpenStreetMap contributors &copy; CARTO',
      }).addTo(map);

      mapInstanceRef.current = map;
    }

    const map = mapInstanceRef.current;

    // Clear old markers
    markersRef.current.forEach((m) => m.remove());
    markersRef.current = [];

    // Add filtered markers
    filteredTrees.forEach((tree) => {
      if (typeof tree.latitude === 'number' && typeof tree.longitude === 'number') {
        const marker = L.marker([tree.latitude, tree.longitude], {
          icon: createCustomMarker(tree.healthStatus),
        }).addTo(map);

        marker.on('click', () => {
          setActiveTree(tree);
        });

        markersRef.current.push(marker);
      }
    });

    if (filteredTrees.length > 0 && map) {
      const first = filteredTrees[0];
      if (first.latitude && first.longitude) {
        map.panTo([first.latitude, first.longitude]);
      }
    }
  }, [filteredTrees]);

  return (
    <div className="flex-1 flex flex-col h-[calc(100vh-4.5rem)] relative overflow-hidden bg-stone-100">
      
      {/* Top Filter Bar */}
      <div className="bg-white/90 backdrop-blur-md border-b border-stone-200 px-4 sm:px-6 py-3 z-20 flex flex-wrap items-center justify-between gap-3">
        <div className="flex items-center gap-3 flex-1 min-w-[280px] max-w-lg">
          <div className="relative w-full">
            <Search className="w-4 h-4 text-stone-400 absolute left-3 top-1/2 -translate-y-1/2" />
            <input
              type="text"
              placeholder="Search species (e.g. Rain Tree, Neem) or tree ID..."
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              className="w-full bg-stone-100 border border-stone-200 rounded-xl pl-9 pr-3 py-1.5 text-xs text-stone-900 focus:bg-white focus:outline-none focus:ring-1 focus:ring-forest-700"
            />
          </div>
        </div>

        <div className="flex items-center gap-2">
          {/* Ward Filter */}
          <select
            value={selectedWard}
            onChange={(e) => setSelectedWard(e.target.value)}
            className="bg-stone-100 border border-stone-200 rounded-xl px-3 py-1.5 text-xs text-stone-700 font-medium focus:outline-none"
          >
            <option value="ALL">All Administrative Wards</option>
            <option value="W-082">Indiranagar (W-082)</option>
            <option value="W-151">Koramangala (W-151)</option>
            <option value="W-065">Malleshwaram (W-065)</option>
            <option value="W-168">Jayanagar (W-168)</option>
            <option value="W-084">Whitefield (W-084)</option>
          </select>

          {/* Health Filter */}
          <select
            value={selectedHealth}
            onChange={(e) => setSelectedHealth(e.target.value)}
            className="bg-stone-100 border border-stone-200 rounded-xl px-3 py-1.5 text-xs text-stone-700 font-medium focus:outline-none"
          >
            <option value="ALL">All Health Conditions</option>
            <option value="CRITICAL">Critical Distress</option>
            <option value="POSSIBLY_DISEASED">Suspected Disease</option>
            <option value="STRESSED_DRY">Moisture Stressed</option>
            <option value="HEALTHY">Healthy Canopy</option>
          </select>

          {isLoading && <Loader2 className="w-4 h-4 text-forest-700 animate-spin ml-1" />}
        </div>
      </div>

      {/* Map Content & Floating Intelligence Drawer */}
      <div className="flex-1 relative flex">
        
        {/* Leaflet Spatial Map Canvas */}
        <div ref={mapContainerRef} className="flex-1 w-full h-full z-10" />

        {/* Floating Intelligence Panel (Slide-over) */}
        {activeTree && (
          <div className="absolute top-4 right-4 bottom-4 w-full max-w-sm bg-white/95 backdrop-blur-md rounded-3xl border border-stone-200 shadow-2xl z-30 p-6 flex flex-col justify-between overflow-y-auto">
            <div className="space-y-4">
              
              {/* Image & ID Header */}
              <div className="relative rounded-2xl overflow-hidden aspect-[16/9] border border-stone-200 shadow-sm bg-stone-100">
                <img
                  src={activeTree.imageUrl || 'https://images.unsplash.com/photo-1542601906990-b4d3fb778b09?auto=format&fit=crop&w=800&q=80'}
                  alt={activeTree.species}
                  className="w-full h-full object-cover"
                />
                <div className="absolute top-3 left-3">
                  <span className="font-mono text-xs font-bold bg-stone-900/90 text-white px-2 py-0.5 rounded-md backdrop-blur-sm">
                    {activeTree.treeCode}
                  </span>
                </div>
                <div className="absolute bottom-3 left-3">
                  <StatusBadge status={activeTree.healthStatus} size="sm" />
                </div>
              </div>

              <div>
                <h3 className="text-base font-bold text-stone-900 font-display">{activeTree.species}</h3>
                <p className="text-xs text-stone-500">{activeTree.commonName || 'Urban Canopy Specimen'}</p>
                <div className="flex items-center gap-1.5 text-xs text-stone-600 mt-1 font-medium">
                  <MapPin className="w-3.5 h-3.5 text-forest-700 shrink-0" />
                  <span>{activeTree.locationDescription || 'Municipal Right-of-Way'}</span>
                </div>
              </div>

              <div className="p-3 rounded-2xl bg-stone-50 border border-stone-200/80 grid grid-cols-2 gap-2 text-xs">
                <div>
                  <span className="text-[10px] text-stone-400 uppercase font-semibold">Ward Boundary</span>
                  <p className="font-bold text-stone-800">{activeTree.wardName || activeTree.wardNumber || 'Central Zone'}</p>
                </div>
                <div>
                  <span className="text-[10px] text-stone-400 uppercase font-semibold">AI Confidence</span>
                  <p className="font-mono font-bold text-emerald-700">
                    {activeTree.aiConfidence ? `${Math.round(activeTree.aiConfidence * 100)}%` : '92%'}
                  </p>
                </div>
              </div>

              <PriorityScore
                score={activeTree.priorityScore || 50}
                level={activeTree.priorityLevel}
                size="sm"
              />
            </div>

            {/* Bottom Actions */}
            <div className="pt-4 border-t border-stone-100 space-y-2">
              <Button
                variant="primary"
                size="sm"
                className="w-full"
                onClick={() => onSelectTree?.(activeTree.id)}
                rightIcon={<ArrowRight className="w-3.5 h-3.5" />}
              >
                Inspect Digital Passport
              </Button>
            </div>

          </div>
        )}

      </div>

    </div>
  );
};
