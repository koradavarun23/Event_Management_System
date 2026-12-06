# ==============================================================================
# Dockerfile for Nginx Frontend (Static SPA + /api Reverse Proxy)
# ==============================================================================

FROM nginx:1.27-alpine

LABEL maintainer="Varun Korada"
LABEL description="Frontend UI + Nginx API Proxy for College Event Management System"
LABEL version="1.0.0"

# Copy static frontend assets
COPY index.html /usr/share/nginx/html/index.html
COPY css/ /usr/share/nginx/html/css/
COPY js/ /usr/share/nginx/html/js/

# In container deployments (Docker Compose / Kubernetes), Nginx proxies /api to backend
RUN printf 'window.APP_CONFIG = {\n  API_BASE_URL: "/api"\n};\n' > /usr/share/nginx/html/js/config.js

# Nginx template substituted at container startup using BACKEND_URL env var
COPY nginx.conf.template /etc/nginx/templates/default.conf.template

ENV BACKEND_URL=http://backend-service:8081
ENV NGINX_ENVSUBST_FILTER=BACKEND_URL

EXPOSE 80
