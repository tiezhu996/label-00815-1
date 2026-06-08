FROM postgres:15-alpine
ENV POSTGRES_DB=english_learning
ENV POSTGRES_USER=postgres
ENV POSTGRES_PASSWORD=postgres123
ENV LANG=C.UTF-8
ENV LC_ALL=C.UTF-8
COPY init.sql /docker-entrypoint-initdb.d/
EXPOSE 5432
