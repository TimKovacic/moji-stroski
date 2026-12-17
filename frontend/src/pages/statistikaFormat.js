// Skupne funkcije za prikaz statistike (N7, N8)

// 12.5 -> "12,50 €"
export function formatirajZnesek(znesek) {
  return new Intl.NumberFormat('sl-SI', {
    style: 'currency',
    currency: 'EUR',
  }).format(Number(znesek))
}

// 25 -> "25,00 %"; null (ni mogoče izračunati) -> "–"
export function formatirajOdstotek(odstotek) {
  if (odstotek === null || odstotek === undefined) {
    return '–'
  }
  return `${Number(odstotek).toLocaleString('sl-SI', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  })} %`
}

// "2026-11" -> "november 2026"
export function imeMeseca(mesec) {
  const [leto, stevilka] = mesec.split('-').map(Number)
  return new Date(leto, stevilka - 1, 1).toLocaleDateString('sl-SI', {
    month: 'long',
    year: 'numeric',
  })
}