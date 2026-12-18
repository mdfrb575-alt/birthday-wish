package com.plabon.studynotes;

// v11.26.0: ICT Advanced English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
// Technology & Computer English (v10.99.0)-এর ২৪ শব্দ (laptop…backup) এখানে আবার নেই; এটা তার পরের ধাপ।
final class IctAdvancedData {
  static String[][] data(){return new String[][]{
{"সিস্টেম ও যন্ত্রাংশ গভীরে","processor — প্রসেসর (CPU)","The ___ carries out instructions and calculations in a computer.","processor","The processor carries out instructions and calculations in a computer.","প্রসেসর কম্পিউটারে নির্দেশ পালন ও হিসাব করে।","processor/CPU কম্পিউটারের হিসাবের মস্তিষ্ক; memory তথ্য ধরে রাখে, processor তা নিয়ে কাজ করে।","memory","storage","router"},
{"সিস্টেম ও যন্ত্রাংশ গভীরে","memory — মেমরি (RAM)","More ___ helps a computer run many programs at once.","memory","More memory helps a computer run many programs at once.","বেশি মেমরি থাকলে কম্পিউটার একসঙ্গে অনেক প্রোগ্রাম চালাতে পারে।","memory/RAM চলমান কাজের অস্থায়ী জায়গা — বন্ধ করলে মুছে যায়; স্থায়ী জায়গা storage।","storage","bandwidth","compiler"},
{"সিস্টেম ও যন্ত্রাংশ গভীরে","storage — স্টোরেজ, সংরক্ষণের জায়গা","Photos and videos fill up the phone's ___ quickly.","storage","Photos and videos fill up the phone's storage quickly.","ছবি ও ভিডিও ফোনের স্টোরেজ দ্রুত ভরে ফেলে।","storage স্থায়ী জায়গা (GB-তে মাপা); memory/RAM শুধু চলমান কাজের জন্য।","memory","processor","network"},
{"সিস্টেম ও যন্ত্রাংশ গভীরে","operating system — অপারেটিং সিস্টেম","Android is the ___ that runs this phone.","operating system","Android is the operating system that runs this phone.","Android হলো এই ফোন চালানো অপারেটিং সিস্টেম।","operating system হার্ডওয়্যার ও অ্যাপের মাঝের মূল সফটওয়্যার; Android ও Windows এর উদাহরণ।","database","algorithm","network"},
{"সিস্টেম ও যন্ত্রাংশ গভীরে","input — ইনপুট, দেওয়া তথ্য/নির্দেশ","A keyboard sends ___ to the computer when you type.","input","A keyboard sends input to the computer when you type.","টাইপ করলে কিবোর্ড কম্পিউটারে ইনপুট পাঠায়।","input ভেতরে দেওয়া তথ্য/নির্দেশ; বের হওয়া ফল output।","output","storage","malware"},
{"সিস্টেম ও যন্ত্রাংশ গভীরে","output — আউটপুট, ফলাফল","The screen shows the ___ of your calculation.","output","The screen shows the output of your calculation.","পর্দায় তোমার হিসাবের ফলাফল দেখাচ্ছে।","output প্রক্রিয়ার পর বের হওয়া ফল; দেওয়া তথ্য input।","input","encryption","loop"},
{"সিস্টেম ও যন্ত্রাংশ গভীরে","binary — বাইনারি, দ্বিমিক (0 ও 1)","Computers store numbers in ___ using only 0 and 1.","binary","Computers store numbers in binary using only 0 and 1.","কম্পিউটার শুধু 0 ও 1 ব্যবহার করে বাইনারিতে সংখ্যা রাখে।","binary ভিত্তি 2-এর সংখ্যা পদ্ধতি; দশমিক decimal ভিত্তি 10 — রূপান্তর ICT টুলে অনুশীলন করা যায়।","wireless","database","phishing"},
{"সিস্টেম ও যন্ত্রাংশ গভীরে","logic gate — লজিক গেট","An AND ___ gives 1 only when both inputs are 1.","logic gate","An AND logic gate gives 1 only when both inputs are 1.","AND লজিক গেট দুটো ইনপুটই 1 হলেই 1 দেয়।","logic gate AND/OR/NOT দিয়ে সিদ্ধান্তের বর্তনী; এর truth table ICT টুলে আছে।","router","compiler","server"},
{"নেটওয়ার্ক ও ডেটা","network — নেটওয়ার্ক, সংযুক্ত ব্যবস্থা","All computers in the lab are connected in one ___.","network","All computers in the lab are connected in one network.","ল্যাবের সব কম্পিউটার এক নেটওয়ার্কে যুক্ত।","network পরস্পর যুক্ত ডিভাইসের ব্যবস্থা; internet সারা বিশ্বের সবচেয়ে বড় network।","database","algorithm","storage"},
{"নেটওয়ার্ক ও ডেটা","server — সার্ভার","The college website is stored on a ___ that sends pages to visitors.","server","The college website is stored on a server that sends pages to visitors.","কলেজের ওয়েবসাইট একটা সার্ভারে রাখা, যা দর্শনার্থীদের পাতা পাঠায়।","server সেবা/তথ্য দেয়, তোমার ফোন/ব্রাউজার তা নেয় (client); serve মানে সেবা দেওয়া।","router","processor","loop"},
{"নেটওয়ার্ক ও ডেটা","database — ডেটাবেস, তথ্যভান্ডার","The library keeps every book record in a ___.","database","The library keeps every book record in a database.","গ্রন্থাগার প্রতিটা বইয়ের রেকর্ড ডেটাবেসে রাখে।","database সাজানো তথ্যের ভান্ডার, যেখানে খোঁজা ও বদলানো সহজ; শুধু টেবিলে হিসাব spreadsheet।","network","malware","bandwidth"},
{"নেটওয়ার্ক ও ডেটা","cloud storage — ক্লাউড স্টোরেজ","With ___, your notes stay online and open on any device.","cloud storage","With cloud storage, your notes stay online and open on any device.","ক্লাউড স্টোরেজে নোট অনলাইনে থাকে ও যেকোনো ডিভাইসে খোলে।","cloud storage মানে ইন্টারনেটে দূরের server-এ রাখা; আসল মেঘ নয়, আর অফলাইনে পেতে আগেই নামিয়ে রাখতে হতে পারে।","memory","encryption","input"},
{"নেটওয়ার্ক ও ডেটা","bandwidth — ব্যান্ডউইথ, তথ্য বহনের ক্ষমতা","Low ___ makes video calls freeze and break up.","bandwidth","Low bandwidth makes video calls freeze and break up.","কম ব্যান্ডউইথে ভিডিও কল আটকে আটকে যায়।","bandwidth একসঙ্গে কতটা data যেতে পারে তার ক্ষমতা; কম হলে ভিডিও/ডাউনলোড ধীর হয়।","storage","compiler","output"},
{"নেটওয়ার্ক ও ডেটা","router — রাউটার","The ___ shares our home internet with phones and laptops.","router","The router shares our home internet with phones and laptops.","রাউটার বাসার ইন্টারনেট ফোন ও ল্যাপটপে ভাগ করে দেয়।","router ডিভাইসগুলোর মধ্যে data-র পথ বেছে ভাগ করে; লাইন আনার কাজটা সাধারণত modem-এর।","server","database","processor"},
{"নেটওয়ার্ক ও ডেটা","wireless — তারহীন, ওয়্যারলেস","A ___ mouse works without a cable.","wireless","A wireless mouse works without a cable.","তারহীন মাউস কেবল ছাড়াই কাজ করে।","wireless মানে তার ছাড়া (Wi-Fi, Bluetooth); তারসহ হলে wired।","wired","offline","binary"},
{"নেটওয়ার্ক ও ডেটা","encryption — এনক্রিপশন, গোপন সংকেতে বদলানো","___ turns a message into secret code so others cannot read it.","Encryption","Encryption turns a message into secret code so others cannot read it.","এনক্রিপশন বার্তাকে গোপন সংকেতে বদলে দেয় যাতে অন্যরা পড়তে না পারে।","encryption তথ্যকে key ছাড়া পড়া যায় না এমন রূপ দেয়; শুধু password দেওয়ার সঙ্গে এক নয়।","Phishing","Malware","Debugging"},
{"প্রোগ্রামিং ও নিরাপত্তা","algorithm — অ্যালগরিদম, ধাপে ধাপে পদ্ধতি","An ___ is a step-by-step method to solve a problem.","algorithm","An algorithm is a step-by-step method to solve a problem.","অ্যালগরিদম সমস্যা সমাধানের ধাপে ধাপে পদ্ধতি।","algorithm আগে ভাবা পদ্ধতি, programming তা code-এ লেখা — দুটো এক নয়।","database","router","bandwidth"},
{"প্রোগ্রামিং ও নিরাপত্তা","programming — প্রোগ্রামিং","___ means writing instructions that a computer can follow.","Programming","Programming means writing instructions that a computer can follow.","প্রোগ্রামিং মানে কম্পিউটার বুঝতে পারে এমন নির্দেশ লেখা।","programming নির্দেশ লেখার কাজ; লেখা নির্দেশের সেট program।","Phishing","Encryption","Storage"},
{"প্রোগ্রামিং ও নিরাপত্তা","debugging — ডিবাগিং, ভুল খুঁজে ঠিক করা","___ is finding and fixing errors in a program.","Debugging","Debugging is finding and fixing errors in a program.","ডিবাগিং মানে প্রোগ্রামের ভুল খুঁজে ঠিক করা।","প্রোগ্রামের ভুলকে bug বলে, তা ঠিক করা debugging।","Compiler","Loop","Malware"},
{"প্রোগ্রামিং ও নিরাপত্তা","compiler — কম্পাইলার","A ___ translates the whole program into machine code before it runs.","compiler","A compiler translates the whole program into machine code before it runs.","কম্পাইলার চালানোর আগে পুরো প্রোগ্রামকে মেশিন কোডে অনুবাদ করে।","compiler সাধারণত পুরোটা আগে অনুবাদ করে; interpreter সাধারণত ধাপে ধাপে চালায় — এটা সাধারণ পরিচিতি, সব ভাষায় হুবহু এক নয়।","server","network","function"},
{"প্রোগ্রামিং ও নিরাপত্তা","loop — লুপ, পুনরাবৃত্তি","A ___ repeats the same steps until a condition is met.","loop","A loop repeats the same steps until a condition is met.","লুপ শর্ত পূরণ না হওয়া পর্যন্ত একই ধাপ বারবার করে।","loop পুনরাবৃত্তি; থামার শর্ত না থাকলে infinite loop হয়ে আটকে যায়।","function","input","router"},
{"প্রোগ্রামিং ও নিরাপত্তা","function — ফাংশন (প্রোগ্রামিংয়ে)","A ___ is a reusable block of code that does one job.","function","A function is a reusable block of code that does one job.","ফাংশন একটা কাজের জন্য বারবার ব্যবহারযোগ্য কোডের অংশ।","programming-এর function ডাকলে কাজ করে ও ফল দিতে পারে; গণিতের function আলাদা প্রসঙ্গ।","loop","algorithm","database"},
{"প্রোগ্রামিং ও নিরাপত্তা","malware — ম্যালওয়্যার, ক্ষতিকর সফটওয়্যার","___ can steal data or damage files on your phone.","Malware","Malware can steal data or damage files on your phone.","ম্যালওয়্যার ফোনের তথ্য চুরি বা ফাইল নষ্ট করতে পারে।","malware সব ক্ষতিকর সফটওয়্যারের সাধারণ নাম; virus তার এক ধরন মাত্র।","Encryption","Compiler","Bandwidth"},
{"প্রোগ্রামিং ও নিরাপত্তা","phishing — ফিশিং, প্রতারণামূলক বার্তা/লিংক","___ messages pretend to be from a bank to steal your password.","Phishing","Phishing messages pretend to be from a bank to steal your password.","ফিশিং বার্তা ব্যাংকের ভান করে পাসওয়ার্ড চুরি করতে চায়।","phishing-এ ভুয়া লিংক/বার্তায় ঠকানো হয়; ব্যাংক কখনো password বা OTP চায় না — লিংক যাচাই করো।","Debugging","Programming","Wireless"}
}; }
  // v11.26.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 🖥️ ‘ICT Advanced English’-এ (শব্দভাণ্ডার/টুলস থেকে) HSC ICT-র গভীরের ইংরেজি শব্দ — সিস্টেম ও যন্ত্রাংশ গভীরে (processor, memory, storage, operating system, input, output, binary, logic gate), নেটওয়ার্ক ও ডেটা (network, server, database, cloud storage, bandwidth, router, wireless, encryption) ও প্রোগ্রামিং ও নিরাপত্তা (algorithm, programming, debugging, compiler, loop, function, malware, phishing) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক ICT শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; processor হিসাব করে কিন্তু memory/RAM চলমান কাজের অস্থায়ী জায়গা আর storage স্থায়ী জায়গা, input দেওয়া তথ্য কিন্তু output ফল, binary শুধু 0/1 আর logic gate AND/OR/NOT-এর সিদ্ধান্ত, network যুক্ত ডিভাইসের ব্যবস্থা কিন্তু server সেবা দেয় আর router পথ বেছে ভাগ করে, database সাজানো তথ্যভান্ডার কিন্তু cloud storage দূরের server-এ রাখা, bandwidth তথ্য বহনের ক্ষমতা কিন্তু wireless তারহীন সংযোগ, encryption গোপন সংকেত কিন্তু phishing ভুয়া বার্তায় ঠকানো আর malware ক্ষতিকর সফটওয়্যার, algorithm ধাপে ধাপে পদ্ধতি কিন্তু programming তা code-এ লেখা, debugging ভুল ঠিক করা কিন্তু compiler পুরো প্রোগ্রাম অনুবাদ করা, loop পুনরাবৃত্তি কিন্তু function এক কাজের পুনর্ব্যবহারযোগ্য অংশ; laptop, keyboard, software, download, password, backup-এর মতো মূল শব্দ ‘Technology & Computer English’-এ আগেই আছে বলে এখানে আবার রাখা হয়নি, আর binary/logic gate-এর হিসাব ICT টুলে অনুশীলন করা যায়; এটা সবচেয়ে দরকারি ২৪টাই, ICT-র সব শব্দ নয়)\n"+CivicsEnglishData.t(0), // v11.27.0: Civics English তথ্য chain
"ICT-র গভীরের ইংরেজি তিন দলে শেখো: সিস্টেম ও যন্ত্রাংশ গভীরে (processor, memory, storage, operating system, input, output, binary, logic gate), নেটওয়ার্ক ও ডেটা (network, server, database, cloud storage, bandwidth, router, wireless, encryption) আর প্রোগ্রামিং ও নিরাপত্তা (algorithm, programming, debugging, compiler, loop, function, malware, phishing)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। মূল শব্দ (laptop, keyboard, download, password) Technology & Computer English-এ আছে — এটা তার পরের ধাপ। কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: memory অস্থায়ী, storage স্থায়ী; algorithm পদ্ধতি, programming code লেখা। এটা সবচেয়ে দরকারি ২৪টাই।",
"🎉 সবগুলো ঠিক! ICT-র গভীরের শব্দ ইংরেজিতে ঠিকঠাক বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: processor হিসাব করে কিন্তু memory অস্থায়ী আর storage স্থায়ী, input দেওয়া তথ্য কিন্তু output ফল, server সেবা দেয় কিন্তু router পথ বেছে ভাগ করে, algorithm পদ্ধতি কিন্তু programming code লেখা, encryption গোপন সংকেত কিন্তু phishing ঠকানো।",
"সিস্টেম ও যন্ত্রাংশ গভীরে",
"নেটওয়ার্ক ও ডেটা",
"প্রোগ্রামিং ও নিরাপত্তা",
"ictAdvancedQuizBest",
"ictAdvancedQuery",
"ictAdvancedFilter",
"processor, database, algorithm + কুইজ",
"🖥️ ICT Advanced English — ICT-র গভীরের ইংরেজি শেখো",
"ICT Advanced English শেখো ও কুইজ খেলো",
"🖥️ ICT Advanced English শেখো",
"🖥️ ICT Advanced English শেখো ও কুইজ খেলো",
"🖥️ ICT Advanced English কুইজ — ফল ",
"  🖥️ ICT Advanced English",
"🖥️ ICT শব্দ বাছো কুইজ — ৫ প্রশ্ন",
"ICT Advanced English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: processor, database, algorithm",
"খোঁজা ও filter ছেড়ে সব ICT Advanced English কার্ড দেখাও",
"দেখানো ICT Advanced English কার্ডের তালিকা কপি করো",
"🖥️ ICT Advanced English — ",
"ICT Advanced English (",
"ICT Advanced English: ",
"ICT Advanced English",
"নোটে সেভ হয়েছে 🖥️",
"ict-advanced-english-list",
"ict-advanced-english",
"english,vocabulary,ict,computer,programming,study"
  }[i];}
}
