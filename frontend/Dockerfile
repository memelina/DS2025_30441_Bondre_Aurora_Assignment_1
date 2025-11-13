# =========================
# Step 1: Build stage
# =========================
FROM node:20-alpine AS build

# Setăm folderul de lucru
WORKDIR /app

# Copiem doar fișierele de dependințe
COPY package*.json ./

# Instalăm dependințele
RUN npm install

# Copiem restul codului sursă
COPY . .

# Dezactivăm CI pentru build (previne eroarea cu CSS Minimizer)
ENV CI=false

# Construim aplicația pentru producție
RUN npm run build

# =========================
# Step 2: Serve stage
# =========================
FROM nginx:alpine

# Copiem build-ul în Nginx
COPY --from=build /app/build /usr/share/nginx/html

# Copiem configurația Nginx pentru SPA (optional)
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Expunem portul 80
EXPOSE 80

# Pornim Nginx
CMD ["nginx", "-g", "daemon off;"]
