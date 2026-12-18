package com.plabon.studynotes;

// v11.13.0: Classroom English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
final class ClassroomEnglishData {
  static String[][] data(){return new String[][]{
{"শিক্ষকের নির্দেশ","Open your book — বই খোলো","____ your book to page ten.","Open","Open your book to page ten.","দশ পৃষ্ঠা বের করে বই খোলো।","পৃষ্ঠা বলতে to page ten; বই বন্ধ করা close your book।","Close","Read","Write"},
{"শিক্ষকের নির্দেশ","Listen carefully — মন দিয়ে শোনো","Please ____ carefully to the lesson.","Listen","Please listen carefully to the lesson.","দয়া করে পাঠটা মন দিয়ে শোনো।","মন দিয়ে শুনতে listen to; কানে এমনি আসা hear — hear to হয় না।","Hear","Speak","Look"},
{"শিক্ষকের নির্দেশ","Raise your hand — হাত তোলো","____ your hand if you know the answer.","Raise","Raise your hand if you know the answer.","উত্তর জানলে হাত তোলো।","অন্য কিছু তোলা raise; নিজে ওঠা rise — rise your hand হয় না।","Rise","Grow","Stand"},
{"শিক্ষকের নির্দেশ","Repeat after me — আমার পরে বলো","____ after me: 'Good morning.'","Repeat","Repeat after me: 'Good morning.'","আমার পরে বলো: 'Good morning.'","repeat after me মানে শুনে হুবহু আবার বলা; উত্তর দেওয়া answer।","Answer","Ask","Read"},
{"শিক্ষকের নির্দেশ","Pay attention — মনোযোগ দাও","Please ____ attention to the board.","Pay","Please pay attention to the board.","দয়া করে বোর্ডের দিকে মনোযোগ দাও।","মনোযোগ দিতে pay attention to — make/do attention হয় না।","Make","Do","Take"},
{"শিক্ষকের নির্দেশ","Work in pairs — জোড়ায় কাজ করো","Work in ____ and discuss the question.","pairs","Work in pairs and discuss the question.","জোড়ায় জোড়ায় কাজ করে প্রশ্নটা আলোচনা করো।","জোড়ায় কাজ work in pairs; in pair বা in partners হয় না।","pair","partners","double"},
{"শিক্ষকের নির্দেশ","Hand in your homework — বাড়ির কাজ জমা দাও","Hand in your ____ before Friday.","homework","Hand in your homework before Friday.","শুক্রবারের আগে বাড়ির কাজ জমা দাও।","homework এক শব্দ, বহুবচন হয় না — homeworks নয়; ঘরের কাজ housework আলাদা।","homeworks","housework","home work"},
{"শিক্ষকের নির্দেশ","Underline — নিচে দাগ দাও","____ each verb with a straight line under it.","Underline","Underline each verb with a straight line under it.","প্রতিটি verb-এর নিচে সোজা দাগ দাও।","নিচে দাগ underline, গোল দাগ circle, কাটা cross out, টিক দেওয়া tick।","Circle","Cross","Tick"},
{"ছাত্রের কথা","Excuse me — মাফ করবেন","____ me, may I ask a question?","Excuse","Excuse me, may I ask a question?","মাফ করবেন, আমি কি একটা প্রশ্ন করতে পারি?","কথা শুরু করতে বা পথ চাইতে Excuse me; দুঃখিত বলতে Sorry।","Sorry","Please","Thank"},
{"ছাত্রের কথা","I don't understand — আমি বুঝিনি","Sorry, I don't ____ this sum.","understand","Sorry, I don't understand this sum.","দুঃখিত, আমি এই অঙ্কটা বুঝিনি।","না বুঝলে I don't understand; আবার বোঝাতে বলো Could you explain it again?","listen","hear","look"},
{"ছাত্রের কথা","Could you repeat that? — আবার বলবেন?","Could you ____ that, please? I missed it.","repeat","Could you repeat that, please? I missed it.","দয়া করে আবার বলবেন? আমি শুনতে পাইনি।","আবার বলতে repeat; speak/talk-এর পরে সরাসরি that বসে না এভাবে।","speak","talk","tell"},
{"ছাত্রের কথা","How do you spell...? — বানান কী?","How do you ____ 'necessary'?","spell","How do you spell 'necessary'?","'necessary' শব্দটার বানান কী?","বানান জানতে How do you spell...? উচ্চারণ জানতে How do you pronounce...?","say","read","speak"},
{"ছাত্রের কথা","I have a question — আমার একটা প্রশ্ন আছে","I ____ a question about this chapter.","have","I have a question about this chapter.","এই অধ্যায় নিয়ে আমার একটা প্রশ্ন আছে।","প্রশ্ন থাকা have a question; প্রশ্ন করা ask a question — make a question নয়।","am","do","make"},
{"ছাত্রের কথা","May I leave early? — আগে যেতে পারি?","May I ____ early today? I have a doctor's appointment.","leave","May I leave early today? I have a doctor's appointment.","আজ কি আমি আগে যেতে পারি? আমার ডাক্তারের কাছে যাওয়ার আছে।","আগে চলে যাওয়া leave early; আগে আসা come/arrive early।","come","arrive","return"},
{"ছাত্রের কথা","I was absent — আমি অনুপস্থিত ছিলাম","I was ____ yesterday because I was ill.","absent","I was absent yesterday because I was ill.","অসুস্থ থাকায় গতকাল আমি অনুপস্থিত ছিলাম।","অনুপস্থিত absent, উপস্থিত present; হাজিরা নেওয়া take attendance।","present","ready","early"},
{"ছাত্রের কথা","I've finished — আমার শেষ হয়েছে","I have ____ my work, miss.","finished","I have finished my work, miss.","ম্যাডাম, আমার কাজ শেষ হয়েছে।","have-এর পরে finished (past participle) — have finish হয় না।","finish","finishing","finishes"},
{"জিনিস ও কাজ","notebook — খাতা","Write the answers in your ____.","notebook","Write the answers in your notebook.","তোমার খাতায় উত্তরগুলো লেখো।","notebook এক শব্দ — note book বা note-book নয়; পাঠ্যবই textbook।","note book","note-book","notesbook"},
{"জিনিস ও কাজ","whiteboard — সাদা বোর্ড","At the front of the class, the teacher wrote the formula on the ____ with a marker.","whiteboard","At the front of the class, the teacher wrote the formula on the whiteboard with a marker.","ক্লাসের সামনে শিক্ষক মার্কার দিয়ে সাদা বোর্ডে সূত্রটা লিখলেন।","মার্কারে whiteboard, চকে blackboard — দুটো গুলিয়ো না।","blackboard","desk","wall"},
{"জিনিস ও কাজ","timetable — রুটিন/সময়সূচি","Check the ____ to see when maths class is.","timetable","Check the timetable to see when maths class is.","গণিত ক্লাস কখন তা দেখতে রুটিনটা দেখো।","timetable এক শব্দ; times table মানে নামতা — আলাদা জিনিস।","time table","times table","timetables"},
{"জিনিস ও কাজ","assignment — দেওয়া কাজ","Submit the ____ by Monday.","assignment","Submit the assignment by Monday.","সোমবারের মধ্যে দেওয়া কাজটা জমা দাও।","assignment নামপদ; assign ক্রিয়া — submit the assign হয় না।","assign","assigned","assigning"},
{"জিনিস ও কাজ","attendance — হাজিরা","The teacher takes ____ at the start of class.","attendance","The teacher takes attendance at the start of class.","ক্লাসের শুরুতে শিক্ষক হাজিরা নেন।","হাজিরা নেওয়া take attendance; উপস্থিত present, অনুপস্থিত absent।","attend","present","absent"},
{"জিনিস ও কাজ","borrow — ধার নেওয়া","You can ____ two books from the library.","borrow","You can borrow two books from the library.","তুমি লাইব্রেরি থেকে দুটো বই ধার নিতে পারো।","নিজে ধার নেওয়া borrow, অন্যকে ধার দেওয়া lend — দিকটা উল্টো।","lend","bring","buy"},
{"জিনিস ও কাজ","test — পরীক্ষা (ছোট)","We have a maths ____ tomorrow, so revise tonight.","test","We have a maths test tomorrow, so revise tonight.","আগামীকাল আমাদের গণিত পরীক্ষা, তাই আজ রাতে ঝালাই করো।","a-এর পরে একবচন test — a maths tests হয় না; বড় পরীক্ষা exam।","tests","testing","tested"},
{"জিনিস ও কাজ","full marks — পুরো নম্বর","She got full ____ in the quiz.","marks","She got full marks in the quiz.","সে কুইজে পুরো নম্বর পেয়েছে।","পুরো নম্বর full marks — markes বানান হয় না; নম্বর দেওয়া mark ক্রিয়া।","markes","marking","marked"}
}; }
  // v11.13.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 🏫 ‘Classroom English’-এ (শব্দভাণ্ডার/টুলস থেকে) ক্লাসরুমে রোজকার ইংরেজি — শিক্ষকের নির্দেশ (Open your book, Listen carefully, Raise your hand, Repeat after me, Pay attention, Work in pairs, Hand in your homework, Underline), ছাত্রের কথা (Excuse me, I don't understand, Could you repeat that?, How do you spell...?, I have a question, May I leave early?, I was absent, I've finished) ও জিনিস ও কাজ (notebook, whiteboard, timetable, assignment, attendance, borrow, test, full marks) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে পরিস্থিতি দেখে ঠিক শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; listen to মন দিয়ে শোনা কিন্তু hear কানে আসা, raise অন্য কিছু তোলা কিন্তু rise নিজে ওঠা, pay attention কিন্তু make attention নয়, homework এক শব্দ ও বহুবচন হয় না, Excuse me কথা শুরুতে কিন্তু Sorry দুঃখে, have a question প্রশ্ন থাকা কিন্তু ask a question প্রশ্ন করা, absent অনুপস্থিত কিন্তু present উপস্থিত, মার্কারে whiteboard কিন্তু চকে blackboard, timetable রুটিন কিন্তু times table নামতা, borrow ধার নেওয়া কিন্তু lend ধার দেওয়া — এটা সবচেয়ে দরকারি ২৪টাই, ক্লাসরুমের সব কথা নয়)\n"+DailyRoutineData.t(0), // v11.14.0: Daily Routine তথ্য chain
"ক্লাসরুমের ইংরেজি তিন ভাগে শেখো: শিক্ষক যা বলেন (Open your book, Listen carefully, Raise your hand, Pay attention), তুমি যা বলবে (Excuse me, I don't understand, Could you repeat that?, I have a question) আর জিনিস ও কাজের নাম (notebook, whiteboard, timetable, attendance)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। কুইজে পরিস্থিতি দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: listen to কিন্তু hear, raise your hand কিন্তু rise নয়, pay attention, homework-এর বহুবচন হয় না, মার্কারে whiteboard কিন্তু চকে blackboard, borrow নেওয়া কিন্তু lend দেওয়া। এটা সবচেয়ে দরকারি ২৪টাই — ক্লাসরুমের সব কথা এখানে নেই।",
"🎉 সবগুলো ঠিক! ক্লাসরুমের ইংরেজি ঠিকঠাক বাছতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: listen to মন দিয়ে শোনা, raise your hand হাত তোলা, pay attention মনোযোগ; Excuse me কথা শুরুতে, I don't understand না বুঝলে; মার্কারে whiteboard, borrow ধার নেওয়া কিন্তু lend ধার দেওয়া।",
"শিক্ষকের নির্দেশ",
"ছাত্রের কথা",
"জিনিস ও কাজ",
"classroomEnglishQuizBest",
"classroomEnglishQuery",
"classroomEnglishFilter",
"Open your book, Excuse me, notebook + কুইজ",
"🏫 Classroom English — ক্লাসরুমের ইংরেজি শেখো",
"Classroom English শেখো ও কুইজ খেলো",
"🏫 Classroom English শেখো",
"🏫 Classroom English শেখো ও কুইজ খেলো",
"🏫 Classroom English কুইজ — ফল ",
"  🏫 Classroom English",
"🏫 পরিস্থিতি দেখে শব্দ বাছো কুইজ — ৫ প্রশ্ন",
"Classroom English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: homework, Excuse me, borrow",
"খোঁজা ও filter ছেড়ে সব Classroom English কার্ড দেখাও",
"দেখানো Classroom English কার্ডের তালিকা কপি করো",
"🏫 Classroom English — ",
"Classroom English (",
"Classroom English: ",
"Classroom English",
"নোটে সেভ হয়েছে 🏫",
"classroom-english-list",
"classroom-english",
"english,vocabulary,classroom,school"
  }[i];}
}
