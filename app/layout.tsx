import type { Metadata } from "next";
import "./globals.css";
import AccentProvider from "@/components/accent-provider";

export const metadata: Metadata = {
  title: "PricePulse — Pricing intelligence",
  description: "Clear pricing decisions for independent businesses.",
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return <html lang="en"><body><AccentProvider/>{children}</body></html>;
}
