import {NextResponse} from "next/server";import {clearAdminSession,isAdminSession} from "@/lib/auth";
export async function GET(){return NextResponse.json({authenticated:await isAdminSession()})}export async function DELETE(){await clearAdminSession();return NextResponse.json({ok:true})}
