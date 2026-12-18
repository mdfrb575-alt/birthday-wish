package com.plabon.studynotes;
import android.graphics.Color;
import android.view.View;
import android.widget.*;
import java.util.ArrayList;
// v11.47.0: এক বিষয় = এক option, ভেতরে ওই বিষয়ের সবকিছু (Plabon-এর নির্দেশ)
final class SubjectHub {
  static String[] meta(String key){
    switch(key){
      case "english":return new String[]{"🇬🇧","English","Grammar, শব্দ, কুইজ — English-এর সব এক জায়গায়"};
      case "physics":return new String[]{"🚀","পদার্থবিজ্ঞান","Revision, ধ্রুবক, একক, যন্ত্র — সব ভেতরে"};
      case "chemistry":return new String[]{"⚗️","রসায়ন","Revision, টুল, পর্যায় সারণি — সব ভেতরে"};
      case "bangla":return new String[]{"📖","বাংলা","ব্যাকরণ ও সাহিত্য এক জায়গায়"};
      case "math":return new String[]{"📐","গণিত","উচ্চতর গণিত, পরিসংখ্যান, সূত্র"};
      case "ict":return new String[]{"🌐","ICT","Revision ও সংখ্যা পদ্ধতির টুল"};
      default:return new String[]{"📚",key,""};
    }}
  static int color(String key){
    switch(key){case "english":return 0xFF6D28D9;case "physics":return 0xFF4338CA;
      case "chemistry":return 0xFF0369A1;case "bangla":return 0xFF9D174D;
      case "math":return 0xFFBE123C;case "ict":return 0xFF0F766E;default:return MainActivity.PURPLE;}}
  static View tile(MainActivity a,String key){String[] m=meta(key);
    return a.tile(m[0],m[1],m[2],color(key),()->show(a,key));}
  static void show(MainActivity a,String key){
    String[] m=meta(key);
    ScrollView sv=new ScrollView(a);sv.setBackgroundColor(a.bgC());
    LinearLayout root=a.col();a.pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=a.row();root.addView(hr);
    Button back=a.btn("←",Color.WHITE,MainActivity.NAVY);
    back.setMinWidth(a.dp(48));back.setMinHeight(a.dp(48));
    back.setContentDescription("ফিরে যাও");hr.addView(back);
    back.setOnClickListener(v->a.showHome());
    hr.addView(a.tv("  "+m[0]+" "+m[1],22,MainActivity.NAVY,true));
    root.addView(a.tv(m[2]+" — নিচে সব option সাজানো আছে।",13,MainActivity.MUT,false),a.lp(-1,-2,8));
    java.util.List<View> t=tiles(a,key);
    root.addView(a.tv(t.size()+"টা option",13,color(key),true),a.lp(-1,-2,12));
    a.addTiles(root,t);
    a.setContentView(sv);
  }
  static java.util.List<View> tiles(MainActivity a,String key){
    java.util.List<View> t=new ArrayList<>();
    switch(key){
      case "english":{
        if(a.levelShows("english-grammar"))t.add(a.tile("✍️","English Grammar","Tense, voice, narration",0xFF6D28D9,()->a.showEnglishGrammar()));
        if(a.levelShows("english-vocab"))t.add(a.tile("🔤","English শব্দ","অর্থ ও উদাহরণ",0xFF2563EB,()->a.showVocab()));
        t.add(a.tile("📖","Dictionary","EN ⇄ বাংলা, offline",0xFF059669,()->a.showDictionary()));
    if(a.levelShows("english-vocab"))t.add(a.tile("🧩","Prefix / Suffix","শব্দের শুরু-শেষের অর্থ + কুইজ" /* v10.45.0 */,0xFF2563EB,()->a.showAffixes())); // v10.45.0
    if(a.levelShows("english-grammar"))t.add(a.tile("⏳","Tense কুইজ","১২ tense-এর গঠন, উদাহরণ + কুইজ" /* v10.46.0 */,0xFF6D28D9,()->a.showTenses())); // v10.46.0
    if(a.levelShows("english-grammar"))t.add(a.tile("📍","Preposition","সময়, জায়গা, চলাচল + শূন্যস্থান কুইজ" /* v10.47.0 */,0xFF0E7490,()->a.showPrepositions())); // v10.47.0
    if(a.levelShows("english-grammar"))t.add(a.tile("🅰️","Article","a / an / the / × + শূন্যস্থান কুইজ" /* v10.48.0 */,0xFFBE123C,()->a.showArticles())); // v10.48.0
    if(a.levelShows("english-grammar"))t.add(a.tile("🔁","Voice / Narration","Active⇄Passive ও direct⇄indirect + কুইজ" /* v10.49.0 */,0xFF9A3412,()->a.showVoiceNarration())); // v10.49.0
    if(a.levelShows("english-grammar"))t.add(a.tile("✔️","Right Form of Verb","সংকেত শব্দ ও গঠন দেখে verb বসাও + কুইজ" /* v10.50.0 */,0xFF166534,()->a.showRightVerb())); // v10.50.0
    if(a.levelShows("english-grammar"))t.add(a.tile("🔀","Transformation","অর্থ এক রেখে বাক্যের রূপ বদলাও + কুইজ" /* v10.51.0 */,0xFF0F766E,()->a.showTransform())); // v10.51.0
    if(a.levelShows("english-grammar"))t.add(a.tile("🧷","Completing Sentence","Connector দেখে বাক্য শেষ করো + কুইজ" /* v10.52.0 */,0xFFB45309,()->a.showCompleting())); // v10.52.0
    if(a.levelShows("english-grammar"))t.add(a.tile("🔡","Punctuation","যতিচিহ্ন ও বড় হাতের অক্ষর + কুইজ" /* v10.53.0 */,0xFFBE185D,()->a.showPunct())); // v10.53.0
    if(a.levelShows("english-grammar"))t.add(a.tile("🔗","Linking Words","বাক্য জোড়ার connector + কুইজ" /* v10.54.0 */,0xFF0369A1,()->a.showLinking())); // v10.54.0
    if(a.levelShows("english-grammar"))t.add(a.tile("⚖️","Subject-Verb Agreement","Subject অনুযায়ী verb + কুইজ" /* v10.55.0 */,0xFF155E75,()->a.showSva())); // v10.55.0
    if(a.levelShows("english-grammar"))t.add(a.tile("👉","Pronoun / Relative Pronoun","I/me/my/mine, who/which/whose + কুইজ" /* v10.56.0 */,0xFF6B21A8,()->a.showPronoun())); // v10.56.0
    if(a.levelShows("english-grammar"))t.add(a.tile("📐","Adjective / Adverb Degree","taller/more/the most + কুইজ" /* v10.57.0 */,0xFF9D174D,()->a.showDegree())); // v10.57.0
    if(a.levelShows("english-grammar"))t.add(a.tile("🧭","Modal Verbs","can/could/may/must/should + কুইজ" /* v10.58.0 */,0xFF134E4A,()->a.showModal())); // v10.58.0
    if(a.levelShows("english-grammar"))t.add(a.tile("🌦️","Conditional Sentences","If দিয়ে শর্ত: zero/first/second/third + কুইজ" /* v10.59.0 */,0xFF7E22CE,()->a.showCond())); // v10.59.0
    if(a.levelShows("english-vocab"))t.add(a.tile("🌳","Word Families","এক মূল থেকে noun/verb/adjective/adverb + কুইজ" /* v10.60.0 */,0xFF15803D,()->a.showWfam())); // v10.60.0
    if(a.levelShows("english-grammar"))t.add(a.tile("🌀","Gerund / Infinitive","enjoy doing বনাম want to do + কুইজ" /* v10.61.0 */,0xFFC2410C,()->a.showGerinf())); // v10.61.0
    if(a.levelShows("english-vocab"))t.add(a.tile("🧲","Phrasal Verbs","give up, look after, put off + কুইজ" /* v10.62.0 */,0xFF065F46,()->a.showPhrasal())); // v10.62.0
    if(a.levelShows("english-vocab"))t.add(a.tile("🎭","Idioms","a piece of cake, break the ice + কুইজ" /* v10.63.0 */,0xFF86198F,()->a.showIdioms())); // v10.63.0
    if(a.levelShows("english-grammar"))t.add(a.tile("❓","Question Tags","isn't it, don't you, shall we + কুইজ" /* v10.64.0 */,0xFF7C2D12,()->a.showQTags())); // v10.64.0
    if(a.levelShows("english-grammar"))t.add(a.tile("🔢","Quantifiers","many/much, a few/a little, some/any + কুইজ" /* v10.65.0 */,0xFF3F6212,()->a.showQuants())); // v10.65.0
    if(a.levelShows("english-vocab"))t.add(a.tile("🪞","Confusing Words","their/there, affect/effect, borrow/lend + কুইজ" /* v10.66.0 */,0xFF5B21B6,()->a.showConfuse())); // v10.66.0
    if(a.levelShows("english-grammar"))t.add(a.tile("🏷️","Parts of Speech","noun/verb/adjective চেনো + কুইজ" /* v10.67.0 */,0xFF991B1B,()->a.showParts())); // v10.67.0
    if(a.levelShows("english-grammar"))t.add(a.tile("🧱","Sentence Types & Clauses","simple/compound/complex + clause চেনো + কুইজ" /* v10.68.0 */,0xFF1E40AF,()->a.showSentences())); // v10.68.0
    if(a.levelShows("english-vocab"))t.add(a.tile("🤝","Collocations","make a decision, heavy rain, deeply sorry + কুইজ" /* v10.69.0 */,0xFF0F766E,()->a.showColloc())); // v10.69.0
    if(a.levelShows("english-vocab"))t.add(a.tile("🎓","Academic Word List","analyse, evidence, significant + কুইজ" /* v10.70.0 */,0xFF7C2D12,()->a.showAwl())); // v10.70.0
    if(a.levelShows("english-vocab"))t.add(a.tile("🔊","Word Stress","PHO-to-graph, com-PU-ter, RE-cord/re-CORD + কুইজ" /* v10.71.0 */,0xFF9A3412,()->a.showStress())); // v10.71.0
    if(a.levelShows("english-vocab"))t.add(a.tile("🤫","Silent Letters","knife, honest, listen, lamb + কুইজ" /* v10.72.0 */,0xFF831843,()->a.showSilent())); // v10.72.0
    if(a.levelShows("english-vocab"))t.add(a.tile("🎯","Synonyms in Context","বাক্য দেখে শব্দের ঠিক অর্থ + কুইজ" /* v10.73.0 */,0xFF164E63,()->a.showSynCtx())); // v10.73.0
    if(a.levelShows("english-vocab"))t.add(a.tile("🇬🇧","British vs American","colour/color, lift/elevator + কুইজ" /* v10.74.0 */,0xFF9F1239,()->a.showBrAm())); // v10.74.0
    if(a.levelShows("english-vocab"))t.add(a.tile("✏️","Common Spelling Mistakes","accommodate, separate, receive + কুইজ" /* v10.75.0 */,0xFF0369A1,()->a.showSpell())); // v10.75.0
    if(a.levelShows("english-grammar"))t.add(a.tile("⚡","Irregular Verbs","go–went–gone, cut–cut–cut + কুইজ" /* v10.76.0 */,0xFF9333EA,()->a.showIrrVerb())); // v10.76.0
    if(a.levelShows("english-grammar"))t.add(a.tile("👥","Plural Forms","child→children, leaf→leaves, sheep→sheep + কুইজ" /* v10.77.0 */,0xFF0E7490,()->a.showPlural())); // v10.77.0
    if(a.levelShows("english-grammar"))t.add(a.tile("🔑","Possessives & Apostrophe","my/mine, student's/students', its/it's + কুইজ" /* v10.78.0 */,0xFFBE123C,()->a.showPoss())); // v10.78.0
    if(a.levelShows("english-grammar"))t.add(a.tile("👆","Demonstratives","this/that/these/those, here/there + কুইজ" /* v10.85.0 */,0xFF6D28D9,()->a.showDemo())); // v10.85.0
    if(a.levelShows("english-vocab"))t.add(a.tile("↔️","Antonyms in Context","বাক্যের অর্থ দেখে বিপরীত শব্দ + কুইজ" /* v10.86.0 */,0xFF9A3412,()->a.showAntCtx())); // v10.86.0
    if(a.levelShows("english-vocab"))t.add(a.tile("🎩","Formal vs Informal English","ask→inquire, Hi→Dear Sir/Madam + কুইজ" /* v10.87.0 */,0xFF334155,()->a.showFormal())); // v10.87.0
    if(a.levelShows("english-vocab"))t.add(a.tile("⛅","Weather English","sunny, humid, monsoon, forecast + কুইজ" /* v10.88.0 */,0xFF0369A1,()->a.showWeather())); // v10.88.0
    if(a.levelShows("english-vocab"))t.add(a.tile("🚌","Travel & Transport English","passenger, fare, platform, shortcut + কুইজ" /* v10.89.0 */,0xFF15803D,()->a.showTravel())); // v10.89.0
    if(a.levelShows("english-vocab"))t.add(a.tile("🛒","Money & Shopping English","price, discount, receipt, bargain + কুইজ" /* v10.90.0 */,0xFFB45309,()->a.showMoney())); // v10.90.0
    if(a.levelShows("english-vocab"))t.add(a.tile("🏥","Health & Doctor English","fever, patient, prescription, vaccine + কুইজ" /* v10.91.0 */,0xFF0F766E,()->a.showHealth())); // v10.91.0
    if(a.levelShows("english-vocab"))t.add(a.tile("👨‍👩‍👧","Family & Relations English","cousin, nephew, wedding, neighbour + কুইজ" /* v10.92.0 */,0xFF9D174D,()->a.showFamily())); // v10.92.0
    if(a.levelShows("english-vocab"))t.add(a.tile("📅","Days, Months & Seasons English","Monday, December, monsoon, weekend + কুইজ" /* v10.93.0 */,0xFF0E7490,()->a.showDaysMonths())); // v10.93.0
    if(a.levelShows("english-vocab"))t.add(a.tile("🧍","Parts of Body English","head, shoulder, knee, tooth→teeth + কুইজ" /* v10.94.0 */,0xFFC2410C,()->a.showBodyParts())); // v10.94.0
    if(a.levelShows("english-vocab"))t.add(a.tile("💼","Jobs & Professions English","teacher, farmer, engineer, lawyer + কুইজ" /* v10.95.0 */,0xFF1D4ED8,()->a.showJobs())); // v10.95.0
    if(a.levelShows("english-vocab"))t.add(a.tile("🍳","Food & Kitchen English","breakfast, kitchen, boil, spicy + কুইজ" /* v10.96.0 */,0xFF65A30D,()->a.showFood())); // v10.96.0
    if(a.levelShows("english-vocab"))t.add(a.tile("🏠","Home & Rooms English","bedroom, balcony, wardrobe, tidy + কুইজ" /* v10.98.0 */,0xFF65A30D,()->a.showHomeRooms())); // v10.98.0: আগের রাউন্ডে tile বাদ পড়েছিল
    if(a.levelShows("english-vocab"))t.add(a.tile("🎒","School Subjects English","mathematics, physics, civics, accounting + কুইজ" /* v10.98.0 */,0xFFA16207,()->a.showSchoolSubjects())); // v10.98.0
    if(a.levelShows("english-vocab"))t.add(a.tile("💻","Technology & Computer English","keyboard, download, password, backup + কুইজ" /* v10.99.0 */,0xFF0F766E,()->a.showTechEnglish())); // v10.99.0
    if(a.levelShows("english-vocab"))t.add(a.tile("🌿","Nature & Animals English","elephant, owl, butterfly, forest + কুইজ" /* v11.0.0 */,0xFF15803D,()->a.showNatureEnglish())); // v11.0.0
    if(a.levelShows("english-vocab"))t.add(a.tile("🏏","Sports English","cricket, captain, wicket, penalty + কুইজ" /* v11.1.0 */,0xFFB45309,()->a.showSportsEnglish())); // v11.1.0
    if(a.levelShows("english-vocab"))t.add(a.tile("👕",ClothesEnglishData.t(25),ClothesEnglishData.t(10) /* v11.2.0 */,0xFFDB2777,()->a.showClothesEnglish())); // v11.2.0
    if(a.levelShows("english-vocab"))t.add(NumberWordsScreen.tile(a)); // v11.3.0
    if(a.levelShows("english-vocab"))t.add(TimeClockScreen.tile(a)); // v11.5.0
    if(a.levelShows("english-vocab"))t.add(AccountingBusinessEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(ActionVerbsScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(AgricultureEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(ArtEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(BiologyEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(ChemistryEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(CityBuildingsEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(CivicsEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(ClassroomEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(MusicEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(ScienceLabEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(a.tile("👕",ClothesEnglishData.t(25),ClothesEnglishData.t(10),0xFFDB2777,()->ClothesEnglishScreen.show(a)));
    if(a.levelShows("english-vocab"))t.add(ColoursShapesScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(DailyRoutineScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(DirectionsEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(EconomicsEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(EmotionsEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(EnvironmentEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(ExamEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(FestivalsCelebrationEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(FilmTheatreEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(FinanceEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(FrequencyAdverbsScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(GardenPlantsParkEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(GeographyEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(GreetingsEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(HistoryEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(IctAdvancedScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(LawEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(LiteratureBooksEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(ManagementEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(MarketingEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(MathsEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(MediaNewsEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(OceanRiverWaterEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(OppositesEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(PhotographyEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(PhysicsEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(PostLettersCommunicationEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(QuestionWordsScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(SpaceAstronomyEnglishScreen.tile(a));
    if(a.levelShows("english-vocab"))t.add(ToolsWorkshopEnglishScreen.tile(a));
        break;}
      case "physics":{
        t.add(a.tile("🚀","পদার্থবিজ্ঞান Revision","ভেক্টর, বল, তড়িৎ",0xFF4338CA,()->a.showPhysics()));
        if(a.levelShows("physics"))t.add(a.tile("🔬","Physics Constants","c, h, G, e, Nᴀ-র মান + কুইজ",0xFF4338CA,()->a.showConstants()));
        if(a.levelShows("formula"))t.add(a.tile("📏","Formula Units Quiz","রাশির SI একক: N, J, Pa, Ω + কুইজ",0xFF0F766E,()->a.showUnits()));
        if(a.levelShows("formula"))t.add(a.tile("🧮","সূত্রের খাতা","সূত্র ও একক রূপান্তর",0xFF0F766E,()->a.showFormulas()));
        t.add(FormulaMap.tile(a));
        t.add(a.tile("📏","স্কেল / রুলার","cm ও inch মাপো + কুইজ",0xFF0D9488,()->a.showRuler()));
        if(a.levelShows("slide-rule"))t.add(a.tile("🎚️","স্লাইড রুল","log স্কেলে গুণ-ভাগ + কুইজ",0xFFB45309,()->a.showSlideRule()));
        if(a.levelShows("vernier"))t.add(a.tile("🔩","ভার্নিয়ার স্কেল","0.1 mm মাপ + কুইজ",0xFF0369A1,()->a.showVernier()));
        t.add(a.tile("📐","চাঁদা / প্রট্র্যাক্টর","কোণ মাপো + কুইজ",0xFF7C3AED,()->a.showProtractor()));
        break;}
      case "chemistry":{
        t.add(a.tile("⚗️","রসায়ন Revision","মোল, pH, জৈব",0xFF0369A1,()->a.showChemistry()));
        if(a.levelShows("chem-tools"))t.add(a.tile("⚗️","রসায়নের টুল","মোলার ভর, সমতা, pH ও মোল কুইজ",0xFF059669,()->a.showChemTools()));
        if(a.levelShows("periodic-table"))t.add(a.tile("🧪","পর্যায় সারণি","মৌল ও প্রতীক কুইজ",0xFF0F766E,()->a.showPeriodic()));
        if(a.levelShows("chemistry"))t.add(ChemConstantsScreen.tile(a));
        break;}
      case "bangla":{
        if(a.levelShows("bangla-grammar"))t.add(a.tile("📖","বাংলা ব্যাকরণ","সমাস, কারক, সন্ধি",0xFF9D174D,()->a.showBanglaGrammar()));
        if(a.levelShows("bangla-literature"))t.add(a.tile("📚","বাংলা সাহিত্য","গদ্য, কবিতা, উপন্যাস",0xFF9A3412,()->a.showBanglaLiterature()));
        t.add(a.tile("📖","Dictionary","EN ⇄ বাংলা, offline",0xFF059669,()->a.showDictionary()));
        break;}
      case "math":{
        t.add(a.tile("📐","উচ্চতর গণিত","ম্যাট্রিক্স, ক্যালকুলাস",0xFFBE123C,()->a.showHigherMath()));
        if(a.levelShows("statistics"))t.add(a.tile("📊","পরিসংখ্যান","গড়, সম্ভাবনা",0xFF1D4ED8,()->a.showStatistics()));
        t.add(a.tile("🧮","ক্যালকুলেটর","বৈজ্ঞানিক হিসাব",0xFF4F46E5,()->a.showCalculator()));
        if(a.levelShows("formula"))t.add(a.tile("🧮","সূত্রের খাতা","সূত্র ও একক রূপান্তর",0xFF0F766E,()->a.showFormulas()));
        if(a.levelShows("slide-rule"))t.add(a.tile("🎚️","স্লাইড রুল","log স্কেলে গুণ-ভাগ + কুইজ",0xFFB45309,()->a.showSlideRule()));
        t.add(FormulaMap.tile(a));
        break;}
      case "ict":{
        t.add(a.tile("🌐","ICT Revision","নেটওয়ার্ক, HTML, C",0xFF0F766E,()->a.showIctRevision()));
        if(a.levelShows("ict-tools"))t.add(a.tile("💻","ICT টুল","সংখ্যা পদ্ধতি ও লজিক গেট",0xFF0F766E,()->a.showIct()));
        break;}
    }
    return t;
  }

  // ---------- Revision Library: বিষয় অনুযায়ী দল ----------
  static String groupOf(String id){
    switch(id){
      case "english-vocab":case "english-grammar":return "english";
      case "physics":case "formula":return "physics";
      case "chemistry":case "chem-tools":case "periodic-table":return "chemistry";
      case "bangla-grammar":case "bangla-literature":return "bangla";
      case "higher-math":case "statistics":return "math";
      case "ict-revision":case "ict-tools":return "ict";
      case "biology":return "biology";
      case "arabic":return "arabic";
      case "general-knowledge":case "geography":case "civics":case "history":
      case "logic":case "psychology":case "sociology":case "islam":case "social-work":
        return "humanities";
      case "economics":case "accounting":case "business":case "finance":case "marketing":
        return "business";
      case "agriculture":case "home-science":case "physical-ed":case "gpa":case "syllabus":
        return "other-subjects";
      case "calculator":case "ruler":case "slide-rule":case "vernier":case "protractor":
        return "instruments";
      default:return "study-tools";
    }}
  static String[][] groups(){return new String[][]{
    {"english","🇬🇧","English","Grammar, শব্দ, কুইজ — সব ভেতরে"},
    {"physics","🚀","পদার্থবিজ্ঞান","Revision, ধ্রুবক, একক, যন্ত্র"},
    {"chemistry","⚗️","রসায়ন","Revision, টুল, পর্যায় সারণি"},
    {"bangla","📖","বাংলা","ব্যাকরণ ও সাহিত্য"},
    {"math","📐","গণিত","উচ্চতর গণিত ও পরিসংখ্যান"},
    {"biology","🧬","জীববিজ্ঞান","কোষ, জিন, মানবদেহ"},
    {"ict","🌐","ICT","Revision ও টুল"},
    {"humanities","🏛️","মানবিক","সাধারণ জ্ঞান, ভূগোল, ইতিহাস, পৌরনীতি…"},
    {"business","💼","ব্যবসায়","হিসাব, অর্থনীতি, ফিন্যান্স, বিপণন…"},
    {"arabic","🕌","আরবি শিক্ষা","বর্ণ ও ব্যাকরণ"},
    {"other-subjects","🌾","অন্যান্য বিষয়","কৃষি, গার্হস্থ্য, শারীরিক শিক্ষা, GPA…"},
    {"instruments","🧮","শিক্ষা সরঞ্জাম","ক্যালকুলেটর, স্কেল, ভার্নিয়ার…"},
    {"study-tools","📚","পড়ার সরঞ্জাম","AI, plan, quiz, flashcard, diary…"},
  };}
  static boolean isHub(String g){return g.equals("english")||g.equals("physics")
    ||g.equals("chemistry")||g.equals("bangla")||g.equals("math")||g.equals("ict");}
  static void libraryGroups(MainActivity a,LinearLayout listBox){
    Object[][] mods=a.revisionModules();
    listBox.addView(a.tv("বিষয় বেছে নাও — এক বিষয়ের সব option ভেতরে সাজানো। খুঁজতে চাইলে উপরে লিখো।",
      13,MainActivity.MUT,true),a.lp(-1,-2,14));
    for(String[] g:groups()){
      int n=0;for(Object[] m:mods)if(groupOf((String)m[0]).equals(g[0]))n++;
      if(n==0&&!isHub(g[0]))continue;
      final String key=g[0];
      String sub=g[3]+(isHub(key)?"":"  •  "+n+"টা");
      listBox.addView(a.wideCard(g[1],g[2],sub,color(key.equals("humanities")?"bangla":key),
        ()->{if(isHub(key))show(a,key);else showLibraryGroup(a,key);}),a.lp(-1,-2,10));
    }
  }
  static void showLibraryGroup(MainActivity a,String key){
    String[] g=null;for(String[] x:groups())if(x[0].equals(key))g=x;
    if(g==null)return;
    ScrollView sv=new ScrollView(a);sv.setBackgroundColor(a.bgC());
    LinearLayout root=a.col();a.pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=a.row();root.addView(hr);
    Button back=a.btn("←",Color.WHITE,MainActivity.NAVY);
    back.setMinWidth(a.dp(48));back.setMinHeight(a.dp(48));
    back.setContentDescription("Revision Library-তে ফিরো");hr.addView(back);
    back.setOnClickListener(v->a.showRevisionLibrary());
    hr.addView(a.tv("  "+g[1]+" "+g[2],22,MainActivity.NAVY,true));
    root.addView(a.tv(g[3],13,MainActivity.MUT,false),a.lp(-1,-2,8));
    for(Object[] m:a.revisionModules()){
      if(!groupOf((String)m[0]).equals(key))continue;
      final Object[] mm=m;
      String title=(String)m[1];
      root.addView(a.wideCard("📚",title,(String)m[2],(Integer)m[4],
        ()->a.openLibraryModule(mm)),a.lp(-1,-2,10));
    }
    a.setContentView(sv);
  }
}
