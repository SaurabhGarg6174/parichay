'use client';

import { t } from '@/lib/i18n';
import PolicyPage from '@/components/PolicyPage';
import { BUSINESS } from '@/lib/business';

export default function PrivacyPage() {
    return (
        <PolicyPage title={t('Privacy policy')}>
            <p>{t('This explains what {name}, run by {owner}, does with your information.', { name: BUSINESS.name, owner: BUSINESS.owner })}</p>
            <h2>{t('What we collect')}</h2>
            <ul>
                <li>{t('Account: name, email address and password (stored only in scrambled, one-way form).')}</li>
                <li>{t('Bio-data you enter: personal, family, education, work and income details, contact number, address and photos.')}</li>
                <li>{t('Payments: amount, date and Razorpay reference numbers. Card and UPI details go to Razorpay, not to us.')}</li>
                <li>{t('Activity: shortlists, interests, photo requests, blocks and reports.')}</li>
            </ul>
            <h2>{t('Who sees it')}</h2>
            <ul>
                <li>{t('Active members see your bio-data, including contact number and address.')}</li>
                <li>{t('Others, including visitors who are not signed in, can get a limited listing with your name, photo, age details, gotra, city, education and work. Contact number, address and parents\' names are hidden.')}</li>
                <li>{t('If you make your photo private, it is shown only to members you approve.')}</li>
                <li>{t('Our administrators see profiles and reports to run the service.')}</li>
            </ul>
            <h2>{t('Sharing')}</h2>
            <p>{t('Companies that help us run the service, such as hosting, email and payment providers, process data for us. We do not sell your information.')}</p>
            <h2>{t('Your choices')}</h2>
            <p>{t('You can edit your bio-data any time. To get a copy of your data or delete your account, write to')}{' '}<a href={`mailto:${BUSINESS.email}`} className="text-primary">{BUSINESS.email}</a>{t('. We keep payment records as long as the law requires.')}</p>
            <h2>{t('Complaints')}</h2>
            <p>{t('{owner}, {address}. Phone +91 {phone}, email {email}.', { owner: BUSINESS.owner, address: BUSINESS.address, phone: BUSINESS.phone, email: BUSINESS.email })}</p>
        </PolicyPage>
    );
}
