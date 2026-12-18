package com.plabon.studynotes;

// v11.21.0: Biology English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
final class BiologyEnglishData {
  static String[][] data(){return new String[][]{
{"কোষ ও জীবের গঠন","cell — কোষ","The ____ is the smallest unit of life.","cell","The cell is the smallest unit of life.","কোষ হলো জীবনের সবচেয়ে ছোট একক।","cell মানে মোবাইলের সেল/ব্যাটারির কোষও — প্রসঙ্গ দেখো; জীববিজ্ঞানে জীবদেহের গঠন ও কাজের একক।","tissue","organ","nucleus"},
{"কোষ ও জীবের গঠন","nucleus — নিউক্লিয়াস, কোষকেন্দ্র","The ____ controls the activities of the cell and contains DNA.","nucleus","The nucleus controls the activities of the cell and contains DNA.","নিউক্লিয়াস কোষের কাজ নিয়ন্ত্রণ করে এবং এতে DNA থাকে।","বহুবচন nuclei; পরমাণুর কেন্দ্রকও nucleus — প্রসঙ্গ দেখো।","cytoplasm","cell membrane","chloroplast"},
{"কোষ ও জীবের গঠন","cytoplasm — সাইটোপ্লাজম","Most chemical reactions in the cell take place in the jelly-like ____.","cytoplasm","Most chemical reactions in the cell take place in the jelly-like cytoplasm.","কোষের বেশিরভাগ রাসায়নিক বিক্রিয়া জেলির মতো সাইটোপ্লাজমে ঘটে।","cyto কোষ, plasm গঠিত বস্তু; নিউক্লিয়াসের বাইরের জীবন্ত অংশটাই cytoplasm।","nucleus","cell membrane","mitochondria"},
{"কোষ ও জীবের গঠন","cell membrane — কোষঝিল্লি","The ____ controls what enters and leaves the cell.","cell membrane","The cell membrane controls what enters and leaves the cell.","কোষঝিল্লি নিয়ন্ত্রণ করে কী কোষে ঢুকবে আর কী বের হবে।","membrane মানে পাতলা পর্দা; উদ্ভিদকোষে এর বাইরে শক্ত cell wall-ও থাকে, প্রাণীকোষে থাকে না।","cytoplasm","tissue","organ"},
{"কোষ ও জীবের গঠন","mitochondria — মাইটোকন্ড্রিয়া, শক্তিঘর","Energy is released from food in the ____, the powerhouse of the cell.","mitochondria","Energy is released from food in the mitochondria, the powerhouse of the cell.","খাদ্য থেকে শক্তি নির্গত হয় মাইটোকন্ড্রিয়ায়, যা কোষের শক্তিঘর।","একবচন mitochondrion, বহুবচন mitochondria; শ্বসনের বেশিরভাগ ধাপ এখানেই হয়।","chloroplast","nucleus","cytoplasm"},
{"কোষ ও জীবের গঠন","chloroplast — ক্লোরোপ্লাস্ট, সবুজকণা","Photosynthesis takes place in the ____ of a plant cell.","chloroplast","Photosynthesis takes place in the chloroplast of a plant cell.","উদ্ভিদকোষের ক্লোরোপ্লাস্টে সালোকসংশ্লেষণ ঘটে।","chloro সবুজ; chloroplast শুধু সবুজ উদ্ভিদকোষে থাকে, প্রাণীকোষে নয়।","mitochondria","cytoplasm","cell membrane"},
{"কোষ ও জীবের গঠন","tissue — টিস্যু, কলা","A group of similar cells working together forms a ____.","tissue","A group of similar cells working together forms a tissue.","একই ধরনের কোষ একসঙ্গে কাজ করলে টিস্যু তৈরি হয়।","tissue মানে কাগজের টিস্যুও — প্রসঙ্গ দেখো; ক্রম: cell → tissue → organ।","organ","cell","nucleus"},
{"কোষ ও জীবের গঠন","organ — অঙ্গ","The heart is an ____ made of different tissues.","organ","The heart is an organ made of different tissues.","হৃৎপিণ্ড বিভিন্ন টিস্যু দিয়ে তৈরি একটি অঙ্গ।","organ মানে বাদ্যযন্ত্র অর্গানও — প্রসঙ্গ দেখো; কয়েকটি organ মিলে organ system।","tissue","cell","cytoplasm"},
{"গাছ ও সালোকসংশ্লেষণ","photosynthesis — সালোকসংশ্লেষণ","Green plants make their own food by ____ using sunlight, water and carbon dioxide.","photosynthesis","Green plants make their own food by photosynthesis using sunlight, water and carbon dioxide.","সবুজ গাছ সূর্যের আলো, পানি ও কার্বন ডাই-অক্সাইড ব্যবহার করে সালোকসংশ্লেষণে নিজের খাদ্য তৈরি করে।","photo আলো, synthesis তৈরি; সমীকরণে কাঁচামাল CO₂ ও পানি, উৎপাদ গ্লুকোজ ও অক্সিজেন।","respiration","germination","chlorophyll"},
{"গাছ ও সালোকসংশ্লেষণ","chlorophyll — ক্লোরোফিল, সবুজ রঞ্জক","Leaves are green because they contain ____.","chlorophyll","Leaves are green because they contain chlorophyll.","পাতা সবুজ কারণ এতে ক্লোরোফিল থাকে।","chlorophyll সবুজ রঞ্জক পদার্থ, আর chloroplast সেই অংশ যেখানে এটি থাকে — দুটো গুলিয়ো না।","chloroplast","photosynthesis","seed"},
{"গাছ ও সালোকসংশ্লেষণ","leaf — পাতা","A broad, flat ____ catches sunlight for photosynthesis.","leaf","A broad, flat leaf catches sunlight for photosynthesis.","চওড়া, চ্যাপ্টা পাতা সালোকসংশ্লেষণের জন্য সূর্যের আলো ধরে।","বহুবচন leaves (f বদলে ves); পাতার ছোট ছিদ্র stomata দিয়ে গ্যাস চলাচল করে।","root","stem","flower"},
{"গাছ ও সালোকসংশ্লেষণ","root — মূল, শিকড়","The ____ absorbs water and mineral salts from the soil.","root","The root absorbs water and mineral salts from the soil.","মূল মাটি থেকে পানি ও খনিজ লবণ শোষণ করে।","root মানে শব্দের মূল/গণিতের বর্গমূলও — প্রসঙ্গ দেখো; মূলের অগ্রভাগে root hair থাকে।","stem","leaf","seed"},
{"গাছ ও সালোকসংশ্লেষণ","stem — কাণ্ড","The ____ supports the plant and carries water from the roots to the leaves.","stem","The stem supports the plant and carries water from the roots to the leaves.","কাণ্ড গাছকে ধরে রাখে এবং মূল থেকে পাতায় পানি পৌঁছে দেয়।","stem গাছের প্রধান অক্ষ; ডালপালা branch, কাণ্ড নয়।","root","flower","leaf"},
{"গাছ ও সালোকসংশ্লেষণ","flower — ফুল","The ____ is the reproductive part of a plant.","flower","The flower is the reproductive part of a plant.","ফুল হলো উদ্ভিদের প্রজনন অংশ।","flower ফুল, flour ময়দা — উচ্চারণ কাছাকাছি, বানান দেখো; পরাগায়ণ pollination ফুলেই ঘটে।","seed","leaf","stem"},
{"গাছ ও সালোকসংশ্লেষণ","seed — বীজ","A new plant grows from a ____ when conditions are suitable.","seed","A new plant grows from a seed when conditions are suitable.","উপযুক্ত পরিবেশ পেলে বীজ থেকে নতুন গাছ জন্মে।","seed-এর ভেতরে ভ্রূণ (embryo) ও খাদ্য মজুত থাকে; ফল fruit বীজকে ঘিরে থাকে।","flower","root","germination"},
{"গাছ ও সালোকসংশ্লেষণ","germination — অঙ্কুরোদ্‌গম","During ____, the seed absorbs water and the young root comes out first.","germination","During germination, the seed absorbs water and the young root comes out first.","অঙ্কুরোদ্‌গমের সময় বীজ পানি শোষণ করে এবং প্রথমে কচি মূল বের হয়।","germinate ক্রিয়া অঙ্কুরিত হওয়া; পানি, অক্সিজেন ও উপযুক্ত তাপমাত্রা লাগে, আলো সব বীজে লাগে না।","photosynthesis","respiration","seed"},
{"জীবনপ্রক্রিয়া ও বংশগতি","respiration — শ্বসন","In ____, cells break down glucose to release energy.","respiration","In respiration, cells break down glucose to release energy.","শ্বসনে কোষ গ্লুকোজ ভেঙে শক্তি নির্গত করে।","respiration শুধু শ্বাস নেওয়া (breathing) নয় — কোষের ভেতরে শক্তি নির্গমনের বিক্রিয়া; সালোকসংশ্লেষণের প্রায় উল্টো।","photosynthesis","digestion","germination"},
{"জীবনপ্রক্রিয়া ও বংশগতি","digestion — পরিপাক, হজম","The process of ____ breaks large food molecules into small, soluble ones.","digestion","The process of digestion breaks large food molecules into small, soluble ones.","পরিপাক বড় খাদ্য অণুকে ছোট, দ্রবণীয় অণুতে ভাঙে।","digest ক্রিয়া হজম করা; মুখ থেকে ক্ষুদ্রান্ত্র পর্যন্ত ধাপে ধাপে হয়, শোষণ absorption আলাদা ধাপ।","respiration","circulation","reproduction"},
{"জীবনপ্রক্রিয়া ও বংশগতি","heart — হৃৎপিণ্ড","The ____ pumps blood around the body.","heart","The heart pumps blood around the body.","হৃৎপিণ্ড সারা শরীরে রক্ত পাম্প করে।","heart মানে মন/কেন্দ্রও — প্রসঙ্গ দেখো; মানুষের হৃৎপিণ্ডে চারটি প্রকোষ্ঠ (chamber) থাকে।","lungs","blood","organ"},
{"জীবনপ্রক্রিয়া ও বংশগতি","lungs — ফুসফুস","We breathe in oxygen through our ____.","lungs","We breathe in oxygen through our lungs.","আমরা ফুসফুস দিয়ে অক্সিজেন শ্বাসে নিই।","একটি lung, দুটো lungs; বায়ুথলি alveoli-তে গ্যাস বিনিময় হয়।","heart","blood","digestion"},
{"জীবনপ্রক্রিয়া ও বংশগতি","blood — রক্ত","____, the red liquid in our body, carries oxygen, food and waste materials around the body.","blood","blood, the red liquid in our body, carries oxygen, food and waste materials around the body.","রক্ত সারা শরীরে অক্সিজেন, খাদ্য ও বর্জ্য বহন করে।","blood-এ লোহিত কণিকা (red blood cells) অক্সিজেন বহন করে; বহুবচন সাধারণত হয় না।","heart","lungs","tissue"},
{"জীবনপ্রক্রিয়া ও বংশগতি","reproduction — প্রজনন, বংশবৃদ্ধি","____ is the process by which living things produce offspring.","reproduction","Reproduction is the process by which living things produce offspring.","প্রজনন হলো সেই প্রক্রিয়া যার মাধ্যমে জীব সন্তান উৎপাদন করে।","offspring মানে সন্তানসন্ততি; যৌন sexual ও অযৌন asexual — দুই ধরনের প্রজনন আছে।","heredity","evolution","germination"},
{"জীবনপ্রক্রিয়া ও বংশগতি","heredity — বংশগতি","____ is the passing of characteristics from parents to offspring.","heredity","Heredity is the passing of characteristics from parents to offspring.","বংশগতি হলো পিতামাতা থেকে সন্তানে বৈশিষ্ট্য সঞ্চারণ।","characteristic মানে বৈশিষ্ট্য; জিন (gene) দিয়ে বৈশিষ্ট্য যায়, DNA-তে জিন থাকে।","reproduction","evolution","digestion"},
{"জীবনপ্রক্রিয়া ও বংশগতি","evolution — বিবর্তন","____ is the gradual change in living things over many generations.","evolution","Evolution is the gradual change in living things over many generations.","বিবর্তন হলো বহু প্রজন্ম ধরে জীবের ক্রমিক পরিবর্তন।","generation মানে প্রজন্ম; বিবর্তন এক জীবের জীবনকালে নয়, জনগোষ্ঠীতে প্রজন্ম ধরে ঘটে।","heredity","reproduction","respiration"}
}; }
  // v11.21.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 🧬 ‘Biology English’-এ (শব্দভাণ্ডার/টুলস থেকে) জীববিজ্ঞানের ইংরেজি শব্দ — কোষ ও জীবের গঠন (cell, nucleus, cytoplasm, cell membrane, mitochondria, chloroplast, tissue, organ), গাছ ও সালোকসংশ্লেষণ (photosynthesis, chlorophyll, leaf, root, stem, flower, seed, germination) ও জীবনপ্রক্রিয়া ও বংশগতি (respiration, digestion, heart, lungs, blood, reproduction, heredity, evolution) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক জীববিজ্ঞানের শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; cell কোষ কিন্তু tissue একই ধরনের কোষের দল আর organ বিভিন্ন tissue দিয়ে তৈরি, nucleus কোষ নিয়ন্ত্রণ করে কিন্তু cytoplasm-এ বেশিরভাগ বিক্রিয়া হয়, mitochondria শক্তি নির্গত করে কিন্তু chloroplast-এ সালোকসংশ্লেষণ হয়, chlorophyll সবুজ রঞ্জক কিন্তু chloroplast তার থাকার অংশ, leaf-এর বহুবচন leaves, root পানি শোষণ করে কিন্তু stem তা পাতায় পৌঁছে দেয়, flower ফুল কিন্তু flour ময়দা, photosynthesis খাদ্য তৈরি করে কিন্তু respiration গ্লুকোজ ভেঙে শক্তি দেয় আর breathing শুধু শ্বাস নেওয়া, digestion খাদ্য ভাঙে কিন্তু absorption শোষণ, heredity বৈশিষ্ট্য সঞ্চারণ কিন্তু evolution প্রজন্ম ধরে ক্রমিক পরিবর্তন; এটা সবচেয়ে দরকারি ২৪টাই, জীববিজ্ঞানের সব শব্দ নয় — বিজ্ঞানের তথ্য ও ধ্রুবক আলাদা পর্দায় আছে)\n"+PhysicsEnglishData.t(0), // v11.22.0: Physics English তথ্য chain
"জীববিজ্ঞানের ইংরেজি তিন দলে শেখো: কোষ ও জীবের গঠন (cell, nucleus, cytoplasm, cell membrane, mitochondria, chloroplast, tissue, organ), গাছ ও সালোকসংশ্লেষণ (photosynthesis, chlorophyll, leaf, root, stem, flower, seed, germination) আর জীবনপ্রক্রিয়া ও বংশগতি (respiration, digestion, heart, lungs, blood, reproduction, heredity, evolution)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: chlorophyll রঞ্জক, chloroplast তার অংশ; photosynthesis খাদ্য তৈরি, respiration শক্তি নির্গমন। এটা সবচেয়ে দরকারি ২৪টাই — বিজ্ঞানের তথ্য আলাদা পর্দায় আছে।",
"🎉 সবগুলো ঠিক! জীববিজ্ঞানের শব্দ ইংরেজিতে ঠিকঠাক বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: cell কোষ, tissue টিস্যু, organ অঙ্গ, photosynthesis সালোকসংশ্লেষণ কিন্তু respiration শ্বসন, chlorophyll রঞ্জক কিন্তু chloroplast সবুজকণা, heredity বংশগতি কিন্তু evolution বিবর্তন।",
"কোষ ও জীবের গঠন",
"গাছ ও সালোকসংশ্লেষণ",
"জীবনপ্রক্রিয়া ও বংশগতি",
"biologyEnglishQuizBest",
"biologyEnglishQuery",
"biologyEnglishFilter",
"cell, photosynthesis, heart + কুইজ",
"🧬 Biology English — জীববিজ্ঞানের ইংরেজি শেখো",
"Biology English শেখো ও কুইজ খেলো",
"🧬 Biology English শেখো",
"🧬 Biology English শেখো ও কুইজ খেলো",
"🧬 Biology English কুইজ — ফল ",
"  🧬 Biology English",
"🧬 জীববিজ্ঞানের শব্দ বাছো কুইজ — ৫ প্রশ্ন",
"Biology English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: cell, photosynthesis, heart",
"খোঁজা ও filter ছেড়ে সব Biology English কার্ড দেখাও",
"দেখানো Biology English কার্ডের তালিকা কপি করো",
"🧬 Biology English — ",
"Biology English (",
"Biology English: ",
"Biology English",
"নোটে সেভ হয়েছে 🧬",
"biology-english-list",
"biology-english",
"english,vocabulary,biology,science,study"
  }[i];}
}
