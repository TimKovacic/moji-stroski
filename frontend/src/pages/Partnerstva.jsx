import { useCallback, useEffect, useState } from 'react'
import { partnerstvoApi } from '../services/api'
import NasvetiStranke from './NasvetiStranke'

function Partnerstva({ prijavljenaOseba }) {
  const [email, setEmail] = useState('')
  const [najdenaOseba, setNajdenaOseba] = useState(null)
  const [partnerji, setPartnerji] = useState([])
  const [prejeteZahteve, setPrejeteZahteve] = useState([])
  const [poslaneZahteve, setPoslaneZahteve] = useState([])
  const [izbranaStranka, setIzbranaStranka] = useState(null)
  const [stroskiStranke, setStroskiStranke] = useState([])
  const [proracuniStranke, setProracuniStranke] = useState([])
  const [napaka, setNapaka] = useState('')
  const [obvestilo, setObvestilo] = useState('')
  const [nalaganje, setNalaganje] = useState(false)

  const jeSvetovalec = prijavljenaOseba?.vloga === 'SVETOVALEC'
  const naslovIskanja = jeSvetovalec ? 'E-pošta uporabnika' : 'E-pošta svetovalca'

  const naloziPartnerstva = useCallback(async () => {
    setNapaka('')
    try {
      const [partnerjiOdgovor, prejeteOdgovor, poslaneOdgovor] = await Promise.all([
        partnerstvoApi.get(''),
        partnerstvoApi.get('/zahteve/prejete'),
        partnerstvoApi.get('/zahteve/poslane'),
      ])
      setPartnerji(partnerjiOdgovor.data)
      setPrejeteZahteve(prejeteOdgovor.data)
      setPoslaneZahteve(poslaneOdgovor.data)
    } catch (error) {
      setNapaka(error.response?.data?.detail || 'Podatkov o partnerstvih ni bilo mogoče naložiti.')
    }
  }, [])

  useEffect(() => {
    naloziPartnerstva()
  }, [naloziPartnerstva])

  async function poisciOsebo(event) {
    event.preventDefault()
    setNapaka('')
    setObvestilo('')
    setNajdenaOseba(null)

    try {
      const odgovor = await partnerstvoApi.get('/iskanje', { params: { email } })
      setNajdenaOseba(odgovor.data)
    } catch (error) {
      setNapaka(error.response?.data?.detail || 'Osebe ni bilo mogoče najti.')
    }
  }

  async function posljiZahtevo(jePrekinitev = false, cilj = najdenaOseba) {
    if (!cilj) return
    setNapaka('')
    setObvestilo('')

    if (jePrekinitev && !window.confirm(`Ali želiš predlagati prekinitev partnerstva z osebo ${cilj.email}? Druga stran jo mora potrditi.`)) {
      return
    }

    try {
      await partnerstvoApi.post(jePrekinitev ? '/prekinitve' : '/zahteve', {
        email: cilj.email,
      })
      setNajdenaOseba(null)
      setEmail('')
      setObvestilo(jePrekinitev ? 'Zahteva za prekinitev je bila poslana.' : 'Zahteva za povezavo je bila poslana.')
      await naloziPartnerstva()
    } catch (error) {
      setNapaka(error.response?.data?.detail || 'Zahteve ni bilo mogoče poslati.')
    }
  }

  async function odgovoriNaZahtevo(id, dejanje) {
    setNapaka('')
    setObvestilo('')
    try {
      await partnerstvoApi.post(`/zahteve/${id}/${dejanje}`)
      setObvestilo(dejanje === 'sprejmi' ? 'Zahteva je bila sprejeta.' : 'Zahteva je bila zavrnjena.')
      setIzbranaStranka(null)
      await naloziPartnerstva()
    } catch (error) {
      setNapaka(error.response?.data?.detail || 'Na zahtevo ni bilo mogoče odgovoriti.')
    }
  }

  async function prikaziFinanceStranke(stranka) {
    setNapaka('')
    setNalaganje(true)
    setIzbranaStranka(stranka)
    try {
      const [stroskiOdgovor, proracuniOdgovor] = await Promise.all([
        partnerstvoApi.get(`/stranke/${stranka.id}/stroski`),
        partnerstvoApi.get(`/stranke/${stranka.id}/proracuni`),
      ])
      setStroskiStranke(stroskiOdgovor.data)
      setProracuniStranke(proracuniOdgovor.data)
    } catch (error) {
      setNapaka(error.response?.data?.detail || 'Podatkov te stranke ni bilo mogoče naložiti.')
      setStroskiStranke([])
      setProracuniStranke([])
    } finally {
      setNalaganje(false)
    }
  }

  function formatirajZnesek(znesek) {
    return new Intl.NumberFormat('sl-SI', {
      style: 'currency',
      currency: 'EUR',
    }).format(Number(znesek || 0))
  }

  function opisZahteve(zahteva) {
    if (zahteva.vrsta === 'PREKINITEV') return 'predlaga prekinitev partnerstva'
    return 'prosi za povezavo'
  }

  return (
    <section className="partnerstva-stran">
      <header className="partnerstva-glava">
        <p className="nadnaslov">SODELOVANJE</p>
        <h2>{jeSvetovalec ? 'Stranke in zahteve' : 'Moj finančni svetovalec'}</h2>
        <p>{jeSvetovalec ? 'Poišči uporabnike in upravljaj prošnje za sodelovanje.' : 'Poišči svetovalca po e-pošti in potrdi povezavo.'}</p>
      </header>

      {napaka && <p className="partnerstva-sporocilo napaka">{napaka}</p>}
      {obvestilo && <p className="partnerstva-sporocilo uspeh">{obvestilo}</p>}

      <section className="partnerstva-panel">
        <h3>Iskanje {jeSvetovalec ? 'uporabnika' : 'svetovalca'}</h3>
        <form className="partnerstva-iskanje" onSubmit={poisciOsebo}>
          <label htmlFor="iskanje-partnerja">{naslovIskanja}</label>
          <div>
            <input
              id="iskanje-partnerja"
              type="email"
              value={email}
              onChange={(event) => setEmail(event.target.value)}
              placeholder="ime@primer.si"
              required
            />
            <button type="submit">Poišči</button>
          </div>
        </form>
        {najdenaOseba && (
          <article className="partnerstva-oseba">
            <div>
              <strong>{najdenaOseba.ime} {najdenaOseba.priimek}</strong>
              <span>{najdenaOseba.email}</span>
            </div>
            <button type="button" onClick={() => posljiZahtevo()}>
              Pošlji zahtevo za povezavo
            </button>
          </article>
        )}
      </section>

      <section className="partnerstva-panel">
        <h3>{jeSvetovalec ? 'Moje stranke' : 'Povezan svetovalec'}</h3>
        {partnerji.length === 0 ? (
          <p>Trenutno še ni potrjenih partnerstev.</p>
        ) : (
          <div className="partnerstva-seznam">
            {partnerji.map((oseba) => (
              <article className="partnerstva-oseba" key={oseba.id}>
                <div>
                  <strong>{oseba.ime} {oseba.priimek}</strong>
                  <span>{oseba.email}</span>
                </div>
                <div className="partnerstva-dejanja">
                  {jeSvetovalec && (
                    <button type="button" onClick={() => prikaziFinanceStranke(oseba)}>
                      Preglej finance
                    </button>
                  )}
                  <button type="button" className="sekundarni-gumb" onClick={() => posljiZahtevo(true, oseba)}>
                    Predlagaj prekinitev
                  </button>
                </div>
              </article>
            ))}
          </div>
        )}
      </section>

      <section className="partnerstva-panel">
        <h3>Prejete zahteve</h3>
        {prejeteZahteve.length === 0 ? (
          <p>Ni čakajočih zahtev.</p>
        ) : (
          <div className="partnerstva-seznam">
            {prejeteZahteve.map((zahteva) => (
              <article className="partnerstva-oseba" key={zahteva.id}>
                <div>
                  <strong>{zahteva.drugaOseba.ime} {zahteva.drugaOseba.priimek}</strong>
                  <span>{zahteva.drugaOseba.email} {opisZahteve(zahteva)}</span>
                </div>
                <div className="partnerstva-dejanja">
                  <button type="button" onClick={() => odgovoriNaZahtevo(zahteva.id, 'sprejmi')}>Potrdi</button>
                  <button type="button" className="sekundarni-gumb" onClick={() => odgovoriNaZahtevo(zahteva.id, 'zavrni')}>Zavrni</button>
                </div>
              </article>
            ))}
          </div>
        )}
      </section>

      <section className="partnerstva-panel">
        <h3>Poslane zahteve</h3>
        {poslaneZahteve.length === 0 ? (
          <p>Še nisi poslal zahtev.</p>
        ) : (
          <div className="partnerstva-seznam">
            {poslaneZahteve.map((zahteva) => (
              <article className="partnerstva-oseba" key={zahteva.id}>
                <div>
                  <strong>{zahteva.drugaOseba.ime} {zahteva.drugaOseba.priimek}</strong>
                  <span>{zahteva.drugaOseba.email} · {opisZahteve(zahteva)}</span>
                </div>
                <span className="partnerstva-stanje">{zahteva.stanje.toLowerCase()}</span>
              </article>
            ))}
          </div>
        )}
      </section>

      {jeSvetovalec && izbranaStranka && (
        <section className="partnerstva-panel">
          <div className="partnerstva-finance-glava">
            <div>
              <h3>Finance: {izbranaStranka.ime} {izbranaStranka.priimek}</h3>
              <p>{izbranaStranka.email}</p>
            </div>
            <button type="button" className="sekundarni-gumb" onClick={() => setIzbranaStranka(null)}>Zapri pregled</button>
          </div>
          {nalaganje ? (
            <p>Nalagam podatke ...</p>
          ) : (
            <>
              <h4>Stroški</h4>
              {stroskiStranke.length === 0 ? <p>Stranka še nima stroškov.</p> : (
                <div className="partnerstva-tabela-ovoj">
                  <table className="partnerstva-tabela">
                    <thead><tr><th>Opis</th><th>Kategorija</th><th>Datum</th><th>Znesek</th></tr></thead>
                    <tbody>{stroskiStranke.map((strosek) => (
                      <tr key={strosek.id}>
                        <td>{strosek.opis}</td><td>{strosek.kategorija}</td><td>{strosek.datum}</td><td>{formatirajZnesek(strosek.znesek)}</td>
                      </tr>
                    ))}</tbody>
                  </table>
                </div>
              )}
              <h4>Proračuni</h4>
              {proracuniStranke.length === 0 ? <p>Stranka še nima proračunov.</p> : (
                <div className="partnerstva-tabela-ovoj">
                  <table className="partnerstva-tabela">
                    <thead><tr><th>Kategorija</th><th>Obdobje</th><th>Proračun</th><th>Poraba</th><th>Opozorilo</th></tr></thead>
                    <tbody>{proracuniStranke.map((proracun) => (
                      <tr key={proracun.id}>
                        <td>{proracun.kategorija}</td>
                        <td>{proracun.datumZacetka} – {proracun.datumKonca}</td>
                        <td>{formatirajZnesek(proracun.znesek)}</td>
                        <td>{formatirajZnesek(proracun.poraba)}</td>
                        <td>{proracun.opozorilo || '—'}</td>
                      </tr>
                    ))}</tbody>
                  </table>
                </div>
              )}
              <NasvetiStranke key={izbranaStranka.id} stranka={izbranaStranka} />
            </>
          )}
        </section>
      )}
    </section>
  )
}

export default Partnerstva
