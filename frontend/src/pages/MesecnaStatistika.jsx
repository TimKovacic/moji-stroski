import { formatirajZnesek, imeMeseca } from './statistikaFormat'

// N8: skupna poraba za vsak mesec v obdobju (AC-02)
// Backend vrne tudi mesece brez stroškov (0 €), urejene od najstarejšega.
function MesecnaStatistika({ meseci }) {
  if (meseci.length === 0) {
    return null
  }

  return (
    <div className="statistika-blok">
      <h4>Poraba po mesecih</h4>

      <div className="tabela-ovoj">
        <table>
          <thead>
            <tr>
              <th>Mesec</th>
              <th>Poraba</th>
            </tr>
          </thead>
          <tbody>
            {meseci.map((m) => (
              <tr key={m.mesec}>
                <td>{imeMeseca(m.mesec)}</td>
                <td className="znesek-celica">{formatirajZnesek(m.skupaj)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}

export default MesecnaStatistika