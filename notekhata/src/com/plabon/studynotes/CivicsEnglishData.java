package com.plabon.studynotes;

// v11.27.0: Civics / Government English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
// constitution ও independence History English-এ, civics বিষয়ের নাম School Subjects English-এ আগেই আছে; পৌরনীতির বাংলা পড়া আলাদা পর্দায়।
final class CivicsEnglishData {
  static String[][] data(){return new String[][]{
{"রাষ্ট্র ও সরকার","government — সরকার","The ___ is responsible for running the country.","government","The government is responsible for running the country.","দেশ চালানোর দায়িত্ব সরকারের।","government দেশ চালানো কর্তৃপক্ষ; govern ক্রিয়া, government বিশেষ্য। আইন বানায় parliament, চালায় government।","parliament","opposition","court"},
{"রাষ্ট্র ও সরকার","democracy — গণতন্ত্র","In a ___, people choose their leaders by voting.","democracy","In a democracy, people choose their leaders by voting.","গণতন্ত্রে মানুষ ভোট দিয়ে তাদের নেতা বেছে নেয়।","democracy-তে ক্ষমতার উৎস জনগণ; রাজা/রানির শাসন monarchy। democratic বিশেষণ।","monarchy","opposition","administration"},
{"রাষ্ট্র ও সরকার","parliament — সংসদ","Laws are discussed and passed in ___.","parliament","Laws are discussed and passed in parliament.","সংসদে আইন নিয়ে আলোচনা ও আইন পাস হয়।","বাংলাদেশের জাতীয় সংসদকে Jatiya Sangsad-ও বলা হয়; parliament আইন প্রণয়নের সভা, সরকার চালায় government।","government","court","council"},
{"রাষ্ট্র ও সরকার","prime minister — প্রধানমন্ত্রী","The ___ leads the government and chooses the ministers.","prime minister","The prime minister leads the government and chooses the ministers.","প্রধানমন্ত্রী সরকারের নেতৃত্ব দেন ও মন্ত্রীদের বেছে নেন।","বাংলাদেশে সরকারপ্রধান prime minister, রাষ্ট্রপ্রধান president — দুটো আলাদা পদ।","president","mayor","minister"},
{"রাষ্ট্র ও সরকার","president — রাষ্ট্রপতি","The ___ is the head of state in Bangladesh.","president","The president is the head of state in Bangladesh.","বাংলাদেশে রাষ্ট্রপতি হলেন রাষ্ট্রপ্রধান।","head of state মানে রাষ্ট্রপ্রধান, head of government মানে সরকারপ্রধান (prime minister)।","prime minister","mayor","citizen"},
{"রাষ্ট্র ও সরকার","minister — মন্ত্রী","The education ___ visited our college last week.","minister","The education minister visited our college last week.","গত সপ্তাহে শিক্ষামন্ত্রী আমাদের কলেজে এসেছিলেন।","minister নির্দিষ্ট বিভাগের দায়িত্বে থাকেন; ministry মানে মন্ত্রণালয়।","mayor","president","citizen"},
{"রাষ্ট্র ও সরকার","opposition — বিরোধী দল","The ___ questions the government in parliament.","opposition","The opposition questions the government in parliament.","বিরোধী দল সংসদে সরকারকে প্রশ্ন করে।","opposition সরকারের বাইরে থেকে নজরদারি ও সমালোচনা করে; opposite মানে বিপরীত।","government","democracy","election"},
{"রাষ্ট্র ও সরকার","election — নির্বাচন","Voters will choose a new parliament in the next ___.","election","Voters will choose a new parliament in the next election.","পরের নির্বাচনে ভোটাররা নতুন সংসদ বেছে নেবে।","election পুরো নির্বাচন প্রক্রিয়া/আয়োজন; একটা ভোট দেওয়া vote, ভোটার voter।","vote","parliament","council"},
{"নাগরিক ও অধিকার","citizen — নাগরিক","Every ___ has the right to vote from the age of eighteen in Bangladesh.","citizen","Every citizen has the right to vote from the age of eighteen in Bangladesh.","বাংলাদেশে আঠারো বছর বয়স থেকে প্রত্যেক নাগরিকের ভোটের অধিকার আছে।","citizen রাষ্ট্রের সদস্য; citizenship মানে নাগরিকত্ব।","minister","mayor","president"},
{"নাগরিক ও অধিকার","vote — ভোট দেওয়া","I will ___ for the first time in the next election.","vote","I will vote for the first time in the next election.","পরের নির্বাচনে আমি প্রথমবার ভোট দেব।","vote ক্রিয়া ও বিশেষ্য দুটোই; voter ভোটার, election পুরো আয়োজন।","election","democracy","council"},
{"নাগরিক ও অধিকার","rights — অধিকারসমূহ","Freedom of speech is one of our basic ___.","rights","Freedom of speech is one of our basic rights.","বাক্‌স্বাধীনতা আমাদের মৌলিক অধিকারগুলোর একটা।","right মানে অধিকার, আবার ঠিকও; basic/fundamental rights মানে মৌলিক অধিকার।","duties","laws","taxes"},
{"নাগরিক ও অধিকার","duty — কর্তব্য","It is our ___ to keep our school clean.","duty","It is our duty to keep our school clean.","স্কুল পরিষ্কার রাখা আমাদের কর্তব্য।","rights পাওয়া যায়, duty পালন করতে হয় — নাগরিক জীবনে দুটো একসঙ্গে চলে।","freedom","equality","justice"},
{"নাগরিক ও অধিকার","freedom — স্বাধীনতা","___ of speech means we can express our opinions.","Freedom","Freedom of speech means we can express our opinions.","বাক্‌স্বাধীনতা মানে আমরা আমাদের মত প্রকাশ করতে পারি।","freedom সাধারণ স্বাধীনতা; দেশের স্বাধীনতা independence, যা History English-এ আছে।","Equality","Justice","Democracy"},
{"নাগরিক ও অধিকার","equality — সমতা","___ means everyone is treated the same before the law.","Equality","Equality means everyone is treated the same before the law.","সমতা মানে আইনের চোখে সবাই সমান আচরণ পায়।","equality সমান মর্যাদা ও আচরণ; equal বিশেষণ।","Freedom","Justice","Democracy"},
{"নাগরিক ও অধিকার","justice — ন্যায়বিচার","Victims of crime deserve ___.","justice","Victims of crime deserve justice.","অপরাধের শিকারদের ন্যায়বিচার প্রাপ্য।","justice ন্যায়/ন্যায়বিচার; court আদালত, যেখানে ন্যায়বিচার চাওয়া হয়।","freedom","equality","democracy"},
{"নাগরিক ও অধিকার","law — আইন","Wearing a helmet is required by ___.","law","Wearing a helmet is required by law.","আইন অনুযায়ী হেলমেট পরা বাধ্যতামূলক।","law আইন; lawyer আইনজীবী, court আদালত।","court","duty","tax"},
{"প্রশাসন, আদালত ও জনসেবা","administration — প্রশাসন","The district ___ arranged relief for flood victims.","administration","The district administration arranged relief for flood victims.","জেলা প্রশাসন বন্যার্তদের জন্য ত্রাণের ব্যবস্থা করল।","administration পরিচালনা/প্রশাসন; district administration মানে জেলা প্রশাসন।","government","council","opposition"},
{"প্রশাসন, আদালত ও জনসেবা","district — জেলা","Netrokona is a ___ in Mymensingh Division.","district","Netrokona is a district in Mymensingh Division.","নেত্রকোণা ময়মনসিংহ বিভাগের একটা জেলা।","district জেলা, division বিভাগ, upazila উপজেলা — বড় থেকে ছোট এই ক্রম।","division","council","administration"},
{"প্রশাসন, আদালত ও জনসেবা","local government — স্থানীয় সরকার","Roads and drains in our town are looked after by the ___.","local government","Roads and drains in our town are looked after by the local government.","আমাদের শহরের রাস্তা ও ড্রেন স্থানীয় সরকার দেখভাল করে।","local government পৌরসভা/ইউনিয়ন পরিষদের মতো স্থানীয় স্তর; কেন্দ্রীয় সরকার national government।","parliament","opposition","court"},
{"প্রশাসন, আদালত ও জনসেবা","mayor — মেয়র","The ___ leads the city corporation.","mayor","The mayor leads the city corporation.","মেয়র সিটি কর্পোরেশনের নেতৃত্ব দেন।","mayor শহরের নির্বাচিত প্রধান; prime minister পুরো দেশের সরকারপ্রধান।","minister","president","citizen"},
{"প্রশাসন, আদালত ও জনসেবা","council — পরিষদ","The union ___ repaired the village road.","council","The union council repaired the village road.","ইউনিয়ন পরিষদ গ্রামের রাস্তা মেরামত করল।","council সিদ্ধান্ত নেওয়া পরিষদ/সভা; counsel মানে পরামর্শ — বানানের ফারাক খেয়াল করো।","court","parliament","election"},
{"প্রশাসন, আদালত ও জনসেবা","tax — কর","People pay ___ to the government for public services.","tax","People pay tax to the government for public services.","জনসেবার জন্য মানুষ সরকারকে কর দেয়।","tax কর; taxpayer করদাতা। VAT এক ধরনের কর।","vote","duty","law"},
{"প্রশাসন, আদালত ও জনসেবা","public service — জনসেবা","Clean water is an important ___ for every town.","public service","Clean water is an important public service for every town.","প্রতিটা শহরের জন্য বিশুদ্ধ পানি গুরুত্বপূর্ণ জনসেবা।","public service সবার জন্য সরকারি/জনকল্যাণমূলক সেবা; বেসরকারি সেবা private service।","local government","administration","council"},
{"প্রশাসন, আদালত ও জনসেবা","court — আদালত","The judge heard the case in ___.","court","The judge heard the case in court.","বিচারক আদালতে মামলাটি শুনলেন।","court আদালত; judge বিচারক, case মামলা। খেলার মাঠও court (tennis court) — প্রসঙ্গ বুঝে অর্থ।","council","parliament","administration"}
}; }
  // v11.27.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 🏛️ ‘Civics / Government English’-এ (শব্দভাণ্ডার/টুলস থেকে) রাষ্ট্র ও নাগরিক জীবনের ইংরেজি শব্দ — রাষ্ট্র ও সরকার (government, democracy, parliament, prime minister, president, minister, opposition, election), নাগরিক ও অধিকার (citizen, vote, rights, duty, freedom, equality, justice, law) ও প্রশাসন, আদালত ও জনসেবা (administration, district, local government, mayor, council, tax, public service, court) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; government দেশ চালায় কিন্তু parliament আইন বানায় আর opposition নজরদারি করে, prime minister সরকারপ্রধান কিন্তু president রাষ্ট্রপ্রধান আর mayor শহরের প্রধান, democracy-তে জনগণ ভোটে নেতা বেছে নেয় কিন্তু monarchy রাজতন্ত্র, election পুরো আয়োজন কিন্তু vote একটা ভোট দেওয়া আর voter ভোটার, citizen নাগরিক কিন্তু citizenship নাগরিকত্ব, rights পাওয়া যায় কিন্তু duty পালন করতে হয়, freedom সাধারণ স্বাধীনতা কিন্তু independence দেশের স্বাধীনতা, equality আইনের চোখে সমতা কিন্তু justice ন্যায়বিচার আর court আদালত, law আইন কিন্তু lawyer আইনজীবী, district জেলা কিন্তু division বিভাগ আর upazila উপজেলা, local government স্থানীয় স্তর কিন্তু national government কেন্দ্রীয়, council পরিষদ কিন্তু counsel পরামর্শ, tax কর কিন্তু taxpayer করদাতা; constitution ও independence ‘History English’-এ এবং civics বিষয়ের নাম ‘School Subjects English’-এ আগেই আছে বলে এখানে আবার রাখা হয়নি, আর পৌরনীতির বাংলা পড়া আলাদা পর্দায় আছে; এটা সবচেয়ে দরকারি ২৪টাই, পৌরনীতির সব শব্দ নয়)\n"+EconomicsEnglishData.t(0), // v11.28.0: Economics English তথ্য chain
"রাষ্ট্র ও নাগরিক জীবনের ইংরেজি তিন দলে শেখো: রাষ্ট্র ও সরকার (government, democracy, parliament, prime minister, president, minister, opposition, election), নাগরিক ও অধিকার (citizen, vote, rights, duty, freedom, equality, justice, law) আর প্রশাসন, আদালত ও জনসেবা (administration, district, local government, mayor, council, tax, public service, court)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। constitution ও independence History English-এ আছে, পৌরনীতির বাংলা পড়া আলাদা পর্দায় — এটা শুধু ইংরেজি শব্দের পর্দা। কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: prime minister সরকারপ্রধান, president রাষ্ট্রপ্রধান। এটা সবচেয়ে দরকারি ২৪টাই।",
"🎉 সবগুলো ঠিক! রাষ্ট্র ও নাগরিক জীবনের শব্দ ইংরেজিতে ঠিকঠাক বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: government দেশ চালায় কিন্তু parliament আইন বানায়, prime minister সরকারপ্রধান কিন্তু president রাষ্ট্রপ্রধান, election পুরো আয়োজন কিন্তু vote একটা ভোট, rights পাওয়া যায় কিন্তু duty পালন করতে হয়, district জেলা কিন্তু division বিভাগ।",
"রাষ্ট্র ও সরকার",
"নাগরিক ও অধিকার",
"প্রশাসন, আদালত ও জনসেবা",
"civicsEnglishQuizBest",
"civicsEnglishQuery",
"civicsEnglishFilter",
"government, parliament, citizen + কুইজ",
"🏛️ Civics / Government English — রাষ্ট্র ও নাগরিকের ইংরেজি শেখো",
"Civics Government English শেখো ও কুইজ খেলো",
"🏛️ Civics / Government English শেখো",
"🏛️ Civics / Government English শেখো ও কুইজ খেলো",
"🏛️ Civics / Government English কুইজ — ফল ",
"  🏛️ Civics / Government English",
"🏛️ রাষ্ট্র ও নাগরিকের শব্দ বাছো কুইজ — ৫ প্রশ্ন",
"Civics Government English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: government, parliament, citizen",
"খোঁজা ও filter ছেড়ে সব Civics English কার্ড দেখাও",
"দেখানো Civics English কার্ডের তালিকা কপি করো",
"🏛️ Civics / Government English — ",
"Civics / Government English (",
"Civics / Government English: ",
"Civics / Government English",
"নোটে সেভ হয়েছে 🏛️",
"civics-english-list",
"civics-english",
"english,vocabulary,civics,government,citizen,study"
  }[i];}
}
