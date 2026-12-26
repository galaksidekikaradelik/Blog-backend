# Blog Platform Backend API

PDF spesifikasiyasına uyğun MVP backend: Java 21, Spring Boot 3.5.6, Maven və PostgreSQL.

## Layihənin açılması
1. ZIP-i çıxarın.
2. IntelliJ IDEA -> Open -> `api` qovluğunu seçin.
3. Project SDK olaraq Java 21 seçin.
4. Maven layihəsinin dependency-ləri yükləməsini gözləyin.

## PostgreSQL quraşdırılması
PostgreSQL-də `blog_db` adlı database yaradın:

```sql
CREATE DATABASE blog_db;
```

`src/main/resources/application.yaml` faylında DB username/password-u dəyişin. Default:
- URL: `jdbc:postgresql://localhost:5432/blog_db`
- Username: `postgres`
- Password: `postgres`

Daha təhlükəsiz variant üçün `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` environment variable-larından istifadə edin.

## İşə salmaq
```bash
mvn clean spring-boot:run
```

Swagger:
- http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

## Endpoint-lər

### Categories
- GET `/api/v1/categories`
- GET `/api/v1/categories/{id}`
- POST `/api/v1/categories`
- PUT `/api/v1/categories/{id}`
- DELETE `/api/v1/categories/{id}`

POST/PUT nümunəsi:
```json
{
  "name": "Texnologiya",
  "slug": "texnologiya",
  "description": "Texnologiya xəbərləri"
}
```

### Posts
- GET `/api/v1/posts?page=1&limit=10&category_id={uuid}&tag={slug}&status=PUBLISHED&search=java&sort=newest`
- GET `/api/v1/posts/{idOrSlug}`
- POST `/api/v1/posts`
- PUT `/api/v1/posts/{id}`
- DELETE `/api/v1/posts/{id}`

POST/PUT nümunəsi:
```json
{
  "category_id": "CATEGORY_UUID",
  "title": "Spring Boot ilə REST API",
  "content": "<p>Məqalənin mətni</p>",
  "author_name": "Müəllif",
  "cover_image_url": "https://example.com/cover.jpg",
  "status": "PUBLISHED",
  "slug": "spring-boot-rest-api",
  "tag_ids": []
}
```

### Tags
- GET `/api/v1/tags`
- POST `/api/v1/tags`
- DELETE `/api/v1/tags/{id}`

POST nümunəsi:
```json
{ "name": "Java", "slug": "java" }
```

### Comments
- GET `/api/v1/posts/{postId}/comments?page=1&limit=10`
- POST `/api/v1/posts/{postId}/comments`
- DELETE `/api/v1/comments/{id}`

POST nümunəsi:
```json
{
  "author_name": "Ad Soyad",
  "author_email": "test@example.com",
  "content": "Çox faydalı məqalədir."
}
```

Şərh siyahısı cavabında `authorEmail` qəsdən qaytarılmır.

## Cavab formatı
Uğurlu cavab:
```json
{
  "success": true,
  "data": {},
  "meta": null
}
```
Səhifələnmiş cavabda `meta` page, limit, totalItems, totalPages məlumatlarını daşıyır.
Xəta cavabı `success:false` və `error:{code,message,details}` formatındadır.

## Qeydlər
- MVP mərhələsində Login/JWT/RBAC yoxdur.
- `page` 1-dən başlayır, `limit` 1-50 aralığındadır.
- Məqalə detalları oxunanda `viewsCount` artır.
- Kateqoriyada məqalə varsa kateqoriya silinmir (409).
- Şərh yalnız PUBLISHED məqaləyə əlavə olunur.
- Məqalə silinəndə əlaqəli şərhlər cascade ilə silinir; post_tags əlaqəsi də JPA tərəfindən idarə olunur.
- `content` və comment content Jsoup Safelist vasitəsilə HTML sanitizasiyasından keçirilir.
- Hibernate `ddl-auto: update` development üçündür; production-da Flyway/Liquibase migration istifadə edin.
