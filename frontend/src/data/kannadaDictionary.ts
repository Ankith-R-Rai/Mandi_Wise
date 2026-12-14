/**
 * Comprehensive English -> Kannada UI dictionary for MandiWise.
 * Used both by t() and by LanguageProvider's whole-page DOM translator.
 */
export const EN_TO_KN: Record<string, string> = {
  // Navigation & Auth
  'Recommendations': 'ಶಿಫಾರಸುಗಳು',
  'En-Route Buyers': 'ಮಾರ್ಗಮಧ್ಯೆ ಖರೀದಿದಾರರು',
  'AgriVision Quality': 'ಅಗ್ರಿವಿಷನ್ ಗುಣಮಟ್ಟ',
  'Market Prices': 'ಮಾರುಕಟ್ಟೆ ಬೆಲೆಗಳು',
  'Price Trends': 'ಬೆಲೆ ಪ್ರವೃತ್ತಿಗಳು',
  'Schemes & Insights': 'ಯೋಜನೆಗಳು ಮತ್ತು ಮಾಹಿತಿ',
  'Dashboard': 'ಡ್ಯಾಶ್‌ಬೋರ್ಡ್',
  'Admin': 'ನಿರ್ವಹಣೆ',
  'Admin Console': 'ನಿರ್ವಹಣಾ ಕನ್ಸೋಲ್',
  'Sign In': 'ಸೈನ್ ಇನ್',
  'Sign Out': 'ಸೈನ್ ಔಟ್',
  'Sign In to MandiWise': 'ಮಂಡಿವೈಸ್‌ಗೆ ಸೈನ್ ಇನ್ ಮಾಡಿ',
  'Signing in...': 'ಸೈನ್ ಇನ್ ಆಗುತ್ತಿದೆ...',
  'Create Account': 'ಖಾತೆ ರಚಿಸಿ',
  'Register as Karnataka Farmer': 'ಕರ್ನಾಟಕ ರೈತರಾಗಿ ನೋಂದಾಯಿಸಿ',
  'Just exploring? Preview public market prices as Guest': 'ಕೇವಲ ವೀಕ್ಷಿಸುತ್ತಿದ್ದೀರಾ? ಅತಿಥಿಯಾಗಿ ಮಾರುಕಟ್ಟೆ ಬೆಲೆಗಳನ್ನು ನೋಡಿ',
  'Loading MandiWise...': 'ಮಂಡಿವೈಸ್ ಲೋಡ್ ಆಗುತ್ತಿದೆ...',

  // Landing & Hero
  'Karnataka Market Decision-Support Platform': 'ಕರ್ನಾಟಕ ಮಾರುಕಟ್ಟೆ ನಿರ್ಧಾರ-ಸಹಾಯ ವೇದಿಕೆ',
  'Official Karnataka Mandi Intelligence': 'ಅಧಿಕೃತ ಕರ್ನಾಟಕ ಮಂಡಿ ಮಾಹಿತಿ',
  'Free for Karnataka Farmers': 'ಕರ್ನಾಟಕ ರೈತರಿಗೆ ಉಚಿತ',
  'Dedicated to Karnataka APMC Networks': 'ಕರ್ನಾಟಕ ಎಪಿಎಂಸಿ ಜಾಲಗಳಿಗೆ ಸಮರ್ಪಿತ',
  'Mandi Recommender': 'ಮಂಡಿ ಶಿಫಾರಸುಗಾರ',
  'Explore Market Trends': 'ಮಾರುಕಟ್ಟೆ ಪ್ರವೃತ್ತಿಗಳನ್ನು ನೋಡಿ',
  'True Net Profit Calculations': 'ನಿಖರ ನಿವ್ವಳ ಲಾಭ ಲೆಕ್ಕಾಚಾರಗಳು',
  'Zero Price Hallucination': 'ಶೂನ್ಯ ಕೃತಕ ಬೆಲೆ ಊಹೆ',
  'Zero synthetic price interpolation. Traceable observation dates.': 'ಶೂನ್ಯ ಕೃತಕ ಬೆಲೆ ಊಹೆ. ಪರಿಶೀಲಿತ ದಾಖಲಾತಿ ದಿನಾಂಕಗಳು.',
  'Net Take-Home': 'ನಿವ್ವಳ ಆದಾಯ',
  'Net Return': 'ನಿವ್ವಳ ಲಾಭ',
  'Transport Cost': 'ಸಾಗಣೆ ವೆಚ್ಚ',
  'Mandi Fees': 'ಮಂಡಿ ಶುಲ್ಕಗಳು',
  'Gross Revenue': 'ಒಟ್ಟು ಆದಾಯ',

  // Market Prices Page & Explorer
  'Real-Time Market Intelligence': 'ನೈಜ-ಸಮಯದ ಮಾರುಕಟ್ಟೆ ಮಾಹಿತಿ',
  'Karnataka APMC Mandi Market Prices': 'ಕರ್ನಾಟಕ ಎಪಿಎಂಸಿ ಮಂಡಿ ಮಾರುಕಟ್ಟೆ ಬೆಲೆಗಳು',
  'Official modal prices, min-max spreads, and 3-tier freshness verification across Karnataka agricultural markets.':
    'ಕರ್ನಾಟಕ ಕೃಷಿ ಮಾರುಕಟ್ಟೆಗಳಲ್ಲಿನ ಅಧಿಕೃತ ಮಾದರಿ ಬೆಲೆಗಳು, ಕನಿಷ್ಠ-ಗರಿಷ್ಠ ದರಗಳು ಮತ್ತು 3-ಹಂತದ ತಾಜಾತನ ಪರಿಶೀಲನೆ.',
  'Official AGMARKNET & data.gov.in Feeds': 'ಅಧಿಕೃತ AGMARKNET ಮತ್ತು data.gov.in ದರಗಳು',
  'Live & Canonical Market Intelligence': 'ನೇರ ಮತ್ತು ಅಧಿಕೃತ ಮಾರುಕಟ್ಟೆ ಮಾಹಿತಿ',
  'Karnataka APMC Market Explorer': 'ಕರ್ನಾಟಕ ಎಪಿಎಂಸಿ ಮಾರುಕಟ್ಟೆ ಅನ್ವೇಷಕ',
  'Live validated price observations directly sourced from verified Karnataka agricultural marketing committees.':
    'ಪರಿಶೀಲಿತ ಕರ್ನಾಟಕ ಕೃಷಿ ಉತ್ಪನ್ನ ಮಾರುಕಟ್ಟೆ ಸಮಿತಿಗಳಿಂದ ನೇರವಾಗಿ ಪಡೆದ ದೃಢೀಕೃತ ಬೆಲೆ ಮಾಹಿತಿ.',
  'APMC Markets': 'ಎಪಿಎಂಸಿ ಮಾರುಕಟ್ಟೆಗಳು',
  'Active': 'ಸಕ್ರಿಯ',
  'Commodities': 'ಬೆಳೆಗಳು',
  'Crops': 'ಬೆಳೆ ವಿಧಗಳು',
  'Latest Feed': 'ಇತ್ತೀಚಿನ ದರ ದಿನಾಂಕ',
  'All': 'ಎಲ್ಲಾ',
  'Reset': 'ಮರುಹೊಂದಿಸಿ',
  'Reset All Filters': 'ಎಲ್ಲಾ ಫಿಲ್ಟರ್‌ಗಳನ್ನು ಮರುಹೊಂದಿಸಿ',
  'All Karnataka Districts': 'ಎಲ್ಲಾ ಕರ್ನಾಟಕ ಜಿಲ್ಲೆಗಳು',
  'All APMC Mandis': 'ಎಲ್ಲಾ ಎಪಿಎಂಸಿ ಮಂಡಿಗಳು',
  'All Mandis': 'ಎಲ್ಲಾ ಮಂಡಿಗಳು',
  'All Observation Windows': 'ಎಲ್ಲಾ ಅವಧಿಗಳು',
  'Fresh (≤ 7 Days)': 'ತಾಜಾ (≤ 7 ದಿನಗಳು)',
  'Fresh (within 7 days)': 'ತಾಜಾ (7 ದಿನಗಳಲ್ಲಿ)',
  'Acceptable (8-30 Days)': 'ಸ್ವೀಕಾರಾರ್ಹ (8-30 ದಿನಗಳು)',
  'Acceptable (8 - 30 days)': 'ಸ್ವೀಕಾರಾರ್ಹ (8 - 30 ದಿನಗಳು)',
  'Stale (> 30 Days)': 'ಹಳೆಯದು (> 30 ದಿನಗಳು)',
  'Historical (> 30 days)': 'ಐತಿಹಾಸಿಕ (> 30 ದಿನಗಳು)',
  'Observed Date: Newest': 'ದಿನಾಂಕ: ಇತ್ತೀಚಿನದು',
  'Modal Price: High to Low': 'ಮಾದರಿ ಬೆಲೆ: ಹೆಚ್ಚಿನದರಿಂದ ಕಡಿಮೆಗೆ',
  'Modal Price: Low to High': 'ಮಾದರಿ ಬೆಲೆ: ಕಡಿಮೆಯಿಂದ ಹೆಚ್ಚಿಗೆ',
  'Mandi Name: A to Z': 'ಮಂಡಿ ಹೆಸರು: A ದಿಂದ Z',
  'Loading Karnataka APMC market prices...': 'ಕರ್ನಾಟಕ ಎಪಿಎಂಸಿ ಮಾರುಕಟ್ಟೆ ಬೆಲೆಗಳು ಲೋಡ್ ಆಗುತ್ತಿವೆ...',
  'No market observations found': 'ಯಾವುದೇ ಮಾರುಕಟ್ಟೆ ಬೆಲೆ ಮಾಹಿತಿ ಕಂಡುಬಂದಿಲ್ಲ',
  'Try clearing some of your search filters.': 'ದಯವಿಟ್ಟು ಕೆಲವು ಹುಡುಕಾಟ ಫಿಲ್ಟರ್‌ಗಳನ್ನು ತೆರವುಗೊಳಿಸಿ.',
  'APMC Mandi': 'ಎಪಿಎಂಸಿ ಮಂಡಿ',
  'APMC Market': 'ಎಪಿಎಂಸಿ ಮಾರುಕಟ್ಟೆ',
  'District': 'ಜಿಲ್ಲೆ',
  'Commodity': 'ಬೆಳೆ',
  'Modal Price': 'ಮಾದರಿ ಬೆಲೆ',
  'Modal Rate': 'ಮಾದರಿ ದರ',
  'Price Range (Min - Max)': 'ಬೆಲೆ ಶ್ರೇಣಿ (ಕನಿಷ್ಠ - ಗರಿಷ್ಠ)',
  'Min - Max Spread': 'ಕನಿಷ್ಠ - ಗರಿಷ್ಠ ವ್ಯತ್ಯಾಸ',
  'Observation Date': 'ದಾಖಲಾತಿ ದಿನಾಂಕ',
  'Data Freshness': 'ದತ್ತಾಂಶ ತಾಜಾತನ',
  'Source': 'ಮೂಲ',
  'Status': 'ಸ್ಥಿತಿ',
  'Unit': 'ಘಟಕ',
  'Standardized INR / Quintal': 'ಪ್ರಮಾಣೀಕೃತ ರೂ. / ಕ್ವಿಂಟಾಲ್',
  'All prices standardized to INR / Quintal': 'ಎಲ್ಲಾ ಬೆಲೆಗಳು ರೂ. / ಕ್ವಿಂಟಾಲ್‌ನಲ್ಲಿವೆ',
  'Export CSV': 'CSV ಡೌನ್‌ಲೋಡ್',
  'Refresh': 'ನವೀಕರಿಸಿ',
  'Verified': 'ಪರಿಶೀಲಿತ',
  'FRESH': 'ತಾಜಾ',
  'ACCEPTABLE': 'ಸ್ವೀಕಾರಾರ್ಹ',
  'STALE': 'ಹಳೆಯದು',

  // Price Trends
  'Historical Analytics & Seasonality': 'ಐತಿಹಾಸಿಕ ವಿಶ್ಲೇಷಣೆ ಮತ್ತು ಋತುಮಾನ',
  'APMC Commodity Price Trends': 'ಎಪಿಎಂಸಿ ಬೆಳೆ ಬೆಲೆ ಪ್ರವೃತ್ತಿಗಳು',
  'Track multi-week modal price trajectories, min-max spreads, and volatility across Karnataka mandis.':
    'ಕರ್ನಾಟಕ ಮಂಡಿಗಳಲ್ಲಿ ವಾರಗಳ ಮಾದರಿ ಬೆಲೆ ಚಲನೆ, ಕನಿಷ್ಠ-ಗರಿಷ್ಠ ವ್ಯತ್ಯಾಸ ಮತ್ತು ಏರಿಳಿತಗಳನ್ನು ಗಮನಿಸಿ.',
  'Refresh Trends': 'ಪ್ರವೃತ್ತಿ ನವೀಕರಿಸಿ',
  '90-day mandi charts': '90-ದಿನದ ಮಂಡಿ ಚಾರ್ಟ್‌ಗಳು',
  'Peak seasonal pricing': 'ಗರಿಷ್ಠ ಋತುಮಾನ ಬೆಲೆ',
  'vs period start': 'ಅವಧಿ ಆರಂಭಕ್ಕೆ ಹೋಲಿಸಿದರೆ',

  // Recommendations Page
  'Smart Mandi Recommendations': 'ಸ್ಮಾರ್ಟ್ ಮಂಡಿ ಶಿಫಾರಸುಗಳು',
  'Produce & Transit Parameters': 'ಬೆಳೆ ಮತ್ತು ಸಾಗಣೆ ವಿವರಗಳು',
  'Calculate Net Take-Home Earnings': 'ನಿವ್ವಳ ಆದಾಯವನ್ನು ಲೆಕ್ಕಾಚಾರ ಮಾಡಿ',
  'Compare Mandis': 'ಮಂಡಿಗಳನ್ನು ಹೋಲಿಸಿ',
  'Candidate APMC Mandi Comparison': 'ಅಭ್ಯರ್ಥಿ ಎಪಿಎಂಸಿ ಮಂಡಿ ಹೋಲಿಕೆ',
  'Audit Mandi Calculation Waterfall': 'ಮಂಡಿ ಲೆಕ್ಕಾಚಾರ ವಿವರ ಪರಿಶೀಲಿಸಿ',
  '1. Gross Expected Revenue': '1. ಅಂದಾಜು ಒಟ್ಟು ಆದಾಯ',
  '2. Estimated Transportation': '2. ಅಂದಾಜು ಸಾಗಣೆ ವೆಚ್ಚ',
  '3. Karnataka APMC Market Cess': '3. ಕರ್ನಾಟಕ ಎಪಿಎಂಸಿ ಮಾರುಕಟ್ಟೆ ಶುಲ್ಕ',
  '4. Mandi Unloading & Handling': '4. ಮಂಡಿ ಇಳಿಸುವ ಮತ್ತು ನಿರ್ವಹಣಾ ವೆಚ್ಚ',
  '5. Long-Distance Transit Spoilage Buffer': '5. ದೂರದ ಸಾಗಣೆ ಹಾಳಾಗುವಿಕೆ ಮೀಸಲು',
  'Total Estimated Selling Deductions:': 'ಒಟ್ಟು ಅಂದಾಜು ಮಾರಾಟ ಕಡಿತಗಳು:',
  'Final Estimated Net Take-Home': 'ಅಂತಿಮ ಅಂದಾಜು ನಿವ್ವಳ ಆದಾಯ',
  'Quantity': 'ಪ್ರಮಾಣ',
  'Rank': 'ಶ್ರೇಣಿ',
  'Profit': 'ಲಾಭ',
  'Confidence': 'ವಿಶ್ವಾಸಾರ್ಹತೆ',
  'Auto Recommended': 'ಸ್ವಯಂ ಶಿಫಾರಸು',
  'High Spoilage Risk': 'ಹೆಚ್ಚಿನ ಹಾಳಾಗುವಿಕೆ ಅಪಾಯ',

  // Buyers Page
  'Highway Commercial Transit Discovery': 'ಹೆದ್ದಾರಿ ವಾಣಿಜ್ಯ ಖರೀದಿದಾರರ ಹುಡುಕಾಟ',
  'Discovered Commercial Buyers': 'ಪತ್ತೆಯಾದ ವಾಣಿಜ್ಯ ಖರೀದಿದಾರರು',
  'All Buyer Types': 'ಎಲ್ಲಾ ಖರೀದಿದಾರರ ವಿಧಗಳು',
  'Verified Buyer': 'ಪರಿಶೀಲಿತ ಖರೀದಿದಾರ',
  'Call Buyer': 'ಖರೀದಿದಾರರಿಗೆ ಕರೆ ಮಾಡಿ',
  'Audit Split-Lot Deal & Compare': 'ವಿಭಜಿತ ಮಾರಾಟವನ್ನು ಪರಿಶೀಲಿಸಿ ಮತ್ತು ಹೋಲಿಸಿ',
  'Produce Lot Split Allocation': 'ಬೆಳೆ ಲಾಟ್ ವಿಭಜಿತ ಹಂಚಿಕೆ',
  'Drop partial volume en-route, sell remaining at Mandi': 'ಮಾರ್ಗಮಧ್ಯೆ ಒಂದು ಭಾಗ ನೀಡಿ, ಉಳಿದದ್ದನ್ನು ಮಂಡಿಯಲ್ಲಿ ಮಾರಾಟ ಮಾಡಿ',
  'Click any buyer card below to simulate split-lot net earnings': 'ವಿಭಜಿತ ಮಾರಾಟದ ನಿವ್ವಳ ಆದಾಯ ನೋಡಲು ಕೆಳಗಿನ ಖರೀದಿದಾರರ ಕಾರ್ಡ್ ಕ್ಲಿಕ್ ಮಾಡಿ',
  'Combined Gross Revenue': 'ಒಟ್ಟು ಸಂಯೋಜಿತ ಆದಾಯ',
  'Allocated to Buyer:': 'ಖರೀದಿದಾರರಿಗೆ ಹಂಚಿಕೆ:',
  'Daily Intake Capacity:': 'ದೈನಂದಿನ ಖರೀದಿ ಸಾಮರ್ಥ್ಯ:',

  // Crop Quality
  'AgriVision Scan': 'ಅಗ್ರಿವಿಷನ್ ಸ್ಕ್ಯಾನ್',
  'Change Photo': 'ಫೋಟೋ ಬದಲಾಯಿಸಿ',
  'New Scan': 'ಹೊಸ ಸ್ಕ್ಯಾನ್',
  'Inspection Assessment Summary': 'ತಪಾಸಣೆ ಮೌಲ್ಯಮಾಪನ ಸಾರಾಂಶ',
  'Color Uniformity': 'ಬಣ್ಣದ ಏಕರೂಪತೆ',
  'Skin Smoothness': 'ಸಿಪ್ಪೆಯ ಮೃದುತ್ವ',
  'Surface Cleanliness': 'ಮೇಲ್ಮೈ ಸ್ವಚ್ಛತೆ',
  'Firmness Index': 'ದೃಢತೆ ಸೂಚ್ಯಂಕ',
  'Show Bounding Boxes': 'ಬೌಂಡಿಂಗ್ ಬಾಕ್ಸ್ ತೋರಿಸಿ',
  'Hide Bounding Boxes': 'ಬೌಂಡಿಂಗ್ ಬಾಕ್ಸ್ ಮರೆಮಾಡಿ',
  'Next Step: Mandi Arbitrage Calculation': 'ಮುಂದಿನ ಹಂತ: ಮಂಡಿ ಲಾಭ ಲೆಕ್ಕಾಚಾರ',

  // Schemes & Insights
  'Sourced Public Schemes & ICAR Agronomy Guidance': 'ಅಧಿಕೃತ ಸಾರ್ವಜನಿಕ ಯೋಜನೆಗಳು ಮತ್ತು ICAR ಕೃಷಿ ಮಾರ್ಗದರ್ಶನ',
  'All Scheme Categories': 'ಎಲ್ಲಾ ಯೋಜನೆ ವಿಭಾಗಗಳು',
  'All Source Tiers': 'ಎಲ್ಲಾ ಮೂಲ ಹಂತಗಳು',
  'Evaluating official eligibility rules...': 'ಅಧಿಕೃತ ಅರ್ಹತೆ ನಿಯಮಗಳನ್ನು ಪರಿಶೀಲಿಸಲಾಗುತ್ತಿದೆ...',
  'Potential Eligibility': 'ಸಂಭಾವ್ಯ ಅರ್ಹತೆ',
  'Potentially Eligible': 'ಅರ್ಹರಾಗಬಹುದು',
  'View Eligibility & Apply Steps': 'ಅರ್ಹತೆ ಮತ್ತು ಅರ್ಜಿ ಹಂತಗಳನ್ನು ನೋಡಿ',
  'Required Documents': 'ಅಗತ್ಯ ದಾಖಲೆಗಳು',
  'Application Steps': 'ಅರ್ಜಿ ಹಂತಗಳು',
  'Open Official Government Portal': 'ಅಧಿಕೃತ ಸರ್ಕಾರಿ ಪೋರ್ಟಲ್ ತೆರೆಯಿರಿ',
  'Next Crop': 'ಮುಂದಿನ ಬೆಳೆ',
  'Why Suggested:': 'ಏಕೆ ಶಿಫಾರಸು ಮಾಡಲಾಗಿದೆ:',
  'Soil Benefit:': 'ಮಣ್ಣಿನ ಪ್ರಯೋಜನ:',
  '14-Day Weather': '14-ದಿನದ ಹವಾಮಾನ',
  'Weather': 'ಹವಾಮಾನ',
  'Agronomy': 'ಕೃಷಿ ವಿಜ್ಞಾನ',

  // Farmer Dashboard
  'Farmer Profile': 'ರೈತ ಪ್ರೊಫೈಲ್',
  'Home District (Karnataka)': 'ತವರು ಜಿಲ್ಲೆ (ಕರ್ನಾಟಕ)',
  'Select District': 'ಜಿಲ್ಲೆ ಆಯ್ಕೆಮಾಡಿ',
  'Taluk': 'ತಾಲೂಕು',
  'Taluk (Optional)': 'ತಾಲೂಕು (ಐಚ್ಛಿಕ)',
  'Village': 'ಗ್ರಾಮ',
  'Preferred Language': 'ಆದ್ಯತೆಯ ಭಾಷೆ',
  'English (EN)': 'ಇಂಗ್ಲಿಷ್ (EN)',
  'Kannada (KN)': 'ಕನ್ನಡ (KN)',
  'Saved Farms': 'ಉಳಿಸಿದ ಜಮೀನುಗಳು',
  'No Farms Registered Yet': 'ಇನ್ನೂ ಯಾವುದೇ ಜಮೀನು ನೋಂದಾಯಿಸಿಲ್ಲ',
  'Farm Name': 'ಜಮೀನಿನ ಹೆಸರು',
  'Land Area': 'ಜಮೀನಿನ ವಿಸ್ತೀರ್ಣ',
  'Acres': 'ಎಕರೆ',
  'Hectares': 'ಹೆಕ್ಟೇರ್',
  'Guntas': 'ಗುಂಟೆ',
  'Add': 'ಸೇರಿಸಿ',

  // Admin Console
  'Platform Administration': 'ವೇದಿಕೆ ನಿರ್ವಹಣೆ',
  'PLATFORM ADMINISTRATION': 'ವೇದಿಕೆ ನಿರ್ವಹಣೆ',
  'Ingestion, Markets & Data Governance': 'ದತ್ತಾಂಶ ಸಂಗ್ರಹ, ಮಾರುಕಟ್ಟೆ ಮತ್ತು ನಿರ್ವಹಣೆ',
  'Run Canonical Data Sync': 'ದತ್ತಾಂಶ ಸಿಂಕ್ ಚಾಲನೆ ಮಾಡಿ',
  'Syncing Market Data...': 'ಮಾರುಕಟ್ಟೆ ದತ್ತಾಂಶ ಸಿಂಕ್ ಆಗುತ್ತಿದೆ...',
  'Syncing Canonical Data...': 'ದತ್ತಾಂಶ ಸಿಂಕ್ ಆಗುತ್ತಿದೆ...',
  'Market Observations': 'ಮಾರುಕಟ್ಟೆ ದರ ದಾಖಲೆಗಳು',
  'Recent Batches / Audit Logs': 'ಇತ್ತೀಚಿನ ಬ್ಯಾಚ್‌ಗಳು / ಆಡಿಟ್ ದಾಖಲೆಗಳು',
  'Processed': 'ಸಂಸ್ಕರಿಸಿದವು',
  'Accepted': 'ಸ್ವೀಕರಿಸಿದವು',
  'Rejected': 'ತಿರಸ್ಕರಿಸಿದವು',
  'Started At': 'ಪ್ರಾರಂಭವಾದ ಸಮಯ',
  'No ingestion batches recorded yet.': 'ಇನ್ನೂ ಯಾವುದೇ ಬ್ಯಾಚ್ ದಾಖಲಾಗಿಲ್ಲ.',
  'No administrative actions recorded yet.': 'ಇನ್ನೂ ಯಾವುದೇ ಆಡಳಿತ ಕ್ರಮ ದಾಖಲಾಗಿಲ್ಲ.',

  // Common Commodities & Places
  'Tomato': 'ಟೊಮೆಟೊ',
  'Onion': 'ಈರುಳ್ಳಿ',
  'Potato': 'ಆಲೂಗಡ್ಡೆ',
  'Capsicum': 'ದೊಡ್ಡ ಮೆಣಸಿನಕಾಯಿ',
  'Bunch Beans': 'ಬೀನ್ಸ್',
  'Green Chilli': 'ಹಸಿ ಮೆಣಸಿನಕಾಯಿ',
  'Brinjal': 'ಬದನೆಕಾಯಿ',
  'Beetroot': 'ಬೀಟ್‌ರೂಟ್',
  'Bottle gourd': 'ಸೋರೆಕಾಯಿ',
  'Snakeguard': 'ಪಡವಲಕಾಯಿ',
  'Cucumbar(Kheera)': 'ಸೌತೆಕಾಯಿ',
  'Ginger(Green)': 'ಹಸಿ ಶುಂಠಿ',
  'Ridgeguard(Tori)': 'ಹೀರೆಕಾಯಿ',
  'Chilly Capsicum': 'ಮೆಣಸಿನಕಾಯಿ ಕ್ಯಾಪ್ಸಿಕಂ',
  'Bajra(Pearl Millet/Cumbu)': 'ಸಜ್ಜೆ',
  'Red gram/Arhar/Tur(whole)': 'ತೊಗರಿ ಬೇಳೆ',
  'Ox': 'ಎತ್ತು',
  'Sheep': 'ಕುರಿ',
  'Bull': 'ಗೂಳಿ',
  'Tomato (Hybrid & Local)': 'ಟೊಮೆಟೊ (ಹೈಬ್ರಿಡ್ ಮತ್ತು ಸ್ಥಳೀಯ)',
  'Onion (Red & Bellary)': 'ಈರುಳ್ಳಿ (ಕೆಂಪು ಮತ್ತು ಬಳ್ಳಾರಿ)',
  'Potato (Jyoti & Local)': 'ಆಲೂಗಡ್ಡೆ (ಜ್ಯೋತಿ ಮತ್ತು ಸ್ಥಳೀಯ)',
  'Kolar APMC (Tomato Capital)': 'ಕೋಲಾರ ಎಪಿಎಂಸಿ (ಟೊಮೆಟೊ ರಾಜಧಾನಿ)',
  'Bengaluru Yeshwanthpur APMC': 'ಬೆಂಗಳೂರು ಯಶವಂತಪುರ ಎಪಿಎಂಸಿ',
  'Bengaluru (Yeshwanthpur) APMC': 'ಬೆಂಗಳೂರು (ಯಶವಂತಪುರ) ಎಪಿಎಂಸಿ',
  'Mysuru Bandipalya APMC': 'ಮೈಸೂರು ಬಂಡಿಪಾಳ್ಯ ಎಪಿಎಂಸಿ',
  'Mysuru (Bandipalya) APMC': 'ಮೈಸೂರು (ಬಂಡಿಪಾಳ್ಯ) ಎಪಿಎಂಸಿ',
  'Hubli Amaragol APMC': 'ಹುಬ್ಬಳ್ಳಿ ಅಮರಗೋಳ ಎಪಿಎಂಸಿ',
  'APMC Hubballi': 'ಎಪಿಎಂಸಿ ಹುಬ್ಬಳ್ಳಿ',
  'Belagavi Border APMC': 'ಬೆಳಗಾವಿ ಗಡಿ ಎಪಿಎಂಸಿ',
  'Belgaum APMC': 'ಬೆಳಗಾವಿ ಎಪಿಎಂಸಿ',
  'Davanagere Central APMC': 'ದಾವಣಗೆರೆ ಕೇಂದ್ರ ಎಪಿಎಂಸಿ',
  'Hospet APMC': 'ಹೊಸಪೇಟೆ ಎಪಿಎಂಸಿ',
  'Ramanagara APMC': 'ರಾಮನಗರ ಎಪಿಎಂಸಿ',
  'Chamarajanagar APMC': 'ಚಾಮರಾಜನಗರ ಎಪಿಎಂಸಿ',
  'Gadag APMC': 'ಗದಗ ಎಪಿಎಂಸಿ',
  'Ranebennur APMC': 'ರಾಣೇಬೆನ್ನೂರು ಎಪಿಎಂಸಿ',
  'Kustagi APMC': 'ಕುಷ್ಟಗಿ ಎಪಿಎಂಸಿ',
  'Ramdurga APMC': 'ರಾಮದುರ್ಗ ಎಪಿಎಂಸಿ',

  // Karnataka Districts
  'Bagalkot': 'ಬಾಗಲಕೋಟೆ',
  'Ballari': 'ಬಳ್ಳಾರಿ',
  'Belagavi': 'ಬೆಳಗಾವಿ',
  'Bengaluru Rural': 'ಬೆಂಗಳೂರು ಗ್ರಾಮಾಂತರ',
  'Bengaluru Urban': 'ಬೆಂಗಳೂರು ನಗರ',
  'Bengaluru South': 'ಬೆಂಗಳೂರು ದಕ್ಷಿಣ',
  'Bidar': 'ಬೀದರ್',
  'Chamarajanagar': 'ಚಾಮರಾಜನಗರ',
  'Chikkaballapura': 'ಚಿಕ್ಕಬಳ್ಳಾಪುರ',
  'Chikkamagaluru': 'ಚಿಕ್ಕಮಗಳೂರು',
  'Chitradurga': 'ಚಿತ್ರದುರ್ಗ',
  'Dakshina Kannada': 'ದಕ್ಷಿಣ ಕನ್ನಡ',
  'Davanagere': 'ದಾವಣಗೆರೆ',
  'Dharwad': 'ಧಾರವಾಡ',
  'Gadag': 'ಗದಗ',
  'Hassan': 'ಹಾಸನ',
  'Haveri': 'ಹಾವೇರಿ',
  'Kalaburagi': 'ಕಲಬುರಗಿ',
  'Kodagu': 'ಕೊಡಗು',
  'Kolar': 'ಕೋಲಾರ',
  'Koppal': 'ಕೊಪ್ಪಳ',
  'Mandya': 'ಮಂಡ್ಯ',
  'Mysuru': 'ಮೈಸೂರು',
  'Raichur': 'ರಾಯಚೂರು',
  'Ramanagara': 'ರಾಮನಗರ',
  'Shivamogga': 'ಶಿವಮೊಗ್ಗ',
  'Tumakuru': 'ತುಮಕೂರು',
  'Udupi': 'ಉಡುಪಿ',
  'Uttara Kannada': 'ಉತ್ತರ ಕನ್ನಡ',
  'Vijayanagara': 'ವಿಜಯನಗರ',
  'Vijayapura': 'ವಿಜಯಪುರ',
  'Yadgir': 'ಯಾದಗಿರಿ',

  // Recommendation Form, Vehicles, Grades & Result Cards
  'Perishable Produce': 'ಬೇಗ ಹಾಳಾಗುವ ಬೆಳೆ',
  'Storable Bulb': 'ಸಂಗ್ರಹಿಸಬಹುದಾದ ಗೆಡ್ಡೆ',
  'Tuber Crop': 'ಗೆಡ್ಡೆ ಬೆಳೆ',
  'Unspecified': 'ನಿರ್ದಿಷ್ಟಪಡಿಸಿಲ್ಲ',
  'Standard Modal': 'ಸಾಮಾನ್ಯ ಮಾದರಿ ದರ',
  'Grade A': 'ಗ್ರೇಡ್ A',
  'Grade B': 'ಗ್ರೇಡ್ B',
  'Grade C': 'ಗ್ರೇಡ್ C',
  'Max Ceiling': 'ಗರಿಷ್ಠ ದರ',
  'Modal Average': 'ಮಾದರಿ ಸರಾಸರಿ',
  'Min Floor': 'ಕನಿಷ್ಠ ದರ',
  'Benchmarks Modal Price': 'ಮಾದರಿ ಬೆಲೆ ಹೋಲಿಕೆ',
  'Mini Commercial Vehicle (Up to 1.5 MT)': 'ಸಣ್ಣ ವಾಣಿಜ್ಯ ವಾಹನ (1.5 ಟನ್ ವರೆಗೆ)',
  'Medium Commercial Vehicle (Up to 4.5 MT)': 'ಮಧ್ಯಮ ವಾಣಿಜ್ಯ ವಾಹನ (4.5 ಟನ್ ವರೆಗೆ)',
  'Heavy Commercial Truck (Over 4.5 MT)': 'ಭಾರಿ ವಾಣಿಜ್ಯ ಟ್ರಕ್ (4.5 ಟನ್ ಮೇಲ್ಪಟ್ಟು)',
  'Highway Distance': 'ಹೆದ್ದಾರಿ ದೂರ',
  'Selling Expenses': 'ಮಾರಾಟ ವೆಚ್ಚಗಳು',
  'Cess, labor & transit': 'ಶುಲ್ಕ, ಕೂಲಿ ಮತ್ತು ಸಾಗಣೆ',
  '/ quintal': '/ ಕ್ವಿಂಟಾಲ್',
  '/quintal': '/ಕ್ವಿಂಟಾಲ್',
  'Highway Dhabas & Hubs': 'ಹೆದ್ದಾರಿ ಧಾಬಾಗಳು ಮತ್ತು ಕೇಂದ್ರಗಳು',
  'Offload 100–300 kg lots': '100–300 kg ಪ್ರಮಾಣ ನೀಡಿ',
  'Auto Corridor (from route)': 'ಸ್ವಯಂ ಕಾರಿಡಾರ್ (ಮಾರ್ಗದಿಂದ)',
  '0 - 15 km hub zone': '0 - 15 ಕಿ.ಮೀ ಕೇಂದ್ರ ವಲಯ',
  'e.g. Hoskote, Dhaba...': 'ಉದಾ. ಹೊಸಕೋಟೆ, ಧಾಬಾ...',

  // Landing, Hero & Platform Cards
  'Karnataka’s agricultural market decision-support platform. Helping farmers maximize true net earnings through price transparency and logistics intelligence.':
    'ಕರ್ನಾಟಕದ ಕೃಷಿ ಮಾರುಕಟ್ಟೆ ನಿರ್ಧಾರ-ಸಹಾಯ ವೇದಿಕೆ. ಬೆಲೆ ಪಾರದರ್ಶಕತೆ ಮತ್ತು ಸಾಗಣೆ ಬುದ್ಧಿವಂತಿಕೆಯ ಮೂಲಕ ರೈತರಿಗೆ ಗರಿಷ್ಠ ನಿವ್ವಳ ಆದಾಯ ಪಡೆಯಲು ನೆರವಾಗುತ್ತದೆ.',
  'The MandiWise Axiom': 'ಮಂಡಿವೈಸ್ ಮೂಲತತ್ವ',
  'Higher headline price does not mean higher profit': 'ಹೆಚ್ಚಿನ ಘೋಷಿತ ಬೆಲೆ ಎಂದರೆ ಹೆಚ್ಚಿನ ಲಾಭವಲ್ಲ',
  'The highest mandi price doesn’t guarantee the highest profit. MandiWise calculates your':
    'ಅತಿ ಹೆಚ್ಚು ಮಂಡಿ ಬೆಲೆ ಯಾವಾಗಲೂ ಅತಿ ಹೆಚ್ಚು ಲಾಭವನ್ನು ಖಾತರಿಪಡಿಸುವುದಿಲ್ಲ. ಮಂಡಿವೈಸ್ ನಿಮ್ಮ',
  'true expected net earnings': 'ನಿಖರ ಅಂದಾಜು ನಿವ್ವಳ ಆದಾಯವನ್ನು',
  'after real transport and handling costs so you always sell with confidence.':
    'ನೈಜ ಸಾಗಣೆ ಮತ್ತು ನಿರ್ವಹಣಾ ವೆಚ್ಚದ ನಂತರ ಲೆಕ್ಕಾಚಾರ ಮಾಡುತ್ತದೆ.',
  'The sole objective ranking metric used by MandiWise to recommend the best market.':
    'ಉತ್ತಮ ಮಾರುಕಟ್ಟೆಯನ್ನು ಶಿಫಾರಸು ಮಾಡಲು ಮಂಡಿವೈಸ್ ಬಳಸುವ ಏಕೈಕ ವಸ್ತುನಿಷ್ಠ ಮಾನದಂಡ.',
  'Designed for Agricultural Precision': 'ಕೃಷಿ ನಿಖರತೆಗಾಗಿ ವಿನ್ಯಾಸಗೊಳಿಸಲಾಗಿದೆ',
  'Every feature aligns with farmer profitability and transparency.':
    'ಪ್ರತಿಯೊಂದು ವೈಶಿಷ್ಟ್ಯವೂ ರೈತರ ಲಾಭದಾಯಕತೆ ಮತ್ತು ಪಾರದರ್ಶಕತೆಗೆ ಅನುಗುಣವಾಗಿದೆ.',
  'Dynamic freight cost models based on road distance, vehicle capacity, and fuel rates.':
    'ರಸ್ತೆ ದೂರ, ವಾಹನ ಸಾಮರ್ಥ್ಯ ಮತ್ತು ಇಂಧನ ದರಗಳ ಆಧಾರದ ಮೇಲೆ ಸಾಗಣೆ ವೆಚ್ಚದ ಮಾದರಿಗಳು.',
  'Explicit freshness tags (Fresh, Acceptable, Stale) so farmers never trade on outdated data.':
    'ರೈತರು ಹಳೆಯ ದತ್ತಾಂಶದ ಮೇಲೆ ವ್ಯಾಪಾರ ಮಾಡದಂತೆ ಸ್ಪಷ್ಟ ತಾಜಾತನ ಟ್ಯಾಗ್‌ಗಳು (ತಾಜಾ, ಸ್ವೀಕಾರಾರ್ಹ, ಹಳೆಯದು).',
  'Fast AI image assessment of produce quality directly on mobile camera.':
    'ಮೊಬೈಲ್ ಕ್ಯಾಮೆರಾದಲ್ಲೇ ಬೆಳೆ ಗುಣಮಟ್ಟದ ತ್ವರಿತ AI ಚಿತ್ರ ಮೌಲ್ಯಮಾಪನ.',
  'Decision-Support Engine': 'ನಿರ್ಧಾರ-ಸಹಾಯ ಎಂಜಿನ್',
  'Transport Cost Engine': 'ಸಾಗಣೆ ವೆಚ್ಚ ಎಂಜಿನ್',
  'Mandi Data Freshness Badges': 'ಮಂಡಿ ದತ್ತಾಂಶ ತಾಜಾತನ ಬ್ಯಾಡ್ಜ್‌ಗಳು',
  'Computer Vision Quality Grading': 'ಕಂಪ್ಯೂಟರ್ ವಿಷನ್ ಗುಣಮಟ್ಟ ಶ್ರೇಣೀಕರಣ',
  'Unified Farmer Command Center': 'ಏಕೀಕೃತ ರೈತ ಕಮಾಂಡ್ ಕೇಂದ್ರ',
  'Open My Dashboard': 'ನನ್ನ ಡ್ಯಾಶ್‌ಬೋರ್ಡ್ ತೆರೆಯಿರಿ',
  'Open Hub': 'ಹಬ್ ತೆರೆಯಿರಿ',
  'Find the Best Mandi': 'ಉತ್ತಮ ಮಂಡಿಯನ್ನು ಹುಡುಕಿ',
  'Compare Mandis Now': 'ಈಗ ಮಂಡಿಗಳನ್ನು ಹೋಲಿಸಿ',
  'Explore Schemes & Insights': 'ಯೋಜನೆಗಳು ಮತ್ತು ಮಾಹಿತಿಯನ್ನು ನೋಡಿ',
  'Assess Produce Quality': 'ಬೆಳೆ ಗುಣಮಟ್ಟವನ್ನು ಪರಿಶೀಲಿಸಿ',
  'Return to Home': 'ಮುಖಪುಟಕ್ಕೆ ಹಿಂತಿರುಗಿ',
  'Full Name': 'ಪೂರ್ಣ ಹೆಸರು',
  'Email Address': 'ಇಮೇಲ್ ವಿಳಾಸ',
  'Password': 'ಪಾಸ್‌ವರ್ಡ್',
  'Password (min 8 chars)': 'ಪಾಸ್‌ವರ್ಡ್ (ಕನಿಷ್ಠ 8 ಅಕ್ಷರಗಳು)',
  'Phone Number (Optional)': 'ಫೋನ್ ಸಂಖ್ಯೆ (ಐಚ್ಛಿಕ)',
  'Phone (Optional)': 'ಫೋನ್ (ಐಚ್ಛಿಕ)',
  'Cancel': 'ರದ್ದುಮಾಡಿ',
  'Close': 'ಮುಚ್ಚಿ',
  'Close Audit': 'ಪರಿಶೀಲನೆ ಮುಚ್ಚಿ',
  'Retry': 'ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ',
  'Got it': 'ಸರಿ',
  'New Run': 'ಹೊಸ ಚಾಲನೆ',

  // Recommendations Page Cards & Waterfall
  'Karnataka Mandi Recommendation & Comparison': 'ಕರ್ನಾಟಕ ಮಂಡಿ ಶಿಫಾರಸು ಮತ್ತು ಹೋಲಿಕೆ',
  'Ranked by estimated net take-home earnings after deducting transport freight, statutory APMC cess, and mandi handling charges.':
    'ಸಾಗಣೆ ವೆಚ್ಚ, ಶಾಸನಬದ್ಧ ಎಪಿಎಂಸಿ ಶುಲ್ಕ ಮತ್ತು ಮಂಡಿ ನಿರ್ವಹಣಾ ವೆಚ್ಚಗಳನ್ನು ಕಳೆದ ನಂತರ ಅಂದಾಜು ನಿವ್ವಳ ಆದಾಯದ ಆಧಾರದ ಮೇಲೆ ಶ್ರೇಣೀಕರಿಸಲಾಗಿದೆ.',
  'Specify your harvest volume, origin farm district, and transport method.':
    'ನಿಮ್ಮ ಬೆಳೆ ಪ್ರಮಾಣ, ಮೂಲ ಜಿಲ್ಲೆ ಮತ್ತು ಸಾಗಣೆ ವಿಧಾನವನ್ನು ನಮೂದಿಸಿ.',
  '1. Select Agricultural Commodity': '1. ಕೃಷಿ ಬೆಳೆಯನ್ನು ಆಯ್ಕೆಮಾಡಿ',
  '2. Produce Volume': '2. ಬೆಳೆ ಪ್ರಮಾಣ',
  '3. Origin Farm District (Karnataka)': '3. ಮೂಲ ಜಮೀನು ಜಿಲ್ಲೆ (ಕರ್ನಾಟಕ)',
  '4. Transport Vehicle Selection': '4. ಸಾಗಣೆ ವಾಹನ ಆಯ್ಕೆ',
  'I have a negotiated transporter rate per km (custom override)':
    'ನನ್ನ ಬಳಿ ಪ್ರತಿ ಕಿ.ಮೀ.ಗೆ ಒಪ್ಪಿದ ಸಾಗಣೆ ದರ ಇದೆ',
  'Kilograms (kg)': 'ಕಿಲೋಗ್ರಾಂ (kg)',
  'Quintals (q)': 'ಕ್ವಿಂಟಾಲ್ (q)',
  'Optimal Net Profit Pick': 'ಅತ್ಯುತ್ತಮ ನಿವ್ವಳ ಲಾಭದ ಆಯ್ಕೆ',
  '#1 Pick': '#1 ಆಯ್ಕೆ',
  'Recommended Choice': 'ಶಿಫಾರಸು ಮಾಡಿದ ಆಯ್ಕೆ',
  'Closest Mandi': 'ಹತ್ತಿರದ ಮಂಡಿ',
  'Closest market with highest net take-home': 'ಅತಿ ಹೆಚ್ಚು ನಿವ್ವಳ ಆದಾಯದ ಹತ್ತಿರದ ಮಂಡಿ',
  'Origin District': 'ಮೂಲ ಜಿಲ್ಲೆ',
  'Origin Farm District': 'ಮೂಲ ಜಮೀನು ಜಿಲ್ಲೆ',
  'Destination APMC': 'ಗಮ್ಯಸ್ಥಾನ ಎಪಿಎಂಸಿ',
  'Destination APMC Mandi': 'ಗಮ್ಯಸ್ಥಾನ ಎಪಿಎಂಸಿ ಮಂಡಿ',
  'Estimated Net Take-Home Earnings': 'ಅಂದಾಜು ನಿವ್ವಳ ಆದಾಯ',
  'Transparent Financial Calculation Breakdown & Cost Audit': 'ಪಾರದರ್ಶಕ ಹಣಕಾಸು ಲೆಕ್ಕಾಚಾರ ಮತ್ತು ವೆಚ್ಚ ಪರಿಶೀಲನೆ',
  'Financial Waterfall Calculation': 'ಹಣಕಾಸು ಲೆಕ್ಕಾಚಾರ ವಿವರ',
  'Total Selling Deductions': 'ಒಟ್ಟು ಮಾರಾಟ ಕಡಿತಗಳು',
  'Analyzing Karnataka APMC Markets...': 'ಕರ್ನಾಟಕ ಎಪಿಎಂಸಿ ಮಾರುಕಟ್ಟೆಗಳನ್ನು ವಿಶ್ಲೇಷಿಸಲಾಗುತ್ತಿದೆ...',
  'Calculating highway distances, vehicle freight rates, and net take-home earnings across candidate mandis.':
    'ಹೆದ್ದಾರಿ ದೂರ, ವಾಹನ ಸಾಗಣೆ ದರ ಮತ್ತು ನಿವ್ವಳ ಆದಾಯವನ್ನು ಲೆಕ್ಕಾಚಾರ ಮಾಡಲಾಗುತ್ತಿದೆ.',
  'Note: Figures represent automated decision estimates and do not guarantee final spot auction bids.':
    'ಗಮನಿಸಿ: ಅಂಕಿಅಂಶಗಳು ಸ್ವಯಂಚಾಲಿತ ಅಂದಾಜುಗಳಾಗಿವೆ; ಅಂತಿಮ ಹರಾಜು ಬೆಲೆಯನ್ನು ಖಾತರಿಪಡಿಸುವುದಿಲ್ಲ.',
  'Spring Boot Financial Calculation Standard': 'ಹಣಕಾಸು ಲೆಕ್ಕಾಚಾರ ಮಾನದಂಡ',
  'Quality Grade Tier (Option B Grade-Tiered Benchmarking)': 'ಗುಣಮಟ್ಟ ಶ್ರೇಣಿ (ಬೆಳೆ ಗುಣಮಟ್ಟ ಆಧಾರಿತ ದರ)',

  // En-Route Buyers Page & Cards
  'En-Route Buyer Discovery & Split-Lot Deal Audit': 'ಮಾರ್ಗಮಧ್ಯೆ ಖರೀದಿದಾರರ ಹುಡುಕಾಟ ಮತ್ತು ವಿಭಜಿತ ಮಾರಾಟ ಪರಿಶೀಲನೆ',
  'Transit Highway': 'ಸಾಗಣೆ ಹೆದ್ದಾರಿ',
  'Transit Route': 'ಸಾಗಣೆ ಮಾರ್ಗ',
  'Highway Corridor': 'ಹೆದ್ದಾರಿ ಕಾರಿಡಾರ್',
  'En-Route Waypoints': 'ಮಾರ್ಗಮಧ್ಯೆ ನಿಲ್ದಾಣಗಳು',
  'Buyer Type': 'ಖರೀದಿದಾರರ ವಿಧ',
  'Buyer Offered Rate': 'ಖರೀದಿದಾರರ ದರ',
  'Offered Direct Rate': 'ನೇರ ಖರೀದಿ ದರ',
  'Mandi Benchmark Rate': 'ಮಂಡಿ ಮಾದರಿ ದರ',
  'Option A: Standard Mandi Sale': 'ಆಯ್ಕೆ A: ಸಾಮಾನ್ಯ ಮಂಡಿ ಮಾರಾಟ',
  'Option B: Hybrid Route Deal': 'ಆಯ್ಕೆ B: ಮಿಶ್ರ ಮಾರ್ಗ ಮಾರಾಟ',
  '100% Volume to Mandi': '100% ಪ್ರಮಾಣ ಮಂಡಿಗೆ',
  'Combined Net Take-Home': 'ಒಟ್ಟು ಸಂಯೋಜಿತ ನಿವ್ವಳ ಆದಾಯ',
  'Net Farmer Economic Advantage': 'ರೈತರಿಗೆ ನಿವ್ವಳ ಆರ್ಥಿಕ ಲಾಭ',
  'Split-Lot Route Profit Audit': 'ವಿಭಜಿತ ಮಾರಾಟ ಲಾಭ ಪರಿಶೀಲನೆ',
  'Direct Sale APMC Cess Exemption': 'ನೇರ ಮಾರಾಟ ಎಪಿಎಂಸಿ ಶುಲ್ಕ ವಿನಾಯಿತಿ',
  'Negotiate Agreed Rate with Buyer': 'ಖರೀದಿದಾರರೊಂದಿಗೆ ಒಪ್ಪಿದ ದರ ಚರ್ಚಿಸಿ',
  'Recommended Strategy': 'ಶಿಫಾರಸು ಮಾಡಿದ ತಂತ್ರ',
  'Verified Commercial Buyers Located Along This Highway:': 'ಈ ಹೆದ್ದಾರಿಯಲ್ಲಿರುವ ಪರಿಶೀಲಿತ ವಾಣಿಜ್ಯ ಖರೀದಿದಾರರು:',
  'No buyers found for the active filter combination': 'ಈ ಫಿಲ್ಟರ್‌ಗೆ ಯಾವುದೇ ಖರೀದಿದಾರರು ಕಂಡುಬಂದಿಲ್ಲ',
  'Search Landmark / Name': 'ಸ್ಥಳ / ಹೆಸರು ಹುಡುಕಿ',
  'Truckload Lot (Kg)': 'ಟ್ರಕ್ ಲೋಡ್ ಪ್ರಮಾಣ (Kg)',
  'Total Truckload': 'ಒಟ್ಟು ಟ್ರಕ್ ಲೋಡ್',
  'Drop-off Lot': 'ಮಾರ್ಗಮಧ್ಯೆ ನೀಡುವ ಪ್ರಮಾಣ',
  'Auction remainder': 'ಉಳಿದ ಪ್ರಮಾಣ ಹರಾಜಿಗೆ',
  'Auction remaining lot': 'ಉಳಿದ ಪ್ರಮಾಣವನ್ನು ಮಂಡಿಯಲ್ಲಿ ಮಾರಾಟ ಮಾಡಿ',
  'Freight (covers full trip)': 'ಸಾಗಣೆ ವೆಚ್ಚ (ಪೂರ್ಣ ಪ್ರಯಾಣ)',

  // AgriVision Quality Page & Cards
  'AgriVision Crop Quality Assessment': 'ಅಗ್ರಿವಿಷನ್ ಬೆಳೆ ಗುಣಮಟ್ಟ ಮೌಲ್ಯಮಾಪನ',
  'Upload Harvest Photo for Quality Assessment': 'ಗುಣಮಟ್ಟ ಪರಿಶೀಲನೆಗಾಗಿ ಬೆಳೆ ಫೋಟೋ ಅಪ್‌ಲೋಡ್ ಮಾಡಿ',
  'Drag and drop your crop photo here, or browse files from your smartphone or computer (JPG, PNG).':
    'ನಿಮ್ಮ ಬೆಳೆ ಫೋಟೋವನ್ನು ಇಲ್ಲಿ ಎಳೆದು ಬಿಡಿ ಅಥವಾ ಫೋನ್/ಕಂಪ್ಯೂಟರ್‌ನಿಂದ ಆಯ್ಕೆಮಾಡಿ (JPG, PNG).',
  'Capture with Camera': 'ಕ್ಯಾಮೆರಾದಿಂದ ಸೆರೆಹಿಡಿಯಿರಿ',
  'Browse Gallery': 'ಗ್ಯಾಲರಿಯಿಂದ ಆಯ್ಕೆಮಾಡಿ',
  'Inspecting Crop Specimen...': 'ಬೆಳೆ ಮಾದರಿಯನ್ನು ಪರಿಶೀಲಿಸಲಾಗುತ್ತಿದೆ...',
  'Transparent Computer Vision Metrics': 'ಪಾರದರ್ಶಕ ಕಂಪ್ಯೂಟರ್ ವಿಷನ್ ಮಾಪನಗಳು',
  'Visual Defect Detection': 'ದೃಶ್ಯ ದೋಷ ಪತ್ತೆ',
  'Defects Found:': 'ಕಂಡುಬಂದ ದೋಷಗಳು:',
  'Why Quality Grading Shapes Farmer Profit': 'ಗುಣಮಟ್ಟ ಶ್ರೇಣೀಕರಣವು ರೈತರ ಲಾಭವನ್ನು ಹೇಗೆ ಹೆಚ್ಚಿಸುತ್ತದೆ',
  'Grade A Price Optimization': 'ಗ್ರೇಡ್ A ಬೆಲೆ ಉತ್ತಮಗೊಳಿಸುವಿಕೆ',
  'Prevent Freight Waste on Grade C': 'ಗ್ರೇಡ್ C ಮೇಲಿನ ಸಾಗಣೆ ವ್ಯರ್ಥವನ್ನು ತಡೆಯಿರಿ',
  'Auto-Detect (AI Model)': 'ಸ್ವಯಂ-ಪತ್ತೆ (AI ಮಾದರಿ)',
  'Auto-Detect': 'ಸ್ವಯಂ-ಪತ್ತೆ',
  'Select Crop Classification (Optional Auto-Detect Available)': 'ಬೆಳೆ ವಿಧವನ್ನು ಆಯ್ಕೆಮಾಡಿ (ಐಚ್ಛಿಕ ಸ್ವಯಂ-ಪತ್ತೆ ಲಭ್ಯ)',

  // Schemes & Insights Page & Cards
  'Government Schemes & Agricultural Insights': 'ಸರ್ಕಾರಿ ಯೋಜನೆಗಳು ಮತ್ತು ಕೃಷಿ ಮಾಹಿತಿ',
  'Sourced Crop & District Advisories': 'ಬೆಳೆ ಮತ್ತು ಜಿಲ್ಲಾ ಕೃಷಿ ಸಲಹೆಗಳು',
  'Next Crop & Profit Advisor': 'ಮುಂದಿನ ಬೆಳೆ ಮತ್ತು ಲಾಭ ಸಲಹೆಗಾರ',
  'Multi-Factor Next Crop Engine': 'ಬಹು-ಅಂಶಗಳ ಮುಂದಿನ ಬೆಳೆ ಎಂಜಿನ್',
  'Ranks follow-up crops by agronomic rotation fit, live 14-day district weather, and verified GoI MSP / AGMARKNET net returns per acre.':
    'ಬೆಳೆ ಪರಿಭ್ರಮಣೆ, 14-ದಿನದ ಜಿಲ್ಲಾ ಹವಾಮಾನ ಮತ್ತು ಅಧಿಕೃತ MSP / AGMARKNET ಎಕರೆವಾರು ನಿವ್ವಳ ಆದಾಯದ ಆಧಾರದ ಮೇಲೆ ಮುಂದಿನ ಬೆಳೆಗಳನ್ನು ಶ್ರೇಣೀಕರಿಸುತ್ತದೆ.',
  'Scheme Overview': 'ಯೋಜನೆ ಸಾರಾಂಶ',
  'Benefits Summary': 'ಪ್ರಯೋಜನಗಳ ಸಾರಾಂಶ',
  'Published Benefit Summary': 'ಪ್ರಕಟಿತ ಪ್ರಯೋಜನ ಸಾರಾಂಶ',
  'Potential Eligibility Assessment': 'ಸಂಭಾವ್ಯ ಅರ್ಹತೆ ಮೌಲ್ಯಮಾಪನ',
  'Potentially Eligible Only': 'ಅರ್ಹರಾಗಬಹುದಾದವು ಮಾತ್ರ',
  'Official Scheme Breakdown & Application Checklist': 'ಅಧಿಕೃತ ಯೋಜನೆ ವಿವರ ಮತ್ತು ಅರ್ಜಿ ಪಟ್ಟಿ',
  'Official Conditions to Verify Before Applying': 'ಅರ್ಜಿ ಸಲ್ಲಿಸುವ ಮೊದಲು ಪರಿಶೀಲಿಸಬೇಕಾದ ಅಧಿಕೃತ ಷರತ್ತುಗಳು',
  'Administering Authority & Deadline': 'ನಿರ್ವಹಣಾ ಪ್ರಾಧಿಕಾರ ಮತ್ತು ಕೊನೆಯ ದಿನಾಂಕ',
  'Reset Scheme Filters': 'ಯೋಜನೆ ಫಿಲ್ಟರ್ ಮರುಹೊಂದಿಸಿ',
  'Reset Insight Filters': 'ಮಾಹಿತಿ ಫಿಲ್ಟರ್ ಮರುಹೊಂದಿಸಿ',
  'Soil Type': 'ಮಣ್ಣಿನ ವಿಧ',
  'Irrigation': 'ನೀರಾವರಿ',
  'Season': 'ಋತು',
  'Farmer Category': 'ರೈತ ವರ್ಗ',
  'Land Area (Acres)': 'ಜಮೀನಿನ ವಿಸ್ತೀರ್ಣ (ಎಕರೆ)',
  'Temp Range': 'ತಾಪಮಾನ ಶ್ರೇಣಿ',
  'Expected Rain': 'ನಿರೀಕ್ಷಿತ ಮಳೆ',
  'Est. Net / Acre': 'ಅಂದಾಜು ನಿವ್ವಳ / ಎಕರೆ',
  'Weather forecast currently unavailable.': 'ಹವಾಮಾನ ಮುನ್ಸೂಚನೆ ಪ್ರಸ್ತುತ ಲಭ್ಯವಿಲ್ಲ.',
  'Read Full Extension Note': 'ಪೂರ್ಣ ಕೃಷಿ ಟಿಪ್ಪಣಿ ಓದಿ',
  'Hide Full Extension Note': 'ಪೂರ್ಣ ಕೃಷಿ ಟಿಪ್ಪಣಿ ಮರೆಮಾಡಿ',

  // Farmer Dashboard Cards
  'Sync from Profile': 'ಪ್ರೊಫೈಲ್‌ನಿಂದ ಸಿಂಕ್ ಮಾಡಿ',
  'Recent Mandi Comparisons': 'ಇತ್ತೀಚಿನ ಮಂಡಿ ಹೋಲಿಕೆಗಳು',
  'Recent AgriVision Scans': 'ಇತ್ತೀಚಿನ ಅಗ್ರಿವಿಷನ್ ಸ್ಕ್ಯಾನ್‌ಗಳು',
  'Saved automatically from your calculations': 'ನಿಮ್ಮ ಲೆಕ್ಕಾಚಾರಗಳಿಂದ ಸ್ವಯಂಚಾಲಿತವಾಗಿ ಉಳಿಸಲಾಗಿದೆ',
  'Saved visual grade estimates for your produce': 'ನಿಮ್ಮ ಬೆಳೆಯ ದೃಶ್ಯ ಗುಣಮಟ್ಟ ಅಂದಾಜುಗಳು',
  'Add your farm location and acreage to auto-sync Schemes Eligibility, Next-Crop Profit totals, Weather, and Mandi Recommendations.':
    'ಯೋಜನೆ ಅರ್ಹತೆ, ಮುಂದಿನ ಬೆಳೆ ಲಾಭ, ಹವಾಮಾನ ಮತ್ತು ಮಂಡಿ ಶಿಫಾರಸುಗಳನ್ನು ಸ್ವಯಂ-ಸಿಂಕ್ ಮಾಡಲು ನಿಮ್ಮ ಜಮೀನಿನ ಸ್ಥಳ ಮತ್ತು ವಿಸ್ತೀರ್ಣವನ್ನು ಸೇರಿಸಿ.',
  'Full farm context active': 'ಪೂರ್ಣ ಜಮೀನು ಸಂದರ್ಭ ಸಕ್ರಿಯವಾಗಿದೆ',
  'Guest Context Mode': 'ಅತಿಥಿ ಮೋಡ್',
  'Matched to Context': 'ಸಂದರ್ಭಕ್ಕೆ ಹೊಂದಿಕೆಯಾಗಿದೆ',
  'All Crops': 'ಎಲ್ಲಾ ಬೆಳೆಗಳು',
  'Select Commodity': 'ಬೆಳೆ ಆಯ್ಕೆಮಾಡಿ',
  'Historical Price Trends': 'ಐತಿಹಾಸಿಕ ಬೆಲೆ ಪ್ರವೃತ್ತಿಗಳು',
  'Loading Price Trends...': 'ಬೆಲೆ ಪ್ರವೃತ್ತಿಗಳು ಲೋಡ್ ಆಗುತ್ತಿವೆ...',
  'No historical records found matching your filters.': 'ನಿಮ್ಮ ಫಿಲ್ಟರ್‌ಗಳಿಗೆ ಹೊಂದಿಕೆಯಾಗುವ ಐತಿಹಾಸಿಕ ದಾಖಲೆಗಳು ಕಂಡುಬಂದಿಲ್ಲ.',
  'No Mandi Trends to Display': 'ತೋರಿಸಲು ಯಾವುದೇ ಮಂಡಿ ಪ್ರವೃತ್ತಿಗಳಿಲ್ಲ',
  'Monitored APMC Mandis': 'ಪರಿಶೀಲಿತ ಎಪಿಎಂಸಿ ಮಂಡಿಗಳು',
  'Tracked Commodities': 'ಟ್ರ್ಯಾಕ್ ಮಾಡಿದ ಬೆಳೆಗಳು',
  'Time Window': 'ಸಮಯ ಅವಧಿ',
  'Showing': 'ತೋರಿಸಲಾಗುತ್ತಿದೆ',
  'Page': 'ಪುಟ',
  'Review': 'ಪರಿಶೀಲಿಸಿ',
  'Recent Ingestion Batches': 'ಇತ್ತೀಚಿನ ದತ್ತಾಂಶ ಬ್ಯಾಚ್‌ಗಳು',
  'Administrative Audit Trail': 'ಆಡಳಿತಾತ್ಮಕ ಆಡಿಟ್ ದಾಖಲೆ',
  'Data Governance': 'ದತ್ತಾಂಶ ಆಡಳಿತ',
};

