import { HINDI, HINDI_PATTERNS } from './hindi';

export type Lang = 'en' | 'hi';

let current: Lang = 'en';

/** Set by LanguageProvider, which redraws the page afterwards. The server always renders English. */
export const setCurrentLang = (lang: Lang) => {
    current = lang;
};

export const locale = () => (current === 'hi' ? 'hi-IN' : 'en-IN');

/**
 * The English text is the key, so anything without a translation still reads correctly.
 * Placeholders look like {name}. Sentences built by the server are matched by pattern.
 */
export function t(text: string, values?: Record<string, string | number>): string {
    let out = text;
    if (current === 'hi' && typeof text === 'string') {
        out = HINDI[text] ?? text;
        if (out === text) {
            for (const [pattern, replacement] of HINDI_PATTERNS) {
                if (pattern.test(text)) {
                    out = text.replace(pattern, replacement);
                    break;
                }
            }
        }
    }
    return values ? out.replace(/\{(\w+)\}/g, (match, key) => String(values[key] ?? match)) : out;
}
