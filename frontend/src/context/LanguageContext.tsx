import React, { createContext, useContext, useEffect, useState, useCallback, useRef } from 'react';
import { EN_TO_KN, translateToKannada } from '../data/kannadaDictionary';

export type AppLanguage = 'EN' | 'KN';

const KEY_TRANSLATIONS: Record<string, { EN: string; KN: string }> = {
  'nav.recommendations': { EN: 'Recommendations', KN: EN_TO_KN['Recommendations'] },
  'nav.buyers': { EN: 'En-Route Buyers', KN: EN_TO_KN['En-Route Buyers'] },
  'nav.quality': { EN: 'AgriVision Quality', KN: EN_TO_KN['AgriVision Quality'] },
  'nav.marketPrices': { EN: 'Market Prices', KN: EN_TO_KN['Market Prices'] },
  'nav.priceTrends': { EN: 'Price Trends', KN: EN_TO_KN['Price Trends'] },
  'nav.schemesInsights': { EN: 'Schemes & Insights', KN: EN_TO_KN['Schemes & Insights'] },
  'nav.dashboard': { EN: 'Dashboard', KN: EN_TO_KN['Dashboard'] },
  'nav.admin': { EN: 'Admin', KN: EN_TO_KN['Admin'] },
  'nav.adminConsole': { EN: 'Admin Console', KN: EN_TO_KN['Admin Console'] },
  'nav.signIn': { EN: 'Sign In', KN: EN_TO_KN['Sign In'] },
  'nav.signOut': { EN: 'Sign Out', KN: EN_TO_KN['Sign Out'] },
  'nav.signInFull': { EN: 'Sign In to MandiWise', KN: EN_TO_KN['Sign In to MandiWise'] },
  'nav.loading': { EN: 'Loading MandiWise...', KN: EN_TO_KN['Loading MandiWise...'] },

  'market.badge': { EN: 'Real-Time Market Intelligence', KN: EN_TO_KN['Real-Time Market Intelligence'] },
  'market.title': { EN: 'Karnataka APMC Mandi Market Prices', KN: EN_TO_KN['Karnataka APMC Mandi Market Prices'] },
  'market.subtitle': {
    EN: 'Official modal prices, min-max spreads, and 3-tier freshness verification across Karnataka agricultural markets.',
    KN: EN_TO_KN['Official modal prices, min-max spreads, and 3-tier freshness verification across Karnataka agricultural markets.'],
  },
  'market.sourceBadge': { EN: 'Official AGMARKNET & data.gov.in Feeds', KN: EN_TO_KN['Official AGMARKNET & data.gov.in Feeds'] },
  'market.apmcMarkets': { EN: 'APMC Markets', KN: EN_TO_KN['APMC Markets'] },
  'market.active': { EN: 'Active', KN: EN_TO_KN['Active'] },
  'market.commodities': { EN: 'Commodities', KN: EN_TO_KN['Commodities'] },
  'market.crops': { EN: 'Crops', KN: EN_TO_KN['Crops'] },
  'market.latestFeed': { EN: 'Latest Feed', KN: EN_TO_KN['Latest Feed'] },
  'market.all': { EN: 'All', KN: EN_TO_KN['All'] },
  'market.reset': { EN: 'Reset', KN: EN_TO_KN['Reset'] },

  'admin.badge': { EN: 'PLATFORM ADMINISTRATION', KN: EN_TO_KN['PLATFORM ADMINISTRATION'] },
  'admin.title': { EN: 'Ingestion, Markets & Data Governance', KN: EN_TO_KN['Ingestion, Markets & Data Governance'] },
  'admin.syncBtn': { EN: 'Run Canonical Data Sync', KN: EN_TO_KN['Run Canonical Data Sync'] },
  'admin.syncingBtn': { EN: 'Syncing Market Data...', KN: EN_TO_KN['Syncing Market Data...'] },
};

interface LanguageContextType {
  lang: AppLanguage;
  setLang: (lang: AppLanguage) => void;
  toggleLang: () => void;
  t: (key: string, fallback?: string) => string;
}

const LanguageContext = createContext<LanguageContextType | undefined>(undefined);

const STORAGE_KEY = 'mandiwise_lang';
const SKIP_TAGS = new Set(['SCRIPT', 'STYLE', 'CODE', 'PRE', 'TEXTAREA']);

