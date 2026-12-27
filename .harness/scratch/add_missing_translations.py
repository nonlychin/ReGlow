#!/usr/bin/env python3
import glob
import os

base = "/storage/emulated/0/Android/data/com.androidharness.app.clone1/files/workspace/reglow/shared/res/"

T = {
    "values-ar": ("قدّم عملك", "صفحة التحديث", "إصدار جديد من ReGlow جاهز. افتح ReGlow لتنزيله.", "اقترح ميزة", "قدّم عملك"),
    "values-bn": ("আপনার কাজ জমা দিন", "আপডেট পৃষ্ঠা", "ReGlow-এর নতুন সংস্করণ প্রস্তুত। ডাউনলোড করতে ReGlow খুলুন।", "একটি ফিচার প্রস্তাব করুন", "আপনার কাজ জমা দিন"),
    "values-de": ("Reiche deine Arbeit ein", "Update-Seite", "Eine neue Version von ReGlow ist verfügbar. Öffne ReGlow, um sie herunterzuladen.", "Ein Feature vorschlagen", "Reiche deine Arbeit ein"),
    "values-es": ("Envía tu trabajo", "Página de actualización", "Una nueva versión de ReGlow está lista. Abre ReGlow para descargarla.", "Sugerir una función", "Envía tu trabajo"),
    "values-es-rES": ("Envía tu trabajo", "Página de actualización", "Una nueva versión de ReGlow está lista. Abre ReGlow para descargarla.", "Sugerir una función", "Envía tu trabajo"),
    "values-fa": ("کار خود را ارسال کنید", "صفحه به‌روزرسانی", "نسخه جدید ReGlow آماده است. برای دانلود آن، ReGlow را باز کنید.", "پیشنهاد یک قابلیت", "کار خود را ارسال کنید"),
    "values-fil": ("Isumite ang iyong gawa", "Pahina ng update", "May bagong bersyon ng ReGlow. Buksan ang ReGlow para i-download ito.", "Magmungkahi ng feature", "Isumite ang iyong gawa"),
    "values-fr": ("Soumets ton travail", "Page de mise à jour", "Une nouvelle version de ReGlow est prête. Ouvre ReGlow pour la télécharger.", "Suggérer une fonctionnalité", "Soumets ton travail"),
    "values-hi": ("अपना काम सबमिट करें", "अपडेट पेज", "ReGlow का नया संस्करण तैयार है। डाउनलोड करने के लिए ReGlow खोलें।", "एक फ़ीचर सुझाएं", "अपना काम सबमिट करें"),
    "values-in": ("Kirim karya kamu", "Halaman pembaruan", "Versi baru ReGlow sudah tersedia. Buka ReGlow untuk mengunduhnya.", "Sarankan fitur", "Kirim karya kamu"),
    "values-it": ("Invia il tuo lavoro", "Pagina di aggiornamento", "Una nuova versione di ReGlow è pronta. Apri ReGlow per scaricarla.", "Suggerisci una funzione", "Invia il tuo lavoro"),
    "values-ja": ("作品を投稿", "アップデートページ", "ReGlowの新しいバージョンが利用可能です。ReGlowを開いてダウンロードしてください。", "機能を提案する", "作品を投稿"),
    "values-ko": ("작품 제출하기", "업데이트 페이지", "ReGlow의 새 버전이 준비되었습니다. ReGlow를 열어 다운로드하세요.", "기능 제안하기", "작품 제출하기"),
    "values-ms": ("Hantar hasil kerja anda", "Halaman kemas kini", "Versi baru ReGlow sedia. Buka ReGlow untuk memuatturunnya.", "Cadangkan ciri", "Hantar hasil kerja anda"),
    "values-nl": ("Stuur je werk in", "Updatepagina", "Er is een nieuwe versie van ReGlow klaar. Open ReGlow om deze te downloaden.", "Een functie voorstellen", "Stuur je werk in"),
    "values-pl": ("Prześlij swoją pracę", "Strona aktualizacji", "Nowa wersja ReGlow jest gotowa. Otwórz ReGlow, aby ją pobrać.", "Zaproponuj funkcję", "Prześlij swoją pracę"),
    "values-pt-rBR": ("Envie seu trabalho", "Página de atualização", "Uma nova versão do ReGlow está pronta. Abra o ReGlow para baixá-la.", "Sugerir um recurso", "Envie seu trabalho"),
    "values-ru": ("Отправьте свою работу", "Страница обновления", "Новая версия ReGlow готова. Откройте ReGlow, чтобы скачать её.", "Предложить функцию", "Отправьте свою работу"),
    "values-th": ("ส่งผลงานของคุณ", "หน้าอัปเดต", "มีเวอร์ชันใหม่ของ ReGlow พร้อมใช้งาน เปิด ReGlow เพื่อดาวน์โหลด", "เสนอฟีเจอร์", "ส่งผลงานของคุณ"),
    "values-tr": ("Çalışmanızı gönderin", "Güncelleme sayfası", "ReGlow'un yeni sürümü hazır. İndirmek için ReGlow'u açın.", "Özellik öner", "Çalışmanızı gönderin"),
    "values-uk": ("Надішліть свою роботу", "Сторінка оновлення", "Нова версія ReGlow готова. Відкрийте ReGlow, щоб завантажити її.", "Запропонувати функцію", "Надішліть свою роботу"),
    "values-ur": ("اپنا کام جمع کریں", "اپ ڈیٹ صفحہ", "ReGlow کا نیا ورژن تیار ہے۔ ڈاؤن لوڈ کرنے کے لیے ReGlow کھولیں۔", "فیچر تجویز کریں", "اپنا کام جمع کریں"),
    "values-vi": ("Gửi tác phẩm của bạn", "Trang cập nhật", "Phiên bản mới của ReGlow đã sẵn sàng. Mở ReGlow để tải xuống.", "Đề xuất tính năng", "Gửi tác phẩm của bạn"),
    "values-zh-rCN": ("提交你的作品", "更新页面", "ReGlow 新版本已就绪。打开 ReGlow 下载。", "建议功能", "提交你的作品"),
    "values-zh-rTW": ("提交你的作品", "更新頁面", "ReGlow 新版本已就緒。開啟 ReGlow 下載。", "建議功能", "提交你的作品"),
}

KEYS = ("settings_submission", "update_page", "update_available_body", "report_suggest_feature", "report_submission")

for locale, values in T.items():
    path = os.path.join(base, locale, "strings.xml")
    if not os.path.isfile(path):
        print(f"MISSING FILE {locale}")
        continue
    with open(path, encoding="utf-8") as f:
        content = f.read()
    lines = []
    added = 0
    for key, val in zip(KEYS, values):
        if f'name="{key}"' in content:
            lines.append(None)
            continue
        lines.append(f'    <string name="{key}">{val}</string>')
        added += 1
    if added == 0:
        print(f"skip {locale} (all present)")
        continue
    block = "".join(l + "\n" for l in lines if l)
    idx = content.rfind("</resources>")
    if idx < 0:
        print(f"NO RESOURCES TAG {locale}")
        continue
    content = content[:idx] + block + content[idx:]
    with open(path, "w", encoding="utf-8") as f:
        f.write(content)
    print(f"added {added} to {locale}")

print("done")
