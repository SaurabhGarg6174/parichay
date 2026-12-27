'use client';

import { t } from '@/lib/i18n';
import PolicyPage from '@/components/PolicyPage';
import { BUSINESS } from '@/lib/business';

export default function RefundPage() {
    return (
        <PolicyPage title={t('Refunds and cancellation')}>
            <h2>{t('Membership fees')}</h2>
            <p>{t('Membership is a digital service that starts as soon as payment succeeds. Fees are not refunded once membership is active, including if you stop using it or find a match early.')}</p>
            <h2>{t('When we do refund')}</h2>
            <ul>
                <li>{t('You were charged more than once for the same membership.')}</li>
                <li>{t('Money was taken but your membership was not activated, and we cannot activate it.')}</li>
            </ul>
            <p>{t('Approved refunds go back to the original payment method, usually within 5 to 7 working days.')}</p>
            <h2>{t('Cancellation')}</h2>
            <p>{t('Memberships do not renew automatically, so there is nothing to cancel. Yours simply ends on its expiry date.')}</p>
            <h2>{t('How to ask')}</h2>
            <p>{t('Write to')}{' '}<a href={`mailto:${BUSINESS.email}`} className="text-primary">{BUSINESS.email}</a>{' '}{t('or call +91')}{' '}{BUSINESS.phone}{' '}{t('within 7 days of the charge, with your registered email and payment reference.')}</p>
        </PolicyPage>
    );
}
