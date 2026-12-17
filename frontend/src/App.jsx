import { useState, useEffect } from 'react'//useState Reactu pove, katere podatke mora spremljati in prikazati
import api from './services/api'
import { proracunApi } from './services/api'
import './App.css'
import Prijava from './pages/Prijava'
import Registracija from './pages/Registracija'
import { prijavaApi } from './services/api'
import Partnerstva from './pages/Partnerstva'
import MojiNasveti from './pages/MojiNasveti'
import Statistika from './pages/Statistika'

//pridobivanje danasnjega datuma
function danesnjiDatum() {
  const danes = new Date()
  const leto = danes.getFullYear()
  const mesec = String(danes.getMonth() + 1).padStart(2, '0')
  const dan = String(danes.getDate()).padStart(2, '0')

  return `${leto}-${mesec}-${dan}`
}

function App() {
  const [prijavljenaOseba, setPrijavljenaOseba] = useState(null);
  const [prikazAvtentikacije, setPrikazAvtentikacije] = useState('prijava');
  const [preverjanjeSeje, setPreverjanjeSeje] = useState(true);
  const [stroski, setStroski] = useState([])
  const [aktivnaStran, setAktivnaStran] = useState('stroski')
  
  const [iskalniNiz, setIskalniNiz] = useState('')// PU-05: Stanje za iskalni niz

  const [proracuni, setProracuni] = useState([])
  const [novaKategorija, setNovaKategorija] = useState('Hrana')
  const [noviZnesek, setNoviZnesek] = useState('')
  const [datumZacetka, setDatumZacetka] = useState('')
  const [datumKonca, setDatumKonca] = useState('')
  const [urejanjeProracunaId, setUrejanjeProracunaId] = useState(null)
  const [opis, setOpis] = useState('')
  const [znesek, setZnesek] = useState('')
  const [kategorija, setKategorija] = useState('Hrana')
  const [datum, setDatum] = useState(() => danesnjiDatum())
  const [urejanjeId, setUrejanjeId] = useState(null)

  const [datumOd, setDatumOd] = useState('2026-01-01')
  const [datumDo, setDatumDo] = useState(() => danesnjiDatum())

  const [analiza, setAnaliza] = useState(null)
  const [filterKategorija, setFilterKategorija] =
      useState('Vse kategorije')
  const [nalaganjeAnalize, setNalaganjeAnalize] = useState(false)
  const [napakaAnalize, setNapakaAnalize] = useState('')

  useEffect(() => {
    if (prijavljenaOseba?.vloga === 'UPORABNIK') {
      naloziStroske();
    }
  }, [prijavljenaOseba]);

  useEffect(() => {
    if (prijavljenaOseba?.vloga === 'SVETOVALEC') {
      setAktivnaStran('partnerstva')
    } else if (prijavljenaOseba?.vloga === 'UPORABNIK') {
      setAktivnaStran('stroski')
    }
  }, [prijavljenaOseba]);

  useEffect(() => {
    const preveriPrijavo = async () => {
      try {
        const odgovor = await prijavaApi.get('/prijava/trenutna');
        setPrijavljenaOseba(odgovor.data);
      } catch (error) {
        setPrijavljenaOseba(null);
      } finally {
        setPreverjanjeSeje(false);
      }
    };

    preveriPrijavo();
  }, []);

  useEffect(() => {
    if (prijavljenaOseba?.vloga === 'UPORABNIK' && aktivnaStran === 'proracuni') {
      naloziProracune();
    }
  }, [aktivnaStran, prijavljenaOseba]);

  const handleOdjava = async () => {
    try {
      await prijavaApi.post('/prijava/odjava');
      setPrijavljenaOseba(null);
      setPrikazAvtentikacije('prijava');
    } catch (error) {
      console.error('Odjava ni uspela:', error);
    }
  };

  async function naloziStroske() {
    try {
      const odgovor = await api.get('')
      setStroski(odgovor.data)
    } catch (napaka) {
      console.error('Napaka pri nalaganju stroškov:', napaka)
      alert('Stroškov ni bilo mogoče naložiti. Preveri, ali backend deluje.')
    }
  }

  async function naloziProracune() {
    try {
      const odgovor = await proracunApi.get('')
      setProracuni(odgovor.data)
    } catch (napaka) {
      console.error('Napaka pri nalaganju proračunov:', napaka)
      alert('Proračunov ni bilo mogoče naložiti. Preveri, ali backend deluje.')
    }
  }

  function urediProracun(proracun) {
    setUrejanjeProracunaId(proracun.id)
    setNovaKategorija(proracun.kategorija)
    setNoviZnesek(proracun.znesek)
    setDatumZacetka(proracun.datumZacetka)
    setDatumKonca(proracun.datumKonca)
  }

  function prekliciUrejanje() {
    setUrejanjeProracunaId(null)
    setNovaKategorija('Hrana')
    setNoviZnesek('')
    setDatumZacetka('')
    setDatumKonca('')
  }

  async function izbrisiProracun(id) {
    const potrditev = window.confirm(
        'Ali res želiš izbrisati ta proračun? Zgodovina stroškov bo ostala ohranjena.'
    )

    if (!potrditev) {
      return
    }

    try {
      await proracunApi.delete(`/${id}`)

      if (urejanjeProracunaId === id) {
        prekliciUrejanje()
      }

      await naloziProracune()

      alert('Proračun je bil uspešno izbrisan.')
    } catch (napaka) {
      console.error('Napaka pri brisanju proračuna:', napaka)
      alert('Proračuna ni bilo mogoče izbrisati.')
    }
  }

  async function shraniProracun(event) {
    event.preventDefault()

    if (!novaKategorija || Number(noviZnesek) <= 0 ||
        !datumZacetka || !datumKonca) {
      alert('Izpolni vsa polja in vnesi znesek, večji od 0.')
      return
    }

    if (datumZacetka > datumKonca) {
      alert('Začetni datum ne sme biti poznejši od končnega.')
      return
    }

    const podatki = {
      kategorija: novaKategorija,
      znesek: Number(noviZnesek),
      datumZacetka,
      datumKonca,
    }

    try {
      if (urejanjeProracunaId !== null) {
        await proracunApi.put(`/${urejanjeProracunaId}`, podatki)
      } else {
        await proracunApi.post('', podatki)
      }

      await naloziProracune()

      setNovaKategorija('Hrana')
      setNoviZnesek('')
      setDatumZacetka('')
      setDatumKonca('')
      setUrejanjeProracunaId(null)

      //alert('Proračun je bil uspešno shranjen.')
    } catch (napaka) {
      console.error('Napaka pri shranjevanju proračuna:', napaka)

      const sporocilo = napaka.response?.data?.detail ||
          'Proračuna ni bilo mogoče shraniti.'

      alert(sporocilo)
    }
  }


  async function prikaziAnalizo(event) {
    event.preventDefault()
    setNapakaAnalize('')
    setAnaliza(null)

    if (!datumOd || !datumDo) {
      setNapakaAnalize('Izberi začetni in končni datum.')
      return
    }

    if (datumOd > datumDo) {
      setNapakaAnalize('Začetni datum ne sme biti za končnim datumom.')
      return
    }

    setNalaganjeAnalize(true)

    try {
      const odgovor = await api.get('/analiza', { //poslje izbrana datuma in kategorijo
        params: {
          od: datumOd,
          do: datumDo,
          kategorija: filterKategorija,
        },
      })

      setAnaliza(odgovor.data)
    } catch (napaka) {
      console.error('Napaka pri analizi stroškov:', napaka)
      setNapakaAnalize('Analize ni bilo mogoče naložiti. Poskusi znova.')
    } finally {
      setNalaganjeAnalize(false)
    }
  }

  const skupaj = stroski.reduce( //sesteje vse zneske, da dobimo skupni veliki strosek
      (vsota, strosek) => vsota + strosek.znesek,
      0
  )

  // PU-05: Logika za filtriranje stroškov glede na iskalni niz
  const prikazaniStroski = stroski.filter((strosek) =>
      strosek.opis.toLowerCase().includes(iskalniNiz.toLowerCase())
  )

  async function shraniStrosek(event) { //doda nov strosek ali shrani spremembe obstojecega
    event.preventDefault()

    if (!opis.trim() || Number(znesek) <= 0 || !datum) {
      alert('Izpolni vsa polja in vnesi znesek, večji od 0.')
      return
    }

    const podatki = {
      opis: opis.trim(),
      znesek: Number(znesek),
      kategorija,
      datum,
    }

    try {
      if (urejanjeId !== null) {
        await api.put(`/${urejanjeId}`, podatki)
      } else {
        await api.post('', podatki)
      }

      await naloziStroske()
      ponastaviObrazec()
    } catch (napaka) {
      console.error('Napaka pri shranjevanju stroška:', napaka)
      alert('Stroška ni bilo mogoče shraniti. Preveri, ali backend deluje.')
    }
  }

  async function izvoziPdf() {
    try {
      const odgovor = await api.get('/izvoz/pdf', {
        params: {
          od: datumOd,
          do: datumDo,
          kategorija: filterKategorija,
        },
        responseType: 'blob',
      })

     const url = window.URL.createObjectURL(
         new Blob([odgovor.data], { type: 'application/pdf' })
     )

     const povezava = document.createElement('a')
     povezava.href = url

     const imeKategorije = filterKategorija.toLowerCase().replaceAll(' ', '-')
     povezava.download = `porocilo-${imeKategorije}-${datumOd}-do-${datumDo}.pdf`

     document.body.appendChild(povezava)
     povezava.click()
     povezava.remove()

     window.URL.revokeObjectURL(url)
    } catch (napaka) {
      if (napaka.response?.status === 400) {
        alert('Poročila ni mogoče ustvariti, ker ni zabeleženih stroškov v profilu.')
      } else {
        alert('Izvoz poročila ni uspe. Poskusite znova.')
      }

      console.error('Napaka pri izvozu PDF-ja:', napaka)
    }
  }

  function zacniUrejanje(strosek) { //prenese podatke izbrane vrstice v obrazec
    setUrejanjeId(strosek.id)
    setOpis(strosek.opis)
    setZnesek(String(strosek.znesek))
    setKategorija(strosek.kategorija)
    setDatum(strosek.datum)
  }


  function ponastaviObrazec() {
    setUrejanjeId(null)
    setOpis('')
    setZnesek('')
    setKategorija('Hrana')
    setDatum(danesnjiDatum())
  }

  async function izbrisiStrosek(id) { //odstrani izbrani strosek
    if (!window.confirm('Ali res želiš izbrisati ta strošek?')) {
      return
    }

    try {
      await api.delete(`/${id}`)
      await naloziStroske()

      if (urejanjeId === id) {
        ponastaviObrazec()
      }
    } catch (napaka) {
      console.error('Napaka pri brisanju stroška:', napaka)
      alert('Stroška ni bilo mogoče izbrisati.')
    }
  }


  function formatirajZnesek(znesek) {
    return new Intl.NumberFormat('sl-SI', {
      style: 'currency',
      currency: 'EUR',
    }).format(znesek)
  }

  if (preverjanjeSeje) {
    return <h2>Preverjam prijavo ...</h2>;
  }

  if (!prijavljenaOseba) {
    if (prikazAvtentikacije === 'registracija') {
      return (
          <Registracija
              onPojdiNaPrijavo={() => setPrikazAvtentikacije('prijava')}
          />
      );
    }

    return (
        <Prijava
            onPrijavaUspesna={(oseba) => setPrijavljenaOseba(oseba)}
            onPojdiNaRegistracijo={() => setPrikazAvtentikacije('registracija')}
        />
    );
  }

  return (
      <main className="aplikacija">
        <header className="glava">
          <div className="znamka">
            <div className="znak">€</div>
            <div>
              <h1>Moji stroški</h1>
              <p>Preprost pregled osebnih financ</p>
            </div>
          </div>

          <div className="uporabnik-glava">
            <span className="uporabnik-ime">
              <span className="uporabnik-pika"></span>
            {prijavljenaOseba.ime} {prijavljenaOseba.priimek}
            </span>

            <button
                className="gumb-odjava"
                onClick={handleOdjava}
            >
              Odjava
            </button>
          </div>

          <span className="oznaka">
            {prijavljenaOseba.vloga === 'SVETOVALEC' ? 'SVETOVALEC' : 'OSEBNI PREGLED'}
          </span>
        </header>




        <nav className="navigacija">
          {prijavljenaOseba.vloga === 'UPORABNIK' ? (
            <>
              <button
                  type="button"
                  className={aktivnaStran === 'stroski' ? 'navigacija-gumb aktiven' : 'navigacija-gumb'}
                  onClick={() => setAktivnaStran('stroski')}
              >
                Moji stroški
              </button>

              <button
                  type="button"
                  className={aktivnaStran === 'proracuni' ? 'navigacija-gumb aktiven' : 'navigacija-gumb'}
                  onClick={() => setAktivnaStran('proracuni')}
              >
                Proračuni
              </button>

              <button
                  type="button"
                  className={aktivnaStran === 'statistika' ? 'navigacija-gumb aktiven' : 'navigacija-gumb'}
                  onClick={() => setAktivnaStran('statistika')}
              >
                Statistika
              </button>

              <button
                  type="button"
                  className={aktivnaStran === 'partnerstva' ? 'navigacija-gumb aktiven' : 'navigacija-gumb'}
                  onClick={() => setAktivnaStran('partnerstva')}
              >
                Svetovalec
              </button>
              
              <button
                  type="button"
                  className={aktivnaStran === 'nasveti' ? 'navigacija-gumb aktiven' : 'navigacija-gumb'}
                  onClick={() => setAktivnaStran('nasveti')}
              >
                Nasveti
              </button>
            </>
          ) : (
            <button
                type="button"
                className={aktivnaStran === 'partnerstva' ? 'navigacija-gumb aktiven' : 'navigacija-gumb'}
                onClick={() => setAktivnaStran('partnerstva')}
            >
              Stranke in zahteve
            </button>
          )}
        </nav>

        {aktivnaStran === 'partnerstva' && (
          <Partnerstva prijavljenaOseba={prijavljenaOseba} />
        )}
        
        {prijavljenaOseba.vloga === 'UPORABNIK' && aktivnaStran === 'nasveti' && (
          <MojiNasveti />
        )}

        {prijavljenaOseba.vloga === 'UPORABNIK' && aktivnaStran === 'statistika' && (
          <Statistika />
        )}

        {prijavljenaOseba.vloga === 'UPORABNIK' && aktivnaStran === 'stroski' && (
            <>
              <section className="pozdrav">
                <p className="nadnaslov">TVOJE FINANCE, NA ENEM MESTU</p>
                <h2>Pregled stroškov</h2>
                <p>Enostavno spremljaj, kam gre tvoj denar.</p>
              </section>

              <section className="povzetek">
                <article className="kartica">
                  <span className="kartica-ikona">€</span>
                  <p>Skupni stroški</p>
                  <strong>{formatirajZnesek(skupaj)}</strong>
                  <small>Vsota vseh prikazanih stroškov</small>
                </article>

                <article className="kartica">
                  <span className="kartica-ikona">#</span>
                  <p>Število stroškov</p>
                  <strong>{stroski.length}</strong>
                  <small>Zabeleženi posamezni izdatki</small>
                </article>
              </section>

              <section className="vsebina">
                <div className="panel obrazec-panel">
                  <div className="panel-glava">
                    <div>
                      <h3>{urejanjeId !== null ? 'Uredi strošek' : 'Dodaj strošek'}</h3>
                      <p>Vnesi podrobnosti izdatka.</p>
                    </div>
                    <span className="plus">+</span>
                  </div>

                  <form onSubmit={shraniStrosek}>
                    <label htmlFor="opis">Opis stroška</label>
                    <input
                        id="opis"
                        value={opis}
                        onChange={(e) => setOpis(e.target.value)}
                        placeholder="Npr. Nakup živil"
                        required
                    />

                    <label htmlFor="znesek">Znesek (€)</label>
                    <input
                        id="znesek"
                        type="number"
                        min="0.01"
                        step="0.01"
                        value={znesek}
                        onChange={(e) => setZnesek(e.target.value)}
                        placeholder="0,00"
                        required
                    />

                    <label htmlFor="kategorija">Kategorija</label>
                    <select
                        id="kategorija"
                        value={kategorija}
                        onChange={(e) => setKategorija(e.target.value)}
                    >
                      <option>Hrana</option>
                      <option>Prevoz</option>
                      <option>Stanovanje</option>
                      <option>Prosti čas</option>
                      <option>Zdravje</option>
                      <option>Drugo</option>
                    </select>

                    <label htmlFor="datum">Datum</label>
                    <input
                        id="datum"
                        type="date"
                        value={datum}
                        onChange={(e) => setDatum(e.target.value)}
                        required
                    />

                    <button className="gumb-glavni" type="submit">
                      {urejanjeId !== null ? 'Shrani spremembe' : '+ Dodaj strošek'}
                    </button>

                    {urejanjeId !== null && (
                        <button
                            className="gumb-preklic"
                            type="button"
                            onClick={ponastaviObrazec}
                        >
                          Prekliči urejanje
                        </button>
                    )}
                  </form>
                </div>

                <div className="panel tabela-panel">
                  <div className="panel-glava">
                    <div>
                      <h3>Moji izdatki</h3>
                      <p>Pregled vseh zabeleženih stroškov.</p>
                    </div>
                    {/* PU-05: Prikaz števila filtriranih zapisov */}
                    <span className="stevec">{prikazaniStroski.length} zapisov</span>
                  </div>

                  {/* PU-05: Iskalno polje */}
                  <div style={{ marginBottom: '20px' }}>
                    <input
                        type="text"
                        placeholder="Iskanje po opisu stroška..."
                        value={iskalniNiz}
                        onChange={(e) => setIskalniNiz(e.target.value)}
                        style={{
                          width: '100%',
                          padding: '12px',
                          border: '1px solid #dce3ec',
                          borderRadius: '9px',
                          outline: 'none',
                          fontSize: '14px',
                        }}
                    />
                  </div>

                  {/* PU-05: Preverjanje filtriranega seznama namesto vseh stroškov */}
                  {prikazaniStroski.length === 0 ? (
                      <p className="prazno">Ni najdenih stroškov.</p>
                  ) : (
                      <div className="tabela-ovoj">
                        <table>
                          <thead>
                          <tr>
                            <th>Opis</th>
                            <th>Kategorija</th>
                            <th>Datum</th>
                            <th>Znesek</th>
                            <th>Dejanja</th>
                          </tr>
                          </thead>
                          <tbody>
                          {/* PU-05: Mapiranje filtriranih stroškov ne pa vseh*/}
                          {prikazaniStroski.map((strosek) => (
                              <tr key={strosek.id}>
                                <td className="opis-celica">{strosek.opis}</td>
                                <td>
                              <span className="kategorija">
                                {strosek.kategorija}
                              </span>
                                </td>
                                <td>{strosek.datum}</td>
                                <td className="znesek-celica">
                                  {formatirajZnesek(strosek.znesek)}
                                </td>
                                <td>
                                  <div className="dejanja">
                                    <button
                                        className="gumb-uredi"
                                        type="button"
                                        onClick={() => zacniUrejanje(strosek)}
                                    >
                                      Uredi
                                    </button>
                                    <button
                                        className="gumb-izbrisi"
                                        type="button"
                                        onClick={() => izbrisiStrosek(strosek.id)}
                                    >
                                      Briši
                                    </button>
                                  </div>
                                </td>
                              </tr>
                          ))}
                          </tbody>
                        </table>
                      </div>
                  )}
                </div>
              </section>

              <section className="panel analiza-panel">
                <div className="panel-glava">
                  <div>
                    <h3>Analiza stroškov</h3>
                    <p>Izberi obdobje in preveri svoje izdatke.</p>
                  </div>
                  <span className="plus">€</span>
                </div>

                <form className="analiza-obrazec" onSubmit={prikaziAnalizo}>
                  <div className="analiza-polje">
                    <label htmlFor="datumOd">Začetni datum</label>
                    <input
                        id="datumOd"
                        type="date"
                        value={datumOd}
                        onChange={(e) => setDatumOd(e.target.value)}
                        required
                    />
                  </div>

                  <div className="analiza-polje">
                    <label htmlFor="datumDo">Končni datum</label>
                    <input
                        id="datumDo"
                        type="date"
                        value={datumDo}
                        onChange={(e) => setDatumDo(e.target.value)}
                        required
                    />
                  </div>

                  <div className="analiza-polje">
                    <label htmlFor="filterKategorija">Kategorija</label>
                    <select
                        id="filterKategorija"
                        value={filterKategorija}
                        onChange={(e) => setFilterKategorija(e.target.value)}
                    >
                      <option>Vse kategorije</option>
                      <option>Hrana</option>
                      <option>Prevoz</option>
                      <option>Stanovanje</option>
                      <option>Prosti čas</option>
                      <option>Zdravje</option>
                      <option>Drugo</option>
                    </select>
                  </div>

                  <button className="gumb-glavni" type="submit" disabled={nalaganjeAnalize}>
                    {nalaganjeAnalize ? 'Nalagam...' : 'Prikaži analizo'}
                  </button>
                  <button className="gumb-glavni" type="button" onClick={izvoziPdf}>Izvozi v PDF</button>
                </form>

                {napakaAnalize && (
                    <p className="analiza-napaka">{napakaAnalize}</p>
                )}

                {analiza !== null && (
                    <div className="analiza-rezultat">
                      <div className="analiza-vsota">
                        <span>Skupaj v izbranem obdobju</span>
                        <strong>{formatirajZnesek(Number(analiza.skupaj))}</strong>
                        <small>
                          {analiza.stroski.length} {analiza.stroski.length === 1
                            ? 'strošek'
                            : 'stroškov'}
                        </small>
                      </div>

                      {analiza.stroski.length === 0 ? (
                          <p className="prazno">
                            V izbranem obdobju ni zabeleženih stroškov.
                          </p>
                      ) : (
                          <div className="tabela-ovoj analiza-tabela">
                            <table>
                              <thead>
                              <tr>
                                <th>Opis</th>
                                <th>Kategorija</th>
                                <th>Datum</th>
                                <th>Znesek</th>
                              </tr>
                              </thead>
                              <tbody>
                              {analiza.stroski.map((strosek) => (
                                  <tr key={strosek.id}>
                                    <td className="opis-celica">{strosek.opis}</td>
                                    <td>
                          <span className="kategorija">
                            {strosek.kategorija}
                          </span>
                                    </td>
                                    <td>{strosek.datum}</td>
                                    <td className="znesek-celica">
                                      {formatirajZnesek(Number(strosek.znesek))}
                                    </td>
                                  </tr>
                              ))}
                              </tbody>
                            </table>
                          </div>
                      )}
                    </div>
                )}
              </section>
            </>
        )}

        {prijavljenaOseba.vloga === 'UPORABNIK' && aktivnaStran === 'proracuni' && (
            <section className="panel">
              <div className="panel-glava">
                <div>
                  <h3>Moji proračuni</h3>
                  <p>Upravljaj svoje proračune po kategorijah.</p>
                </div>
                <span className="plus">€</span>
              </div>

              <form onSubmit={shraniProracun}>
                <label htmlFor="novaKategorija">Kategorija</label>
                <select
                    id="novaKategorija"
                    value={novaKategorija}
                    onChange={(e) => setNovaKategorija(e.target.value)}
                >
                  <option>Hrana</option>
                  <option>Prevoz</option>
                  <option>Stanovanje</option>
                  <option>Prosti čas</option>
                  <option>Zdravje</option>
                  <option>Drugo</option>
                </select>

                <label htmlFor="noviZnesek">Najvišji dovoljeni znesek (€)</label>
                <input
                    id="noviZnesek"
                    type="number"
                    min="0.01"
                    step="0.01"
                    value={noviZnesek}
                    onChange={(e) => setNoviZnesek(e.target.value)}
                    placeholder="0,00"
                    required
                />

                <label htmlFor="datumZacetka">Začetni datum</label>
                <input
                    id="datumZacetka"
                    type="date"
                    value={datumZacetka}
                    onChange={(e) => setDatumZacetka(e.target.value)}
                    required
                />

                <label htmlFor="datumKonca">Končni datum</label>
                <input
                    id="datumKonca"
                    type="date"
                    value={datumKonca}
                    onChange={(e) => setDatumKonca(e.target.value)}
                    required
                />

                <button className="gumb-glavni" type="submit">
                  {urejanjeProracunaId !== null
                      ? 'Shrani spremembe'
                      : '+ Dodaj proračun'}
                </button>

                {urejanjeProracunaId !== null && (
                    <button
                        className="gumb-preklic"
                        type="button"
                        onClick={prekliciUrejanje}
                    >
                      Prekliči
                    </button>
                )}
              </form>

              {proracuni.length === 0 ? (
                  <p className="prazno">
                    Trenutno nimaš ustvarjenega nobenega proračuna.
                  </p>
              ) : (
                  <div className="tabela-ovoj">
                    <table>
                      <thead>
                      <tr>
                        <th>Kategorija</th>
                        <th>Obdobje</th>
                        <th>Dovoljeni znesek</th>
                        <th>Poraba</th>
                        <th>Poraba (%)</th>
                        <th>Opozorilo</th>
                        <th>Dejanja</th>
                      </tr>
                      </thead>

                      <tbody>
                      {proracuni.map((proracun) => (
                          <tr key={proracun.id}>
                            <td>{proracun.kategorija}</td>
                            <td>
                              {proracun.datumZacetka} – {proracun.datumKonca}
                            </td>
                            <td>{formatirajZnesek(Number(proracun.znesek))}</td>
                            <td>{formatirajZnesek(Number(proracun.poraba))}</td>
                            <td>{Number(proracun.odstotekPorabe).toFixed(2)} %</td>
                            <td className="opozorilo-celica">
                              {proracun.opozorilo ? (
                                  <strong
                                      className={
                                        Number(proracun.odstotekPorabe) >= 100
                                            ? 'opozorilo opozorilo-prekoracen'
                                            : 'opozorilo'
                                      }
                                  >
                                    {proracun.opozorilo}
                                  </strong>
                              ) : (
                                  <span>Ni opozorila</span>
                              )}
                            </td>
                            <td>
                              <div className="dejanja">
                                <button
                                    className="gumb-uredi"
                                    type="button"
                                    onClick={() => urediProracun(proracun)}
                                >
                                  Uredi
                                </button>

                                <button
                                    className="gumb-izbrisi"
                                    type="button"
                                    onClick={() => izbrisiProracun(proracun.id)}
                                >
                                  Izbriši
                                </button>
                              </div>
                            </td>
                          </tr>
                      ))}
                      </tbody>
                    </table>
                  </div>
              )}
            </section>
        )}

        <footer>
          Tim Kovačič - Aplikacija za sledenje lastnim stroškom
        </footer>
      </main>
  )
}

export default App
