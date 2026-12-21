# NFClick: запуск лабораторной

```bash
docker compose up -d --build          # запуск одной командой
./loadtest/seed.sh 1000000            # тестовые данные
./loadtest/measure_startup.sh         # время запуска (3 раза)
./loadtest/run_benchmark_another.sh lab0-baseline 100 400 800 1000000

git add -A && git commit -m "ЛР0: baseline"
git tag -a lab0-baseline -m "ЛР0 baseline"
git push && git push origin lab0-baseline
```
Baseline не изменять: следующие лабораторные начинаются с него.


./loadtest/run_benchmark.sh lab0-baseline 790 420 730 1000000 3

>./mvnw clean test
архитектурные тесты

docker compose down -v
docker compose up -d

## ЛР2: REST-декомпозиция

В `docker-compose.yml` компонент `tagscan` запускается отдельным контейнером
(`tagscan-service`, порт `8081`). Внешний маршрут `/api/scans` на основном
приложении (`8080`) сохранён как REST-шлюз; остальные сценарии приложения не
зависят от доступности этого сервиса. Контракт: [docs/openapi/tagscan-v1.yaml](docs/openapi/tagscan-v1.yaml).

Для создания скана используйте стабильный ключ при повторах:

```bash
curl -i -X POST http://localhost:8080/api/scans \
  -H 'Content-Type: application/json' \
  -H 'Idempotency-Key: scan-event-001' \
  -H 'X-Request-ID: scan-event-001' \
  -d '{"tag_uid":"T00000001","device_id":"reader-1"}'
```

Повтор с теми же заголовками и телом возвращает `201`, не создавая вторую запись;
тот же ключ с другим телом возвращает `409`. Прямой вызов сервиса доступен на
`http://localhost:8081/api/scans`. Таймауты шлюза настраиваются переменными
`TAGSCAN_CONNECT_TIMEOUT` (по умолчанию 250 мс) и `TAGSCAN_READ_TIMEOUT`
(текущее значение по умолчанию — 3000 мс).

Сравнить прямой REST-вызов и вызов через шлюз для нескольких запросов на одну
итерацию можно так:

```bash
mkdir -p results/lab2-rest
k6 run -e CALLS=1 --summary-export results/lab2-rest/network_calls_1.json \
  loadtest/measure_tagscan_hops.js
k6 run -e CALLS=5 --summary-export results/lab2-rest/network_calls_5.json \
  loadtest/measure_tagscan_hops.js
```

Для проверки отказоустойчивости остановите `tagscan-service`: `GET /api/balances`
должен продолжить работать, а `/api/scans` через шлюз должен быстро вернуть
`503`/`504`. Запустите сервис обратно командой
`docker compose up -d tagscan-service`. Не запускайте Grafana во время замеров.

## ЛР4: распределённые системы

Поднимите стек ЛР4 отдельным Compose-наложением. Оно запускает четыре реплики
TagScan, HAProxy для REST/gRPC, активные readiness-проверки и ограниченные
повторы; обычный Compose ЛР2/ЛР3 остаётся без изменений.

```bash
docker compose -f docker-compose.yml -f docker-compose.lab4.yml up -d --build
```

Внешний gateway остаётся на `http://localhost:8080`. Для диагностики доступны
балансировщик REST `http://localhost:8082`, балансировщик gRPC
`localhost:9091` и статистика HAProxy `http://localhost:8404/stats`.
Проверки состояния экземпляров используют `/actuator/health`.

Полный эксперимент (1/2/4 экземпляра, отказ одной реплики под нагрузкой и
network partition с проверкой idempotency) запускается так:

```bash
bash loadtest/run_lab4_distributed.sh
```

Понадобятся запущенный Docker Engine, Docker Compose, k6 и Python 3. Скрипт
временно останавливает Grafana,
добавляет и затем удаляет только тестовые строки с префиксом `lab4-bench-`,
проверяет восстановление сети и оставляет все четыре реплики запущенными.
Чтобы защитить измерения от перезаписи, скрипт останавливается, если в каталоге
результатов уже есть данные; перед повторным прогоном сохраните их отдельно.
Результаты сохраняются в `results/lab4-distributed/`; отчёт — в
`documents/lab4_report.md`. Для графиков ЛР4 используйте профиль monitoring:

```bash
docker compose -f docker-compose.yml -f docker-compose.lab4.yml \
  --profile monitoring up -d grafana benchmark-results
```

Не запускайте Grafana во время замеров.

## Сравнение результатов в Grafana

После теста запустите Grafana командой
`docker compose --profile monitoring up -d grafana`.
Откройте [http://localhost:3000](http://localhost:3000) и войдите как `admin` /
`admin` (смените пароль при первом входе). Дашборд **NFClick benchmark comparison**
показывает результаты по тегам экспериментов: сценарий, целевой RPS, throughput,
перцентили задержки и долю ошибок. На нём также есть столбчатые графики сравнения
throughput и p50 между ЛР1 и последним доступным прогоном ЛР2.
Для ЛР3 на дашборд добавлены отдельные панели throughput и p50 для прямого REST,
прямого gRPC streaming и обоих вариантов через REST gateway; результаты группируются
по размеру набора и числу VU.

Оба скрипта бенчмарка автоматически обновляют сводные CSV и `results/comparison.csv`
после теста, а также CSV-источники для графиков `results/comparison-throughput.csv`
и `results/comparison-p50.csv`. Результаты всех директорий `results/<tag>` сравниваются
в одной таблице; графики показывают ЛР1 и последний тег `lab2-rest-rerunN`
(либо `lab2-rest`, если повторных прогонов нет). Grafana перечитывает данные каждые
30 секунд. Обычный
`docker compose up -d --build` не запускает Grafana, чтобы не добавлять мониторинговую
нагрузку во время замеров. Для существующих результатов CSV уже подготовлен.

## ЛР3: gRPC для внутренних вызовов TagScan

Внешний `POST/GET /api/scans` остаётся REST API. Для переключения внутреннего
вызова основного приложения используйте:

```bash
TAGSCAN_TRANSPORT=grpc docker compose up -d --no-deps --force-recreate app
# вернуть режим REST
TAGSCAN_TRANSPORT=rest docker compose up -d --no-deps --force-recreate app
```

gRPC endpoint TagScan доступен локально на `localhost:9090`; REST endpoint
сервиса — на `localhost:8081`. Полный сравнительный прогон потокового получения
сканов (REST/gRPC напрямую и через REST gateway; 10, 1 000 и 10 000 записей;
1 и 4 VU) запускается так:

```bash
bash loadtest/run_grpc_comparison.sh
```

Скрипт сохраняет сводку и статистику контейнеров в `results/lab3-grpc/`,
удаляет созданные им строки и возвращает gateway к REST при завершении. На время
замеров не запускайте Grafana. Подробности решения и выводы: [отчёт ЛР3](documents/lab3_report.md).
