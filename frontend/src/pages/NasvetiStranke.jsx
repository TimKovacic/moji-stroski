import { useEffect, useState } from 'react'
import { nasvetApi } from '../services/api'
import { POMEMBNOSTI, formatirajDatumCas, oznakaPomembnosti } from './nasvetiPomoc'

const NAJVECJA_DOLZINA = 1000

// PU-08: Finančni svetovalec doda nasvet izbrani stranki in vidi že dane nasvete
function NasvetiStranke({ stranka }) {
  const [nasveti, setNasveti] = useState([])
  const [vsebina, setVsebina] = useState('')
  const [pomembnost, setPomembnost] = useState('SREDNJA')
  const [napaka, setNapaka] = useState('')
  const [obvestilo, setObvestilo] = useState('')

  useEffect(() => {
    async function naloziNasvete() {
      setNapaka('')
      try {
        const odgovor = await nasvetApi.get(`/stranke/${stranka.id}`)
        setNasveti(odgovor.data)
      } catch (error) {
        setNapaka(error.response?.data?.detail || 'Nasvetov ni bilo mogoče naložiti.')
      }
    }
    naloziNasvete()
  }, [stranka.id])

  async function dodajNasvet(event) {
    event.preventDefault()
    setNapaka('')
    setObvestilo('')

    // preverjanje vnosa na frontendu
    if (vsebina.trim() === '') {
      setNapaka('Vsebina nasveta je obvezna.')
      return
    }
    if (vsebina.trim().length > NAJVECJA_DOLZINA) {
      setNapaka(`Nasvet je lahko dolg največ ${NAJVECJA_DOLZINA} znakov.`)
      return
    }

    try {
      const odgovor = await nasvetApi.post(`/stranke/${stranka.id}`, {
        vsebina,
        pomembnost,
      })
      setNasveti([odgovor.data, ...nasveti])
      setVsebina('')
      setPomembnost('SREDNJA')
      setObvestilo('Nasvet je bil uspešno dodan.')
    } catch (error) {
      setNapaka(error.response?.data?.detail || 'Nasveta ni bilo mogoče shraniti.')
    }
  }

  async function izbrisiNasvet(id) {
    if (!window.confirm('Ali res želiš izbrisati ta nasvet?')) return
    setNapaka('')
    setObvestilo('')
    try {
      await nasvetApi.delete(`/${id}`)
      setNasveti(nasveti.filter((nasvet) => nasvet.id !== id))
      setObvestilo('Nasvet je bil izbrisan.')
    } catch (error) {
      setNapaka(error.response?.data?.detail || 'Nasveta ni bilo mogoče izbrisati.')
    }
  }

  return (
    <div className="nasveti">
      <h4>Nasveti stranki</h4>

      {napaka && <p className="partnerstva-sporocilo napaka">{napaka}</p>}
      {obvestilo && <p className="partnerstva-sporocilo uspeh">{obvestilo}</p>}

      <form className="nasvet-obrazec" onSubmit={dodajNasvet}>
        <label htmlFor="vsebina-nasveta">Nov nasvet</label>
        <textarea
          id="vsebina-nasveta"
          value={vsebina}
          onChange={(event) => setVsebina(event.target.value)}
          placeholder="Npr. Stroški za hrano so ta mesec presegli proračun, poskusi kuhati doma."
          rows={4}
          maxLength={NAJVECJA_DOLZINA}
        />
        <small>{vsebina.length}/{NAJVECJA_DOLZINA}</small>

        <label htmlFor="pomembnost-nasveta">Pomembnost</label>
        <div className="nasvet-vrstica">
          <select
            id="pomembnost-nasveta"
            value={pomembnost}
            onChange={(event) => setPomembnost(event.target.value)}
          >
            {POMEMBNOSTI.map((p) => (
              <option key={p.vrednost} value={p.vrednost}>{p.oznaka}</option>
            ))}
          </select>
          <button type="submit">Dodaj nasvet</button>
        </div>
      </form>

      {nasveti.length === 0 ? (
        <p>Tej stranki še nisi dal nobenega nasveta.</p>
      ) : (
        <div className="nasveti-seznam">
          {nasveti.map((nasvet) => (
            <article key={nasvet.id} className={`nasvet pomembnost-${nasvet.pomembnost.toLowerCase()}`}>
              <div className="nasvet-glava">
                <span className="nasvet-oznaka">{oznakaPomembnosti(nasvet.pomembnost)}</span>
                <span>{formatirajDatumCas(nasvet.datumUstvarjanja)}</span>
              </div>
              <p>{nasvet.vsebina}</p>
              <button type="button" className="sekundarni-gumb" onClick={() => izbrisiNasvet(nasvet.id)}>
                Izbriši
              </button>
            </article>
          ))}
        </div>
      )}
    </div>
  )
}

export default NasvetiStranke