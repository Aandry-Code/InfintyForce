# Infinite Force Gym - Frontend (Angular + Tailwind CSS)

Frontend moderno construido con **Angular Standalone Components**, **Signals**, **Reactive Forms**, **HttpClient** (con interceptor JWT funcional) y **Tailwind CSS** local.

---

## Levantar el Stack Completo desde Visual Studio Code

1. **Terminal 1 — Backend (Spring Boot en puerto `8080`):**
   ```powershell
   cd D:\andry\cursos\Integrador\InfiniForceFinal\backend
   .\mvnw.cmd spring-boot:run
   ```
2. **Terminal 2 — Frontend (Angular en puerto `4200`):**
   ```powershell
   cd D:\andry\cursos\Integrador\InfiniForceFinal\frontend
   npm start
   ```
3. Abre tu navegador en: **`http://localhost:4200`**

---

## Comandos Útiles

```powershell
# Compilar build de producción
npm run build

# Ejecutar pruebas unitarias (Vitest)
npx ng test --watch=false
```
