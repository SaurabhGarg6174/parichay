'use client';

import { t } from '@/lib/i18n';
import PolicyPage from '@/components/PolicyPage';
import { BUSINESS } from '@/lib/business';

export default function ContactPage() {
    return (
        <PolicyPage title={t('Contact us')}>
            <p>{t('Write or call for help with your profile, membership, payments, reports or deleting your account.')}</p>
            <h2>{t('Phone')}</h2>
            <p><a href={`tel:+91${BUSINESS.phone}`} className="font-semibold text-primary">+91 {BUSINESS.phone}</a></p>
            <h2>{t('Email')}</h2>
            <p><a href={`mailto:${BUSINESS.email}`} className="font-semibold text-primary">{BUSINESS.email}</a></p>
            <h2>{t('Address')}</h2>
            <p>{BUSINESS.address}</p>
            <h2>{t('Run by')}</h2>
            <p>{BUSINESS.owner}</p>
        </PolicyPage>
    );
}
