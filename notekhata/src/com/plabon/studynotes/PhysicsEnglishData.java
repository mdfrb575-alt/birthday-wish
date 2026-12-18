package com.plabon.studynotes;

// v11.22.0: Physics English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
final class PhysicsEnglishData {
  static String[][] data(){return new String[][]{
{"গতি ও বল","Velocity — বেগ","____ tells us how fast an object moves and in which direction.","velocity","Velocity tells us how fast an object moves and in which direction.","বেগ বলে বস্তু কত দ্রুত এবং কোন দিকে চলছে।","speed শুধু দ্রুততা, velocity-তে দিকও থাকে; একক m/s।","acceleration","force","momentum"},
{"গতি ও বল","Acceleration — ত্বরণ","____ is the rate at which velocity changes with time.","acceleration","Acceleration is the rate at which velocity changes with time.","ত্বরণ হলো সময়ের সঙ্গে বেগ বদলানোর হার।","বেগ বাড়লে, কমলে বা দিক বদলালে ত্বরণ হতে পারে; একক m/s²।","velocity","friction","gravity"},
{"গতি ও বল","force — বল","A push or a pull on an object is called a ____.","force","A push or a pull on an object is called a force.","বস্তুর ওপর ধাক্কা বা টানকে বল বলে।","বলের একক newton (N); বল বস্তুর গতি বা আকার বদলাতে পারে।","energy","mass","weight"},
{"গতি ও বল","Friction — ঘর্ষণ","____ opposes motion between two surfaces in contact.","friction","Friction opposes motion between two surfaces in contact.","ঘর্ষণ সংস্পর্শে থাকা দুই তলের মধ্যে গতির বিরোধিতা করে।","ঘর্ষণ চলা কঠিন করে, আবার হাঁটা ও ব্রেক ধরতেও সাহায্য করে।","gravity","momentum","velocity"},
{"গতি ও বল","Gravity — অভিকর্ষ","____ pulls objects towards the Earth.","gravity","Gravity pulls objects towards the Earth.","অভিকর্ষ বস্তুকে পৃথিবীর দিকে টানে।","পৃথিবীর টানই আমাদের ওজন অনুভব করায়; চাঁদেও অভিকর্ষ আছে, তবে কম।","friction","force","acceleration"},
{"গতি ও বল","mass — ভর","The ____ of an object is the amount of matter in it.","mass","The mass of an object is the amount of matter in it.","বস্তুর ভর হলো তাতে থাকা পদার্থের পরিমাণ।","ভরের একক kilogram (kg); জায়গা বদলালেও ভর সাধারণত একই থাকে।","weight","energy","power"},
{"গতি ও বল","Weight — ওজন","____ is the force of gravity acting on a mass.","weight","Weight is the force of gravity acting on a mass.","ওজন হলো ভরের ওপর ক্রিয়াশীল অভিকর্ষ বল।","ওজন বল, তাই একক newton (N); চাঁদে ওজন কমলেও ভর একই থাকে।","mass","friction","momentum"},
{"গতি ও বল","Momentum — ভরবেগ","____ is mass multiplied by velocity.","momentum","Momentum is mass multiplied by velocity.","ভরবেগ হলো ভর ও বেগের গুণফল।","ভারী বা দ্রুত বস্তুর ভরবেগ বেশি; একক kg m/s।","acceleration","force","gravity"},
{"শক্তি, তাপ ও তরঙ্গ","Energy — শক্তি","____ is the ability to do work.","energy","Energy is the ability to do work.","শক্তি হলো কাজ করার সামর্থ্য।","শক্তির একক joule (J); শক্তি রূপ বদলায়, সৃষ্টি বা ধ্বংস হয় না।","power","force","temperature"},
{"শক্তি, তাপ ও তরঙ্গ","work — কাজ","In physics, ____ is done when a force moves an object in the direction of the force.","work","In physics, work is done when a force moves an object in the direction of the force.","পদার্থবিজ্ঞানে বল প্রয়োগে বস্তু বলের দিকে সরণ হলে কাজ হয়।","শুধু ক্লান্ত হলেই পদার্থবিজ্ঞানের work হয় না; সরণ লাগে, একক joule।","energy","power","heat"},
{"শক্তি, তাপ ও তরঙ্গ","Power — ক্ষমতা","____ is the rate at which work is done or energy is transferred.","power","Power is the rate at which work is done or energy is transferred.","ক্ষমতা হলো কাজ করা বা শক্তি স্থানান্তরের হার।","একই কাজ কম সময়ে করলে power বেশি; একক watt (W)।","energy","work","frequency"},
{"শক্তি, তাপ ও তরঙ্গ","Temperature — তাপমাত্রা","____ measures how hot or cold an object is.","temperature","Temperature measures how hot or cold an object is.","তাপমাত্রা মাপে বস্তু কতটা গরম বা ঠান্ডা।","thermometer দিয়ে তাপমাত্রা মাপা হয়; একক °C বা kelvin (K)।","heat","energy","wave"},
{"শক্তি, তাপ ও তরঙ্গ","Heat — তাপ","____ is energy transferred because of a temperature difference.","heat","Heat is energy transferred because of a temperature difference.","তাপমাত্রার পার্থক্যের কারণে স্থানান্তরিত শক্তিই তাপ।","Heat শক্তির স্থানান্তর, temperature গরম-ঠান্ডার মাপ — দুটো এক নয়।","temperature","power","work"},
{"শক্তি, তাপ ও তরঙ্গ","wave — তরঙ্গ","A ____ transfers energy without transferring matter.","wave","A wave transfers energy without transferring matter.","তরঙ্গ পদার্থ স্থানান্তর না করে শক্তি স্থানান্তর করে।","শব্দ ও আলো তরঙ্গ; পানির ঢেউয়ে পানি মূলত জায়গাতেই ওঠানামা করে।","frequency","wavelength","heat"},
{"শক্তি, তাপ ও তরঙ্গ","Frequency — কম্পাঙ্ক","____ is the number of waves passing a point each second.","frequency","Frequency is the number of waves passing a point each second.","কম্পাঙ্ক হলো প্রতি সেকেন্ডে একটি বিন্দু দিয়ে যাওয়া তরঙ্গের সংখ্যা।","কম্পাঙ্কের একক hertz (Hz); শব্দে frequency বেশি হলে সুর চড়া শোনায়।","wavelength","wave","power"},
{"শক্তি, তাপ ও তরঙ্গ","wavelength — তরঙ্গদৈর্ঘ্য","The distance between two neighbouring crests is the ____.","wavelength","The distance between two neighbouring crests is the wavelength.","পাশাপাশি দুই শীর্ষের দূরত্বই তরঙ্গদৈর্ঘ্য।","crest মানে তরঙ্গের শীর্ষ; wavelength দৈর্ঘ্য, তাই একক metre।","frequency","wave","temperature"},
{"বিদ্যুৎ ও চুম্বক","Electric current — তড়িৎপ্রবাহ","____ is the flow of electric charge through a conductor.","electric current","Electric current is the flow of electric charge through a conductor.","পরিবাহীর মধ্য দিয়ে তড়িৎ আধানের প্রবাহই তড়িৎপ্রবাহ।","current-এর একক ampere (A); ammeter দিয়ে মাপা হয়।","voltage","resistance","circuit"},
{"বিদ্যুৎ ও চুম্বক","Voltage — বিভব পার্থক্য, ভোল্টেজ","____ is the energy transferred per unit charge between two points.","voltage","Voltage is the energy transferred per unit charge between two points.","দুই বিন্দুর মধ্যে প্রতি একক আধানে স্থানান্তরিত শক্তিই ভোল্টেজ।","voltage-এর একক volt (V); voltmeter দুই বিন্দুর মাঝে সমান্তরালে লাগাতে হয়।","electric current","resistance","battery"},
{"বিদ্যুৎ ও চুম্বক","Resistance — রোধ","____ opposes the flow of electric current in a circuit.","resistance","Resistance opposes the flow of electric current in a circuit.","রোধ বর্তনীতে তড়িৎপ্রবাহের বিরোধিতা করে।","রোধের একক ohm (Ω); লম্বা ও সরু তারের রোধ সাধারণত বেশি।","voltage","conductor","insulator"},
{"বিদ্যুৎ ও চুম্বক","circuit — বর্তনী","A complete closed path for current is an electric ____.","circuit","A complete closed path for current is an electric circuit.","তড়িৎপ্রবাহের সম্পূর্ণ বন্ধ পথই বৈদ্যুতিক বর্তনী।","পথ খোলা থাকলে current চলবে না; switch পথ খোলে ও বন্ধ করে।","battery","magnet","resistance"},
{"বিদ্যুৎ ও চুম্বক","battery — ব্যাটারি","A ____ stores chemical energy and supplies electrical energy to a circuit.","battery","A battery stores chemical energy and supplies electrical energy to a circuit.","ব্যাটারি রাসায়নিক শক্তি জমা রাখে এবং বর্তনীতে বৈদ্যুতিক শক্তি জোগায়।","একটি cell আর কয়েকটি cell মিলে battery — কথায় দুটোই ব্যাটারি বলা হয়।","circuit","conductor","magnet"},
{"বিদ্যুৎ ও চুম্বক","magnet — চুম্বক","A ____ attracts iron, nickel and cobalt.","magnet","A magnet attracts iron, nickel and cobalt.","চুম্বক লোহা, নিকেল ও কোবাল্টকে আকর্ষণ করে।","চুম্বকের দুই মেরু north ও south; একই মেরু বিকর্ষণ, বিপরীত মেরু আকর্ষণ করে।","battery","insulator","circuit"},
{"বিদ্যুৎ ও চুম্বক","conductor — পরিবাহী","A ____ allows electric current to pass through it easily.","conductor","A conductor allows electric current to pass through it easily.","পরিবাহী সহজে তড়িৎপ্রবাহ যেতে দেয়।","তামা ও অ্যালুমিনিয়াম ভালো conductor; তাপের পরিবাহীও conductor হতে পারে।","insulator","resistance","magnet"},
{"বিদ্যুৎ ও চুম্বক","insulator — অন্তরক","An ____ does not allow electric current to pass through it easily.","insulator","An insulator does not allow electric current to pass through it easily.","অন্তরক সহজে তড়িৎপ্রবাহ যেতে দেয় না।","রাবার ও প্লাস্টিক insulator; তারের ওপরের আবরণ নিরাপত্তার জন্য থাকে।","conductor","battery","voltage"}
}; }
  // v11.22.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; ⚛️ ‘Physics English’-এ (শব্দভাণ্ডার/টুলস থেকে) পদার্থবিজ্ঞানের ইংরেজি শব্দ — গতি ও বল (velocity, acceleration, force, friction, gravity, mass, weight, momentum), শক্তি, তাপ ও তরঙ্গ (energy, work, power, temperature, heat, wave, frequency, wavelength) ও বিদ্যুৎ ও চুম্বক (electric current, voltage, resistance, circuit, battery, magnet, conductor, insulator) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক পদার্থবিজ্ঞানের শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; speed শুধু দ্রুততা কিন্তু velocity-তে দিকও থাকে, mass পদার্থের পরিমাণ কিন্তু weight অভিকর্ষ বল, energy কাজের সামর্থ্য কিন্তু power কাজের হার, heat শক্তির স্থানান্তর কিন্তু temperature গরম-ঠান্ডার মাপ, frequency প্রতি সেকেন্ডে তরঙ্গের সংখ্যা কিন্তু wavelength দুই শীর্ষের দূরত্ব, current আধানের প্রবাহ কিন্তু voltage প্রতি একক আধানে শক্তি, resistance প্রবাহে বাধা দেয়, conductor প্রবাহ যেতে দেয় কিন্তু insulator দেয় না; এটা সবচেয়ে দরকারি ২৪টাই, পদার্থবিজ্ঞানের সব শব্দ নয় — সূত্র ও ধ্রুবক আলাদা পর্দায় আছে)\n"+ChemistryEnglishData.t(0), // v11.23.0: Chemistry English তথ্য chain
"পদার্থবিজ্ঞানের ইংরেজি তিন দলে শেখো: গতি ও বল (velocity, acceleration, force, friction, gravity, mass, weight, momentum), শক্তি, তাপ ও তরঙ্গ (energy, work, power, temperature, heat, wave, frequency, wavelength) আর বিদ্যুৎ ও চুম্বক (electric current, voltage, resistance, circuit, battery, magnet, conductor, insulator)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: mass ভর, weight ওজন (বল); heat তাপ, temperature তাপমাত্রা। এটা সবচেয়ে দরকারি ২৪টাই — সূত্র আলাদা পর্দায় আছে।",
"🎉 সবগুলো ঠিক! পদার্থবিজ্ঞানের শব্দ ইংরেজিতে ঠিকঠাক বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: velocity বেগ, acceleration ত্বরণ, mass ভর কিন্তু weight ওজন, energy শক্তি কিন্তু power ক্ষমতা, heat তাপ কিন্তু temperature তাপমাত্রা, conductor পরিবাহী কিন্তু insulator অন্তরক।",
"গতি ও বল",
"শক্তি, তাপ ও তরঙ্গ",
"বিদ্যুৎ ও চুম্বক",
"physicsEnglishQuizBest",
"physicsEnglishQuery",
"physicsEnglishFilter",
"velocity, energy, circuit + কুইজ",
"⚛️ Physics English — পদার্থবিজ্ঞানের ইংরেজি শেখো",
"Physics English শেখো ও কুইজ খেলো",
"⚛️ Physics English শেখো",
"⚛️ Physics English শেখো ও কুইজ খেলো",
"⚛️ Physics English কুইজ — ফল ",
"  ⚛️ Physics English",
"⚛️ পদার্থবিজ্ঞানের শব্দ বাছো কুইজ — ৫ প্রশ্ন",
"Physics English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: velocity, energy, circuit",
"খোঁজা ও filter ছেড়ে সব Physics English কার্ড দেখাও",
"দেখানো Physics English কার্ডের তালিকা কপি করো",
"⚛️ Physics English — ",
"Physics English (",
"Physics English: ",
"Physics English",
"নোটে সেভ হয়েছে ⚛️",
"physics-english-list",
"physics-english",
"english,vocabulary,physics,science,study"
  }[i];}
}
