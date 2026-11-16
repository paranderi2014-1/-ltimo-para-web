# Despliegue en Vercel desde GitHub — LEX IA Paraguay (www.lexiapy.com)

Este repositorio incluye la plataforma web empresarial estática completa en `public/` junto con la función serverless de IA en `api/chat.js` y la configuración de enrutamiento en `vercel.json`.

## Pasos para publicar en Vercel

1. Sube el proyecto completo a tu repositorio de GitHub (`git add . && git commit -m "Deploy web LEX IA Paraguay" && git push`).
2. Ingresa a [Vercel](https://vercel.com), selecciona **Add New... > Project** e importa tu repositorio de GitHub.
3. En la configuración del proyecto en Vercel:
   - **Framework Preset:** `Other` (Vercel detecta automáticamente `vercel.json` y el directorio `public/`).
   - **Build Command:** déjalo vacío / predeterminado.
   - **Output Directory:** `public` (ya declarado en `vercel.json`).
4. En **Environment Variables** agrega (opcional pero recomendado para respuestas generativas en vivo):
   - `GEMINI_API_KEY`: tu clave de Google AI Studio / Gemini API.
   - `GEMINI_MODEL` *(opcional)*: `gemini-2.5-flash` (valor predeterminado).
   - Si no defines `GEMINI_API_KEY`, el endpoint `/api/chat` activa automáticamente el motor jurídico paraguayo local de respaldo sin errores ni interrupciones.
5. Presiona **Deploy** y vincula tu dominio personalizado (`www.lexiapy.com`) desde **Settings > Domains**.
