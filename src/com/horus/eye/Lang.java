package com.horus.eye;

import android.content.Context;
import java.util.HashMap;
import java.util.Map;

/** Small offline UI dictionary. Arabic remains the default language. */
public final class Lang {
    private static final Map<String, String[]> WORDS = new HashMap<String, String[]>();
    static {
        put("⛔ الدخول مرفوض", "⛔ Accès refusé", "⛔ Access denied");
        put("اضغط على التطبيق لتعطيله أو حذفه", "Touchez une application pour la désactiver ou la désinstaller", "Tap an app to disable or uninstall it");
        put("حول وإدارة الحماية", "À propos et protection", "About & protection");
        put("إعادة الفحص", "Relancer l’analyse", "Scan again");
        put("التطبيقات الموثوقة (بالرمز)", "Applications de confiance (code requis)", "Trusted apps (PIN required)");
        put("إغلاق", "Fermer", "Close"); put("فتح الإعداد", "Ouvrir les paramètres", "Open settings");
        put("حذف", "Désinstaller", "Uninstall"); put("إلغاء", "Annuler", "Cancel");
        put("أدخل رمز Horus-Eye", "Saisissez le code Horus-Eye", "Enter Horus-Eye PIN");
        put("أنشئ رمزاً من 6 أرقام", "Créez un code à 6 chiffres", "Create a 6-digit PIN");
        put("👆 فتح بالبصمة", "👆 Déverrouiller avec l’empreinte", "👆 Unlock with fingerprint");
        put("انتظر", "Patientez", "Please wait"); put("ثانية", "secondes", "seconds");
        put("خطأ", "Erreur", "Error"); put("أعد كتابة الرمز", "Saisissez à nouveau le code", "Re-enter the PIN");
        put("غير متطابق، أنشئ الرمز من جديد", "Les codes ne correspondent pas. Recommencez.", "PINs do not match. Start again.");
        put("محاولات كثيرة، انتظر 30 ثانية", "Trop de tentatives. Attendez 30 secondes.", "Too many attempts. Wait 30 seconds.");
        put("رمز خاطئ", "Code incorrect", "Incorrect PIN");
        put("✅ لم يُكتشف خطر مانع", "✅ Aucun risque bloquant détecté", "✅ No blocking threat detected");
        put("الدخول إلى بريدي موب بأمان", "Ouvrir BaridiMob en sécurité", "Open BaridiMob safely");
        put("التطبيقات الموثوقة", "Applications de confiance", "Trusted apps");
        put("إيقاف قفل بريدي موب", "Désactiver le verrouillage BaridiMob", "Disable BaridiMob lock");
        put("تفعيل قفل بريدي موب", "Activer le verrouillage BaridiMob", "Enable BaridiMob lock");
        put("تعليمات الاستعمال", "Guide d’utilisation", "How to use"); put("قفل", "Verrouiller", "Lock");
        put("بريدي موب غير مثبت", "BaridiMob n’est pas installé", "BaridiMob is not installed");
        put("تعذر تشغيل الحماية", "Impossible de démarrer la protection", "Could not start protection");
        put("🟢 الجلسة الآمنة مفعلة", "🟢 Session sécurisée activée", "🟢 Secure session active");
        put("الإنترنت مقطوع عن باقي التطبيقات", "L’accès Internet est coupé pour les autres applications", "Internet is blocked for other apps");
        put("العودة إلى بريدي موب", "Retourner à BaridiMob", "Return to BaridiMob");
        put("إيقاف الخدمة والقفل", "Arrêter le service et verrouiller", "Stop service and lock");
        put("اختر التطبيقات التي تثق بها", "Choisissez les applications de confiance", "Choose trusted apps");
        put("رجوع دون حفظ", "Retour sans enregistrer", "Back without saving"); put("حفظ", "Enregistrer", "Save");
        put("فعّل: الوصول إلى الاستخدام", "Activez l’accès aux statistiques d’utilisation", "Enable usage access");
        put("فعّل: الظهور فوق التطبيقات", "Autorisez l’affichage par-dessus les applications", "Allow display over other apps");
        put("طريقة الاستعمال", "Mode d’emploi", "Instructions"); put("رجوع", "Retour", "Back");
        put("إدارة مشرف الجهاز (مفعّل)", "Gérer l’administrateur de l’appareil (actif)", "Manage Device Admin (active)");
        put("تفعيل مشرف الجهاز (Device Admin)", "Activer l’administrateur de l’appareil", "Enable Device Admin");
        put("مشرف الجهاز مفعّل بالفعل", "L’administrateur de l’appareil est déjà activé", "Device Admin is already active");
        put("إيقاف إنذار ADB", "Désactiver l’alerte ADB", "Disable ADB alert");
        put("تفعيل إنذار ADB", "Activer l’alerte ADB", "Enable ADB alert");
        put("قطع ADB الآن", "Désactiver ADB maintenant", "Turn off ADB now");
        put("إزالة الحارس", "Retirer Horus-Eye", "Remove Horus-Eye");
        put("تفعيل مشرف الجهاز لحماية إعدادات Horus-Eye.", "Activez l’administration pour protéger les paramètres de Horus-Eye.", "Enable device administration to protect Horus-Eye settings.");
        put("حماية إضافية لبريدي موب ضد برمجيات التجسس. تطبيق غير رسمي، ولا يضمن حماية كاملة.", "Protection supplémentaire de BaridiMob contre les logiciels espions. Application non officielle, sans garantie de protection complète.", "Extra protection for BaridiMob against spyware. Unofficial app; complete protection is not guaranteed.");
        put("مشرف على الجهاز", "Administrateur de l’appareil", "Device administrator");
        put("تغير توقيعه", "Signature modifiée", "Signature changed");
        put("سبب الانهيار", "Cause du plantage", "Crash details"); put("نسخ الخطأ", "Copier l’erreur", "Copy error"); put("متابعة", "Continuer", "Continue");
        put("حذف ", "Désinstaller ", "Uninstall ");
        put("تغير توقيعه", "Signature modifiée", "Signature changed");
        put("لوحة مفاتيح غير موثوقة", "Clavier non fiable", "Untrusted keyboard");
        put("تعذر فحص لوحة المفاتيح", "Impossible de vérifier le clavier", "Could not check keyboard");
        put("خدمة إمكانية وصول مفعلة", "Service d’accessibilité activé", "Accessibility service enabled");
        put("يقرأ الإشعارات", "Lit les notifications", "Reads notifications");
        put("يظهر فوق التطبيقات", "S’affiche par-dessus les applications", "Displays over other apps");
        put("يقرأ الرسائل النصية", "Lit les SMS", "Reads text messages");
        put("يحتوي خدمة إمكانية وصول غير مفعلة", "Contient un service d’accessibilité désactivé", "Contains a disabled accessibility service");
        put("ينتحل اسم بريدي موب أو بريد الجزائر", "Usurpe le nom de BaridiMob ou Algérie Poste", "Impersonates BaridiMob or Algérie Poste");
        put("اسم مخادع يشبه تطبيقات النظام", "Nom trompeur ressemblant à une application système", "Deceptive name resembling a system app");
        put("تغير توقيع تطبيق موثوق!", "La signature d’une application de confiance a changé !", "A trusted app signature changed!");
        put("تعذر التحقق من التوقيع", "Impossible de vérifier la signature", "Could not verify signature");
        put("تغير توقيع بريدي موب! قد يكون نسخة مزيفة", "La signature de BaridiMob a changé ! Copie potentiellement falsifiée", "BaridiMob signature changed! Possible fake copy");
        put("لم يُثبَّت من متجر Play", "Non installé depuis Play Store", "Not installed from Play Store");
        put(" (من خارج المتجر)", " (hors boutique officielle)", " (outside the app store)");
        put("لوحة المفاتيح ترى كل ما تكتبه، ومنه كلمة سر البنك. استعمل Gboard.", "Le clavier peut voir tout ce que vous saisissez, y compris le mot de passe bancaire. Utilisez Gboard.", "The keyboard can see everything you type, including your banking password. Use Gboard.");
        put("يستطيع قراءة الشاشة والضغط على الأزرار نيابة عنك. هذه أخطر صلاحية.", "Cette application peut lire l’écran et appuyer sur les boutons à votre place. C’est une autorisation très sensible.", "It can read the screen and tap buttons for you. This is a highly sensitive permission.");
        put("يستطيع قراءة رموز التأكيد التي تصلك في الإشعارات.", "Elle peut lire les codes de confirmation reçus dans les notifications.", "It can read verification codes shown in notifications.");
        put("يملك صلاحيات إدارية ويصعب حذفه. ألغ الإشراف أولا ثم احذفه.", "Cette application dispose de droits d’administration. Désactivez d’abord son administration, puis désinstallez-la.", "It has administrative privileges. Deactivate its admin access before uninstalling it.");
        put("يستطيع عرض شاشة دخول مزيفة فوق بريدي موب لسرقة كلمة السر.", "Elle peut afficher un faux écran de connexion au-dessus de BaridiMob pour voler le mot de passe.", "It can display a fake login screen over BaridiMob to steal your password.");
        put("يستطيع قراءة رسائل التأكيد البنكية.", "Elle peut lire les SMS de confirmation bancaire.", "It can read banking verification texts.");
        put("لم تفعّلها بعد. إن طلب منك تفعيلها فلا توافق ما لم تكن واثقا منه تماما.", "Elle n’est pas encore activée. Ne l’activez que si vous faites entièrement confiance à l’application.", "It is not enabled yet. Only enable it if you fully trust the app.");
        put("اسمه يقلد اسما رسميا لخداعك. احذفه إن لم تكن متأكدا من مصدره.", "Son nom imite un nom officiel pour vous tromper. Désinstallez-le si sa source n’est pas fiable.", "Its name imitates an official name to deceive you. Uninstall it if you cannot verify its source.");
        put("التوقيع أو مصدر التثبيت لا يطابق المتوقع. احذف التطبيق وثبّته من متجر Play. لا تضفه إلى الموثوقة إلا إن كنت متأكدا من مصدره.", "La signature ou la source d’installation est inattendue. Désinstallez l’application et réinstallez-la depuis Play Store. Ne lui faites confiance que si sa provenance est certaine.", "The signature or installation source is unexpected. Uninstall the app and reinstall it from Play Store. Trust it only if you can verify its source.");
        put("تعذر إكمال الفحص.", "Impossible de terminer l’analyse.", "The scan could not be completed.");
        put("Horus-Eye 3.1", "Horus-Eye 3.2", "Horus-Eye 3.2");
        put("مشرف الجهاز: ", "Administrateur de l’appareil : ", "Device Admin: ");
        put("مالك الجهاز: ", "Propriétaire de l’appareil : ", "Device Owner: ");
        put("Shizuku: ", "Shizuku : ", "Shizuku: ");
        put("حماية إضافية لبريدي موب ضد برمجيات التجسس. تطبيق غير رسمي، ", "Protection supplémentaire de BaridiMob contre les logiciels espions. Application non officielle, ", "Extra protection for BaridiMob against spyware. Unofficial app, ");
        put("ولا يضمن حماية كاملة.", "sans garantie de protection complète.", "and complete protection is not guaranteed.");
        put("مشرف الجهاز مفعّل بالفعل", "L’administration de l’appareil est déjà activée", "Device Admin is already enabled");
        put("تفعيل مشرف الجهاز لحماية إعدادات Horus-Eye.", "Activez l’administration pour protéger les paramètres de Horus-Eye.", "Enable device administration to protect Horus-Eye settings.");
        put("اللغة / Language / Langue", "Langue / Language / اللغة", "Language / Langue / اللغة");
        put(" وكل بياناته؟", " et toutes ses données ?", " and all its data?");
        put("تم تشغيل ADB!", "ADB vient d’être activé !", "ADB was enabled!");
        put("تطبيق غير موثوق فعّل إمكانية الوصول!", "Une application non fiable a activé l’accessibilité !", "An untrusted app enabled Accessibility!");
        put("إنذار", "Alerte", "Alert"); put("المراقبة", "Surveillance", "Monitoring");
        put("المراقبة مفعلة", "Surveillance activée", "Monitoring is active");
        put("⚠️ خطر! أغلق بريدي موب الآن", "⚠️ Danger ! Fermez BaridiMob maintenant", "⚠️ Danger! Close BaridiMob now");
        put("الجلسة الآمنة مفعلة", "Session sécurisée activée", "Secure session active");
        put("إيقاف", "Arrêter", "Stop");
        put("تعطيل مشرف Horus-Eye يقلل مستوى الحماية. هل تريد المتابعة؟", "Désactiver l’administration de Horus-Eye réduit le niveau de protection. Voulez-vous continuer ?", "Disabling Horus-Eye device administration reduces protection. Do you want to continue?");
        put("توقيع أو مصدر التثبيت لا يطابق المتوقع. احذف التطبيق وثبّته من متجر Play. لا تضفه إلى الموثوقة إلا إن كنت متأكدا من مصدره.", "La signature ou la source d’installation est inattendue. Désinstallez l’application et réinstallez-la depuis Play Store. Ne lui faites confiance que si sa provenance est certaine.", "The signature or installation source is unexpected. Uninstall the app and reinstall it from Play Store. Trust it only if you can verify its source.");
        put("1. أنشئ رمزاً من 6 أرقام، ويمكنك الفتح بالبصمة.\n\n2. إن رُفض الدخول فراجع التطبيقات المعروضة: احذف المشبوه، وأضف ما تثق به إلى القائمة.\n\n3. لوحة المفاتيح يجب أن تكون Gboard.\n\n4. اضغط (الدخول إلى بريدي موب بأمان) ووافق على VPN.\n\n5. عند الانتهاء أغلق بريدي موب ثم أوقف الخدمة.\n\n6. قفل بريدي موب يعيدك إلى Horus-Eye إن فتحته دون حماية.\n\nتنبيه: هذا التطبيق طبقة حماية وليس ضماناً.", "1. Créez un code à 6 chiffres ; le déverrouillage par empreinte est également possible.\n\n2. Si l’accès est refusé, examinez les applications affichées : désinstallez celles qui sont suspectes et ajoutez à la liste celles auxquelles vous faites confiance.\n\n3. Le clavier doit être Gboard.\n\n4. Appuyez sur (Ouvrir BaridiMob en sécurité) et autorisez le VPN.\n\n5. À la fin, fermez BaridiMob puis arrêtez le service.\n\n6. Le verrouillage BaridiMob vous ramène à Horus-Eye si vous l’ouvrez sans protection.\n\nRemarque : cette application ajoute une couche de protection, sans garantie absolue.", "1. Create a 6-digit PIN; fingerprint unlock is also available.\n\n2. If access is denied, review the listed apps: uninstall suspicious ones and trust only apps you recognize.\n\n3. The keyboard must be Gboard.\n\n4. Tap (Open BaridiMob safely) and approve the VPN.\n\n5. When finished, close BaridiMob and stop the service.\n\n6. The BaridiMob lock returns you to Horus-Eye if opened without protection.\n\nNote: this app adds a layer of protection; it is not a guarantee.");


    }
    private static void put(String ar, String fr, String en) { WORDS.put(ar, new String[]{fr, en}); }
    public static String tr(Context context, String value) {
        if (value == null) return "";
        String lang = context.getSharedPreferences("guard", Context.MODE_PRIVATE).getString("language", "ar");
        if ("ar".equals(lang)) return value;
        String[] pair = WORDS.get(value);
        if (pair != null) return "fr".equals(lang) ? pair[0] : pair[1];
        return value;
    }
}
