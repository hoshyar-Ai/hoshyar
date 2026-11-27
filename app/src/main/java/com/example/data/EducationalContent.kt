package com.example.data

import com.example.model.EmergencyStep
import com.example.model.FamilyChecklistQuestion
import com.example.model.LearningLesson
import com.example.model.LessonIconType
import com.example.model.ParentGuideTopic
import com.example.model.QuizOption
import com.example.model.QuizQuestion
import com.example.model.QuizQuestionType

object EducationalContent {

    // 12 micro-learning cards following strict 3-part format:
    // 1) realExample  2) shortExplanation  3) howToAvoid
    val lessons: List<LearningLesson> = listOf(
        LearningLesson(
            id = "lesson_phishing_sana",
            title = "تشخیص پیامک‌های جعلی (فیشینگ و ثنا)",
            category = "امنیت پیامکی",
            realExample = "پیامکی از شماره 0912...: «ابلاغیه ثنا دارید، کلیک کنید: adliran-sana.xyz»",
            shortExplanation = "نهادهای رسمی مثل قوه قضائیه از خطوط شخصی پیامک نمی‌فرستند و دامنه‌های .xyz یا .top تله سرقت اطلاعات بانکی هستند.",
            howToAvoid = "لینک پیامکی را باز نکنید؛ آدرس adliran.ir یا shaparak.ir را خودتان در مرورگر بنویسید.",
            iconType = LessonIconType.PHISHING_SMS
        ),
        LearningLesson(
            id = "lesson_clickbait",
            title = "تله تیترهای هیجانی و کلیک‌بیت",
            category = "روان‌شناسی خبر",
            realExample = "«فوری و شوکه‌کننده!!! تا حذف نشده همین الان برای همه بفرستید!»",
            shortExplanation = "تیترهای کلیک‌بیت با تحریک ترس یا خشم فوری، فرصت فکر کردن را از شما می‌گیرند تا بی‌معطلی روی لینک بزنید یا بازنشر کنید.",
            howToAvoid = "هر وقت تیتری بیش از حد عصبی یا نگران‌تان کرد، ۳۰ ثانیه مکث کنید و دنبال نام منبع بگردید.",
            iconType = LessonIconType.CLICKBAIT
        ),
        LearningLesson(
            id = "lesson_deepfake",
            title = "دیپ‌فیک و تصاویر/صداهای هوش مصنوعی",
            category = "سواد بصری",
            realExample = "ویدیویی از یک بازیگر که تبلیغ سایت شرط‌بندی یا سود دلاری تضمینی می‌کند.",
            shortExplanation = "هوش مصنوعی می‌تواند چهره و صدای افراد مشهور یا آشنایان را شبیه‌سازی کند، اما هنوز در جزئیات دست، پوست و هماهنگی لب‌ها خطا دارد.",
            howToAvoid = "انگشتان، بافت پوست و حرکت لب را چک کنید و در ویس‌های مشکوک حتماً تماس صوتی مستقیم بگیرید.",
            iconType = LessonIconType.DEEPFAKE_AI
        ),
        LearningLesson(
            id = "lesson_confirmation_bias",
            title = "سوگیری تأییدی (Confirmation Bias)",
            category = "خطای شناختی",
            realExample = "وقتی خبری با عقیده قبلی ما می‌خواند، بدون چک کردن منبع سریع باورش می‌کنیم.",
            shortExplanation = "مغز ما به‌طور طبیعی اطلاعاتی را که نظر قبلی‌مان را تأیید کند دوست دارد و در برابر خبرهای مخالف آن مقاومت نشان می‌دهد.",
            howToAvoid = "قبل از پذیرفتن یک خبر جذاب، از خود بپرسید: «اگر این حرف برعکس بود، باز هم با همین یک مدرک قبولش می‌کردم؟»",
            iconType = LessonIconType.CONFIRMATION_BIAS
        ),
        LearningLesson(
            id = "lesson_echo_chamber",
            title = "اتاق پژواک و الگوریتم‌ها",
            category = "شناخت الگوریتم",
            realExample = "بعد از دیدن ۲ ویدیو درباره یک شایعه، کل صفحه اکسپلور پر از همان ادعا می‌شود.",
            shortExplanation = "الگوریتم شبکه‌های اجتماعی برای نگه‌داشتن شما، فقط پست‌های هم‌جهت با سلیقه‌تان را نشان می‌دهد و توهم «همه‌جا همین را می‌گویند» می‌سازد.",
            howToAvoid = "تکرار یک حرف در اینستاگرام یا تلگرام نشانه درستی آن نیست؛ اخبار مهم را خارج از فید الگوریتمی چک کنید.",
            iconType = LessonIconType.ECHO_CHAMBER
        ),
        LearningLesson(
            id = "lesson_cognitive_warfare",
            title = "جنگ شناختی چیست؟",
            category = "سواد شناختی",
            realExample = "مجموعه پست‌ها و میم‌های هماهنگی که بی‌سروصدا نگاه ما به آینده یا یک موضوع را تغییر می‌دهند.",
            shortExplanation = "جنگ شناختی تلاشی برنامه‌ریزی‌شده برای شکل‌دادن به ذهن، ادراک و تصمیم‌های روزمره ماست؛ طوری که فکر کنیم این نظرِ کاملاً شخصی خودمان بوده است.",
            howToAvoid = "هر وقت دیدید ناگهان موج هماهنگی روی یک روایت خاص شکل گرفته، بپرسید چه کسی از این جهت‌دهی سود می‌برد.",
            iconType = LessonIconType.COGNITIVE_WARFARE
        ),
        LearningLesson(
            id = "lesson_psyops",
            title = "تکنیک‌های عملیات روانی (روان‌شناسی جمعی)",
            category = "عملیات روانی",
            realExample = "شایعه «امشب کل پمپ‌بنزین‌ها بسته می‌شود» که باعث صف‌های طولانی در شهر می‌شود.",
            shortExplanation = "در عملیات روانی از ترس جمعی، القای ناامیدی یا بزرگ‌نمایی یک اتفاق کوچک استفاده می‌کنند تا رفتار عمومی مردم را تغییر دهند.",
            howToAvoid = "بر اساس شایعه‌های هیجانی تصمیم مالی یا رفتاری نگیرید؛ صبر کنید تا خبر از مراجع رسمی تأیید شود.",
            iconType = LessonIconType.PSYOPS
        ),
        LearningLesson(
            id = "lesson_polarization",
            title = "دوقطبی‌سازی و تشدید شکاف‌ها",
            category = "مهندسی افکار",
            realExample = "پست‌هایی که جامعه را به دو دسته مطلقِ «خوب‌های کامل» و «دشمنان خائن» تقسیم می‌کنند.",
            shortExplanation = "برچسب‌زنی افراطی و منطق «یا با مایی یا بر ما» گفت‌وگو و همدلی را نابود می‌کند تا افراد به جای تحلیل منطقی، فقط تعصب بورزند.",
            howToAvoid = "از محتواهایی که به جای استدلال، توهین و دسته‌بندی «ما در برابر آن‌ها» تولید می‌کنند فاصله بگیرید.",
            iconType = LessonIconType.POLARIZATION
        ),
        LearningLesson(
            id = "lesson_distrust",
            title = "بی‌اعتمادسازی و تضعیف مرجعیت",
            category = "تخریب مرجع",
            realExample = "«همه رسانه‌ها و کارشناسان دروغ می‌گویند، فقط حرف همین کانال ناشناس درست است!»",
            shortExplanation = "تخریب هم‌زمان تمام رسانه‌ها، نهادها و متخصصان باعث می‌شود فرد در سردرگمی و بدبینی مطلق فرو برود و هر شایعه‌ای را بپذیرد.",
            howToAvoid = "نقد منصفانه را از تخریب همه‌چیز جدا کنید؛ هیچ کانال بی‌نام‌ونشانی جایگزین منابع تخصصی و قابل پیگیری نیست.",
            iconType = LessonIconType.DISTRUST
        ),
        LearningLesson(
            id = "lesson_economic_fear",
            title = "مهندسی نگرانی‌های اقتصادی و اجتماعی",
            category = "موج‌سواری خبری",
            realExample = "«فوری: از فردا یارانه و سهام عدالت همه قطع و مالیات ۳ برابر می‌شود!»",
            shortExplanation = "شایعه‌سازان روی دغدغه‌های واقعی معیشتی و گرانی موج‌سواری می‌کنند و با آمارهای جعلی و زمان‌بندی‌شده، اضطراب مالی می‌سازند.",
            howToAvoid = "خبرهای یارانه، مالیات، قیمت‌ها و قوانین را فقط از سایت رسمی نهاد مربوطه یا خبرگزاری‌های معتبر دنبال کنید.",
            iconType = LessonIconType.ECONOMIC_FEAR
        ),
        LearningLesson(
            id = "lesson_two_factor",
            title = "امنیت سایبری و حفاظت از حساب‌ها",
            category = "امنیت دیجیتال",
            realExample = "فرستادن کد ۶ رقمی پیامک برای کسی که ادعا می‌کند از پشتیبانی پیام‌رسان تماس گرفته است.",
            shortExplanation = "بدون رمز قوی و تایید دومرحله‌ای، یک کلیک اشتباه یا لو رفتن کد تایید کافیست تا تمام اطلاعات و مخاطبان شما به دست مهاجم بیفتد.",
            howToAvoid = "تایید دومرحله‌ای را در همه پیام‌رسان‌ها فعال کنید و کد تایید پیامکی را حتی به نزدیک‌ترین دوستتان ندهید.",
            iconType = LessonIconType.TWO_FACTOR_SECURITY
        ),
        LearningLesson(
            id = "lesson_source_check",
            title = "راستی‌آزمایی چندمنبعی قبل از باور",
            category = "اصل طلایی",
            realExample = "عکس سیل یا تصادف بزرگی که در فضای مجازی می‌چرخد اما مربوط به ۵ سال پیش است.",
            shortExplanation = "بسیاری از اخبار جعلی با چسباندن تاریخ امروز روی عکس‌های قدیمی ساخته می‌شوند و تنها راه کشف آن‌ها بررسی چند منبع مستقل است.",
            howToAvoid = "سه چیز را چک کنید: منبع اصلی کیست؟ تاریخ انتشار کی بوده؟ آیا حداقل دو رسانه معتبر دیگر هم تأییدش کرده‌اند؟",
            iconType = LessonIconType.SOURCE_VERIFICATION
        )
    )

