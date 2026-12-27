'use client';

import { useEffect, useState } from 'react';
import api from '@/lib/api';
import { useToast } from '@/context/ToastContext';
import { usePending } from '@/lib/usePending';

interface Blocked {
    profileId: number;
    fullName: string;
    familyCity?: string;
}

/** Shown only to members who have blocked someone. */
export default function BlockedList() {
    const [items, setItems] = useState<Blocked[]>([]);
    const { showToast } = useToast();
    const pending = usePending();

    useEffect(() => {
        api.get('/profiles/blocks').then((res) => setItems(res.data?.data || [])).catch(() => {});
    }, []);

    if (items.length === 0) return null;

    const unblock = (id: number) => pending.run(`unblock-${id}`, async () => {
        try {
            await api.delete(`/profiles/${id}/block`);
            setItems((prev) => prev.filter((i) => i.profileId !== id));
            showToast('Profile unblocked', 'success');
        } catch {
            showToast('Could not unblock', 'error');
        }
    });

    return (
        <div className="rounded-xl border border-border bg-surface shadow-card">
            <div className="border-b border-border px-5 py-3.5">
                <h3 className="text-sm font-semibold text-foreground">Blocked profiles</h3>
            </div>
            <ul className="divide-y divide-border px-5">
                {items.map((item) => (
                    <li key={item.profileId} className="flex items-center justify-between gap-3 py-2.5">
                        <span className="min-w-0 truncate text-[13px] font-medium text-foreground">{item.fullName}</span>
                        <button
                            type="button"
                            onClick={() => unblock(item.profileId)}
                            disabled={pending.isPending(`unblock-${item.profileId}`)}
                            className="rounded-lg border border-border-strong px-3 py-1.5 text-xs font-semibold text-foreground hover:bg-surface-hover"
                        >
                            Unblock
                        </button>
                    </li>
                ))}
            </ul>
        </div>
    );
}
