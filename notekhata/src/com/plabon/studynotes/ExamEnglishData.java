package com.plabon.studynotes;

// v11.16.0: Exam English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
final class ExamEnglishData {
  static String[][] data(){return new String[][]{
{"পরীক্ষার আগে","revise — ঝালাই করা, আবার পড়া","Before the exam, I ____ my lessons again so I do not forget them.","revise","Before the exam, I revise my lessons again so I do not forget them.","পরীক্ষার আগে আমি পাঠগুলো আবার ঝালাই করি যাতে ভুলে না যাই।","revise মানে শেখা জিনিস আবার পড়ে ঝালাই করা; noun হলো revision। নতুন করে শেখা learn, ঝালাই revise।","attend","submit","obtain"},
{"পরীক্ষার আগে","syllabus — পাঠ্যসূচি","The teacher gave us the ____, the list of chapters we must study for the exam.","syllabus","The teacher gave us the syllabus, the list of chapters we must study for the exam.","শিক্ষক আমাদের পাঠ্যসূচি দিলেন — পরীক্ষার জন্য যেসব অধ্যায় পড়তে হবে তার তালিকা।","syllabus নির্দিষ্ট বিষয়ে কী কী পড়তে হবে তার তালিকা; পুরো পাঠ্যক্রম curriculum। বহুবচন syllabuses।","result","admit card","seat plan"},
{"পরীক্ষার আগে","mock test — অনুশীলনী / নমুনা পরীক্ষা","We took a ____ at home to practise before the real exam.","mock test","We took a mock test at home to practise before the real exam.","আসল পরীক্ষার আগে অনুশীলনের জন্য আমরা বাড়িতে একটা নমুনা পরীক্ষা দিলাম।","mock মানে নকল/অনুশীলনী — আসল নয়, প্রস্তুতি যাচাই। বাংলাদেশে model test-ও বলা হয়।","result","grade","answer script"},
{"পরীক্ষার আগে","admit card — প্রবেশপত্র","You cannot enter the exam hall without your ____.","admit card","You cannot enter the exam hall without your admit card.","প্রবেশপত্র ছাড়া তুমি পরীক্ষার হলে ঢুকতে পারবে না।","admit card-এ roll, centre ও পরীক্ষার তথ্য থাকে। admission মানে ভর্তি — দুটো গুলিয়ো না।","syllabus","result","merit list"},
{"পরীক্ষার আগে","exam routine — পরীক্ষার সময়সূচি","According to the ____, Bangla is on Sunday and English is on Tuesday.","exam routine","According to the exam routine, Bangla is on Sunday and English is on Tuesday.","পরীক্ষার সময়সূচি অনুযায়ী রবিবার বাংলা আর মঙ্গলবার ইংরেজি।","এখানে routine মানে কোন দিন কোন পরীক্ষা তার তালিকা; exam schedule বললেও একই বোঝায়।","answer script","admit card","grade"},
{"পরীক্ষার আগে","learn by heart — মুখস্থ করা","She can recite the whole poem; she has learnt it ____.","by heart","She has learnt the poem by heart.","সে কবিতাটা মুখস্থ করেছে।","by heart মানে মুখস্থ — বই না দেখে বলতে পারা। memorize-ও একই অর্থের verb। by hand মানে হাতে তৈরি, সম্পূর্ণ আলাদা।","by hand","by bus","by chance"},
{"পরীক্ষার আগে","previous years' questions — বিগত বছরের প্রশ্ন","Practising ____ helps you understand the question pattern.","previous years' questions","Practising previous years' questions helps you understand the question pattern.","বিগত বছরের প্রশ্ন অনুশীলন করলে প্রশ্নের ধরন বুঝতে সুবিধা হয়।","বোর্ডের পুরনো প্রশ্ন বোঝাতে board questions-ও বলা হয়; past papers ব্রিটিশ ধাঁচের কথা।","admit cards","seat plans","results"},
{"পরীক্ষার আগে","prepare for — প্রস্তুতি নেওয়া","He is working hard to ____ for the HSC exam.","prepare","He is working hard to prepare for the HSC exam.","সে এইচএসসি পরীক্ষার প্রস্তুতির জন্য কঠোর পরিশ্রম করছে।","prepare for something মানে কিছুর জন্য প্রস্তুতি নেওয়া; noun preparation। be prepared for মানে প্রস্তুত থাকা।","pass","fail","obtain"},
{"পরীক্ষার হলে","question paper — প্রশ্নপত্র","Read the whole ____ carefully before you start writing.","question paper","Read the whole question paper carefully before you start writing.","লেখা শুরু করার আগে পুরো প্রশ্নপত্রটা মন দিয়ে পড়ো।","question paper পুরো প্রশ্নের কাগজটা; question শুধু একটা প্রশ্ন।","syllabus","admit card","result"},
{"পরীক্ষার হলে","answer script — উত্তরপত্র, খাতা","Write your roll number on the first page of your ____.","answer script","Write your roll number on the first page of your answer script.","তোমার উত্তরপত্রের প্রথম পৃষ্ঠায় রোল নম্বর লেখো।","বাংলাদেশের বোর্ড পরীক্ষায় লেখার খাতা answer script; MCQ-র বৃত্ত ভরাটের কাগজ OMR sheet, আলাদা জিনিস।","syllabus","admit card","merit list"},
{"পরীক্ষার হলে","invigilator — হল-পরিদর্শক শিক্ষক","The ____ walked around the hall to stop copying.","invigilator","The invigilator walked around the hall to stop copying.","নকল ঠেকাতে হল-পরিদর্শক শিক্ষক হলের ভেতরে ঘুরছিলেন।","invigilator হলে দায়িত্বে থাকেন; examiner প্রশ্ন তৈরি করেন বা খাতা মূল্যায়ন করেন। candidate/examinee মানে পরীক্ষার্থী।","candidate","examinee","result"},
{"পরীক্ষার হলে","seat plan — আসন বিন্যাস","Check the ____ on the notice board to find your room and seat.","seat plan","Check the seat plan on the notice board to find your room and seat.","তোমার রুম ও আসন খুঁজতে নোটিশ বোর্ডে আসন বিন্যাসটা দেখো।","seat plan-এ roll অনুযায়ী কোন রুমে কোন আসন তা দেওয়া থাকে।","syllabus","result","grade"},
{"পরীক্ষার হলে","multiple-choice question (MCQ) — বহুনির্বাচনি প্রশ্ন","A ____ gives four options and you choose the correct one.","multiple-choice question","A multiple-choice question gives four options and you choose the correct one.","বহুনির্বাচনি প্রশ্নে চারটা বিকল্প থাকে, ঠিকটা বেছে নিতে হয়।","MCQ = multiple-choice question। সৃজনশীল প্রশ্ন creative question, সংক্ষিপ্ত প্রশ্ন short question — ধরন আলাদা।","creative question","short question","essay question"},
{"পরীক্ষার হলে","fill in the blanks — শূন্যস্থান পূরণ করো","____ with the correct form of the verb.","Fill in the blanks","Fill in the blanks with the correct form of the verb.","ক্রিয়ার ঠিক রূপ দিয়ে শূন্যস্থান পূরণ করো।","blank মানে শূন্যস্থান। ফর্ম পূরণেও fill in / fill out চলে — fill out the form।","Choose the blanks","Write the blanks","Read the blanks"},
{"পরীক্ষার হলে","time is up — সময় শেষ","Stop writing now; ____.","time is up","Stop writing now; time is up.","এখন লেখা থামাও; সময় শেষ।","time is up মানে নির্ধারিত সময় শেষ হয়ে গেছে; সংক্ষেপে time's up-ও বলা হয়।","time is on","time is early","time is late"},
{"পরীক্ষার হলে","hand in — জমা দেওয়া (খাতা)","Please ____ your answer script before you leave the hall.","hand in","Please hand in your answer script before you leave the hall.","হল ছাড়ার আগে দয়া করে তোমার উত্তরপত্র জমা দাও।","hand in মানে জমা দেওয়া; hand out মানে বিতরণ করা — শিক্ষক প্রশ্নপত্র hand out করেন। submit বললেও জমা দেওয়া বোঝায়।","hand out","pick up","look up"},
{"ফল ও নম্বর","marks — নম্বর","She got 85 ____ in English.","marks","She got 85 marks in English.","সে ইংরেজিতে ৮৫ নম্বর পেয়েছে।","ব্রিটিশ ধাঁচে marks, আমেরিকানে score/grade বেশি চলে। full marks মানে পূর্ণমান।","grades","rolls","seats"},
{"ফল ও নম্বর","pass — পাস করা, উত্তীর্ণ হওয়া","If you study regularly, you will ____ the exam.","pass","If you study regularly, you will pass the exam.","নিয়মিত পড়লে তুমি পরীক্ষায় পাস করবে।","pass an exam মানে পরীক্ষায় উত্তীর্ণ হওয়া; অতীত passed। বিপরীত শব্দ fail।","fail","obtain","revise"},
{"ফল ও নম্বর","fail — ফেল করা, অকৃতকার্য হওয়া","Without preparation, a student may ____ in a subject.","fail","Without preparation, a student may fail in a subject.","প্রস্তুতি ছাড়া একজন ছাত্র কোনো বিষয়ে ফেল করতে পারে।","fail in a subject মানে কোনো বিষয়ে অকৃতকার্য হওয়া; noun failure। বিপরীত শব্দ pass।","pass","obtain","revise"},
{"ফল ও নম্বর","result — ফলাফল","The exam ____ will be published on the board website.","result","The exam result will be published on the board website.","পরীক্ষার ফলাফল বোর্ডের ওয়েবসাইটে প্রকাশিত হবে।","result প্রকাশের ক্ষেত্রে published বা declared দুটোই চলে — results are declared।","syllabus","admit card","seat plan"},
{"ফল ও নম্বর","grade — গ্রেড, মান","An A+ is the highest ____ in our board exams.","grade","An A+ is the highest grade in our board exams.","আমাদের বোর্ড পরীক্ষায় A+ হলো সর্বোচ্চ গ্রেড।","grade অক্ষরে বোঝায় (A+, A, B); marks সংখ্যায় বোঝায় (৮৫)। দুটো আলাদা জিনিস।","mark","roll","seat"},
{"ফল ও নম্বর","GPA — গ্রেড পয়েন্ট গড়","She secured a ____ of 5.00 in the SSC exam.","GPA","She secured a GPA of 5.00 in the SSC exam.","সে এসএসসি পরীক্ষায় ৫.০০ জিপিএ পেয়েছে।","GPA = Grade Point Average — সব বিষয়ের grade point-এর গড়। secure a GPA মানে জিপিএ অর্জন করা।","roll","seat","routine"},
{"ফল ও নম্বর","merit list — মেধাতালিকা","His name was at the top of the ____ because he got the highest marks.","merit list","His name was at the top of the merit list because he got the highest marks.","সর্বোচ্চ নম্বর পাওয়ায় তার নাম মেধাতালিকার শীর্ষে ছিল।","merit মানে মেধা/যোগ্যতা; merit position মানে মেধাক্রম।","seat plan","syllabus","admit card"},
{"ফল ও নম্বর","re-scrutiny — খাতা পুনর্নিরীক্ষণ (বোর্ড চ্যালেঞ্জ)","If you think your marks are wrong, you can apply for ____ of your answer script.","re-scrutiny","If you think your marks are wrong, you can apply for re-scrutiny of your answer script.","নম্বর ভুল মনে হলে তুমি উত্তরপত্র পুনর্নিরীক্ষণের আবেদন করতে পারো।","বাংলাদেশ বোর্ডে একে re-scrutiny বলে; সাধারণ ইংরেজিতে recheck-ও বোঝায়। মূলত যোগ ও বাদ-পড়া অংশ যাচাই হয়, পুরো খাতা নতুন করে মূল্যায়ন নাও হতে পারে — বোর্ডের বিজ্ঞপ্তির নিয়ম দেখে নাও।","admission","attendance","seat plan"}
}; }
  // v11.16.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 📝 ‘Exam English’-এ (শব্দভাণ্ডার/টুলস থেকে) পরীক্ষা নিয়ে ইংরেজিতে কথা বলা — পরীক্ষার আগে (revise, syllabus, mock test, admit card, exam routine, learn by heart, previous years' questions, prepare for), পরীক্ষার হলে (question paper, answer script, invigilator, seat plan, multiple-choice question, fill in the blanks, time is up, hand in) ও ফল ও নম্বর (marks, pass, fail, result, grade, GPA, merit list, re-scrutiny) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে পরিস্থিতি দেখে ঠিক পরীক্ষার শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; revise ঝালাই কিন্তু learn নতুন শেখা, admit card প্রবেশপত্র কিন্তু admission ভর্তি, mock test অনুশীলনী আসল নয়, invigilator হলে থাকেন কিন্তু examiner খাতা দেখেন, hand in জমা দেওয়া কিন্তু hand out বিতরণ করা, marks সংখ্যায় কিন্তু grade অক্ষরে, GPA সব বিষয়ের গড়, re-scrutiny-তে মূলত যোগ ও বাদ-পড়া অংশ যাচাই হয় — বোর্ডের নিয়ম বিজ্ঞপ্তিতে দেখে নাও; এটা সবচেয়ে দরকারি ২৪টাই, পরীক্ষার সব শব্দ নয়)\n"+GeographyEnglishData.t(0), // v11.17.0: Geography English তথ্য chain
"পরীক্ষার ইংরেজি তিন ধাপে শেখো: পরীক্ষার আগে (revise, syllabus, mock test, admit card, prepare for), পরীক্ষার হলে (question paper, answer script, invigilator, seat plan, hand in) আর ফল ও নম্বর (marks, pass, fail, result, grade, GPA, re-scrutiny)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। কুইজে পরিস্থিতি দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: admit card প্রবেশপত্র কিন্তু admission ভর্তি, hand in জমা দেওয়া কিন্তু hand out বিতরণ করা, marks সংখ্যায় কিন্তু grade অক্ষরে। বোর্ডের নিয়ম বদলাতে পারে — আসল কাজে বিজ্ঞপ্তি দেখে নাও। এটা সবচেয়ে দরকারি ২৪টাই।",
"🎉 সবগুলো ঠিক! পরীক্ষা নিয়ে ইংরেজিতে ঠিকঠাক বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: revise ঝালাই, admit card প্রবেশপত্র, answer script খাতা, invigilator হল-পরিদর্শক, hand in জমা দেওয়া কিন্তু hand out বিতরণ করা; marks সংখ্যায়, grade অক্ষরে, GPA গড়।",
"পরীক্ষার আগে",
"পরীক্ষার হলে",
"ফল ও নম্বর",
"examEnglishQuizBest",
"examEnglishQuery",
"examEnglishFilter",
"admit card, answer script, result + কুইজ",
"📝 Exam English — পরীক্ষার ইংরেজি শেখো",
"Exam English শেখো ও কুইজ খেলো",
"📝 Exam English শেখো",
"📝 Exam English শেখো ও কুইজ খেলো",
"📝 Exam English কুইজ — ফল ",
"  📝 Exam English",
"📝 পরীক্ষার শব্দ বাছো কুইজ — ৫ প্রশ্ন",
"Exam English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: admit card, result, pass",
"খোঁজা ও filter ছেড়ে সব Exam English কার্ড দেখাও",
"দেখানো Exam English কার্ডের তালিকা কপি করো",
"📝 Exam English — ",
"Exam English (",
"Exam English: ",
"Exam English",
"নোটে সেভ হয়েছে 📝",
"exam-english-list",
"exam-english",
"english,vocabulary,exam,study"
  }[i];}
}
