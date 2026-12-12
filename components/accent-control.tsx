"use client";

import { useEffect, useState } from "react";
import { Palette } from "lucide-react";

const palettes = [
  { id: "teal", label: "Ocean teal" },
  { id: "indigo", label: "Indigo" },
  { id: "citrus", label: "Citrus" },
] as const;

export default function AccentControl() {
  const [index, setIndex] = useState(0);

  useEffect(() => {
    const saved = window.localStorage.getItem("pricepulse-accent");
    const found = palettes.findIndex((palette) => palette.id === saved);
    const next = found >= 0 ? found : 0;
    setIndex(next);
    document.documentElement.dataset.accent = palettes[next].id;
  }, []);

  function cyclePalette() {
    const next = (index + 1) % palettes.length;
    setIndex(next);
    document.documentElement.dataset.accent = palettes[next].id;
    window.localStorage.setItem("pricepulse-accent", palettes[next].id);
  }

  return (
    <button
      className="icon-button tiny accent-control"
      type="button"
      onClick={cyclePalette}
      aria-label={"Color palette: " + palettes[index].label + ". Change palette"}
      title={"Color palette: " + palettes[index].label}
    >
      <Palette size={16} aria-hidden="true" />
    </button>
  );
}