    private val techniqueOptions = listOf(
        QuizOption("economic", "بزرگ‌نمایی نگرانی اقتصادی"),
        QuizOption("polarization", "دوقطبی‌سازی و تشدید شکاف"),
        QuizOption("phishing", "فیشینگ و لینک جعلی"),
        QuizOption("psyops", "عملیات روانی و ترس‌افکنی"),
        QuizOption("distrust", "بی‌اعتمادسازی و تضعیف مرجعیت"),
        QuizOption("valid", "خبر معتبر و مستند")
    )

    // 16 diverse, realistic Persian scenarios mixing Type A (REAL_OR_FAKE) & Type B (IDENTIFY_TECHNIQUE)
    val quizQuestionBank: List<QuizQuestion> = listOf(
        // --- Type A: Real vs Fake ---
        QuizQuestion(
            id = "q_rf_1",
            type = QuizQuestionType.REAL_OR_FAKE,
            scenarioType = "واقعی یا جعلی؟ • پیامک",
            prompt = "پیامکی از شماره شخصی 0912... دریافت کرده‌اید:",
            sampleContent = "«ابلاغیه قضایی سامانه ثنا صادر شد، جهت مشاهده و جلوگیری از مسدودی حساب کلیک کنید»",
            highlightCodeOrUrl = "http://adliran-sana.xyz",
            options = listOf(
                QuizOption("real", "واقعی است"),
                QuizOption("fake", "جعلی است")
            ),
            correctOptionId = "fake",
            explanation = "قوه قضائیه از شماره شخصی پیامک نمی‌فرستد و دامنه رسمی ثنا فقط adliran.ir است؛ پسوند .xyz نشانه قطعی فیشینگ است."
        ),
        QuizQuestion(
            id = "q_rf_2",
            type = QuizQuestionType.REAL_OR_FAKE,
            scenarioType = "واقعی یا جعلی؟ • پیام وایرال",
            prompt = "در گروه خانوادگی پیام زیر فوروارد شده است:",
            sampleContent = "«فوری! امشب اینترنت کل کشور به مدت یک هفته قطع می‌شود، برای همه بفرستید تا حذف نشده!»",
            options = listOf(
                QuizOption("real", "واقعی است"),
                QuizOption("fake", "جعلی است")
            ),
            correctOptionId = "fake",
            explanation = "نبود منبع رسمی، ایجاد ترس ناگهانی و اصرار به ارسال فوری («تا حذف نشده بفرستید») نشانه کلاسیک شایعه است."
        ),
        QuizQuestion(
            id = "q_rf_3",
            type = QuizQuestionType.REAL_OR_FAKE,
            scenarioType = "واقعی یا جعلی؟ • درگاه پرداخت",
            prompt = "هنگام خرید کتاب وارد صفحه پرداخت با نشانی زیر شده‌اید:",
            sampleContent = "نوار آدرس مرورگر قفل امن HTTPS و نشانی زیر را نشان می‌دهد:",
            highlightCodeOrUrl = "https://bpm.shaparak.ir/pgwchannel/startpay.mellat",
            options = listOf(
                QuizOption("real", "واقعی است"),
                QuizOption("fake", "جعلی است")
            ),
            correctOptionId = "real",
            explanation = "دامنه اصلی قبل از اولین اسلش، shaparak.ir است و با پروتکل امن HTTPS باز شده که درگاه معتبر شبکه پرداخت بانکی کشور است."
        ),
        QuizQuestion(
            id = "q_rf_4",
            type = QuizQuestionType.REAL_OR_FAKE,
            scenarioType = "واقعی یا جعلی؟ • پیام صوتی",
            prompt = "اکانت یکی از اقوام در پیام‌رسان ویسی برایتان فرستاده:",
            sampleContent = "با لحن مضطرب می‌خواهد فوری ۵ میلیون تومان کارت‌به‌کارت کنید، اما هرچه تماس تلفنی می‌گیرید جواب نمی‌دهد.",
            options = listOf(
                QuizOption("real", "واقعی است"),
                QuizOption("fake", "جعلی است")
            ),
            correctOptionId = "fake",
            explanation = "شگرد هک اکانت یا شبیه‌سازی صدا با هوش مصنوعی است! تا تماس مستقیم صوتی با شماره اصلی نگرفته‌اید پول نفرستید."
        ),
        QuizQuestion(
            id = "q_rf_5",
            type = QuizQuestionType.REAL_OR_FAKE,
            scenarioType = "واقعی یا جعلی؟ • خبر رسمی",
            prompt = "خبر زیر در فضای مجازی منتشر شده است:",
            sampleContent = "خبر به‌طور هم‌زمان در خبرگزاری رسمی صداوسیما (IRIB News) و ایرنا (IRNA) با نقل‌قول مستقیم سخنگوی رسمی وزارتخانه منتشر شده است.",
            options = listOf(
                QuizOption("real", "واقعی است"),
                QuizOption("fake", "جعلی است")
            ),
            correctOptionId = "real",
            explanation = "انتشار هم‌زمان در چند خبرگزاری رسمی و مستقل همراه با استناد به سخنگوی مشخص، نشانه خبر معتبر و قابل پیگیری است."
        ),
        QuizQuestion(
            id = "q_rf_6",
            type = QuizQuestionType.REAL_OR_FAKE,
            scenarioType = "واقعی یا جعلی؟ • تبلیغ دیپ‌فیک",
            prompt = "در اکسپلور ویدیوی زیر را می‌بینید:",
            sampleContent = "تصویر یک چهره مشهور که لینک «سود تضمینی ۵۰۰ درصدی روزانه ارز دیجیتال» را تبلیغ می‌کند و دعوت به ثبت‌نام فوری دارد.",
            options = listOf(
                QuizOption("real", "واقعی است"),
                QuizOption("fake", "جعلی است")
            ),
            correctOptionId = "fake",
            explanation = "وعده سود تضمینی ۵۰۰ درصدی با چهره سلبریتی‌ها، کلاهبرداری دیپ‌فیک با هوش مصنوعی برای سرقت سرمایه است."
        ),
        QuizQuestion(
            id = "q_rf_7",
            type = QuizQuestionType.REAL_OR_FAKE,
            scenarioType = "واقعی یا جعلی؟ • جایزه پیامکی",
            prompt = "پیامک زیر به گوشی شما آمده است:",
            sampleContent = "«تبریک! شما برنده ۵۰ میلیون تومان جایزه قرعه‌کشی همراه اول شدید؛ برای دریافت کارمزد را بپردازید»",
            highlightCodeOrUrl = "https://yun.ir/mci-prize99",
            options = listOf(
                QuizOption("real", "واقعی است"),
                QuizOption("fake", "جعلی است")
            ),
            correctOptionId = "fake",
            explanation = "درخواست پرداخت کارمزد برای دریافت جایزه‌ای که در آن شرکت نکرده‌اید به همراه لینک کوتاه‌شده، تله کلاهبرداری است."
        ),
        QuizQuestion(
            id = "q_rf_8",
            type = QuizQuestionType.REAL_OR_FAKE,
            scenarioType = "واقعی یا جعلی؟ • اطلاعیه آموزشی",
            prompt = "خبر زیر در کانال مدرسه بازنشر شده است:",
            sampleContent = "اطلاعیه رسمی وزارت آموزش و پرورش درباره زمان ثبت‌نام امتحانات نهایی با لینک مستقیم به دامنه رسمی medu.ir و تاریخ دقیق.",
            highlightCodeOrUrl = "https://www.medu.ir",
            options = listOf(
                QuizOption("real", "واقعی است"),
                QuizOption("fake", "جعلی است")
            ),
            correctOptionId = "real",
            explanation = "استناد به اطلاعیه رسمی و ارجاع مستقیم به دامنه معتبر medu.ir بدون فشار روانی یا درخواست پرداخت، نشانه صحت خبر است."
        ),

        // --- Type B: Identify the Cognitive / Cyber Technique ---
        QuizQuestion(
            id = "q_tech_1",
            type = QuizQuestionType.IDENTIFY_TECHNIQUE,
            scenarioType = "تشخیص ترفند • پیام معیشتی",
            prompt = "این پیام از چه ترفندی استفاده کرده؟",
            sampleContent = "«آمار محرمانه نشان می‌دهد از هفته آینده یارانه کل مردم قطع و قیمت نان ۱۰ برابر می‌شود؛ فقط خودتان را نجات دهید!»",
            options = listOf(
                techniqueOptions[0],
                techniqueOptions[1],
                techniqueOptions[2],
                techniqueOptions[5]
            ),
            correctOptionId = "economic",
            explanation = "این پیام با آمار جعلی «محرمانه» روی نگرانی معیشتی و گرانی موج‌سواری می‌کند تا اضطراب اقتصادی ایجاد کند."
        ),
        QuizQuestion(
            id = "q_tech_2",
            type = QuizQuestionType.IDENTIFY_TECHNIQUE,
            scenarioType = "تشخیص ترفند • پست شبکه‌های اجتماعی",
            prompt = "این پیام از چه ترفندی استفاده کرده؟",
            sampleContent = "«هرکس نظرش با ما فرق دارد یا جاهل است یا دشمن! دیگر هیچ گفت‌وگویی با این گروه بی‌فایده است؛ یا سمت ما بایستید یا طرف مقابل!»",
            options = listOf(
                techniqueOptions[1],
                techniqueOptions[2],
                techniqueOptions[0],
                techniqueOptions[5]
            ),
            correctOptionId = "polarization",
            explanation = "تقسیم کردن مردم به دو قطب متخاصم «ما در برابر آن‌ها» و حذف امکان گفت‌وگو، دقیقاً تکنیک دوقطبی‌سازی و تشدید شکاف‌هاست."
        ),
        QuizQuestion(
            id = "q_tech_3",
            type = QuizQuestionType.IDENTIFY_TECHNIQUE,
            scenarioType = "تشخیص ترفند • پیامک سهام عدالت",
            prompt = "این پیام از چه ترفندی استفاده کرده؟",
            sampleContent = "«سود جدید سهام عدالت واریز شد؛ جهت ثبت شماره شبا و جلوگیری از حذف سهمیه وارد شوید: sahamedalat-check.top»",
            highlightCodeOrUrl = "http://sahamedalat-check.top",
            options = listOf(
                techniqueOptions[2],
                techniqueOptions[1],
                techniqueOptions[4],
                techniqueOptions[5]
            ),
            correctOptionId = "phishing",
            explanation = "استفاده از کلیدواژه سهام عدالت و هدایت کاربر به دامنه غیررسمی .top برای گرفتن اطلاعات کارت و شبا، فیشینگ و لینک جعلی است."
        ),
        QuizQuestion(
            id = "q_tech_4",
            type = QuizQuestionType.IDENTIFY_TECHNIQUE,
            scenarioType = "تشخیص ترفند • شایعه بحرانی",
            prompt = "این پیام از چه ترفندی استفاده کرده؟",
            sampleContent = "«هشدار بسیار فوری: امشب زلزله بزرگ یا قطع کامل برق و آب در پیش است! سریع انبار کنید و برای تمام گروه‌ها بفرستید!»",
            options = listOf(
                techniqueOptions[3],
                techniqueOptions[2],
                techniqueOptions[5],
                techniqueOptions[1]
            ),
            correctOptionId = "psyops",
            explanation = "ساختن ترس جمعی با هشدار آخرالزمانی بدون منبع، یک عملیات روانی کلاسیک برای ایجاد هراس و هجوم هیجانی مردم است."
        ),
        QuizQuestion(
            id = "q_tech_5",
            type = QuizQuestionType.IDENTIFY_TECHNIQUE,
            scenarioType = "تشخیص ترفند • کانال ناشناس",
            prompt = "این پیام از چه ترفندی استفاده کرده؟",
            sampleContent = "«تمام خبرگزاری‌ها، پزشکان، کارشناسان و پژوهش‌ها بدون استثنا دروغ می‌گویند! فقط به همین کانال بی‌نام اعتماد کنید!»",
            options = listOf(
                techniqueOptions[4],
                techniqueOptions[2],
                techniqueOptions[0],
                techniqueOptions[5]
            ),
            correctOptionId = "distrust",
            explanation = "تخریب هم‌زمان همه مراجع علمی و خبری برای منزوی کردن مخاطب و هدایت او به بی‌اعتمادی مطلق، ترفند تضعیف مرجعیت است."
        ),
        QuizQuestion(
            id = "q_tech_6",
            type = QuizQuestionType.IDENTIFY_TECHNIQUE,
            scenarioType = "تشخیص ترفند • خبر علمی مستند",
            prompt = "این پیام از چه ترفندی استفاده کرده؟",
            sampleContent = "«سازمان هواشناسی در اطلاعیه رسمی وب‌سایت irimo.ir اعلام کرد از فردا سامانه بارشی وارد غرب کشور می‌شود و دمای هوا کاهش می‌یابد.»",
            highlightCodeOrUrl = "https://www.irimo.ir",
            options = listOf(
                techniqueOptions[5],
                techniqueOptions[3],
                techniqueOptions[2],
                techniqueOptions[1]
            ),
            correctOptionId = "valid",
            explanation = "این پیام لحن آرام، منبع مشخص دولتی (.ir) و اطلاع‌رسانی دقیق دارد و هیچ ترفند فریب یا هیجان‌سازی در آن نیست."
        ),
        QuizQuestion(
            id = "q_tech_7",
            type = QuizQuestionType.IDENTIFY_TECHNIQUE,
            scenarioType = "تشخیص ترفند • شایعه بانکی",
            prompt = "این پیام از چه ترفندی استفاده کرده؟",
            sampleContent = "«شنیدم از فردا حساب‌های بانکی زیر ۵۰ میلیون تومان مسدود و پول‌ها بلوکه می‌شود؛ تا دیر نشده کل پولتان را نقد کنید!»",
            options = listOf(
                techniqueOptions[0],
                techniqueOptions[4],
                techniqueOptions[2],
                techniqueOptions[5]
            ),
            correctOptionId = "economic",
            explanation = "پخش شایعه بی‌اساس درباره مسدودی سپرده‌ها، نمونه‌ای از مهندسی نگرانی اقتصادی و ترغیب به تصمیم هیجانی مالی است."
        ),
        QuizQuestion(
            id = "q_tech_8",
            type = QuizQuestionType.IDENTIFY_TECHNIQUE,
            scenarioType = "تشخیص ترفند • پیام تهدید حساب",
            prompt = "این پیام از چه ترفندی استفاده کرده؟",
            sampleContent = "«مشتری گرامی، سیم‌کارت شما به دلیل نقص احراز هویت تا ۲ ساعت دیگر سلب امتیاز می‌شود؛ فوراً تایید کنید: irancell-auth.xyz»",
            highlightCodeOrUrl = "http://irancell-auth.xyz",
            options = listOf(
                techniqueOptions[2],
                techniqueOptions[1],
                techniqueOptions[4],
                techniqueOptions[5]
            ),
            correctOptionId = "phishing",
            explanation = "جعل نام اپراتور با پسوند .xyz و ضرب‌الاجل ۲ ساعته برای سرقت اطلاعات ورود، یک حمله فیشینگ کلاسیک است."
        )
    )

