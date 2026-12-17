import { formatirajOdstotek, formatirajZnesek } from './statistikaFormat'

// N7: tabela porabe po kategorijah v izbranem obdobju (AC-01)
// Backend vrne kategorije že urejene od največje do najmanjše porabe.
function StatistikaKategorije({ kategorije }) {
  if (kategorije.length === 0) {
    return <p className="prazno">Za izbrano obdobje ni stroškov.</p>
  }

  const skupaj = kategorije.reduce((vsota, k) => vsota + Number(k.skupaj), 0)

  return (
    <div className="statistika-blok">
      <h4>Poraba po kategorijah</h4>

      <div className="tabela-ovoj">
        <table>
          <thead>
            <tr>
              <th>Kategorija</th>
              <th>Skupaj</th>
              <th>Število stroškov</th>
              <th>Delež</th>
            </tr>
          </thead>
          <tbody>
            {kategorije.map((k) => (
              <tr key={k.kategorija}>
                <td>
                  <span className="kategorija">{k.kategorija}</span>
                </td>
                <td className="znesek-celica">{formatirajZnesek(k.skupaj)}</td>
                <td>{k.steviloStroskov}</td>
                <td>{formatirajOdstotek(k.delez)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <p className="statistika-skupaj">
        Skupaj v obdobju: <strong>{formatirajZnesek(skupaj)}</strong>
      </p>
    </div>
  )
}

export default StatistikaKategorije