export const boards = [
  { id: "cbse", name: "CBSE", fullName: "Central Board of Secondary Education", short: "CBSE Chemistry Practical Course", color: "from-sky-500 to-blue-700", icon: "🧪" },
  { id: "icse", name: "ICSE", fullName: "Indian Certificate of Secondary Education", short: "ICSE Chemistry Practical Course", color: "from-violet-500 to-indigo-700", icon: "⚗️" },
  { id: "rbse", name: "RBSE", fullName: "Rajasthan Board of Secondary Education", short: "RBSE Chemistry Practical Course", color: "from-orange-500 to-rose-600", icon: "🔬" },
  { id: "hsc", name: "HSC", fullName: "Higher Secondary Certificate", short: "HSC Chemistry Practical Course", color: "from-emerald-500 to-teal-700", icon: "🧫" },
  { id: "gseb", name: "GSEB", fullName: "Gujarat Secondary and Higher Secondary Education Board", short: "GSEB Chemistry Practical Course", color: "from-amber-500 to-orange-700", icon: "🧪" }
];

// Starter catalogue: replace these titles and descriptions with your verified
// syllabus-aligned practical list for each board before publishing.
export const practicals = Array.from({ length: 149 }, (_, i) => ({
  id: i + 1,
  title: `Chemistry Practical ${String(i + 1).padStart(3, "0")}`,
  topic: ["Volumetric Analysis", "Qualitative Analysis", "Salt Analysis", "Chemical Kinetics", "Preparation and Properties"][i % 5],
  description: "Add the experiment aim, apparatus, chemicals, procedure, observations, calculations, result and precautions here.",
  duration: "10–20 min",
  level: i < 30 ? "Foundation" : i < 100 ? "Intermediate" : "Advanced"
}));
