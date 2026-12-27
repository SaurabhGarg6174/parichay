'use client';

import { t } from '@/lib/i18n';

import { useEffect, useState } from 'react';
import api from '@/lib/api';
import NotificationList, { NotificationItem, useNotificationActions } from '@/components/NotificationList';
import { SEEN_EVENT } from '@/components/NotificationBell';
import { useToast } from '@/context/ToastContext';

export default function NotificationsPage() {
    const { showToast } = useToast();
    const [items, setItems] = useState<NotificationItem[]>([]);
    const [loading, setLoading] = useState(true);
    const { dismiss, clearAll, clearing } = useNotificationActions(setItems);

    useEffect(() => {
        const load = async () => {
            try {
                const res = await api.get('/notifications');
                setItems(res.data?.data?.items || []);
                if (res.data?.data?.unread) {
                    await api.post('/notifications/seen');
                    window.dispatchEvent(new Event(SEEN_EVENT));
                }
            } catch {
                showToast(t('Failed to load notifications'), 'error');
            } finally {
                setLoading(false);
            }
        };
        load();
    }, [showToast]);

    return (
        <div className="space-y-5">
            <div className="flex items-center justify-between gap-3">
                <h1 className="text-[21px] font-semibold tracking-tight text-foreground">{t('Notifications')}</h1>
                {items.length > 0 && (
                    <button
                        type="button"
                        onClick={clearAll}
                        disabled={clearing}
                        className="rounded-lg border border-border-strong bg-surface px-3.5 py-2 text-[13px] font-semibold text-foreground hover:bg-surface-hover"
                    >
                        {clearing ? t('Clearing…') : t('Clear all')}
                    </button>
                )}
            </div>
            <div className="rounded-xl border border-border bg-surface shadow-card">
                {loading ? (
                    <p className="px-5 py-4 text-[13px] text-muted-foreground">{t('Loading…')}</p>
                ) : items.length === 0 ? (
                    <p className="px-5 py-4 text-[13px] text-muted-foreground">{t('Nothing yet.')}</p>
                ) : (
                    <NotificationList items={items} onDismiss={dismiss} />
                )}
            </div>
        </div>
    );
}
