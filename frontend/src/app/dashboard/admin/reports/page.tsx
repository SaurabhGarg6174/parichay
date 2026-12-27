'use client';

import { locale, t } from '@/lib/i18n';

import { useCallback, useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import api from '@/lib/api';
import { useAuth } from '@/context/AuthContext';
import { useToast } from '@/context/ToastContext';
import { usePending } from '@/lib/usePending';
import { REPORT_REASONS } from '@/components/ReportBlock';
import Modal from '@/components/Modal';

interface Report {
    id: number;
    reason: string;
    details?: string;
    profileId: number;
    profileName: string;
    profileStatus: string;
    reportedBy: string;
    createdAt: string;
}

const TABS = [['OPEN', 'Open'], ['RESOLVED', 'Resolved'], ['DISMISSED', 'Dismissed']] as const;
const button = 'rounded-lg border border-border-strong bg-surface px-3.5 py-2 text-[13px] font-semibold text-foreground hover:bg-surface-hover';

export default function AdminReportsPage() {
    const { user, loading: authLoading } = useAuth();
    const router = useRouter();
    const { showToast } = useToast();
    const pending = usePending();
    const [status, setStatus] = useState<string>('OPEN');
    const [reports, setReports] = useState<Report[]>([]);
    const [loading, setLoading] = useState(true);
    const [confirm, setConfirm] = useState<Report | null>(null);
    const isAdmin = !!user?.roles.includes('ADMIN');

    useEffect(() => {
        if (!authLoading && !isAdmin) router.push('/dashboard');
    }, [authLoading, isAdmin, router]);

    const load = useCallback(async () => {
        setLoading(true);
        try {
            const res = await api.get(`/admin/reports?status=${status}`);
            setReports(res.data?.data || []);
        } catch {
            showToast(t('Failed to load reports'), 'error');
        } finally {
            setLoading(false);
        }
    }, [status, showToast]);

    useEffect(() => {
        if (isAdmin) load();
    }, [isAdmin, load]);

    const handle = (id: number, action: string) => pending.run(`report-${id}`, async () => {
        try {
            await api.patch(`/admin/reports/${id}`, { action });
            setConfirm(null);
            showToast(t('Report updated'), 'success');
            await load();
        } catch (error: any) {
            showToast(t(error.response?.data?.message || 'Could not update the report'), 'error');
        }
    });

    return (
        <div className="space-y-5">
            <header>
                <h1 className="text-[21px] font-semibold tracking-tight text-foreground">{t('Reports')}</h1>
                <p className="mt-0.5 text-[13px] text-muted-foreground">{t('Profiles that members have complained about.')}</p>
            </header>

            <div className="flex w-fit items-center gap-0.5 rounded-lg border border-border bg-surface-muted p-0.5">
                {TABS.map(([value, label]) => (
                    <button
                        key={value}
                        onClick={() => setStatus(value)}
                        className={`rounded-md px-3.5 py-1.5 text-[13px] font-semibold ${status === value ? 'bg-surface text-foreground shadow-card' : 'text-muted-foreground'}`}
                    >
                        {t(label)}
                    </button>
                ))}
            </div>

            {loading ? (
                <p className="text-[13px] text-muted-foreground">{t('Loading…')}</p>
            ) : reports.length === 0 ? (
                <div className="rounded-xl border border-border bg-surface px-6 py-12 text-center text-[13px] text-muted-foreground shadow-card">{t('No reports here.')}</div>
            ) : (
                <ul className="space-y-3">
                    {reports.map((r) => (
                        <li key={r.id} className="rounded-xl border border-border bg-surface p-5 shadow-card">
                            <div className="flex flex-wrap items-center justify-between gap-2">
                                <h2 className="text-[15px] font-semibold text-foreground">{r.profileName}</h2>
                                <span className="rounded-full bg-surface-muted px-2.5 py-0.5 text-[11.5px] font-semibold text-muted-foreground">{t('Profile status: {status}', { status: t(r.profileStatus.charAt(0) + r.profileStatus.slice(1).toLowerCase()) })}
                                </span>
                            </div>
                            <p className="mt-2 text-[13px] font-semibold text-danger">{t(REPORT_REASONS[r.reason] || r.reason)}</p>
                            {r.details && <p className="mt-1 break-words text-[13px] text-foreground">{r.details}</p>}
                            <p className="mt-2 break-all text-[12px] text-faint">{t('Reported by {email} on {date}', { email: r.reportedBy, date: new Date(r.createdAt).toLocaleDateString(locale()) })}
                            </p>
                            {status === 'OPEN' && (
                                <div className="mt-3 flex flex-wrap gap-2">
                                    <button className={button} disabled={pending.isPending(`report-${r.id}`)} onClick={() => handle(r.id, 'RESOLVE')}>{t('Mark resolved')}</button>
                                    <button className={button} disabled={pending.isPending(`report-${r.id}`)} onClick={() => handle(r.id, 'DISMISS')}>{t('Dismiss')}</button>
                                    <button className={`${button} text-danger`} disabled={pending.isPending(`report-${r.id}`)} onClick={() => setConfirm(r)}>{t('Deactivate profile')}</button>
                                </div>
                            )}
                        </li>
                    ))}
                </ul>
            )}

            <Modal
                isOpen={!!confirm}
                onClose={() => setConfirm(null)}
                title={t('Deactivate profile')}
                footer={
                    <>
                        <button className={button} onClick={() => setConfirm(null)}>{t('Cancel')}</button>
                        <button
                            className="rounded-lg bg-danger px-4 py-2 text-[13px] font-semibold text-white"
                            disabled={!!confirm && pending.isPending(`report-${confirm.id}`)}
                            onClick={() => confirm && handle(confirm.id, 'DEACTIVATE')}
                        >{t('Deactivate')}</button>
                    </>
                }
            >
                <p className="text-[13.5px] text-muted-foreground">
                    {t('{name} will disappear from matches. You can reactivate the profile from Review Profiles.', { name: confirm?.profileName || '' })}</p>
            </Modal>
        </div>
    );
}
