import React, { createContext, useContext, useEffect, useState, useCallback } from 'react';

export type AppLanguage = 'EN' | 'KN';

const TRANSLATIONS: Record<string, { EN: string; KN: string }> = {
  // Navigation
  'nav.recommendations': { EN: 'Recommendations', KN: 'ಶಿಫಾರಸುಗಳು' },
  'nav.buyers': { EN: 'En-Route Buyers', KN: 'ಮಾರ್ಗಮಧ್ಯೆ ಖರೀದಿದಾರರು' },
  'nav.quality': { EN: 'AgriVision Quality', KN: 'ಅಗ್ರಿವಿಷನ್ ಗುಣಮಟ್ಟ' },
  'nav.marketPrices': { EN: 'Market Prices', KN: 'ಮಾರುಕಟ್ಟೆ ಬೆಲೆಗಳು' },
  'nav.priceTrends': { EN: 'Price Trends', KN: 'ಬೆಲೆ ಪ್ರವೃತ್ತಿಗಳು' },
  'nav.schemesInsights': { EN: 'Schemes & Insights', KN: 'ಯೋಜನೆಗಳು ಮತ್ತು ಮಾಹಿತಿ' },
  'nav.dashboard': { EN: 'Dashboard', KN: 'ಡ್ಯಾಶ್‌ಬೋರ್ಡ್' },
  'nav.admin': { EN: 'Admin', KN: 'ನಿರ್ವಹಣೆ' },
  'nav.adminConsole': { EN: 'Admin Console', KN: 'ನಿರ್ವಹಣಾ ಕನ್ಸೋಲ್' },
  'nav.signIn': { EN: 'Sign In', KN: 'ಸೈನ್ ಇನ್' },
  'nav.signOut': { EN: 'Sign Out', KN: 'ಸೈನ್ ಔಟ್' },
  'nav.signInFull': { EN: 'Sign In to MandiWise', KN: 'ಮಂಡಿವೈಸ್‌ಗೆ ಸೈನ್ ಇನ್ ಮಾಡಿ' },
  'nav.loading': { EN: 'Loading MandiWise...', KN: 'ಮಂಡಿವೈಸ್ ಲೋಡ್ ಆಗುತ್ತಿದೆ...' },

  // Market Prices Page & Explorer
  'market.badge': { EN: 'Real-Time Market Intelligence', KN: 'ನೈಜ-ಸಮಯದ ಮಾರುಕಟ್ಟೆ ಮಾಹಿತಿ' },
  'market.title': { EN: 'Karnataka APMC Mandi Market Prices', KN: 'ಕರ್ನಾಟಕ ಎಪಿಎಂಸಿ ಮಂಡಿ ಮಾರುಕಟ್ಟೆ ಬೆಲೆಗಳು' },
  'market.subtitle': {
    EN: 'Official modal prices, min-max spreads, and 3-tier freshness verification across Karnataka agricultural markets.',
    KN: 'ಕರ್ನಾಟಕ ಕೃಷಿ ಮಾರುಕಟ್ಟೆಗಳಲ್ಲಿನ ಅಧಿಕೃತ ಮಾದರಿ ಬೆಲೆಗಳು, ಕನಿಷ್ಠ-ಗರಿಷ್ಠ ದರಗಳು ಮತ್ತು 3-ಹಂತದ ತಾಜಾತನ ಪರಿಶೀಲನೆ.',
  },
  'market.sourceBadge': { EN: 'Official AGMARKNET & data.gov.in Feeds', KN: 'ಅಧಿಕೃತ AGMARKNET ಮತ್ತು data.gov.in ದರಗಳು' },
  'market.apmcMarkets': { EN: 'APMC Markets', KN: 'ಎಪಿಎಂಸಿ ಮಾರುಕಟ್ಟೆಗಳು' },
  'market.active': { EN: 'Active', KN: 'ಸಕ್ರಿಯ' },
  'market.commodities': { EN: 'Commodities', KN: 'ಬೆಳೆಗಳು' },
  'market.crops': { EN: 'Crops', KN: 'ಬೆಳೆ ವಿಧಗಳು' },
  'market.latestFeed': { EN: 'Latest Feed', KN: 'ಇತ್ತೀಚಿನ ದರ ದಿನಾಂಕ' },
  'market.all': { EN: 'All', KN: 'ಎಲ್ಲಾ' },
  'market.reset': { EN: 'Reset', KN: 'ಮರುಹೊಂದಿಸಿ' },

  // Price Trends Page
  'trends.badge': { EN: 'Historical Analytics & Seasonality', KN: 'ಐತಿಹಾಸಿಕ ವಿಶ್ಲೇಷಣೆ ಮತ್ತು ಋತುಮಾನ' },
  'trends.title': { EN: 'APMC Commodity Price Trends', KN: 'ಎಪಿಎಂಸಿ ಬೆಳೆ ಬೆಲೆ ಪ್ರವೃತ್ತಿಗಳು' },
  'trends.subtitle': {
    EN: 'Track multi-week modal price trajectories, min-max spreads, and volatility across Karnataka mandis.',
    KN: 'ಕರ್ನಾಟಕ ಮಂಡಿಗಳಲ್ಲಿ ವಾರಗಳ ಮಾದರಿ ಬೆಲೆ ಚಲನೆ, ಕನಿಷ್ಠ-ಗರಿಷ್ಠ ವ್ಯತ್ಯಾಸ ಮತ್ತು ಏರಿಳಿತಗಳನ್ನು ಗಮನಿಸಿ.',
  },

  // Recommendations Page
  'rec.title': { EN: 'Smart Mandi Recommendations', KN: 'ಸ್ಮಾರ್ಟ್ ಮಂಡಿ ಶಿಫಾರಸುಗಳು' },
  'rec.subtitle': {
    EN: 'Compare net take-home earnings across nearby Karnataka APMCs after transport, commission, and unloading costs.',
    KN: 'ಸಾಗಣೆ, ಕಮಿಷನ್ ಮತ್ತು ಇಳಿಸುವ ವೆಚ್ಚದ ನಂತರ ಹತ್ತಿರದ ಕರ್ನಾಟಕ ಎಪಿಎಂಸಿಗಳ ನಿವ್ವಳ ಆದಾಯವನ್ನು ಹೋಲಿಸಿ.',
  },

  // Buyers Page
  'buyers.title': { EN: 'En-Route Direct Buyers', KN: 'ಮಾರ್ಗಮಧ್ಯೆ ನೇರ ಖರೀದಿದಾರರು' },
  'buyers.subtitle': {
    EN: 'Split-sale logistics along highway corridors: sell a realistic portion to verified buyers and the remainder at your top APMC.',
    KN: 'ಹೆದ್ದಾರಿ ಮಾರ್ಗಗಳಲ್ಲಿ ವಿಭಜಿತ ಮಾರಾಟ: ಪರಿಶೀಲಿತ ಖರೀದಿದಾರರಿಗೆ ಒಂದು ಭಾಗ ಮತ್ತು ಉಳಿದದ್ದನ್ನು ಉತ್ತಮ ಎಪಿಎಂಸಿಯಲ್ಲಿ ಮಾರಾಟ ಮಾಡಿ.',
  },

  // Crop Quality Page
  'quality.title': { EN: 'AgriVision Crop Quality Assessment', KN: 'ಅಗ್ರಿವಿಷನ್ ಬೆಳೆ ಗುಣಮಟ್ಟ ಪರಿಶೀಲನೆ' },

  // Schemes & Insights Page
  'schemes.title': { EN: 'Government Schemes & Agronomy Insights', KN: 'ಸರ್ಕಾರಿ ಯೋಜನೆಗಳು ಮತ್ತು ಕೃಷಿ ಮಾಹಿತಿ' },

  // Farmer Dashboard Page
  'dash.title': { EN: 'Farmer Intelligence Dashboard', KN: 'ರೈತ ಮಾಹಿತಿ ಡ್ಯಾಶ್‌ಬೋರ್ಡ್' },

  // Admin Page
  'admin.badge': { EN: 'PLATFORM ADMINISTRATION', KN: 'ವೇದಿಕೆ ನಿರ್ವಹಣೆ' },
  'admin.title': { EN: 'Ingestion, Markets & Data Governance', KN: 'ದತ್ತಾಂಶ ಸಂಗ್ರಹ, ಮಾರುಕಟ್ಟೆ ಮತ್ತು ನಿರ್ವಹಣೆ' },
  'admin.syncBtn': { EN: 'Run Canonical Data Sync', KN: 'ದತ್ತಾಂಶ ಸಿಂಕ್ ಚಾಲನೆ ಮಾಡಿ' },
  'admin.syncingBtn': { EN: 'Syncing Market Data...', KN: 'ಮಾರುಕಟ್ಟೆ ದತ್ತಾಂಶ ಸಿಂಕ್ ಆಗುತ್ತಿದೆ...' },
};

interface LanguageContextType {
  lang: AppLanguage;
  setLang: (lang: AppLanguage) => void;
  toggleLang: () => void;
  t: (key: string, fallback?: string) => string;
}

const LanguageContext = createContext<LanguageContextType | undefined>(undefined);

const STORAGE_KEY = 'mandiwise_lang';

export const LanguageProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [lang, setLangState] = useState<AppLanguage>(() => {
    const saved = localStorage.getItem(STORAGE_KEY);
    return saved === 'KN' ? 'KN' : 'EN';
  });

  // Apply lang attribute and Kannada font support on <html>
  useEffect(() => {
    document.documentElement.lang = lang === 'KN' ? 'kn' : 'en';
    if (lang === 'KN') {
      document.documentElement.classList.add('lang-kn');
    } else {
      document.documentElement.classList.remove('lang-kn');
    }
  }, [lang]);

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
      const entry = TRANSLATIONS[key];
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
