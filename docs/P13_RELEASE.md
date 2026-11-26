# P13 — انتشار و کنترل کیفیت
## دروازه‌های انتشار
G1: clean checkout، Gradle wrapper و نسخه‌های pin شده، assembleDebug، lint و unit tests.
G2: connected tests روی API 29، یک نسخه میانی و آخرین نسخه پایدار قابل دسترس؛ حداقل یک دستگاه واقعی؛ OEM و حساب‌های مختلف.
G3: backup/restore بین دستگاه، رمز اشتباه، tamper، low storage، process death، تغییر همزمان Provider، migration نسخه قبلی بدون اتلاف داده. عملیات مخرب تا عبور G3 خاموش.
G4: بررسی secret scan، dependency scan، exported components، backup rules، log redaction، threat model؛ صفر مشکل critical باز؛ High با رفع یا تصمیم مستند و عدم پذیرش ریسک اتلاف داده.
G5: تست واقعی پیام‌رسان‌ها با حساب آزمایشی و گیرندگان رضایت‌داده؛ handoff با delivered اشتباه نشود.
G6: ساخت release امضاشده با کلید خارج مخزن؛ بررسی apksigner، نصب و ارتقا؛ AAB در صورت انتشار فروشگاهی. حفظ signing key برای ارتقا؛ rollback با نسخه اصلاحی و migration رو به جلو، نه downgrade مخرب.
## فرمان‌های پیشنهادی (هنوز اجرا نشده)
`./gradlew clean lint testDebugUnitTest assembleDebug`
`./gradlew connectedDebugAndroidTest`
`./gradlew assembleRelease bundleRelease`
نام taskها پس از تثبیت Gradle بررسی شود. CI فقط با synthetic fixtures؛ secrets در GitHub Actions؛ مخزن private قبل از push بررسی شود.
## تحویل
FULL zip، PATCH نسبت به commit مشخص، APK/AAB فقط در صورت build موفق، SHA256، SBOM، گزارش تست با نسخه ابزار/دستگاه/زمان/نتیجه، گزارش فاز، known issues، tag و commit واقعی. نسخه 1.0 فقط پس از دروازه‌ها؛ در غیر این صورت RC یا توسعه.
