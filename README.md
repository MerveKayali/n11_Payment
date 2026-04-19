# Payment — Ödeme Demo (Spring Boot)

Ödeme yöntemine göre ilgili sınıfın devreye girdiği küçük bir Spring Boot uygulaması. Arayüz statik HTML; iş mantığı REST API ve `OdemeService` üzerinden çalışır.

## Gereksinimler

- Java 21+
- Maven 3.9+

## Çalıştırma

```bash
mvn spring-boot:run
```

- Ödeme sayfası: [http://localhost:8080/](http://localhost:8080/)
- API: `POST http://localhost:8080/api/odeme`

Konsoldan etkileşimli deneme için (Scanner):

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--spring.profiles.active=cli
```

## API

**İstek** — `application/json`

```json
{ "tip": "kredi", "tutar": 1000 }
```

`tip` değeri, aşağıdaki reflection kuralıyla sınıf adına dönüştürülür (`kredi` → `KrediOdeme`). Desteklenen örnekler: `kredi`, `paypal`.

**Başarılı yanıt** — `200`, gövde:

```json
{ "mesaj": "Kredi kartı ile ödeme yapıldı: 1000.0" }
```

**Geçersiz istek** — `400`, gövde yine `{ "mesaj": "..." }` (frontend tek şema ile okuyabilir).

## Proje yapısı (özet)

| Bileşen | Görevi |
|--------|--------|
| `Odeme` | Tüm ödeme stratejilerinin uyguladığı arayüz |
| `KrediOdeme`, `PaypalOdeme` | Somut stratejiler |
| `OdemeService` | `tip` → sınıf yükleme ve `ode(tutar)` çağrısı (reflection) |
| `OdemeController` | HTTP katmanı, JSON ↔ Java |
| `OdemeIstegi`, `OdemeYaniti` | API veri transfer nesneleri (DTO / record) |
| `Runner` | CLI; yalnızca `cli` profilinde aktif |
| `static/index.html` | Ödeme arayüzü |

Logo dosyası (isteğe bağlı): `src/main/resources/static/img/n11.jpg` → `/img/n11.jpg`

---

## Reflection kullanımı

**Nerede:** `OdemeService.odemeYap`

**Ne yapıyor:**

1. Gelen `tip` string’i normalize eder (trim, ilk harf büyük geri kalan küçük).
2. Paket adı + türetilmiş sınıf adı ile tam nitelikli sınıf adını oluşturur:  
   `com.odev1.payment.` + `Kredi` + `Odeme` → `com.odev1.payment.KrediOdeme`
3. `Class.forName(className)` ile sınıfı yükler.
4. `Odeme.class.isAssignableFrom(clazz)` ile sınıfın gerçekten `Odeme` alt tipi olduğunu doğrular (güvenlik / isim hatası ayrımı).
5. `getDeclaredConstructor().newInstance()` ile **parametresiz kurucu** üzerinden örnek oluşturur ve `ode(tutar)` döndürülür.

**Neden reflection:**

- Aynı servis metodu, **yeni bir ödeme tipi** için `OdemeService` içinde uzun `if/else` veya `switch` eklemeden, yeni bir `XxxOdeme` sınıfı eklenmesiyle genişletilebilir (isimlendirme kuralına uyulması şartıyla).
- Çalışma zamanında hangi sınıfın yükleneceği string’e bağlıdır (plugin tarzı düşünülebilir).

**Dikkat edilmesi gerekenler:**

- Sınıf adı kuralı (`Tip` + `Odeme`) ve paket sabit kodlanmıştır; yanlış isim → `ClassNotFoundException` yakalanıp anlamlı `IllegalArgumentException`’a çevrilir.
- IDE / derleyici “ölü kod” analizi zayıflar; testlerle desteklemek iyi olur.
- Üretimde bu yaklaşım yerine çoğu projede **Spring bean** + `Map<String, Odeme>` veya **Strategy** bean’leri tercih edilir; reflection burada **öğrenme / ödev** odaklı bir çözümdür.

---

## SOLID 

### S — Single Responsibility (Tek sorumluluk)

- **`OdemeController`:** HTTP isteği/yanıtı, status kodu ve istisna eşlemesi; iş kuralı içermez.
- **`OdemeService`:** Ödeme tipini çözümleyip doğru stratejiyi çalıştırmak.
- **`KrediOdeme` / `PaypalOdeme`:** Yalnızca ilgili ödeme mesajını üretmek (`ode`).
- **`OdemeIstegi` / `OdemeYaniti`:** Sadece API sözleşmesi (veri taşıma).

Böylece değişiklik sebebi netleşir (ör. sadece JSON alanını değiştirmek controller/DTO tarafında kalır).

### O — Open/Closed (Açık-kapalı)

- **Açılma:** Yeni bir ödeme için `Odeme` arayüzünü uygulayan yeni sınıf (`HavaleOdeme` vb.) ve isim kuralı (`havale` → `HavaleOdeme`) yeterli olabilir; mevcut `if/else` zinciri büyümeyebilir.
- **Kapanma:** `OdemeService` hâlâ sabit paket + isim şemasına **kapalı**dır; kural değişirse servisi güncellemek gerekir. Yani OCP tam anlamıyla “hiç dokunmadan” değil, **yeni sınıf ekleyerek** genişleme hedeflenir.

### D — Dependency Inversion (Bağımlılığın tersine çevrilmesi)

- **Controller → `OdemeService`:** Controller, somut ödeme sınıflarına değil servise bağlıdır; Spring constructor injection ile verilir — bu katmanda DIP okunabilir.
- **Servis → strateji:** Strateji somut sınıfa **reflection + sınıf adı** ile bağlandığı için DIP burada zayıftır; üretimde genelde `Map<String, Odeme>` veya bean stratejileri tercih edilir.

---

## Test

```bash
mvn test
```

---

## Lisans / not

Eğitim (bootcamp) amaçlı demo; gerçek ödeme veya PCI kapsamı yoktur.
