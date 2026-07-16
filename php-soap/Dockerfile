FROM php:8.3-apache

RUN apt-get update && apt-get install -y --no-install-recommends \
    libpq-dev \
    libxml2-dev \
    && docker-php-ext-install pdo pdo_pgsql soap \
    && apt-get clean && rm -rf /var/lib/apt/lists/*

COPY src/ /var/www/html/

EXPOSE 80
