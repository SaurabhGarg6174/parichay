'use client';

import { t } from '@/lib/i18n';

import { useCallback, useEffect, useState } from 'react';
import api from '@/lib/api';
import { useToast } from '@/context/ToastContext';
import { usePending } from '@/lib/usePending';

export type InterestStatus = 'PENDING' | 'ACCEPTED' | 'DECLINED';

export interface InterestItem {
    id: number;
    status: InterestStatus;
    createdAt: string;
    profile: {
        id: number;
        fullName: string;
        familyCity?: string;
        photoUrl?: string | null;
        contactNumber: string;
    };
}

export function useInterests() {
    const { showToast } = useToast();
    const [received, setReceived] = useState<InterestItem[]>([]);
    const [sent, setSent] = useState<InterestItem[]>([]);
    const [loading, setLoading] = useState(true);

    const reload = useCallback(async () => {
        try {
            const res = await api.get('/profiles/interests');
            setReceived(res.data?.data?.received || []);
            setSent(res.data?.data?.sent || []);
        } catch {
            showToast(t('Failed to load interests'), 'error');
        } finally {
            setLoading(false);
        }
    }, [showToast]);

    useEffect(() => {
        reload();
    }, [reload]);

    const pending = usePending();

    const attempt = async (request: () => Promise<unknown>) => {
        try {
            await request();
            await reload();
            return true;
        } catch (error: any) {
            showToast(t(error.response?.data?.message || 'Something went wrong'), 'error');
            return false;
        }
    };

    const send = (profileId: number) =>
        pending.run(`send-${profileId}`, () => attempt(() => api.post(`/profiles/${profileId}/interest`)));

    const respond = (interestId: number, status: InterestStatus) =>
        pending.run(`respond-${interestId}`, () =>
            attempt(() => api.patch(`/profiles/interests/${interestId}`, { status })));

    const isSending = (profileId: number) => pending.isPending(`send-${profileId}`);
    const isResponding = (interestId: number) => pending.isPending(`respond-${interestId}`);

    return { received, sent, loading, send, respond, isSending, isResponding };
}
