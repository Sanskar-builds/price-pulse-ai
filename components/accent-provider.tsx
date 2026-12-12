"use client";

import { useEffect } from "react";

const allowed = new Set(["teal", "indigo", "citrus"]);

export default function AccentProvider() {
  useEffect(() => {
    const saved = window.localStorage.getItem("pricepulse-accent");
    if (saved && allowed.has(saved)) document.documentElement.dataset.accent = saved;
  }, []);

  return null;
}
