import React from 'react';
import { Trees, ArrowRight } from 'lucide-react';
import { Button } from './Button';

interface EmptyStateProps {
  title: string;
  description: string;
  actionLabel?: string;
  onAction?: () => void;
  icon?: React.ReactNode;
}

export const EmptyState: React.FC<EmptyStateProps> = ({
  title,
  description,
  actionLabel,
  onAction,
  icon,
}) => {
  return (
    <div className="text-center py-16 px-6 max-w-md mx-auto flex flex-col items-center">
      <div className="w-14 h-14 rounded-2xl bg-forest-50 text-forest-700 border border-forest-200/80 flex items-center justify-center mb-4 shadow-sm">
        {icon || <Trees className="w-7 h-7" />}
      </div>
      <h3 className="text-base font-bold text-stone-900 tracking-tight">{title}</h3>
      <p className="text-xs text-stone-500 mt-2 leading-relaxed">{description}</p>
      {actionLabel && onAction && (
        <div className="mt-6">
          <Button variant="primary" size="sm" onClick={onAction} rightIcon={<ArrowRight className="w-3.5 h-3.5" />}>
            {actionLabel}
          </Button>
        </div>
      )}
    </div>
  );
};
