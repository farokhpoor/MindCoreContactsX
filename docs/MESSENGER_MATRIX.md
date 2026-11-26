# ماتریس پیام‌رسان‌ها — طراحی، نه تست عملی
| کانال | نسخه اولیه | پیشرفته | محدودیت |
|---|---|---|---|
| WhatsApp | click-to-chat | Business API رسمی | تایید کاربر یا شرایط رسمی/رضایت |
| Telegram | deep link/share | Bot API | ربات نمی‌تواند به شماره دلخواه پیام آغاز کند |
| Bale | Share Intent در صورت پشتیبانی | API رسمی پس از تایید | روی دستگاه واقعی بررسی شود |
| Eitaa / Rubika / Soroush | Share Intent در صورت پشتیبانی | بعد از تایید مستندات | انتخاب گیرنده ممکن است دستی باشد |
| SMS | ACTION_SENDTO | خارج از MVP | بدون SEND_SMS |
| Email | ACTION_SENDTO | API اختیاری | تایید کاربر |
Adapter: availability, capabilities, validateRecipient, prepare, dispatch. وضعیت DRAFT→APPROVED→QUEUED→HANDED_OFF یا API_ACCEPTED؛ فقط با رسید معتبر SENT/DELIVERED/READ؛ UNKNOWN در نبود شاهد. retry خودکار برای نتیجه مبهم ممنوع؛ dedup با کلید idempotency، سقف سرعت و لغو صف؛ زمان‌بندی در حالت assisted فقط یادآوری. هیچ accessibility automation یا API غیررسمی. پیام گروهی به افراد رضایتمند، پیش‌نمایش نام و متن هر نفر؛ عدم نمایش شماره دیگران. قبل از توسعه، مستندات رسمی و تست نسخه نصب‌شده ثبت شود.
