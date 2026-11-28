# ClickGUI Port Report

Tarih: 2026-11-27

## Durum

1.12.2 earthhack ClickGUI'si, `DrawContext` / `TextRenderer` kullanılarak 1.21.11 Fabric tarafına taşındı. Değişiklikler yalnızca:

- `src/main/java/me/earth/earthhack/client/gui/**`
- `src/main/java/me/earth/earthhack/client/gui/legacy/**`

içinde yapıldı. `api/**`, `fabric/**`, `modules/**`, arşiv klasörü ve ZIP dosyası değiştirilmedi.

## Taşınan dosyalar

### Screen'ler

- `src/main/java/me/earth/earthhack/client/gui/ClickGuiScreen.java`
  - Üç çerçeve: kategori listesi, modüller, açıklama.
  - 16px header, 14px satır, orijinal vurgu rengi ve siyah çerçeve çizimi.
  - Sürükleme, MMB ile collapse, LMB ile modül aç/kapat, RMB ile modül ayarlarını açma, Esc ile kapatma.
  - Kategori seçimi, modül sıralaması, açıklama frame'i, scroll/clamp davranışı.
  - `applyBlur(DrawContext)` bilerek no-op; `renderBackground` tek ve güvenli düz renk fill yapıyor.

- `src/main/java/me/earth/earthhack/client/gui/SettingScreen.java`
  - Modül ayarları ekranı; aynı 14px bileşen satırları.
  - BIND satırı first-class: tıklayıp tuşa basınca değer alınır, Esc/Delete/Backspace/Space `NONE` yapar.
  - Değer `module.key(...)` üzerinden modüle yazılır.
  - Scroll, LMB ayarlama, Esc kapatma, arka plan/blur davranışı ClickGUI ile aynı.

### Frame ve component altyapısı

- `legacy/LegacyFrame.java`
- `legacy/LegacyCategoryFrame.java`
- `legacy/LegacyModulesFrame.java`
- `legacy/LegacyDescriptionFrame.java`
- `legacy/LegacyComponent.java`
- `legacy/LegacySettingComponent.java`
- `legacy/LegacyModuleComponent.java`
- `legacy/LegacyComponentFactory.java`

### Ayar bileşenleri

- `legacy/LegacyBooleanComponent.java`
- `legacy/LegacyNumberComponent.java`
- `legacy/LegacyEnumComponent.java`
- `legacy/LegacyColorComponent.java`
- `legacy/LegacyKeybindComponent.java`
- `legacy/LegacyListComponent.java`
- `legacy/LegacyStringComponent.java`

Bileşenler GUI'ye özel adapter sınıfları yerine doğrudan `api/setting/settings/**` tiplerini kullanıyor. `enabled` BooleanSetting'i gizleniyor; desteklenmeyen tipler `null` dönüp atlanıyor.

### Render / config / visibility

- `legacy/LegacyRender2D.java`
  - `rect`, `borderedRect`, `gradientRect`, `checkMark`, `checkeredBackground`, metin yardımcıları.
- `legacy/LegacyClickGuiConfig.java`
  - ClickGui ayarlarını isimden okur; 1.12.2 varsayılanlarını kullanır.
- `legacy/visibility/VisibilitySupplier.java`
- `legacy/visibility/VisibilityManager.java`
- `legacy/visibility/Visibilities.java`
  - Arşivdeki visibility composition mantığı.
  - `SettingsModule.shouldDisplay` karşılığı, `Settings` modülündeki `Complexity` ayarı okunarak (yoksa `Beginner`) uygulanır.

### Silinen dosyalar

- `legacy/setting/**` (eski GUI-local setting adapter'ları)
- `legacy/LegacyGuiTheme.java` (kullanılmayan taslak tema sınıfı)

## Davranış notları

- Tıklamalar frame'ler tarafından kendi component'lerine iletilir; `ClickGuiScreen` ikinci kez iletim yapmaz. Böylece boolean/color/bind satırları çift toggle olmaz.
- `LegacyModuleComponent.init()` her `BindSetting` için `keyWriter(module::key)` ayarlar; BIND ataması modülde kalıcı olur.
- `ClickGuiScreen.isBinding()` modül içindeki ayar component'lerini recursive olarak kontrol eder; tuş basışı BIND modundayken GUI kapanmaz.
- Descriptions, hover edilen modül/ayar metniyle güncellenir.
- Renk seçici HSB/alpha/rainbow/sync/kopyala-yapıştır kontrollerini içerir.

## Doğrulama

Gradle çalıştırılmadı. GUI paketi, cache'lenmiş Minecraft/Yarn ve Fabric jar'ları ile JDK 21 kullanılarak bağımsız `javac` ile derlendi:

- Sonuç: başarılı.
- Tek uyarı: `api/config/Jsonable.java` içindeki deprecation uyarısı (GUI dışı, değiştirilmedi).

## Blockers / bilinen sapmalar

1. **Üç frame yorumu:** İstekte "orijinal üç frame" düzeni istendi; arşiv `Click.init()` içinde her dolu kategori için ayrı `CategoryFrame` ve bir `DescriptionFrame` oluşturuyor. Bu çelişki, isteği temel alıp kategori listesi / modüller / açıklama şeklinde üç frame olarak çözüldü. Arşivdeki N-kategori-frame düzeni istenirse ayrıca netleştirilmeli.
2. **Blur shader taşınmadı:** 1.21.11 `DrawContext` blur API'si 1.12.2 shader yaklaşımıyla uyumlu değil ve çift çağrıda hata veriyor. `applyBlur(DrawContext)` no-op; görsel arka plan düz `64,64,64` fill olarak çiziliyor.
3. **Kulak dokuları:** `catEars` ayarına göre frame boşlukları uygulanıyor, fakat `left_ear.png` / `right_ear.png` dokularının varlığı doğrulanmadığı için dokular çizilmiyor. Yerine custom görsel eklenmedi.
4. **Settings Complexity:** Hedefteki `Settings` module shell'i `Complexity` ayarını açığa çıkarmıyor. GUI, ayar bulunamazsa arşiv varsayılanı olan `Beginner` değerini kullanıyor. Ayar mevcutsa isimden okunuyor.
5. **Runtime görsel doğrulama:** Oyun içi görsel/etkileşim testi yapılmadı; yalnızca derleme doğrulaması tamamlandı.
