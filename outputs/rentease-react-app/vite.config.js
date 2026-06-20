import { defineConfig } from "vite";

export default defineConfig({
  server: {
    port: 5173,
    proxy: {
      "/auth": "http://localhost:8081",
      "/users": "http://localhost:8082",
      "/properties": "http://localhost:8083",
      "/bookings": "http://localhost:8084",
      "/payments": "http://localhost:8085",
      "/notifications": "http://localhost:8086"
    }
  }
});
