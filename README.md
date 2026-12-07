# Калькулятор на Java 17

Калькулятор выполняет операции по порядку ввода. Команда `C` начинает новый расчёт, `S` завершает сеанс.

## Локальный запуск

```bash
mvn package
printf '%s\n' '2 + 3 * 4 S' | java -jar target/calculator-1.0.0.jar
```

Результат по шагам: `5.0` и `20.0`.

## Docker и HTTP API

```bash
docker build -t calculator:local .
bash tests/e2e/calculator.sh calculator:local
docker run --rm -d -p 127.0.0.1:8080:8080 calculator:local --http
```

Запрос к работающему контейнеру:

```bash
curl --fail --data '2 + 3 * 4 S' http://127.0.0.1:8080/calculate
```

## CI/CD и деплой

[GitHub Actions](.github/workflows/ci-cd.yml) запускает проверки безопасности, JUnit, сборку образа и HTTP E2E. При push или ручном запуске на `master` и `hw-3` проверенный образ публикуется в `ghcr.io/lenchitskiy-yuliy/mifi-devops` с тегом SHA коммита. [Ansible](deploy/calculator.yml) разворачивает его по digest и проверяет расчёт на сервере.

Для деплоя нужны SSH на порту 22, Docker Engine с CLI, Python 3 с пакетом `requests` и свободный порт `127.0.0.1:8080`. У SSH-пользователя должен быть доступ к Docker.

| GitHub Actions Secret | Значение |
| --- | --- |
| `DEPLOY_HOST` | Адрес сервера |
| `DEPLOY_USER` | Имя SSH-пользователя |
| `DEPLOY_SSH_KEY` | Приватный ключ CI. Публичный ключ добавляется в `~/.ssh/authorized_keys` пользователя |
| `DEPLOY_KNOWN_HOSTS` | Строка `calculator-server <тип ключа> <публичный ключ хоста>`, полученная на сервере |