/**
 * Translates an English UI string to Kannada using exact lookup,
 * case-insensitive lookup, or common dynamic pattern rules.
 */
export function translateToKannada(raw: string): string | null {
  const normalized = raw.replace(/\s+/g, ' ').trim();
  if (!normalized || normalized.length < 2) return null;
  if (/^[\d₹.,+\-%/:()|\s]+$/.test(normalized)) return null;

  // Strip optional leading bullet so "• Official AGMARKNET Verified" still matches
  const bulletMatch = normalized.match(/^([•|·]\s*)(.+)$/);
  if (bulletMatch) {
    const innerKn = translateToKannada(bulletMatch[2]);
    return innerKn ? `${bulletMatch[1]}${innerKn}` : null;
  }

  if (EN_TO_KN[normalized]) {
    return EN_TO_KN[normalized];
  }

  // Case-insensitive match
  const lower = normalized.toLowerCase();
  for (const [en, kn] of Object.entries(EN_TO_KN)) {
    if (en.toLowerCase() === lower) {
      return kn;
    }
  }

  // Dynamic patterns
  const kmMatch = normalized.match(/^([\d.,]+)\s*km\s+away$/i);
  if (kmMatch) return `${kmMatch[1]} ಕಿ.ಮೀ ದೂರದಲ್ಲಿ`;

  const qtlMatch = normalized.match(/^([₹\d,]+)\s*\/\s*quintal$/i);
  if (qtlMatch) return `${qtlMatch[1]} / ಕ್ವಿಂಟಾಲ್`;

  const bestFitMatch = normalized.match(/^Best fit for\s+([\d.,]+)\s*kg$/i);
  if (bestFitMatch) return `${bestFitMatch[1]} kg ಗೆ ಉತ್ತಮ ಆಯ್ಕೆ`;

  const rateCapMatch = normalized.match(/^(₹[\d,]+)\/km\s*\(up to\s*([\d.,]+)\s*kg\)$/i);
  if (rateCapMatch) return `${rateCapMatch[1]}/ಕಿ.ಮೀ (${rateCapMatch[2]} kg ವರೆಗೆ)`;

  const perKgNetMatch = normalized.match(/^\((₹[\d.,]+)\/kg net\)$/i);
  if (perKgNetMatch) return `(${perKgNetMatch[1]}/kg ನಿವ್ವಳ)`;

  const perKmMatch = normalized.match(/^\((₹[\d.,]+)\/km\)$/i);
  if (perKmMatch) return `(${perKmMatch[1]}/ಕಿ.ಮೀ)`;

  const findBuyersMatch = normalized.match(/^Find Buyers On The Way\s*\((.+?)\s*→\s*(.+?)\)$/i);
  if (findBuyersMatch) {
    const fromKn = EN_TO_KN[findBuyersMatch[1].trim()] || findBuyersMatch[1].trim();
    const toKn = EN_TO_KN[findBuyersMatch[2].trim()] || findBuyersMatch[2].trim();
    return `ಮಾರ್ಗಮಧ್ಯೆ ಖರೀದಿದಾರರನ್ನು ಹುಡುಕಿ (${fromKn} → ${toKn})`;
  }

  const buyersListedMatch = normalized.match(/^(\d+)\s+Buyers Listed$/i);
  if (buyersListedMatch) return `${buyersListedMatch[1]} ಖರೀದಿದಾರರು ಪಟ್ಟಿಯಲ್ಲಿದ್ದಾರೆ`;

  const buyersCountMatch = normalized.match(/^(\d+)\s+Buyers?$/i);
  if (buyersCountMatch) return `${buyersCountMatch[1]} ಖರೀದಿದಾರರು`;

  const enRouteCountMatch = normalized.match(/^(\d+)\s+En-Route$/i);
  if (enRouteCountMatch) return `${enRouteCountMatch[1]} ಮಾರ್ಗಮಧ್ಯೆ`;

  const totalRouteMatch = normalized.match(/^([\d.,]+)\s*km total route$/i);
  if (totalRouteMatch) return `ಒಟ್ಟು ಮಾರ್ಗ ${totalRouteMatch[1]} ಕಿ.ಮೀ`;

  const viaMatch = normalized.match(/^Via:\s*(.+)$/i);
  if (viaMatch) {
    const viaKn = viaMatch[1].split(',').map((p) => EN_TO_KN[p.trim()] || p.trim()).join(', ');
    return `ಮಾರ್ಗ: ${viaKn}`;
  }

  const corridorMatch = normalized.match(/^(NH-\d+)\s+TRANSIT CORRIDOR$/i);
  if (corridorMatch) return `${corridorMatch[1]} ಸಾಗಣೆ ಕಾರಿಡಾರ್`;

  const districtStateMatch = normalized.match(/^(.+?),\s*Karnataka$/i);
  if (districtStateMatch) {
    const distKn = EN_TO_KN[districtStateMatch[1].trim()] || districtStateMatch[1].trim();
    return `${distKn}, ಕರ್ನಾಟಕ`;
  }

  const recSummaryMatch = normalized.match(
    /^(.+?)\s+is both your closest mandi \(approx\.\s*([\d.,]+)\s*km\) and provides the optimal net take-home return of Rs\.\s*([\d.,]+)\s+for your\s+(.+?)\s+produce\.?$/i
  );
  if (recSummaryMatch) {
    const mandiKn = EN_TO_KN[recSummaryMatch[1].trim()] || recSummaryMatch[1].trim();
    const cropKn = EN_TO_KN[recSummaryMatch[4].trim()] || recSummaryMatch[4].trim();
    return `${mandiKn} ನಿಮ್ಮ ಅತ್ಯಂತ ಹತ್ತಿರದ ಮಂಡಿಯಾಗಿದ್ದು (ಅಂದಾಜು ${recSummaryMatch[2]} ಕಿ.ಮೀ), ನಿಮ್ಮ ${cropKn} ಬೆಳೆಗೆ ರೂ. ${recSummaryMatch[3]} ಅತ್ಯುತ್ತಮ ನಿವ್ವಳ ಆದಾಯವನ್ನು ನೀಡುತ್ತದೆ.`;
  }

  const recSummaryAltMatch = normalized.match(
    /^(.+?)\s+provides the optimal net take-home return of Rs\.\s*([\d.,]+)\s*\(approx\.\s*([\d.,]+)\s*km\)\s*for your\s+(.+?)\s+produce\.?$/i
  );
  if (recSummaryAltMatch) {
    const mandiKn = EN_TO_KN[recSummaryAltMatch[1].trim()] || recSummaryAltMatch[1].trim();
    const cropKn = EN_TO_KN[recSummaryAltMatch[4].trim()] || recSummaryAltMatch[4].trim();
    return `${mandiKn} ನಿಮ್ಮ ${cropKn} ಬೆಳೆಗೆ (ಅಂದಾಜು ${recSummaryAltMatch[3]} ಕಿ.ಮೀ) ರೂ. ${recSummaryAltMatch[2]} ಅತ್ಯುತ್ತಮ ನಿವ್ವಳ ಆದಾಯವನ್ನು ನೀಡುತ್ತದೆ.`;
  }

  const nextCropMatch = normalized.match(/^Top Next Crop\s*\(after\s+([^)]+)\)$/i);
  if (nextCropMatch) {
    const cropKn = EN_TO_KN[nextCropMatch[1].trim()] || nextCropMatch[1].trim();
    return `ಉತ್ತಮ ಮುಂದಿನ ಬೆಳೆ (${cropKn} ನಂತರ)`;
  }

  const benchmarkMatch = normalized.match(/^Benchmark Market Returns for\s+(.+)$/i);
  if (benchmarkMatch) {
    const cropKn = EN_TO_KN[benchmarkMatch[1].trim()] || benchmarkMatch[1].trim();
    return `${cropKn} ಮಾರುಕಟ್ಟೆ ದರ ಹೋಲಿಕೆ`;
  }

  return null;
}
