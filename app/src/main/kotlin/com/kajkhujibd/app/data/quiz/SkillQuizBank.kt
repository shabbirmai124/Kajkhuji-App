package com.kajkhujibd.app.data.quiz

import com.kajkhujibd.shared.model.SkillQuizDto
import com.kajkhujibd.shared.model.SkillQuizQuestionDto

/**
 * Bundled 5-Minute Verified Skill Assessment Curriculum across 5 practical Bangladesh career domains.
 * Passing >= 80% awards a permanent Verified Skill Badge saved to Firestore; failing triggers a 30-day cooldown.
 */
object SkillQuizBank {
    val quizzes: List<SkillQuizDto> = listOf(
        SkillQuizDto(
            slug = "workplace-english",
            titleEn = "Workplace English Communication",
            titleBn = "কর্মক্ষেত্রের ইংরেজি যোগাযোগ",
            descriptionEn = "Professional emails, client calls, and concise workplace clarity.",
            descriptionBn = "পেশাদার ইমেইল, ক্লায়েন্ট কল এবং স্পষ্ট কর্মক্ষেত্র যোগাযোগ।",
            durationSeconds = 300,
            passingScorePercent = 80,
            questions = listOf(
                SkillQuizQuestionDto(
                    "en1",
                    "Which opening is most professional when emailing a hiring manager?",
                    "নিয়োগকর্তাকে ইমেইল করার সময় কোন সম্বোধনটি সবচেয়ে পেশাদার?",
                    listOf("Hey bro, check my CV", "Dear Hiring Manager,", "Yo sir please see", "Hi there buddy,"),
                    listOf("Hey bro, check my CV", "Dear Hiring Manager,", "Yo sir please see", "Hi there buddy,"),
                    1
                ),
                SkillQuizQuestionDto(
                    "en2",
                    "Choose the grammatically correct sentence:",
                    "ব্যাকরণগতভাবে সঠিক বাক্যটি নির্বাচন করুন:",
                    listOf("She don't have the report.", "She hasn't received the report yet.", "She no receive report.", "She didn't received the report."),
                    listOf("She don't have the report.", "She hasn't received the report yet.", "She no receive report.", "She didn't received the report."),
                    1
                ),
                SkillQuizQuestionDto(
                    "en3",
                    "What does 'EOD' mean in corporate scheduling?",
                    "কর্পোরেট সময়সূচীতে 'EOD' বলতে কী বোঝায়?",
                    listOf("Every Other Day", "End of Day", "Estimate of Delivery", "External Office Desk"),
                    listOf("প্রতি দ্বিতীয় দিন", "কর্মদিবস শেষ হওয়ার আগে (End of Day)", "ডেলিভারির আনুমানিক সময়", "বাহ্যিক অফিস ডেস্ক"),
                    1
                ),
                SkillQuizQuestionDto(
                    "en4",
                    "How should you politely ask for an interview reschedule?",
                    "ইন্টারভিউয়ের সময় পরিবর্তনের জন্য ভদ্রভাবে কীভাবে অনুরোধ করবেন?",
                    listOf("Change my time now.", "Could we kindly reschedule to Thursday afternoon due to a conflict?", "I won't come today.", "Call me whenever you are free."),
                    listOf("এখনই আমার সময় বদলে দিন।", "একটি জরুরি কাজের কারণে আমরা কি বৃহস্পতিবার বিকেলে সময় পরিবর্তন করতে পারি?", "আমি আজ আসব না।", "যখন ফ্রি থাকবেন কল দেবেন।"),
                    1
                ),
                SkillQuizQuestionDto(
                    "en5",
                    "Which phrase best closes a formal business email?",
                    "একটি আনুষ্ঠানিক ব্যবসায়িক ইমেইল শেষ করার সেরা উপায় কোনটি?",
                    listOf("Best regards,", "See ya!", "Later,", "Bye bye,"),
                    listOf("Best regards,", "See ya!", "Later,", "Bye bye,"),
                    0
                )
            )
        ),
        SkillQuizDto(
            slug = "spreadsheet-office",
            titleEn = "Spreadsheet & Office Operations",
            titleBn = "স্প্রেডশিট ও অফিস অপারেশনস",
            descriptionEn = "Formulas, pivot summaries, inventory tracking, and clean data hygiene.",
            descriptionBn = "এক্সেল ফর্মুলা, ইনভেন্টরি ট্র্যাকিং এবং নির্ভুল ডাটা ব্যবস্থাপনা।",
            durationSeconds = 300,
            passingScorePercent = 80,
            questions = listOf(
                SkillQuizQuestionDto(
                    "ex1",
                    "Which formula adds all numeric values from cell B2 through B20?",
                    "সেল B2 থেকে B20 পর্যন্ত সব সংখ্যা যোগ করার সঠিক ফর্মুলা কোনটি?",
                    listOf("=ADD(B2:B20)", "=SUM(B2:B20)", "=TOTAL(B2-B20)", "=COUNT(B2:B20)"),
                    listOf("=ADD(B2:B20)", "=SUM(B2:B20)", "=TOTAL(B2-B20)", "=COUNT(B2:B20)"),
                    1
                ),
                SkillQuizQuestionDto(
                    "ex2",
                    "What does VLOOKUP / XLOOKUP primarily do?",
                    "VLOOKUP বা XLOOKUP ফর্মুলার মূল কাজ কী?",
                    listOf("Formats font color", "Finds matching data from another table column", "Deletes duplicate rows", "Prints the workbook"),
                    listOf("ফন্টের রঙ পরিবর্তন করে", "অন্য টেবিল বা কলাম থেকে মিল থাকা তথ্য খুঁজে বের করে", "ডুপ্লিকেট সারি মুছে ফেলে", "ওয়ার্কবুক প্রিন্ট করে"),
                    1
                ),
                SkillQuizQuestionDto(
                    "ex3",
                    "How do you lock a cell reference (absolute reference) when copying formulas?",
                    "ফর্মুলা কপি করার সময় একটি সেল রেফারেন্স স্থির (লক) রাখতে কী ব্যবহার করা হয়?",
                    listOf("#A#1", "@A@1", "\$A\$1", "%A%1"),
                    listOf("#A#1", "@A@1", "\$A\$1", "%A%1"),
                    2
                ),
                SkillQuizQuestionDto(
                    "ex4",
                    "Which feature summarizes thousands of sales rows by district in seconds?",
                    "কোন ফিচার ব্যবহার করে হাজার হাজার বিক্রয়ের তথ্য জেলা অনুযায়ী কয়েক সেকেন্ডে সারাংশ করা যায়?",
                    listOf("WordArt", "Pivot Table", "Spell Check", "Page Break"),
                    listOf("ওয়ার্ডআর্ট", "পিভট টেবিল (Pivot Table)", "স্পেল চেক", "পেজ ব্রেক"),
                    1
                ),
                SkillQuizQuestionDto(
                    "ex5",
                    "What does =IF(C2>=80, \"Pass\", \"Retry\") return when C2 is 85?",
                    "C2 এর মান 85 হলে =IF(C2>=80, \"Pass\", \"Retry\") কী ফলাফল দেবে?",
                    listOf("Retry", "85", "Pass", "#ERROR"),
                    listOf("Retry", "85", "Pass", "#ERROR"),
                    2
                )
            )
        ),
        SkillQuizDto(
            slug = "retail-cash-care",
            titleEn = "Retail Cash Handling & Customer Care",
            titleBn = "রিটেল ক্যাশ ও কাস্টমার সার্ভিস",
            descriptionEn = "POS accuracy, bKash/Nagad reconciliation, and courteous showroom service.",
            descriptionBn = "পিওএস বিলিং, বিকাশ/নগদ হিসাব এবং আন্তরিক ক্রেতা সেবা।",
            durationSeconds = 300,
            passingScorePercent = 80,
            questions = listOf(
                SkillQuizQuestionDto(
                    "rc1",
                    "A customer's bill is ৳1,340 and they pay with a ৳2,000 note. Exact change?",
                    "একজন ক্রেতার বিল ১,৩৪০ টাকা এবং তিনি ২,০০০ টাকার নোট দিলেন। সঠিক ফেরত কত?",
                    listOf("৳560", "৳660", "৳760", "৳640"),
                    listOf("৫৬০ টাকা", "৬৬০ টাকা", "৭৬০ টাকা", "৬৪০ টাকা"),
                    1
                ),
                SkillQuizQuestionDto(
                    "rc2",
                    "Before handing over products for a bKash merchant payment, what must you verify?",
                    "বিকাশ মার্চেন্ট পেমেন্টের পর পণ্য দেওয়ার আগে কী যাচাই করা বাধ্যতামূলক?",
                    listOf("Only a screenshot", "Official merchant SMS / app confirmation with matching TrxID and exact amount", "Customer's verbal assurance", "Nothing if the queue is long"),
                    listOf("শুধুমাত্র স্ক্রিনশট", "মার্চেন্ট এসএমএস বা অ্যাপে সঠিক TrxID এবং টাকার পরিমাণ নিশ্চিত করা", "ক্রেতার মৌখিক কথা", "ভিড় থাকলে যাচাইয়ের দরকার নেই"),
                    1
                ),
                SkillQuizQuestionDto(
                    "rc3",
                    "How should you respond when a shopper is upset about an out-of-stock item?",
                    "পছন্দের পণ্য স্টকে না থাকায় ক্রেতা অসন্তুষ্ট হলে আপনার করণীয় কী?",
                    listOf("Ignore them", "Apologize politely, suggest a close alternative, or check nearby branch stock", "Argue about supply chain", "Ask them to leave"),
                    listOf("তাদের এড়িয়ে চলা", "বিনীতভাবে দুঃখ প্রকাশ করে বিকল্প পণ্য দেখানো বা অন্য শাখায় খোঁজ নেওয়া", "সাপ্লাই চেইন নিয়ে তর্ক করা", "তাদের চলে যেতে বলা"),
                    1
                ),
                SkillQuizQuestionDto(
                    "rc4",
                    "When closing a cash drawer at shift end, what is the golden rule?",
                    "শিফট শেষে ক্যাশ ড্রয়ার বন্ধ করার সময় সবচেয়ে গুরুত্বপূর্ণ নিয়ম কী?",
                    listOf("Estimate cash roughly", "Count cash + card + MFS slips and match against POS Z-report", "Leave money unlocked overnight", "Mix personal wallet cash with register"),
                    listOf("আনুমানিক হিসাব রাখা", "নগদ টাকা, কার্ড ও এমএফএস স্লিপ গুনে পিওএস রিপোর্টের সাথে মিলিয়ে নেওয়া", "ড্রয়ার খোলা রাখা", "ব্যক্তিগত টাকার সাথে মেশানো"),
                    1
                ),
                SkillQuizQuestionDto(
                    "rc5",
                    "If a product has 10% discount on ৳1,500 MRP, what is the payable amount?",
                    "১,৫০০ টাকা মূল্যের পণ্যে ১০% ছাড় দিলে প্রদেয় মূল্য কত?",
                    listOf("৳1,350", "৳1,400", "৳1,300", "৳1,450"),
                    listOf("১,৩৫০ টাকা", "১,৪০০ টাকা", "১,৩০০ টাকা", "১,৪৫০ টাকা"),
                    0
                )
            )
        ),
        SkillQuizDto(
            slug = "accounting-vat-basics",
            titleEn = "Accounting & Bangladesh VAT Basics",
            titleBn = "অ্যাকাউন্টিং ও বাংলাদেশ ভ্যাট বেসিকস",
            descriptionEn = "Double-entry bookkeeping, balance sheet equations, and Mushak/VAT compliance.",
            descriptionBn = "ডাবল-এন্ট্রি হিসাববিজ্ঞান, ব্যালেন্স শিট ও ভ্যাট/মূসক ধারণা।",
            durationSeconds = 300,
            passingScorePercent = 80,
            questions = listOf(
                SkillQuizQuestionDto(
                    "ac1",
                    "What is the fundamental accounting equation?",
                    "হিসাববিজ্ঞানের মৌলিক সমীকরণ কোনটি?",
                    listOf("Assets = Liabilities + Equity", "Assets = Revenue - Expenses", "Profit = Cash + Bank", "Equity = Assets + Liabilities"),
                    listOf("সম্পদ = দায় + মালিকানাস্বত্ব (Assets = Liabilities + Equity)", "সম্পদ = আয় - ব্যয়", "মুনাফা = নগদ + ব্যাংক", "মালিকানাস্বত্ব = সম্পদ + দায়"),
                    0
                ),
                SkillQuizQuestionDto(
                    "ac2",
                    "In Bangladesh, what is the standard VAT invoice form number (Mushak)?",
                    "বাংলাদেশে স্ট্যান্ডার্ড ভ্যাট চালান ফর্ম (মূসক) নম্বর কত?",
                    listOf("Mushak 6.3", "Mushak 1.1", "Mushak 9.9", "Mushak 2.0"),
                    listOf("মূসক ৬.৩ (Mushak 6.3)", "মূসক ১.১", "মূসক ৯.৯", "মূসক ২.০"),
                    0
                ),
                SkillQuizQuestionDto(
                    "ac3",
                    "Paying office rent of ৳30,000 in cash affects accounts how?",
                    "নগদ ৩০,০০০ টাকা অফিস ভাড়া প্রদান করলে হিসাবে কী প্রভাব পড়ে?",
                    listOf("Debit Rent Expense, Credit Cash", "Debit Cash, Credit Rent Expense", "Debit Capital, Credit Rent", "Credit Cash, Credit Rent"),
                    listOf("ভাড়া খরচ ডেবিট, নগদান ক্রেডিট", "নগদান ডেবিট, ভাড়া খরচ ক্রেডিট", "মূলধন ডেবিট, ভাড়া ক্রেডিট", "নগদান ক্রেডিট, ভাড়া ক্রেডিট"),
                    0
                ),
                SkillQuizQuestionDto(
                    "ac4",
                    "Which financial statement shows revenues and expenses over a period?",
                    "কোন আর্থিক বিবরণীতে একটি নির্দিষ্ট সময়ের আয় ও ব্যয় দেখানো হয়?",
                    listOf("Income Statement (Profit & Loss)", "Balance Sheet", "Trial Balance only", "Bank Slip"),
                    listOf("আয় বিবরণী (Income Statement / Profit & Loss)", "আর্থিক অবস্থার বিবরণী", "রেওয়ামিল", "ব্যাংক স্লিপ"),
                    0
                ),
                SkillQuizQuestionDto(
                    "ac5",
                    "How many digits does a standard Bangladesh NBR e-TIN have?",
                    "বাংলাদেশের এনবিআর ই-টিন (e-TIN) নম্বর কত সংখ্যার হয়?",
                    listOf("8 digits", "10 digits", "12 digits", "16 digits"),
                    listOf("৮ সংখ্যার", "১০ সংখ্যার", "১২ সংখ্যার", "১৬ সংখ্যার"),
                    2
                )
            )
        ),
        SkillQuizDto(
            slug = "software-analytical-logic",
            titleEn = "Software & Analytical Logic",
            titleBn = "সফটওয়্যার ও বিশ্লেষণাত্মক যুক্তি",
            descriptionEn = "Algorithms, HTTP APIs, SQL databases, and cybersecurity hygiene.",
            descriptionBn = "অ্যালগরিদম, এপিআই, এসকিউএল ডাটাবেস ও সাইবার নিরাপত্তা।",
            durationSeconds = 300,
            passingScorePercent = 80,
            questions = listOf(
                SkillQuizQuestionDto(
                    "sw1",
                    "Which HTTP status code indicates an authenticated user lacks permission (Forbidden)?",
                    "অনুমতিহীন অ্যাক্সেস (Forbidden) বোঝাতে কোন HTTP স্ট্যাটাস কোড ব্যবহৃত হয়?",
                    listOf("200 OK", "401 Unauthorized", "403 Forbidden", "502 Bad Gateway"),
                    listOf("200 OK", "401 Unauthorized", "403 Forbidden", "502 Bad Gateway"),
                    2
                ),
                SkillQuizQuestionDto(
                    "sw2",
                    "What is the time complexity of Binary Search on a sorted array of N items?",
                    "সাজানো অ্যারেতে বাইনারি সার্চের টাইম কমপ্লেক্সিটি কত?",
                    listOf("O(N²)", "O(N)", "O(log N)", "O(1)"),
                    listOf("O(N²)", "O(N)", "O(log N)", "O(1)"),
                    2
                ),
                SkillQuizQuestionDto(
                    "sw3",
                    "How do you prevent SQL Injection in backend queries?",
                    "ব্যাকএন্ড কোয়েরিতে SQL ইনজেকশন প্রতিরোধের সঠিক উপায় কী?",
                    listOf("String concatenation", "Parameterized queries / Prepared statements", "Hiding table names", "Using GET instead of POST"),
                    listOf("স্ট্রিং যোগ করে কোয়েরি লেখা", "প্যারামিটারাইজড কোয়েরি বা প্রিপেয়ার্ড স্টেটমেন্ট ব্যবহার করা", "টেবিলের নাম লুকানো", "POST এর বদলে GET ব্যবহার"),
                    1
                ),
                SkillQuizQuestionDto(
                    "sw4",
                    "In End-to-End Encryption (E2EE), who holds the private decryption keys?",
                    "এন্ড-টু-এন্ড এনক্রিপশনে (E2EE) ডিক্রিপশন প্রাইভেট কী কার কাছে থাকে?",
                    listOf("The cloud server database", "Only the end users' devices", "The telecom SMS gateway", "Public search engines"),
                    listOf("ক্লাউড সার্ভার ডাটাবেসে", "শুধুমাত্র ব্যবহারকারীদের নিজস্ব ডিভাইসে", "টেলিকম এসএমএস গেটওয়েতে", "পাবলিক সার্চ ইঞ্জিনে"),
                    1
                ),
                SkillQuizQuestionDto(
                    "sw5",
                    "Which database constraint guarantees a user cannot apply twice to the same job?",
                    "কোন ডাটাবেস কনস্ট্রেইন্ট নিশ্চিত করে যে একজন প্রার্থী একই চাকরিতে দুবার আবেদন করতে পারবে না?",
                    listOf("UNIQUE(job_id, seeker_id)", "ORDER BY created_at", "LIKE '%job%'", "DEFAULT NULL"),
                    listOf("UNIQUE(job_id, seeker_id)", "ORDER BY created_at", "LIKE '%job%'", "DEFAULT NULL"),
                    0
                )
            )
        )
    )
}
