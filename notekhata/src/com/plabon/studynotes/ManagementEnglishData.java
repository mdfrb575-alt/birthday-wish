package com.plabon.studynotes;

// v11.32.0: Management English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
// promotion/feedback Marketing English-এ, entrepreneur/supplier Accounting/Business English-এ, goal Sports English-এ আগেই আছে।
final class ManagementEnglishData {
  static String[][] data(){return new String[][]{
{"নেতৃত্ব ও দল","manager — ব্যবস্থাপক, ম্যানেজার","Our ___ checks the shop accounts every evening.","manager","Our manager checks the shop accounts every evening.","আমাদের ম্যানেজার প্রতি সন্ধ্যায় দোকানের হিসাব দেখেন।","manager কাজ ও মানুষ পরিচালনা করেন; owner মালিক — manager মালিক নাও হতে পারেন।","leader","director","employee"},
{"নেতৃত্ব ও দল","leader — নেতা, দলনেতা","A good ___ listens before giving orders.","leader","A good leader listens before giving orders.","ভালো নেতা আদেশ দেওয়ার আগে শোনেন।","leader দলকে পথ দেখান ও অনুপ্রাণিত করেন; manager পদ/দায়িত্বের নাম, leader ভূমিকা — দুটো এক মানুষও হতে পারেন।","manager","staff","director"},
{"নেতৃত্ব ও দল","teamwork — দলগত কাজ","Good ___ helped us finish the fair stall on time.","teamwork","Good teamwork helped us finish the fair stall on time.","ভালো দলগত কাজ আমাদের মেলার স্টল সময়মতো শেষ করতে সাহায্য করল।","teamwork একসঙ্গে মিলে কাজ করা; team দলটা নিজে, teamwork তাদের মিলে কাজ করার ধরন।","training","meeting","authority"},
{"নেতৃত্ব ও দল","delegate — দায়িত্ব ভাগ করে দেওয়া","A busy manager must ___ some tasks to others.","delegate","A busy manager must delegate some tasks to others.","ব্যস্ত ম্যানেজারকে কিছু কাজ অন্যদের ভাগ করে দিতে হয়।","delegate কাজ অন্যের হাতে দেওয়া, কিন্তু শেষ দায়িত্ব সাধারণত manager-এরই থাকে; সব ছেড়ে দেওয়া নয়।","supervise","recruit","motivate"},
{"নেতৃত্ব ও দল","supervise — তত্ত্বাবধান করা","She will ___ the new workers during their first week.","supervise","She will supervise the new workers during their first week.","প্রথম সপ্তাহে তিনি নতুন কর্মীদের তত্ত্বাবধান করবেন।","supervise কাজ ঠিকমতো হচ্ছে কি না দেখা ও পথ দেখানো; নিজে সব কাজ করা নয়।","delegate","coordinate","appraise"},
{"নেতৃত্ব ও দল","motivate — অনুপ্রাণিত করা, উৎসাহ দেওয়া","Praise can ___ students to practise every day.","motivate","Praise can motivate students to practise every day.","প্রশংসা ছাত্রদের প্রতিদিন অনুশীলনে অনুপ্রাণিত করতে পারে।","motivate ভেতরের ইচ্ছা জাগানো; motivate somebody to do something গঠনটা মনে রাখো।","supervise","recruit","delegate"},
{"নেতৃত্ব ও দল","authority — কর্তৃত্ব, সিদ্ধান্তের ক্ষমতা","Only the head teacher has ___ to close the school early.","authority","Only the head teacher has authority to close the school early.","শুধু প্রধান শিক্ষকেরই স্কুল আগে বন্ধ করার কর্তৃত্ব আছে।","authority সিদ্ধান্ত নেওয়ার আনুষ্ঠানিক ক্ষমতা; responsibility সেই সিদ্ধান্তের দায় — ক্ষমতা আর দায় আলাদা।","responsibility","teamwork","priority"},
{"নেতৃত্ব ও দল","responsibility — দায়িত্ব","Locking the library is my ___ tonight.","responsibility","Locking the library is my responsibility tonight.","আজ রাতে লাইব্রেরি তালা দেওয়া আমার দায়িত্ব।","responsibility যে কাজের জন্য তুমি জবাবদিহি করো; authority সিদ্ধান্তের ক্ষমতা — দায়িত্ব থাকলেই ক্ষমতা থাকে না।","authority","agenda","training"},
{"পরিকল্পনা ও কাজ","objective — উদ্দেশ্য, নির্দিষ্ট লক্ষ্য","Our main ___ this term is to improve reading.","objective","Our main objective this term is to improve reading.","এই মেয়াদে আমাদের প্রধান উদ্দেশ্য পড়া উন্নত করা।","objective মাপা যায় এমন নির্দিষ্ট লক্ষ্য; goal সাধারণ লক্ষ্য (Sports English-এ goal খেলার গোলও হয়)।","strategy","agenda","deadline"},
{"পরিকল্পনা ও কাজ","strategy — কৌশল, দীর্ঘমেয়াদি পরিকল্পনা","Their ___ is to sell online before opening more shops.","strategy","Their strategy is to sell online before opening more shops.","তাদের কৌশল আরও দোকান খোলার আগে অনলাইনে বিক্রি করা।","strategy লক্ষ্যে পৌঁছানোর বড় পথ/কৌশল; objective লক্ষ্যটা নিজে — কোথায় যাবে objective, কীভাবে strategy।","objective","priority","meeting"},
{"পরিকল্পনা ও কাজ","priority — অগ্রাধিকার, আগে করার কাজ","Safety is our first ___ on every trip.","priority","Safety is our first priority on every trip.","প্রতিটা ভ্রমণে নিরাপত্তাই আমাদের প্রথম অগ্রাধিকার।","priority যা সবার আগে; top priority সবচেয়ে জরুরি কাজ। সবকিছু priority হলে আসলে কিছুই নয়।","deadline","agenda","strategy"},
{"পরিকল্পনা ও কাজ","deadline — শেষ সময়সীমা","The ___ for the form is Friday noon.","deadline","The deadline for the form is Friday noon.","ফর্মের শেষ সময়সীমা শুক্রবার দুপুর।","deadline যে সময়ের মধ্যে শেষ করতেই হবে; meet a deadline মানে সময়মতো শেষ করা।","priority","objective","agenda"},
{"পরিকল্পনা ও কাজ","agenda — সভার আলোচ্যসূচি","The first item on the ___ is the budget.","agenda","The first item on the agenda is the budget.","আলোচ্যসূচির প্রথম বিষয় বাজেট।","agenda সভায় কী কী আলোচনা হবে তার তালিকা; meeting সভাটা নিজে।","meeting","deadline","project"},
{"পরিকল্পনা ও কাজ","meeting — সভা, বৈঠক","We have a ___ with parents tomorrow morning.","meeting","We have a meeting with parents tomorrow morning.","আগামীকাল সকালে অভিভাবকদের সঙ্গে আমাদের সভা আছে।","meeting মানুষের জড়ো হয়ে আলোচনা; agenda সেই সভার বিষয়-তালিকা। have a meeting বলা হয়।","agenda","training","teamwork"},
{"পরিকল্পনা ও কাজ","project — প্রকল্প, পরিকল্পিত কাজ","Their science ___ won a prize at the fair.","project","Their science project won a prize at the fair.","মেলায় তাদের বিজ্ঞান প্রকল্প পুরস্কার পেল।","project নির্দিষ্ট লক্ষ্যের পরিকল্পিত কাজের সমষ্টি; একটা ছোট task তার অংশ হতে পারে।","strategy","department","agenda"},
{"পরিকল্পনা ও কাজ","coordinate — সমন্বয় করা","One teacher will ___ the sports day events.","coordinate","One teacher will coordinate the sports day events.","একজন শিক্ষক ক্রীড়া দিবসের অনুষ্ঠানগুলোর সমন্বয় করবেন।","coordinate আলাদা আলাদা অংশ/মানুষকে মিলিয়ে চলানো; supervise দেখভাল করা — সমন্বয় মানে মেলানো।","supervise","delegate","recruit"},
{"মানুষ ও কর্মক্ষমতা","employee — কর্মচারী","Every ___ gets a weekly day off.","employee","Every employee gets a weekly day off.","প্রত্যেক কর্মচারী সাপ্তাহিক ছুটি পান।","employee যিনি চাকরি করেন; employer যিনি চাকরি দেন — শেষে -ee পাওয়া মানুষ, -er দেওয়া মানুষ।","employer","manager","director"},
{"মানুষ ও কর্মক্ষমতা","staff — কর্মীবৃন্দ, সব কর্মচারী","The hospital ___ work in three shifts.","staff","The hospital staff work in three shifts.","হাসপাতালের কর্মীরা তিন শিফটে কাজ করেন।","staff সব কর্মচারী একসঙ্গে, সাধারণত সমষ্টিগত; একজন হলে a member of staff বলা হয়, a staff নয়।","employee","teamwork","department"},
{"মানুষ ও কর্মক্ষমতা","recruit — নিয়োগ করা, নতুন লোক নেওয়া","The school will ___ two science teachers this year.","recruit","The school will recruit two science teachers this year.","স্কুল এ বছর দুজন বিজ্ঞান শিক্ষক নিয়োগ করবে।","recruit নতুন কর্মী খুঁজে নেওয়া; training নেওয়ার পর শেখানো — আগে recruit, পরে training।","train","motivate","delegate"},
{"মানুষ ও কর্মক্ষমতা","training — প্রশিক্ষণ","New nurses receive ___ before working alone.","training","New nurses receive training before working alone.","নতুন নার্সরা একা কাজের আগে প্রশিক্ষণ পান।","training কাজ শেখানোর প্রক্রিয়া; education সাধারণ শিক্ষা, training নির্দিষ্ট কাজের অনুশীলন।","meeting","appraisal","recruitment"},
{"মানুষ ও কর্মক্ষমতা","performance — কর্মক্ষমতা, কাজের মান","Her ___ improved after regular feedback.","performance","Her performance improved after regular feedback.","নিয়মিত মতামতের পর তার কর্মক্ষমতা উন্নত হলো।","performance কাজ কতটা ভালো হলো; মঞ্চের অনুষ্ঠান অর্থেও performance হয় — প্রসঙ্গ দেখো।","appraisal","training","authority"},
{"মানুষ ও কর্মক্ষমতা","appraisal — কর্মমূল্যায়ন","His yearly ___ praised his careful record keeping.","appraisal","His yearly appraisal praised his careful record keeping.","তার বার্ষিক কর্মমূল্যায়নে যত্নশীল নথি রাখার প্রশংসা হলো।","appraisal নির্দিষ্ট সময় পর কাজের আনুষ্ঠানিক মূল্যায়ন; performance কাজটা নিজে, appraisal তার বিচার।","performance","agenda","recruitment"},
{"মানুষ ও কর্মক্ষমতা","department — বিভাগ","She works in the accounts ___ of the college.","department","She works in the accounts department of the college.","তিনি কলেজের হিসাব বিভাগে কাজ করেন।","department প্রতিষ্ঠানের একটা অংশ/বিভাগ; পুরো প্রতিষ্ঠান নয়।","project","staff","meeting"},
{"মানুষ ও কর্মক্ষমতা","director — পরিচালক","The ___ approved the new library building.","director","The director approved the new library building.","পরিচালক নতুন লাইব্রেরি ভবন অনুমোদন করলেন।","director শীর্ষ পর্যায়ের পরিচালক; manager দৈনন্দিন কাজ চালান — director সাধারণত manager-এর ওপরে। সিনেমার পরিচালকও director।","manager","employee","leader"}
}; }
  // v11.32.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 🧭 ‘Management English’-এ (শব্দভাণ্ডার/টুলস থেকে) ব্যবস্থাপনা ও নেতৃত্বের ইংরেজি শব্দ — নেতৃত্ব ও দল (manager, leader, teamwork, delegate, supervise, motivate, authority, responsibility), পরিকল্পনা ও কাজ (objective, strategy, priority, deadline, agenda, meeting, project, coordinate) ও মানুষ ও কর্মক্ষমতা (employee, staff, recruit, training, performance, appraisal, department, director) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; manager পদ/দায়িত্ব কিন্তু leader পথ দেখানো ভূমিকা, owner মালিক কিন্তু manager মালিক নাও হতে পারেন, team দল কিন্তু teamwork মিলে কাজ করা, delegate কাজ ভাগ করা কিন্তু শেষ দায়িত্ব manager-এর, supervise দেখভাল কিন্তু coordinate অংশগুলো মেলানো, motivate somebody to do something, authority সিদ্ধান্তের ক্ষমতা কিন্তু responsibility জবাবদিহির দায়, objective মাপা যায় এমন লক্ষ্য কিন্তু strategy সেখানে পৌঁছানোর পথ, priority সবার আগে করার কাজ, deadline শেষ সময়সীমা — meet a deadline, agenda সভার বিষয়-তালিকা কিন্তু meeting সভাটা নিজে, project পরিকল্পিত কাজের সমষ্টি, employee চাকরি পাওয়া মানুষ কিন্তু employer চাকরি দেওয়া মানুষ, staff সব কর্মচারী একসঙ্গে — একজন হলে a member of staff, recruit আগে নিয়োগ কিন্তু training পরে শেখানো, performance কাজের মান কিন্তু appraisal তার আনুষ্ঠানিক মূল্যায়ন, department প্রতিষ্ঠানের এক অংশ, director শীর্ষ পরিচালক কিন্তু manager দৈনন্দিন কাজ চালান; promotion ‘Marketing English’-এ (বিক্রির অফার অর্থে), entrepreneur, supplier ‘Accounting / Business English’-এ, feedback ‘Marketing English’-এ এবং goal ‘Sports English’-এ (খেলার গোল) আগেই আছে বলে এখানে আবার রাখা হয়নি; এটা সবচেয়ে দরকারি ২৪টাই, ব্যবস্থাপনার সব শব্দ নয়)\\\\n"+MediaNewsEnglishData.t(0), // v11.33.0: Media / News English তথ্য chain
"ব্যবস্থাপনা ও নেতৃত্বের ইংরেজি তিন দলে শেখো: নেতৃত্ব ও দল (manager, leader, teamwork, delegate, supervise, motivate, authority, responsibility), পরিকল্পনা ও কাজ (objective, strategy, priority, deadline, agenda, meeting, project, coordinate) আর মানুষ ও কর্মক্ষমতা (employee, staff, recruit, training, performance, appraisal, department, director)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। promotion Marketing English-এ, entrepreneur, supplier Accounting / Business English-এ আর feedback Marketing English-এ আছে — এটা মানুষ ও কাজ চালানোর ইংরেজি। কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: authority ক্ষমতা, responsibility দায়। এটা সবচেয়ে দরকারি ২৪টাই।",
"🎉 সবগুলো ঠিক! ব্যবস্থাপনা ও নেতৃত্বের শব্দ ইংরেজিতে ঠিকঠাক বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: manager পদ কিন্তু leader ভূমিকা, delegate কাজ ভাগ করা কিন্তু দায়িত্ব manager-এর, authority ক্ষমতা কিন্তু responsibility দায়, objective লক্ষ্য কিন্তু strategy পথ, agenda বিষয়-তালিকা কিন্তু meeting সভা, employee চাকরি পাওয়া কিন্তু employer চাকরি দেওয়া, performance কাজের মান কিন্তু appraisal তার মূল্যায়ন।",
"নেতৃত্ব ও দল",
"পরিকল্পনা ও কাজ",
"মানুষ ও কর্মক্ষমতা",
"managementEnglishQuizBest",
"managementEnglishQuery",
"managementEnglishFilter",
"manager, leader, deadline, meeting + কুইজ",
"🧭 Management English — ব্যবস্থাপনা ও নেতৃত্বের ইংরেজি শেখো",
"Management English শেখো ও কুইজ খেলো",
"🧭 Management English শেখো",
"🧭 Management English শেখো ও কুইজ খেলো",
"🧭 Management English কুইজ — ফল ",
"  🧭 Management English",
"🧭 ব্যবস্থাপনার শব্দ বাছো কুইজ — ৫ প্রশ্ন",
"Management English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: manager, deadline, employee",
"খোঁজা ও filter ছেড়ে সব Management English কার্ড দেখাও",
"দেখানো Management English কার্ডের তালিকা কপি করো",
"🧭 Management English — ",
"Management English (",
"Management English: ",
"Management English",
"নোটে সেভ হয়েছে 🧭",
"management-english-list",
"management-english",
"english,vocabulary,management,leadership,teamwork,business,study"
  }[i];}
}
