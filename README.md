# PricePulse

AI-assisted pricing intelligence for small businesses.

## Start locally

1. Install Node.js LTS.
2. Run `npm install` and then `npm run dev`.
3. Open http://localhost:3000.

## Admin access

On first use, open http://localhost:3000/setup-admin and create your own email and password (minimum 12 characters). The password is stored as a salted scrypt hash in the ignored local file `data/admin.json`. Later sign in at http://localhost:3000/login.

## Pricing copilot

Open http://localhost:3000/assistant. Public visitors receive synthetic demo data; signed-in admin uses the private local catalogue. To enable model-generated answers, add `OPENAI_API_KEY` to `.env.local` and optionally set `OPENAI_MODEL`, then restart the dev server. Never commit `.env.local` or business data.

## Storage and deployment

The current file-backed store (`data/products.json`) is for this local demo only. Before deployment or multi-user use, replace it with a hosted database and managed authentication. Competitor prices are synthetic sample data and include source dates.
