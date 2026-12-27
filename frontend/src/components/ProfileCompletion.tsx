'use client';

import { t } from '@/lib/i18n';
import Link from 'next/link';

// Most useful first: the first few missing ones are suggested to the member.
// Fields with a preset value (manglik, spectacles, sibling counts) are left out.
const FIELDS: [key: string, label: string, weight: number][] = [
    ['photoUrl', 'photo', 4],
    ['education', 'education', 2],
    ['occupation', 'occupation', 2],
    ['familyCity', 'city', 2],
    ['height', 'height', 2],
    ['maritalStatus', 'marital status', 1],
    ['gender', 'gender', 1],
    ['dob', 'date of birth', 1],
    ['gotra', 'gotra', 1],
    ['fatherName', "father's name", 1],
    ['fatherOccupation', "father's occupation", 1],
    ['motherName', "mother's name", 1],
    ['motherOccupation', "mother's occupation", 1],
    ['monthlyIncome', 'monthly income', 1],
    ['birthPlace', 'birth place', 1],
    ['birthTime', 'birth time', 1],
    ['familyAddress', 'family address', 1],
    ['familyState', 'state', 1],
    ['complexion', 'complexion', 1],
    ['weight', 'weight', 1],
];

export default function ProfileCompletion({ data, showLink = false }: { data: object; showLink?: boolean }) {
    const values = data as Record<string, unknown>;
    const missing = FIELDS.filter(([key]) => !values[key]);
    if (missing.length === 0) return null;

    const total = FIELDS.reduce((sum, [, , weight]) => sum + weight, 0);
    const percent = Math.round(100 * (1 - missing.reduce((sum, [, , weight]) => sum + weight, 0) / total));

    return (
        <div className="rounded-xl border border-border bg-surface p-5 shadow-card">
            <div className="flex items-baseline justify-between gap-3">
                <h3 className="text-sm font-semibold text-foreground">{t('Profile {percent}% complete', { percent })}</h3>
                {showLink && (
                    <Link href="/dashboard/profile" className="text-[12.5px] font-semibold text-primary hover:underline">{t('Complete it')}</Link>
                )}
            </div>
            <div
                className="mt-3 h-2 overflow-hidden rounded-full bg-surface-muted"
                role="progressbar"
                aria-label={t('Profile completion')}
                aria-valuenow={percent}
                aria-valuemin={0}
                aria-valuemax={100}
            >
                <div className="h-full rounded-full bg-primary transition-all" style={{ width: `${percent}%` }} />
            </div>
            <p className="mt-2.5 text-[12.5px] text-muted-foreground">
                {t(missing.length > 3 ? 'Add your {fields} and {count} more.' : 'Add your {fields}.', {
                    fields: missing.slice(0, 3).map(([, label]) => t(label)).join(', '),
                    count: missing.length - 3,
                })}
            </p>
        </div>
    );
}
