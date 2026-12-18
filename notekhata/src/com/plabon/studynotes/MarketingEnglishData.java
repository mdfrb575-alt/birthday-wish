package com.plabon.studynotes;

// v11.31.0: Marketing English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
// consumer/competition Economics English-এ, price/customer/discount Money & Shopping English-এ, retail/supplier/entrepreneur Accounting/Business English-এ, product Chemistry English-এ (উৎপাদ) আগেই আছে।
final class MarketingEnglishData {
  static String[][] data(){return new String[][]{
{"ব্র্যান্ড ও পণ্য","brand — ব্র্যান্ড, পরিচিত নাম","People trust this ___ because its soap is gentle.","brand","People trust this brand because its soap is gentle.","মানুষ এই ব্র্যান্ডকে বিশ্বাস করে কারণ এর সাবান কোমল।","brand পণ্যের পরিচিত নাম/পরিচয়; company কোম্পানি নিজে — এক কোম্পানির অনেক brand থাকতে পারে।","logo","slogan","packaging"},
{"ব্র্যান্ড ও পণ্য","logo — লোগো, প্রতীকচিহ্ন","You can recognise the shop by its green ___.","logo","You can recognise the shop by its green logo.","সবুজ লোগো দেখেই দোকানটা চেনা যায়।","logo ছবি/চিহ্নের পরিচয়; brand পুরো নাম-পরিচয়, logo তার দৃশ্যমান চিহ্ন।","slogan","brand","poster"},
{"ব্র্যান্ড ও পণ্য","slogan — স্লোগান, প্রচারবাক্য","Their ___ says: Taste the freshness!","slogan","Their slogan says: Taste the freshness!","তাদের স্লোগান: সতেজতার স্বাদ নাও!","slogan মনে রাখার মতো ছোট প্রচারবাক্য; logo ছবি, slogan কথা।","logo","campaign","leaflet"},
{"ব্র্যান্ড ও পণ্য","packaging — মোড়ক, প্যাকেজিং","Bright ___ makes the biscuits easy to notice.","packaging","Bright packaging makes the biscuits easy to notice.","উজ্জ্বল মোড়ক বিস্কুটগুলোকে সহজে চোখে পড়ায়।","packaging পণ্যের বাইরের মোড়ক/বাক্স; ভেতরের পণ্য নয়। package একটা প্যাকেটও হতে পারে।","brand","feature","warranty"},
{"ব্র্যান্ড ও পণ্য","feature — বৈশিষ্ট্য, সুবিধা","The best ___ of this phone is its long battery life.","feature","The best feature of this phone is its long battery life.","এই ফোনের সেরা বৈশিষ্ট্য এর দীর্ঘ ব্যাটারি-জীবন।","feature পণ্যের বিশেষ গুণ/সুবিধা; benefit ক্রেতা যা পায় — feature থেকে benefit আসে।","quality","packaging","slogan"},
{"ব্র্যান্ড ও পণ্য","quality — মান, গুণমান","Customers return when the ___ stays good.","quality","Customers return when the quality stays good.","মান ভালো থাকলে ক্রেতারা ফিরে আসে।","quality কতটা ভালো তা; quantity কতটা পরিমাণ — বানান কাছাকাছি, অর্থ আলাদা।","feature","brand","survey"},
{"ব্র্যান্ড ও পণ্য","warranty — ওয়ারেন্টি, মেরামতের প্রতিশ্রুতি","The fridge has a two-year ___ for free repairs.","warranty","The fridge has a two-year warranty for free repairs.","ফ্রিজটার বিনামূল্যে মেরামতের দুই বছরের ওয়ারেন্টি আছে।","warranty নির্দিষ্ট সময়ে মেরামত/বদলির লিখিত প্রতিশ্রুতি; guarantee আরও সাধারণ নিশ্চয়তা।","guarantee","packaging","campaign"},
{"ব্র্যান্ড ও পণ্য","guarantee — গ্যারান্টি, নিশ্চয়তা","We ___ fresh fish or your money back.","guarantee","We guarantee fresh fish or your money back.","আমরা সতেজ মাছের গ্যারান্টি দিই, নইলে টাকা ফেরত।","guarantee ক্রিয়া হিসেবেও হয় (নিশ্চয়তা দেওয়া); warranty সাধারণত নির্দিষ্ট মেয়াদের লিখিত শর্ত।","warranty","slogan","feedback"},
{"প্রচার ও বিজ্ঞাপন","advertisement — বিজ্ঞাপন","I saw an ___ for the new rice on television.","advertisement","I saw an advertisement for the new rice on television.","টেলিভিশনে নতুন চালের একটা বিজ্ঞাপন দেখলাম।","advertisement আনুষ্ঠানিক পুরো রূপ, কথায় ad; advertise ক্রিয়া (বিজ্ঞাপন দেওয়া)।","campaign","poster","brand"},
{"প্রচার ও বিজ্ঞাপন","campaign — প্রচারণা, ক্যাম্পেইন","Their Eid ___ offered gifts with every shirt.","campaign","Their Eid campaign offered gifts with every shirt.","তাদের ঈদ প্রচারণায় প্রতিটা শার্টের সঙ্গে উপহার ছিল।","campaign পরিকল্পিত প্রচারের পুরো ধারাবাহিক কাজ; একটা advertisement তার একটা অংশ মাত্র।","advertisement","promotion","billboard"},
{"প্রচার ও বিজ্ঞাপন","promotion — প্রমোশন, বিক্রি বাড়ানোর অফার","A buy-one-get-one ___ doubled their sales.","promotion","A buy-one-get-one promotion doubled their sales.","একটা কিনলে একটা ফ্রি প্রমোশনে তাদের বিক্রি দ্বিগুণ হলো।","promotion এখানে বিক্রি বাড়ানোর বিশেষ অফার; চাকরিতে পদোন্নতি অর্থেও promotion হয় — প্রসঙ্গ দেখো।","campaign","advertisement","slogan"},
{"প্রচার ও বিজ্ঞাপন","billboard — বিলবোর্ড, বড় বিজ্ঞাপন-ফলক","A huge ___ beside the highway shows the new drink.","billboard","A huge billboard beside the highway shows the new drink.","মহাসড়কের পাশে বিশাল বিলবোর্ডে নতুন পানীয়টা দেখানো হচ্ছে।","billboard রাস্তার পাশের বড় ফলক; poster ছোট ছাপানো কাগজ।","poster","leaflet","logo"},
{"প্রচার ও বিজ্ঞাপন","poster — পোস্টার","She put a colourful ___ on the shop wall.","poster","She put a colourful poster on the shop wall.","তিনি দোকানের দেয়ালে রঙিন পোস্টার লাগালেন।","poster দেয়ালে লাগানো ছাপানো বিজ্ঞাপন; leaflet হাতে দেওয়ার ছোট কাগজ।","billboard","leaflet","packaging"},
{"প্রচার ও বিজ্ঞাপন","leaflet — লিফলেট, প্রচারপত্র","Volunteers handed a ___ to every passer-by.","leaflet","Volunteers handed a leaflet to every passer-by.","স্বেচ্ছাসেবীরা প্রত্যেক পথচারীকে একটা লিফলেট দিলেন।","leaflet হাতে বিলি করা ছোট ছাপানো কাগজ; poster দেয়ালে থাকে, leaflet হাতে যায়।","poster","billboard","slogan"},
{"প্রচার ও বিজ্ঞাপন","social media — সামাজিক যোগাযোগমাধ্যম","Small shops now sell through ___ like Facebook.","social media","Small shops now sell through social media like Facebook.","ছোট দোকান এখন ফেসবুকের মতো সামাজিক মাধ্যম দিয়ে বিক্রি করে।","social media সমষ্টিগত নাম, সাধারণত একবচন ক্রিয়া: social media is...; medium একবচন, media বহুবচন রূপ।","campaign","advertisement","survey"},
{"প্রচার ও বিজ্ঞাপন","influencer — ইনফ্লুয়েন্সার, প্রভাবশালী প্রচারক","An ___ reviewed the shoes for her followers.","influencer","An influencer reviewed the shoes for her followers.","একজন ইনফ্লুয়েন্সার তার অনুসারীদের জন্য জুতোগুলো রিভিউ করলেন।","influencer অনুসারীদের সিদ্ধান্তে প্রভাব ফেলেন; সব বিজ্ঞাপনদাতাই influencer নন।","competitor","customer","audience"},
{"বাজার ও ক্রেতা-মন","target market — লক্ষ্য-বাজার, নির্দিষ্ট ক্রেতাগোষ্ঠী","Students are the ___ for this cheap notebook.","target market","Students are the target market for this cheap notebook.","এই সস্তা খাতার লক্ষ্য-বাজার ছাত্ররা।","target market যাদের জন্য পণ্য বানানো/বেচা; সবাইকে বেচতে চাইলে target থাকে না।","market share","competitor","campaign"},
{"বাজার ও ক্রেতা-মন","market research — বাজার গবেষণা","Before opening, they did ___ on local tastes.","market research","Before opening, they did market research on local tastes.","খোলার আগে তারা স্থানীয় রুচি নিয়ে বাজার গবেষণা করল।","market research ক্রেতা কী চায় তা জানার অনুসন্ধান; survey তার একটা উপায় মাত্র।","survey","feedback","promotion"},
{"বাজার ও ক্রেতা-মন","survey — জরিপ","A short ___ asked buyers which flavour they liked.","survey","A short survey asked buyers which flavour they liked.","ছোট একটা জরিপে ক্রেতাদের জিজ্ঞেস করা হলো কোন স্বাদ পছন্দ।","survey প্রশ্ন করে মতামত সংগ্রহ; জমি মাপার survey-ও হয় — প্রসঙ্গ দেখো।","feedback","market research","leaflet"},
{"বাজার ও ক্রেতা-মন","feedback — মতামত, প্রতিক্রিয়া","Honest ___ helped the bakery improve its bread.","feedback","Honest feedback helped the bakery improve its bread.","সৎ মতামত বেকারিকে রুটি আরও ভালো করতে সাহায্য করল।","feedback ব্যবহারের পর পাওয়া মতামত; survey আগে থেকে প্রশ্ন করে নেওয়া তথ্য।","survey","slogan","warranty"},
{"বাজার ও ক্রেতা-মন","competitor — প্রতিযোগী","A new ___ opened a tea stall across the road.","competitor","A new competitor opened a tea stall across the road.","রাস্তার ওপারে নতুন এক প্রতিযোগী চায়ের দোকান খুলল।","competitor একই ক্রেতার জন্য লড়া অন্য বিক্রেতা; competition প্রতিযোগিতা নিজে (Economics English-এ আছে)।","influencer","supplier","brand"},
{"বাজার ও ক্রেতা-মন","market share — বাজারের অংশ","Their soap holds the largest ___ in the district.","market share","Their soap holds the largest market share in the district.","জেলায় তাদের সাবানের বাজারের অংশ সবচেয়ে বড়।","market share মোট বিক্রির কত অংশ একজনের; share মালিকানার অংশ থেকে আলাদা (Accounting English-এ)।","target market","brand loyalty","campaign"},
{"বাজার ও ক্রেতা-মন","brand loyalty — ব্র্যান্ডের প্রতি আনুগত্য","___ keeps people buying the same tea for years.","brand loyalty","Brand loyalty keeps people buying the same tea for years.","ব্র্যান্ডের প্রতি আনুগত্য মানুষকে বছরের পর বছর একই চা কেনায়।","brand loyalty অভ্যাস/বিশ্বাসে একই brand কেনা; দাম কমলেই বদলে গেলে loyalty দুর্বল।","market share","feedback","quality"},
{"বাজার ও ক্রেতা-মন","word of mouth — মুখে মুখে প্রচার","The tiny restaurant grew by ___ alone.","word of mouth","The tiny restaurant grew by word of mouth alone.","ছোট্ট রেস্তোরাঁটা শুধু মুখে মুখে প্রচারেই বড় হলো।","word of mouth মানুষের মুখের কথায় ছড়ানো; বিজ্ঞাপনের টাকা লাগে না, কিন্তু মান লাগে।","advertisement","social media","leaflet"}
}; }
  // v11.31.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 📣 ‘Marketing English’-এ (শব্দভাণ্ডার/টুলস থেকে) বিপণন ও প্রচারের ইংরেজি শব্দ — ব্র্যান্ড ও পণ্য (brand, logo, slogan, packaging, feature, quality, warranty, guarantee), প্রচার ও বিজ্ঞাপন (advertisement, campaign, promotion, billboard, poster, leaflet, social media, influencer) ও বাজার ও ক্রেতা-মন (target market, market research, survey, feedback, competitor, market share, brand loyalty, word of mouth) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; brand পুরো পরিচয় কিন্তু logo তার চিহ্ন, slogan প্রচারবাক্য কিন্তু logo ছবি, feature পণ্যের গুণ কিন্তু quality মান, quality মান কিন্তু quantity পরিমাণ, warranty নির্দিষ্ট মেয়াদের মেরামত-প্রতিশ্রুতি কিন্তু guarantee সাধারণ নিশ্চয়তা, advertisement একটা বিজ্ঞাপন কিন্তু campaign পুরো প্রচারণা, promotion বিক্রির অফার কিন্তু চাকরিতে পদোন্নতিও হয়, billboard রাস্তার বড় ফলক কিন্তু poster দেয়ালের কাগজ, leaflet হাতে দেওয়া কাগজ, social media সমষ্টিগত নাম, influencer অনুসারীদের প্রভাবিত করেন, target market নির্দিষ্ট ক্রেতাগোষ্ঠী কিন্তু market share মোট বিক্রির অংশ, market research পুরো অনুসন্ধান কিন্তু survey তার এক উপায়, feedback ব্যবহারের পরের মতামত, competitor প্রতিযোগী বিক্রেতা কিন্তু competition প্রতিযোগিতা নিজে, brand loyalty একই brand কেনার অভ্যাস, word of mouth মুখে মুখে প্রচার; consumer, competition ‘Economics English’-এ, price, customer, discount ‘Money & Shopping English’-এ, retail, supplier, entrepreneur ‘Accounting / Business English’-এ এবং product ‘Chemistry English’-এ (উৎপাদ অর্থে) আগেই আছে বলে এখানে আবার রাখা হয়নি; এটা সবচেয়ে দরকারি ২৪টাই, বিপণনের সব শব্দ নয়)\\\\n"+ManagementEnglishData.t(0), // v11.32.0: Management English তথ্য chain
"বিপণন ও প্রচারের ইংরেজি তিন দলে শেখো: ব্র্যান্ড ও পণ্য (brand, logo, slogan, packaging, feature, quality, warranty, guarantee), প্রচার ও বিজ্ঞাপন (advertisement, campaign, promotion, billboard, poster, leaflet, social media, influencer) আর বাজার ও ক্রেতা-মন (target market, market research, survey, feedback, competitor, market share, brand loyalty, word of mouth)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। consumer, competition Economics English-এ, price, customer Money & Shopping English-এ আর retail, supplier Accounting / Business English-এ আছে — এটা পণ্য মানুষের কাছে পৌঁছে দেওয়ার ইংরেজি। কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: brand পরিচয়, logo চিহ্ন, slogan কথা। এটা সবচেয়ে দরকারি ২৪টাই।",
"🎉 সবগুলো ঠিক! বিপণন ও প্রচারের শব্দ ইংরেজিতে ঠিকঠাক বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: brand পরিচয় কিন্তু logo চিহ্ন, slogan কথা কিন্তু logo ছবি, quality মান কিন্তু quantity পরিমাণ, warranty মেয়াদি মেরামত-প্রতিশ্রুতি কিন্তু guarantee সাধারণ নিশ্চয়তা, advertisement একটা বিজ্ঞাপন কিন্তু campaign পুরো প্রচারণা, target market ক্রেতাগোষ্ঠী কিন্তু market share বিক্রির অংশ।",
"ব্র্যান্ড ও পণ্য",
"প্রচার ও বিজ্ঞাপন",
"বাজার ও ক্রেতা-মন",
"marketingEnglishQuizBest",
"marketingEnglishQuery",
"marketingEnglishFilter",
"brand, advertisement, campaign, survey + কুইজ",
"📣 Marketing English — বিপণন ও প্রচারের ইংরেজি শেখো",
"Marketing English শেখো ও কুইজ খেলো",
"📣 Marketing English শেখো",
"📣 Marketing English শেখো ও কুইজ খেলো",
"📣 Marketing English কুইজ — ফল ",
"  📣 Marketing English",
"📣 বিপণনের শব্দ বাছো কুইজ — ৫ প্রশ্ন",
"Marketing English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: brand, campaign, survey",
"খোঁজা ও filter ছেড়ে সব Marketing English কার্ড দেখাও",
"দেখানো Marketing English কার্ডের তালিকা কপি করো",
"📣 Marketing English — ",
"Marketing English (",
"Marketing English: ",
"Marketing English",
"নোটে সেভ হয়েছে 📣",
"marketing-english-list",
"marketing-english",
"english,vocabulary,marketing,brand,advertisement,business,study"
  }[i];}
}
