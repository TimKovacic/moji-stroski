import { formatirajOdstotek, formatirajZnesek } from './statistikaFormat'

function razredRazlike(razlika) {
  if (Number(razlika) > 0) return 'razlika-vec'
  if (Number(razlika) < 0) return 'razlika-manj'
  return ''
}

function predznak(razlika) {
  return Number(razlika) > 0 ? '+' : ''
}

// N8: primerjava porabe po kategorijah med dvema mesecema (AC-03)
function PrimerjavaMesecev({ primerjava }) {
  if (primerjava.length === 0) {
    return <p className="prazno">Za izbrana meseca ni stroškov.</p>
  }

  return (
    <div className="statistika-blok">
      <div className="tabela-ovoj">
        <table>
          <thead>
            <tr>
              <th>Kategorija</th>
              <th>Prvi mesec</th>
              <th>Drugi mesec</th>
              <th>Razlika</th>
              <th>Sprememba</th>
            </tr>
          </thead>
          <tbody>
            {primerjava.map((p) => (
              <tr key={p.kategorija}>
                <td>
                  <span className="kategorija">{p.kategorija}</span>
                </td>
                <td>{formatirajZnesek(p.porabaPrviMesec)}</td>
                <td>{formatirajZnesek(p.porabaDrugiMesec)}</td>
                <td className={`znesek-celica ${razredRazlike(p.razlika)}`}>
                  {predznak(p.razlika)}{formatirajZnesek(p.razlika)}
                </td>
                <td className={razredRazlike(p.razlika)}>
                  {/* pri 0 € v prvem mesecu backend vrne null -> "–" */}
                  {p.spremembaOdstotek === null ? '–' : predznak(p.razlika) + formatirajOdstotek(p.spremembaOdstotek)}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}

export default PrimerjavaMesecev