// Skupne pomožne funkcije za prikaz nasvetov (PU-08)

export const POMEMBNOSTI = [
  { vrednost: 'NIZKA', oznaka: 'Nizka' },
  { vrednost: 'SREDNJA', oznaka: 'Srednja' },
  { vrednost: 'VISOKA', oznaka: 'Visoka' },
]

export function oznakaPomembnosti(pomembnost) {
  const najdena = POMEMBNOSTI.find((p) => p.vrednost === pomembnost)
  return najdena ? najdena.oznaka : pomembnost
}

export function formatirajDatumCas(datum) {
  if (!datum) return ''
  return new Date(datum).toLocaleString('sl-SI', {
    day: 'numeric',
    month: 'numeric',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  })
}