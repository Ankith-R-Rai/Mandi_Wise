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
  'Ginger(Green)': 'ಹಸಿ ಶುಂಠಿ',
  'Ridgeguard(Tori)': 'ಹೀರೆಕಾಯಿ',
  'Chilly Capsicum': 'ಮೆಣಸಿನಕಾಯಿ ಕ್ಯಾಪ್ಸಿಕಂ',
  'Tomato (Hybrid & Local)': 'ಟೊಮೆಟೊ (ಹೈಬ್ರಿಡ್ ಮತ್ತು ಸ್ಥಳೀಯ)',
  'Onion (Red & Bellary)': 'ಈರುಳ್ಳಿ (ಕೆಂಪು ಮತ್ತು ಬಳ್ಳಾರಿ)',
  'Potato (Jyoti & Local)': 'ಆಲೂಗಡ್ಡೆ (ಜ್ಯೋತಿ ಮತ್ತು ಸ್ಥಳೀಯ)',
  'Kolar APMC (Tomato Capital)': 'ಕೋಲಾರ ಎಪಿಎಂಸಿ (ಟೊಮೆಟೊ ರಾಜಧಾನಿ)',
  'Bengaluru Yeshwanthpur APMC': 'ಬೆಂಗಳೂರು ಯಶವಂತಪುರ ಎಪಿಎಂಸಿ',
  'Mysuru Bandipalya APMC': 'ಮೈಸೂರು ಬಂಡಿಪಾಳ್ಯ ಎಪಿಎಂಸಿ',
  'Hubli Amaragol APMC': 'ಹುಬ್ಬಳ್ಳಿ ಅಮರಗೋಳ ಎಪಿಎಂಸಿ',
  'Belagavi Border APMC': 'ಬೆಳಗಾವಿ ಗಡಿ ಎಪಿಎಂಸಿ',
  'Davanagere Central APMC': 'ದಾವಣಗೆರೆ ಕೇಂದ್ರ ಎಪಿಎಂಸಿ',
  'Hospet APMC': 'ಹೊಸಪೇಟೆ ಎಪಿಎಂಸಿ',
  'Ramanagara APMC': 'ರಾಮನಗರ ಎಪಿಎಂಸಿ',
};

/**
 * Translates an English UI string to Kannada using exact lookup,
 * or case-insensitive lookup, returning the original if no match exists.
 */
export function translateToKannada(raw: string): string | null {
  const normalized = raw.replace(/\s+/g, ' ').trim();
  if (!normalized || normalized.length < 2) return null;
  if (/^[\d₹.,+\-%/:()|\s]+$/.test(normalized)) return null;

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
  return null;
}
