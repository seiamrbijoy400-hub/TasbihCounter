/* ==========================================================================
   Tasbih Online — "The Door of Peace" / "শান্তির দরজা"
   Bilingual (English default + Bangla toggle) · Pure vanilla JS · Reduced-motion safe
   ========================================================================== */
(function () {
  'use strict';

  const reducedMotionQuery = window.matchMedia('(prefers-reduced-motion: reduce)');
  const desktopTunnelQuery = window.matchMedia('(min-width: 960px)');

  const BN_DIGITS = ['০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯'];
  let currentLang = document.documentElement.lang.toLowerCase().startsWith('bn') ? 'bn' : 'en';
  let introSkipped = reducedMotionQuery.matches;

  function formatNum(num) {
    if (currentLang !== 'bn') return String(num);
    return String(num)
      .split('')
      .map((ch) => (ch >= '0' && ch <= '9' ? BN_DIGITS[Number(ch)] : ch))
      .join('');
  }

  /* Bengali translations (English default lives directly in index.html) */
  const BN_COPY = {
    _title: 'অনলাইন তাসবিহ — বাংলা অর্থ ও রেফারেন্সসহ জিকির কাউন্টার',
    _desc: 'আরবি, বাংলা উচ্চারণ, অর্থ আর যাচাই করা হাদিস রেফারেন্সসহ ফ্রি ডিজিটাল তাসবিহ। কুরআন পাঠও এক জায়গায়। বিজ্ঞাপন ও অ্যাকাউন্ট নেই।',
    _switch_btn: 'English',
    _switch_aria: 'Switch language to English',
    _skipped: 'অ্যানিমেশন বন্ধ ✓',
    skip_content: 'মূল বিষয়বস্তুতে যান',
    nav_label: 'প্রাথমিক নেভিগেশন',
    brand_aria: 'Tasbih Online — শান্তির দরজা',
    concept_name: 'শান্তির দরজা',
    skip_intro: 'ইন্ট্রো এড়িয়ে যান',
    direct_counter: 'সরাসরি কাউন্টারে যান →',
    hero_eyebrow: 'শান্তির দরজা • ফ্রি ডিজিটাল তাসবিহ',
    hero_h1: 'অনলাইন তাসবিহ ও জিকির কাউন্টার',
    hero_sub: 'আরবি, বাংলা উচ্চারণ, অর্থ ও যাচাই করা হাদিস রেফারেন্সসহ দৈনন্দিন জিকির গণনা এবং কুরআন পাঠ—সব এক জায়গায়। কোনো বিজ্ঞাপন বা অ্যাকাউন্টের ঝামেলা নেই।',
    hero_enter: 'প্রবেশ করুন',
    hero_download_apk: 'Android অ্যাপ ডাউনলোড (APK)',
    demo_kicker: 'এখনি পরখ করুন',
    demo_title: 'তাৎক্ষণিক তাসবিহ ডেমো কাউন্টার',
    demo_desc: 'মূল সাইটে যাওয়ার আগেই নিচের ৩৩-দানার রিংয়ে ট্যাপ করে সুবহানাল্লাহ গণনা করুন। ৩৩ পূর্ণ হলেই ছোট দরজাটি খুলে যাবে।',
    demo_tap_aria: 'সুবহানাল্লাহ গণনা করতে ট্যাপ করুন (+১)',
    demo_pron: 'সুবহানাল্লাহ',
    demo_meaning_lbl: 'অর্থ:',
    demo_meaning_val: 'আল্লাহ পবিত্র',
    demo_target: '/ ৩৩',
    demo_tap_hint: 'ট্যাপ করুন (+১)',
    demo_undo: 'পূর্বাবস্থা (Undo)',
    demo_reset: 'পুনরায় শুরু',
    demo_pill: '৩৩ বারে দরজা খুলবে',
    demo_haptic: 'হ্যাপটিক ভাইব্রেশন সমর্থিত ডিভাইসে প্রতিটি ট্যাপে সূক্ষ্ম স্পন্দন অনুভূত হবে।',
    demo_done_badge: 'মাশাআল্লাহ, ৩৩ বার পূর্ণ হয়েছে',
    demo_done_text: 'পূর্ণাঙ্গ ইতিহাস, লক্ষ্য ও অন্যান্য জিকিরসহ মূল কাউন্টারে চালিয়ে যান।',
    demo_done_cta: 'মূল সাইটে চালিয়ে যান →',
    why_kicker: 'কেন Tasbih Online',
    why_title: 'সহজ, নির্ভুল ও মনোযোগী জিকিরের জন্য তৈরি',
    why_1_t: 'যাচাই করা রেফারেন্স',
    why_1_p: 'প্রতিটি জিকিরের সাথে আরবি পাঠ, অর্থ ও যাচাই করা হাদিস রেফারেন্স স্পষ্টভাবে যুক্ত রয়েছে, যাতে নির্ভরযোগ্য উৎস দেখেই পড়তে পারেন।',
    why_2_t: 'স্বাভাবিক বাংলা ও ইংরেজি',
    why_2_p: 'যান্ত্রিক অনুবাদ নয়—স্বাভাবিক, পরিষ্কার বাংলা উচ্চারণ ও অর্থের পাশাপাশি সম্পূর্ণ ইংরেজি সংস্করণও রয়েছে সবার ব্যবহারের সুবিধার্থে।',
    why_3_t: 'একই জায়গায় কুরআন',
    why_3_p: 'তাসবিহ গণনার পাশাপাশি আলাদা কোনো অ্যাপ ইনস্টল না করেই একই সাইটে সূরা, পারা ও হিজব অনুযায়ী কুরআন পাঠ করা যায়।',
    feat_kicker: '১১টি মূল সুবিধা',
    feat_title: 'দৈনন্দিন আমল সহজ করার সম্পূর্ণ ব্যবস্থা',
    feat_desc: 'মোবাইলে সোয়াইপ করে আর ডেস্কটপে বাঁকানো ৩ডি টানেলের ভেতর দিয়ে প্রতিটি কার্ড ঘুরে দেখুন।',
    tunnel_aria: 'ফিচার গ্যালারি নিয়ন্ত্রণ',
    tunnel_prev: '← আগেরটি',
    tunnel_next: 'পরেরটি →',
    f1_n: '০১',
    f1_t: 'ট্যাপ কাউন্টার, কমানো ও পূর্বাবস্থা',
    f1_p: 'বড় ট্যাপ এলাকায় সহজে গণনা করুন। ভুল চাপ পড়লে এক কমানো কিংবা পূর্বাবস্থায় (Undo) ফিরে যাওয়ার সুবিধা আছে।',
    f2_n: '০২',
    f2_t: '১, ৫ ও ১০ করে গণনা',
    f2_p: 'প্রয়োজন অনুযায়ী এক ট্যাপে ১ করে বাড়ানোর পাশাপাশি একবারে ৫ অথবা ১০ করে যোগ করার বিকল্প বেছে নিতে পারবেন।',
    f3_n: '০৩',
    f3_t: '৩৩, ৯৯, ১০০ বা কাস্টম লক্ষ্য',
    f3_p: 'নির্ধারিত ৩৩, ৯৯, ১০০ কিংবা নিজের মতো লক্ষ্য ঠিক করুন। লক্ষ্য পূরণ হলেও কাউন্টার থামে না—গণনা চলতে থাকে।',
    f4_n: '০৪',
    f4_t: 'নিরিবিলি ফোকাস মোড',
    f4_p: 'বাড়তি মেনু ও লেখা আড়াল করে কেবল জিকির ও সংখ্যার ওপর মনোযোগ রাখতে এক ট্যাপে ফোকাস মোড চালু করা যায়।',
    f5_n: '০৫',
    f5_t: 'নিজের জিকির যোগ করুন',
    f5_p: 'সংগ্রহের বাইরেও আপনার পছন্দের যেকোনো জিকির বা দোয়া নিজেই যোগ করে আলাদাভাবে গণনা ও সংরক্ষণ করতে পারবেন।',
    f6_n: '০৬',
    f6_t: 'রিলোড ও অফলাইনেও অটুট',
    f6_p: 'পেজ রিলোড বা ব্রাউজার বন্ধ হলেও আপনার গণনা হারিয়ে যায় না, আর ইন্টারনেট সংযোগ ছাড়া অফলাইনেও কাজ করে।',
    f7_n: '০৭',
    f7_t: 'ইতিহাস ও পরিসংখ্যান',
    f7_p: 'প্রতিদিনের গণনা ও মোট জিকিরের পরিসংখ্যান পরিচ্ছন্নভাবে দেখে নিজের নিয়মিত অভ্যাস সম্পর্কে স্পষ্ট ধারণা রাখুন।',
    f8_n: '০৮',
    f8_t: 'জিকির সংগ্রহ ও নামাজের পরের নির্দেশিকা',
    f8_p: 'অর্থ ও রেফারেন্সসহ সমৃদ্ধ জিকির সংগ্রহ এবং নামাজের পরের তাসবিহ ও জিকিরের ধারাবাহিক নির্দেশিকা একই সাথে পাবেন।',
    f9_n: '০৯',
    f9_t: 'পূর্ণাঙ্গ কুরআন পাঠ',
    f9_p: 'সূরা, পারা (জুজ), হিজব ও সিজদার আয়াত তালিকা, ব্যক্তিগত বুকমার্ক এবং দ্রুত সার্চ সুবিধাসহ কুরআন পড়তে পারবেন।',
    f10_n: '১০',
    f10_t: 'বাংলা ও ইংরেজি দুই ভাষা',
    f10_p: 'এক ক্লিকেই স্বাভাবিক বাংলা ও ইংরেজি ভাষার মধ্যে পরিবর্তন করুন—পরিবার বা ভিন্ন ভাষাভাষী সবার জন্যই উপযোগী।',
    f11_n: '১১',
    f11_t: 'ব্যাকআপ ও রিস্টোর',
    f11_p: 'নতুন ফোন বা অন্য ব্রাউজারে যাওয়ার সময় নিজের জিকির, কাস্টম তালিকা ও ইতিহাস সহজেই ব্যাকআপ ও রিস্টোর করুন।',
    how_kicker: 'তিনটি সহজ ধাপ',
    how_title: 'কীভাবে ব্যবহার করবেন',
    how_desc: 'কোনো নিবন্ধন বা সেটআপের ঝামেলা ছাড়াই মাত্র তিন ধাপে শুরু করা যায়।',
    step_1_t: 'একটি জিকির বেছে নিন',
    step_1_p: 'জিকির সংগ্রহ থেকে নির্ধারিত তাসবিহ নির্বাচন করুন অথবা নিজের জিকির যোগ করুন।',
    step_2_t: 'লক্ষ্য ঠিক করুন',
    step_2_p: '৩৩, ৯৯, ১০০ অথবা নিজের পছন্দমতো সংখ্যা ও প্রতি ট্যাপের মান (১, ৫ বা ১০) বেছে নিন।',
    step_3_t: 'ট্যাপ করে গণনা করুন',
    step_3_p: 'স্ক্রিনে ট্যাপ করুন; আপনার গণনা স্বয়ংক্রিয়ভাবে আপনার ডিভাইসেই সংরক্ষিত থাকবে।',
    dhikr_kicker: 'বহুল পঠিত জিকির',
    dhikr_title: 'মূল সাইটে প্রতিটি জিকিরের বিস্তারিত ও কাউন্টার',
    dhikr_desc: 'যেকোনো কার্ডে ক্লিক করলে সরাসরি মূল সাইটে সেই জিকিরের অর্থ, রেফারেন্স ও ডেডিকেটেড কাউন্টার খুলে যাবে।',
    dhikr_cta: 'কাউন্টার খুলুন →',
    d1_meta: 'তাসবিহ',
    d1_name: 'সুবহানাল্লাহ',
    d1_mean: 'আল্লাহ সব ত্রুটি থেকে পবিত্র',
    d2_meta: 'তাহমিদ',
    d2_name: 'আলহামদুলিল্লাহ',
    d2_mean: 'সমস্ত প্রশংসা আল্লাহর জন্য',
    d3_meta: 'তাকবির',
    d3_name: 'আল্লাহু আকবার',
    d3_mean: 'আল্লাহ সর্বশ্রেষ্ঠ',
    d4_meta: 'ইস্তিগফার',
    d4_name: 'আস্তাগফিরুল্লাহ',
    d4_mean: 'আমি আল্লাহর কাছে ক্ষমা চাই',
    d5_meta: 'তাহলিল',
    d5_name: 'লা ইলাহা ইল্লাল্লাহ',
    d5_mean: 'আল্লাহ ছাড়া কোনো উপাস্য নেই',
    quran_kicker: 'একই ছাদের নিচে কুরআন',
    quran_title: 'তাসবিহ কাউন্টারের সাথেই নিরিবিলি কুরআন পাঠ',
    quran_desc: 'সূরা, পারা (জুজ) ও হিজব অনুযায়ী আলাদা বিন্যাস, সিজদার আয়াতের তালিকা, পছন্দের আয়াত বুকমার্ক এবং দ্রুত সার্চ—সবকিছু একই ব্রাউজারে।',
    quran_cta_main: 'কুরআন পাঠ শুরু করুন →',
    quran_cta_sajdah: 'সিজদার আয়াত দেখুন',
    sheet_head: 'কুরআন নেভিগেশন',
    sheet_r1_l: 'সূরা তালিকা',
    sheet_r1_r: 'সম্পূর্ণ পাঠ',
    sheet_r2_l: 'পারা (জুজ) ও হিজব',
    sheet_r2_r: 'দ্রুত প্রবেশ',
    sheet_r3_l: 'সিজদার আয়াত',
    sheet_r3_r: 'পৃথক তালিকা',
    sheet_r4_l: 'বুকমার্ক ও সার্চ',
    sheet_r4_r: 'ডিভাইসে সংরক্ষিত',
    privacy_sr: 'গোপনীয়তা ও নীতিমালা',
    priv_1: 'কোনো বিজ্ঞাপন নেই',
    priv_2: 'অ্যাকাউন্ট বা লগইন লাগে না',
    priv_3: 'সব গণনা কেবল আপনার ডিভাইসেই থাকে',
    faq_kicker: 'সাধারণ প্রশ্নোত্তর',
    faq_title: 'Tasbih Online সম্পর্কে প্রায়ই জিজ্ঞাসিত প্রশ্ন',
    faq_q1: 'Tasbih Online ব্যবহার করতে কি কোনো ফি বা অ্যাকাউন্ট লাগে?',
    faq_a1: 'না। এটি সম্পূর্ণ বিনামূল্যের একটি ওয়েব অ্যাপ। ব্যবহার করতে কোনো অ্যাকাউন্ট খোলা বা লগইন করতে হয় না এবং সাইটে কোনো বিজ্ঞাপনও দেখানো হয় না।',
    faq_q2: 'আমার জিকিরের গণনা ও ইতিহাস কোথায় সংরক্ষিত থাকে?',
    faq_a2: 'আপনার সব গণনা, লক্ষ্য ও ইতিহাস কেবল আপনার নিজের ডিভাইসেই সংরক্ষিত থাকে। কোনো সার্ভারে ব্যক্তিগত গণনার তথ্য পাঠানো হয় না, আর পেজ রিলোড হলেও গণনা থেকে যায়।',
    faq_q3: 'ইন্টারনেট সংযোগ ছাড়া অফলাইনে কি কাউন্টার ব্যবহার করা যাবে?',
    faq_a3: 'হ্যাঁ। মূল সাইটটি একবার লোড করার পর ইন্টারনেট সংযোগ না থাকলেও অফলাইনে জিকির গণনা চালিয়ে যাওয়া যায়।',
    faq_q4: 'লক্ষ্য বা টার্গেট কীভাবে কাজ করে?',
    faq_a4: 'আপনি ৩৩, ৯৯, ১০০ অথবা নিজের পছন্দমতো যেকোনো সংখ্যা লক্ষ্য হিসেবে ঠিক করতে পারবেন। লক্ষ্য পূর্ণ হয়ে গেলেও কাউন্টার থেমে যায় না; আপনি চাইলে গণনা চালিয়ে যেতে পারেন।',
    faq_q5: 'এক ট্যাপে কি ১-এর বদলে ৫ বা ১০ করে বাড়ানো যায়?',
    faq_a5: 'হ্যাঁ। প্রয়োজন অনুযায়ী প্রতি ট্যাপে ১, ৫ অথবা ১০ করে গণনা বাড়ানোর সুযোগ আছে। ভুল হলে এক ধাপ কমানো বা পূর্বাবস্থায় ফেরার সুবিধাও রয়েছে।',
    faq_q6: 'অন্য ডিভাইসে গেলে নিজের জিকির ও ইতিহাস কীভাবে নেব?',
    faq_a6: 'তথ্য আপনার ডিভাইসে থাকে বলেই মূল সাইটে বিল্ট-ইন ব্যাকআপ ও রিস্টোর সুবিধা রয়েছে। এর মাধ্যমে আপনার সংরক্ষিত জিকির ও ইতিহাস নিরাপদে স্থানান্তর করতে পারবেন।',
    faq_q7: 'এখানে কি কুরআন পাঠের সুবিধাও পাওয়া যায়?',
    faq_a7: 'হ্যাঁ। একই ওয়েবসাইটে সূরা, পারা বা জুজ, হিজব এবং সিজদার আয়াত অনুযায়ী কুরআন পাঠ করা যায়। পাশাপাশি আয়াত বুকমার্ক ও সার্চ করার সুবিধাও আছে।',
    final_kicker: 'শান্তির দরজা খোলা',
    final_title: 'অপ্রয়োজনীয় কোলাহল ছাড়াই জিকিরের প্রশান্ত মুহূর্ত',
    final_desc: 'যখন ইচ্ছা, যেকোনো ডিভাইস থেকে কোনো সাইন-আপ ছাড়াই সরাসরি শুরু করুন।',
    final_cta: 'জিকির শুরু করুন',
    footer_desc: 'আরবি, বাংলা উচ্চারণ, অর্থ ও যাচাই করা রেফারেন্সসহ বিনামূল্যের ডিজিটাল তাসবিহ ও কুরআন পাঠ।',
    footer_aria: 'ফুটার লিংক',
    foot_counter: 'তাসবিহ কাউন্টার',
    foot_dhikr: 'জিকির সংগ্রহ',
    foot_quran: 'কুরআন পাঠ',
    foot_sajdah: 'সিজদার আয়াত',
    foot_about: 'পরিচিতি',
    foot_android: 'Android অ্যাপ (APK)',
    foot_lang: 'English',
    sticky_cta: 'জিকির শুরু করুন →'
  };

  /* Cache default English copy directly from DOM before any switching */
  const EN_CACHE = {
    _title: document.title,
    _desc: (document.querySelector('meta[name="description"]') || {}).content || '',
    _switch_btn: 'বাংলা',
    _switch_aria: 'Switch language to Bengali',
    _skipped: 'Animation off ✓',
    text: new Map(),
    aria: new Map()
  };

  document.querySelectorAll('[data-i18n]').forEach((el) => {
    EN_CACHE.text.set(el, el.textContent);
  });
  document.querySelectorAll('[data-i18n-aria]').forEach((el) => {
    EN_CACHE.aria.set(el, el.getAttribute('aria-label') || '');
  });

  let onLanguageUpdatedCallbacks = [];

  function applyLanguage(lang, updateUrl) {
    currentLang = lang === 'bn' ? 'bn' : 'en';
    const isBn = currentLang === 'bn';

    document.documentElement.lang = isBn ? 'bn-BD' : 'en';
    document.title = isBn ? BN_COPY._title : EN_CACHE._title;
    const descMeta = document.querySelector('meta[name="description"]');
    if (descMeta) descMeta.setAttribute('content', isBn ? BN_COPY._desc : EN_CACHE._desc);

    document.querySelectorAll('[data-i18n]').forEach((el) => {
      const key = el.dataset.i18n;
      if (isBn && Object.prototype.hasOwnProperty.call(BN_COPY, key)) {
        el.textContent = BN_COPY[key];
      } else if (!isBn && EN_CACHE.text.has(el)) {
        el.textContent = EN_CACHE.text.get(el);
      }
    });

    document.querySelectorAll('[data-i18n-aria]').forEach((el) => {
      const key = el.dataset.i18nAria;
      if (isBn && Object.prototype.hasOwnProperty.call(BN_COPY, key)) {
        el.setAttribute('aria-label', BN_COPY[key]);
      } else if (!isBn && EN_CACHE.aria.has(el)) {
        el.setAttribute('aria-label', EN_CACHE.aria.get(el));
      }
    });

    document.querySelectorAll('[data-href-en][data-href-bn]').forEach((link) => {
      link.setAttribute('href', isBn ? link.dataset.hrefBn : link.dataset.hrefEn);
    });

    document.querySelectorAll('[data-alt-en][data-alt-bn]').forEach((img) => {
      img.setAttribute('alt', isBn ? img.dataset.altBn : img.dataset.altEn);
    });

    const langBtn = document.getElementById('lang-switch-btn');
    if (langBtn) {
      langBtn.textContent = isBn ? BN_COPY._switch_btn : EN_CACHE._switch_btn;
      langBtn.setAttribute('aria-label', isBn ? BN_COPY._switch_aria : EN_CACHE._switch_aria);
    }

    const skipBtn = document.getElementById('skip-intro-btn');
    if (skipBtn && introSkipped) {
      skipBtn.textContent = isBn ? BN_COPY._skipped : EN_CACHE._skipped;
    }

    if (updateUrl) {
      try {
        const url = new URL(window.location.href);
        if (isBn) url.searchParams.set('lang', 'bn');
        else url.searchParams.delete('lang');
        window.history.replaceState({}, '', url.toString());
      } catch (_) {
        // Ignore history restrictions under file:// or sandboxed preview
      }
    }

    onLanguageUpdatedCallbacks.forEach((fn) => fn());
  }

  /* 1. Render 33 orbiting tasbih beads around the Hero door */
  function initOrbitingBeads() {
    const svg = document.getElementById('hero-beads-svg');
    if (!svg) return;

    const ns = 'http://www.w3.org/2000/svg';
    const cx = 210;
    const cy = 210;
    const r = 188;
    const total = 33;

    for (let i = 0; i < total; i++) {
      const angle = (i / total) * Math.PI * 2 - Math.PI / 2;
      const x = cx + Math.cos(angle) * r;
      const y = cy + Math.sin(angle) * r;
      const bead = document.createElementNS(ns, 'circle');
      const isMarker = i === 0 || i === 11 || i === 22;

      bead.setAttribute('cx', x.toFixed(1));
      bead.setAttribute('cy', y.toFixed(1));
      bead.setAttribute('r', isMarker ? '5.2' : '3.6');
      bead.setAttribute(
        'fill',
        isMarker ? 'rgba(47, 191, 138, 0.85)' : 'rgba(212, 168, 83, 0.72)'
      );
      bead.setAttribute(
        'stroke',
        isMarker ? 'rgba(245, 235, 215, 0.7)' : 'rgba(255, 236, 179, 0.35)'
      );
      bead.setAttribute('stroke-width', '1');
      svg.appendChild(bead);
    }
  }

  /* 2. Hero intro skip + 3-layer gentle parallax + hover/enter transition */
  function initHeroExperience() {
    const hero = document.getElementById('hero');
    const doorStage = document.getElementById('hero-door-stage');
    const skipBtn = document.getElementById('skip-intro-btn');
    const portalOverlay = document.getElementById('portal-transition');
    const enterLinks = document.querySelectorAll('.js-enter-door');
    const layers = document.querySelectorAll('.parallax-layer');

    let navTimer = null;

    if (skipBtn && hero) {
      skipBtn.addEventListener('click', () => {
        introSkipped = true;
        hero.classList.add('intro-skipped');
        skipBtn.setAttribute('aria-pressed', 'true');
        skipBtn.textContent = currentLang === 'bn' ? BN_COPY._skipped : EN_CACHE._skipped;
        layers.forEach((layer) => {
          layer.style.transform = '';
        });
      });
    }

    const heroEnterBtn = document.getElementById('hero-enter-btn');
    if (hero && heroEnterBtn) {
      const addHover = () => hero.classList.add('is-cta-hovered');
      const removeHover = () => hero.classList.remove('is-cta-hovered');
      heroEnterBtn.addEventListener('mouseenter', addHover);
      heroEnterBtn.addEventListener('mouseleave', removeHover);
      heroEnterBtn.addEventListener('focus', addHover);
      heroEnterBtn.addEventListener('blur', removeHover);
    }

    if (hero && layers.length > 0 && !reducedMotionQuery.matches) {
      let rafPending = false;
      let targetX = 0;
      let targetY = 0;

      const applyParallax = () => {
        rafPending = false;
        if (introSkipped || reducedMotionQuery.matches) return;
        const scrollShift = Math.min(window.scrollY * 0.08, 28);
        layers.forEach((layer) => {
          const depth = parseFloat(layer.dataset.depth || '0.2');
          const tx = targetX * depth * 22;
          const ty = targetY * depth * 18 + scrollShift * depth;
          layer.style.transform = `translate3d(${tx.toFixed(1)}px, ${ty.toFixed(1)}px, 0)`;
        });
      };

      const scheduleParallax = () => {
        if (!rafPending) {
          rafPending = true;
          window.requestAnimationFrame(applyParallax);
        }
      };

      hero.addEventListener(
        'pointermove',
        (e) => {
          if (e.pointerType !== 'mouse') return;
          const rect = hero.getBoundingClientRect();
          targetX = ((e.clientX - rect.left) / rect.width - 0.5) * 2;
          targetY = ((e.clientY - rect.top) / rect.height - 0.5) * 2;
          scheduleParallax();
        },
        { passive: true }
      );

      window.addEventListener('scroll', scheduleParallax, { passive: true });
    }

    enterLinks.forEach((link) => {
      link.addEventListener('click', (e) => {
        if (
          e.defaultPrevented ||
          e.button !== 0 ||
          e.metaKey ||
          e.ctrlKey ||
          e.shiftKey ||
          e.altKey ||
          reducedMotionQuery.matches
        ) {
          return;
        }

        e.preventDefault();
        if (navTimer) return;

        if (doorStage) doorStage.classList.add('is-opening');
        if (portalOverlay) portalOverlay.classList.add('is-active');

        const destination = link.href;
        navTimer = window.setTimeout(() => {
          window.location.href = destination;
        }, 900);
      });
    });

    window.addEventListener('pageshow', () => {
      if (navTimer) {
        window.clearTimeout(navTimer);
        navTimer = null;
      }
      if (doorStage) doorStage.classList.remove('is-opening');
      if (portalOverlay) portalOverlay.classList.remove('is-active');
    });
  }

  /* Safe localStorage helpers */
  function loadSaved(key, fallback) {
    try {
      const raw = window.localStorage.getItem(key);
      return raw ? JSON.parse(raw) : fallback;
    } catch (_) {
      return fallback;
    }
  }

  function saveState(key, val) {
    try {
      window.localStorage.setItem(key, JSON.stringify(val));
    } catch (_) {
      // Ignore storage quota or sandbox restrictions
    }
  }

  /* 3. Interactive 33-Bead Dial Demo Counter (supports enhanced persistent mode on subpages) */
  function initDemoCounter() {
    const dialSvg = document.getElementById('demo-dial-svg');
    const countEl = document.getElementById('demo-count-bn');
    const targetSlashEl = document.querySelector('.count-slash');
    const tapBtn = document.getElementById('demo-tap-btn');
    const undoBtn = document.getElementById('demo-undo-btn');
    const resetBtn = document.getElementById('demo-reset-btn');
    const miniDoor = document.getElementById('mini-door-portal');
    const idleCaption = document.getElementById('demo-idle-caption');
    const completePanel = document.getElementById('demo-complete-panel');
    const particlesWrap = document.getElementById('gold-particles');

    if (!countEl || !tapBtn || !undoBtn || !resetBtn) return;

    const enhanced = tapBtn.dataset.enhancedCounter === 'true';
    const STORAGE_KEY = 'tasbih_subhanallah_v1';
    const saved = enhanced ? loadSaved(STORAGE_KEY, null) : null;

    let target = enhanced && saved && saved.target > 0 ? saved.target : 33;
    let count = enhanced && saved && saved.count >= 0 ? saved.count : 0;
    let step = enhanced && saved && [1, 5, 10].includes(saved.step) ? saved.step : 1;
    const history = [];

    const dialBeads = [];
    if (dialSvg) {
      const ns = 'http://www.w3.org/2000/svg';
      const cx = 140;
      const cy = 140;
      const r = 123;
      const totalBeads = 33;
      for (let i = 0; i < totalBeads; i++) {
        const angle = (i / totalBeads) * Math.PI * 2 - Math.PI / 2;
        const bead = document.createElementNS(ns, 'circle');
        bead.setAttribute('class', 'dial-bead');
        bead.setAttribute('cx', (cx + Math.cos(angle) * r).toFixed(1));
        bead.setAttribute('cy', (cy + Math.sin(angle) * r).toFixed(1));
        bead.setAttribute('r', i % 11 === 0 ? '4.8' : '3.8');
        bead.setAttribute('fill', 'rgba(212, 168, 83, 0.22)');
        dialSvg.appendChild(bead);
        dialBeads.push(bead);
      }
    }

    function spawnGoldParticles() {
      if (!particlesWrap || reducedMotionQuery.matches) return;
      particlesWrap.innerHTML = '';
      const total = 18;
      for (let i = 0; i < total; i++) {
        const dot = document.createElement('span');
        dot.className = 'gold-particle';
        const angle = (i / total) * Math.PI * 2 + (Math.random() - 0.5) * 0.3;
        const dist = 60 + Math.random() * 85;
        dot.style.setProperty('--px', `${(Math.cos(angle) * dist).toFixed(0)}px`);
        dot.style.setProperty('--py', `${(Math.sin(angle) * dist - 14).toFixed(0)}px`);
        particlesWrap.appendChild(dot);
      }
      window.setTimeout(() => {
        if (particlesWrap) particlesWrap.innerHTML = '';
      }, 1250);
    }

    const stepBtns = Array.from(document.querySelectorAll('[data-demo-step]'));
    const targetBtns = Array.from(document.querySelectorAll('[data-demo-target]'));
    const customTargetInput = document.getElementById('demo-custom-target');

    function render() {
      countEl.textContent = formatNum(count);
      if (enhanced && targetSlashEl) {
        targetSlashEl.textContent = `/ ${formatNum(target)}`;
      }
      undoBtn.disabled = enhanced ? (history.length === 0 && count === 0) : count === 0;
      resetBtn.disabled = count === 0;
      tapBtn.disabled = !enhanced && count >= target;

      stepBtns.forEach((b) => b.setAttribute('aria-pressed', String(Number(b.dataset.demoStep) === step)));
      targetBtns.forEach((b) => b.setAttribute('aria-pressed', String(Number(b.dataset.demoTarget) === target)));

      const filledCount = target > 0 ? Math.min(33, Math.round(((count % target || (count >= target ? target : 0)) / target) * 33)) : 0;
      const beadProgress = !enhanced ? count : (count > 0 && count % target === 0 ? 33 : filledCount);

      dialBeads.forEach((bead, idx) => {
        const active = idx < beadProgress;
        const isCurrent = idx === beadProgress - 1;
        if (active) {
          bead.setAttribute('fill', isCurrent ? '#E9C679' : '#2FBF8A');
          bead.setAttribute('r', isCurrent ? '6.2' : idx % 11 === 0 ? '5.0' : '4.2');
        } else {
          bead.setAttribute('fill', 'rgba(212, 168, 83, 0.22)');
          bead.setAttribute('r', idx % 11 === 0 ? '4.8' : '3.8');
        }
      });

      const reached = count >= target;
      if (miniDoor) miniDoor.classList.toggle('is-open', reached);
      if (idleCaption) idleCaption.hidden = reached;
      if (completePanel) completePanel.hidden = !reached;

      if (enhanced) {
        saveState(STORAGE_KEY, { count, target, step });
      }
    }

    if (enhanced) {
      stepBtns.forEach((btn) => {
        btn.addEventListener('click', () => {
          step = Number(btn.dataset.demoStep) || 1;
          render();
        });
      });
      targetBtns.forEach((btn) => {
        btn.addEventListener('click', () => {
          target = Number(btn.dataset.demoTarget) || 33;
          if (customTargetInput) customTargetInput.value = '';
          render();
        });
      });
      if (customTargetInput) {
        customTargetInput.addEventListener('change', () => {
          const val = parseInt(customTargetInput.value, 10);
          if (val >= 1 && val <= 99999) {
            target = val;
            render();
          }
        });
      }
    }

    tapBtn.addEventListener('click', () => {
      if (!enhanced && count >= target) return;
      const prev = count;
      history.push(prev);
      if (history.length > 50) history.shift();
      count += step;
      const justReached = prev < target && count >= target;
      if (typeof navigator.vibrate === 'function') {
        navigator.vibrate(justReached ? [22, 45, 32] : 12);
      }
      render();
      if (justReached) {
        spawnGoldParticles();
      }
    });

    undoBtn.addEventListener('click', () => {
      if (count <= 0) return;
      if (history.length > 0) {
        count = history.pop();
      } else {
        count = Math.max(0, count - 1);
      }
      if (typeof navigator.vibrate === 'function') {
        navigator.vibrate(8);
      }
      render();
    });

    resetBtn.addEventListener('click', () => {
      count = 0;
      history.length = 0;
      render();
      tapBtn.focus();
    });

    onLanguageUpdatedCallbacks.push(render);
    render();
  }

  /* 4. Feature Gallery: Concave Cylindrical 3D Tunnel on desktop, snap-swipe on mobile */
  function initFeatureTunnel() {
    const tunnel = document.getElementById('feature-tunnel');
    const prevBtn = document.getElementById('tunnel-prev');
    const nextBtn = document.getElementById('tunnel-next');
    const counterEl = document.getElementById('tunnel-counter');
    const dotsWrap = document.getElementById('tunnel-dots');
    if (!tunnel) return;

    const cards = Array.from(tunnel.querySelectorAll('.feature-card'));
    const total = cards.length;
    let activeIndex = 0;

    const dots = [];
    if (dotsWrap) {
      for (let i = 0; i < total; i++) {
        const dot = document.createElement('span');
        dot.className = 'tunnel-dot';
        dotsWrap.appendChild(dot);
        dots.push(dot);
      }
    }

    function layoutTunnel() {
      const isDesktop = desktopTunnelQuery.matches;
      dots.forEach((dot, idx) => dot.classList.toggle('is-active', idx === activeIndex));

      if (counterEl) {
        counterEl.textContent = `${formatNum(activeIndex + 1)} / ${formatNum(total)}`;
      }

      if (!isDesktop) {
        tunnel.classList.remove('is-tunnel-ready');
        cards.forEach((card) => {
          card.classList.remove('is-active');
          card.style.transform = '';
          card.style.opacity = '';
          card.style.zIndex = '';
          card.style.pointerEvents = '';
        });
        return;
      }

      tunnel.classList.add('is-tunnel-ready');
      const half = Math.floor(total / 2);

      cards.forEach((card, i) => {
        let offset = (i - activeIndex + total) % total;
        if (offset > half) offset -= total;

        const abs = Math.abs(offset);
        const isActive = offset === 0;
        card.classList.toggle('is-active', isActive);

        if (reducedMotionQuery.matches) {
          card.style.transform = `translate3d(${offset * 340}px, 0, 0)`;
          card.style.opacity = abs > 1 ? '0' : isActive ? '1' : '0.68';
        } else {
          const sign = offset === 0 ? 0 : offset > 0 ? 1 : -1;
          const xCurve = [0, 310, 415, 330, 210, 110];
          const zCurve = [30, -150, -340, -540, -720, -860];
          const yCurve = [0, -6, -16, -24, -28, -32];
          const rotCurve = [0, -38, -52, -62, -68, -72];
          const scaleCurve = [1, 0.88, 0.74, 0.60, 0.48, 0.38];

          const idx = Math.min(abs, 5);
          const tx = sign * xCurve[idx];
          const tz = zCurve[idx];
          const ty = yCurve[idx];
          const ry = sign * rotCurve[idx];
          const scale = scaleCurve[idx];

          card.style.transform = `translate3d(${tx}px, ${ty}px, ${tz}px) rotateY(${ry}deg) scale(${scale})`;
          card.style.opacity = abs > 3 ? '0' : String(Math.max(0.32, 1 - abs * 0.21));
        }

        card.style.zIndex = String(20 - abs);
        card.style.pointerEvents = abs > 3 ? 'none' : 'auto';
      });
    }

    function goTo(index) {
      activeIndex = (index + total) % total;
      layoutTunnel();
    }

    if (prevBtn) prevBtn.addEventListener('click', () => goTo(activeIndex - 1));
    if (nextBtn) nextBtn.addEventListener('click', () => goTo(activeIndex + 1));

    cards.forEach((card, i) => {
      card.addEventListener('click', () => {
        if (desktopTunnelQuery.matches && i !== activeIndex) {
          goTo(i);
        }
      });
      card.addEventListener('focus', () => {
        if (desktopTunnelQuery.matches && i !== activeIndex) {
          goTo(i);
        }
      });
      card.addEventListener('keydown', (e) => {
        if (!desktopTunnelQuery.matches) return;
        if (e.key === 'ArrowRight') {
          e.preventDefault();
          const next = (activeIndex + 1) % total;
          goTo(next);
          cards[next].focus();
        } else if (e.key === 'ArrowLeft') {
          e.preventDefault();
          const prev = (activeIndex - 1 + total) % total;
          goTo(prev);
          cards[prev].focus();
        }
      });
    });

    onLanguageUpdatedCallbacks.push(layoutTunnel);
    desktopTunnelQuery.addEventListener('change', layoutTunnel);
    reducedMotionQuery.addEventListener('change', layoutTunnel);
    layoutTunnel();
  }

  /* 5. Mobile sticky bottom bar shown after scrolling past the hero */
  function initMobileStickyBar() {
    const hero = document.getElementById('hero');
    const bar = document.getElementById('mobile-sticky-bar');
    if (!hero || !bar || !('IntersectionObserver' in window)) return;

    bar.hidden = false;
    const observer = new IntersectionObserver(
      (entries) => {
        const entry = entries[0];
        const passedHero = !entry.isIntersecting && entry.boundingClientRect.bottom < 80;
        bar.classList.toggle('is-visible', passedHero);
      },
      { threshold: 0 }
    );
    observer.observe(hero);
  }

  /* 6. Language switcher (supports crawlable links + ?lang=bn fallback) */
  function initLanguageToggle() {
    const langBtn = document.getElementById('lang-switch-btn');
    if (langBtn && langBtn.tagName === 'BUTTON') {
      langBtn.addEventListener('click', () => {
        applyLanguage(currentLang === 'en' ? 'bn' : 'en', true);
      });
    }

    try {
      const params = new URLSearchParams(window.location.search);
      if (params.get('lang') === 'bn' && currentLang !== 'bn') {
        applyLanguage('bn', false);
      }
    } catch (_) {
      // Keep default document language
    }
  }

  /* 7. Sequential 33-33-34 After-Prayer Counter (supports EN, BN, TR, ID, AR, FR, UR) */
  function initSequentialCounter() {
    const root = document.getElementById('seq-counter-root');
    if (!root) return;

    const docLang = (document.documentElement.lang || 'en').toLowerCase().slice(0, 2);
    const PHASE_SETS = {
      bn: [
        { ar: 'سُبْحَانَ اللَّهِ', name: 'সুবহানাল্লাহ', mean: 'আল্লাহ সব ত্রুটি থেকে পবিত্র', target: 33 },
        { ar: 'الْحَمْدُ لِلَّهِ', name: 'আলহামদুলিল্লাহ', mean: 'সমস্ত প্রশংসা আল্লাহর জন্য', target: 33 },
        { ar: 'اللَّهُ أَكْبَرُ', name: 'আল্লাহু আকবার', mean: 'আল্লাহ সর্বশ্রেষ্ঠ', target: 34 }
      ],
      tr: [
        { ar: 'سُبْحَانَ اللَّهِ', name: 'Sübhanallah', mean: 'Allah her türlü eksiklikten münezzehtir', target: 33 },
        { ar: 'الْحَمْدُ لِلَّهِ', name: 'Elhamdülillah', mean: 'Hamd yalnızca Allah’a mahsustur', target: 33 },
        { ar: 'اللَّهُ أَكْبَرُ', name: 'Allahu Ekber', mean: 'Allah en büyüktür', target: 34 }
      ],
      id: [
        { ar: 'سُبْحَانَ اللَّهِ', name: 'Subhanallah', mean: 'Maha Suci Allah', target: 33 },
        { ar: 'الْحَمْدُ لِلَّهِ', name: 'Alhamdulillah', mean: 'Segala puji bagi Allah', target: 33 },
        { ar: 'اللَّهُ أَكْبَرُ', name: 'Allahu Akbar', mean: 'Allah Maha Besar', target: 34 }
      ],
      ar: [
        { ar: 'سُبْحَانَ اللَّهِ', name: 'سبحان الله', mean: 'تنزيه الله عن كل نقص', target: 33 },
        { ar: 'الْحَمْدُ لِلَّهِ', name: 'الحمد لله', mean: 'الثناء والشكر لله وحده', target: 33 },
        { ar: 'اللَّهُ أَكْبَرُ', name: 'الله أكبر', mean: 'الله أعظم من كل شيء', target: 34 }
      ],
      fr: [
        { ar: 'سُبْحَانَ اللَّهِ', name: 'SubhanAllah', mean: 'Gloire à Allah', target: 33 },
        { ar: 'الْحَمْدُ لِلَّهِ', name: 'Alhamdulillah', mean: 'Toute louange appartient à Allah', target: 33 },
        { ar: 'اللَّهُ أَكْبَرُ', name: 'Allahu Akbar', mean: 'Allah est le Plus Grand', target: 34 }
      ],
      ur: [
        { ar: 'سُبْحَانَ اللَّهِ', name: 'سبحان اللہ', mean: 'اللہ تمام عیبوں سے پاک ہے', target: 33 },
        { ar: 'الْحَمْدُ لِلَّهِ', name: 'الحمد للہ', mean: 'تمام تعریفیں اللہ کے لیے ہیں', target: 33 },
        { ar: 'اللَّهُ أَكْبَرُ', name: 'اللہ اکبر', mean: 'اللہ سب سے بڑا ہے', target: 34 }
      ],
      en: [
        { ar: 'سُبْحَانَ اللَّهِ', name: 'SubhanAllah', mean: 'Glory be to Allah', target: 33 },
        { ar: 'الْحَمْدُ لِلَّهِ', name: 'Alhamdulillah', mean: 'All praise is for Allah', target: 33 },
        { ar: 'اللَّهُ أَكْبَرُ', name: 'Allahu Akbar', mean: 'Allah is the Greatest', target: 34 }
      ]
    };

    const phases = PHASE_SETS[docLang] || PHASE_SETS.en;

    const STORAGE_KEY = `tasbih_seq_${docLang}`;
    const saved = loadSaved(STORAGE_KEY, null);
    const counts = saved && Array.isArray(saved.counts) && saved.counts.length === 3 ? saved.counts : [0, 0, 0];
    let phaseIdx = saved && typeof saved.phaseIdx === 'number' && saved.phaseIdx >= 0 && saved.phaseIdx < 3 ? saved.phaseIdx : 0;
    let step = 1;

    const dialSvg = document.getElementById('seq-dial-svg');
    const arEl = document.getElementById('seq-arabic');
    const nameEl = document.getElementById('seq-name');
    const meanEl = document.getElementById('seq-mean');
    const countEl = document.getElementById('seq-count');
    const targetEl = document.getElementById('seq-target');
    const tapBtn = document.getElementById('seq-tap-btn');
    const undoBtn = document.getElementById('seq-undo-btn');
    const resetBtn = document.getElementById('seq-reset-btn');
    const tabs = Array.from(document.querySelectorAll('.seq-tab'));
    const donePanel = document.getElementById('seq-done-panel');
    const stepBtns = Array.from(document.querySelectorAll('[data-seq-step]'));

    const MAX_BEADS = 34;
    const dialBeads = [];
    if (dialSvg) {
      const ns = 'http://www.w3.org/2000/svg';
      for (let i = 0; i < MAX_BEADS; i++) {
        const angle = (i / MAX_BEADS) * Math.PI * 2 - Math.PI / 2;
        const bead = document.createElementNS(ns, 'circle');
        bead.setAttribute('class', 'dial-bead');
        bead.setAttribute('cx', (140 + Math.cos(angle) * 123).toFixed(1));
        bead.setAttribute('cy', (140 + Math.sin(angle) * 123).toFixed(1));
        bead.setAttribute('r', '3.8');
        dialSvg.appendChild(bead);
        dialBeads.push(bead);
      }
    }

    function render() {
      const p = phases[phaseIdx];
      const c = counts[phaseIdx];
      const allDone = counts.every((v, idx) => v >= phases[idx].target);

      arEl.textContent = p.ar;
      nameEl.textContent = p.name;
      meanEl.textContent = p.mean;
      countEl.textContent = formatNum(c);
      targetEl.textContent = `/ ${formatNum(p.target)}`;

      tabs.forEach((tab, idx) => {
        tab.classList.toggle('is-active', idx === phaseIdx);
        tab.classList.toggle('is-done', counts[idx] >= phases[idx].target);
      });
      stepBtns.forEach((b) => b.setAttribute('aria-pressed', String(Number(b.dataset.seqStep) === step)));

      dialBeads.forEach((bead, idx) => {
        if (idx >= p.target) {
          bead.style.display = 'none';
          return;
        }
        bead.style.display = '';
        const active = idx < c;
        const current = idx === Math.min(c, p.target) - 1;
        bead.setAttribute('fill', active ? (current ? '#E9C679' : '#2FBF8A') : 'rgba(212, 168, 83, 0.22)');
        bead.setAttribute('r', active ? (current ? '6.2' : '4.4') : '3.6');
      });

      undoBtn.disabled = c === 0;
      resetBtn.disabled = counts.every((v) => v === 0);
      tapBtn.disabled = allDone;
      if (donePanel) donePanel.hidden = !allDone;
      saveState(STORAGE_KEY, { counts, phaseIdx });
    }

    stepBtns.forEach((btn) => {
      btn.addEventListener('click', () => {
        step = Number(btn.dataset.seqStep) || 1;
        render();
      });
    });

    tabs.forEach((tab, idx) => {
      tab.addEventListener('click', () => {
        phaseIdx = idx;
        render();
      });
    });

    tapBtn.addEventListener('click', () => {
      const p = phases[phaseIdx];
      if (counts[phaseIdx] < p.target) {
        counts[phaseIdx] = Math.min(p.target, counts[phaseIdx] + step);
        if (typeof navigator.vibrate === 'function') {
          navigator.vibrate(counts[phaseIdx] === p.target ? [20, 40, 28] : 12);
        }
        if (counts[phaseIdx] >= p.target && phaseIdx < phases.length - 1) {
          window.setTimeout(() => {
            if (counts[phaseIdx] >= phases[phaseIdx].target && phaseIdx < phases.length - 1) {
              phaseIdx += 1;
              render();
            }
          }, 320);
        }
      }
      render();
    });

    undoBtn.addEventListener('click', () => {
      if (counts[phaseIdx] > 0) {
        counts[phaseIdx] = Math.max(0, counts[phaseIdx] - 1);
        render();
      }
    });

    resetBtn.addEventListener('click', () => {
      counts[0] = 0;
      counts[1] = 0;
      counts[2] = 0;
      phaseIdx = 0;
      render();
      tapBtn.focus();
    });

    render();
  }

  /* 8. Embed Snippet Copy Button (/embed/) */
  function initEmbedCopy() {
    const copyBtn = document.getElementById('copy-embed-btn');
    const codeBox = document.getElementById('embed-code-box');
    const feedback = document.getElementById('copy-feedback');
    if (!copyBtn || !codeBox) return;

    copyBtn.addEventListener('click', async () => {
      const text = codeBox.value;
      let copied = false;
      try {
        if (navigator.clipboard && navigator.clipboard.writeText) {
          await navigator.clipboard.writeText(text);
          copied = true;
        }
      } catch (_) {}

      if (!copied) {
        codeBox.select();
        copied = document.execCommand('copy');
      }

      if (feedback) {
        feedback.textContent = copied ? 'Copied ✓' : 'Select and copy above';
      }
    });
  }

  initOrbitingBeads();
  initHeroExperience();
  initDemoCounter();
  initFeatureTunnel();
  initMobileStickyBar();
  initLanguageToggle();
  initSequentialCounter();
  initEmbedCopy();
})();