    val allBadges: List<Pair<String, String>> = listOf(
        "کارآگاه سایبری" to "کسب حداقل ۴۰ امتیاز",
        "سپر خانواده" to "کسب حداقل ۶۰ امتیاز در یک دور",
        "استاد راستی‌آزمایی" to "کسب حداقل ۸۰ امتیاز در یک دور"
    )

    val familyChecklistQuestions: List<FamilyChecklistQuestion> = listOf(
        FamilyChecklistQuestion(
            id = "fq1",
            question = "منبع و مرجع",
            helperTip = "آیا این خبر یا پیام منبع مشخص و قابل راستی‌آزمایی دارد یا بی‌نام و نشان است؟"
        ),
        FamilyChecklistQuestion(
            id = "fq2",
            question = "هدف هیجانی",
            helperTip = "آیا می‌خواهد با ترس، خشم، نگرانی اقتصادی یا «همین الان بفرست!» مرا وادار به واکنش عجولانه کند؟"
        ),
        FamilyChecklistQuestion(
            id = "fq3",
            question = "زمان و مکان واقعی",
            helperTip = "آیا این ویدئو، تصویر یا خبر واقعاً مربوط به همین زمان و مکان است یا قدیمی/خارج از متن بازنشر شده؟"
        ),
        FamilyChecklistQuestion(
            id = "fq4",
            question = "تأثیر بر دیگران",
            helperTip = "اگر این را در گروه خانوادگی یا دوستانه بفرستم، ممکن است باعث نگرانی بی‌مورد، تهمت یا دوقطبی‌سازی شود؟"
        ),
        FamilyChecklistQuestion(
            id = "fq5",
            question = "اطمینان از درستی",
            helperTip = "آیا آن را با حداقل یک منبع معتبر دیگر هم سنجیده‌ام؟"
        )
    )

