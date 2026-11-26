# P09 — صندوق امن | v0.10.0
مخاطبین محرمانه در دیتابیس رمزنگاری‌شده مستقل، نه Contacts Provider و نه cache عمومی. شناسه و جست‌وجو، عکس، یادداشت و گروه‌ها جدا. هیچ export، AI، log، notification یا messaging عمومی به داده vault دسترسی نداشته باشد. انتقال مخاطب عمومی به vault ابتدا copy و verify؛ حذف از منبع تنها با تایید جداگانه و SafeGuard، و هشدار اینکه نسخه cloud یا دیگر برنامه‌ها ممکن است باقی بماند.

کلید تصادفی دیتابیس با Android Keystore محافظت شود؛ BiometricPrompt با device credential مجاز و سیاست مشخص برای PIN اختصاصی (KDF و محدودیت تلاش). session lock هنگام background/timeout، پاک کردن داده‌های موقت تا حد امکان، FLAG_SECURE در صفحات محرمانه، جلوگیری از backup سیستم برای داده حساس، عدم ذخیره plaintext. تغییر بیومتریک/از دست رفتن کلید باید مسیر بازیابی مشخص داشته باشد. بک‌آپ vault فقط با opt-in جدا، password مستقل و فرمت authenticated. حذف رمزنگاری‌شده بهترین تلاش؛ تضمین پاک شدن همه نسخه‌ها و حافظه flash داده نشود.

پذیرش: قفل هنگام background، شکست auth، تغییر کلید، restore cross-device، عدم مشاهده در جست‌وجوی عمومی، عدم export و log، crash در انتقال. مهاجرت SQLCipher واقعی و آزمون forensic در محیط آزمایش لازم است.
