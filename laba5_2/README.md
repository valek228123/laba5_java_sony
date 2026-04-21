# ЛР: Клиент–сервер (Культурный центр) — модуль бронирования

Тема: **управление культурным центром мероприятий** с модулем **бронирования мероприятия**.  
Сеть: **Socket + ObjectInputStream/ObjectOutputStream**, обмен объектами `Request/Response`, поле `data` — **JSON-строка**.

## Структура

- `server/` — серверная часть (Maven)
- `client/` — клиентская часть (Maven)

Общие (одинаковые по пакетам/именам) классы на клиенте и сервере:
- `com.server.enums.Operation`
- `com.server.network.Request`
- `com.server.network.Response`

Это важно для Java-сериализации.

## Операции

Обязательные операции (как в задании):
- `CREATE_BOOKING`
- `UPDATE_BOOKING`
- `DELETE_BOOKING`
- `GET_USER_BOOKINGS`
- `GET_ALL_BOOKINGS`

Служебная операция для корректного выхода:
- `DISCONNECT`

## Запуск (IntelliJ IDEA)

Из-за того, что `mvn` может быть не добавлен в PATH, проще запускать из IDE.

### Сервер

Открой проект `server/` и запусти класс:
- `com.server.network.Server`

Порт берётся из `server/src/main/resources/server.properties`:
- `SERVER_PORT = 6666`

### Клиент

Открой проект `client/` и запусти класс:
- `com.Main`

IP/порт берутся из `client/src/main/resources/server.properties`:
- `SERVER_IP = 127.0.0.1`
- `SERVER_PORT = 6666`

## Демонстрация через консоль

После запуска клиента появится меню:
- `1) CREATE_BOOKING`
- `2) UPDATE_BOOKING`
- `3) DELETE_BOOKING`
- `4) GET_USER_BOOKINGS`
- `5) GET_ALL_BOOKINGS`
- `0) DISCONNECT / exit`

## Формат JSON в `Request.data`

Везде ниже JSON передаётся строкой в `Request.data`.

### CREATE_BOOKING

Отправляется объект `Booking` (id можно не указывать):

```json
{
  "eventTitle": "Концерт классической музыки",
  "date": "2026-04-07",
  "time": "18:30",
  "userLastName": "Иванова",
  "culturalCenterName": "ЦКиО Центральный"
}
```

### UPDATE_BOOKING

Отправляется `Booking` **с обязательным** `id`.  
Поля, которые не нужно менять, можно не передавать или передать `null`/пустыми (в консоли клиента можно просто нажать Enter).

```json
{
  "id": 1,
  "time": "19:00"
}
```

### DELETE_BOOKING

Отправляется payload с `id`:

```json
{ "id": 1 }
```

### GET_USER_BOOKINGS

Отправляется payload с фамилией:

```json
{ "lastName": "Иванова" }
```

### GET_ALL_BOOKINGS

`data = null`

## Что хранится на сервере

CRUD реализован на стороне сервера, данные бронирований сохраняются **в коллекции** (in-memory) на время работы сервера.

