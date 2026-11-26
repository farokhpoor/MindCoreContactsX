# معماری
Kotlin، Compose Material3، MVI/StateFlow، Coroutines، Hilt، Room با SQLCipher سازگار، ContactsContract، WorkManager، SAF، libphonenumber، BiometricPrompt، Keystore. minSdk=29 پیشنهاد مصوب طراحی؛ نسخه Gradle/AGP/Kotlin/targetSdk با بررسی مستندات و build واقعی تثبیت شود.
```mermaid
flowchart TD
 UI[Compose] --> VM[ViewModel / MVI]
 VM --> UC[Domain Use Cases]
 UC --> R[Repository Interfaces]
 R --> CP[Contacts Provider Adapter]
 R --> DB[Encrypted Room]
 R --> B[Backup / SAF]
 R --> M[Messenger Adapters]
```
ماژول‌ها: app؛ core:model,common,database,security,contacts-provider,designsystem,testing؛ domain:contacts,backup,normalization,deduplication,messaging؛ feature:dashboard,contacts,editor,backup,restore,health,groups,bulk,messenger,vault,scanner,settings؛ integrations:whatsapp,telegram,bale,eitaa,rubika,sms,email,cloud,ai.
وابستگی domain به Android ممنوع؛ interface در domain و implementation در data؛ DI در app. Provider منبع حقیقت مخاطب عادی؛ Room فقط شناسه پایدار، cache مشتق‌شده، metadata و داده اختصاصی؛ vault مستقل. UUID داخلی + lookup key + raw id/account/source id؛ شناسه provider به تنهایی پایدار نیست. ContentObserver همراه debounce و reconciliation؛ حذف cache با حذف واقعی اشتباه نشود. paging و projection محدود، I/O خارج main thread.
## جریان نوشتن
Dry run → snapshot → verify decrypt → تایید → بررسی مجدد نسخه و تعارض → journal durable → applyBatch محدود → خواندن مجدد → ثبت نتیجه. Room و Provider تراکنش مشترک ندارند؛ عملیات مبهم پس از crash ابتدا reconcile شود، سپس جبران با تایید و بدون overwrite تغییر خارجی. تا P02 gate، نوشتن واقعی غیرفعال؛ P01 فقط خواندن و editor draft.
