package com.plabon.studynotes;

// v11.19.0: Maths English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
final class MathsEnglishData {
  static String[][] data(){return new String[][]{
{"সংখ্যা ও ভগ্নাংশ","fraction — ভগ্নাংশ","In the ____ 3/4, the whole is divided into four equal parts.","fraction","In the fraction 3/4, the whole is divided into four equal parts.","ভগ্নাংশ ৩/৪-এ পুরো জিনিসটাকে চারটি সমান ভাগে ভাগ করা হয়েছে।","fraction মানে পুরো জিনিসের সমান ভাগের অংশ; 3/4 পড়া হয় three-fourths বা three quarters।","decimal","ratio","percentage"},
{"সংখ্যা ও ভগ্নাংশ","numerator — লব","In 3/4, the ____ is 3.","numerator","In 3/4, the numerator is 3.","৩/৪-এ লব হলো ৩।","ভগ্নাংশের উপরের সংখ্যা numerator (লব), নিচেরটা denominator (হর)।","denominator","quotient","coefficient"},
{"সংখ্যা ও ভগ্নাংশ","denominator — হর","In 3/4, the ____ is 4.","denominator","In 3/4, the denominator is 4.","৩/৪-এ হর হলো ৪।","denominator বলে পুরোটাকে কয় ভাগ করা হয়েছে; numerator বলে কয় ভাগ নেওয়া হয়েছে।","numerator","exponent","radius"},
{"সংখ্যা ও ভগ্নাংশ","decimal — দশমিক","Write 0.75 as a ____ number.","decimal","Write 0.75 as a decimal number.","০.৭৫-কে দশমিক সংখ্যা হিসেবে লেখো।","decimal point-এর পরের অঙ্ক দশাংশ/শতাংশ বোঝায়; 0.75 পড়া হয় zero point seven five।","fraction","integer","variable"},
{"সংখ্যা ও ভগ্নাংশ","percentage — শতকরা হার","What ____ of 200 is 50?","percentage","What percentage of 200 is 50?","২০০-এর কত শতাংশ হলো ৫০?","percentage মানে প্রতি ১০০-তে কত; চিহ্ন %। 50 out of 200 is 25 percent।","ratio","average","difference"},
{"সংখ্যা ও ভগ্নাংশ","ratio — অনুপাত","The ____ of boys to girls in the class is 3:2.","ratio","The ratio of boys to girls in the class is 3:2.","ক্লাসে ছেলে ও মেয়ের অনুপাত ৩:২।","ratio দুটি পরিমাণের তুলনা; পড়া হয় three to two। ক্রম বদলালে অনুপাতও বদলে যায়।","percentage","product","angle"},
{"সংখ্যা ও ভগ্নাংশ","even number — জোড় সংখ্যা","12 is an ____ because it can be divided by 2 exactly.","even number","12 is an even number because it can be divided by 2 exactly.","১২ একটি জোড় সংখ্যা, কারণ একে ২ দিয়ে নিঃশেষে ভাগ করা যায়।","even জোড় (২,৪,৬…), odd বিজোড় (১,৩,৫…); even-এর অন্য অর্থ ‘এমনকি’ও হয় প্রসঙ্গভেদে।","odd number","prime number","decimal"},
{"সংখ্যা ও ভগ্নাংশ","prime number — মৌলিক সংখ্যা","7 is a ____ because its only factors are 1 and 7.","prime number","7 is a prime number because its only factors are 1 and 7.","৭ একটি মৌলিক সংখ্যা, কারণ এর উৎপাদক শুধু ১ ও ৭।","prime number-এর ঠিক দুটি উৎপাদক থাকে; তাই ১ মৌলিক নয়।","even number","fraction","variable"},
{"জ্যামিতি ও পরিমাপ","angle — কোণ","A right ____ measures 90 degrees.","angle","A right angle measures 90 degrees.","সমকোণ ৯০ ডিগ্রি।","angle কোণ, মাপা হয় degrees-এ; সমকোণ right angle = 90 degrees।","radius","perimeter","equation"},
{"জ্যামিতি ও পরিমাপ","parallel — সমান্তরাল","The two ____ lines never meet.","parallel","The two parallel lines never meet.","সমান্তরাল রেখা দুটি কখনো মিলিত হয় না।","parallel lines সবসময় সমান দূরত্বে থাকে; চিহ্ন ∥।","perpendicular","equal","opposite"},
{"জ্যামিতি ও পরিমাপ","perpendicular — লম্ব","The wall is ____ to the floor.","perpendicular","The wall is perpendicular to the floor.","দেয়ালটি মেঝের উপর লম্ব।","perpendicular মানে সমকোণে (৯০°) মিলিত; চিহ্ন ⊥। parallel-এর ঠিক উল্টো ধারণা।","parallel","horizontal","diagonal"},
{"জ্যামিতি ও পরিমাপ","radius — ব্যাসার্ধ","The ____ of a circle is half its diameter.","radius","The radius of a circle is half its diameter.","বৃত্তের ব্যাসার্ধ তার ব্যাসের অর্ধেক।","radius কেন্দ্র থেকে পরিধি পর্যন্ত; বহুবচন radii। diameter = 2 × radius।","diameter","circumference","perimeter"},
{"জ্যামিতি ও পরিমাপ","diameter — ব্যাস","Draw a ____ through the centre of the circle.","diameter","Draw a diameter through the centre of the circle.","বৃত্তের কেন্দ্র দিয়ে একটি ব্যাস আঁকো।","diameter কেন্দ্র দিয়ে যাওয়া সবচেয়ে লম্বা জ্যা; radius তার অর্ধেক।","radius","angle","ratio"},
{"জ্যামিতি ও পরিমাপ","circumference — পরিধি (বৃত্তের)","The ____ of a circle is 2πr.","circumference","The circumference of a circle is 2πr.","বৃত্তের পরিধি 2πr।","circumference শুধু বৃত্তের পরিধি; অন্য আকারের চারপাশের দৈর্ঘ্য perimeter।","perimeter","area","diameter"},
{"জ্যামিতি ও পরিমাপ","perimeter — পরিসীমা","Find the ____ of the rectangle by adding all four sides.","perimeter","Find the perimeter of the rectangle by adding all four sides.","চার বাহু যোগ করে আয়তক্ষেত্রটির পরিসীমা বের করো।","perimeter চারপাশের মোট দৈর্ঘ্য (একক cm/m); ভেতরের জায়গা area (cm²)।","area","circumference","volume"},
{"জ্যামিতি ও পরিমাপ","area — ক্ষেত্রফল","The ____ of a rectangle is length × width.","area","The area of a rectangle is length × width.","আয়তক্ষেত্রের ক্ষেত্রফল দৈর্ঘ্য × প্রস্থ।","area ভেতরের জায়গা, বর্গ এককে মাপা হয়; perimeter শুধু ধারের দৈর্ঘ্য।","perimeter","radius","angle"},
{"বীজগণিত ও হিসাব","variable — চলক","In 3x + 5, x is a ____.","variable","In 3x + 5, x is a variable.","3x + 5-এ x একটি চলক।","variable-এর মান বদলাতে পারে; ৫-এর মতো নির্দিষ্ট সংখ্যা constant (ধ্রুবক)।","coefficient","equation","exponent"},
{"বীজগণিত ও হিসাব","equation — সমীকরণ","Solve the ____ 2x + 3 = 11.","equation","Solve the equation 2x + 3 = 11.","2x + 3 = 11 সমীকরণটি সমাধান করো।","equation-এ সমান চিহ্ন (=) থাকতেই হয়; সমান চিহ্ন ছাড়া সেটা expression।","expression","ratio","fraction"},
{"বীজগণিত ও হিসাব","expression — রাশি","Simplify the ____ 3x + 2x.","expression","Simplify the expression 3x + 2x.","3x + 2x রাশিটিকে সরল করো।","expression-এ = থাকে না, শুধু সরল করা যায়; equation সমাধান করে মান বের হয়।","equation","percentage","diameter"},
{"বীজগণিত ও হিসাব","coefficient — সহগ","In 7x, the ____ of x is 7.","coefficient","In 7x, the coefficient of x is 7.","7x-এ x-এর সহগ ৭।","coefficient চলকের সামনের গুণক সংখ্যা; x একা থাকলে সহগ ১ ধরা হয়।","exponent","numerator","variable"},
{"বীজগণিত ও হিসাব","exponent / power — ঘাত / সূচক","In 2³, the ____ is 3.","exponent","In 2³, the exponent is 3.","2³-এ ঘাত হলো ৩।","2³ পড়া হয় two to the power of three বা two cubed; 2² হলো two squared।","coefficient","denominator","radius"},
{"বীজগণিত ও হিসাব","square root — বর্গমূল","The ____ of 81 is 9.","square root","The square root of 81 is 9.","৮১-এর বর্গমূল ৯।","square root চিহ্ন √; √81 = 9 কারণ 9² = 81। cube root হলো ঘনমূল।","exponent","average","product"},
{"বীজগণিত ও হিসাব","average / mean — গড়","Find the ____ of 4, 6 and 8.","average","Find the average of 4, 6 and 8.","৪, ৬ ও ৮-এর গড় বের করো।","average = মোট যোগফল ÷ কয়টি সংখ্যা; গণিতে mean-ও একই অর্থে ব্যবহৃত হয়।","ratio","percentage","sum"},
{"বীজগণিত ও হিসাব","integer — পূর্ণসংখ্যা","−5 is an ____, but 2.5 is not.","integer","−5 is an integer, but 2.5 is not.","−৫ একটি পূর্ণসংখ্যা, কিন্তু ২.৫ নয়।","integer মানে …, −2, −1, 0, 1, 2, … — ভগ্নাংশ/দশমিক অংশ থাকে না।","decimal","fraction","variable"}
}; }
  // v11.19.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; ➗ ‘Maths English’-এ (শব্দভাণ্ডার/টুলস থেকে) গণিতের ইংরেজি শব্দ — সংখ্যা ও ভগ্নাংশ (fraction, numerator, denominator, decimal, percentage, ratio, even number, prime number), জ্যামিতি ও পরিমাপ (angle, parallel, perpendicular, radius, diameter, circumference, perimeter, area) ও বীজগণিত ও হিসাব (variable, equation, expression, coefficient, exponent/power, square root, average/mean, integer) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক গণিতের শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; numerator উপরে লব কিন্তু denominator নিচে হর, even জোড় কিন্তু odd বিজোড়, ১ মৌলিক সংখ্যা নয়, parallel কখনো মেলে না কিন্তু perpendicular ৯০°-তে মেলে, radius ব্যাসের অর্ধেক, circumference বৃত্তের পরিধি কিন্তু perimeter অন্য আকারের পরিসীমা, area বর্গ এককে কিন্তু perimeter দৈর্ঘ্যের এককে, equation-এ = থাকে কিন্তু expression-এ থাকে না, coefficient চলকের সামনের সংখ্যা কিন্তু exponent উপরের ঘাত; এটা সবচেয়ে দরকারি ২৪টাই, গণিতের সব শব্দ নয় — হিসাবের টুল আলাদা পর্দায় আছে)\n"+ScienceLabEnglishData.t(0), // v11.20.0: Science Lab English তথ্য chain
"গণিতের ইংরেজি তিন দলে শেখো: সংখ্যা ও ভগ্নাংশ (fraction, numerator, denominator, decimal, percentage, ratio, even number, prime number), জ্যামিতি ও পরিমাপ (angle, parallel, perpendicular, radius, diameter, circumference, perimeter, area) আর বীজগণিত ও হিসাব (variable, equation, expression, coefficient, exponent/power, square root, average/mean, integer)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: numerator উপরে কিন্তু denominator নিচে, radius ব্যাসের অর্ধেক, equation-এ = থাকে কিন্তু expression-এ থাকে না। এটা সবচেয়ে দরকারি ২৪টাই — হিসাবের টুল আলাদা পর্দায় আছে।",
"🎉 সবগুলো ঠিক! গণিতের শব্দ ইংরেজিতে ঠিকঠাক বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: fraction ভগ্নাংশ, numerator লব কিন্তু denominator হর, percentage শতকরা, angle কোণ, radius ব্যাসার্ধ কিন্তু diameter ব্যাস, perimeter পরিসীমা কিন্তু area ক্ষেত্রফল, equation সমীকরণ কিন্তু expression রাশি।",
"সংখ্যা ও ভগ্নাংশ",
"জ্যামিতি ও পরিমাপ",
"বীজগণিত ও হিসাব",
"mathsEnglishQuizBest",
"mathsEnglishQuery",
"mathsEnglishFilter",
"fraction, angle, equation + কুইজ",
"➗ Maths English — গণিতের ইংরেজি শেখো",
"Maths English শেখো ও কুইজ খেলো",
"➗ Maths English শেখো",
"➗ Maths English শেখো ও কুইজ খেলো",
"➗ Maths English কুইজ — ফল ",
"  ➗ Maths English",
"➗ গণিতের শব্দ বাছো কুইজ — ৫ প্রশ্ন",
"Maths English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: fraction, angle, equation",
"খোঁজা ও filter ছেড়ে সব Maths English কার্ড দেখাও",
"দেখানো Maths English কার্ডের তালিকা কপি করো",
"➗ Maths English — ",
"Maths English (",
"Maths English: ",
"Maths English",
"নোটে সেভ হয়েছে ➗",
"maths-english-list",
"maths-english",
"english,vocabulary,maths,study"
  }[i];}
}
