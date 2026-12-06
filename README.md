# Movie Analyser

Film inceleme ve puanlama platformu projesi

## Proje Hakkında

Bu proje, kullanıcıların filmleri inceleyip puanlayabileceği ve diğer kullanıcıların değerlendirmelerini görebileceği bir web platformudur.

Her kullanıcı bir filme 1 ile 10 arasında puan verip yorum yazabilir. Filmin ortalama puanı ve değerlendirme sayısı, yorum eklendiğinde, güncellendiğinde veya silindiğinde tek bir transaction içinde güncellenir.

## Ekip

| İsim | GitHub |
|---|---|
| Şeyma Mavideniz | [@seymavideniz](https://github.com/seymavideniz) |
| Elanur Demir | [@elanurdmr](https://github.com/elanurdmr) |

## Teknolojiler

- Java 21
- Jakarta EE 10 (JAX-RS, CDI, Bean Validation)
- Jakarta NoSQL (Eclipse JNoSQL)
- Payara Micro 6
- MongoDB 8 (Docker Compose ile, transaction desteği için tek düğümlü replica set)
- Maven
- JUnit 5 ve Mockito

## Proje Yapısı

```
movie-analyser/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── movieanalyser/
│   │   │           ├── config/        # Uygulama yapılandırması (REST, veritabanı bağlantısı)
│   │   │           ├── controller/    # Sunum katmanı (JAX-RS REST endpoint'leri)
│   │   │           ├── service/       # İş mantığı arayüzleri
│   │   │           │   └── impl/      # İş mantığı uygulamaları
│   │   │           ├── repository/    # Veri erişim katmanı (Jakarta NoSQL)
│   │   │           ├── entity/        # MongoDB belge (document) sınıfları
│   │   │           ├── dto/           # Katmanlar arası veri transferi (record)
│   │   │           ├── mapper/        # Entity ve DTO dönüşümleri
│   │   │           └── exception/     # Hata sınıfları ve hata eşleyicileri
│   │   ├── resources/
│   │   │   └── META-INF/
│   │   │       └── microprofile-config.properties  # Veritabanı bağlantı ayarları
│   │   └── webapp/
│   │       ├── WEB-INF/
│   │       │   ├── web.xml            # Web uygulama yapılandırması
│   │       │   └── beans.xml          # CDI yapılandırması
│   │       ├── css/                   # Stil dosyaları
│   │       ├── js/                    # JavaScript dosyaları
│   │       └── images/                # Görseller
│   └── test/
│       └── java/                      # Test sınıfları
├── docker/
│   └── mongo/
│       └── init-user.js               # Uygulama kullanıcısını oluşturan betik
├── docker-compose.yml                 # Yerel MongoDB
├── .env.example                       # Ortam değişkenleri şablonu
└── pom.xml                            # Maven yapılandırması
```

## Mimari

Proje katmanlı mimari (Layered Architecture) kullanmaktadır:

```
Controller  ->  Service (arayüz + impl)  ->  Repository  ->  Entity
```

1. **Controller Katmanı**: HTTP isteklerini karşılayan JAX-RS REST endpoint'leri. İstemciye entity değil DTO döner.
2. **Service Katmanı**: İş mantığının bulunduğu katman. Arayüzler `service`, uygulamalar `service/impl` paketindedir. Transaction sınırları bu katmandadır.
3. **Repository Katmanı**: Veritabanı işlemlerini yöneten sınıflar. Ortak CRUD işlemleri generic bir temel sınıfta toplanır.
4. **Entity Katmanı**: MongoDB koleksiyonlarındaki belgeleri temsil eden entity sınıfları.
5. **DTO ve Mapper**: Katmanlar arası veri transferi için kullanılan record'lar ve entity ile DTO arasındaki dönüşümler.

Bağımlılıklar constructor injection ile verilir.

## Kurulum

Gereksinimler (Windows ve macOS):

- JDK 21
- Maven 3.9+
- Docker Desktop
- Git

### 1. Ortam değişkenleri

`.env.example` dosyasını `.env` adıyla kopyalayın ve şifreleri değiştirin. `.env` dosyası repoya gönderilmez.

```bash
# macOS / Linux
cp .env.example .env
```

```powershell
# Windows (PowerShell)
Copy-Item .env.example .env
```

### 2. Veritabanı

MongoDB, Docker Compose ile tek düğümlü bir replica set olarak çalışır. Replica set, birden fazla belgeyi tek transaction içinde güncelleyebilmek için gereklidir.

```bash
docker compose up -d
docker compose ps    # STATUS sütununda "healthy" görünmeli
```

İlk çalıştırmada iki kullanıcı otomatik oluşturulur: uygulama kullanıcısı (`DB_USER`) yalnızca `DB_NAME` veritabanında, test kullanıcısı (`DB_TEST_USER`) yalnızca entegrasyon testlerinin kullandığı test veritabanında (`DB_NAME` + `_test`) yetkilidir. Sunucu ortamında `DB_TEST_USER` boş bırakılırsa test kullanıcısı oluşturulmaz.

Örnek veri varsayılan olarak kapalıdır. Yerelde denemek için `.env` içinde `SEED_ON_START=true` yapın ve `SEED_ADMIN_USERNAME` ile `SEED_ADMIN_PASSWORD` değerlerini doldurun. Parola boşsa veya 8 karakterden kısaysa uygulama veri yazmaz, uyarı basar. Açıkken ve bu adda bir kullanıcı yokken bir kez örnek veri yazılır: bir yönetici (rolü `ADMIN`), iki kullanıcı (`seyma`, `ela`), altı film ve birkaç yorum. Hepsi aynı parolayı kullanır; ad ve parola yalnızca ortam değişkeninden okunur. Yönetici varsa yeniden yazılmaz. Entegrasyon testleri bu bayrağı kapatır.

> Bilgisayarınızda kurulu bir MongoDB servisi 27017 portunu kullanıyorsa `.env` içindeki `DB_PORT` değerini değiştirin (örneğin `27018`).

### 3. Ortam değişkenlerini kabuğa yükleme

Uygulama bağlantı bilgilerini ortam değişkenlerinden okur. Uygulamayı başlatacağınız terminalde:

```bash
# macOS / Linux
set -a; source .env; set +a
```

```powershell
# Windows (PowerShell)
Get-Content .env | Where-Object { $_ -match '^[A-Z_]+=' } | ForEach-Object { $k, $v = $_ -split '=', 2; Set-Item "env:$k" $v }
```

## Çalıştırma

Geliştirme aşamasında.

## API

Bütün yollar `/movie-analyser/api` altındadır. Tablolardaki yollar bu öneki yazmadan gösterilir. Örnek gövdeler alttaki [Örnek istek ve yanıtlar](#örnek-istek-ve-yanıtlar) bölümündedir.

### Filmler ve türler

| Metot | Yol | Açıklama |
|---|---|---|
| `GET` | `/movies?page=&size=&sort=&genre=` | Filmler; `sort` = `title` (varsayılan), `rating` veya `year`; `genre` verilirse yalnızca o türdeki filmler |
| `POST` | `/movies` | Film ekler; `genres` isteğe bağlı, en fazla 3 tür kodu (ör. `["drama", "thriller"]`) |
| `GET` | `/movies/{id}` | Tek film |
| `GET` | `/movies/search?q=` | Başlıkta arama |
| `GET` | `/movies/popular?days=&size=` | Son `days` günde (varsayılan 7, en fazla 365) en çok yorum alan `size` film (varsayılan 10, en fazla 50); her biri `reviewCount` ile |
| `GET` | `/movies/{id}/rating-distribution` | 1'den 10'a her puan için yorum sayısı (`counts`) ve toplam (`total`) |
| `GET` | `/genres` | Tür kodları ve Türkçe adları (ör. `{"code": "science_fiction", "label": "Bilim Kurgu"}`) |

Bilinmeyen bir tür kodu `400` döner; mesajda geçerli kodlar listelenir.

### Kullanıcılar

| Metot | Yol | Açıklama |
|---|---|---|
| `POST` | `/users/register` | Kullanıcı kaydeder (`username`, `email`, `password`). Başarılıysa `201` ve `Location: /users/{id}`. Yanıtta e-posta vardır, parola yoktur. Aynı kullanıcı adı veya e-posta `409`. |
| `GET` | `/users/{id}` | Tek kullanıcı (`id`, `username`, `role`, `createdAt`). E-posta dönmez. |
| `GET` | `/users?page=&size=` | Kullanıcılar, kullanıcı adına göre. E-posta dönmez. `page` varsayılan 1, `size` varsayılan 20. |

### Yorumlar

| Metot | Yol | Açıklama |
|---|---|---|
| `POST` | `/reviews` | Yorum ekler (`userId`, `movieId`, `rating` 1-10, isteğe bağlı `comment`). Aynı kullanıcı aynı filme ikinci kez yorum yaparsa `409`. |
| `GET` | `/reviews/recent?page=&size=` | Tüm filmlerdeki en yeni yorumlar; her yorumda film özeti (`title`, `releaseYear`, `posterUrl`, `genres`) ve kullanıcı adı |
| `GET` | `/reviews/{id}` | Tek yorum |
| `PUT` | `/reviews/{id}` | Yorumu günceller (`rating`, `comment`) |
| `DELETE` | `/reviews/{id}` | Yorumu siler (`204`) |
| `GET` | `/movies/{movieId}/reviews?page=&size=` | Filmin yorumları, en yeni önce |
| `GET` | `/users/{userId}/reviews?page=&size=` | Kullanıcının yorumları, en yeni önce |

Ekleme, güncelleme ve silme işlemleri filmin ortalama puanını ve değerlendirme sayısını aynı MongoDB transaction'ında günceller.

**`PUT` tam değiştirmedir:** Gövdede gönderilmeyen alan boş sayılır. `comment` gönderilmezse mevcut yorum metni silinir; metni korumak için eski metin de gönderilmelidir.

Kimlik doğrulama henüz yok; yorumun sahibi istek gövdesindeki `userId`'den alınır. Yetki kontrolleri #31'de takip ediliyor.

## Örnek istek ve yanıtlar

Örneklerdeki `id` ve zaman damgaları her kayıtta değişir. Zaman damgaları UTC ve ISO-8601 biçimindedir. Başarılı ekleme istekleri `201` döner ve `Location` başlığında yeni kaydın adresini taşır.

### Sağlık

`GET /health` → `200`

```json
{ "status": "UP" }
```

### Kayıt

`POST /users/register`

```json
{
  "username": "ada",
  "email": "ada@ornek.test",
  "password": "ornek-parola"
}
```

`201` yanıtı. Parola dönmez. E-posta yalnızca bu yanıtta vardır; `GET /users/{id}` ve kullanıcı listesi e-posta içermez.

```json
{
  "id": "674c1a2b3c4d5e6f708192a1",
  "username": "ada",
  "email": "ada@ornek.test",
  "role": "USER",
  "createdAt": "2026-12-06T11:00:00Z"
}
```

`Location: /movie-analyser/api/users/674c1a2b3c4d5e6f708192a1`

### Film ekleme

`POST /movies`

```json
{
  "title": "Inception",
  "director": "Christopher Nolan",
  "releaseYear": 2010,
  "description": "Rüyada hırsızlık.",
  "posterUrl": "https://ornek.test/inception.jpg",
  "genres": ["science_fiction", "thriller"]
}
```

`description`, `posterUrl` ve `genres` gönderilmeyebilir. `201` yanıtında yeni filmin ortalaması sıfırdır.

```json
{
  "id": "674c1a2b3c4d5e6f708192a2",
  "title": "Inception",
  "director": "Christopher Nolan",
  "releaseYear": 2010,
  "description": "Rüyada hırsızlık.",
  "posterUrl": "https://ornek.test/inception.jpg",
  "genres": ["science_fiction", "thriller"],
  "averageRating": 0.0,
  "ratingCount": 0
}
```

### Yorum ekleme

`POST /reviews`

```json
{
  "userId": "674c1a2b3c4d5e6f708192a1",
  "movieId": "674c1a2b3c4d5e6f708192a2",
  "rating": 8,
  "comment": "Katmanlar yerinde."
}
```

`201` yanıtı:

```json
{
  "id": "674c1a2b3c4d5e6f708192a3",
  "userId": "674c1a2b3c4d5e6f708192a1",
  "movieId": "674c1a2b3c4d5e6f708192a2",
  "rating": 8,
  "comment": "Katmanlar yerinde.",
  "createdAt": "2026-12-06T11:05:00Z",
  "updatedAt": "2026-12-06T11:05:00Z"
}
```

Güncellemede `PUT /reviews/{id}` gövdesi yalnızca `rating` ve `comment` taşır. `comment` gönderilmezse mevcut metin silinir.

### Sayfalı liste

`GET /movies`, `GET /movies/search`, `GET /users`, `GET /reviews/recent`, `GET /movies/{id}/reviews` ve `GET /users/{id}/reviews` aynı zarfı kullanır. `content` içindeki öğe, ucun kendi kaydıdır.

```json
{
  "content": [],
  "page": 1,
  "size": 20,
  "totalElements": 0,
  "totalPages": 0
}
```

### Popüler filmler

`GET /movies/popular?days=7&size=10` bir dizi döner. Her eleman filmin kendisi ve o dönemdeki yorum sayısıdır.

```json
[
  {
    "movie": {
      "id": "674c1a2b3c4d5e6f708192a2",
      "title": "Inception",
      "director": "Christopher Nolan",
      "releaseYear": 2010,
      "description": "Rüyada hırsızlık.",
      "posterUrl": "https://ornek.test/inception.jpg",
      "genres": ["science_fiction", "thriller"],
      "averageRating": 8.0,
      "ratingCount": 1
    },
    "reviewCount": 1
  }
]
```

### Puan dağılımı

`GET /movies/{id}/rating-distribution`. `counts` her zaman 1'den 10'a on elemandır.

```json
{
  "movieId": "674c1a2b3c4d5e6f708192a2",
  "counts": [
    { "rating": 1, "count": 0 },
    { "rating": 2, "count": 0 },
    { "rating": 3, "count": 0 },
    { "rating": 4, "count": 0 },
    { "rating": 5, "count": 0 },
    { "rating": 6, "count": 0 },
    { "rating": 7, "count": 0 },
    { "rating": 8, "count": 1 },
    { "rating": 9, "count": 0 },
    { "rating": 10, "count": 0 }
  ],
  "total": 1
}
```

### Son yorumlar

`GET /reviews/recent` sayfa zarfının `content` öğesi film ve kullanıcı özetini de taşır.

```json
{
  "id": "674c1a2b3c4d5e6f708192a3",
  "rating": 8,
  "comment": "Katmanlar yerinde.",
  "createdAt": "2026-12-06T11:05:00Z",
  "updatedAt": "2026-12-06T11:05:00Z",
  "movie": {
    "id": "674c1a2b3c4d5e6f708192a2",
    "title": "Inception",
    "releaseYear": 2010,
    "posterUrl": "https://ornek.test/inception.jpg",
    "genres": ["science_fiction", "thriller"]
  },
  "user": {
    "id": "674c1a2b3c4d5e6f708192a1",
    "username": "ada"
  }
}
```

### Hata gövdesi

Hatalar tek biçimde döner. Alan doğrulamasında `message`, alan adı ve kuralı birlikte yazar.

`GET /movies/507f1f77bcf86cd799439011` → `404`

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Film bulunamadı: 507f1f77bcf86cd799439011",
  "path": "/movie-analyser/api/movies/507f1f77bcf86cd799439011",
  "timestamp": "2026-12-06T11:06:00Z"
}
```

Boş film adı `400` ve `"message": "title: boş olamaz"` döner. Aynı kullanıcı adı `409` ve `"message": "Bu kullanıcı adı alınmış"` döner. Aynı kullanıcının aynı filme ikinci yorumu `409` ve `"message": "Bu kullanıcı bu filme zaten yorum yapmış"` döner.

## Test

### Unit testler

```bash
mvn -B clean verify
```

Entegrasyon testleri (`*IT`) bu komutta atlanır; MongoDB gerekmez.

### Entegrasyon testleri

Entegrasyon testleri gerçek MongoDB replica set'ine karşı çalışır (transaction ve rollback senaryoları için gereklidir). MongoDB'yi başlatıp ortam değişkenlerini yükledikten sonra (bkz. Kurulum):

```bash
mvn -B verify -DskipITs=false
```

Bu komut Payara Micro'yu 8080 portunda açar, REST testlerini çalıştırır ve uygulamayı kapatır. Portun boş olması gerekir. Uygulama test veritabanına bağlanır (`DB_NAME` + `_test`, kullanıcı `DB_TEST_USER`); bunun için komuttan önce ortam değişkenleri yüklü olmalıdır. Küme kapalı başlar.

Aynı isteklerin elle tekrarlanabileceği koleksiyon: `postman/movie-analyser.postman_collection.json`. Değişken `baseUrl` varsayılanı `http://localhost:8080/movie-analyser/api`.

Testler uygulamanın veritabanını değil, ayrı bir test veritabanını (`DB_NAME` + `_test`, örneğin `movieanalyser_test`) kullanır ve yalnızca bu veritabanında yetkili ayrı bir test kullanıcısıyla (`DB_TEST_USER`) bağlanır; uygulama kullanıcısının test veritabanında, test kullanıcısının da uygulama veritabanında yetkisi yoktur. Her test kendi verisini oluşturup sonunda siler, yarıda kalan bir test de uygulama verisinde iz bırakmaz.

**Test kullanıcısı eklenmeden önce kurulmuş ortamlar için (tek seferlik):** Kullanıcılar MongoDB volume'u ilk oluşturulurken tanımlanır. Daha önce `docker compose up` çalıştırdıysanız önce `.env` dosyanıza `DB_TEST_USER` ve `DB_TEST_PASSWORD` satırlarını ekleyin (bkz. `.env.example`), sonra aşağıdaki komutları bir kez çalıştırın (Windows PowerShell ve macOS / Linux'ta aynı). Betik test kullanıcısını oluşturur ve uygulama kullanıcısına daha önce verilmiş test veritabanı yetkisini geri alır; tekrar çalıştırmak zararsızdır.

```bash
docker compose up -d
docker compose cp docker/mongo/create-test-user.js mongodb:/tmp/create-test-user.js
docker compose exec mongodb sh -c 'mongosh --quiet -u "$MONGO_INITDB_ROOT_USERNAME" -p "$MONGO_INITDB_ROOT_PASSWORD" --authenticationDatabase admin --file /tmp/create-test-user.js'
```

Yerel veriyi korumanız gerekmiyorsa `docker compose down -v` ve ardından `docker compose up -d` ile veritabanını sıfırdan kurmak da aynı sonucu verir.

### Statik analiz (SonarQube / SonarCloud)

Test kapsamı JaCoCo ile ölçülür (`target/site/jacoco/`). Statik analiz iki şekilde çalışır:

- **SonarCloud:** Repoda `SONAR_TOKEN` secret'ı tanımlıysa `sonarcloud` iş akışı sonucu SonarCloud'a gönderir.
- **Docker'da SonarQube:** Token yoksa iş akışı aynı analizi Docker'da açılan bir SonarQube sunucusunda yapar ve notları (güvenilirlik, güvenlik, bakım; A-E), test kapsamını ve tekrar oranını iş özetine yazar. Yerelde de aynı komut çalışır (Docker açık olmalı):

```bash
bash scripts/sonar-local.sh                 # analiz eder, notları yazdırır, konteyneri kapatır
SONAR_KEEP=true bash scripts/sonar-local.sh # sonuçlara http://localhost:9000 adresinden bakmak için açık bırakır
```

> Windows'ta proje yolu Türkçe karakter içeriyorsa (ör. `sınıf`) JaCoCo raporu yazılamaz ve kapsam %0 görünür; projeyi yalnızca ASCII karakterli bir klasörde çalıştırın. CI'da bu sorun yoktur.

## Kod Yazım Kuralları

- **Kod yorumları Türkçe yazılır.** Bu kural Java dosyalarındaki yorum ve Javadoc'ları, test yorumlarını ve yapılandırma dosyalarındaki (`pom.xml`, `docker-compose.yml`, GitHub Actions, `.env.example` vb.) yorum satırlarını kapsar. Aynı dosyada iki dil karıştırılmaz.
- Sınıf, metot ve değişken adları İngilizce kalır; bu kural yalnızca yorumlar içindir.
- API'nin istemciye döndürdüğü hata ve doğrulama mesajları Türkçedir ve sunucunun diline bağlı değildir (Bean Validation kısıtlarında `message` açıkça yazılır).
- README, commit mesajları ve PR açıklamaları da Türkçe yazılır.

## Lisans ve Ders Bilgisi

Bu proje, Java Kurumsal Proje Geliştirme dersi kapsamında dönem projesi olarak geliştirilmektedir. Eğitim amaçlıdır.
