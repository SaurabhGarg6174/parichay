'use client';

import { createContext, Fragment, useContext, useEffect, useState } from 'react';
import { Lang, setCurrentLang } from '@/lib/i18n';

const LanguageContext = createContext<{ lang: Lang; toggle: () => void }>({ lang: 'en', toggle: () => {} });

export function LanguageProvider({ children }: { children: React.ReactNode }) {
    // Starts in English to match the server's HTML, then applies the saved choice.
    const [lang, setLang] = useState<Lang>('en');

    useEffect(() => {
        if (localStorage.getItem('lang') === 'hi') setLang('hi');
    }, []);

    useEffect(() => {
        document.documentElement.lang = lang;
    }, [lang]);

    setCurrentLang(lang);

    const toggle = () => {
        const next: Lang = lang === 'en' ? 'hi' : 'en';
        localStorage.setItem('lang', next);
        setLang(next);
    };

    return (
        <LanguageContext.Provider value={{ lang, toggle }}>
            {/* The key redraws everything below in the new language. */}
            <Fragment key={lang}>{children}</Fragment>
        </LanguageContext.Provider>
    );
}

export function LanguageToggle() {
    const { lang, toggle } = useContext(LanguageContext);
    return (
        <button
            type="button"
            onClick={toggle}
            className="flex h-8 items-center justify-center rounded-lg border border-border-strong bg-surface px-2.5 text-[12.5px] font-semibold text-foreground hover:bg-surface-hover"
            aria-label={lang === 'en' ? 'हिन्दी में देखें' : 'View in English'}
        >
            {lang === 'en' ? 'हिन्दी' : 'English'}
        </button>
    );
}
