# Deploy PricePulse on Railway

The app and Java search run as separate services. Catalogue, admin password hash and recommendation decisions persist on the web service volume. Use one web replica with file storage.

## Web service
1. Create a Railway project from GitHub repository Sanskar-builds/price-pulse-ai, branch main.
2. Keep service root at repository root; root Dockerfile is detected.
3. Set health check path /api/health.
4. Mount a volume at /app/data.
5. Add ADMIN_SESSION_SECRET with a random value. PowerShell generator: [Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(48))
6. Add JAVA_API_URL after Java setup: http://${{pricepulse-search.RAILWAY_PRIVATE_DOMAIN}}:8080
7. OPENAI_API_KEY is optional.

## Java service
1. Add a second service from the same repository and branch. Name it exactly pricepulse-search.
2. Keep root at the repository root. Set Dockerfile path to backend/Dockerfile (service variable RAILWAY_DOCKERFILE_PATH=backend/Dockerfile).
3. Set PRICEPULSE_JAVA_PORT=8080 and health check path /api/health.
4. Do not generate a public domain for Java; web calls it through private networking.
5. Set web JAVA_API_URL to the Java private domain and port 8080.

## Finish
1. Generate a public domain for the web service.
2. Open https://your-domain/setup-admin and create the admin account (password minimum 12 characters).
3. Sign in at /login. Product search is proxied through web, not the visitor's localhost.
4. Enable GitHub autodeploy for both services if desired.

This file-backed setup with a persistent volume is for a single-instance hackathon demo. Keep one web replica; before multi-instance/business production, migrate to a managed database and identity provider. Sample prices/catalogue are fictional HackNova demo data. Copilot uses rules without OPENAI_API_KEY.

Railway Free includes $5 monthly usage and Hobby is $5/month, plus resource charges. Check current [Railway pricing](https://docs.railway.com/pricing/plans); two services may exceed the free allowance.
