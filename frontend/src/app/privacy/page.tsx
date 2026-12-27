import type { Metadata } from 'next';
import PolicyPage from '@/components/PolicyPage';
import { BUSINESS } from '@/lib/business';

export const metadata: Metadata = { title: 'Privacy policy - Parichay' };

export default function PrivacyPage() {
    return (
        <PolicyPage title="Privacy policy">
            <p>This explains what {BUSINESS.name}, run by {BUSINESS.owner}, does with your information.</p>
            <h2>What we collect</h2>
            <ul>
                <li>Account: name, email address and password (stored only in scrambled, one-way form).</li>
                <li>Bio-data you enter: personal, family, education, work and income details, contact number, address and photos.</li>
                <li>Payments: amount, date and Razorpay reference numbers. Card and UPI details go to Razorpay, not to us.</li>
                <li>Activity: shortlists, interests, photo requests, blocks and reports.</li>
            </ul>
            <h2>Who sees it</h2>
            <ul>
                <li>Active members see your bio-data, including contact number and address.</li>
                <li>Others, including visitors who are not signed in, can get a limited listing with your name, photo, age details, gotra, city, education and work. Contact number, address and parents&apos; names are hidden.</li>
                <li>If you make your photo private, it is shown only to members you approve.</li>
                <li>Our administrators see profiles and reports to run the service.</li>
            </ul>
            <h2>Services we use</h2>
            <p>Vercel and Render (hosting), Aiven (database), Brevo (email) and Razorpay (payments) process data for us. We do not sell your information.</p>
            <h2>In your browser</h2>
            <p>We store a sign-in token and your theme choice in your browser. Razorpay may set its own cookies during payment.</p>
            <h2>Your choices</h2>
            <p>You can edit your bio-data any time. To get a copy of your data or delete your account, write to <a href={`mailto:${BUSINESS.email}`} className="text-primary">{BUSINESS.email}</a>. We keep payment records as long as the law requires.</p>
            <h2>Complaints</h2>
            <p>{BUSINESS.owner}, {BUSINESS.address}. Phone +91 {BUSINESS.phone}, email {BUSINESS.email}.</p>
        </PolicyPage>
    );
}
