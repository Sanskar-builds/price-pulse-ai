# PricePulse Java search API

Compile and start with JDK 27 installed at `C:\Program Files\Java\jdk-27`:

```powershell
.\backend\run-java.bat
```

It reads the original synthetic HackNova CSVs from `sample-data/price-pulse/` and exposes:

- `GET http://localhost:8080/api/health`
- `GET http://localhost:8080/api/products/search?q=honey`

The search endpoint returns Alex Rivera's fictional GreenLeaf catalogue, monthly sales/price history, and competitor listings with prices normalized to the same pack size. The Next.js screen at `/products` calls this Java API. This endpoint currently serves the public synthetic starter data only; authenticated admin APIs remain on the existing Next.js backend until their migration is implemented.
