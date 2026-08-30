import React from 'react';
import { Trees, ShieldCheck, Github } from 'lucide-react';

export const Footer: React.FC = () => {
  return (
    <footer className="bg-stone-900 text-stone-400 text-xs border-t border-stone-800 mt-auto">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12 lg:py-16">
        <div className="grid grid-cols-1 md:grid-cols-4 gap-8">
          
          {/* Col 1 */}
          <div className="space-y-3 md:col-span-2">
            <div className="flex items-center gap-2 text-white">
              <div className="w-8 h-8 rounded-xl bg-forest-700 flex items-center justify-center text-forest-100">
                <Trees className="w-4 h-4" />
              </div>
              <span className="font-display font-bold text-base tracking-tight">EcoWardOS</span>
            </div>
            <p className="text-stone-400 text-xs max-w-md leading-relaxed">
              Open-source civic environmental intelligence platform combining botanical computer vision, PostGIS spatial triage, and human-in-the-loop municipal workflows to protect urban greenery.
            </p>
            <div className="flex items-center gap-3 pt-2 text-stone-300">
              <span className="inline-flex items-center gap-1 bg-stone-800 px-2.5 py-1 rounded-lg text-[11px] font-mono border border-stone-700">
                <ShieldCheck className="w-3.5 h-3.5 text-emerald-400" />
                <span>Responsible AI Assurance</span>
              </span>
              <span className="inline-flex items-center gap-1 bg-stone-800 px-2.5 py-1 rounded-lg text-[11px] font-mono border border-stone-700">
                <span>PostgreSQL 16 • PostGIS 3.4</span>
              </span>
            </div>
          </div>

          {/* Col 2: Architecture */}
          <div className="space-y-2">
            <h4 className="font-bold text-white uppercase tracking-wider text-[11px]">System Architecture</h4>
            <ul className="space-y-1.5 text-stone-400">
              <li>Spring Boot 3.3 Modular Backend</li>
              <li>FastAPI PyTorch ML Microservice</li>
              <li>PostGIS Geospatial Engine</li>
              <li>Deterministic Priority Engine</li>
              <li>React 18 Accessible SPA</li>
            </ul>
          </div>

          {/* Col 3: Civic Tech */}
          <div className="space-y-2">
            <h4 className="font-bold text-white uppercase tracking-wider text-[11px]">Civic Responsibility</h4>
            <p className="text-stone-400 leading-relaxed">
              Designed according to GOV.UK civic tech standards and ethical AI decision support guidelines. Not a substitute for certified on-site arborist inspections.
            </p>
            <div className="pt-2">
              <a
                href="https://github.com/EcoWardOS/EcoWardOS"
                target="_blank"
                rel="noreferrer"
                className="inline-flex items-center gap-1 text-emerald-400 hover:text-emerald-300 font-medium"
              >
                <Github className="w-3.5 h-3.5" />
                <span>GitHub Repository & Docs</span>
              </a>
            </div>
          </div>

        </div>

        <div className="mt-12 pt-6 border-t border-stone-800 flex flex-col sm:flex-row items-center justify-between gap-4 text-stone-500 text-[11px]">
          <p>© 2026 EcoWardOS Contributors. Open-source under MIT License.</p>
          <div className="flex items-center gap-4">
            <span>Urban Ecology + Civic Tech</span>
            <span>•</span>
            <span>Version 1.0.0 Portfolio Release</span>
          </div>
        </div>
      </div>
    </footer>
  );
};
