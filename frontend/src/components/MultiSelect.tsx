'use client';

import { t } from '@/lib/i18n';

import { useEffect, useRef, useState } from 'react';
import { ChevronDown } from 'lucide-react';

interface Props {
    label: string;
    options: string[];
    selected: string[];
    onChange: (next: string[]) => void;
}

export default function MultiSelect({ label, options, selected, onChange }: Props) {
    const [open, setOpen] = useState(false);
    const box = useRef<HTMLDivElement>(null);

    useEffect(() => {
        if (!open) return;
        const close = (e: MouseEvent | KeyboardEvent) => {
            if (e instanceof KeyboardEvent ? e.key === 'Escape' : !box.current?.contains(e.target as Node)) setOpen(false);
        };
        document.addEventListener('mousedown', close);
        document.addEventListener('keydown', close);
        return () => {
            document.removeEventListener('mousedown', close);
            document.removeEventListener('keydown', close);
        };
    }, [open]);

    const toggle = (value: string) =>
        onChange(selected.includes(value) ? selected.filter((v) => v !== value) : [...selected, value]);

    const summary = selected.length === 0 ? t('Any') : selected.length === 1 ? t(selected[0]) : t('{count} selected', { count: selected.length });

    return (
        <div ref={box} className="relative">
            <span className="mb-1.5 block text-[12.5px] font-semibold text-foreground">{t(label)}</span>
            <button
                type="button"
                onClick={() => setOpen(!open)}
                aria-expanded={open}
                aria-label={`${t(label)}: ${summary}`}
                className="flex w-full items-center justify-between gap-2 rounded-lg border border-border-strong bg-surface px-3 py-2 text-left text-[13.5px] text-foreground"
            >
                <span className="truncate">{summary}</span>
                <ChevronDown className="h-4 w-4 shrink-0 text-faint" aria-hidden />
            </button>
            {open && (
                <div role="group" aria-label={t(label)} className="absolute z-30 mt-1 max-h-60 w-full overflow-y-auto rounded-lg border border-border-strong bg-surface py-1 shadow-lifted">
                    {options.length === 0 && <p className="px-3 py-2 text-[13px] text-faint">{t('No options')}</p>}
                    {options.map((option) => (
                        <label key={option} className="flex cursor-pointer items-center gap-2.5 px-3 py-2 text-[13px] text-foreground hover:bg-surface-hover">
                            <input type="checkbox" checked={selected.includes(option)} onChange={() => toggle(option)} className="h-4 w-4 accent-[var(--primary)]" />
                            {t(option)}
                        </label>
                    ))}
                </div>
            )}
        </div>
    );
}
