import { createHmac, timingSafeEqual } from "node:crypto";
import { cookies } from "next/headers";
const name="pricepulse_admin";
function sign(){const key=process.env.ADMIN_SESSION_SECRET;if(!key)throw new Error("Missing ADMIN_SESSION_SECRET");return createHmac("sha256",key).update("pricepulse-admin-v1").digest("hex");}
export async function setAdminSession(){(await cookies()).set(name,sign(),{httpOnly:true,sameSite:"lax",secure:process.env.NODE_ENV==="production",path:"/",maxAge:43200});}
export async function clearAdminSession(){(await cookies()).delete(name);}
export async function isAdminSession(){const value=(await cookies()).get(name)?.value;if(!value||!process.env.ADMIN_SESSION_SECRET)return false;const a=Buffer.from(value),b=Buffer.from(sign());return a.length===b.length&&timingSafeEqual(a,b);}
