// Local development default: talks directly to Spring Boot backend on port 8081.
// In Docker / Kubernetes (Nginx container), this file is replaced at container build/start with '/api'.
window.APP_CONFIG = {
  API_BASE_URL: 'http://localhost:8081/api'
};
