package com.plabon.studynotes;

// v11.5.0: Time / Clock English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
final class TimeClockData {
  static String[][] data(){return new String[][]{
{"ঘড়ির সময় বলা","7:00 → seven o'clock","The class starts at ____.","seven o'clock","The class starts at seven o'clock.","ক্লাসটা সাতটায় শুরু হয়।","পুরো ঘণ্টায় o'clock: seven o'clock, ten o'clock। মিনিট থাকলে o'clock বসে না।","seven o'clocks","seven clock","seven hours"},
{"ঘড়ির সময় বলা","7:15 → quarter past seven","The bus leaves at ____ (7:15).","quarter past seven","The bus leaves at quarter past seven.","বাসটা সাতটা পনেরোয় ছাড়ে।","quarter = ১৫ মিনিট; past মানে ঘণ্টা পেরিয়ে গেছে। ডিজিটালভাবে seven fifteen-ও বলা যায়।","quarter to seven","half past seven","seven quarter"},
{"ঘড়ির সময় বলা","7:30 → half past seven","We eat breakfast at ____ (7:30).","half past seven","We eat breakfast at half past seven.","আমরা সাড়ে সাতটায় নাশতা খাই।","half past = আধ ঘণ্টা পেরিয়ে। half to seven বলা হয় না।","half past eight","quarter to eight","half seven"},
{"ঘড়ির সময় বলা","7:45 → quarter to eight","The shop closes at ____ (7:45).","quarter to eight","The shop closes at quarter to eight.","দোকানটা আটটা বাজতে পনেরো মিনিট বাকি থাকতে বন্ধ হয়।","to মানে পরের ঘণ্টা আসতে বাকি: 7:45-এ আটটা বাজতে quarter বাকি, তাই quarter to eight।","quarter past seven","quarter to seven","half past seven"},
{"ঘড়ির সময় বলা","7:05 → five past seven","I woke up at ____ (7:05).","five past seven","I woke up at five past seven.","আমি সাতটা পাঁচে ঘুম থেকে উঠলাম।","মিনিট আগে, তারপর past, তারপর ঘণ্টা: five past seven।","five to seven","five past eight","fifty past seven"},
{"ঘড়ির সময় বলা","7:55 → five to eight","Hurry up! It is ____ (7:55).","five to eight","Hurry up! It is five to eight.","তাড়াতাড়ি করো! আটটা বাজতে পাঁচ মিনিট বাকি।","৩০ মিনিট পেরোলে সাধারণত to দিয়ে পরের ঘণ্টার দিকে বলা হয়: five to eight।","five past eight","five to seven","fifty-five to eight"},
{"ঘড়ির সময় বলা","7:20 → twenty past seven","The train arrives at ____ (7:20).","twenty past seven","The train arrives at twenty past seven.","ট্রেনটা সাতটা বিশে পৌঁছায়।","twenty past seven = 7:20। ডিজিটালভাবে seven twenty-ও চলে।","twenty to seven","twenty past eight","two past seven"},
{"ঘড়ির সময় বলা","7:40 → twenty to eight","The film starts at ____ (7:40).","twenty to eight","The film starts at twenty to eight.","ছবিটা আটটা বাজতে বিশ মিনিট বাকি থাকতে শুরু হয়।","7:40 মানে আটটা বাজতে ২০ মিনিট বাকি — twenty to eight।","twenty past seven","twenty to seven","forty to eight"},
{"দিনের অংশ ও am/pm","noon — দুপুর ১২টা","We eat lunch at ____, in the middle of the day.","noon","We eat lunch at noon, in the middle of the day.","আমরা দুপুর বারোটায়, দিনের মাঝখানে, দুপুরের খাবার খাই।","noon = দিনের ১২টা (12 p.m.)। রাতের ১২টা midnight — গুলিয়ে ফেলো না।","midnight","morning","evening"},
{"দিনের অংশ ও am/pm","midnight — রাত ১২টা","The date changes at ____, in the middle of the night.","midnight","The date changes at midnight, in the middle of the night.","রাত বারোটায়, রাতের মাঝখানে, তারিখ বদলে যায়।","midnight = রাতের ১২টা (12 a.m.)। mid- মানে মাঝখান, night মানে রাত।","noon","midday","afternoon"},
{"দিনের অংশ ও am/pm","a.m. — রাত ১২টার পর থেকে দুপুরের আগে","School starts at 8 ____, in the morning.","a.m.","School starts at 8 a.m., in the morning.","স্কুল সকাল আটটায় শুরু হয়।","a.m. = মধ্যরাত থেকে দুপুরের আগ পর্যন্ত (সকালের দিক)। 12 a.m. = midnight।","p.m.","noon","midnight"},
{"দিনের অংশ ও am/pm","p.m. — দুপুরের পর থেকে রাত ১২টার আগে","We play football at 5 ____, in the afternoon.","p.m.","We play football at 5 p.m., in the afternoon.","আমরা বিকেল পাঁচটায় ফুটবল খেলি।","p.m. = দুপুর থেকে মধ্যরাতের আগ পর্যন্ত। 12 p.m. = noon।","a.m.","noon","midnight"},
{"দিনের অংশ ও am/pm","in the morning — সকালে","I wake up early ____.","in the morning","I wake up early in the morning.","আমি সকালে তাড়াতাড়ি ঘুম থেকে উঠি।","দিনের অংশের আগে in: in the morning/afternoon/evening — কিন্তু at night ব্যতিক্রম।","at the morning","on the morning","in morning"},
{"দিনের অংশ ও am/pm","in the afternoon — বিকেলে/দুপুরের পরে","We have a class ____, after lunch.","in the afternoon","We have a class in the afternoon, after lunch.","দুপুরের খাবারের পরে, বিকেলে আমাদের ক্লাস আছে।","afternoon = দুপুরের (noon-এর) পরে — after + noon মনে রাখো।","at the afternoon","on the afternoon","in afternoon"},
{"দিনের অংশ ও am/pm","in the evening — সন্ধ্যায়","My father comes home ____.","in the evening","My father comes home in the evening.","আমার বাবা সন্ধ্যায় বাড়ি ফেরেন।","evening-এর আগে in the; কিন্তু night-এর আগে at — এই জোড়াটা মুখস্থ রাখো।","at the evening","on the evening","in evening"},
{"দিনের অংশ ও am/pm","at night — রাতে","It is very quiet here ____.","at night","It is very quiet here at night.","রাতে এখানে খুব নীরব থাকে।","morning/afternoon/evening-এ in the হলেও night-এ at night — the-ও বসে না।","in night","on night","at the night"},
{"সময়ের কথা ও পরিকল্পনা","What time is it? — কয়টা বাজে?","____? — It is half past three.","What time is it","What time is it? — It is half past three.","কয়টা বাজে? — সাড়ে তিনটা বাজে।","সময় জানতে What time is it? অথবা What's the time? — দুটোই চলে।","What time it is","How time is it","What is time"},
{"সময়ের কথা ও পরিকল্পনা","on time — ঠিক সময়ে (দেরি নয়)","The train arrived ____, not late at all.","on time","The train arrived on time, not late at all.","ট্রেনটা ঠিক সময়ে পৌঁছাল, একটুও দেরি নয়।","on time = নির্ধারিত সময়েই। in time মানে শেষ মুহূর্তের আগে কোনোমতে পৌঁছানো — ফারাকটা খেয়াল করো।","at time","by time","for time"},
{"সময়ের কথা ও পরিকল্পনা","late — দেরি (lately নয়)","Sorry, I am ____; the bus was very slow.","late","Sorry, I am late; the bus was very slow.","দুঃখিত, আমার দেরি হয়ে গেছে; বাসটা খুব ধীর ছিল।","late = দেরি; lately = সম্প্রতি (I have been busy lately)। বানান কাছাকাছি, অর্থ আলাদা।","lately","later","latest"},
{"সময়ের কথা ও পরিকল্পনা","early — তাড়াতাড়ি/আগেভাগে","I woke up ____ today, before everyone else.","early","I woke up early today, before everyone else.","আজ আমি সবার আগে, তাড়াতাড়ি ঘুম থেকে উঠলাম।","early-র বিপরীত late। early সকালে/আগে, late দেরিতে।","earlily","lately","late"},
{"সময়ের কথা ও পরিকল্পনা","How long does it take? — কতক্ষণ লাগে?","____ to reach Dhaka by bus? — About five hours.","How long does it take","How long does it take to reach Dhaka by bus? — About five hours.","বাসে ঢাকায় পৌঁছাতে কতক্ষণ লাগে? — প্রায় পাঁচ ঘণ্টা।","সময়কাল জানতে How long...? আর যাত্রার সময়ে does it take জোড়াটা লাগে।","How long it takes","How many time does it take","How long is it take"},
{"সময়ের কথা ও পরিকল্পনা","for two hours — দুই ঘণ্টা ধরে","I studied ____ last night.","for two hours","I studied for two hours last night.","গত রাতে আমি দুই ঘণ্টা ধরে পড়লাম।","for + সময়কাল (for two hours, for three days); since + শুরুর মুহূর্ত (since Monday)।","since two hours","during two hours","from two hours"},
{"সময়ের কথা ও পরিকল্পনা","since Monday — সোমবার থেকে","I have been ill ____.","since Monday","I have been ill since Monday.","আমি সোমবার থেকে অসুস্থ আছি।","since + শুরুর সময়, সাধারণত present perfect-এর সঙ্গে (have been)। সময়কাল হলে for।","for Monday","by Monday","at Monday"},
{"সময়ের কথা ও পরিকল্পনা","every day — প্রতিদিন (everyday নয়)","I practise English ____.","every day","I practise English every day.","আমি প্রতিদিন ইংরেজি অনুশীলন করি।","প্রতিদিন বোঝাতে দুই শব্দ every day; এক শব্দ everyday মানে দৈনন্দিন (everyday English)।","everyday","every days","all days"}
}; }
  // v11.5.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 🕐 ‘Time / Clock English’-এ (শব্দভাণ্ডার/টুলস থেকে) ঘড়ির সময় ইংরেজিতে বলা — ঘড়ির সময় বলা (seven o'clock, quarter past seven, half past seven, quarter to eight, five past seven, five to eight, twenty past seven, twenty to eight), দিনের অংশ ও am/pm (noon, midnight, a.m., p.m., in the morning, in the afternoon, in the evening, at night) ও সময়ের কথা ও পরিকল্পনা (What time is it?, on time, late, early, How long does it take?, for two hours, since Monday, every day) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক সময়ের রূপটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; past মানে ঘণ্টা পেরিয়ে আর to মানে পরের ঘণ্টা আসতে বাকি, noon দিনের ১২টা আর midnight রাতের ১২টা, in the morning/afternoon/evening হলেও at night, late দেরি কিন্তু lately সম্প্রতি, for-এর পরে সময়কাল আর since-এর পরে শুরুর মুহূর্ত, প্রতিদিন every day দুই শব্দ — ডিজিটালভাবে seven fifteen/seven forty বললেও চলে, কুইজে সেই বিকল্প রাখা হয়নি যাতে ঠিক উত্তর একটাই থাকে; এটা সবচেয়ে দরকারি ২৪টাই, সময়ের সব কথা নয়)\n"+ColoursShapesData.t(0), // v11.6.0: MainActivity constant-pool পূর্ণ, Colours-এর তথ্য এখান থেকে
"ঘড়ি দেখে ইংরেজিতে সময় বলতে গিয়ে আটকায় past আর to-তে: 7:15 quarter past seven, কিন্তু 7:45 quarter to eight — কারণ তখন আটটা বাজতে পনেরো মিনিট বাকি। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড: ঘড়ির সময় বলা (o'clock, quarter/half past, quarter to, five/twenty past ও to), দিনের অংশ ও am/pm (noon, midnight, a.m., p.m., in the morning/afternoon/evening, at night) আর সময়ের কথা ও পরিকল্পনা (What time is it?, on time, late, early, How long does it take?, for two hours, since Monday, every day)। কুইজে শূন্যস্থানসহ বাক্যে প্রসঙ্গ দেখে ঠিক রূপটা বাছতে হয় — 🔊 চাপলে শূন্যস্থানসহ বাক্যটাই শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: পুরো ঘণ্টায় o'clock; ৩০ মিনিট পর্যন্ত past, তার পরে সাধারণত to দিয়ে পরের ঘণ্টা; noon = দিনের ১২টা (12 p.m.), midnight = রাতের ১২টা (12 a.m.); in the morning/afternoon/evening কিন্তু at night; on time = ঠিক নির্ধারিত সময়ে, in time = শেষ মুহূর্তের আগে কোনোমতে; late = দেরি, lately = সম্প্রতি; for + সময়কাল, since + শুরুর মুহূর্ত; প্রতিদিন every day (দুই শব্দ), everyday মানে দৈনন্দিন। ডিজিটালভাবে seven fifteen, seven forty বললেও ঠিক — কুইজে ওই রূপ বিকল্পে রাখা হয়নি, যাতে ঠিক উত্তর একটাই থাকে। এটা সবচেয়ে দরকারি ২৪টাই — সময়ের সব কথা এখানে নেই।",
"🎉 সবগুলো ঠিক! ঘড়ির সময় এখন ইংরেজিতে বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: past মানে ঘণ্টা পেরিয়ে, to মানে পরের ঘণ্টা আসতে বাকি (7:45 = quarter to eight); noon দিনের ১২টা, midnight রাতের ১২টা; in the morning/afternoon/evening কিন্তু at night; late দেরি, lately সম্প্রতি; for-এর পরে সময়কাল, since-এর পরে শুরুর মুহূর্ত; প্রতিদিন every day দুই শব্দে।",
"ঘড়ির সময় বলা",
"দিনের অংশ ও am/pm",
"সময়ের কথা ও পরিকল্পনা",
"timeClockQuizBest",
"timeClockQuery",
"timeClockFilter",
"o'clock, quarter past, noon, at night + কুইজ",
"🕐 Time / Clock English — o'clock, quarter past, noon শেখো",
"Time and Clock English শেখো ও কুইজ খেলো",
"🕐 Time / Clock শেখো",
"🕐 Time / Clock English শেখো ও কুইজ খেলো",
"🕐 Time কুইজ — ফল ",
"  🕐 Time / Clock",
"🕐 প্রসঙ্গ দেখে সময়ের রূপ বাছো কুইজ — ৫ প্রশ্ন",
"Time and Clock কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: quarter, noon, midnight, late",
"খোঁজা ও filter ছেড়ে সব Time কার্ড দেখাও",
"দেখানো Time কার্ডের তালিকা কপি করো",
"🕐 Time / Clock English — ",
"Time / Clock English (",
"Time: ",
"Time / Clock English",
"নোটে সেভ হয়েছে 🕐",
"time-clock-list",
"time-clock",
"english,vocabulary,time,clock"
  }[i];}
}
