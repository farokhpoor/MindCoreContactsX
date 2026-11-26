# نقشه راه
همه فازها در انتظار اجرا هستند.

| فاز | نسخه | عنوان | کار | Gate |
|---|---|---|---|---|
| P00 | 0.1.0 | زیرساخت | Gradle wrapper، ماژول‌ها، CI، ADR، مخزن خصوصی | clean build و lint و unit test؛ مخزن private تایید |
| P01 | 0.2.0 | مخاطبین | خواندن چند حساب، جست‌وجو، draft editor، مجوزها | داده مصنوعی چندمنبعی؛ revoke permission؛ هیچ write واقعی |
| P02 | 0.3.0 | SafeGuard | بک‌آپ رمزنگاری، بازیابی، journal، mutation محدود | wrong password، tamper، cross-device، crash recovery؛ سپس فعال‌سازی کنترل‌شده write |
| P03 | 0.4.0 | سلامت | Unicode، E.164، تشابه، گزارش | شماره مشترک و نام مشابه ادغام خودکار نشوند |
| P04 | 0.5.0 | ادغام انبوه | diff، snapshot، rollback، batch | حفظ فیلدها و تغییر خارجی؛ تست ۵۰۰۰ |
| P05 | 0.6.0 | گروه | دستی/هوشمند، tag، فیلتر | عضویت چندگانه و refresh صحیح |
| P06 | 0.7.0 | ورود/خروج | VCF CSV XLSX JSON | roundtrip فارسی، formula injection و فایل مخرب |
| P07 | 0.8.0 | پیام‌رسان | adapter و capability matrix | تست دستگاه واقعی، وضعیت handoff صحیح |
| P08 | 0.9.0 | صف پیام | قالب، preview، رضایت، یادآوری | عدم تکرار، توقف، متغیر ناقص |
| P09 | 0.10.0 | صندوق امن | DB/کلید جدا، biometric | عدم مشاهده در Provider و backup ناخواسته |
| P10 | 0.11.0 | OCR و مناسبت | OCR محلی، QR، شمسی/میلادی | بازبینی OCR، صحت تاریخ و QR |
| P11 | 0.12.0 | AI | اختیاری محلی/خارجی | عدم انتقال پیش‌فرض، رضایت، fallback |
| P12 | 0.13.0 | UI و عملکرد | RTL، dark/light، accessibility، profiling | ۵۰هزار مخاطب، اندازه‌گیری latency |
| P13 | 1.0.0 | انتشار | regression، migration، امضا، release | device matrix، SHA256، هیچ critical باز |
