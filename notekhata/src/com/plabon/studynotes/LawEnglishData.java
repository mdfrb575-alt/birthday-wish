package com.plabon.studynotes;

// v11.34.0: Law English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
// law, court, justice Civics English-এ আগেই আছে, তাই এখানে আবার রাখা হয়নি।
final class LawEnglishData {
  static String[][] data(){return new String[][]{
{"আদালত ও মানুষ","judge — বিচারক","The ___ listened to both sides carefully.","judge","The judge listened to both sides carefully.","বিচারক দুই পক্ষের কথা মন দিয়ে শুনলেন।","judge আদালতে রায় দেন; খেলায় বিচারক referee/umpire — প্রসঙ্গ দেখো।","lawyer","witness","victim"},
{"আদালত ও মানুষ","lawyer — আইনজীবী, উকিল","Our ___ will speak for us in court.","lawyer","Our lawyer will speak for us in court.","আমাদের আইনজীবী আদালতে আমাদের পক্ষে কথা বলবেন।","lawyer মক্কেলের পক্ষে যুক্তি দেন; judge দুই পক্ষ শুনে রায় দেন — কাজ আলাদা।","judge","accused","witness"},
{"আদালত ও মানুষ","witness — সাক্ষী","The ___ saw the accident with his own eyes.","witness","The witness saw the accident with his own eyes.","সাক্ষী নিজের চোখে দুর্ঘটনাটা দেখেছিলেন।","witness ঘটনা দেখেছেন বলে সাক্ষ্য দেন; witness ক্রিয়াও হয় — to witness মানে প্রত্যক্ষ করা।","victim","lawyer","judge"},
{"আদালত ও মানুষ","victim — শিকার, ক্ষতিগ্রস্ত ব্যক্তি","The flood ___ lost his home.","victim","The flood victim lost his home.","বন্যার শিকার লোকটি তার ঘরবাড়ি হারালেন।","victim যার ক্ষতি হয়েছে; অপরাধী criminal — দুটো উল্টো দিক।","criminal","accused","witness"},
{"আদালত ও মানুষ","accused — অভিযুক্ত","The ___ said he was not at the place.","accused","The accused said he was not at the place.","অভিযুক্ত বললেন তিনি ওই জায়গায় ছিলেন না।","accused মানে যার বিরুদ্ধে অভিযোগ — দোষ প্রমাণ না হওয়া পর্যন্ত guilty নয়।","guilty","victim","judge"},
{"আদালত ও মানুষ","trial — বিচার, মামলার শুনানি-প্রক্রিয়া","The ___ lasted for three months.","trial","The trial lasted for three months.","বিচারটা তিন মাস ধরে চলল।","trial পুরো বিচার-প্রক্রিয়া; পরীক্ষা-নিরীক্ষা অর্থেও trial হয় (trial version)।","hearing","verdict","evidence"},
{"আদালত ও মানুষ","hearing — শুনানি","The next ___ is on Monday.","hearing","The next hearing is on Monday.","পরের শুনানি সোমবার।","hearing একদিনের শুনানি; trial পুরো প্রক্রিয়া — এক trial-এ অনেক hearing হতে পারে।","trial","verdict","sentence"},
{"আদালত ও মানুষ","verdict — রায়","The court gave its ___ yesterday.","verdict","The court gave its verdict yesterday.","আদালত গতকাল রায় দিল।","verdict বিচারের শেষ সিদ্ধান্ত; sentence তার পরের শাস্তি — রায় আগে, শাস্তি পরে।","sentence","hearing","evidence"},
{"অপরাধ ও তদন্ত","crime — অপরাধ","Stealing is a ___.","crime","Stealing is a crime.","চুরি করা অপরাধ।","crime আইন ভাঙা কাজ; criminal সেই কাজ করা মানুষ।","criminal","theft","punishment"},
{"অপরাধ ও তদন্ত","criminal — অপরাধী","The ___ ran away from the police.","criminal","The criminal ran away from the police.","অপরাধী পুলিশের কাছ থেকে পালিয়ে গেল।","criminal বিশেষ্য অপরাধী, বিশেষণও হয় (criminal law ফৌজদারি আইন)।","crime","victim","witness"},
{"অপরাধ ও তদন্ত","theft — চুরি","He was arrested for ___ of a motorcycle.","theft","He was arrested for theft of a motorcycle.","মোটরসাইকেল চুরির জন্য তাকে গ্রেপ্তার করা হলো।","theft চুরির ঘটনা; thief চোর, steal চুরি করা — তিনটে রূপ আলাদা।","crime","arrest","fine"},
{"অপরাধ ও তদন্ত","arrest — গ্রেপ্তার করা","Police will ___ the man tonight.","arrest","Police will arrest the man tonight.","পুলিশ আজ রাতে লোকটাকে গ্রেপ্তার করবে।","arrest ধরে নিয়ে যাওয়া; under arrest মানে গ্রেপ্তার অবস্থায়।","investigate","punish","release"},
{"অপরাধ ও তদন্ত","evidence — প্রমাণ","There is no ___ against him.","evidence","There is no evidence against him.","তার বিরুদ্ধে কোনো প্রমাণ নেই।","evidence গোনা যায় না — evidences বলা হয় না; a piece of evidence বলতে হয়।","verdict","witness","trial"},
{"অপরাধ ও তদন্ত","investigate — তদন্ত করা","Officers are ___ the fire.","investigating","Officers are investigating the fire.","কর্মকর্তারা আগুনের ঘটনা তদন্ত করছেন।","investigate খুঁটিয়ে খোঁজা; investigation তদন্ত (বিশেষ্য)।","arrest","punish","accuse"},
{"অপরাধ ও তদন্ত","guilty — দোষী","He felt ___ for lying to his mother.","guilty","He felt guilty for lying to his mother.","মাকে মিথ্যা বলে সে অপরাধবোধ করল।","guilty দোষী/অপরাধবোধ; আদালতে guilty মানে দোষ প্রমাণিত।","innocent","accused","criminal"},
{"অপরাধ ও তদন্ত","innocent — নির্দোষ","The child is ___ and knows nothing.","innocent","The child is innocent and knows nothing.","শিশুটি নির্দোষ, সে কিছুই জানে না।","innocent নির্দোষ — guilty-র উল্টো; সরল/নিষ্পাপ অর্থেও innocent হয়।","guilty","accused","victim"},
{"শাস্তি ও চুক্তি","punishment — শাস্তি","The ___ for this crime is severe.","punishment","The punishment for this crime is severe.","এই অপরাধের শাস্তি কঠোর।","punishment শাস্তি (বিশেষ্য); punish শাস্তি দেওয়া (ক্রিয়া)।","crime","verdict","fine"},
{"শাস্তি ও চুক্তি","prison — কারাগার, জেল","He spent two years in ___.","prison","He spent two years in prison.","সে দুই বছর জেলে কাটাল।","in prison মানে বন্দি অবস্থায় — the ছাড়া; ভবন বোঝালে the prison।","court","trial","hearing"},
{"শাস্তি ও চুক্তি","fine — জরিমানা","He paid a ___ for parking in the wrong place.","fine","He paid a fine for parking in the wrong place.","ভুল জায়গায় গাড়ি রাখায় সে জরিমানা দিল।","fine জরিমানা; ভালো অর্থেও fine (I am fine) — প্রসঙ্গ দেখো।","tax","punishment","sentence"},
{"শাস্তি ও চুক্তি","sentence — সাজা, দণ্ড","The judge gave him a five-year ___.","sentence","The judge gave him a five-year sentence.","বিচারক তাকে পাঁচ বছরের সাজা দিলেন।","sentence সাজা; বাক্য অর্থেও sentence — দুটোই পরীক্ষায় আসে।","verdict","hearing","evidence"},
{"শাস্তি ও চুক্তি","legal — বৈধ, আইনসম্মত","It is ___ to ride with a licence.","legal","It is legal to ride with a licence.","লাইসেন্স নিয়ে গাড়ি চালানো বৈধ।","legal আইনে অনুমোদিত; illegal তার উল্টো — in- নয়, il- যোগ হয়।","illegal","guilty","innocent"},
{"শাস্তি ও চুক্তি","illegal — অবৈধ, বেআইনি","Selling expired medicine is ___.","illegal","Selling expired medicine is illegal.","মেয়াদোত্তীর্ণ ওষুধ বিক্রি অবৈধ।","illegal আইনবিরুদ্ধ; legal-এর আগে il- বসে, unlegal হয় না।","legal","criminal","accused"},
{"শাস্তি ও চুক্তি","contract — চুক্তি, চুক্তিপত্র","Read the ___ before you sign it.","contract","Read the contract before you sign it.","সই করার আগে চুক্তিপত্রটা পড়ো।","contract লিখিত আইনি চুক্তি; sign a contract মানে চুক্তিতে সই করা।","agreement","verdict","evidence"},
{"শাস্তি ও চুক্তি","agreement — সমঝোতা, চুক্তি","Both sides reached an ___ after discussion.","agreement","Both sides reached an agreement after discussion.","আলোচনার পর দুই পক্ষ সমঝোতায় পৌঁছাল।","agreement সাধারণ সমঝোতা/চুক্তি; contract বেশি আনুষ্ঠানিক ও আইনি।","contract","trial","hearing"}
}; }
  // v11.34.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; ⚖️ ‘Law English’-এ (শব্দভাণ্ডার/টুলস থেকে) আইন ও আদালতের ইংরেজি শব্দ — আদালত ও মানুষ (judge, lawyer, witness, victim, accused, trial, hearing, verdict), অপরাধ ও তদন্ত (crime, criminal, theft, arrest, evidence, investigate, guilty, innocent) ও শাস্তি ও চুক্তি (punishment, prison, fine, sentence, legal, illegal, contract, agreement) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; judge রায় দেন কিন্তু lawyer পক্ষে যুক্তি দেন, witness ঘটনা দেখেছেন, victim যার ক্ষতি হয়েছে কিন্তু criminal যে অপরাধ করেছে, accused অভিযুক্ত মাত্র — দোষ প্রমাণ না হলে guilty নয়, trial পুরো বিচার-প্রক্রিয়া কিন্তু hearing একদিনের শুনানি, verdict রায় কিন্তু sentence তার পরের সাজা, crime অপরাধ কিন্তু criminal অপরাধী, theft চুরি কিন্তু thief চোর আর steal চুরি করা, evidence প্রমাণ — গোনা যায় না, investigate তদন্ত করা, guilty দোষী কিন্তু innocent নির্দোষ, punishment শাস্তি কিন্তু punish শাস্তি দেওয়া, in prison বন্দি অবস্থায় the ছাড়া, fine জরিমানা আবার ভালোও, sentence সাজা আবার বাক্যও, legal বৈধ কিন্তু illegal অবৈধ — il- যোগ হয়, contract লিখিত আইনি চুক্তি কিন্তু agreement সাধারণ সমঝোতা; law, court, justice ‘Civics English’-এ আগেই আছে বলে এখানে আবার রাখা হয়নি; এটা সবচেয়ে দরকারি ২৪টাই, আইনের সব শব্দ নয়, আর এটা ভাষা শেখার পর্দা — আইনি পরামর্শ নয়)\\\\n"+MusicEnglishData.t(0), // v11.35.0: Music English তথ্য chain
"আইন ও আদালতের ইংরেজি তিন দলে শেখো: আদালত ও মানুষ (judge, lawyer, witness, victim, accused, trial, hearing, verdict), অপরাধ ও তদন্ত (crime, criminal, theft, arrest, evidence, investigate, guilty, innocent) আর শাস্তি ও চুক্তি (punishment, prison, fine, sentence, legal, illegal, contract, agreement)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। law, court, justice Civics English-এ আছে — এটা বিচার, অপরাধ আর শাস্তির ইংরেজি। কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: verdict রায়, sentence সাজা; accused মানেই guilty নয়। এটা ভাষা শেখার পর্দা, আইনি পরামর্শ নয়। এটা সবচেয়ে দরকারি ২৪টাই।",
"🎉 সবগুলো ঠিক! আইন ও আদালতের শব্দ ইংরেজিতে ঠিকঠাক বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: judge রায় দেন কিন্তু lawyer পক্ষে বলেন, trial পুরো প্রক্রিয়া কিন্তু hearing একদিনের শুনানি, verdict রায় কিন্তু sentence সাজা, crime অপরাধ কিন্তু criminal অপরাধী, guilty দোষী কিন্তু innocent নির্দোষ, legal বৈধ কিন্তু illegal অবৈধ।",
"আদালত ও মানুষ",
"অপরাধ ও তদন্ত",
"শাস্তি ও চুক্তি",
"lawEnglishQuizBest",
"lawEnglishQuery",
"lawEnglishFilter",
"judge, lawyer, evidence, guilty + কুইজ",
"⚖️ Law English — আইন ও আদালতের ইংরেজি শেখো",
"Law English শেখো ও কুইজ খেলো",
"⚖️ Law English শেখো",
"⚖️ Law English শেখো ও কুইজ খেলো",
"⚖️ Law English কুইজ — ফল ",
"  ⚖️ Law English",
"⚖️ আইনের শব্দ বাছো কুইজ — ৫ প্রশ্ন",
"Law English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: judge, lawyer, evidence",
"খোঁজা ও filter ছেড়ে সব Law English কার্ড দেখাও",
"দেখানো Law English কার্ডের তালিকা কপি করো",
"⚖️ Law English — ",
"Law English (",
"Law English: ",
"Law English",
"নোটে সেভ হয়েছে ⚖️",
"law-english-list",
"law-english",
"english,vocabulary,law,court,legal,study"
  }[i];}
}
