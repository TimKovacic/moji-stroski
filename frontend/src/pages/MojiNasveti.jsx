import { useEffect, useState } from 'react'
import { nasvetApi } from '../services/api'
import { formatirajDatumCas, oznakaPomembnosti } from './nasvetiPomoc'

// PU-08: Uporabnik vidi nasvete, ki mu jih je napisal finančni svetovalec
function MojiNasveti() {
  const [nasveti, setNasveti] = useState([])
  const [napaka, setNapaka] = useState('')
  const [nalaganje, setNalaganje] = useState(true)

  useEffect(() => {
    async function naloziNasvete() {
      try {
        const odgovor = await nasvetApi.get('/moji')
        setNasveti(odgovor.data)
      } catch (error) {
        setNapaka(error.response?.data?.detail || 'Nasvetov ni bilo mogoče naložiti.')
      } finally {
        setNalaganje(false)
      }
    }
    naloziNasvete()
  }, [])

  return (
    <section className="partnerstva-stran">
      <header className="partnerstva-glava">
        <p className="nadnaslov">FINANČNI SVETOVALEC</p>
        <h2>Moji nasveti</h2>
        <p>Nasveti, ki ti jih je napisal tvoj finančni svetovalec.</p>
      </header>

      {napaka && <p className="partnerstva-sporocilo napaka">{napaka}</p>}

      <section className="partnerstva-panel">
        {nalaganje ? (
          <p>Nalagam nasvete ...</p>
        ) : nasveti.length === 0 ? (
          <p>Trenutno nimaš nobenega nasveta.</p>
        ) : (
          <div className="nasveti-seznam">
            {nasveti.map((nasvet) => (
              <article key={nasvet.id} className={`nasvet pomembnost-${nasvet.pomembnost.toLowerCase()}`}>
                <div className="nasvet-glava">
                  <span className="nasvet-oznaka">{oznakaPomembnosti(nasvet.pomembnost)}</span>
                  <span>{nasvet.svetovalec} · {formatirajDatumCas(nasvet.datumUstvarjanja)}</span>
                </div>
                <p>{nasvet.vsebina}</p>
              </article>
            ))}
          </div>
        )}
      </section>
    </section>
  )
}

export default MojiNasveti