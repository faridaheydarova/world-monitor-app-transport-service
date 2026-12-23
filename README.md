# Transport Service: gəmilərin canlı xəritəsi

Baltik dənizindəki gəmilərin canlı mövqeyini toplayan, saxlayan və xəritədə göstərən servis.

## İmkanlar
- Gəmi mövqelərini hər dəqiqə Digitraffic-dən yükləyir
- Səhv AIS dəyərlərini təmizləyir, dublikat yazmır
- 7 gündən köhnə mövqeləri silir
- REST API və canlı xəritə təqdim edir
- Gəmini ad və ya MMSI ilə tapır

## Texnologiyalar
Java 21, Spring Boot 4, PostgreSQL + PostGIS, Liquibase, Leaflet, OpenStreetMap, Docker

## Docker ilə başlatmaq
1. `world-monitor-transport` qovluğunda `.env` faylı yaradın:
   ```
   DB_PASSWORD=oz_parolunuz
   ```
2. Həmin qovluqda işə salın:
   ```
   docker compose up --build
   ```
3. Təxminən 30 saniyə sonra http://localhost:8081 ünvanını açın.

## Docker olmadan başlatmaq
Java 21 və PostGIS quraşdırılmış PostgreSQL lazımdır. `transport_db` bazasını və `transport_app` istifadəçisini yaradın, `.env` faylını yazın, sonra:
```
./gradlew bootRun
```

## API
| Ünvan | Nə qaytarır |
| --- | --- |
| `GET /api/v1/vessels` | Bütün gəmilərin son mövqeyi |
| `GET /api/v1/vessels/{mmsi}` | Bir gəminin məlumatı |
| `GET /api/v1/vessels/{mmsi}/track` | Gəminin keçdiyi yol |

Sənəd səhifəsi: http://localhost:8081/swagger-ui.html

## Məhdudiyyətlər
- Yalnız Finlandiya və Baltik dənizi ətrafı
- Gəminin növü məlumdur, konkret yükü yox

## Data mənbəyi
Fintraffic / [digitraffic.fi](https://www.digitraffic.fi), CC BY 4.0. Xəritə: © OpenStreetMap contributors.