    val parentGuideTopics: List<ParentGuideTopic> = listOf(
        ParentGuideTopic(
            id = "pg_teammate",
            title = "به‌جای کنترل پلیسی، «هم‌تیمی» باش",
            tag = "اعتماد و هم‌دلی",
            summary = "از نوجوان بپرس در فضای مجازی چه چیزهایی توجه‌اش را جلب می‌کند یا آزارش می‌دهد، به‌جای بازرسی مداوم گوشی.",
            actionableTips = listOf(
                "با کنجکاوی صمیمی درباره پیج‌ها، بازی‌ها و کانال‌های مورد علاقه‌اش گفت‌وگو کنید تا حس قضاوت شدن نگیرد.",
                "قوانین زمان استفاده از گوشی را با مشارکت خود نوجوان و برای همه اعضای خانواده توافق کنید."
            )
        ),
        ParentGuideTopic(
            id = "pg_rumors_psyops",
            title = "صحبت درباره شایعه، دوقطبی‌سازی و تله‌های روانی",
            tag = "سواد شناختی",
            summary = "به زبان ساده توضیح دهید چطور شبکه‌های اجتماعی برای جلب توجه طراحی شده‌اند تا بدون قضاوت تند، خودش تحلیل کند.",
            actionableTips = listOf(
                "وقتی پست جنجالی یا شایعه‌ای می‌بینید، کنار هم بررسی کنید که چرا این پیام می‌خواهد مخاطب را عصبانی یا نگران کند.",
                "اجازه دهید نوجوان خودش به عنوان «کارآگاه رسانه‌ای خانه» منابع خبرهای مشکوک خانوادگی را چک کند."
            )
        ),
        ParentGuideTopic(
            id = "pg_privacy_footprint",
            title = "حریم خصوصی و ردپای دیجیتال",
            tag = "امنیت شخصی",
            summary = "درباره اینکه عکس‌ها، موقعیت مکانی و حرف‌ها در فضای مجازی ماندگارند و روی امنیت و آینده اثر می‌گذارند، گفت‌وگوی دوطرفه داشته باشید.",
            actionableTips = listOf(
                "همراه هم تنظیمات حریم خصوصی پیام‌رسان‌ها و شبکه‌های اجتماعی را طوری ببندید که اطلاعات شخصی در دسترس غریبه‌ها نباشد.",
                "توافق کنید عکس مدارک، کارت بانکی، اطلاعات مدرسه و لوکیشن زنده هیچ‌وقت در گروه‌ها یا چت‌های عمومی فرستاده نشود."
            )
        ),
        ParentGuideTopic(
            id = "pg_no_blame",
            title = "قانون «بدون سرزنش در خطاها»",
            tag = "امنیت روانی",
            summary = "به نوجوان اطمینان دهید اگر اشتباهی کرد، روی لینک مشکوکی زد یا پیام آزاردهنده‌ای دید، اول به شما بگوید تا با هم حلش کنید.",
            actionableTips = listOf(
                "قول بدهید در لحظه بروز مشکل، گوشی را به عنوان تنبیه نمی‌گیرید؛ چون ترس از تنبیه باعث پنهان‌کاری می‌شود.",
                "در برخورد با مزاحمت سایبری، اول آرامش بدهید، از پیام‌ها اسکرین‌شات بگیرید و حساب مزاحم را مسدود و گزارش کنید."
            )
        )
    )

