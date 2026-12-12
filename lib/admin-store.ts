import {existsSync,readFileSync,writeFileSync} from "node:fs";import path from "node:path";import {randomBytes,scryptSync,timingSafeEqual} from "node:crypto";
const file=path.join(process.cwd(),"data","admin.json");type Stored={email:string;salt:string;hash:string};
export function adminExists(){return existsSync(file)}
export function createAdmin(email:string,password:string){if(adminExists())return false;const salt=randomBytes(16).toString("hex"),hash=scryptSync(password,salt,64).toString("hex");writeFileSync(file,JSON.stringify({email:email.toLowerCase(),salt,hash} satisfies Stored,null,2),{flag:"wx"});return true}
export function verifyAdmin(email:string,password:string){if(!adminExists())return false;const saved=JSON.parse(readFileSync(file,"utf8")) as Stored;const actual=scryptSync(password,saved.salt,64);const expected=Buffer.from(saved.hash,"hex");return email.toLowerCase()===saved.email&&actual.length===expected.length&&timingSafeEqual(actual,expected)}
