# ---------- Étape 1 : compilation Angular avec Node ----------
FROM node:22-alpine AS build
WORKDIR /app
# Les dépendances sont installées d'abord pour profiter du cache Docker
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
RUN npx ng build --configuration production

# ---------- Étape 2 : service des fichiers statiques avec Nginx ----------
FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/frontend/browser /usr/share/nginx/html
EXPOSE 80
HEALTHCHECK --interval=10s --timeout=3s --retries=5 CMD wget -qO- http://localhost/ > /dev/null || exit 1
