'use client';

import { locale, t } from '@/lib/i18n';

import { Dispatch, SetStateAction } from 'react';
import Link from 'next/link';
import { X } from 'lucide-react';
import api from '@/lib/api';
import { useToast } from '@/context/ToastContext';
import { usePending } from '@/lib/usePending';

export interface NotificationItem {
    id: number;
    title: string;
    message: string;
    link: string;
    seen: boolean;
    createdAt: string;
}

/** Fired after notifications are removed, so the bell recounts. */
export const CHANGED_EVENT = 'notifications-changed';

/** Removing one notification, or all of them. */
export function useNotificationActions(setItems: Dispatch<SetStateAction<NotificationItem[]>>) {
    const { showToast } = useToast();
    const pending = usePending();

    const run = (key: string, request: () => Promise<unknown>, keep: (item: NotificationItem) => boolean) =>
        pending.run(key, async () => {
            try {
                await request();
                setItems((prev) => prev.filter(keep));
                window.dispatchEvent(new Event(CHANGED_EVENT));
            } catch {
                showToast(t('Could not remove notifications'), 'error');
            }
        });

    return {
        dismiss: (id: number) => run(`remove-${id}`, () => api.delete(`/notifications/${id}`), (i) => i.id !== id),
        clearAll: () => run('clear', () => api.delete('/notifications'), () => false),
        clearing: pending.isPending('clear'),
    };
}

export default function NotificationList({ items, onDismiss }: { items: NotificationItem[]; onDismiss: (id: number) => void }) {
    return (
        <ul className="divide-y divide-border">
            {items.map((item) => (
                <li key={item.id} className="flex items-start gap-1 pr-2 transition-colors hover:bg-surface-hover">
                    <Link href={item.link} className="block min-w-0 flex-1 py-3 pl-5 pr-1">
                        <p className="flex items-center gap-2 text-[13px] font-semibold text-foreground">
                            {!item.seen && <span className="h-1.5 w-1.5 shrink-0 rounded-full bg-primary" aria-label={t('New')} />}
                            {t(item.title)}
                        </p>
                        <p className="mt-0.5 text-[12.5px] text-muted-foreground">{t(item.message)}</p>
                        <p className="mt-1 text-[11.5px] text-faint">
                            {new Date(item.createdAt).toLocaleString(locale(), { day: 'numeric', month: 'short', hour: 'numeric', minute: '2-digit' })}
                        </p>
                    </Link>
                    <button
                        type="button"
                        onClick={() => onDismiss(item.id)}
                        className="mt-2 flex h-8 w-8 shrink-0 items-center justify-center rounded-lg text-faint hover:bg-surface-muted hover:text-danger"
                        aria-label={t('Remove notification: {title}', { title: t(item.title) })}
                    >
                        <X className="h-4 w-4" aria-hidden />
                    </button>
                </li>
            ))}
        </ul>
    );
}
