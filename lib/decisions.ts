import {mkdir,readFile,writeFile} from "node:fs/promises";import path from "node:path";
export type Decision={productId:string;status:"accepted"|"rejected";suggestedPrice:number;updatedAt:string};const file=path.join(process.cwd(),"data","recommendation-decisions.json");
export async function readDecisions():Promise<Decision[]>{await mkdir(path.dirname(file),{recursive:true});try{return JSON.parse(await readFile(file,"utf8")) as Decision[]}catch{return []}}
export async function saveDecision(item:Decision){const list=await readDecisions(),i=list.findIndex(x=>x.productId===item.productId);if(i<0)list.unshift(item);else list[i]=item;await writeFile(file,JSON.stringify(list,null,2),"utf8");return item}
