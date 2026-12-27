'use client';

import { t } from '@/lib/i18n';

import { useState } from 'react';
import { useRouter } from 'next/navigation';
import { Ban, Flag } from 'lucide-react';
import api from '@/lib/api';
import Modal from '@/components/Modal';
import { useToast } from '@/context/ToastContext';
import { usePending } from '@/lib/usePending';

export const REPORT_REASONS: Record<string, string> = {
    FAKE_PROFILE: 'Fake profile or stolen identity',
    WRONG_INFORMATION: 'Wrong or misleading information',
    INAPPROPRIATE_PHOTO: 'Inappropriate photo',
    HARASSMENT: 'Harassment or abusive behaviour',
    ASKING_FOR_MONEY: 'Asking for money',
    DOWRY_DEMAND: 'Demanding dowry',
    ALREADY_MARRIED: 'Already married or engaged',
    OTHER: 'Other reason',
};

const secondary = 'flex items-center gap-2 rounded-lg border border-border-strong bg-surface px-3.5 py-2 text-[13px] font-semibold text-foreground hover:bg-surface-hover';
const primary = 'rounded-lg bg-primary px-4 py-2 text-[13px] font-semibold text-white hover:bg-primary-hover';

export default function ReportBlock({ profileId, name }: { profileId: number; name: string }) {
    const [dialog, setDialog] = useState<'report' | 'block' | null>(null);
    const [reason, setReason] = useState('');
    const [details, setDetails] = useState('');
    const [alsoBlock, setAlsoBlock] = useState(false);
    const { showToast } = useToast();
    const pending = usePending();
    const router = useRouter();

    const incomplete = !reason || (reason === 'OTHER' && !details.trim());

    const leave = (message: string) => {
        showToast(t(message), 'success');
        setDialog(null);
        router.replace('/dashboard/matches');
    };

    const report = () => pending.run('report', async () => {
        try {
            await api.post(`/profiles/${profileId}/report`, { reason, details, block: alsoBlock });
            if (alsoBlock) {
                leave('Report sent and profile blocked');
                return;
            }
            showToast(t('Report sent. Our team will review it.'), 'success');
            setDialog(null);
            setReason('');
            setDetails('');
        } catch (error: any) {
            showToast(t(error.response?.data?.message || 'Could not send the report'), 'error');
        }
    });

    const block = () => pending.run('block', async () => {
        try {
            await api.put(`/profiles/${profileId}/block`);
            leave('Profile blocked');
        } catch (error: any) {
            showToast(t(error.response?.data?.message || 'Could not block this profile'), 'error');
        }
    });

    return (
        <div className="flex flex-wrap justify-end gap-2">
            <button type="button" onClick={() => setDialog('report')} className={secondary}>
                <Flag className="h-4 w-4 text-muted-foreground" aria-hidden />{' '}{t('Report')}</button>
            <button type="button" onClick={() => setDialog('block')} className={`${secondary} text-danger`}>
                <Ban className="h-4 w-4" aria-hidden />{' '}{t('Block')}</button>

            <Modal
                isOpen={dialog === 'report'}
                onClose={() => setDialog(null)}
                title={t('Report {name}', { name })}
                footer={
                    <>
                        <button type="button" onClick={() => setDialog(null)} className={secondary}>{t('Cancel')}</button>
                        <button type="button" onClick={report} disabled={incomplete || pending.isPending('report')} className={primary}>
                            {pending.isPending('report') ? t('Sending…') : t('Send report')}
                        </button>
                    </>
                }
            >
                <fieldset className="space-y-1">
                    <legend className="mb-2 text-[13px] font-semibold text-foreground">{t('What is wrong?')}</legend>
                    {Object.entries(REPORT_REASONS).map(([value, label]) => (
                        <label key={value} className="flex cursor-pointer items-center gap-2.5 rounded-lg px-2 py-1.5 text-[13px] text-foreground hover:bg-surface-hover">
                            <input type="radio" name="reason" value={value} checked={reason === value} onChange={() => setReason(value)} className="h-4 w-4 accent-[var(--primary)]" />
                            {t(label)}
                        </label>
                    ))}
                </fieldset>
                <label className="mt-3 block text-[12.5px] font-semibold text-foreground">
                    {reason === 'OTHER' ? t('Describe the problem') : t('More details (optional)')}
                    <textarea
                        value={details}
                        onChange={(e) => setDetails(e.target.value)}
                        maxLength={1000}
                        rows={3}
                        className="mt-1.5 w-full rounded-lg border border-border-strong bg-surface px-3 py-2 text-[13.5px] font-normal text-foreground focus:border-primary focus:outline-none"
                    />
                </label>
                <label className="mt-3 flex cursor-pointer items-center gap-2.5 text-[13px] text-foreground">
                    <input type="checkbox" checked={alsoBlock} onChange={(e) => setAlsoBlock(e.target.checked)} className="h-4 w-4 accent-[var(--primary)]" />{t('Also block this profile')}</label>
            </Modal>

            <Modal
                isOpen={dialog === 'block'}
                onClose={() => setDialog(null)}
                title={t('Block {name}?', { name })}
                footer={
                    <>
                        <button type="button" onClick={() => setDialog(null)} className={secondary}>{t('Cancel')}</button>
                        <button type="button" onClick={block} disabled={pending.isPending('block')} className={primary}>
                            {pending.isPending('block') ? t('Blocking…') : t('Block profile')}
                        </button>
                    </>
                }
            >
                <p className="text-[13.5px] text-muted-foreground">{t('You will no longer see each other in matches, shortlists or interests. They are not told. You can unblock from My Bio-Data.')}</p>
            </Modal>
        </div>
    );
}