    val emergencySteps: List<EmergencyStep> = listOf(
        EmergencyStep(
            number = 1,
            title = "قطع ارتباط فوری",
            detail = "در صورت شک به بدافزار یا لینک مشکوک، اینترنت را قطع کنید یا گوشی را در حالت پرواز قرار دهید."
        ),
        EmergencyStep(
            number = 2,
            title = "عدم پرداخت یا ارسال اطلاعات",
            detail = "هرگز رمز دوم، رمز یکبارمصرف (OTP)، اطلاعات کارت یا کد تایید را در صفحات ناشناس وارد نکنید."
        ),
        EmergencyStep(
            number = 3,
            title = "تغییر رمز و فعال‌سازی تایید دوعاملی",
            detail = "رمز حساب‌ها را فوراً عوض کنید و نشست‌های فعال (Active Sessions) را بررسی و پاکسازی نمایید."
        ),
        EmergencyStep(
            number = 4,
            title = "مراجعه به مرجع معتبر",
            detail = "برای مشکلات حساب بانکی با پشتیبانی بانک تماس بگیرید و برای جرایم و تهدیدات سایبری از مسیرهای رسمی پلیس فتا (مانند خط ۰۹۶۳۸۰ یا درگاه رسمی) اقدام کنید."
        )
    )
}
