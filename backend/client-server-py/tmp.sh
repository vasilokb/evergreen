# !/bin/bash

# этот файл чтоб локально запустить контейнер
# c подключением к локальной базе данных на хост машине
# без docker-compose
# переменные из .env
# DB_NAME=
# DB_USER=
# DB_PASSWORD=
# DB_HOST=127.0.0.1
# DB_PORT=5432

docker run --rm -it \
  --network=host \
  --env-file .env \
  client-server-py:latest

# должен отзываться по этому адресу
# http://127.0.0.1:8001/docs#/ 
