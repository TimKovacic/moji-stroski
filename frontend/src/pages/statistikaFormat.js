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