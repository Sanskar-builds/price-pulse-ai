import {NextResponse} from "next/server";import {marketSignals,visibleProducts} from "@/lib/insights";
export async function GET(){const products=await visibleProducts();return NextResponse.json({signals:marketSignals(products),asOf:new Date().toISOString(),refreshSeconds:15,scope:products[0]?.source.includes("Synthetic")?"public-demo":"business-catalogue"})}