export const LanguageProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [lang, setLangState] = useState<AppLanguage>(() => {
    const saved = localStorage.getItem(STORAGE_KEY);
    return saved === 'KN' ? 'KN' : 'EN';
  });

  const originalTextMap = useRef(new WeakMap<Text, string>());
  const translatedNodes = useRef(new Set<Text>());
  const originalAttrMap = useRef(new WeakMap<Element, { placeholder?: string }>());
  const translatedAttrs = useRef(new Set<Element>());

  const restoreEnglish = useCallback(() => {
    translatedNodes.current.forEach((node) => {
      const orig = originalTextMap.current.get(node);
      if (orig !== undefined && node.isConnected) {
        node.nodeValue = orig;
      }
    });
    translatedNodes.current.clear();

    translatedAttrs.current.forEach((el) => {
      const orig = originalAttrMap.current.get(el);
      if (orig?.placeholder !== undefined && el.isConnected) {
        el.setAttribute('placeholder', orig.placeholder);
      }
    });
    translatedAttrs.current.clear();
  }, []);

  const applyKannadaToSubtree = useCallback((root: Node) => {
    const walker = document.createTreeWalker(root, NodeFilter.SHOW_TEXT);
    let current = walker.nextNode();
    while (current) {
      const textNode = current as Text;
      const parent = textNode.parentElement;
      if (parent && !SKIP_TAGS.has(parent.tagName)) {
        const raw = textNode.nodeValue || '';
        const sourceText = originalTextMap.current.get(textNode) ?? raw;
        const kn = translateToKannada(sourceText);
        if (kn && kn !== sourceText.trim()) {
          if (!originalTextMap.current.has(textNode)) {
            originalTextMap.current.set(textNode, raw);
          }
          const leading = raw.match(/^\s*/)?.[0] || '';
          const trailing = raw.match(/\s*$/)?.[0] || '';
          textNode.nodeValue = `${leading}${kn}${trailing}`;
          translatedNodes.current.add(textNode);
        }
      }
      current = walker.nextNode();
    }

    if (root instanceof Element) {
      const inputs = root.querySelectorAll('input[placeholder], textarea[placeholder]');
      inputs.forEach((el) => {
        const currentPh = el.getAttribute('placeholder') || '';
        const origPh = originalAttrMap.current.get(el)?.placeholder ?? currentPh;
        const knPh = translateToKannada(origPh);
        if (knPh && knPh !== origPh.trim()) {
          if (!originalAttrMap.current.has(el)) {
            originalAttrMap.current.set(el, { placeholder: currentPh });
          }
          el.setAttribute('placeholder', knPh);
          translatedAttrs.current.add(el);
        }
      });
    }
  }, []);

  useEffect(() => {
    document.documentElement.lang = lang === 'KN' ? 'kn' : 'en';
    if (lang === 'KN') {
      document.documentElement.classList.add('lang-kn');
    } else {
      document.documentElement.classList.remove('lang-kn');
    }

    if (lang === 'EN') {
      restoreEnglish();
      return;
    }

    let isApplying = false;
    const runTranslation = () => {
      if (isApplying) return;
      isApplying = true;
      try {
        applyKannadaToSubtree(document.body);
      } finally {
        isApplying = false;
      }
    };

    runTranslation();

    const observer = new MutationObserver((mutations) => {
      if (isApplying) return;
      isApplying = true;
      try {
        for (const m of mutations) {
          if (m.type === 'childList') {
            m.addedNodes.forEach((node) => applyKannadaToSubtree(node));
          } else if (m.type === 'characterData' && m.target instanceof Text) {
            const parent = m.target.parentElement;
            if (parent && !SKIP_TAGS.has(parent.tagName)) {
              const raw = m.target.nodeValue || '';
              const kn = translateToKannada(raw);
              if (kn && kn !== raw.trim()) {
                originalTextMap.current.set(m.target, raw);
                m.target.nodeValue = kn;
                translatedNodes.current.add(m.target);
              }
            }
          }
        }
      } finally {
        isApplying = false;
      }
    });

    observer.observe(document.body, {
      childList: true,
      subtree: true,
      characterData: true,
    });

    return () => observer.disconnect();
  }, [lang, applyKannadaToSubtree, restoreEnglish]);

  const setLang = useCallback((next: AppLanguage) => {
    setLangState(next);
    localStorage.setItem(STORAGE_KEY, next);
  }, []);

  const toggleLang = useCallback(() => {
    setLangState((prev) => {
      const next = prev === 'EN' ? 'KN' : 'EN';
      localStorage.setItem(STORAGE_KEY, next);
      return next;
    });
  }, []);

  const t = useCallback(
    (key: string, fallback?: string): string => {
      const entry = KEY_TRANSLATIONS[key];
      if (!entry) {
        return fallback ?? key;
      }
      return entry[lang] || entry.EN;
    },
    [lang]
  );

  return (
    <LanguageContext.Provider value={{ lang, setLang, toggleLang, t }}>
      {children}
    </LanguageContext.Provider>
  );
};

export function useLanguage(): LanguageContextType {
  const ctx = useContext(LanguageContext);
  if (!ctx) {
    throw new Error('useLanguage must be used within a LanguageProvider');
  }
  return ctx;
}
