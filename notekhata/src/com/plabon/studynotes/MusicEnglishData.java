package com.plabon.studynotes;

// v11.35.0: Music English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
// singer, guitar, rhythm বানান/উচ্চারণ অনুশীলনে উদাহরণ হিসেবে আগেই আছে, কিন্তু শব্দভাণ্ডার কার্ড হিসেবে নয়।
final class MusicEnglishData {
  static String[][] data(){return new String[][]{
{"গান ও শিল্পী","song — গান","My favourite ___ is about a river and a boat.","song","My favourite song is about a river and a boat.","আমার প্রিয় গানটা একটা নদী আর নৌকা নিয়ে।","song গাওয়া গান; sing গাওয়া, singer গায়ক/গায়িকা — তিনটে রূপ আলাদা।","melody","album","concert"},
{"গান ও শিল্পী","singer — গায়ক, গায়িকা","The ___ sang the last song very softly.","singer","The singer sang the last song very softly.","গায়িকা শেষ গানটা খুব নরম সুরে গাইলেন।","singer গান গাওয়া মানুষ; musician যেকোনো বাদ্যযন্ত্র বাজানো শিল্পীও হতে পারেন।","musician","band","audience"},
{"গান ও শিল্পী","musician — সঙ্গীতশিল্পী","A good ___ practises every day.","musician","A good musician practises every day.","ভালো সঙ্গীতশিল্পী প্রতিদিন অনুশীলন করেন।","music থেকে musician; শেষে -cian বানানটা খেয়াল করো — musican নয়।","singer","composer","audience"},
{"গান ও শিল্পী","band — ব্যান্ড, সঙ্গীতদল","The ___ played five songs at the school fair.","band","The band played five songs at the school fair.","ব্যান্ডটা স্কুল মেলায় পাঁচটা গান বাজাল।","band সঙ্গীতদল; আবার ফিতা/বাঁধন অর্থেও band হয় — প্রসঙ্গ দেখো।","album","stage","chorus"},
{"গান ও শিল্পী","concert — কনসার্ট, সঙ্গীতানুষ্ঠান","Thousands of people came to the open-air ___.","concert","Thousands of people came to the open-air concert.","খোলা মাঠের কনসার্টে হাজার হাজার মানুষ এসেছিল।","concert শোনার অনুষ্ঠান; contest প্রতিযোগিতা — বানানে মিল থাকলেও অর্থ আলাদা।","album","lyrics","melody"},
{"গান ও শিল্পী","album — অ্যালবাম, গানের সংকলন","Her new ___ has ten songs.","album","Her new album has ten songs.","তার নতুন অ্যালবামে দশটা গান আছে।","album গানের সংকলন; ছবির অ্যালবামও album — প্রসঙ্গ দেখো।","song","concert","lyrics"},
{"গান ও শিল্পী","lyrics — গানের কথা","I know the tune, but I forgot the ___.","lyrics","I know the tune, but I forgot the lyrics.","সুরটা জানি, কিন্তু গানের কথাগুলো ভুলে গেছি।","lyrics গানের শব্দগুলো, সাধারণত বহুবচনে; সুরটা melody/tune।","melody","rhythm","beat"},
{"গান ও শিল্পী","melody — সুর","The flute played a sweet ___.","melody","The flute played a sweet melody.","বাঁশিতে মিষ্টি একটা সুর বাজল।","melody মূল সুরের লাইন; rhythm তালের ছন্দ — সুর আর তাল আলাদা।","rhythm","lyrics","beat"},
{"বাদ্যযন্ত্র","guitar — গিটার","He plays the ___ with his fingers.","guitar","He plays the guitar with his fingers.","সে আঙুল দিয়ে গিটার বাজায়।","guitar-এ u নীরব — ‘গিটার’; play the guitar, বাদ্যযন্ত্রের আগে the বসে।","violin","flute","drum"},
{"বাদ্যযন্ত্র","piano — পিয়ানো","She learned to play the ___ at school.","piano","She learned to play the piano at school.","সে স্কুলে পিয়ানো বাজানো শিখেছে।","piano বাজানো play the piano; বহুবচন pianos — শেষে es নয়।","guitar","tabla","trumpet"},
{"বাদ্যযন্ত্র","violin — বেহালা","The ___ has four strings.","violin","The violin has four strings.","বেহালায় চারটা তার থাকে।","violin বেহালা, বাজান যিনি violinist; তারগুলো strings।","guitar","flute","harmonium"},
{"বাদ্যযন্ত্র","drum — ঢোল, ড্রাম","He beat the ___ to start the dance.","drum","He beat the drum to start the dance.","নাচ শুরু করতে সে ঢোলে বাড়ি দিল।","drum বাজানো beat the drum; drummer যিনি বাজান।","tabla","trumpet","piano"},
{"বাদ্যযন্ত্র","flute — বাঁশি","The shepherd played the ___ under the tree.","flute","The shepherd played the flute under the tree.","রাখাল গাছের নিচে বাঁশি বাজাচ্ছিল।","flute বাঁশি; ফুঁ দিয়ে বাজানো যন্ত্র — blow the flute-ও বলা যায়।","violin","guitar","trumpet"},
{"বাদ্যযন্ত্র","tabla — তবলা","The ___ keeps the rhythm with the song.","tabla","The tabla keeps the rhythm with the song.","তবলা গানের সঙ্গে তাল ধরে রাখে।","tabla জোড়া তবলা একসঙ্গে একটা যন্ত্র ধরা হয়; তাল রাখাই এর কাজ।","drum","harmonium","piano"},
{"বাদ্যযন্ত্র","trumpet — ট্রাম্পেট, ভেঁপু","The soldier blew the ___ in the morning.","trumpet","The soldier blew the trumpet in the morning.","সৈনিক সকালে ট্রাম্পেট বাজাল।","trumpet ফুঁ দিয়ে বাজানো ধাতব যন্ত্র; blow the trumpet।","flute","violin","drum"},
{"বাদ্যযন্ত্র","harmonium — হারমোনিয়াম","Grandmother sings with a ___ every evening.","harmonium","Grandmother sings with a harmonium every evening.","দাদি প্রতিদিন সন্ধ্যায় হারমোনিয়াম বাজিয়ে গান করেন।","harmonium হাতে বাতাস টেনে বাজানো হয়; রবীন্দ্র/নজরুল গানে খুব ব্যবহৃত।","piano","tabla","guitar"},
{"মঞ্চ ও পরিবেশনা","rhythm — ছন্দ, তাল","Clap your hands to the ___ of the song.","rhythm","Clap your hands to the rhythm of the song.","গানের তালে তালে হাততালি দাও।","rhythm বানানে স্বরবর্ণ নেই — RHYTHM, y-টাই স্বরের কাজ করে।","melody","lyrics","tune"},
{"মঞ্চ ও পরিবেশনা","beat — তালের আঘাত, বিট","The drum gives a strong ___ for the dancers.","beat","The drum gives a strong beat for the dancers.","ঢোল নাচিয়েদের জন্য জোরালো বিট দেয়।","beat তালের প্রতিটা আঘাত; rhythm পুরো ছন্দের ধরনটা।","rhythm","melody","chorus"},
{"মঞ্চ ও পরিবেশনা","chorus — সমবেত কণ্ঠ, গানের ধুয়া","Everyone joined in the ___ at the end.","chorus","Everyone joined in the chorus at the end.","শেষে সবাই সমবেত কণ্ঠে যোগ দিল।","chorus একসঙ্গে গাওয়া অংশ; গানের ফিরে-আসা ধুয়াটাও chorus।","verse","audience","stage"},
{"মঞ্চ ও পরিবেশনা","audience — শ্রোতা, দর্শক","The ___ clapped loudly after the song.","audience","The audience clapped loudly after the song.","গানের পর শ্রোতারা জোরে হাততালি দিল।","audience শোনা/দেখা মানুষের দল; viewer টিভি দেখেন, listener শোনেন।","singer","band","stage"},
{"মঞ্চ ও পরিবেশনা","stage — মঞ্চ","The singer walked onto the ___ and smiled.","stage","The singer walked onto the stage and smiled.","গায়ক মঞ্চে উঠে হাসলেন।","stage মঞ্চ; ধাপ/পর্যায় অর্থেও stage হয় — প্রসঙ্গ দেখো।","concert","audience","album"},
{"মঞ্চ ও পরিবেশনা","perform — পরিবেশন করা, অভিনয়/গান করা","They will ___ two songs at the programme.","perform","They will perform two songs at the programme.","তারা অনুষ্ঠানে দুটো গান পরিবেশন করবে।","perform মঞ্চে পরিবেশন করা; performance পরিবেশনা (বিশেষ্য)।","compose","record","practise"},
{"মঞ্চ ও পরিবেশনা","compose — সুর করা, রচনা করা","He can ___ a tune in one evening.","compose","He can compose a tune in one evening.","সে এক সন্ধ্যায় একটা সুর রচনা করতে পারে।","compose সুর/লেখা রচনা করা; যিনি করেন composer।","perform","record","sing"},
{"মঞ্চ ও পরিবেশনা","record — রেকর্ড করা; রেকর্ড","We will ___ the song on a phone.","record","We will record the song on a phone.","আমরা ফোনে গানটা রেকর্ড করব।","record ক্রিয়া হলে জোর শেষে (ri-KORD), বিশেষ্য হলে জোর প্রথমে (REK-ord)।","perform","compose","album"}
}; }
  // v11.35.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 🎵 ‘Music English’-এ (শব্দভাণ্ডার/টুলস থেকে) গান ও সঙ্গীতের ইংরেজি শব্দ — গান ও শিল্পী (song, singer, musician, band, concert, album, lyrics, melody), বাদ্যযন্ত্র (guitar, piano, violin, drum, flute, tabla, trumpet, harmonium) ও মঞ্চ ও পরিবেশনা (rhythm, beat, chorus, audience, stage, perform, compose, record) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; song গান কিন্তু sing গাওয়া আর singer গায়ক, musician সঙ্গীতশিল্পী — বানানে -cian, band সঙ্গীতদল আবার ফিতাও, concert সঙ্গীতানুষ্ঠান কিন্তু contest প্রতিযোগিতা, album গানের সংকলন, lyrics গানের কথা কিন্তু melody সুর, বাদ্যযন্ত্রের আগে play the guitar/piano, guitar-এ u নীরব, violin-এর চার তার, drum বাজানো beat the drum, flute বাঁশি, tabla তাল ধরে, trumpet ফুঁ দিয়ে বাজে, harmonium হাতে বাতাস টেনে বাজে, rhythm বানানে স্বরবর্ণ নেই, beat তালের আঘাত কিন্তু rhythm পুরো ছন্দ, chorus সমবেত কণ্ঠ/ধুয়া, audience শ্রোতা-দর্শকের দল, stage মঞ্চ আবার ধাপও, perform পরিবেশন করা, compose সুর রচনা করা — composer যিনি করেন, record ক্রিয়া হলে জোর শেষে আর বিশেষ্য হলে জোর প্রথমে; singer, guitar, rhythm বানান/উচ্চারণ অনুশীলনে উদাহরণ হিসেবে আগেই ছিল, শব্দভাণ্ডার কার্ড হিসেবে এখানেই প্রথম; এটা সবচেয়ে দরকারি ২৪টাই, সঙ্গীতের সব শব্দ নয়)\n"+ArtEnglishData.t(0), // v11.36.0: Art English তথ্য chain
"গান ও সঙ্গীতের ইংরেজি তিন দলে শেখো: গান ও শিল্পী (song, singer, musician, band, concert, album, lyrics, melody), বাদ্যযন্ত্র (guitar, piano, violin, drum, flute, tabla, trumpet, harmonium) আর মঞ্চ ও পরিবেশনা (rhythm, beat, chorus, audience, stage, perform, compose, record)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: lyrics গানের কথা, melody সুর, rhythm তাল; বাদ্যযন্ত্রের আগে play the বসে। এটা সবচেয়ে দরকারি ২৪টাই, সঙ্গীতের সব শব্দ নয়।",
"🎉 সবগুলো ঠিক! গান ও সঙ্গীতের শব্দ ইংরেজিতে ঠিকঠাক বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: song গান কিন্তু singer গায়ক, lyrics গানের কথা কিন্তু melody সুর, rhythm তাল কিন্তু beat তালের আঘাত, concert অনুষ্ঠান কিন্তু contest প্রতিযোগিতা, perform পরিবেশন করা কিন্তু compose সুর রচনা করা।",
"গান ও শিল্পী",
"বাদ্যযন্ত্র",
"মঞ্চ ও পরিবেশনা",
"musicEnglishQuizBest",
"musicEnglishQuery",
"musicEnglishFilter",
"song, singer, guitar, rhythm + কুইজ",
"🎵 Music English — গান ও সঙ্গীতের ইংরেজি শেখো",
"Music English শেখো ও কুইজ খেলো",
"🎵 Music English শেখো",
"🎵 Music English শেখো ও কুইজ খেলো",
"🎵 Music English কুইজ — ফল ",
"  🎵 Music English",
"🎵 গানের শব্দ বাছো কুইজ — ৫ প্রশ্ন",
"Music English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: song, guitar, rhythm",
"খোঁজা ও filter ছেড়ে সব Music English কার্ড দেখাও",
"দেখানো Music English কার্ডের তালিকা কপি করো",
"🎵 Music English — ",
"Music English (",
"Music English: ",
"Music English",
"নোটে সেভ হয়েছে 🎵",
"music-english-list",
"music-english",
"english,vocabulary,music,song,instrument,study"
  }[i];}
}
