import type { Metadata } from 'next';
import PolicyPage from '@/components/PolicyPage';
import { BUSINESS } from '@/lib/business';

export const metadata: Metadata = { title: 'Terms of use - Parichay' };

export default function TermsPage() {
    return (
        <PolicyPage title="Terms of use">
            <p>{BUSINESS.name} is a matrimonial service for the Aggarwal community, run by {BUSINESS.owner}, {BUSINESS.address}. By creating an account you agree to these terms.</p>
            <h2>Who can join</h2>
            <p>You must be legally old enough to marry in India (18 for women, 21 for men) and free to marry. A parent or relative may create a profile with the consent of the person it describes.</p>
            <h2>Your profile</h2>
            <ul>
                <li>Give true information and only photos you have the right to use.</li>
                <li>Keep your password private. You are responsible for what happens under your account.</li>
                <li>Do not ask other members for money or dowry, harass anyone, or use their details for any purpose other than marriage.</li>
            </ul>
            <h2>Checks and moderation</h2>
            <p>We may review, deactivate or remove profiles that break these terms or are reported. A review by us is not a guarantee that a profile is accurate. Please verify a person and their family yourselves before making any decision.</p>
            <h2>Membership</h2>
            <p>Paid membership unlocks contact details and sending interests for the period you buy. Prices are shown on the membership page. See our <a href="/refund" className="text-primary">refund policy</a>.</p>
            <h2>Liability</h2>
            <p>We introduce families; we are not a party to any meeting, engagement or marriage, and are not responsible for the conduct of members.</p>
            <h2>Changes and disputes</h2>
            <p>We may update these terms and will change the date above. Indian law applies, and courts in Panchkula have jurisdiction.</p>
        </PolicyPage>
    );
}
