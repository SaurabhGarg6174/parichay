'use client';

import { t } from '@/lib/i18n';
import PolicyPage from '@/components/PolicyPage';
import { BUSINESS } from '@/lib/business';

export default function TermsPage() {
    return (
        <PolicyPage title={t('Terms of use')}>
            <p>{t('{name} is a matrimonial service for the Aggarwal community, run by {owner}, {address}. By creating an account you agree to these terms.', { name: BUSINESS.name, owner: BUSINESS.owner, address: BUSINESS.address })}</p>
            <h2>{t('Who can join')}</h2>
            <p>{t('You must be legally old enough to marry in India and free to marry. A parent or relative may create a profile with the consent of the person it describes.')}</p>
            <h2>{t('Your profile')}</h2>
            <ul>
                <li>{t('Give true information and only photos you have the right to use.')}</li>
                <li>{t('Keep your password private. You are responsible for what happens under your account.')}</li>
                <li>{t('Do not ask other members for money or dowry, harass anyone, or use their details for any purpose other than marriage.')}</li>
            </ul>
            <h2>{t('Checks and moderation')}</h2>
            <p>{t('We may review, deactivate or remove profiles that break these terms or are reported. A review by us is not a guarantee that a profile is accurate. Please verify a person and their family yourselves before making any decision.')}</p>
            <h2>{t('Membership')}</h2>
            <p>{t('Paid membership unlocks contact details and sending interests for the period you buy. Prices are shown on the membership page. See our')}{' '}<a href="/refund" className="text-primary">{t('refund policy')}</a>.</p>
            <h2>{t('Liability')}</h2>
            <p>{t('We introduce families; we are not a party to any meeting, engagement or marriage, and are not responsible for the conduct of members.')}</p>
            <h2>{t('Changes and disputes')}</h2>
            <p>{t('We may update these terms and will change the date above. Indian law applies, and courts in Panchkula have jurisdiction.')}</p>
        </PolicyPage>
    );
}
