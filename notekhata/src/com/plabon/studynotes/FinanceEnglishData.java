package com.plabon.studynotes;

// v11.30.0: Finance English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
// budget/debt/save/salary/price Money & Shopping English-এ, interest rate/investment/currency Economics English-এ, asset/shareholder/dividend Accounting/Business English-এ, tax Civics English-এ আগেই আছে।
final class FinanceEnglishData {
  static String[][] data(){return new String[][]{
{"ব্যাংক ও অ্যাকাউন্ট","bank account — ব্যাংক হিসাব","She opened a ___ to keep her salary safe.","bank account","She opened a bank account to keep her salary safe.","বেতন নিরাপদে রাখতে তিনি একটা ব্যাংক হিসাব খুললেন।","bank account ব্যাংকে খোলা হিসাব; open an account মানে হিসাব খোলা, close an account বন্ধ করা।","cheque","branch","loan"},
{"ব্যাংক ও অ্যাকাউন্ট","savings account — সঞ্চয়ী হিসাব","A ___ helps you save money and earn a little interest.","savings account","A savings account helps you save money and earn a little interest.","সঞ্চয়ী হিসাব টাকা জমাতে ও অল্প সুদ পেতে সাহায্য করে।","savings account জমানোর জন্য; প্রতিদিনের লেনদেনের current account থেকে আলাদা। save/savings Money English-এ আছে।","bank account","pension","bond"},
{"ব্যাংক ও অ্যাকাউন্ট","deposit — জমা দেওয়া/জমা","Please ___ the money into my account today.","deposit","Please deposit the money into my account today.","অনুগ্রহ করে আজই টাকাটা আমার হিসাবে জমা দিন।","deposit টাকা হিসাবে ঢোকানো; উল্টোটা withdraw (তোলা)। noun হিসেবেও deposit মানে জমা।","withdraw","borrow","spend"},
{"ব্যাংক ও অ্যাকাউন্ট","withdraw — টাকা তোলা","You can ___ cash from the ATM at any time.","withdraw","You can withdraw cash from the ATM at any time.","তুমি যেকোনো সময় ATM থেকে নগদ টাকা তুলতে পারো।","withdraw হিসাব থেকে টাকা তোলা, অতীত withdrew; deposit-এর উল্টো। withdraw money from...","deposit","transfer","save"},
{"ব্যাংক ও অ্যাকাউন্ট","balance — হিসাবের জের, অবশিষ্ট টাকা","Check your ___ before you pay the bill.","balance","Check your balance before you pay the bill.","বিল দেওয়ার আগে তোমার হিসাবের জের দেখে নাও।","balance এখানে হিসাবে বাকি টাকা; balance sheet (উদ্বৃত্তপত্র) Accounting English-এ আলাদা জিনিস।","cheque","premium","fee"},
{"ব্যাংক ও অ্যাকাউন্ট","cheque — চেক","He paid the rent by ___ instead of cash.","cheque","He paid the rent by cheque instead of cash.","তিনি নগদের বদলে চেকে ভাড়া দিলেন।","cheque ব্রিটিশ বানান, আমেরিকায় check; check-এর আরেক অর্থ যাচাই করা — প্রসঙ্গ দেখো।","deposit","branch","receipt"},
{"ব্যাংক ও অ্যাকাউন্ট","debit card — ডেবিট কার্ড","Pay with your ___; the money leaves your account at once.","debit card","Pay with your debit card; the money leaves your account at once.","ডেবিট কার্ডে পরিশোধ করো; টাকা সঙ্গে সঙ্গে তোমার হিসাব থেকে কেটে যাবে।","debit card নিজের হিসাবের টাকা খরচ করে; credit card ধার করে পরে শোধ করতে হয়।","cheque","loan","wallet"},
{"ব্যাংক ও অ্যাকাউন্ট","branch — শাখা","The nearest ___ of the bank is beside the post office.","branch","The nearest branch of the bank is beside the post office.","ব্যাংকের সবচেয়ে কাছের শাখা ডাকঘরের পাশে।","branch গাছের ডালও, ব্যাংক/প্রতিষ্ঠানের শাখাও; head office প্রধান কার্যালয়।","account","counter","office"},
{"ঋণ, বীমা ও ভবিষ্যৎ","loan — ঋণ (ব্যাংক থেকে নেওয়া)","They took a ___ from the bank to build a house.","loan","They took a loan from the bank to build a house.","বাড়ি বানাতে তারা ব্যাংক থেকে ঋণ নিলেন।","loan সাধারণত ব্যাংক/প্রতিষ্ঠান থেকে শর্তে নেওয়া ঋণ; debt মোট দেনা Money English-এ আছে। take out a loan বলা হয়।","debt","deposit","premium"},
{"ঋণ, বীমা ও ভবিষ্যৎ","instalment — কিস্তি","He repays the loan in monthly ___s.","instalment","He repays the loan in monthly instalments.","তিনি মাসিক কিস্তিতে ঋণ শোধ করেন।","instalment একেকটা কিস্তি (ব্রিটিশ বানান; আমেরিকায় installment); in instalments মানে কিস্তিতে।","interest","balance","pension"},
{"ঋণ, বীমা ও ভবিষ্যৎ","collateral — জামানত, বন্ধকি সম্পদ","The bank asked for land as ___ for the loan.","collateral","The bank asked for land as collateral for the loan.","ব্যাংক ঋণের জামানত হিসেবে জমি চাইল।","collateral ঋণ শোধ না হলে ব্যাংক নিতে পারে এমন সম্পদ; শুধু প্রতিশ্রুতি নয়।","guarantor","insurance","dividend"},
{"ঋণ, বীমা ও ভবিষ্যৎ","mortgage — বন্ধকি ঋণ (বাড়ি/জমির)","Their ___ will take twenty years to repay.","mortgage","Their mortgage will take twenty years to repay.","তাদের বন্ধকি ঋণ শোধ হতে বিশ বছর লাগবে।","mortgage বাড়ি/জমি বন্ধক রেখে নেওয়া দীর্ঘমেয়াদি ঋণ; সাধারণ loan থেকে নির্দিষ্ট।","rent","pension","deposit"},
{"ঋণ, বীমা ও ভবিষ্যৎ","insurance — বীমা","Health ___ pays part of the hospital bill.","insurance","Health insurance pays part of the hospital bill.","স্বাস্থ্যবীমা হাসপাতালের বিলের একাংশ দেয়।","insurance ঝুঁকির ক্ষতি পূরণের ব্যবস্থা; নিশ্চয়তা অর্থে assurance-এর সঙ্গে গুলিয়ো না।","premium","pension","savings"},
{"ঋণ, বীমা ও ভবিষ্যৎ","premium — বীমার কিস্তি/প্রিমিয়াম","She pays the insurance ___ every month.","premium","She pays the insurance premium every month.","তিনি প্রতি মাসে বীমার প্রিমিয়াম দেন।","premium বীমা চালু রাখতে দেওয়া টাকা; premium মানে উন্নত মানেরও হয় — প্রসঙ্গ দেখো।","instalment","fee","salary"},
{"ঋণ, বীমা ও ভবিষ্যৎ","pension — পেনশন, অবসরভাতা","After retiring, he receives a monthly ___.","pension","After retiring, he receives a monthly pension.","অবসরের পর তিনি মাসিক পেনশন পান।","pension চাকরি শেষে নিয়মিত পাওয়া ভাতা; pensioner পেনশনভোগী, retire অবসর নেওয়া।","salary","bonus","premium"},
{"ঋণ, বীমা ও ভবিষ্যৎ","guarantor — জামিনদার","His uncle agreed to be the ___ for his loan.","guarantor","His uncle agreed to be the guarantor for his loan.","তার চাচা তার ঋণের জামিনদার হতে রাজি হলেন।","guarantor ঋণ শোধ না হলে দায় নেওয়ার প্রতিশ্রুতি দেন; collateral সম্পদ, guarantor মানুষ।","collateral","borrower","customer"},
{"বাজার, পেমেন্ট ও ঝুঁকি","stock market — শেয়ারবাজার","Prices on the ___ fell sharply today.","stock market","Prices on the stock market fell sharply today.","আজ শেয়ারবাজারে দাম হঠাৎ অনেক কমেছে।","stock market যেখানে কোম্পানির share কেনাবেচা হয়; shareholder ও dividend Accounting English-এ আছে।","bank","branch","budget"},
{"বাজার, পেমেন্ট ও ঝুঁকি","bond — বন্ড, ঋণপত্র","A government ___ is usually safer than a share.","bond","A government bond is usually safer than a share.","সরকারি বন্ড সাধারণত শেয়ারের চেয়ে নিরাপদ।","bond নির্দিষ্ট সুদে টাকা ধার দেওয়ার ঋণপত্র; share মালিকানার অংশ — ঝুঁকি আলাদা।","share","loan","cheque"},
{"বাজার, পেমেন্ট ও ঝুঁকি","mutual fund — মিউচুয়াল ফান্ড","A ___ pools money from many investors.","mutual fund","A mutual fund pools money from many investors.","মিউচুয়াল ফান্ড অনেক বিনিয়োগকারীর টাকা একসঙ্গে জড়ো করে।","mutual fund সবার টাকা মিলিয়ে পেশাদারভাবে বিনিয়োগ; investment Economics English-এ আছে।","pension","insurance","deposit"},
{"বাজার, পেমেন্ট ও ঝুঁকি","portfolio — বিনিয়োগ-সমষ্টি, পোর্টফোলিও","Her ___ includes shares, bonds and savings.","portfolio","Her portfolio includes shares, bonds and savings.","তার পোর্টফোলিওতে শেয়ার, বন্ড ও সঞ্চয় আছে।","portfolio একজনের সব বিনিয়োগের সমষ্টি; কাজের নমুনার ফাইল অর্থেও portfolio হয়।","balance","budget","account"},
{"বাজার, পেমেন্ট ও ঝুঁকি","remittance — প্রবাসী আয়, রেমিট্যান্স","Workers abroad send ___ to support many families.","remittance","Workers abroad send remittance to support many families.","বিদেশে কর্মীরা অনেক পরিবারকে সাহায্য করতে রেমিট্যান্স পাঠান।","remittance বিদেশ থেকে দেশে পাঠানো টাকা; বাংলাদেশে এটা বড় আয়ের উৎস।","salary","export","tax"},
{"বাজার, পেমেন্ট ও ঝুঁকি","transaction — লেনদেন","Every ___ appears in your bank statement.","transaction","Every transaction appears in your bank statement.","প্রতিটা লেনদেন তোমার ব্যাংক বিবরণীতে দেখা যায়।","transaction একেকটা টাকা আসা-যাওয়ার ঘটনা; bank statement হিসাবের বিবরণী।","transfer","balance","receipt"},
{"বাজার, পেমেন্ট ও ঝুঁকি","fraud — জালিয়াতি, প্রতারণা","Never share your PIN; it protects you from ___.","fraud","Never share your PIN; it protects you from fraud.","কখনো PIN শেয়ার করো না; এটা তোমাকে জালিয়াতি থেকে বাঁচায়।","fraud টাকা হাতানোর প্রতারণা; সত্যিকারের ব্যাংক কখনো PIN/OTP চায় না।","fee","risk","debt"},
{"বাজার, পেমেন্ট ও ঝুঁকি","fee — ফি, সেবার খরচ","The bank charges a small ___ for the new card.","fee","The bank charges a small fee for the new card.","নতুন কার্ডের জন্য ব্যাংক ছোট একটা ফি নেয়।","fee নির্দিষ্ট সেবার জন্য নেওয়া খরচ; price জিনিসের দাম Money English-এ আছে।","price","premium","tax"}
}; }
  // v11.30.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 🏦 ‘Finance English’-এ (শব্দভাণ্ডার/টুলস থেকে) ব্যাংক ও ব্যক্তিগত অর্থের ইংরেজি শব্দ — ব্যাংক ও অ্যাকাউন্ট (bank account, savings account, deposit, withdraw, balance, cheque, debit card, branch), ঋণ, বীমা ও ভবিষ্যৎ (loan, instalment, collateral, mortgage, insurance, premium, pension, guarantor) ও বাজার, পেমেন্ট ও ঝুঁকি (stock market, bond, mutual fund, portfolio, remittance, transaction, fraud, fee) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; deposit জমা দেওয়া কিন্তু withdraw তোলা, balance হিসাবে বাকি টাকা কিন্তু balance sheet উদ্বৃত্তপত্র, cheque ব্রিটিশ বানান কিন্তু আমেরিকায় check, debit card নিজের টাকা কিন্তু credit card ধার, loan ব্যাংকের ঋণ কিন্তু debt মোট দেনা, instalment একেক কিস্তি কিন্তু premium বীমার টাকা, collateral জামানত সম্পদ কিন্তু guarantor জামিনদার মানুষ, mortgage বাড়ি-জমি বন্ধকি ঋণ কিন্তু সাধারণ loan যেকোনো ঋণ, pension অবসরের ভাতা কিন্তু salary চাকরির বেতন, bond ঋণপত্র কিন্তু share মালিকানার অংশ, portfolio সব বিনিয়োগের সমষ্টি কিন্তু balance শুধু জের, remittance বিদেশ থেকে পাঠানো টাকা, transaction একেক লেনদেন, fraud প্রতারণা — ব্যাংক কখনো PIN/OTP চায় না, fee সেবার খরচ কিন্তু price জিনিসের দাম; budget, debt, save, salary, price ‘Money & Shopping English’-এ, interest rate, investment, currency, exchange rate ‘Economics English’-এ, asset, liability, shareholder, dividend ‘Accounting / Business English’-এ এবং tax ‘Civics English’-এ আগেই আছে বলে এখানে আবার রাখা হয়নি; এটা সবচেয়ে দরকারি ২৪টাই, অর্থ-ব্যাংকের সব শব্দ নয়)\\\\n"+MarketingEnglishData.t(0), // v11.31.0: Marketing English তথ্য chain
"ব্যাংক ও ব্যক্তিগত অর্থের ইংরেজি তিন দলে শেখো: ব্যাংক ও অ্যাকাউন্ট (bank account, savings account, deposit, withdraw, balance, cheque, debit card, branch), ঋণ, বীমা ও ভবিষ্যৎ (loan, instalment, collateral, mortgage, insurance, premium, pension, guarantor) আর বাজার, পেমেন্ট ও ঝুঁকি (stock market, bond, mutual fund, portfolio, remittance, transaction, fraud, fee)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। budget, debt, salary Money & Shopping English-এ, interest rate, investment Economics English-এ আর shareholder, dividend Accounting / Business English-এ আছে — এটা ব্যাংক ও নিজের টাকার ইংরেজি। কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: deposit জমা, withdraw তোলা; ব্যাংক কখনো PIN/OTP চায় না। এটা সবচেয়ে দরকারি ২৪টাই।",
"🎉 সবগুলো ঠিক! ব্যাংক ও অর্থের শব্দ ইংরেজিতে ঠিকঠাক বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: deposit জমা কিন্তু withdraw তোলা, debit card নিজের টাকা কিন্তু credit card ধার, collateral সম্পদ কিন্তু guarantor মানুষ, instalment ঋণের কিস্তি কিন্তু premium বীমার টাকা, pension অবসরের ভাতা কিন্তু salary বেতন।",
"ব্যাংক ও অ্যাকাউন্ট",
"ঋণ, বীমা ও ভবিষ্যৎ",
"বাজার, পেমেন্ট ও ঝুঁকি",
"financeEnglishQuizBest",
"financeEnglishQuery",
"financeEnglishFilter",
"deposit, loan, insurance, pension + কুইজ",
"🏦 Finance English — ব্যাংক ও অর্থের ইংরেজি শেখো",
"Finance English শেখো ও কুইজ খেলো",
"🏦 Finance English শেখো",
"🏦 Finance English শেখো ও কুইজ খেলো",
"🏦 Finance English কুইজ — ফল ",
"  🏦 Finance English",
"🏦 ব্যাংক ও অর্থের শব্দ বাছো কুইজ — ৫ প্রশ্ন",
"Finance English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: deposit, loan, pension",
"খোঁজা ও filter ছেড়ে সব Finance English কার্ড দেখাও",
"দেখানো Finance English কার্ডের তালিকা কপি করো",
"🏦 Finance English — ",
"Finance English (",
"Finance English: ",
"Finance English",
"নোটে সেভ হয়েছে 🏦",
"finance-english-list",
"finance-english",
"english,vocabulary,finance,bank,loan,insurance,study"
  }[i];}
}
