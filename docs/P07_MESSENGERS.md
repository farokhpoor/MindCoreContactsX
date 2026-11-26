# P07 — Messenger Hub | v0.8.0
هدف: ارسال هدایت‌شده آفلاین و اتصال API رسمی اختیاری، بدون استخراج مخاطبین پیام‌رسان یا اتوماسیون کلیک.

## قرارداد Adapter
`capabilities()`, `validateRecipient()`, `prepare()`, `handoff()`, `dispatchOfficial()`؛ قابلیت‌ها شامل directRecipient, text, attachment, deliveryReceipt, requiresConsent. نتیجه typed: Unsupported, NotInstalled, InvalidRecipient, HandedOff, ApiAccepted, Failed, Unknown. هیچ handoff به معنی ارسال نیست.

| کانال | مسیر نسخه اولیه | محدودیت |
|---|---|---|
| WhatsApp | wa.me با شماره E.164 بدون + و متن URL-encoded | کاربر ارسال را تایید می‌کند؛ فایل از share جداگانه |
| Telegram | Android share chooser / deep link تاییدشده | انتخاب گیرنده توسط کاربر؛ Bot API فقط chat مجاز |
| Bale | ACTION_SEND در صورت وجود handler | انتخاب گیرنده دستی؛ API بازو نیازمند اعتبارسنجی |
| Eitaa/Rubika/Soroush | ACTION_SEND در صورت سازگاری | گیرنده و وضعیت ارسال نامشخص |
| SMS | ACTION_SENDTO smsto | بدون SEND_SMS |
| Email | ACTION_SENDTO mailto | بدون دسترسی به صندوق |

از URI encoding استاندارد، FileProvider با مجوز موقت خواندن و MIME دقیق استفاده شود. قابلیت‌ها در runtime بررسی شوند؛ عدم نصب و خطای ActivityNotFound مدیریت شود. هیچ شماره‌ای در URL log نشود. API رسمی دارای token محافظت‌شده، opt-in، محدودیت نرخ سرویس و ثبت receipt معتبر است؛ هزینه احتمالی سرویس مستقل از رایگان بودن اپ است. API secret سازمانی در APK تعبیه نشود؛ اتصال سرور اختیاری و خارج از هسته محلی است.

## پذیرش دستگاه واقعی
هر کانال: نصب/عدم نصب، متن فارسی و emoji، شماره نامعتبر، لغو کاربر، پیوست، بازگشت از app، انتخاب گیرنده؛ بدون ادعای delivery در handoff. نسخه اپ، دستگاه و نتیجه ثبت شود. تا آزمون عملی، بله/ایتا/روبیکا experimental و غیرفعال پیش‌فرض باشند.
