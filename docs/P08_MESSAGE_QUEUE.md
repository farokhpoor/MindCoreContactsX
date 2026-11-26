# P08 — قالب و صف پیام | v0.9.0
قالب با allowlist متغیرهای first_name,last_name,title,company,occasion؛ parser بدون eval، escape و محدودیت طول؛ متغیر ناشناخته یا خالی مانع تایید یا نیازمند جایگزین صریح است. پیش‌نمایش تک‌تک گیرندگان، کانال، متن و پیوست قبل از تایید. مخاطب مشترک در چند گروه با هویت کانال deduplicate شود؛ شماره مشترک نیازمند بررسی.

ماشین وضعیت هر گیرنده: DRAFT → APPROVED → QUEUED → HANDOFF_STARTED → HANDED_OFF / UNKNOWN / FAILED؛ برای API: QUEUED → API_PENDING → API_ACCEPTED → DELIVERED / READ فقط با receipt معتبر. CANCELLED قبل از ارسال؛ لغو پیام ارسال‌شده تضمین ندارد. در timeout مبهم ارسال مجدد خودکار ممنوع؛ بررسی کاربر یا idempotency رسمی. وضعیت handoff از بازگشت Activity استنباط نشود. تایید دستی جداگانه از receipt.

تایید به hash از متن رندرشده، هویت گیرنده و پیوست bind شود؛ تغییر مخاطب یا قالب پس از تایید نیازمند تایید دوباره. صف persistent با unique job+channel identity، claim اتمیک، journal و lease؛ crash در dispatch مبهم به UNKNOWN. WorkManager فقط یادآوری یا API مجاز، هیچ بازکردن اجباری Activity از پس‌زمینه. زمان UTC و timezone ثبت شود؛ موعد دقیق تضمین نیست. توقف صف قبل از گیرنده بعدی؛ منع ارسال ناخواسته و احترام به لغو رضایت. ارسال تجاری صرفا opt-in و مطابق مقررات کانال.

پذیرش: متغیر ناقص، گروه‌های همپوشان، تغییر گیرنده، لغو، process death، timeout، retry، رد رضایت و receipt جعلی. صفحات: انتخاب کانال، انتخاب گیرنده، composer، preview، queue، history. وضعیت ناشناخته واضح نمایش داده شود.
