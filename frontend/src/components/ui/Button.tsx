import React from 'react';
import { clsx } from 'clsx';
import { Loader2 } from 'lucide-react';

export interface ButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: 'primary' | 'secondary' | 'outline' | 'ghost' | 'danger' | 'warm';
  size?: 'sm' | 'md' | 'lg';
  isLoading?: boolean;
  leftIcon?: React.ReactNode;
  rightIcon?: React.ReactNode;
}

export const Button = React.forwardRef<HTMLButtonElement, ButtonProps>((
  {
    children,
    className,
    variant = 'primary',
    size = 'md',
    isLoading = false,
    disabled,
    leftIcon,
    rightIcon,
    ...props
  },
  ref
) => {
  const baseStyles = 'inline-flex items-center justify-center font-medium rounded-xl transition-all duration-200 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-offset-2 disabled:opacity-50 disabled:pointer-events-none active:scale-[0.98] select-none';
  
  const variants = {
    primary: 'bg-forest-800 text-forest-50 hover:bg-forest-900 shadow-sm hover:shadow focus-visible:ring-forest-700 active:bg-forest-950',
    secondary: 'bg-stone-200/80 text-stone-800 hover:bg-stone-300/80 focus-visible:ring-stone-400',
    outline: 'border border-stone-300 text-stone-700 bg-white/80 hover:bg-stone-50/90 shadow-sm hover:border-stone-400 focus-visible:ring-stone-400',
    ghost: 'text-stone-700 hover:bg-stone-100/80 focus-visible:ring-stone-400',
    danger: 'bg-rose-700 text-white hover:bg-rose-800 shadow-sm focus-visible:ring-rose-600',
    warm: 'bg-amber-600 text-white hover:bg-amber-700 shadow-sm focus-visible:ring-amber-500',
  };

  const sizes = {
    sm: 'text-xs px-3 py-1.5 gap-1.5 h-8',
    md: 'text-sm px-4 py-2.5 gap-2 h-10',
    lg: 'text-base px-6 py-3.5 gap-2.5 h-12',
  };

  return (
    <button
      ref={ref}
      disabled={disabled || isLoading}
      className={clsx(baseStyles, variants[variant], sizes[size], className)}
      {...props}
    >
      {isLoading ? (
        <Loader2 className="w-4 h-4 animate-spin text-current" />
      ) : (
        leftIcon && <span className="shrink-0">{leftIcon}</span>
      )}
      <span>{children}</span>
      {!isLoading && rightIcon && <span className="shrink-0">{rightIcon}</span>}
    </button>
  );
});

Button.displayName = 'Button';
