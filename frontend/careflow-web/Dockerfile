FROM node:22-alpine AS build

WORKDIR /app
COPY frontend/careflow-web/package.json frontend/careflow-web/package-lock.json ./
RUN npm ci
COPY frontend/careflow-web/ ./
RUN npm run build

FROM nginx:alpine
RUN apk add --no-cache curl
COPY frontend/careflow-web/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
HEALTHCHECK --interval=15s --timeout=5s --start-period=10s --retries=3 CMD curl --fail --silent http://127.0.0.1/ || exit 1
