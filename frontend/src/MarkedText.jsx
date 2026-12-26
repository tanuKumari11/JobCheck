/** Shows a message with its warning words marked. Each mark has the number of the reason it belongs to. */
export default function MarkedText({ text, warnings, active, onHover }) {
  // For each letter, remember which warning it belongs to. The first (strongest) warning wins.
  const owner = new Array(text.length).fill(-1);
  warnings.forEach((w, number) => w.evidence.forEach(({ start, end }) => {
    for (let i = start; i < end; i++) if (owner[i] === -1) owner[i] = number;
  }));

  const pieces = [];
  for (let start = 0, i = 1; i <= text.length; i++) {
    if (i === text.length || owner[i] !== owner[start]) {
      pieces.push({ start, number: owner[start], words: text.slice(start, i) });
      start = i;
    }
  }
  return pieces.map((p) => (p.number === -1 ? p.words : (
    <mark key={p.start} className={active === p.number ? 'on' : ''}
      onMouseEnter={() => onHover?.(p.number)} onMouseLeave={() => onHover?.(-1)}>
      {p.words}<sup>{p.number + 1}</sup>
    </mark>
  )));
}
