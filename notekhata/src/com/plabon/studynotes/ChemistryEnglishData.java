package com.plabon.studynotes;

// v11.23.0: Chemistry English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
final class ChemistryEnglishData {
  static String[][] data(){return new String[][]{
{"মৌল ও পরমাণু","element — মৌল","An ____ is a substance made of only one type of atom.","element","An element is a substance made of only one type of atom.","মৌল হলো একই ধরনের পরমাণু দিয়ে তৈরি পদার্থ।","হাইড্রোজেন, অক্সিজেন ও লোহা মৌল; পানি মৌল নয়, যৌগ।","compound","molecule","ion"},
{"মৌল ও পরমাণু","atom — পরমাণু","An ____ is the smallest part of an element that keeps its chemical properties.","atom","An atom is the smallest part of an element that keeps its chemical properties.","পরমাণু হলো মৌলের সবচেয়ে ছোট অংশ যা তার রাসায়নিক ধর্ম ধরে রাখে।","পরমাণুর মাঝখানে nucleus, চারপাশে electron থাকে।","molecule","proton","element"},
{"মৌল ও পরমাণু","molecule — অণু","A ____ is made of two or more atoms joined together.","molecule","A molecule is made of two or more atoms joined together.","অণু দুই বা ততোধিক পরমাণু যুক্ত হয়ে তৈরি।","O₂ ও H₂O অণু; একই মৌলের পরমাণু দিয়েও অণু হতে পারে।","atom","ion","compound"},
{"মৌল ও পরমাণু","compound — যৌগ","A ____ is made of two or more elements chemically combined.","compound","A compound is made of two or more elements chemically combined.","যৌগ দুই বা ততোধিক মৌল রাসায়নিকভাবে যুক্ত হয়ে তৈরি।","যৌগে মৌলগুলো নির্দিষ্ট অনুপাতে থাকে; পানি (H₂O) একটি যৌগ, mixture থেকে আলাদা।","element","molecule","atom"},
{"মৌল ও পরমাণু","proton — প্রোটন","A ____ is a positively charged particle in the nucleus.","proton","A proton is a positively charged particle in the nucleus.","প্রোটন হলো নিউক্লিয়াসে থাকা ধনাত্মক আধানযুক্ত কণা।","প্রোটনের সংখ্যাই মৌলের atomic number ঠিক করে।","neutron","electron","ion"},
{"মৌল ও পরমাণু","neutron — নিউট্রন","A ____ is a particle in the nucleus with no electric charge.","neutron","A neutron is a particle in the nucleus with no electric charge.","নিউট্রন হলো নিউক্লিয়াসে থাকা আধানহীন কণা।","proton-এর আধান ধনাত্মক, neutron-এর কোনো আধান নেই।","proton","electron","molecule"},
{"মৌল ও পরমাণু","electron — ইলেকট্রন","An ____ is a negatively charged particle around the nucleus.","electron","An electron is a negatively charged particle around the nucleus.","ইলেকট্রন হলো নিউক্লিয়াসের চারপাশে থাকা ঋণাত্মক আধানযুক্ত কণা।","electron আদান-প্রদানেই ion তৈরি হয় ও অনেক বন্ধন গড়ে ওঠে।","proton","neutron","atom"},
{"মৌল ও পরমাণু","periodic table — পর্যায় সারণি","Elements are arranged in the ____ according to their atomic numbers.","periodic table","Elements are arranged in the periodic table according to their atomic numbers.","মৌলগুলো তাদের পারমাণবিক সংখ্যা অনুযায়ী পর্যায় সারণিতে সাজানো থাকে।","একই group-এর মৌলের ধর্মে মিল থাকে; বাম থেকে ডানে ধর্ম ধীরে ধীরে বদলায়।","chemical equation","atomic number","element"},
{"বিক্রিয়া ও বন্ধন","chemical reaction — রাসায়নিক বিক্রিয়া","In a ____, new substances are formed.","chemical reaction","In a chemical reaction, new substances are formed.","রাসায়নিক বিক্রিয়ায় নতুন পদার্থ তৈরি হয়।","রং বদল, গ্যাস বা তাপ বিক্রিয়ার ইঙ্গিত হতে পারে, তবে একাই প্রমাণ নয়।","reactant","product","catalyst"},
{"বিক্রিয়া ও বন্ধন","reactant — বিক্রিয়ক","A ____ is a substance that takes part in a chemical reaction.","reactant","A reactant is a substance that takes part in a chemical reaction.","বিক্রিয়ক হলো রাসায়নিক বিক্রিয়ায় অংশ নেওয়া পদার্থ।","সমীকরণে তীরের বাম দিকে reactant, ডান দিকে product থাকে।","product","catalyst","ion"},
{"বিক্রিয়া ও বন্ধন","product — উৎপাদ","A ____ is a new substance formed in a chemical reaction.","product","A product is a new substance formed in a chemical reaction.","উৎপাদ হলো রাসায়নিক বিক্রিয়ায় তৈরি নতুন পদার্থ।","product মানে এখানে বিক্রিয়ার ফল; বাজারের পণ্য অর্থেও শব্দটা চলে।","reactant","element","compound"},
{"বিক্রিয়া ও বন্ধন","catalyst — প্রভাবক","A ____ speeds up a reaction without being used up.","catalyst","A catalyst speeds up a reaction without being used up.","প্রভাবক নিজে শেষ না হয়ে বিক্রিয়ার গতি বাড়ায়।","বিক্রিয়া শেষে catalyst-এর ভর অপরিবর্তিত থাকে।","reactant","product","ion"},
{"বিক্রিয়া ও বন্ধন","oxidation — জারণ","____ is the loss of electrons or gain of oxygen.","oxidation","Oxidation is the loss of electrons or gain of oxygen.","জারণ হলো ইলেকট্রন ত্যাগ বা অক্সিজেন গ্রহণ।","মনে রাখো OIL: Oxidation Is Loss (ইলেকট্রন হারানো)।","reduction","condensation","evaporation"},
{"বিক্রিয়া ও বন্ধন","reduction — বিজারণ","____ is the gain of electrons or loss of oxygen.","reduction","Reduction is the gain of electrons or loss of oxygen.","বিজারণ হলো ইলেকট্রন গ্রহণ বা অক্সিজেন ত্যাগ।","মনে রাখো RIG: Reduction Is Gain (ইলেকট্রন পাওয়া); জারণ-বিজারণ একসঙ্গেই ঘটে।","oxidation","evaporation","condensation"},
{"বিক্রিয়া ও বন্ধন","chemical bond — রাসায়নিক বন্ধন","A ____ is a force that holds atoms together in a molecule or compound.","chemical bond","A chemical bond is a force that holds atoms together in a molecule or compound.","রাসায়নিক বন্ধন হলো সেই বল যা অণু বা যৌগে পরমাণুগুলোকে ধরে রাখে।","সমযোজী বন্ধনে electron ভাগাভাগি, আয়নিক বন্ধনে electron আদান-প্রদান হয়।","ion","molecule","catalyst"},
{"বিক্রিয়া ও বন্ধন","ion — আয়ন","An ____ is an atom or group of atoms with an electric charge.","ion","An ion is an atom or group of atoms with an electric charge.","আয়ন হলো তড়িৎ আধানযুক্ত পরমাণু বা পরমাণুর দল।","Na⁺ ধনাত্মক আয়ন, Cl⁻ ঋণাত্মক আয়ন; electron হারালে ধনাত্মক, পেলে ঋণাত্মক।","atom","electron","molecule"},
{"পরিমাণ ও অবস্থা","mole — মোল","One ____ of a substance contains about 6.022 × 10²³ particles.","mole","One mole of a substance contains about 6.022 × 10²³ particles.","কোনো পদার্থের এক মোলে প্রায় 6.022 × 10²³টি কণা থাকে।","এই সংখ্যাটা Avogadro সংখ্যা; mole ডজনের মতোই গণনার একক।","molar mass","concentration","element"},
{"পরিমাণ ও অবস্থা","molar mass — মোলার ভর","The ____ of a substance is the mass of one mole of it.","molar mass","The molar mass of a substance is the mass of one mole of it.","কোনো পদার্থের মোলার ভর হলো তার এক মোলের ভর।","molar mass-এর একক g/mol; পানির molar mass 18 g/mol।","mole","concentration","pH"},
{"পরিমাণ ও অবস্থা","concentration — ঘনমাত্রা","____ tells us how much solute is dissolved in a given volume of solution.","concentration","Concentration tells us how much solute is dissolved in a given volume of solution.","ঘনমাত্রা বলে নির্দিষ্ট আয়তনের দ্রবণে কতটা দ্রাব দ্রবীভূত আছে।","একই আয়তনে দ্রাব বেশি হলে দ্রবণ বেশি concentrated।","molar mass","evaporation","pH"},
{"পরিমাণ ও অবস্থা","pH — pH, অম্লতা-ক্ষারত্বের মাপ","The ____ scale measures how acidic or alkaline a solution is.","pH","The pH scale measures how acidic or alkaline a solution is.","pH স্কেল মাপে দ্রবণ কতটা অম্লীয় বা ক্ষারীয়।","25°C-এ pH 7 নিরপেক্ষ; 7-এর কম acidic, বেশি alkaline।","concentration","molar mass","boiling point"},
{"পরিমাণ ও অবস্থা","evaporation — বাষ্পীভবন","____ is the change of a liquid into a gas at its surface.","evaporation","Evaporation is the change of a liquid into a gas at its surface.","বাষ্পীভবন হলো তরলের পৃষ্ঠ থেকে গ্যাসে পরিণত হওয়া।","ফুটন ছাড়াই যেকোনো তাপমাত্রায় পৃষ্ঠ থেকে evaporation হয়; ভেজা কাপড় শুকানো তার উদাহরণ।","condensation","melting point","oxidation"},
{"পরিমাণ ও অবস্থা","condensation — ঘনীভবন","____ is the change of a gas into a liquid.","condensation","Condensation is the change of a gas into a liquid.","ঘনীভবন হলো গ্যাসের তরলে পরিণত হওয়া।","ঠান্ডা গ্লাসের গায়ে পানির ফোঁটা condensation-এর উদাহরণ; evaporation-এর উল্টো।","evaporation","reduction","concentration"},
{"পরিমাণ ও অবস্থা","melting point — গলনাঙ্ক","The ____ is the temperature at which a solid turns into a liquid.","melting point","The melting point is the temperature at which a solid turns into a liquid.","গলনাঙ্ক হলো যে তাপমাত্রায় কঠিন তরলে পরিণত হয়।","বরফের melting point স্বাভাবিক চাপে 0°C।","boiling point","evaporation","pH"},
{"পরিমাণ ও অবস্থা","boiling point — স্ফুটনাঙ্ক","The ____ is the temperature at which a liquid boils and turns into a gas throughout the liquid.","boiling point","The boiling point is the temperature at which a liquid boils and turns into a gas throughout the liquid.","স্ফুটনাঙ্ক হলো যে তাপমাত্রায় তরল ফুটে সারা তরলজুড়ে গ্যাসে পরিণত হয়।","পানির boiling point স্বাভাবিক বায়ুচাপে 100°C; চাপ বদলালে এটাও বদলায়।","melting point","condensation","concentration"}
}; }
  // v11.23.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; ⚗️ ‘Chemistry English’-এ (শব্দভাণ্ডার/টুলস থেকে) রসায়নের ইংরেজি শব্দ — মৌল ও পরমাণু (element, atom, molecule, compound, proton, neutron, electron, periodic table), বিক্রিয়া ও বন্ধন (chemical reaction, reactant, product, catalyst, oxidation, reduction, chemical bond, ion) ও পরিমাণ ও অবস্থা (mole, molar mass, concentration, pH, evaporation, condensation, melting point, boiling point) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক রসায়নের শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; element একই ধরনের পরমাণুর পদার্থ কিন্তু compound দুই বা ততোধিক মৌলের রাসায়নিক যৌগ আর molecule যুক্ত পরমাণুর দল, proton ধনাত্মক ও neutron আধানহীন — দুটোই nucleus-এ, electron ঋণাত্মক ও nucleus-এর চারপাশে, reactant তীরের বামে কিন্তু product ডানে, catalyst গতি বাড়ায় কিন্তু নিজে শেষ হয় না, oxidation ইলেকট্রন হারানো কিন্তু reduction ইলেকট্রন পাওয়া, ion আধানযুক্ত পরমাণু বা দল, mole কণা গণনার একক কিন্তু molar mass এক মোলের ভর, concentration নির্দিষ্ট আয়তনে দ্রাবের পরিমাণ, pH 7-এর কম acidic ও বেশি alkaline, evaporation তরলের পৃষ্ঠ থেকে গ্যাস কিন্তু condensation গ্যাস থেকে তরল, melting point কঠিন থেকে তরল কিন্তু boiling point তরল ফুটে গ্যাস; acid, alkali, mixture ও solution ‘Science Lab English’-এ আগেই আছে বলে এখানে আবার রাখা হয়নি; এটা সবচেয়ে দরকারি ২৪টাই, রসায়নের সব শব্দ নয় — মোল/pH-এর হিসাব ও ধ্রুবক আলাদা পর্দায় আছে)\n"+EnvironmentEnglishData.t(0), // v11.24.0: Environment English তথ্য chain
"রসায়নের ইংরেজি তিন দলে শেখো: মৌল ও পরমাণু (element, atom, molecule, compound, proton, neutron, electron, periodic table), বিক্রিয়া ও বন্ধন (chemical reaction, reactant, product, catalyst, oxidation, reduction, chemical bond, ion) আর পরিমাণ ও অবস্থা (mole, molar mass, concentration, pH, evaporation, condensation, melting point, boiling point)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: element মৌল, compound যৌগ; oxidation জারণ, reduction বিজারণ। acid/alkali-র মতো ল্যাবের শব্দ Science Lab English-এ আছে। এটা সবচেয়ে দরকারি ২৪টাই — হিসাবের টুল আলাদা পর্দায় আছে।",
"🎉 সবগুলো ঠিক! রসায়নের শব্দ ইংরেজিতে ঠিকঠাক বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: element মৌল কিন্তু compound যৌগ, proton ধনাত্মক কিন্তু electron ঋণাত্মক, reactant বিক্রিয়ক কিন্তু product উৎপাদ, oxidation জারণ কিন্তু reduction বিজারণ, evaporation বাষ্পীভবন কিন্তু condensation ঘনীভবন।",
"মৌল ও পরমাণু",
"বিক্রিয়া ও বন্ধন",
"পরিমাণ ও অবস্থা",
"chemistryEnglishQuizBest",
"chemistryEnglishQuery",
"chemistryEnglishFilter",
"element, reaction, mole + কুইজ",
"⚗️ Chemistry English — রসায়নের ইংরেজি শেখো",
"Chemistry English শেখো ও কুইজ খেলো",
"⚗️ Chemistry English শেখো",
"⚗️ Chemistry English শেখো ও কুইজ খেলো",
"⚗️ Chemistry English কুইজ — ফল ",
"  ⚗️ Chemistry English",
"⚗️ রসায়নের শব্দ বাছো কুইজ — ৫ প্রশ্ন",
"Chemistry English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: element, reaction, mole",
"খোঁজা ও filter ছেড়ে সব Chemistry English কার্ড দেখাও",
"দেখানো Chemistry English কার্ডের তালিকা কপি করো",
"⚗️ Chemistry English — ",
"Chemistry English (",
"Chemistry English: ",
"Chemistry English",
"নোটে সেভ হয়েছে ⚗️",
"chemistry-english-list",
"chemistry-english",
"english,vocabulary,chemistry,science,study"
  }[i];}
}
