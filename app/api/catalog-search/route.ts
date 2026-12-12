import {NextResponse} from "next/server";
export const dynamic="force-dynamic";
export async function GET(request:Request){
 const base=(process.env.JAVA_API_URL||"http://localhost:8080").replace(/\/$/,"");
 const target=new URL("/api/products/search",base);
 target.searchParams.set("q",new URL(request.url).searchParams.get("q")||"");
 try{const response=await fetch(target,{cache:"no-store",signal:AbortSignal.timeout(10000)});return NextResponse.json(await response.json(),{status:response.status})}
 catch{return NextResponse.json({error:"Java search service is unavailable. Check JAVA_API_URL and the backend service."},{status:502})}
}
