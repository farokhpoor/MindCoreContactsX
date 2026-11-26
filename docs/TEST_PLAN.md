# برنامه آزمون
| ID | سناریو | انتظار | سطح |
|---|---|---|---|
| T01 | مجوز رد/لغو | UI سالم، عدم دسترسی غیرمجاز | device |
| T02 | چند حساب و raw contact | نگاشت صحیح و عدم ادغام اشتباه | integration |
| T03 | فارسی/عربی و شماره بین‌المللی | حفظ اصل و پیشنهاد صحیح | unit |
| T04 | backup roundtrip | حفظ تمام فیلدهای قابل دسترس | integration |
| T05 | رمز اشتباه و tamper | عدم استخراج/نوشتن | unit/integration |
| T06 | گوشی جدید | بازیابی با رمز مستقل | device |
| T07 | kill هنگام write | reconcile بدون تکرار/اتلاف | device |
| T08 | تغییر خارجی همزمان | توقف و conflict | integration |
| T09 | حافظه پر/SAF revoke | خطای امن، عدم حذف | device |
| T10 | ZIP traversal/bomb | رد ورودی | unit |
| T11 | migration | حفظ داده و کلید | integration |
| T12 | ۵۰هزار مخاطب | اندازه‌گیری زمان و حافظه | benchmark |
| T13 | پیام handoff | عدم ادعای ارسال | device |
| T14 | تکرار/نتیجه مبهم API | عدم retry کور | unit |
| T15 | RTL/dark/light | خوانایی و accessibility | UI |
| T16 | vault/log/cloud | عدم نشت PII | security |
ماتریس پیشنهادی API29، 33 و نسخه پایدار جاری پس از تایید؛ حداقل یک دستگاه فیزیکی و emulator. گزارش واقعی شامل محیط، commit، expected/actual و evidence. همه آزمون‌های محصول هنوز اجرا نشده‌اند.
