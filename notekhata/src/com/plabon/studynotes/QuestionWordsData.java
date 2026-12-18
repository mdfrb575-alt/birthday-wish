package com.plabon.studynotes;

// v11.12.0: Question Words English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
final class QuestionWordsData {
  static String[][] data(){return new String[][]{
{"ব্যক্তি ও জিনিস","What — কী","____ is your name? — My name is Plabon.","What","What is your name?","তোমার নাম কী?","জিনিস, নাম, কাজ জানতে What। ব্যক্তি হলে Who: Who is he?","Who","Where","When"},
{"ব্যক্তি ও জিনিস","Who — কে","____ is that man near the gate? — He is our teacher.","Who","Who is that man near the gate?","গেটের কাছে ওই লোকটা কে?","ব্যক্তি চিনতে Who। মালিকানা জানতে Whose: Whose bag is this?","What","Whose","Which"},
{"ব্যক্তি ও জিনিস","Whose — কার","____ notebook is this? — It is mine.","Whose","Whose notebook is this?","এই খাতাটা কার?","Whose-এর পরে সাধারণত noun বসে (whose notebook)। who's মানে who is — দুটো গুলিয়ো না।","Who","Who's","Which"},
{"ব্যক্তি ও জিনিস","Which — কোনটা (বেছে নিতে)","____ colour do you like, blue or green? — Blue.","Which","Which colour do you like, blue or green?","নীল না সবুজ, কোন রঙটা তোমার পছন্দ?","সীমিত বিকল্প থেকে বাছতে Which; খোলা প্রশ্নে What: What is your favourite colour?","What","Who","Whose"},
{"ব্যক্তি ও জিনিস","What kind of — কী ধরনের","____ kind of books do you read? — Story books.","What","What kind of books do you read?","তুমি কী ধরনের বই পড়ো?","ধরন জানতে What kind of + noun। উত্তরে ধরনের নাম আসে, সংখ্যা নয়।","Which","How many","Who"},
{"ব্যক্তি ও জিনিস","Who teaches — কে পড়ান","____ teaches you English? — Ms Rahman teaches us.","Who","Who teaches you English?","তোমাদের ইংরেজি কে পড়ান?","Who নিজেই subject হলে পরে সরাসরি verb: Who teaches...? এখানে do/does লাগে না।","Whom","What","Whose"},
{"ব্যক্তি ও জিনিস","What happened — কী হলো","____ happened yesterday? — The match was cancelled.","What","What happened yesterday?","গতকাল কী হয়েছিল?","ঘটনা জানতে What happened? অতীতের ঘটনায় happened-ই থাকে, did happen নয় সাধারণত।","When","Why","Who"},
{"ব্যক্তি ও জিনিস","Which one — কোনটা (একটা)","____ one is yours, the red pen or the black pen? — The red one.","Which","Which one is yours, the red pen or the black pen?","লাল কলম না কালো কলম, কোনটা তোমার?","দুটো/কয়েকটার মধ্যে একটা বাছতে Which one। উত্তরেও one বলা যায়: the red one।","What","Whose","Who"},
{"জায়গা, সময় ও কারণ","Where — কোথায়","____ do you live? — I live in Netrokona.","Where","Where do you live?","তুমি কোথায় থাকো?","জায়গা জানতে Where। কোথা থেকে এলে Where are you from?","When","Why","How"},
{"জায়গা, সময় ও কারণ","When — কখন","____ does the class start? — At ten o'clock.","When","When does the class start?","ক্লাস কখন শুরু হয়?","সময় জানতে When। নির্দিষ্ট ঘড়ির সময়ে at: at ten o'clock।","Where","Why","What"},
{"জায়গা, সময় ও কারণ","Why — কেন","____ are you late today? — Because the bus was slow.","Why","Why are you late today?","আজ তুমি দেরি করলে কেন?","কারণ জানতে Why, উত্তরে Because...। কারণ ছাড়া শুধু ঘটনা বললে because লাগে না।","When","How","Where"},
{"জায়গা, সময় ও কারণ","How — কীভাবে/কেমন","____ do you go to school? — By bus.","How","How do you go to school?","তুমি কীভাবে স্কুলে যাও?","উপায় জানতে How, উত্তরে by bus / on foot। হেঁটে গেলে by foot নয়, on foot।","Where","When","Why"},
{"জায়গা, সময় ও কারণ","Where are you from — কোথা থেকে","____ are you from? — I am from Bangladesh.","Where","Where are you from?","তুমি কোথা থেকে এসেছ / কোন দেশের?","from শেষে বসে: Where are you from? উত্তর I am from + জায়গা।","When","What","How"},
{"জায়গা, সময় ও কারণ","When is your birthday — জন্মদিন কবে","____ is your birthday? — On 5 May.","When","When is your birthday?","তোমার জন্মদিন কবে?","তারিখের আগে on: on 5 May। মাসের আগে in: in May।","Where","Why","Which"},
{"জায়গা, সময় ও কারণ","Why not — কেন নয়/চলো করি","____ do you not practise daily? — I forget sometimes.","Why","Why do you not practise daily?","তুমি প্রতিদিন অনুশীলন করো না কেন?","Why not + verb দিয়ে প্রস্তাবও হয়: Why not practise today? মানে চলো আজ অনুশীলন করি।","How","When","What"},
{"জায়গা, সময় ও কারণ","How is — কেমন আছে/কেমন","____ is your mother today? — She is well.","How","How is your mother today?","আজ তোমার মা কেমন আছেন?","অবস্থা জানতে How is...? উত্তরে She is well/fine। জায়গা হলে Where is...?","Where","Who","When"},
{"পরিমাণ ও অবস্থা","How many — কয়টা (গোনা যায়)","____ many students are in your class? — Forty.","How","How many students are in your class?","তোমার ক্লাসে কয়জন ছাত্রছাত্রী আছে?","গোনা যায় এমন বহুবচনে How many + plural noun। উত্তর শুধু সংখ্যাও হতে পারে।","What","Which","Who"},
{"পরিমাণ ও অবস্থা","How much — কতটুকু (গোনা যায় না)","____ much water do you drink daily? — Two litres.","How","How much water do you drink daily?","তুমি প্রতিদিন কতটুকু পানি পান করো?","গোনা যায় না এমন জিনিসে How much + noun। দাম জানতেও How much is it?","What","Which","When"},
{"পরিমাণ ও অবস্থা","How old — বয়স কত","____ old are you? — I am eighteen.","How","How old are you?","তোমার বয়স কত?","বয়সে How old + be verb। উত্তরে I am eighteen (years old বলা ঐচ্ছিক)।","What","When","Who"},
{"পরিমাণ ও অবস্থা","How tall — কত লম্বা/উঁচু","____ tall is the building? — About thirty metres.","How","How tall is the building?","ভবনটা কত উঁচু?","মানুষ/ভবনের উচ্চতায় How tall। লম্বা দূরত্ব বা জিনিসের দৈর্ঘ্যে How long।","What","Where","When"},
{"পরিমাণ ও অবস্থা","How long — কতক্ষণ/কত লম্বা","____ long does the journey take? — Three hours.","How","How long does the journey take?","যাত্রাটায় কতক্ষণ লাগে?","সময়ের দৈর্ঘ্যে How long। শুরুর মুহূর্ত জানতে When, মোট সময় জানতে How long।","When","What","Where"},
{"পরিমাণ ও অবস্থা","How often — কত ঘন ঘন","____ often do you play cricket? — Every Friday.","How","How often do you play cricket?","তুমি কত ঘন ঘন ক্রিকেট খেলো?","অভ্যাসের ঘনত্বে How often। উত্তরে every Friday, twice a week, never ইত্যাদি।","When","Why","What"},
{"পরিমাণ ও অবস্থা","How far — কত দূর","____ far is the station from here? — Two kilometres.","How","How far is the station from here?","এখান থেকে স্টেশন কত দূর?","দূরত্বে How far। সময় কত লাগবে জানতে How long does it take?","Where","When","What"},
{"পরিমাণ ও অবস্থা","How fast — কত দ্রুত","____ fast can this bus go? — About eighty kilometres per hour.","How","How fast can this bus go?","এই বাসটা কত দ্রুত যেতে পারে?","গতিতে How fast। উত্তরে per hour দিয়ে গতি বলা হয়: 80 km per hour।","What","Where","When"}
}; }
  // v11.12.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 🙋 ‘Question Words English’-এ (শব্দভাণ্ডার/টুলস থেকে) প্রশ্নের শুরুতে কোন শব্দ বসবে তা উত্তর দেখে চেনা — ব্যক্তি ও জিনিস (What, Who, Whose, Which, What kind of, Who teaches, What happened, Which one), জায়গা, সময় ও কারণ (Where, When, Why, How, Where are you from, When is your birthday, Why not, How is) ও পরিমাণ ও অবস্থা (How many, How much, How old, How tall, How long, How often, How far, How fast) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো প্রশ্ন শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রশ্নের সঙ্গে উত্তরটা দেওয়া থাকে, উত্তর দেখে ঠিক প্রশ্ন-শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থান ও উত্তরসহ বাক্যটা শোনা যায়, ঠিক শব্দটা ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; জিনিসে What কিন্তু ব্যক্তিতে Who, মালিকানায় Whose কিন্তু who's মানে who is, সীমিত বিকল্পে Which কিন্তু খোলা প্রশ্নে What, গোনা যায় এমন বহুবচনে How many কিন্তু গোনা যায় না এমন জিনিসে How much, শুরুর সময়ে When কিন্তু মোট সময়ে How long, দূরত্বে How far কিন্তু গতিতে How fast, হেঁটে on foot কিন্তু বাসে by bus — এটা সবচেয়ে দরকারি ২৪টাই, সব প্রশ্নের ধরন নয়)\n"+ClassroomEnglishData.t(0), // v11.13.0: Classroom English তথ্য chain
"প্রশ্ন-শব্দ বাছার সহজ উপায়: আগে উত্তরটা দেখো — নাম/জিনিস হলে What, ব্যক্তি হলে Who, মালিকানা হলে Whose, বিকল্প থেকে বাছাই হলে Which, জায়গা হলে Where, সময় হলে When, কারণ হলে Why, উপায় বা অবস্থা হলে How। পরিমাণে How-এর সঙ্গে জোড়া বদলায়: গোনা যায় এমন বহুবচনে How many, গোনা যায় না এমন জিনিসে How much, বয়সে How old, উচ্চতায় How tall, মোট সময়ে How long, অভ্যাসে How often, দূরত্বে How far, গতিতে How fast। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। কুইজে প্রশ্নের সঙ্গে উত্তরটা দেওয়া থাকে — উত্তর দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থান ও উত্তরসহ শোনা যায়, ঠিক শব্দটা ফাঁস হয় না। মনে রাখো: Whose notebook কিন্তু Who's coming, on foot কিন্তু by bus, তারিখে on 5 May কিন্তু মাসে in May। এটা সবচেয়ে দরকারি ২৪টাই — সব প্রশ্নের ধরন এখানে নেই।",
"🎉 সবগুলো ঠিক! উত্তর দেখে ঠিক প্রশ্ন-শব্দ বাছতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: জিনিসে What, ব্যক্তিতে Who, মালিকানায় Whose, বিকল্পে Which, জায়গায় Where, সময়ে When, কারণে Why; How many গোনা যায় এমন বহুবচনে, How much গোনা যায় না এমন জিনিসে; How long মোট সময়, How far দূরত্ব।",
"ব্যক্তি ও জিনিস",
"জায়গা, সময় ও কারণ",
"পরিমাণ ও অবস্থা",
"questionWordsQuizBest",
"questionWordsQuery",
"questionWordsFilter",
"What, Who, Where, How many + কুইজ",
"🙋 Question Words English — What, Who, Where শেখো",
"Question Words English শেখো ও কুইজ খেলো",
"🙋 Question Words শেখো",
"🙋 Question Words English শেখো ও কুইজ খেলো",
"🙋 Question Words কুইজ — ফল ",
"  🙋 Question Words",
"🙋 উত্তর দেখে প্রশ্ন-শব্দ বাছো কুইজ — ৫ প্রশ্ন",
"Question Words কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: What, Who, How many, Why",
"খোঁজা ও filter ছেড়ে সব Question Words কার্ড দেখাও",
"দেখানো Question Words কার্ডের তালিকা কপি করো",
"🙋 Question Words English — ",
"Question Words English (",
"Question Words: ",
"Question Words English",
"নোটে সেভ হয়েছে 🙋",
"question-words-list",
"question-words",
"english,vocabulary,question,wh"
  }[i];}
}
