package com.plabon.studynotes;

// v11.37.0: Film & Theatre English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
// director Management-এ, stage/audience Music-এ, producer Economics-এ, poster Marketing-এ আগেই কার্ড আছে বলে এখানে আবার রাখা হয়নি।
final class FilmTheatreEnglishData {
  static String[][] data(){return new String[][]{
{"সিনেমা ও অভিনয়","movie — সিনেমা, চলচ্চিত্র (আমেরিকানে বেশি)","We watched a Bangla ___ at home last night.","movie","We watched a Bangla movie at home last night.","গত রাতে আমরা বাড়িতে একটা বাংলা সিনেমা দেখলাম।","movie আমেরিকান ইংরেজিতে বেশি; ব্রিটিশে একই অর্থে film-ও চলে — দুটোই ঠিক।","actor","cinema","comedy"},
{"সিনেমা ও অভিনয়","actor — অভিনেতা","The ___ practised his lines before the scene.","actor","The actor practised his lines before the scene.","অভিনেতা দৃশ্যটার আগে নিজের সংলাপ অনুশীলন করলেন।","actor অভিনয় করা পুরুষ; আজকাল নারী-পুরুষ দুজনের জন্যই actor বলা হয়।","actress","hero","villain"},
{"সিনেমা ও অভিনয়","actress — অভিনেত্রী","The ___ won an award for her first film.","actress","The actress won an award for her first film.","অভিনেত্রী তার প্রথম সিনেমার জন্যই পুরস্কার পেলেন।","actress অভিনেত্রী; -ess শেষে নারী বোঝায়, তবে actor-ও এখন সবার জন্য চলে।","actor","hero","character"},
{"সিনেমা ও অভিনয়","hero — নায়ক, বীর","In the story, the ___ saves the village from the flood.","hero","In the story, the hero saves the village from the flood.","গল্পে নায়ক গ্রামটাকে বন্যা থেকে বাঁচায়।","hero গল্পের প্রধান ভালো চরিত্র, আবার বাস্তবের বীরও; নায়িকা heroine।","villain","actor","character"},
{"সিনেমা ও অভিনয়","villain — খলনায়ক, ভিলেন","The ___ in the film steals the poor farmers' land.","villain","The villain in the film steals the poor farmers' land.","সিনেমার খলনায়ক গরিব কৃষকদের জমি কেড়ে নেয়।","villain গল্পের খারাপ চরিত্র; বানানে double l, উচ্চারণ ভিলেন।","hero","actor","dialogue"},
{"সিনেমা ও অভিনয়","character — চরিত্র (গল্পের)","My favourite ___ in the cartoon is the clever fox.","character","My favourite character in the cartoon is the clever fox.","কার্টুনে আমার প্রিয় চরিত্র চালাক শিয়ালটা।","character গল্পের চরিত্র, আবার মানুষের স্বভাব/বর্ণও character — প্রসঙ্গ দেখো।","hero","villain","scene"},
{"সিনেমা ও অভিনয়","dialogue — সংলাপ, কথোপকথন","The ___ between the mother and son made everyone cry.","dialogue","The dialogue between the mother and son made everyone cry.","মা আর ছেলের সংলাপ সবাইকে কাঁদিয়ে দিল।","dialogue দুই বা বেশি জনের কথোপকথন; একজনের লম্বা বক্তৃতা speech।","scene","character","subtitle"},
{"সিনেমা ও অভিনয়","scene — দৃশ্য","The last ___ of the play shows the family together again.","scene","The last scene of the play shows the family together again.","নাটকের শেষ দৃশ্যে পরিবারটাকে আবার একসঙ্গে দেখা যায়।","scene গল্পের একটা দৃশ্য; seen (দেখা) শব্দের সঙ্গে উচ্চারণ একই, বানান আলাদা।","dialogue","theatre","trailer"},
{"ধরন ও দেখা","cinema — সিনেমা হল, চলচ্চিত্রশিল্প","There is a small ___ near the bus stand.","cinema","There is a small cinema near the bus stand.","বাসস্ট্যান্ডের কাছে ছোট্ট একটা সিনেমা হল আছে।","cinema হলটাও, চলচ্চিত্রশিল্পও; go to the cinema মানে হলে গিয়ে সিনেমা দেখা।","theatre","movie","subtitle"},
{"ধরন ও দেখা","theatre — থিয়েটার, নাট্যমঞ্চ (আমেরিকানে theater)","We saw a stage play at the ___ in Dhaka.","theatre","We saw a stage play at the theatre in Dhaka.","আমরা ঢাকার থিয়েটারে একটা মঞ্চনাটক দেখলাম।","theatre মঞ্চনাটকের জায়গা; ব্রিটিশে -tre, আমেরিকানে theater।","cinema","scene","rehearsal"},
{"ধরন ও দেখা","comedy — কমেডি, হাসির সিনেমা/নাটক","This ___ made the whole class laugh.","comedy","This comedy made the whole class laugh.","এই হাসির সিনেমাটা পুরো ক্লাসকে হাসিয়ে দিল।","comedy হাসির ধরন; যিনি হাসান comedian, বিশেষণ comic/funny।","drama","horror","cartoon"},
{"ধরন ও দেখা","drama — নাটক, গম্ভীর গল্প","She acted in a school ___ about a freedom fighter.","drama","She acted in a school drama about a freedom fighter.","সে একজন মুক্তিযোদ্ধাকে নিয়ে স্কুলের নাটকে অভিনয় করেছিল।","drama মঞ্চ/টিভির গম্ভীর গল্প; নাটকীয় অর্থে dramatic।","comedy","theatre","dialogue"},
{"ধরন ও দেখা","horror — ভয়ের সিনেমা, আতঙ্ক","I cannot watch a ___ film alone at night.","horror","I cannot watch a horror film alone at night.","রাতে একা আমি ভয়ের সিনেমা দেখতে পারি না।","horror আতঙ্ক/ভয়ের ধরন; ভয়ংকর অর্থে horrible, ভয় পাওয়া terrified।","comedy","drama","documentary"},
{"ধরন ও দেখা","documentary — তথ্যচিত্র","The ___ shows the life of fishermen on the Padma.","documentary","The documentary shows the life of fishermen on the Padma.","তথ্যচিত্রটায় পদ্মার জেলেদের জীবন দেখানো হয়েছে।","documentary বাস্তব তথ্য নিয়ে বানানো ছবি; কাল্পনিক গল্পের ছবি feature film।","cartoon","horror","review"},
{"ধরন ও দেখা","cartoon — কার্টুন, অ্যানিমেশন ছবি","Children love the ___ about a talking cat.","cartoon","Children love the cartoon about a talking cat.","কথা-বলা বিড়ালের কার্টুনটা বাচ্চারা খুব ভালোবাসে।","cartoon আঁকা/অ্যানিমেশন ছবি; খবরের কাগজের ব্যঙ্গচিত্রও cartoon।","documentary","comedy","character"},
{"ধরন ও দেখা","subtitle — সাবটাইটেল, পর্দার নিচে লেখা অনুবাদ","Turn on the English ___ so I can follow the dialogue.","subtitle","Turn on the English subtitle so I can follow the dialogue.","ইংরেজি সাবটাইটেল চালু করো, যাতে সংলাপ বুঝতে পারি।","subtitle পর্দার নিচে লেখা কথা/অনুবাদ; মুখে বলা অনুবাদ dubbing।","dialogue","trailer","review"},
{"তৈরি ও মঞ্চ","screenplay — চিত্রনাট্য","He wrote the ___ of the film in three months.","screenplay","He wrote the screenplay of the film in three months.","তিন মাসে তিনি সিনেমাটার চিত্রনাট্য লিখলেন।","screenplay সিনেমার লেখা চিত্রনাট্য; মঞ্চনাটকের লেখা script/play।","dialogue","scene","trailer"},
{"তৈরি ও মঞ্চ","rehearsal — মহড়া, অনুশীলন","The actors came early for the final ___.","rehearsal","The actors came early for the final rehearsal.","অভিনেতারা শেষ মহড়ার জন্য আগেভাগে এলেন।","rehearsal অনুষ্ঠানের আগের অনুশীলন; ক্রিয়া rehearse।","premiere","applause","costume"},
{"তৈরি ও মঞ্চ","costume — পোশাক (অভিনয়ের সাজ)","She wore a red ___ for the dance scene.","costume","She wore a red costume for the dance scene.","নাচের দৃশ্যের জন্য সে লাল পোশাক পরেছিল।","costume অভিনয়/অনুষ্ঠানের বিশেষ সাজ; রোজকার পোশাক clothes/dress।","rehearsal","scene","character"},
{"তৈরি ও মঞ্চ","premiere — প্রথম প্রদর্শনী, প্রিমিয়ার","Many famous actors came to the ___ of the new film.","premiere","Many famous actors came to the premiere of the new film.","নতুন সিনেমার প্রথম প্রদর্শনীতে অনেক বিখ্যাত অভিনেতা এলেন।","premiere প্রথমবার দেখানো অনুষ্ঠান; উচ্চারণ প্রেমিয়ার, বানানে শেষে e।","trailer","review","award"},
{"তৈরি ও মঞ্চ","trailer — ট্রেলার, আগাম ঝলক","The ___ of the film looks exciting.","trailer","The trailer of the film looks exciting.","সিনেমাটার ট্রেলার দেখতে রোমাঞ্চকর লাগছে।","trailer সিনেমার ছোট আগাম ঝলক; গাড়ির পেছনে টানা গাড়িও trailer।","premiere","subtitle","scene"},
{"তৈরি ও মঞ্চ","review — রিভিউ, সমালোচনা/মতামত","The newspaper gave the film a good ___.","review","The newspaper gave the film a good review.","খবরের কাগজ সিনেমাটাকে ভালো রিভিউ দিল।","review মতামত/সমালোচনা; পরীক্ষার আগে ঝালাই করাও review।","award","trailer","documentary"},
{"তৈরি ও মঞ্চ","award — পুরস্কার","The young actress received an ___ for best acting.","award","The young actress received an award for best acting.","তরুণ অভিনেত্রী সেরা অভিনয়ের পুরস্কার পেলেন।","award আনুষ্ঠানিক পুরস্কার; প্রতিযোগিতায় জেতা জিনিস prize-ও হয়।","review","premiere","applause"},
{"তৈরি ও মঞ্চ","applause — হাততালি, করতালি","The play ended with loud ___ from everyone.","applause","The play ended with loud applause from everyone.","সবার জোর হাততালিতে নাটকটা শেষ হলো।","applause হাততালি (গোনা যায় না, an applause নয়); ক্রিয়া applaud।","award","rehearsal","theatre"}
}; }
  // v11.37.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 🎬 ‘Film & Theatre English’-এ (শব্দভাণ্ডার/টুলস থেকে) সিনেমা ও নাটকের ইংরেজি শব্দ — সিনেমা ও অভিনয় (movie, actor, actress, hero, villain, character, dialogue, scene), ধরন ও দেখা (cinema, theatre, comedy, drama, horror, documentary, cartoon, subtitle) ও তৈরি ও মঞ্চ (screenplay, rehearsal, costume, premiere, trailer, review, award, applause) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; movie আমেরিকানে বেশি কিন্তু film-ও একই অর্থে চলে, actor অভিনেতা কিন্তু actress অভিনেত্রী, hero নায়ক কিন্তু villain খলনায়ক, character গল্পের চরিত্র আবার স্বভাবও, dialogue কথোপকথন কিন্তু speech একজনের বক্তৃতা, scene দৃশ্য কিন্তু seen দেখা, cinema সিনেমা হল কিন্তু theatre মঞ্চনাটকের জায়গা (আমেরিকানে theater), comedy হাসির কিন্তু drama গম্ভীর নাটক আর horror ভয়ের, documentary বাস্তব তথ্যচিত্র কিন্তু cartoon আঁকা ছবি, subtitle পর্দার নিচে লেখা অনুবাদ কিন্তু dubbing মুখে বলা অনুবাদ, screenplay চিত্রনাট্য, rehearsal মহড়া, costume অভিনয়ের সাজ কিন্তু clothes রোজকার পোশাক, premiere প্রথম প্রদর্শনী, trailer আগাম ঝলক, review রিভিউ আবার ঝালাইও, award আনুষ্ঠানিক পুরস্কার, applause হাততালি — গোনা যায় না; director, stage, audience, producer ও poster-এর কার্ড অন্য মডিউলে আগেই আছে বলে এখানে আবার রাখা হয়নি; এটা সবচেয়ে দরকারি ২৪টাই, সিনেমা-নাটকের সব শব্দ নয়)\n"+LiteratureBooksEnglishData.t(0), // v11.38.0: Literature & Books English তথ্য chain
"সিনেমা ও নাটকের ইংরেজি তিন দলে শেখো: সিনেমা ও অভিনয় (movie, actor, actress, hero, villain, character, dialogue, scene), ধরন ও দেখা (cinema, theatre, comedy, drama, horror, documentary, cartoon, subtitle) আর তৈরি ও মঞ্চ (screenplay, rehearsal, costume, premiere, trailer, review, award, applause)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: cinema সিনেমা হল, theatre মঞ্চনাটকের জায়গা; hero নায়ক, villain খলনায়ক। director, stage ও audience অন্য মডিউলে আছে। এটা সবচেয়ে দরকারি ২৪টাই, সিনেমা-নাটকের সব শব্দ নয়।",
"🎉 সবগুলো ঠিক! সিনেমা ও নাটকের শব্দ ইংরেজিতে ঠিকঠাক বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: actor অভিনেতা কিন্তু actress অভিনেত্রী, hero নায়ক কিন্তু villain খলনায়ক, cinema সিনেমা হল কিন্তু theatre মঞ্চনাটক, comedy হাসির কিন্তু horror ভয়ের, subtitle লেখা অনুবাদ কিন্তু dubbing মুখে বলা অনুবাদ।",
"সিনেমা ও অভিনয়",
"ধরন ও দেখা",
"তৈরি ও মঞ্চ",
"filmTheatreEnglishQuizBest",
"filmTheatreEnglishQuery",
"filmTheatreEnglishFilter",
"movie, actor, cinema, subtitle + কুইজ",
"🎬 Film & Theatre English — সিনেমা ও নাটকের ইংরেজি শেখো",
"Film and Theatre English শেখো ও কুইজ খেলো",
"🎬 Film & Theatre English শেখো",
"🎬 Film & Theatre English শেখো ও কুইজ খেলো",
"🎬 Film & Theatre English কুইজ — ফল ",
"  🎬 Film & Theatre English",
"🎬 সিনেমার শব্দ বাছো কুইজ — ৫ প্রশ্ন",
"Film and Theatre English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: movie, actor, subtitle",
"খোঁজা ও filter ছেড়ে সব Film & Theatre English কার্ড দেখাও",
"দেখানো Film & Theatre English কার্ডের তালিকা কপি করো",
"🎬 Film & Theatre English — ",
"Film & Theatre English (",
"Film & Theatre English: ",
"Film & Theatre English",
"নোটে সেভ হয়েছে 🎬",
"film-theatre-english-list",
"film-theatre-english",
"english,vocabulary,film,movie,theatre,study"
  }[i];}
}
