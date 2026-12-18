package com.plabon.studynotes;

// v11.28.0: Economics English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
// price/budget/debt/salary Money & Shopping English-এ, economics বিষয়ের নাম School Subjects English-এ, tax Civics English-এ আগেই আছে; অর্থনীতির বাংলা পড়া আলাদা পর্দায়।
final class EconomicsEnglishData {
  static String[][] data(){return new String[][]{
{"বাজার ও চাহিদা-জোগান","demand — চাহিদা","When the price falls, ___ for the product usually rises.","demand","When the price falls, demand for the product usually rises.","দাম কমলে পণ্যটির চাহিদা সাধারণত বাড়ে।","demand ক্রেতারা কিনতে চাওয়া পরিমাণ; শুধু ইচ্ছা নয়, কেনার সামর্থ্যসহ চাওয়া। বিপরীত দিক supply।","supply","shortage","profit"},
{"বাজার ও চাহিদা-জোগান","supply — জোগান","Farmers increased the ___ of vegetables after a good harvest.","supply","Farmers increased the supply of vegetables after a good harvest.","ভালো ফসলের পর কৃষকেরা সবজির জোগান বাড়ালেন।","supply বিক্রির জন্য বাজারে আসা পরিমাণ; demand ক্রেতার চাওয়া।","demand","scarcity","currency"},
{"বাজার ও চাহিদা-জোগান","consumer — ভোক্তা","Every ___ wants good quality at a fair price.","consumer","Every consumer wants good quality at a fair price.","প্রত্যেক ভোক্তা ন্যায্য দামে ভালো মান চায়।","consumer যে ব্যবহারের জন্য কেনে; customer নির্দিষ্ট দোকানের ক্রেতা — Money English-এ আছে।","producer","monopoly","revenue"},
{"বাজার ও চাহিদা-জোগান","producer — উৎপাদক","The ___ sells rice to wholesalers in the town.","producer","The producer sells rice to wholesalers in the town.","উৎপাদক শহরের পাইকারদের কাছে ধান/চাল বিক্রি করেন।","producer যে তৈরি/উৎপাদন করে; consumer যে ভোগ করে। produce ক্রিয়া, product পণ্য।","consumer","competition","import"},
{"বাজার ও চাহিদা-জোগান","competition — প্রতিযোগিতা","___ among mobile companies has lowered call rates.","Competition","Competition among mobile companies has lowered call rates.","মোবাইল কোম্পানিগুলোর মধ্যে প্রতিযোগিতা কলরেট কমিয়েছে।","competition অনেক বিক্রেতার প্রতিদ্বন্দ্বিতা; একমাত্র বিক্রেতা থাকলে monopoly।","Monopoly","Scarcity","Inflation"},
{"বাজার ও চাহিদা-জোগান","monopoly — একচেটিয়া বাজার","If one company controls the whole market, it has a ___.","monopoly","If one company controls the whole market, it has a monopoly.","একটা কোম্পানি পুরো বাজার নিয়ন্ত্রণ করলে সেটা একচেটিয়া বাজার।","mono মানে এক — monopoly-তে বিক্রেতা একজনই, তাই দামে তার ক্ষমতা বেশি।","competition","shortage","recession"},
{"বাজার ও চাহিদা-জোগান","scarcity — স্বল্পতা, অভাব","___ of clean water is a problem in many villages.","Scarcity","Scarcity of clean water is a problem in many villages.","অনেক গ্রামে বিশুদ্ধ পানির স্বল্পতা একটা সমস্যা।","scarcity সম্পদ সীমিত হওয়ার মূল ধারণা; shortage নির্দিষ্ট সময়ে ঘাটতি। scarce বিশেষণ।","Shortage","Surplus","Poverty"},
{"বাজার ও চাহিদা-জোগান","shortage — ঘাটতি","There was a ___ of onions, so prices went up.","shortage","There was a shortage of onions, so prices went up.","পেঁয়াজের ঘাটতি ছিল, তাই দাম বেড়ে গেল।","shortage চাহিদার তুলনায় জোগান কম; উল্টোটা surplus (উদ্বৃত্ত)।","scarcity","demand","profit"},
{"জাতীয় অর্থনীতি","inflation — মুদ্রাস্ফীতি","___ reduces the buying power of money over time.","Inflation","Inflation reduces the buying power of money over time.","মুদ্রাস্ফীতি সময়ের সঙ্গে টাকার ক্রয়ক্ষমতা কমিয়ে দেয়।","inflation সাধারণ দামস্তর বাড়া; একটা জিনিসের দাম বাড়া মানেই inflation নয়।","Recession","Poverty","Competition"},
{"জাতীয় অর্থনীতি","unemployment — বেকারত্ব","___ is high among young graduates in the city.","Unemployment","Unemployment is high among young graduates in the city.","শহরে তরুণ স্নাতকদের মধ্যে বেকারত্ব বেশি।","unemployment কাজ খুঁজেও কাজ না পাওয়ার অবস্থা; unemployed ব্যক্তি, employed কর্মরত।","Inflation","Scarcity","Monopoly"},
{"জাতীয় অর্থনীতি","GDP — মোট দেশজ উৎপাদন","Bangladesh's ___ grew by more than five percent last year.","GDP","Bangladesh's GDP grew by more than five percent last year.","গত বছর বাংলাদেশের GDP পাঁচ শতাংশের বেশি বেড়েছে।","GDP = Gross Domestic Product — দেশের ভেতরে উৎপাদিত পণ্য ও সেবার মোট মূল্য; GNP-তে বিদেশ থেকে নাগরিকদের আয়ও ধরা হয়।","VAT","IMF","NGO"},
{"জাতীয় অর্থনীতি","economic growth — অর্থনৈতিক প্রবৃদ্ধি","Steady ___ creates new jobs for young people.","economic growth","Steady economic growth creates new jobs for young people.","স্থিতিশীল অর্থনৈতিক প্রবৃদ্ধি তরুণদের জন্য নতুন কর্মসংস্থান তৈরি করে।","economic অর্থনীতি-সংক্রান্ত; economical মানে সাশ্রয়ী — Confusing Words-এ এই জোড়া আছে।","inflation","unemployment","shortage"},
{"জাতীয় অর্থনীতি","recession — মন্দা","During a ___, factories produce less and jobs are lost.","recession","During a recession, factories produce less and jobs are lost.","মন্দার সময় কারখানায় উৎপাদন কমে ও চাকরি হারায় মানুষ।","recession অর্থনীতি সংকুচিত হওয়ার সময়; growth-এর উল্টো দিক।","inflation","competition","monopoly"},
{"জাতীয় অর্থনীতি","poverty — দারিদ্র্য","Education is a powerful tool to reduce ___.","poverty","Education is a powerful tool to reduce poverty.","দারিদ্র্য কমাতে শিক্ষা শক্তিশালী হাতিয়ার।","poverty দারিদ্র্য; poor দরিদ্র (বিশেষণ)। poverty line মানে দারিদ্র্যসীমা।","scarcity","shortage","unemployment"},
{"জাতীয় অর্থনীতি","export — রপ্তানি","Garments are the main ___ of Bangladesh.","export","Garments are the main export of Bangladesh.","তৈরি পোশাক বাংলাদেশের প্রধান রপ্তানি পণ্য।","export দেশের বাইরে পাঠানো; ex মানে বাইরে। উল্টোটা import।","import","revenue","currency"},
{"জাতীয় অর্থনীতি","import — আমদানি","Bangladesh has to ___ fuel from other countries.","import","Bangladesh has to import fuel from other countries.","বাংলাদেশকে অন্য দেশ থেকে জ্বালানি আমদানি করতে হয়।","import দেশের ভেতরে আনা; im মানে ভেতরে। export বাইরে পাঠানো।","export","produce","invest"},
{"ব্যাংক, বাণিজ্য ও আয়","interest rate — সুদের হার","The bank lowered its ___ to encourage borrowing.","interest rate","The bank lowered its interest rate to encourage borrowing.","ঋণ নিতে উৎসাহ দিতে ব্যাংক সুদের হার কমাল।","interest এখানে সুদ; আগ্রহ অর্থেও interest হয় — প্রসঙ্গ বুঝে অর্থ।","exchange rate","profit","revenue"},
{"ব্যাংক, বাণিজ্য ও আয়","investment — বিনিয়োগ","___ in education brings benefits for the whole country.","Investment","Investment in education brings benefits for the whole country.","শিক্ষায় বিনিয়োগ পুরো দেশের জন্য সুফল আনে।","investment ভবিষ্যৎ লাভের আশায় টাকা/সময় লাগানো; invest ক্রিয়া, investor বিনিয়োগকারী।","Inflation","Poverty","Shortage"},
{"ব্যাংক, বাণিজ্য ও আয়","profit — লাভ, মুনাফা","The shop made a small ___ during Eid.","profit","The shop made a small profit during Eid.","ঈদের সময় দোকানটা অল্প লাভ করল।","profit আয় থেকে খরচ বাদ দিয়ে থাকা অংশ; উল্টোটা loss।","loss","revenue","demand"},
{"ব্যাংক, বাণিজ্য ও আয়","loss — লোকসান, ক্ষতি","The farmer suffered a ___ because of the flood.","loss","The farmer suffered a loss because of the flood.","বন্যার কারণে কৃষক লোকসানের শিকার হলেন।","loss লোকসান; lose ক্রিয়া (হারানো), loose মানে ঢিলা — বানান গুলিও না।","profit","shortage","scarcity"},
{"ব্যাংক, বাণিজ্য ও আয়","currency — মুদ্রা","The taka is the ___ of Bangladesh.","currency","The taka is the currency of Bangladesh.","টাকা বাংলাদেশের মুদ্রা।","currency দেশের চলতি মুদ্রা ব্যবস্থা; coin ও banknote Money English-এ আছে।","revenue","trade","supply"},
{"ব্যাংক, বাণিজ্য ও আয়","exchange rate — বিনিময় হার","The ___ of the dollar rose this month.","exchange rate","The exchange rate of the dollar rose this month.","এই মাসে ডলারের বিনিময় হার বেড়েছে।","exchange rate এক মুদ্রার বিপরীতে আরেক মুদ্রার দাম; interest rate ব্যাংকের সুদের হার।","interest rate","inflation","profit"},
{"ব্যাংক, বাণিজ্য ও আয়","trade — বাণিজ্য, ব্যবসা-বাণিজ্য","___ between the two countries has increased.","Trade","Trade between the two countries has increased.","দুই দেশের মধ্যে বাণিজ্য বেড়েছে।","trade কেনাবেচার বাণিজ্য; foreign trade বৈদেশিক বাণিজ্য, যার দুই দিক export ও import।","Currency","Revenue","Demand"},
{"ব্যাংক, বাণিজ্য ও আয়","revenue — রাজস্ব, আয়","The government collects ___ mainly from taxes.","revenue","The government collects revenue mainly from taxes.","সরকার মূলত কর থেকে রাজস্ব সংগ্রহ করে।","revenue সরকার/প্রতিষ্ঠানের মোট আয়; খরচ expenditure, আর tax শব্দটা Civics English-এ আছে।","profit","currency","investment"}
}; }
  // v11.28.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 📈 ‘Economics English’-এ (শব্দভাণ্ডার/টুলস থেকে) অর্থনীতির ইংরেজি শব্দ — বাজার ও চাহিদা-জোগান (demand, supply, consumer, producer, competition, monopoly, scarcity, shortage), জাতীয় অর্থনীতি (inflation, unemployment, GDP, economic growth, recession, poverty, export, import) ও ব্যাংক, বাণিজ্য ও আয় (interest rate, investment, profit, loss, currency, exchange rate, trade, revenue) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; demand ক্রেতার চাওয়া কিন্তু supply বিক্রির জোগান, consumer ভোগ করে কিন্তু producer উৎপাদন করে আর customer নির্দিষ্ট দোকানের ক্রেতা, competition অনেক বিক্রেতার প্রতিদ্বন্দ্বিতা কিন্তু monopoly একমাত্র বিক্রেতা, scarcity সম্পদ সীমিত হওয়া কিন্তু shortage নির্দিষ্ট সময়ের ঘাটতি আর surplus উদ্বৃত্ত, inflation সাধারণ দামস্তর বাড়া কিন্তু একটা জিনিসের দাম বাড়া মানেই তা নয়, unemployment কাজ খুঁজেও না পাওয়া, GDP দেশের ভেতরের উৎপাদন কিন্তু GNP-তে বিদেশের আয়ও ধরা হয়, economic অর্থনীতি-সংক্রান্ত কিন্তু economical সাশ্রয়ী, recession মন্দা কিন্তু growth প্রবৃদ্ধি, export বাইরে পাঠানো কিন্তু import ভেতরে আনা, interest এখানে সুদ কিন্তু আগ্রহ অর্থেও হয়, profit লাভ কিন্তু loss লোকসান আর lose হারানো, exchange rate মুদ্রার বিনিময় হার কিন্তু interest rate সুদের হার, revenue মোট আয়/রাজস্ব কিন্তু expenditure খরচ; price, budget, debt, salary, coin, banknote ‘Money & Shopping English’-এ, economics বিষয়ের নাম ‘School Subjects English’-এ এবং tax ‘Civics English’-এ আগেই আছে বলে এখানে আবার রাখা হয়নি, আর অর্থনীতির বাংলা পড়া আলাদা পর্দায় আছে; এটা সবচেয়ে দরকারি ২৪টাই, অর্থনীতির সব শব্দ নয়)\n"+AccountingBusinessEnglishData.t(0), // v11.29.0: Accounting/Business English তথ্য chain
"অর্থনীতির ইংরেজি তিন দলে শেখো: বাজার ও চাহিদা-জোগান (demand, supply, consumer, producer, competition, monopoly, scarcity, shortage), জাতীয় অর্থনীতি (inflation, unemployment, GDP, economic growth, recession, poverty, export, import) আর ব্যাংক, বাণিজ্য ও আয় (interest rate, investment, profit, loss, currency, exchange rate, trade, revenue)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। price, budget, debt Money & Shopping English-এ আছে, অর্থনীতির বাংলা পড়া আলাদা পর্দায় — এটা শুধু ইংরেজি শব্দের পর্দা। কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: export বাইরে পাঠানো, import ভেতরে আনা। এটা সবচেয়ে দরকারি ২৪টাই।",
"🎉 সবগুলো ঠিক! অর্থনীতির শব্দ ইংরেজিতে ঠিকঠাক বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: demand ক্রেতার চাওয়া কিন্তু supply জোগান, competition অনেক বিক্রেতা কিন্তু monopoly একজন, scarcity সম্পদ সীমিত কিন্তু shortage নির্দিষ্ট ঘাটতি, export বাইরে পাঠানো কিন্তু import ভেতরে আনা, profit লাভ কিন্তু loss লোকসান।",
"বাজার ও চাহিদা-জোগান",
"জাতীয় অর্থনীতি",
"ব্যাংক, বাণিজ্য ও আয়",
"economicsEnglishQuizBest",
"economicsEnglishQuery",
"economicsEnglishFilter",
"demand, supply, inflation + কুইজ",
"📈 Economics English — অর্থনীতির ইংরেজি শেখো",
"Economics English শেখো ও কুইজ খেলো",
"📈 Economics English শেখো",
"📈 Economics English শেখো ও কুইজ খেলো",
"📈 Economics English কুইজ — ফল ",
"  📈 Economics English",
"📈 অর্থনীতির শব্দ বাছো কুইজ — ৫ প্রশ্ন",
"Economics English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: demand, supply, inflation",
"খোঁজা ও filter ছেড়ে সব Economics English কার্ড দেখাও",
"দেখানো Economics English কার্ডের তালিকা কপি করো",
"📈 Economics English — ",
"Economics English (",
"Economics English: ",
"Economics English",
"নোটে সেভ হয়েছে 📈",
"economics-english-list",
"economics-english",
"english,vocabulary,economics,demand,supply,study"
  }[i];}
}
