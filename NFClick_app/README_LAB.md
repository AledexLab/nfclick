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
python3 loadtest/summarize.py results/lab0-baseline 60

>./mvnw clean test
архитектурные тесты

docker compose down -v
docker compose up -d
