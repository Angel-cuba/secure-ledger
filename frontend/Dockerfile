# Stage 1: Build the Vue application.
FROM node:24-alpine AS build

WORKDIR /app

# Copy dependency manifests first to improve Docker layer caching.
COPY package.json package-lock.json ./

# Install dependencies using the committed lock file.
RUN npm ci

# Copy the frontend source code and configuration.
COPY . .

# Configure the API base URL at build time.
# Use a relative path to route requests through the Nginx reverse proxy.
# This keeps the frontend independent of the deployment hostname.
ARG VITE_API_BASE_URL=/api/v1
ENV VITE_API_BASE_URL=${VITE_API_BASE_URL}

# Type-check and compile the production application.
RUN npm run build


# Stage 2: Serve the compiled application using Nginx.
FROM nginx:alpine

# Copy the custom Nginx configuration for SPA routing.
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Copy only the production build artifacts.
COPY --from=build /app/dist/ /usr/share/nginx/html/

# Document the internal HTTP port.
EXPOSE 80

# Run Nginx in the foreground.
CMD ["nginx", "-g", "daemon off;"]